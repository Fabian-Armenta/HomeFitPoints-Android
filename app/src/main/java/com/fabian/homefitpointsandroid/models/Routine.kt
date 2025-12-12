package com.fabian.homefitpointsandroid.models

import android.os.Parcelable
import androidx.annotation.StringRes
import kotlinx.parcelize.Parcelize

@Parcelize
data class Routine(
    val id: Int,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val durationMinutes: Int,
    val isLocked: Boolean,
    val requiredPts: Int,
    val exercises: List<Exercise> = emptyList()
) : Parcelable