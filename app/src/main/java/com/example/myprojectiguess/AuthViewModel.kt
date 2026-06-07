package com.example.myprojectiguess

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.json.JSONArray
import org.json.JSONObject

class AuthViewModel : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var name by mutableStateOf("")

    var isLoading by mutableStateOf(false)
    var authError by mutableStateOf<String?>(null)

    var currentUserEmail by mutableStateOf<String?>(null)
    var currentUserName by mutableStateOf("")
    var currentUserBio by mutableStateOf("Слушаю всё подряд 🎧")
    var currentUserImagePath by mutableStateOf<String?>(null)
    var isDarkMode by mutableStateOf(true)

    private fun getPrefs(context: Context) = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    fun checkAutoLogin(context: Context, onSuccess: (String) -> Unit) {
        val prefs = getPrefs(context)
        val lastEmail = prefs.getString("last_logged_in_email", null)
        if (lastEmail != null) {
            currentUserEmail = lastEmail
            loadUserProfile(context, lastEmail)
            onSuccess(currentUserName)
        }
    }

    private fun loadUserProfile(context: Context, email: String) {
        val prefs = getPrefs(context)
        currentUserName = prefs.getString("${email}_name", email.substringBefore("@")) ?: ""
        currentUserBio = prefs.getString("${email}_bio", "Слушаю всё подряд 🎧") ?: ""
        currentUserImagePath = prefs.getString("${email}_image_path", null)
        isDarkMode = prefs.getBoolean("${email}_dark_mode", true)
    }

    fun updateProfile(context: Context, name: String, bio: String) {
        val email = currentUserEmail ?: return
        currentUserName = name
        currentUserBio = bio
        getPrefs(context).edit()
            .putString("${email}_name", name)
            .putString("${email}_bio", bio)
            .apply()
    }

    fun updateProfileImage(context: Context, bitmap: android.graphics.Bitmap?) {
        val email = currentUserEmail ?: return
        if (bitmap == null) {
            currentUserImagePath = null
            getPrefs(context).edit().remove("${email}_image_path").apply()
            return
        }

        try {
            val fileName = "profile_${email.replace("@", "_").replace(".", "_")}.jpg"
            context.openFileOutput(fileName, Context.MODE_PRIVATE).use {
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, it)
            }
            val path = context.getFileStreamPath(fileName).absolutePath
            currentUserImagePath = path
            getPrefs(context).edit().putString("${email}_image_path", path).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun toggleTheme(context: Context, dark: Boolean) {
        val email = currentUserEmail ?: return
        isDarkMode = dark
        getPrefs(context).edit()
            .putBoolean("${email}_dark_mode", dark)
            .apply()
    }

    private fun isEmailValid(email: String): Boolean {
        val atIndex = email.indexOf('@')
        if (atIndex < 1) return false
        val domain = email.substring(atIndex + 1)
        return domain.contains('.')
    }

    fun signIn(context: Context, onSuccess: (String?) -> Unit) {
        authError = null

        if (!isEmailValid(email)) {
            authError = "Введите корректный email (пример: user@mail.ru)"
            return
        }
        if (password.length < 6) {
            authError = "Пароль должен быть не менее 6 символов"
            return
        }

        isLoading = true
        val users = loadUsers(context)

        var foundUser: JSONObject? = null
        for (i in 0 until users.length()) {
            val u = users.getJSONObject(i)
            if (u.getString("email") == email) {
                foundUser = u
                break
            }
        }

        isLoading = false
        when {
            foundUser == null -> authError = "Пользователь с таким email не найден"
            foundUser.getString("password") != password -> authError = "Неверный пароль"
            else -> {
                currentUserEmail = email
                getPrefs(context).edit().putString("last_logged_in_email", email).apply()
                loadUserProfile(context, email)
                onSuccess(currentUserName)
            }
        }
    }

    fun signUp(context: Context, onSuccess: (String?) -> Unit) {
        authError = null

        if (name.isBlank()) {
            authError = "Введите имя"
            return
        }
        if (!isEmailValid(email)) {
            authError = "Введите корректный email (пример: user@mail.ru)"
            return
        }
        if (password.length < 6) {
            authError = "Пароль должен быть не менее 6 символов"
            return
        }

        isLoading = true
        val users = loadUsers(context)

        for (i in 0 until users.length()) {
            if (users.getJSONObject(i).getString("email") == email) {
                isLoading = false
                authError = "Этот email уже зарегистрирован"
                return
            }
        }

        val newUser = JSONObject()
        newUser.put("name", name)
        newUser.put("email", email)
        newUser.put("password", password)
        users.put(newUser)
        saveUsers(context, users)

        isLoading = false
        currentUserEmail = email
        currentUserImagePath = null
        getPrefs(context).edit().putString("last_logged_in_email", email).apply()
        updateProfile(context, name, "Слушаю всё подряд 🎧")
        onSuccess(name)
    }

    fun logout(context: Context) {
        getPrefs(context).edit().remove("last_logged_in_email").apply()
        currentUserEmail = null
        currentUserName = ""
        currentUserBio = ""
        currentUserImagePath = null
        email = ""
        password = ""
        name = ""
    }

    fun clearErrors() {
        authError = null
    }

    private fun loadUsers(context: Context): JSONArray {
        val prefs = context.getSharedPreferences("auth_db", Context.MODE_PRIVATE)
        val json = prefs.getString("users", "[]") ?: "[]"
        return JSONArray(json)
    }

    private fun saveUsers(context: Context, users: JSONArray) {
        context.getSharedPreferences("auth_db", Context.MODE_PRIVATE)
            .edit()
            .putString("users", users.toString())
            .apply()
    }
}
