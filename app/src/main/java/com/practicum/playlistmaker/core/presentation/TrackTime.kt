package com.practicum.playlistmaker.core.presentation

import java.util.Locale
import java.util.concurrent.TimeUnit

fun formatTrackTime(millis: Long): String {
    val seconds = TimeUnit.MILLISECONDS.toSeconds(millis)

    return String.format(
        Locale.getDefault(),
        "%02d:%02d",
        seconds / 60,
        seconds % 60
    )
}
