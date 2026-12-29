package com.mohityadav.mohitmusic.youtube

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder

/** Public metadata search through the official YouTube Data API v3. */
data class YouTubeItem(
    val id: String,
    val title: String,
    val channel: String,
    val thumbnailUrl: String?,
    val duration: String? = null,
    val kind: String
)

class YouTubeApi(
    private val apiKey: String,
    private val client: OkHttpClient = OkHttpClient()
) {
    suspend fun search(query: String, kind: String = "video", maxResults: Int = 20): Result<List<YouTubeItem>> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext Result.failure(
            IllegalStateException("YouTube API key is not configured. Add YOUTUBE_API_KEY to local.properties or the build environment.")
        )
        if (query.isBlank()) return@withContext Result.success(emptyList())
        if (kind !in setOf("video", "channel", "playlist")) return@withContext Result.failure(
            IllegalArgumentException("Search type must be video, channel or playlist.")
        )
        runCatching {
            val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
            val url = "https://www.googleapis.com/youtube/v3/search?part=snippet&type=$kind&maxResults=${maxResults.coerceIn(1, 50)}&q=$encodedQuery&key=$encodedKey"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("YouTube API HTTP ${response.code}. Check API enablement, key restrictions and quota.")
                val json = JSONObject(response.body?.string() ?: "{}")
                val items = json.optJSONArray("items") ?: JSONArray()
                buildList {
                    for (i in 0 until items.length()) {
                        val item = items.optJSONObject(i) ?: continue
                        val idObject = item.optJSONObject("id") ?: continue
                        val id = when (kind) {
                            "video" -> idObject.optString("videoId")
                            "channel" -> idObject.optString("channelId")
                            else -> idObject.optString("playlistId")
                        }
                        if (id.isBlank()) continue
                        val snippet = item.optJSONObject("snippet") ?: JSONObject()
                        val thumbs = snippet.optJSONObject("thumbnails")
                        val thumb = thumbs?.optJSONObject("high")?.optString("url")
                            ?: thumbs?.optJSONObject("medium")?.optString("url")
                            ?: thumbs?.optJSONObject("default")?.optString("url")
                        add(YouTubeItem(
                            id = id,
                            title = snippet.optString("title", "Untitled"),
                            channel = snippet.optString("channelTitle", "YouTube"),
                            thumbnailUrl = thumb,
                            kind = kind
                        ))
                    }
                }
            }
        }
    }

    fun watchUrl(item: YouTubeItem): String = when (item.kind) {
        "playlist" -> "https://www.youtube.com/playlist?list=${item.id}"
        "channel" -> "https://www.youtube.com/channel/${item.id}"
        else -> "https://www.youtube.com/watch?v=${item.id}"
    }

    fun embedUrl(item: YouTubeItem): String? = when (item.kind) {
        "video" -> "https://www.youtube.com/embed/${item.id}"
        "playlist" -> "https://www.youtube.com/embed/videoseries?list=${item.id}"
        else -> null
    }

    fun isSupportedYouTubeUrl(raw: String): Boolean = runCatching {
        val uri = java.net.URI(raw.trim())
        val host = (uri.host ?: "").lowercase()
        (host == "youtube.com" || host.endsWith(".youtube.com") || host == "youtu.be") &&
            (uri.scheme == "https" || uri.scheme == "http")
    }.getOrDefault(false)
}
