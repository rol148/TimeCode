package com.nvrsk.timecode

import androidx.annotation.DrawableRes

enum class Screen(val route: String, val title: String, @DrawableRes val iconId: Int) {
    Timer("timer", "Timer", R.drawable.timer_24dp),
    Code("code", "Code", R.drawable.code_24dp)
}