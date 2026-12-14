package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.UsbVideoScanner
import com.example.data.model.ScreensaverSettings
import com.example.data.model.UsbLibraryState
import com.example.data.model.UsbVideoItem
import com.example.data.preferences.AerialPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ScreensaverSession(
    val playlist: List<UsbVideoItem>,
    val startIndex: Int
)

class AerialViewModel(application: Application) : AndroidViewModel(application) {

    private val scanner = UsbVideoScanner(application.applicationContext)
    private val preferences = AerialPreferencesRepository(application.applicationContext)

    private val _libraryState = MutableStateFlow<UsbLibraryState>(UsbLibraryState.Empty)
    val libraryState: StateFlow<UsbLibraryState> = _libraryState.asStateFlow()

    val favoriteIds: StateFlow<Set<String>> = preferences.favoriteIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptySet()
    )

    val settings: StateFlow<ScreensaverSettings> = preferences.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScreensaverSettings()
    )

    val selectedFolder: StateFlow<String> = settings
        .map { it.selectedFolder.ifBlank { ALL_FOLDERS } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ALL_FOLDERS
        )

    private val _activeSession = MutableStateFlow<ScreensaverSession?>(null)
    val activeSession: StateFlow<ScreensaverSession?> = _activeSession.asStateFlow()

    val hasConfiguredSource: StateFlow<Boolean> = combine(
        preferences.usbTreeUri,
        preferences.individualVideoUris,
        preferences.customUrlVideos
    ) { tree, files, urls ->
        !tree.isNullOrBlank() || files.isNotEmpty() || urls.isNotEmpty()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = false
    )

    val customUrlCount: StateFlow<Int> = combine(
        preferences.customUrlVideos,
        _libraryState
    ) { urls, _ -> urls.size }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = 0
    )

    val availableFolders: StateFlow<List<String>> = _libraryState.map { state ->
        if (state !is UsbLibraryState.Ready) {
            emptyList()
        } else {
            val folders = state.videos.map { it.folderName }.distinct().sorted()
            listOf(ALL_FOLDERS) + folders
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val filteredVideos: StateFlow<List<UsbVideoItem>> = combine(
        _libraryState,
        selectedFolder
    ) { state, folder ->
        if (state !is UsbLibraryState.Ready) {
            emptyList()
        } else if (folder == ALL_FOLDERS) {
            state.videos
        } else {
            state.videos.filter { it.folderName == folder }.ifEmpty { state.videos }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val favoriteVideos: StateFlow<List<UsbVideoItem>> = combine(
        _libraryState,
        favoriteIds
    ) { state, ids ->
        if (state !is UsbLibraryState.Ready) emptyList()
        else state.videos.filter { it.id in ids }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        rescanUsbLibrary()
    }

    fun onUsbFolderSelected(uri: Uri) {
        viewModelScope.launch {
            preferences.setUsbTreeUri(uri.toString())
            preferences.setSelectedFolder(ALL_FOLDERS)
            rescanUsbLibrary()
        }
    }

    fun onVideoFilesSelected(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            preferences.addIndividualVideoUris(uris.map { it.toString() })
            rescanUsbLibrary()
        }
    }

    fun addVideoUrl(rawUrl: String, customTitle: String) {
        viewModelScope.launch {
            preferences.addCustomVideoUrl(rawUrl, customTitle)
            rescanUsbLibrary()
        }
    }

    fun clearCustomUrls() {
        viewModelScope.launch {
            preferences.clearCustomVideoUrls()
            rescanUsbLibrary()
        }
    }

    fun clearUsbSources() {
        viewModelScope.launch {
            preferences.clearAllSources()
            preferences.setSelectedFolder(ALL_FOLDERS)
            _libraryState.value = UsbLibraryState.Empty
        }
    }

    fun rescanUsbLibrary() {
        viewModelScope.launch {
            val treeUri = preferences.usbTreeUri.first()
            val fileUris = preferences.individualVideoUris.first()
            val urlVideos = preferences.customUrlVideos.first()
            if (treeUri.isNullOrBlank() && fileUris.isEmpty() && urlVideos.isEmpty()) {
                _libraryState.value = UsbLibraryState.Empty
                return@launch
            }

            _libraryState.value = UsbLibraryState.Scanning
            val localVideos = if (!treeUri.isNullOrBlank() || fileUris.isNotEmpty()) {
                scanner.scanSources(treeUri, fileUris).getOrElse { error ->
                    if (urlVideos.isEmpty()) {
                        _libraryState.value = UsbLibraryState.Error(
                            error.localizedMessage ?: "Unable to read the selected USB drive folder."
                        )
                        return@launch
                    } else {
                        emptyList()
                    }
                }
            } else {
                emptyList()
            }

            val combined = (localVideos + urlVideos).distinctBy { it.uriString }
            if (combined.isEmpty()) {
                _libraryState.value = UsbLibraryState.Error(
                    "No supported video files (.mp4, .mov, .mkv, .webm) found in the selected USB source."
                )
            } else {
                val label = combined.firstOrNull()?.folderName ?: "Library"
                _libraryState.value = UsbLibraryState.Ready(
                    videos = combined,
                    folderLabel = label
                )
            }
        }
    }

    fun selectFolder(folder: String) {
        viewModelScope.launch {
            preferences.setSelectedFolder(folder)
        }
    }

    fun toggleFavorite(videoId: String) {
        viewModelScope.launch {
            preferences.toggleFavorite(videoId)
        }
    }

    fun startScreensaverFromVideo(video: UsbVideoItem, sourceList: List<UsbVideoItem>) {
        if (sourceList.isEmpty()) return
        val shouldShuffle = settings.value.autoShuffle
        val playlist = if (shouldShuffle) {
            listOf(video) + sourceList.filterNot { it.id == video.id }.shuffled()
        } else {
            sourceList
        }
        val index = if (shouldShuffle) 0 else sourceList.indexOfFirst { it.id == video.id }.coerceAtLeast(0)
        _activeSession.value = ScreensaverSession(playlist = playlist, startIndex = index)
    }

    fun startScreensaver(sourceList: List<UsbVideoItem>, shuffle: Boolean) {
        if (sourceList.isEmpty()) return
        val playlist = if (shuffle || settings.value.autoShuffle) sourceList.shuffled() else sourceList
        _activeSession.value = ScreensaverSession(playlist = playlist, startIndex = 0)
    }

    fun exitScreensaver() {
        _activeSession.value = null
    }

    fun setAutoShuffle(enabled: Boolean) {
        viewModelScope.launch { preferences.setAutoShuffle(enabled) }
    }

    fun setPlayFavoritesOnly(enabled: Boolean) {
        viewModelScope.launch { preferences.setPlayFavoritesOnly(enabled) }
    }

    fun setLoopCurrent(enabled: Boolean) {
        viewModelScope.launch { preferences.setLoopCurrent(enabled) }
    }

    fun setShowClock(enabled: Boolean) {
        viewModelScope.launch { preferences.setShowClock(enabled) }
    }

    fun setShowDate(enabled: Boolean) {
        viewModelScope.launch { preferences.setShowDate(enabled) }
    }

    fun setShowVideoTitle(enabled: Boolean) {
        viewModelScope.launch { preferences.setShowVideoTitle(enabled) }
    }

    fun setOledDrift(enabled: Boolean) {
        viewModelScope.launch { preferences.setOledDrift(enabled) }
    }

    fun setEnableHdrColorMode(enabled: Boolean) {
        viewModelScope.launch { preferences.setEnableHdrColorMode(enabled) }
    }

    companion object {
        const val ALL_FOLDERS = "All"
    }
}
