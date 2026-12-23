package com.practicum.playlistmaker.media_library.playlists

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.practicum.playlistmaker.media_library.playlists.domain.interactor.PlaylistInteractor
import com.practicum.playlistmaker.media_library.playlists.domain.model.Playlist
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EditPlaylistViewModel(
    playlistInteractor: PlaylistInteractor,
    private val playlistId: Long
) : CreatePlaylistViewModel(playlistInteractor) {

    private val _playlist = MutableLiveData<Playlist?>()
    val playlist: LiveData<Playlist?> = _playlist

    init {
        viewModelScope.launch {
            _playlist.value = playlistInteractor.getPlaylist(playlistId)
                .catch { emit(null) }
                .first()
        }
    }

    override suspend fun save(playlist: Playlist, coverUri: String?) {
        playlistInteractor.updatePlaylist(
            playlist.copy(id = playlistId),
            coverUri
        )
    }
}
