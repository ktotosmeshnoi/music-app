package com.example.myprojectiguess

import android.app.Application
import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myprojectiguess.R
import com.example.myprojectiguess.data.AppDatabase
import com.example.myprojectiguess.data.ArtistEntity
import com.example.myprojectiguess.data.FavoriteEntity
import com.example.myprojectiguess.data.PlaylistEntity
import com.example.myprojectiguess.data.PlaylistWithTracks
import com.example.myprojectiguess.data.TrackEntity
import com.example.myprojectiguess.models.Artist
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MusicViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val artistDao = database.artistDao()
    private val playlistDao = database.playlistDao()
    private val trackDao = database.trackDao()
    private val favoriteDao = database.favoriteDao()

    val initialArtists = listOf(
        Artist("Odetari", "Hyperpop & rap", listOf("NARCISSISTIC PERSONALITY DISORDER", "You're too slow", "HYPNOTIC DATA", "LOOK DON'T TOUCH", "Functioning Alcoholic", "KEEP UP", "WET DREAMS", "HEAVY LOVE" ), "⚡", R.drawable.img),
        Artist("Gone.Fludd", "Glam Go!", listOf("САХАРНЫЙ ЧЕЛОВЕК", "МАМБЛ", "КУБИК ЛЬДА", "Проснулся в темноте", "Пацаны II",), "🥤", R.drawable.img_5),
        Artist("Eminem", "Legendary Rapper", listOf("Lose Yourself", "Stan", "Without Me", "The Real Slim Shady", "Mockingbird", "Rap God", "Not Afraid", "Venom"), "🎤", R.drawable.img_1),
        Artist("PHARAOH", "Dead Dynasty", listOf("Black Siemens", "5 минут назад", "Дико например", "На луне", "Одним целым", "Лалипап", "Смарт", "Козловский"), "💀", R.drawable.img_16),
        Artist("Kizaru", "Haunted Family", listOf("Дежавю", "На моем счету", "Рехаб", "Если бы я был тобой", "Message", "Зеркало", "Негодяй", "Группа крови"), "💎", R.drawable.img_17),
        Artist("Big Baby Tape", "Benzo Gang", listOf("Gimme the Loot", "Hokage", "Trap Luv", "Brigada", "Dragonborn", "Verratti", "Surname", "Million"), "💰", R.drawable.img_18),
        Artist("The Weeknd", "XO Records", listOf("Blinding Lights", "Starboy", "Save Your Tears", "The Hills", "Die For You", "Can't Feel My Face", "Call Out My Name", "Heartless"), "🌅", R.drawable.img_19),
        Artist("Drake", "OVO Sound", listOf("God's Plan", "Hotline Bling", "One Dance", "In My Feelings", "Passionfruit", "Nice For What", "Toosie Slide", "Laugh Now Cry Later"), "🦉", R.drawable.img_20),
        Artist("Billie Eilish", "Dark Pop", listOf("bad guy", "lovely", "everything i wanted", "ocean eyes", "happier than ever", "birds of a feather", "lunch", "chihiro"), "🥑", R.drawable.img_21),
        Artist("Lana Del Rey", "Vintage Vibes", listOf("Summertime Sadness", "Young and Beautiful", "Video Games", "Born to Die", "Blue Jeans", "West Coast", "National Anthem", "Lust For Life"), "🍒", R.drawable.img_22),
        Artist("FACE", "Ufa City", listOf("Юморист", "Бургер", "Я роняю запад", "Мой калашников", "Спасательный круг", "Салам", "Рейс", "Антифраз"), "🎭", R.drawable.img_6),
        Artist("chase atlantic", "Alt-Pop", listOf("Swim", "Friends", "Into It", "Slow Down", "The Walls", "Right Here", "Meddle About", "Okay"), "🌊", R.drawable.img_7),
        Artist("asteria", "Hyperpop", listOf("Paranoia", "I'm so sick of this", "In the dark", "dysphoria", "enovate", "cold", "broken", "lost"), "✨", R.drawable.img_8),
        Artist("SALUKI", "Experimental", listOf("WILD EAST", "Меня не будет", "777", "Boy", "LAGG OUT", "VILLAGE", "GLUGICHI", "BOLOTO", "PIXIES"), "🐺", R.drawable.img_9),
        Artist("stopban", "Russian Rap", listOf("Ловэ", "Стиль", "Деньги", "Пора", "Клуб", "Хайп", "Трэп", "MIMIMAMAMU"), "🛑", R.drawable.img_10),
        Artist("Kendrick Lamar", "GOAT", listOf("HUMBLE.", "Alright", "DNA.", "Not Like Us", "Money Trees", "Swimming Pools", "King Kunta", "Bitch, Don't Kill My Vibe"), "👑", R.drawable.img_11),
        Artist("Fujii Kaze", "J-Pop", listOf("Shinunoga E-Wa", "Matsuri", "Kirari", "Nan-Nan", "Mo-Eh-Wa", "Kaerou", "Hedemo Ne-Yo", "Seishun Sick"), "🌸", R.drawable.img_12),
        Artist("Sade", "Soul & Jazz", listOf("Smooth Operator", "No Ordinary Love", "Your Love Is King", "Sweetest Taboo", "Paradise", "Is It a Crime", "Kiss of Life", "By Your Side"), "🎷", R.drawable.img_13),
        Artist("Lil Peep", "Emo Trap", listOf("Star Shopping", "Save That Shit", "Beamer Boy", "Life is Beautiful", "Spotlight", "Falling Down", "Awful Things", "Benz Truck"), "🐥", R.drawable.img_14)
    )

    val newReleases = listOf(
        "Меня не будет" to initialArtists.find { it.name == "SALUKI" },
        "birds of a feather" to initialArtists.find { it.name == "Billie Eilish" },
        "Not Like Us" to initialArtists.find { it.name == "Kendrick Lamar" },
        "САХАРНЫЙ ЧЕЛОВЕК" to initialArtists.find { it.name == "Gone.Fludd" }
    )

    val recommendedTracks = listOf(
        "NARCISSISTIC PERSONALITY DISORDER" to initialArtists.find { it.name == "Odetari" },
        "Blinding Lights" to initialArtists.find { it.name == "The Weeknd" },
        "Shinunoga E-Wa" to initialArtists.find { it.name == "Fujii Kaze" },
        "Star Shopping" to initialArtists.find { it.name == "Lil Peep" }
    )

    private val _currentUserEmail = MutableStateFlow<String?>(null)

    var currentlyPlayingTrack by mutableStateOf<String?>(null)
    var currentlyPlayingArtist by mutableStateOf<Artist?>(null)
    var isPlaying by mutableStateOf(false)
    var currentPosition by mutableStateOf(0L)
    var trackDuration by mutableStateOf(0L)

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: kotlinx.coroutines.Job? = null

    private fun startProgressUpdate() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (true) {
                if (isPlaying) {
                    try {
                        mediaPlayer?.let {
                            if (it.isPlaying) {
                                currentPosition = it.currentPosition.toLong()
                                trackDuration = it.duration.toLong()
                            }
                        }
                    } catch (e: Exception) {
                        // Игнорируем ошибки состояния MediaPlayer в корутине
                    }
                }
                kotlinx.coroutines.delay(250)
            }
        }
    }

    private val trackUrls = mapOf<String, String>()

    private val trackToResourceMap = mapOf(
        "САХАРНЫЙ ЧЕЛОВЕК" to "sugar_man",
        "МАМБЛ" to "mumble",
        "КУБИК ЛЬДА" to "ice_cube",
        "Проснулся в темноте" to "prosnulsya_v_temnote",
        "Пацаны II" to "pacany_ii",
        "Меня не будет" to "menya_ne_budet",
        "NARCISSISTIC PERSONALITY DISORDER" to "narcissistic_personality_disorder",
        "You're too slow" to "youre_to_slow",
        "HYPNOTIC DATA" to "hypnotic_data",
        "Functioning Alcoholic" to "functioning_alcoholic",
        "KEEP UP" to "keep_up",
        "LOOK DON'T TOUCH" to "look_dont_touch",
        "WET DREAMS" to "wet_dreams",
        "HEAVY LOVE" to "heavy_love",
        "Not Like Us" to "not_like_us",
        "Star Shopping" to "star_shopping",
        "Shinunoga E-Wa" to "shinunoga_e_wa",
        "Blinding Lights" to "blinding_lights",
        "birds of a feather" to "birds_of_a_feather"
    )

    private val _recentlyPlayed = MutableStateFlow<List<Pair<String, Artist?>>>(emptyList())
    val recentlyPlayed: StateFlow<List<Pair<String, Artist?>>> = _recentlyPlayed.asStateFlow()

    fun playAudio(trackName: String, artist: Artist) {
        try {
            stopAudio()
            currentlyPlayingTrack = trackName
            currentlyPlayingArtist = artist

            // Add to recently played
            val currentRecent = _recentlyPlayed.value.toMutableList()
            currentRecent.removeAll { it.first == trackName && it.second?.name == artist.name }
            currentRecent.add(0, trackName to artist)
            _recentlyPlayed.value = currentRecent.take(10) // Keep last 10 tracks

            val url = trackUrls[trackName]
            if (url != null) {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(url)
                    prepareAsync()
                    setOnPreparedListener { mp ->
                        if (mediaPlayer == mp) { // Check if this is still the current player
                            this@MusicViewModel.isPlaying = true
                            trackDuration = mp.duration.toLong()
                            mp.start()
                            startProgressUpdate()
                        } else {
                            mp.release()
                        }
                    }
                    setOnCompletionListener { playNextTrack() }
                    setOnErrorListener { _, what, extra ->
                        android.util.Log.e("MusicViewModel", "MediaPlayer error: $what, $extra")
                        this@MusicViewModel.isPlaying = false
                        true
                    }
                }
            } else {
                val resName = trackToResourceMap[trackName] ?: trackName.lowercase()
                    .replace(" ", "_").replace("-", "_").replace(".", "_")
                    .replace("(", "").replace(")", "").replace("'", "")
                    .replace("!", "").replace("?", "").trim()

                val resId = getApplication<Application>().resources.getIdentifier(resName, "raw", getApplication<Application>().packageName)
                if (resId != 0) {
                    mediaPlayer = MediaPlayer.create(getApplication<Application>(), resId)
                    mediaPlayer?.let {
                        isPlaying = true
                        trackDuration = it.duration.toLong()
                        it.start()
                        startProgressUpdate()
                        it.setOnCompletionListener { playNextTrack() }
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("MusicViewModel", "Error in playAudio", e)
            isPlaying = false
        }
    }

    fun playNextTrack() {
        val artist = currentlyPlayingArtist ?: return
        val track = currentlyPlayingTrack ?: return
        val currentIndex = artist.tracks.indexOf(track)
        if (currentIndex != -1 && currentIndex < artist.tracks.size - 1) {
            playAudio(artist.tracks[currentIndex + 1], artist)
        } else {
            stopAudio()
        }
    }

    fun playPreviousTrack() {
        val artist = currentlyPlayingArtist ?: return
        val track = currentlyPlayingTrack ?: return
        val currentIndex = artist.tracks.indexOf(track)
        if (currentIndex != -1 && currentIndex > 0) {
            playAudio(artist.tracks[currentIndex - 1], artist)
        }
    }

    fun togglePlayPause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                    isPlaying = false
                } else {
                    it.start()
                    isPlaying = true
                    startProgressUpdate()
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("MusicViewModel", "Error in togglePlayPause", e)
        }
    }

    fun seekTo(position: Float) {
        try {
            mediaPlayer?.seekTo(position.toInt())
            currentPosition = position.toLong()
        } catch (e: Exception) {
            android.util.Log.e("MusicViewModel", "Error in seekTo", e)
        }
    }

    fun stopAudio() {
        try {
            progressJob?.cancel()
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (e: Exception) {
            android.util.Log.e("MusicViewModel", "Error in stopAudio", e)
        } finally {
            mediaPlayer = null
            currentlyPlayingTrack = null
            currentlyPlayingArtist = null
            isPlaying = false
            currentPosition = 0L
            trackDuration = 0L
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopAudio()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val allArtists: StateFlow<List<ArtistEntity>> = _currentUserEmail
        .flatMapLatest { email ->
            if (email == null) flowOf(emptyList())
            else artistDao.getArtistsForUser(email)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val allPlaylists: StateFlow<List<PlaylistWithTracks>> = _currentUserEmail
        .flatMapLatest { email ->
            if (email == null) flowOf(emptyList())
            else playlistDao.getPlaylistsWithTracksForUser(email)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val favoriteTracks: StateFlow<List<FavoriteEntity>> = _currentUserEmail
        .flatMapLatest { email ->
            if (email == null) flowOf(emptyList())
            else favoriteDao.getFavoritesForUser(email)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val randomArtists: StateFlow<List<ArtistEntity>> = _currentUserEmail
        .flatMapLatest { email ->
            if (email == null) flowOf(emptyList())
            else artistDao.getRandomArtists(email)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    
    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<ArtistEntity>> = combine(_currentUserEmail, _searchQuery) { email, query ->
        email to query
    }.flatMapLatest { (email, query) ->
        if (email == null || query.isBlank()) flowOf(emptyList())
        else artistDao.searchArtists(email, query)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCurrentUser(email: String?) { _currentUserEmail.value = email }

    fun addArtist(name: String, note: String, emoji: String = "🎤", imageRes: Int? = null) {
        val email = _currentUserEmail.value ?: return
        viewModelScope.launch {
            val count = artistDao.getArtistCount(email)
            if (count >= 19) {
                // Предел достигнут
                android.util.Log.w("MusicViewModel", "Limit reached: 19 artists maximum (SQL count: $count)")
                return@launch
            }
            if (allArtists.value.any { it.name.equals(name, ignoreCase = true) }) {
                // Дубликат
                android.util.Log.w("MusicViewModel", "Artist with name $name already exists")
                return@launch
            }
            try {
                artistDao.insertArtist(ArtistEntity(userEmail = email, name = name, note = note, imageEmoji = emoji, imageRes = imageRes))
            } catch (e: Exception) {
                android.util.Log.e("MusicViewModel", "Error inserting artist", e)
            }
        }
    }

    fun deleteArtist(artist: ArtistEntity) {
        viewModelScope.launch { artistDao.deleteArtist(artist) }
    }

    fun addPlaylist(name: String, description: String) {
        val email = _currentUserEmail.value ?: return
        viewModelScope.launch {
            playlistDao.insertPlaylist(PlaylistEntity(userEmail = email, name = name, description = description))
        }
    }

    fun addTrackToPlaylist(trackTitle: String, artistName: String, playlistId: Int) {
        val email = _currentUserEmail.value ?: return
        viewModelScope.launch {
            val artists = allArtists.value
            val artist = artists.find { it.name == artistName } ?: return@launch
            trackDao.insertTrack(TrackEntity(playlistId = playlistId, artistId = artist.id, title = trackTitle))
        }
    }

    fun removeTrackFromPlaylist(trackId: Int) {
        viewModelScope.launch {
            trackDao.getTrackById(trackId)?.let {
                trackDao.deleteTrack(it)
            }
        }
    }

    fun deletePlaylist(playlist: PlaylistEntity) {
        viewModelScope.launch { playlistDao.deletePlaylist(playlist) }
    }

    fun updatePlaylist(playlist: PlaylistEntity) {
        viewModelScope.launch { playlistDao.updatePlaylist(playlist) }
    }

    fun toggleFavorite(trackName: String, artistName: String) {
        val email = _currentUserEmail.value ?: return
        viewModelScope.launch {
            val isFavorite = favoriteTracks.value.any { it.trackName == trackName && it.artistName == artistName }
            if (isFavorite) {
                favoriteDao.removeFavorite(email, trackName, artistName)
            } else {
                favoriteDao.insertFavorite(FavoriteEntity(userEmail = email, trackName = trackName, artistName = artistName))
            }
        }
    }

    fun seedIfEmpty(initialArtists: List<Artist>) {
        val email = _currentUserEmail.value ?: return
        viewModelScope.launch {
            val current = allArtists.value
            if (current.isEmpty()) {
                val sortedInitial = initialArtists.sortedBy {
                    when (it.name) {
                        "Odetari" -> 0
                        "Gone.Fludd" -> 1
                        else -> 2
                    }
                }
                sortedInitial.take(19).forEach {
                    try {
                        artistDao.insertArtist(ArtistEntity(userEmail = email, name = it.name, note = it.note, imageEmoji = it.imageEmoji, imageRes = it.imageRes))
                    } catch (e: Exception) {
                        // Игнорируем дубликаты при сидинге
                    }
                }
            }
        }
    }
}
