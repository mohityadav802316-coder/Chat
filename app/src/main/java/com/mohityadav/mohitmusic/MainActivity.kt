package com.mohityadav.mohitmusic

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.compose.AsyncImage
import com.mohityadav.mohitmusic.engine.PlaybackService
import com.mohityadav.mohitmusic.youtube.YouTubeApi
import com.mohityadav.mohitmusic.youtube.YouTubeItem
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var controller by mutableStateOf<MediaController?>(null)
    private val pickAudio = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            runCatching { contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            controller?.setMediaItem(MediaItem.Builder().setUri(it).setMediaMetadata(MediaMetadata.Builder().setTitle(it.lastPathSegment ?: "Local audio").build()).build())
            controller?.prepare(); controller?.play()
        }
    }
    override fun onStart() {
        super.onStart()
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        future.addListener({ controller = runCatching { future.get() }.getOrNull() }, mainExecutor)
    }
    override fun onStop() { controller?.release(); controller = null; super.onStop() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MohitMusicApp(onPick = { pickAudio.launch(arrayOf("audio/*")) }, player = controller) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MohitMusicApp(onPick: () -> Unit, player: MediaController?) {
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    var query by remember { mutableStateOf("") }
    var searchKind by remember { mutableStateOf("video") }
    var results by remember { mutableStateOf(emptyList<YouTubeItem>()) }
    var selected by remember { mutableStateOf<YouTubeItem?>(null) }
    var status by remember { mutableStateOf("Search public YouTube videos, channels or playlists, or open local audio.") }
    var tab by remember { mutableStateOf("Home") }
    var busy by remember { mutableStateOf(false) }
    val api = remember { YouTubeApi(BuildConfig.YOUTUBE_API_KEY) }
    val title = player?.currentMediaItem?.mediaMetadata?.title?.toString() ?: "Nothing playing"
    MaterialTheme(colorScheme = darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFFB8F36B), background = androidx.compose.ui.graphics.Color(0xFF090B0A), surface = androidx.compose.ui.graphics.Color(0xFF151916))) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background, bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                listOf("Home" to Icons.Default.Home, "Search" to Icons.Default.Search, "Library" to Icons.Default.LibraryMusic, "Settings" to Icons.Default.Settings).forEach { (name, icon) ->
                    NavigationBarItem(selected = tab == name, onClick = { tab = name }, icon = { Icon(icon, null) }, label = { Text(name) })
                }
            }
        }) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Spacer(Modifier.height(12.dp))
                    Text("MOHIT MUSIC", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Text("Music library + YouTube discovery", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                item {
                    OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search YouTube") }, leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(16.dp), singleLine = true,
                        trailingIcon = { IconButton(enabled = !busy, onClick = {
                            scope.launch {
                                busy = true; selected = null; status = "Searching YouTube…"
                                val response = api.search(query, searchKind)
                                results = response.getOrDefault(emptyList())
                                status = response.exceptionOrNull()?.message ?: "${results.size} ${searchKind}(s) found"
                                busy = false
                            }
                        }) { if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Icon(Icons.Default.ArrowForward, "Search") } })
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("video" to "Videos", "channel" to "Channels", "playlist" to "Playlists").forEach { (value, label) ->
                            FilterChip(selected = searchKind == value, onClick = { searchKind = value; results = emptyList(); selected = null }, label = { Text(label) })
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(onClick = onPick, modifier = Modifier.weight(1f)) { Icon(Icons.Default.FolderOpen, null); Spacer(Modifier.width(5.dp)); Text("Open audio") }
                        OutlinedButton(onClick = { player?.pause() }, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Pause, null); Spacer(Modifier.width(5.dp)); Text("Pause") }
                    }
                }
                item { Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                selected?.let { chosen ->
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(10.dp)) {
                                Text("YOUTUBE PLAYER", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(8.dp))
                                YouTubeEmbeddedPlayer(chosen)
                                Spacer(Modifier.height(8.dp))
                                Text(chosen.title, fontWeight = FontWeight.SemiBold)
                                Text(chosen.channel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Playback is provided by YouTube's embedded player.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                item { Text(if (tab == "Home") "Discover" else tab, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                items(results, key = { "${it.kind}:${it.id}" }) { item ->
                    Card(modifier = Modifier.fillMaxWidth().clickable {
                        if (item.kind == "video" || item.kind == "playlist") selected = item
                        else runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(api.watchUrl(item)))) }
                    }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (item.thumbnailUrl != null) AsyncImage(model = item.thumbnailUrl, contentDescription = "${item.title} thumbnail", modifier = Modifier.size(width = 104.dp, height = 68.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.title, fontWeight = FontWeight.SemiBold, maxLines = 2)
                                Text(item.channel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(item.kind.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = {
                                if (item.kind == "video" || item.kind == "playlist") selected = item
                                else runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(api.watchUrl(item)))) }
                            }) { Icon(if (item.kind == "channel") Icons.Default.OpenInNew else Icons.Default.PlayArrow, "Open ${item.kind}") }
                        }
                    }
                }
                item {
                    player?.let { p ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) { Text("LOCAL / AUTHORIZED AUDIO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary); Text(title, maxLines = 1) }
                                IconButton(onClick = { if (p.isPlaying) p.pause() else p.play() }) { Icon(if (p.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play or pause") }
                                IconButton(onClick = { p.seekToNextMediaItem() }) { Icon(Icons.Default.SkipNext, "Next") }
                            }
                        }
                    }
                }
                item { Text("YouTube audio is not extracted. Use YouTube's embedded player for YouTube content; background audio is for local files and authorized direct audio sources.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                item { Spacer(Modifier.height(10.dp)); Text("Mohityadav • v1.1.0", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}
