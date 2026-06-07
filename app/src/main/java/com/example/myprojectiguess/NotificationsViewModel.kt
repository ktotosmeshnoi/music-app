package com.example.myprojectiguess

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.myprojectiguess.models.NotificationItem
import java.text.SimpleDateFormat
import java.util.*

class NotificationsViewModel : ViewModel() {
    val history = mutableStateListOf<NotificationItem>()

    fun addNotification(title: String, message: String) {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        history.add(0, NotificationItem(title, message, time))
    }
    
    fun clear() {
        history.clear()
    }
}
