package com.practicum.playlistmaker.media_library.playlists

import com.practicum.playlistmaker.core.domain.model.Track
import com.practicum.playlistmaker.core.presentation.formatTrackTime
import com.practicum.playlistmaker.media_library.playlists.domain.model.Playlist
import java.util.concurrent.TimeUnit

data class PlaylistScreenState(
    val playlist: Playlist,
    val tracks: List<Track>
) {
    val durationMinutes = TimeUnit.MILLISECONDS.toMinutes(
        tracks.sumOf { it.trackTimeMillis }
    )

    fun getShareText(trackCount: String): String {
        return buildString {
            appendLine(playlist.name)
            if (playlist.description.isNotBlank()) {
                appendLine(playlist.description)
            }
            append(trackCount)

            tracks.forEachIndexed { index, track ->
                val duration = formatTrackTime(track.trackTimeMillis)

                appendLine()
                append("${index + 1}. ${track.artistName} - ${track.trackName} ($duration)")
            }
        }
    }
}
