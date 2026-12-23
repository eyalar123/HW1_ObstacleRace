package com.eyalkalmanovich.hw2.model

import com.eyalkalmanovich.hw2.utilities.Constants

enum class Speed(val tickDelayMs: Long) {
    SLOW(Constants.Speed.SLOW_DELAY_MS),
    NORMAL(Constants.Speed.NORMAL_DELAY_MS),
    FAST(Constants.Speed.FAST_DELAY_MS)
}
