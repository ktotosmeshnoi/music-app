package com.example.myprojectiguess.ui.screens

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myprojectiguess.models.Artist
import com.example.myprojectiguess.models.Playlist
import com.example.myprojectiguess.ui.utils.simpleVerticalScrollbar
import java.io.OutputStream

@Composable
fun ArtistDetailScreen(
    artist: Artist?, 
    playlists: List<Playlist>,
    favoriteTracks: List<Pair<String, Artist?>>,
    currentlyPlayingTrack: String?, // Добавлено
    onBack: () -> Unit, 
    onTrackPlay: (String) -> Unit,
    onAddToPlaylist: (String, Playlist) -> Unit,
    onToggleFavorite: (String, Artist?) -> Unit
) {
    if (artist == null) return
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var trackToPlaylist by remember { mutableStateOf<String?>(null) }

    if (trackToPlaylist != null) {
        AlertDialog(
            onDismissRequest = { trackToPlaylist = null },
            title = { Text("Добавить в плейлист") },
            text = {
                if (playlists.isEmpty()) {
                    Text("У вас пока нет плейлистов. Создайте их в библиотеке.")
                } else {
                    LazyColumn {
                        items(playlists) { playlist ->
                            TextButton(
                                onClick = {
                                    onAddToPlaylist(trackToPlaylist!!, playlist)
                                    trackToPlaylist = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(playlist.name, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { trackToPlaylist = null }) { Text("Закрыть") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            if (artist.imageRes != null) {
                Image(
                    painter = painterResource(id = artist.imageRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Затемнение поверх картинки, чтобы текст читался
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))
            }
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (artist.imageRes == null) {
                    Text(artist.imageEmoji, style = TextStyle(fontSize = 100.sp))
                }
                Text(artist.name, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = if(artist.imageRes != null) Color.White else Color.Unspecified)
                Text(artist.note, style = MaterialTheme.typography.titleMedium, color = if(artist.imageRes != null) Color.White.copy(alpha = 0.8f) else Color.Unspecified)
            }
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(16.dp)) {
                Text("⬅️", style = MaterialTheme.typography.headlineSmall, color = if(artist.imageRes != null) Color.White else Color.Unspecified)
            }

            if (artist.imageRes != null) {
                IconButton(
                    onClick = { saveImageToGallery(context, artist.imageRes, artist.name) },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                ) {
                    Text("📥", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                }
            }
        }
        
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(16.dp).simpleVerticalScrollbar(listState),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Треки", style = MaterialTheme.typography.headlineSmall)
                    if (artist.tracks.isNotEmpty()) {
                        Button(onClick = { onTrackPlay(artist.tracks.first()) }) {
                            Text("▶️ Play All")
                        }
                    }
                }
            }
            itemsIndexed(artist.tracks) { index, track ->
                val isCurrentlyPlaying = track == currentlyPlayingTrack
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrentlyPlaying) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else Color.Transparent
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = (index + 1).toString(),
                            modifier = Modifier.width(30.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isCurrentlyPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                track, 
                                style = MaterialTheme.typography.bodyLarge, 
                                fontWeight = if (isCurrentlyPlaying) FontWeight.Bold else FontWeight.Medium,
                                color = if (isCurrentlyPlaying) MaterialTheme.colorScheme.primary else Color.Unspecified
                            )
                            Text("Original Mix", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { trackToPlaylist = track }) {
                            Text("➕")
                        }
                        val isLiked = favoriteTracks.any { it.first == track && it.second?.name == artist.name }
                        IconButton(onClick = { onToggleFavorite(track, artist) }) {
                            Text(if (isLiked) "❤️" else "🤍")
                        }
                        IconButton(onClick = { onTrackPlay(track) }) {
                            Text(if (isCurrentlyPlaying) "⏸️" else "▶️")
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 4.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
            }
        }
    }
}

fun saveImageToGallery(context: Context, resId: Int, fileName: String) {
    try {
        val bitmap = BitmapFactory.decodeResource(context.resources, resId)
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.jpg")
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
            }
        }

        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        if (uri != null) {
            context.contentResolver.openOutputStream(uri).use { outputStream ->
                if (outputStream != null) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                    Toast.makeText(context, "Изображение сохранено в Галерею", Toast.LENGTH_SHORT).show()
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Ошибка при сохранении", Toast.LENGTH_SHORT).show()
    }
}
