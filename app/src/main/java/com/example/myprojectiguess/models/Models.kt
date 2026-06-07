package com.example.myprojectiguess.models

import com.example.myprojectiguess.R

data class Artist(
    val name: String,
    val note: String,
    val tracks: List<String> = emptyList(),
    val imageEmoji: String = "🎤",
    val imageRes: Int? = null
)

data class Concert(
    val artistName: String,
    val date: String,
    val city: String,
    val venue: String,
    val price: String,
    val isReminded: Boolean = false
)

data class Playlist(
    val id: Int = 0,
    val name: String,
    val description: String,
    val tracks: List<String> = emptyList()
)

data class NotificationItem(
    val title: String,
    val message: String,
    val time: String
)
