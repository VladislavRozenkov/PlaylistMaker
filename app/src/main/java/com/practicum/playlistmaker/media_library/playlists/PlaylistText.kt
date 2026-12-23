package com.practicum.playlistmaker.media_library.playlists

import android.content.Context
import com.practicum.playlistmaker.R

fun Context.getTrackCountText(count: Int): String {
    val textResource = when {
        count % 100 in 11..14 -> R.string.playlist_tracks_many
        count % 10 == 1 -> R.string.playlist_tracks_one
        count % 10 in 2..4 -> R.string.playlist_tracks_few
        else -> R.string.playlist_tracks_many
    }

    return getString(textResource, count)
}

fun Context.getPlaylistDurationText(minutes: Long): String {
    val textResource = when {
        minutes % 100 in 11L..14L -> R.string.playlist_minutes_many
        minutes % 10 == 1L -> R.string.playlist_minutes_one
        minutes % 10 in 2L..4L -> R.string.playlist_minutes_few
        else -> R.string.playlist_minutes_many
    }

    return getString(textResource, minutes)
}
