package com.example.data.local

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.example.data.model.UsbVideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class UsbVideoScanner(private val context: Context) {

    suspend fun scanSources(
        treeUriString: String?,
        individualUriStrings: Set<String>
    ): Result<List<UsbVideoItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val results = mutableListOf<UsbVideoItem>()

            if (!treeUriString.isNullOrBlank()) {
                val treeUri = Uri.parse(treeUriString)
                val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
                val rootName = queryDisplayName(resolver, DocumentsContract.buildDocumentUriUsingTree(treeUri, rootDocId))
                    ?: "USB Drive"
                scanDirectory(
                    resolver = resolver,
                    treeUri = treeUri,
                    parentDocId = rootDocId,
                    folderLabel = rootName,
                    output = results,
                    depth = 0
                )
            }

            for (rawUri in individualUriStrings) {
                val uri = runCatching { Uri.parse(rawUri) }.getOrNull() ?: continue
                val info = querySingleDocument(resolver, uri)
                if (info != null) {
                    results.add(info)
                }
            }

            results
                .distinctBy { it.uriString }
                .sortedBy { it.title.lowercase(Locale.getDefault()) }
        }
    }

    private fun scanDirectory(
        resolver: ContentResolver,
        treeUri: Uri,
        parentDocId: String,
        folderLabel: String,
        output: MutableList<UsbVideoItem>,
        depth: Int
    ) {
        if (depth > MAX_SCAN_DEPTH || output.size >= MAX_VIDEOS) return

        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE
        )

        resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val sizeIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_SIZE)

            while (cursor.moveToNext() && output.size < MAX_VIDEOS) {
                val docId = cursor.getString(idIdx) ?: continue
                val name = cursor.getString(nameIdx) ?: "Video"
                val mime = cursor.getString(mimeIdx) ?: ""
                val size = if (cursor.isNull(sizeIdx)) 0L else cursor.getLong(sizeIdx)

                if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                    if (!name.startsWith(".")) {
                        scanDirectory(
                            resolver = resolver,
                            treeUri = treeUri,
                            parentDocId = docId,
                            folderLabel = name,
                            output = output,
                            depth = depth + 1
                        )
                    }
                } else if (isSupportedVideo(name, mime)) {
                    val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    output.add(
                        UsbVideoItem(
                            id = docUri.toString(),
                            title = cleanTitle(name),
                            uriString = docUri.toString(),
                            folderName = folderLabel,
                            mimeType = mime,
                            sizeBytes = size
                        )
                    )
                }
            }
        }
    }

    private fun querySingleDocument(resolver: ContentResolver, uri: Uri): UsbVideoItem? {
        return try {
            val projection = arrayOf(
                OpenableColumns.DISPLAY_NAME,
                OpenableColumns.SIZE
            )
            var displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "Video"
            var size = 0L
            resolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                        displayName = cursor.getString(nameIdx)
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        size = cursor.getLong(sizeIdx)
                    }
                }
            }
            val mime = resolver.getType(uri).orEmpty()
            if (!isSupportedVideo(displayName, mime)) return null
            UsbVideoItem(
                id = uri.toString(),
                title = cleanTitle(displayName),
                uriString = uri.toString(),
                folderName = "Selected Files",
                mimeType = mime,
                sizeBytes = size
            )
        } catch (_: Throwable) {
            null
        }
    }

    private fun queryDisplayName(resolver: ContentResolver, uri: Uri): String? {
        return runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }

    private fun isSupportedVideo(name: String, mime: String): Boolean {
        if (mime.startsWith("video/", ignoreCase = true)) return true
        val ext = name.substringAfterLast('.', "").lowercase(Locale.US)
        return ext in VIDEO_EXTENSIONS
    }

    private fun cleanTitle(rawName: String): String {
        val withoutExt = rawName.substringBeforeLast('.', rawName)
        return withoutExt.replace('_', ' ').replace(Regex("\\s+"), " ").trim().ifBlank { rawName }
    }

    companion object {
        private const val MAX_SCAN_DEPTH = 4
        private const val MAX_VIDEOS = 500
        private val VIDEO_EXTENSIONS = setOf("mp4", "mov", "mkv", "webm", "m4v", "avi", "ts", "mts")
    }
}
