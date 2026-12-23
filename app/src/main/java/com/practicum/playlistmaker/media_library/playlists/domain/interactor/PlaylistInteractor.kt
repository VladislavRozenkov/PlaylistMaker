package com.practicum.playlistmaker.media_library.playlists.domain.interactor

import com.practicum.playlistmaker.core.domain.model.Track
import com.practicum.playlistmaker.media_library.playlists.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistInteractor {

    suspend fun addTrackToPlaylist(
        track: Track,
        playlist: Playlist
    )

    suspend fun createPlaylist(
        playlist: Playlist,
        coverUri: String?
    ): Long

    suspend fun updatePlaylist(
        playlist: Playlist,
        coverUri: String? = null
    )

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long)

    suspend fun deletePlaylist(playlistId: Long)

    fun getPlaylists(): Flow<List<Playlist>>

    fun getPlaylist(playlistId: Long): Flow<Playlist?>

    suspend fun getPlaylistTracks(trackIds: List<Long>): List<Track>
}
