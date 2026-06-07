package com.example.myprojectiguess.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myprojectiguess.models.Artist
import com.example.myprojectiguess.models.Playlist
import com.example.myprojectiguess.ui.utils.simpleVerticalScrollbar

@Composable
fun MainScreen(
    artists: List<Artist>,
    playlists: List<Playlist>,
    favoriteTracks: List<Pair<String, Artist?>>,
    newReleases: List<Pair<String, Artist?>> = emptyList(),
    recommendedTracks: List<Pair<String, Artist?>> = emptyList(),
    recentlyPlayed: List<Pair<String, Artist?>> = emptyList(),
    onAddClick: (String) -> Unit,
    onAddPlaylist: (String, String) -> Unit,
    onArtistClick: (Artist) -> Unit,
    onPlaylistClick: (Playlist, Int) -> Unit,
    onDeleteArtist: (Artist) -> Unit,
    onDeletePlaylist: (Playlist) -> Unit,
    onTrackPlay: (String, Artist?) -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var newPlaylistDesc by remember { mutableStateOf("") }
    var showFavorites by remember { mutableStateOf(false) }
    
    var itemToDelete by remember { mutableStateOf<Any?>(null) }
    
    val listState = rememberLazyListState()

    val filteredArtists = if (searchText.isBlank()) artists else artists.filter {
        it.name.contains(searchText, true) || 
        it.note.contains(searchText, true) ||
        it.tracks.any { track -> track.contains(searchText, true) }
    }
    val filteredPlaylists = if (searchText.isBlank()) playlists else playlists.filter {
        it.name.contains(searchText, true) || 
        it.description.contains(searchText, true) ||
        it.tracks.any { track -> track.contains(searchText, true) }
    }

    if (showPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showPlaylistDialog = false },
            title = { Text("Новый плейлист") },
            text = {
                Column {
                    OutlinedTextField(value = newPlaylistName, onValueChange = { newPlaylistName = it }, label = { Text("Название") })
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = newPlaylistDesc, onValueChange = { newPlaylistDesc = it }, label = { Text("Описание") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newPlaylistName.isNotBlank()) {
                        onAddPlaylist(newPlaylistName, newPlaylistDesc)
                        newPlaylistName = ""
                        newPlaylistDesc = ""
                        showPlaylistDialog = false
                    }
                }) { Text("Создать") }
            },
            dismissButton = { TextButton(onClick = { showPlaylistDialog = false }) { Text("Отмена") } }
        )
    }

    if (itemToDelete != null) {
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Удаление") },
            text = { 
                val name = when(val item = itemToDelete) {
                    is Artist -> item.name
                    is Playlist -> item.name
                    else -> ""
                }
                Text("Вы уверены, что хотите удалить '$name'?") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        val item = itemToDelete
                        if (item is Artist) onDeleteArtist(item)
                        if (item is Playlist) onDeletePlaylist(item)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Удалить") }
            },
            dismissButton = { TextButton(onClick = { itemToDelete = null }) { Text("Отмена") } }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).padding(top = 40.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (showFavorites) "❤️ Избранное" else "🎵 Моя Библиотека", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Row {
                    IconButton(onClick = { showFavorites = !showFavorites }) { Text(if (showFavorites) "📚" else "❤️") }
                    IconButton(onClick = { showPlaylistDialog = true }) { Text("📁+", style = MaterialTheme.typography.headlineSmall) }
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Поиск (артист, плейлист, трек) 🔍") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    if (searchText.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { searchText = "" }) { Text("❌") }
                            IconButton(onClick = { onAddClick(searchText) }) { Text("➕") }
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape
            )
            Spacer(Modifier.height(16.dp))
            
            if (showFavorites) {
                if (favoriteTracks.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("У вас пока нет любимых треков ❤️", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(favoriteTracks.filter { it.first.contains(searchText, true) || it.second?.name?.contains(searchText, true) == true }) { (track, artist) ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                                onClick = { onTrackPlay(track, artist) }
                            ) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("❤️", modifier = Modifier.padding(end = 12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(track, fontWeight = FontWeight.Bold)
                                        Text(artist?.name ?: "Unknown", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text("▶️")
                                }
                            }
                        }
                    }
                }
            } else if (filteredArtists.isEmpty() && filteredPlaylists.isEmpty() && searchText.isNotBlank()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Ничего не найдено по запросу '$searchText' 😔")
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { onAddClick(searchText) }) {
                            Text("Добавить артиста '$searchText'")
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().simpleVerticalScrollbar(listState),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (searchText.isBlank()) {
                        item {
                            Text("✨ Новые релизы", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(newReleases) { (track, artist) ->
                                    RecommendationCard(track, artist, onTrackPlay)
                                }
                            }
                        }
                        item {
                            Text("🔥 Рекомендации", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(recommendedTracks) { (track, artist) ->
                                    RecommendationCard(track, artist, onTrackPlay)
                                }
                            }
                        }
                    }

                    if (searchText.isBlank() && recentlyPlayed.isNotEmpty()) {
                        item {
                            Text("🕒 Недавние", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(recentlyPlayed) { (track, artist) ->
                                    RecommendationCard(track, artist, onTrackPlay)
                                }
                            }
                        }
                    }

                    if (filteredPlaylists.isNotEmpty()) {
                        item { Text("Плейлисты", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) }
                        itemsIndexed(filteredPlaylists) { index, playlist ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), 
                                onClick = { onPlaylistClick(playlist, index) },
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(56.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("📂", fontSize = 28.sp)
                                        }
                                    }
                                    Spacer(Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(playlist.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        if (playlist.description.isNotBlank()) {
                                            Text(playlist.description, style = MaterialTheme.typography.bodySmall, maxLines = 1, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f))
                                        }
                                        Text("${playlist.tracks.size} треков", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                                    }
                                    IconButton(onClick = { itemToDelete = playlist }) {
                                        Text("🗑️", modifier = Modifier.alpha(0.4f))
                                    }
                                }
                            }
                        }
                    }
                    if (filteredArtists.isNotEmpty()) {
                        item { Text("Артисты", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)) }
                        items(filteredArtists) { artist ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                onClick = { onArtistClick(artist) },
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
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
                                        } else {
                                            Text(artist.imageEmoji, style = MaterialTheme.typography.headlineSmall)
                                        }
                                    }
                                    Spacer(Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(artist.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        if (artist.note.isNotBlank()) {
                                            Text(artist.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { itemToDelete = artist }) {
                                        Text("🗑️", modifier = Modifier.alpha(0.4f))
                                    }
                                    Text("⟩", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), modifier = Modifier.padding(end = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecommendationCard(
    track: String,
    artist: Artist?,
    onTrackPlay: (String, Artist?) -> Unit
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable { onTrackPlay(track, artist) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (artist?.imageRes != null) {
                    Image(
                        painter = painterResource(id = artist.imageRes),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(artist?.imageEmoji ?: "🎵", fontSize = 48.sp)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("▶️", fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                track,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                artist?.name ?: "Unknown",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
