package com.fabian.homefitpointsandroid.models

import android.os.Parcelable
import androidx.annotation.StringRes
import kotlinx.parcelize.Parcelize

@Parcelize
data class Exercise(
    val id: Int,
    @StringRes val nameRes: Int,
    @StringRes val descRes: Int,
    val durationOrReps: String,
    val imageUrl: String? = null,
    val points: Int = 0
) : Parcelable