package com.fabian.homefitpointsandroid.models

import androidx.annotation.StringRes

sealed class HomeItem {
    data class Header(@StringRes val titleRes: Int) : HomeItem()
    data class RoutineItem(val routine: Routine) : HomeItem()
}