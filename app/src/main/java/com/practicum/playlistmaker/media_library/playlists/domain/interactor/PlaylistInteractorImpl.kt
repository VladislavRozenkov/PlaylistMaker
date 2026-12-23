package com.practicum.playlistmaker.media_library.playlists.domain.interactor

import com.practicum.playlistmaker.core.domain.model.Track
import com.practicum.playlistmaker.media_library.playlists.domain.model.Playlist
import com.practicum.playlistmaker.media_library.playlists.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow

class PlaylistInteractorImpl(
    private val repository: PlaylistRepository
) : PlaylistInteractor {

    override suspend fun addTrackToPlaylist(
        track: Track,
        playlist: Playlist
    ) {
        repository.addTrackToPlaylist(track, playlist)
    }

    override suspend fun createPlaylist(
        playlist: Playlist,
        coverUri: String?
    ): Long {
        return repository.createPlaylist(
            playlist,
            coverUri
        )
    }

    override suspend fun updatePlaylist(
        playlist: Playlist,
        coverUri: String?
    ) {
        repository.updatePlaylist(playlist, coverUri)
    }

    override suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) {
        repository.removeTrackFromPlaylist(playlistId, trackId)
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        repository.deletePlaylist(playlistId)
    }

    override fun getPlaylists(): Flow<List<Playlist>> {
        return repository.getPlaylists()
    }

    override fun getPlaylist(playlistId: Long): Flow<Playlist?> {
        return repository.getPlaylist(playlistId)
    }

    override suspend fun getPlaylistTracks(trackIds: List<Long>): List<Track> {
        return repository.getPlaylistTracks(trackIds)
    }
}
