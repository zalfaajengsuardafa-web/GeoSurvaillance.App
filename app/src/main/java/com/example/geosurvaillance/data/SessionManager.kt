package com.example.geosurvaillance.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import com.example.geosurvaillance.model.GeoDummyData
import com.example.geosurvaillance.model.ProjectItem

object SessionManager {
    private const val PREF_NAME = "geosurveillance_session"
    private const val KEY_LOGGED_IN = "is_logged_in"
    private const val KEY_DISPLAY_NAME = "display_name"
    private const val KEY_USERNAME = "username"
    private const val KEY_EMAIL = "email"
    private const val KEY_PHONE = "phone"
    private const val KEY_PASSWORD = "password"

    val projects = mutableStateListOf<ProjectItem>().apply {
        addAll(GeoDummyData.projects)
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun isLoggedIn(context: Context): Boolean =
        prefs(context).getBoolean(KEY_LOGGED_IN, false)

    fun setLoggedIn(context: Context, loggedIn: Boolean) {
        prefs(context).edit().putBoolean(KEY_LOGGED_IN, loggedIn).apply()
    }

    fun getDisplayName(context: Context): String =
        prefs(context).getString(KEY_DISPLAY_NAME, "Zalfa Ajeng") ?: "Zalfa Ajeng"

    fun getUsername(context: Context): String =
        prefs(context).getString(KEY_USERNAME, "Zalfa Ajeng Suardafa") ?: "Zalfa Ajeng Suardafa"

    fun getEmail(context: Context): String =
        prefs(context).getString(KEY_EMAIL, "zalfaajengsuardafa@mail.ugm.ac.id")
            ?: "zalfaajengsuardafa@mail.ugm.ac.id"

    fun getPhone(context: Context): String =
        prefs(context).getString(KEY_PHONE, "0895704427090") ?: "0895704427090"

    fun getPassword(context: Context): String =
        prefs(context).getString(KEY_PASSWORD, "123456789") ?: "123456789"

    fun saveProfile(
        context: Context,
        username: String,
        email: String,
        phone: String,
        password: String
    ) {
        val shortName = username.trim().split(" ").take(2).joinToString(" ").ifBlank { "Zalfa Ajeng" }
        prefs(context).edit()
            .putString(KEY_DISPLAY_NAME, shortName)
            .putString(KEY_USERNAME, username)
            .putString(KEY_EMAIL, email)
            .putString(KEY_PHONE, phone)
            .putString(KEY_PASSWORD, password)
            .apply()
    }
}
