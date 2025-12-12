package com.fabian.homefitpointsandroid

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class WorkoutSession(val routineName: String, val points: Int, val date: Long)

object PointsManager {
    private const val PREFS_NAME = "HomeFitPointsPrefs"
    private const val KEY_HISTORY = "key_history"

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun addSession(routineName: String, points: Int) {
        val history = getHistory().toMutableList()
        history.add(WorkoutSession(routineName, points, System.currentTimeMillis()))

        val json = gson.toJson(history)
        prefs.edit().putString(KEY_HISTORY, json).apply()
    }

    fun getHistory(): List<WorkoutSession> {
        val json = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        val type = object : TypeToken<List<WorkoutSession>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getTotalPoints(): Int {
        return getHistory().sumOf { it.points }
    }

    fun isLevelUnlocked(requiredPoints: Int): Boolean {
        return getTotalPoints() >= requiredPoints
    }

    fun getRoutineCounts(): List<Pair<String, Int>> {
        val history = getHistory()
        return history.groupingBy { it.routineName }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
    }

    fun getLast7DaysPoints(): List<Float> {
        val history = getHistory()
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)

        val startOfWeek = calendar.time

        val dailyPoints = FloatArray(7)

        fun isSameDay(date1: Date, date2: Date): Boolean {
            val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
            return fmt.format(date1) == fmt.format(date2)
        }

        for (i in 0..6) {
            val calCheck = Calendar.getInstance()
            calCheck.time = startOfWeek
            calCheck.add(Calendar.DAY_OF_YEAR, i)
            val targetDate = calCheck.time
            val pointsThatDay = history.filter { isSameDay(Date(it.date), targetDate) }
                .sumOf { it.points }
            dailyPoints[i] = pointsThatDay.toFloat()
        }

        val max = dailyPoints.maxOrNull() ?: 1f
        val visualMax = if (max < 100f) 100f else max
        return dailyPoints.map { (it / visualMax) * 100f }
    }
}