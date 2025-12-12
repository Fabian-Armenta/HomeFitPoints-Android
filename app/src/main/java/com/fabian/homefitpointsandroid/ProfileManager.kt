package com.fabian.homefitpointsandroid

import android.content.Context
import android.content.SharedPreferences
data class UserProfile(
    val name: String,
    val age: String,
    val weight: String,
    val height: String,
    val goalIndex: Int
)

object ProfileManager {
    private const val PREFS_NAME = "UserProfilePrefs"
    private lateinit var prefs: SharedPreferences
    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    fun getProfile(): UserProfile {
        return UserProfile(
            name = prefs.getString("name", "Invitado Fitness") ?: "Invitado Fitness",
            age = prefs.getString("age", "--") ?: "--",
            weight = prefs.getString("weight", "--") ?: "--",
            height = prefs.getString("height", "--") ?: "--",
            goalIndex = prefs.getInt("goalIndex", 0)
        )
    }
    fun updateData(name: String, age: String, weight: String, height: String) {
        prefs.edit()
            .putString("name", name)
            .putString("age", age)
            .putString("weight", weight)
            .putString("height", height)
            .apply()
    }
    fun updateGoal(index: Int) {
        prefs.edit().putInt("goalIndex", index).apply()
    }
}