package com.example.myprojectiguess.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myprojectiguess.models.Playlist
import com.example.myprojectiguess.ui.utils.simpleVerticalScrollbar

@Composable
fun PlaylistDetailScreen(
    playlist: Playlist?,
    onBack: () -> Unit,
    onTrackPlay: (String) -> Unit,
    onRemoveTrack: (Int) -> Unit
) {
    if (playlist == null) return
    val listState = rememberLazyListState()

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("📂", style = TextStyle(fontSize = 60.sp))
                Text(playlist.name, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                if (playlist.description.isNotBlank()) {
                    Text(playlist.description, style = MaterialTheme.typography.titleMedium)
                }
            }
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(16.dp)) {
                Text("⬅️", style = MaterialTheme.typography.headlineSmall)
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(16.dp).simpleVerticalScrollbar(listState),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (playlist.tracks.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Text("В плейлисте пока нет треков", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Треки (${playlist.tracks.size})", style = MaterialTheme.typography.headlineSmall)
                        Button(onClick = { 
                            if(playlist.tracks.isNotEmpty()) {
                                onTrackPlay(playlist.tracks.shuffled().first())
                            }
                        }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                            Text("🔀 Shuffle")
                        }
                    }
                }
                itemsIndexed(playlist.tracks) { index, track ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                modifier = Modifier.width(30.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(track, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            IconButton(onClick = { onRemoveTrack(index) }) {
                                Text("❌")
                            }
                            IconButton(onClick = { onTrackPlay(track) }) {
                                Text("▶️")
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 4.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                }
            }
        }
    }
}
