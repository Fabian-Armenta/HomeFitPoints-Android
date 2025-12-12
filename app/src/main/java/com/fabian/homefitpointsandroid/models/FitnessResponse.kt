package com.fabian.homefitpointsandroid.models

import com.google.gson.annotations.SerializedName

data class FitnessResponse(
    val levels: List<LevelDto>,
    val exercises: List<ExerciseDto>,
    @SerializedName("motivational_messages") val motivationalMessages: List<String>
)

data class LevelDto(
    @SerializedName("level_name_key") val levelNameKey: String,
    val routines: List<RoutineDto>
)

data class RoutineDto(
    val id: String,
    @SerializedName("name_key") val nameKey: String,
    @SerializedName("description_key") val descriptionKey: String,
    @SerializedName("duration_minutes") val durationMinutes: Int,
    @SerializedName("exercise_ids") val exerciseIds: List<Int>
)

data class ExerciseDto(
    val id: Int,
    @SerializedName("name_key") val nameKey: String,
    @SerializedName("description_key") val descriptionKey: String,
    @SerializedName("image_url") val imageUrl: String,
    val unit: String,
    val value: Int,
    val points: Int
)