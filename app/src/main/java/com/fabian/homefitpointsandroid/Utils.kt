package com.fabian.homefitpointsandroid

import android.content.Context
fun Context.getResourceId(name: String): Int {
    return resources.getIdentifier(name, "string", packageName)
}