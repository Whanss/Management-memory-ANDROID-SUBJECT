package com.ikhwan.belajarapi.servicebuilder.auth

import android.content.Context
import android.content.SharedPreferences
import com.ikhwan.belajarapi.model.User
import com.google.gson.Gson

class SessionManager(context: Context) {
    private var prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val IS_LOGGED_IN = "isLoggedIn"
        private const val USER_DATA = "user_data"
        private const val TOKEN = "token"
    }

    fun saveSession(user: User, token: String) {
        val editor = prefs.edit()
        editor.putBoolean(IS_LOGGED_IN, true)
        editor.putString(USER_DATA, gson.toJson(user))
        editor.putString(TOKEN, token)
        editor.apply()
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(IS_LOGGED_IN, false)
    }

    fun getUser(): User? {
        val userData = prefs.getString(USER_DATA, null)
        return if (userData != null) {
            gson.fromJson(userData, User::class.java)
        } else {
            null
        }
    }

    fun getToken(): String? {
        return prefs.getString(TOKEN, null)
    }

    fun logout() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}
