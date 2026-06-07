package com.example.myprojectiguess.ui.navigation

import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.myprojectiguess.*
import com.example.myprojectiguess.models.*
import com.example.myprojectiguess.data.ArtistEntity
import com.example.myprojectiguess.data.PlaylistEntity
import com.example.myprojectiguess.ui.screens.*

@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    musicViewModel: MusicViewModel,
    notificationsViewModel: NotificationsViewModel,
    isLoggedIn: Boolean,
    onLoginSuccess: () -> Unit,
    onLogout: () -> Unit,
    artists: List<Artist>,
    playlists: List<Playlist>,
    favoriteTracks: List<Pair<String, Artist?>>,
    artistsFromDb: List<com.example.myprojectiguess.data.ArtistEntity>,
    playlistsFromDb: List<com.example.myprojectiguess.data.PlaylistWithTracks>,
    concerts: MutableList<Concert>,
    profileImage: Bitmap?,
    onProfileImageChange: (Bitmap?) -> Unit,
    onShowBanner: (String, String) -> Unit,
    newReleases: List<Pair<String, Artist?>> = emptyList(),
    recommendedTracks: List<Pair<String, Artist?>> = emptyList(),
    recentlyPlayed: List<Pair<String, Artist?>> = emptyList()
) {
    val context = LocalContext.current
    var searchInitialName by remember { mutableStateOf("") }
    var selectedArtist by remember { mutableStateOf<Artist?>(null) }
    var selectedPlaylist by remember { mutableStateOf<Playlist?>(null) }
    var selectedPlaylistIndex by remember { mutableIntStateOf(-1) }

    NavHost(
        navController = navController,
        startDestination = "auth"
    ) {
        composable("auth") {
            AuthScreen(
                viewModel = authViewModel,
                onLoginSuccess = { _ ->
                    onLoginSuccess()
                }
            )
        }
        composable("library") {
            MainScreen(
                artists = artists,
                playlists = playlists,
                favoriteTracks = favoriteTracks,
                newReleases = newReleases,
                recommendedTracks = recommendedTracks,
                recentlyPlayed = recentlyPlayed,
                onAddClick = { name ->
                    searchInitialName = name
                    navController.navigate("add")
                },
                onAddPlaylist = { name, desc ->
                    musicViewModel.addPlaylist(name, desc)
                },
                onArtistClick = { artist ->
                    selectedArtist = artist
                    navController.navigate("artist_detail")
                },
                onPlaylistClick = { playlist, index ->
                    selectedPlaylist = playlist
                    selectedPlaylistIndex = index
                    navController.navigate("playlist_detail")
                },
                onDeleteArtist = { artist ->
                    val entity = artistsFromDb.find { it.name == artist.name }
                    if (entity != null) {
                        musicViewModel.deleteArtist(entity)
                    }
                    val title = "Удаление"
                    val msg = "Исполнитель ${artist.name} удален"
                    notificationsViewModel.addNotification(title, msg)
                    onShowBanner(title, msg)
                },
                onDeletePlaylist = { playlist ->
                    val withTracks = playlistsFromDb.find { it.playlist.id == playlist.id }
                    if (withTracks != null) {
                        musicViewModel.deletePlaylist(withTracks.playlist)
                    }
                    val title = "Удаление"
                    val msg = "Плейлист ${playlist.name} удален"
                    notificationsViewModel.addNotification(title, msg)
                    onShowBanner(title, msg)
                },
                onTrackPlay = { track, artist ->
                    artist?.let { musicViewModel.playAudio(track, it) }
                }
            )
        }
        composable("artist_detail") {
            ArtistDetailScreen(
                artist = selectedArtist,
                playlists = playlists,
                favoriteTracks = favoriteTracks,
                currentlyPlayingTrack = musicViewModel.currentlyPlayingTrack,
                onBack = { navController.popBackStack() },
                onTrackPlay = { track ->
                    selectedArtist?.let { musicViewModel.playAudio(track, it) }
                },
                onAddToPlaylist = { track, playlist ->
                    selectedArtist?.let { artist ->
                        musicViewModel.addTrackToPlaylist(track, artist.name, playlist.id)
                    }
                },
                onToggleFavorite = { track, artist ->
                    musicViewModel.toggleFavorite(track, artist?.name ?: "")
                }
            )
        }
        composable("playlist_detail") {
            PlaylistDetailScreen(
                playlist = selectedPlaylist,
                onBack = { navController.popBackStack() },
                onTrackPlay = { track ->
                    val artist = musicViewModel.initialArtists.find { it.tracks.contains(track) }
                    if (artist != null) {
                        musicViewModel.playAudio(track, artist)
                    }
                },
                onRemoveTrack = { trackIndex ->
                    selectedPlaylist?.let { p ->
                        val withTracks = playlistsFromDb[selectedPlaylistIndex]
                        val trackEntity = withTracks.tracks[trackIndex]
                        musicViewModel.removeTrackFromPlaylist(trackEntity.id)
                    }
                }
            )
        }
        composable("add") {
            AddScreen(
                initialName = searchInitialName,
                onSave = { name, note ->
                    if (name.isNotBlank()) {
                        musicViewModel.addArtist(name, note)
                        val title = "Добавлен артист"
                        val msg = "Вы добавили: $name"
                        notificationsViewModel.addNotification(title, msg)
                        onShowBanner(title, msg)
                    }
                    searchInitialName = ""
                    navController.navigate("library") {
                        popUpTo("library") { inclusive = true }
                    }
                },
                onBack = {
                    searchInitialName = ""
                    navController.popBackStack()
                }
            )
        }
        composable("concerts") {
            ConcertsScreen(
                concerts = concerts,
                onRemindToggle = { index ->
                    val c = concerts[index]
                    val newState = !c.isReminded
                    concerts[index] = c.copy(isReminded = newState)
                    if (newState) {
                        val title = "Напоминание"
                        val msg = "Напоминание о концерте ${c.artistName} установлено!"
                        notificationsViewModel.addNotification(title, msg)
                        onShowBanner(title, msg)
                    }
                }
            )
        }
        composable("notifications") {
            NotificationsScreen(notificationsViewModel.history)
        }
        composable("profile") {
            ProfileScreen(
                isDarkMode = authViewModel.isDarkMode,
                onThemeToggle = { authViewModel.toggleTheme(context, it) },
                profileName = authViewModel.currentUserName,
                onNameChange = { authViewModel.updateProfile(context, it, authViewModel.currentUserBio) },
                profileBio = authViewModel.currentUserBio,
                onBioChange = { authViewModel.updateProfile(context, authViewModel.currentUserName, it) },
                profileImage = profileImage,
                onImageChange = onProfileImageChange,
                playlists = playlists,
                notifications = notificationsViewModel.history,
                onLogout = onLogout,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
