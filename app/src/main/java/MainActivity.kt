package com.example.myprojectiguess

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.myprojectiguess.models.*
import com.example.myprojectiguess.ui.components.ExpandedPlayer
import com.example.myprojectiguess.ui.components.MiniPlayer
import com.example.myprojectiguess.ui.navigation.NavGraph
import com.example.myprojectiguess.ui.theme.MyProjectTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel(this)
        setContent {
            MusicApp()
        }
    }
}

fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            "music_channel",
            "Music Notifications",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Уведомления приложения"
            enableVibration(true)
            setShowBadge(true)
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }
}

fun showSystemNotification(context: Context, title: String, message: String) {
    val builder = NotificationCompat.Builder(context, "music_channel")
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(title)
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setDefaults(NotificationCompat.DEFAULT_ALL)

    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
        NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), builder.build())
    }
}

fun showMusicNotification(context: Context, trackName: String, artistName: String, isPlaying: Boolean) {
    val builder = NotificationCompat.Builder(context, "music_channel")
        .setSmallIcon(android.R.drawable.ic_media_play)
        .setContentTitle(if (isPlaying) "Сейчас играет 🎵" else "Музыка на паузе ⏸️")
        .setContentText("$trackName — $artistName")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setOngoing(isPlaying)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
        NotificationManagerCompat.from(context).notify(1001, builder.build())
    }
}

@Composable
fun MusicApp(
    authViewModel: AuthViewModel = viewModel(),
    musicViewModel: MusicViewModel = viewModel(),
    notificationsViewModel: NotificationsViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()

    var isLoggedIn by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        authViewModel.checkAutoLogin(context) {
            musicViewModel.setCurrentUser(authViewModel.currentUserEmail)
            isLoggedIn = true
        }
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    val artistsFromDb by musicViewModel.allArtists.collectAsState()
    val playlistsFromDb by musicViewModel.allPlaylists.collectAsState()
    val favoritesFromDb by musicViewModel.favoriteTracks.collectAsState()
    val recentlyPlayed by musicViewModel.recentlyPlayed.collectAsState()

    val artists = remember(artistsFromDb) {
        if (artistsFromDb.isEmpty()) {
            musicViewModel.initialArtists
        } else {
            artistsFromDb.map { entity ->
                val original = musicViewModel.initialArtists.find { it.name == entity.name }
                Artist(
                    name = entity.name,
                    note = entity.note,
                    tracks = original?.tracks ?: emptyList(),
                    imageEmoji = entity.imageEmoji,
                    imageRes = entity.imageRes
                )
            }
        }
    }

    val playlists = remember(playlistsFromDb) {
        playlistsFromDb.map { withTracks ->
            Playlist(
                id = withTracks.playlist.id,
                name = withTracks.playlist.name,
                description = withTracks.playlist.description,
                tracks = withTracks.tracks.map { it.title }
            )
        }
    }

    val favoriteTracks = remember(favoritesFromDb) {
        favoritesFromDb.map { it.trackName to musicViewModel.initialArtists.find { a -> a.name == it.artistName } }
    }

    LaunchedEffect(artistsFromDb) {
        if (artistsFromDb.isEmpty()) {
            musicViewModel.seedIfEmpty(musicViewModel.initialArtists)
        }
    }

    var showInAppBanner by remember { mutableStateOf(false) }
    var showExpandedPlayer by remember { mutableStateOf(false) }
    var bannerTitle by remember { mutableStateOf("") }
    var bannerMessage by remember { mutableStateOf("") }
    var bannerTrigger by remember { mutableIntStateOf(0) }
    val concerts = remember {
        mutableStateListOf(
            Concert("Odetari", "30 Июня", "Алматы", "Almaty Arena", "15 000 ₸"),
            Concert("Gone.Fludd", "17 Июля", "Алматы", "Almaty Arena", "12 000 ₸"),
            Concert("PHARAOH", "5 Августа", "Астана", "Barys Arena", "20 000 ₸"),
            Concert("Big Baby Tape", "22 Сентября", "Алматы", "Le Dome", "18 000 ₸")
        )
    }

    var profileImage by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(authViewModel.currentUserImagePath) {
        val path = authViewModel.currentUserImagePath
        if (path != null) {
            try {
                val bitmap = android.graphics.BitmapFactory.decodeFile(path)
                profileImage = bitmap
            } catch (e: Exception) {
                e.printStackTrace()
                profileImage = null
            }
        } else {
            profileImage = null
        }
    }

    LaunchedEffect(bannerTrigger) {
        if (bannerTrigger > 0) {
            showInAppBanner = true
            showSystemNotification(context, bannerTitle, bannerMessage)
            delay(3000)
            showInAppBanner = false
        }
    }

    LaunchedEffect(musicViewModel.currentlyPlayingTrack, musicViewModel.isPlaying) {
        musicViewModel.currentlyPlayingTrack?.let { track ->
            showMusicNotification(context, track, musicViewModel.currentlyPlayingArtist?.name ?: "Unknown", musicViewModel.isPlaying)
        } ?: run {
            NotificationManagerCompat.from(context).cancel(1001)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn && navController.currentBackStackEntry?.destination?.route == "auth") {
            navController.navigate("library") {
                popUpTo("auth") { inclusive = true }
            }
        }
    }

    MyProjectTheme(darkTheme = authViewModel.isDarkMode) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    bottomBar = {
                        if (isLoggedIn && currentRoute != "auth" && !showExpandedPlayer) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentRoute == "library" || currentRoute == "artist_detail" || currentRoute == "playlist_detail",
                                    onClick = { 
                                        navController.navigate("library") {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Text("🎵") },
                                    label = { Text("Library") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "concerts",
                                    onClick = { 
                                        navController.navigate("concerts") {
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Text("🎫") },
                                    label = { Text("Концерты") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "notifications",
                                    onClick = { 
                                        navController.navigate("notifications") {
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { 
                                        BadgedBox(badge = { if (notificationsViewModel.history.isNotEmpty()) Badge { Text(notificationsViewModel.history.size.toString()) } }) { 
                                            Text("🔔") 
                                        } 
                                    },
                                    label = { Text("Уведомл.") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "profile",
                                    onClick = { 
                                        navController.navigate("profile") {
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Text("👤") },
                                    label = { Text("Профиль") }
                                )
                            }
                        }
                    }
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        NavGraph(
                            navController = navController,
                            authViewModel = authViewModel,
                            musicViewModel = musicViewModel,
                            notificationsViewModel = notificationsViewModel,
                            isLoggedIn = isLoggedIn,
                            onLoginSuccess = {
                                musicViewModel.setCurrentUser(authViewModel.currentUserEmail)
                                isLoggedIn = true
                            },
                            onLogout = {
                                isLoggedIn = false
                                profileImage = null
                                authViewModel.logout(context)
                                musicViewModel.setCurrentUser(null)
                                musicViewModel.stopAudio()
                                notificationsViewModel.clear()
                                navController.navigate("auth") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            artists = artists,
                            playlists = playlists,
                            favoriteTracks = favoriteTracks,
                            artistsFromDb = artistsFromDb,
                            playlistsFromDb = playlistsFromDb,
                            concerts = concerts,
                            profileImage = profileImage,
                            onProfileImageChange = { 
                                profileImage = it
                                authViewModel.updateProfileImage(context, it)
                            },
                            onShowBanner = { title, msg ->
                                bannerTitle = title
                                bannerMessage = msg
                                bannerTrigger++
                            },
                            newReleases = musicViewModel.newReleases,
                            recommendedTracks = musicViewModel.recommendedTracks,
                            recentlyPlayed = recentlyPlayed
                        )
                    }

                    musicViewModel.currentlyPlayingTrack?.let { track ->
                        Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 90.dp)) {
                            MiniPlayer(
                                trackName = track,
                                artistName = musicViewModel.currentlyPlayingArtist?.name ?: "Unknown",
                                isPlaying = musicViewModel.isPlaying,
                                onTogglePlay = { musicViewModel.togglePlayPause() },
                                onClose = { 
                                    musicViewModel.stopAudio()
                                },
                                onClick = { showExpandedPlayer = true }
                            )
                        }
                    }

                    if (showExpandedPlayer) {
                        BackHandler {
                            showExpandedPlayer = false
                        }
                        musicViewModel.currentlyPlayingTrack?.let { track ->
                            ExpandedPlayer(
                                trackName = track,
                                artistName = musicViewModel.currentlyPlayingArtist?.name ?: "Unknown",
                                imageRes = musicViewModel.currentlyPlayingArtist?.imageRes,
                                isPlaying = musicViewModel.isPlaying,
                                currentPosition = musicViewModel.currentPosition,
                                duration = musicViewModel.trackDuration,
                                onTogglePlay = { musicViewModel.togglePlayPause() },
                                onNext = { musicViewModel.playNextTrack() },
                                onPrevious = { musicViewModel.playPreviousTrack() },
                                onSeek = { musicViewModel.seekTo(it) },
                                onDismiss = { showExpandedPlayer = false }
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = showInAppBanner,
                        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 40.dp, start = 16.dp, end = 16.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showInAppBanner = false },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            elevation = CardDefaults.cardElevation(8.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("🔔")
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(bannerTitle, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(bannerMessage, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
