package com.mohityadav.mohitmusic

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.mohityadav.mohitmusic.youtube.YouTubeItem

/** Official YouTube embedded playback; this does not extract or detach audio streams. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeEmbeddedPlayer(item: YouTubeItem, modifier: Modifier = Modifier) {
    val embedUrl = when (item.kind) {
        "playlist" -> "https://www.youtube.com/embed/videoseries?list=${item.id}"
        "video" -> "https://www.youtube.com/embed/${item.id}"
        else -> return
    }
    AndroidView(
        modifier = modifier.fillMaxWidth().aspectRatio(16f / 9f),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = true
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                setBackgroundColor(android.graphics.Color.BLACK)
                loadUrl(embedUrl)
            }
        },
        update = { view -> if (view.url != embedUrl) view.loadUrl(embedUrl) }
    )
}
