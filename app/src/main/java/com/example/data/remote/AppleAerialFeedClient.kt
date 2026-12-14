package com.example.data.remote

import com.example.data.model.AerialAsset
import com.example.data.model.AerialCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

class AppleAerialFeedClient(
    private val httpClient: OkHttpClient = defaultHttpClient()
) {
    suspend fun fetchCatalog(): Result<List<AerialAsset>> = withContext(Dispatchers.IO) {
        val errors = mutableListOf<String>()

        // 1. Try direct JSON endpoints (both v2 object format and legacy AutumnResources array format)
        for (endpoint in JSON_ENDPOINTS) {
            try {
                val request = Request.Builder()
                    .url(endpoint)
                    .header("User-Agent", "SkydriftAndroid/1.0")
                    .header("Accept", "application/json")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("HTTP ${response.code}")
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) {
                        throw IOException("Empty response")
                    }
                    val parsed = parseEntriesJson(body)
                    if (parsed.isNotEmpty()) {
                        return@withContext Result.success(parsed)
                    } else {
                        throw IOException("No playable streams parsed")
                    }
                }
            } catch (t: Throwable) {
                errors.add("$endpoint -> ${t.javaClass.simpleName}: ${t.message}")
            }
        }

        // 2. Try Apple's newer resources.tar archive and extract entries.json in pure Kotlin
        for (tarUrl in TAR_ENDPOINTS) {
            try {
                val request = Request.Builder()
                    .url(tarUrl)
                    .header("User-Agent", "SkydriftAndroid/1.0")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("HTTP ${response.code}")
                    }
                    val bytes = response.body?.bytes() ?: throw IOException("Empty tar body")
                    val jsonText = extractEntriesJsonFromTar(bytes)
                        ?: throw IOException("entries.json not found in archive")
                    val parsed = parseEntriesJson(jsonText)
                    if (parsed.isNotEmpty()) {
                        return@withContext Result.success(parsed)
                    } else {
                        throw IOException("No playable streams in archive")
                    }
                }
            } catch (t: Throwable) {
                errors.add("$tarUrl -> ${t.javaClass.simpleName}: ${t.message}")
            }
        }

        val summary = errors.lastOrNull() ?: "Unable to connect to Apple Aerial catalog"
        Result.failure(IOException("Could not reach Apple Aerial servers ($summary)"))
    }

    /**
     * Parses both known Apple Aerial JSON schemas:
     * - v2 Object schema: { "assets": [ { "id", "accessibilityLabel", "url-1080-H264", ... } ] }
     * - v1 Array schema (AutumnResources): [ { "id", "assets": [ { "id", "accessibilityLabel", "url", ... } ] } ]
     */
    internal fun parseEntriesJson(rawJson: String): List<AerialAsset> {
        val trimmed = rawJson.trimStart()
        return if (trimmed.startsWith("[")) {
            parseLegacyArraySchema(JSONArray(trimmed))
        } else {
            val root = JSONObject(trimmed)
            val assetsArray = root.optJSONArray("assets") ?: return emptyList()
            parseAssetsArray(assetsArray)
        }
    }

    private fun parseLegacyArraySchema(batches: JSONArray): List<AerialAsset> {
        val result = mutableListOf<AerialAsset>()
        for (b in 0 until batches.length()) {
            val batch = batches.optJSONObject(b) ?: continue
            val assetsArray = batch.optJSONArray("assets") ?: continue
            result.addAll(parseAssetsArray(assetsArray))
        }
        return result.distinctBy { it.id }
    }

    private fun parseAssetsArray(assetsArray: JSONArray): List<AerialAsset> {
        val result = mutableListOf<AerialAsset>()
        for (i in 0 until assetsArray.length()) {
            val obj = assetsArray.optJSONObject(i) ?: continue
            val id = obj.optString("id").ifBlank { continue }
            val label = obj.optString("accessibilityLabel")
                .ifBlank { obj.optString("name") }
                .ifBlank { "Aerial View ${i + 1}" }
            val shotId = obj.optString("shotID").ifBlank { obj.optString("timeOfDay") }

            val legacyUrl = normalizeUrl(obj.optString("url"))
            val url1080H264 = normalizeUrl(obj.optString("url-1080-H264")) ?: legacyUrl
            val url1080Sdr = normalizeUrl(obj.optString("url-1080-SDR"))
            val url4kSdr = normalizeUrl(obj.optString("url-4K-SDR"))
            val url4kHdr = normalizeUrl(obj.optString("url-4K-HDR"))

            if (url1080H264 == null && url1080Sdr == null && url4kSdr == null && url4kHdr == null) {
                continue
            }

            val poiMap = mutableMapOf<Long, String>()
            val poiObj = obj.optJSONObject("pointsOfInterest")
            if (poiObj != null) {
                val keys = poiObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val sec = key.toLongOrNull() ?: continue
                    val value = poiObj.optString(key)
                    if (value.isNotBlank()) {
                        poiMap[sec] = value
                    }
                }
            }

            val category = classifyCategory(label, poiMap.values.joinToString(" "))
            result.add(
                AerialAsset(
                    id = id,
                    title = cleanTitle(label),
                    category = category,
                    shotId = shotId,
                    url1080H264 = url1080H264,
                    url1080Sdr = url1080Sdr,
                    url4kSdr = url4kSdr,
                    url4kHdr = url4kHdr,
                    pointsOfInterest = poiMap.toSortedMap()
                )
            )
        }
        return result.distinctBy { it.id }
    }

    /**
     * Minimal pure-Kotlin POSIX tar reader to extract entries.json from Apple's resources.tar.
     */
    private fun extractEntriesJsonFromTar(tarBytes: ByteArray): String? {
        val stream = ByteArrayInputStream(tarBytes)
        val header = ByteArray(512)
        while (true) {
            val read = readFully(stream, header)
            if (read < 512) break
            if (header.all { it == 0.toByte() }) break

            val name = header.copyOfRange(0, 100)
                .takeWhile { it != 0.toByte() }
                .toByteArray()
                .toString(Charsets.UTF_8)
                .trim()

            val sizeOctal = header.copyOfRange(124, 136)
                .takeWhile { it != 0.toByte() && it != ' '.code.toByte() }
                .toByteArray()
                .toString(Charsets.US_ASCII)
                .trim()

            val fileSize = sizeOctal.toLongOrNull(8) ?: 0L
            val paddedSize = ((fileSize + 511L) / 512L) * 512L

            if (name.endsWith("entries.json") && fileSize > 0 && fileSize < 20_000_000L) {
                val content = ByteArray(fileSize.toInt())
                val got = readFully(stream, content)
                if (got == content.size) {
                    return content.toString(Charsets.UTF_8)
                }
            }

            var toSkip = paddedSize
            while (toSkip > 0) {
                val skipped = stream.skip(toSkip)
                if (skipped <= 0) break
                toSkip -= skipped
            }
        }
        return null
    }

    private fun readFully(stream: ByteArrayInputStream, buffer: ByteArray): Int {
        var total = 0
        while (total < buffer.size) {
            val r = stream.read(buffer, total, buffer.size - total)
            if (r == -1) break
            total += r
        }
        return total
    }

    private fun normalizeUrl(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty() || trimmed == "null") return null
        return trimmed
    }

    private fun cleanTitle(raw: String): String {
        return raw.replace("_", " ").replace(Regex("\\s+"), " ").trim()
    }

    private fun classifyCategory(title: String, captions: String): AerialCategory {
        val text = "$title $captions".lowercase()
        return when {
            listOf("space", "earth", "orbit", "station", "aurora", "atmosphere", "korea", "sahara", "iran", "italy", "caribbean").any { text.contains(it) } &&
                listOf("space", "orbit", "station", "iss", "aurora", "planet", "horizon", "miles above").any { text.contains(it) } -> AerialCategory.SPACE
            listOf("dolphin", "jellyfish", "whale", "kelp", "coral", "sea", "ocean", "reef", "underwater", "shark", "seal", "turtle", "barracuda", "tahiti", "palau").any { text.contains(it) } -> AerialCategory.OCEAN
            listOf("new york", "san francisco", "london", "hong kong", "dubai", "los angeles", "tokyo", "city", "downtown", "bridge", "bay", "skyline", "manhattan", "golden gate", "china").any { text.contains(it) } -> AerialCategory.CITY
            listOf("desert", "dune", "canyon", "sand", "liwa", "arizona", "utah", "red rock", "valley").any { text.contains(it) } -> AerialCategory.DESERT
            listOf("mountain", "forest", "waterfall", "glacier", "ice", "greenland", "iceland", "alaska", "hawaii", "patagonia", "yosemite", "scotland", "tahoe", "river", "coast", "cliffs", "island").any { text.contains(it) } -> AerialCategory.NATURE
            else -> AerialCategory.EARTH
        }
    }

    companion object {
        private val JSON_ENDPOINTS = listOf(
            "https://sylvan.apple.com/Aerials/2x/entries.json",
            "https://a1.phobos.apple.com/us/r1000/000/Features/atv/AutumnResources/videos/entries.json",
            "http://a1.phobos.apple.com/us/r1000/000/Features/atv/AutumnResources/videos/entries.json"
        )

        private val TAR_ENDPOINTS = listOf(
            "https://sylvan.apple.com/Aerials/resources.tar",
            "http://sylvan.apple.com/Aerials/resources.tar"
        )

        private fun defaultHttpClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }
    }
}
