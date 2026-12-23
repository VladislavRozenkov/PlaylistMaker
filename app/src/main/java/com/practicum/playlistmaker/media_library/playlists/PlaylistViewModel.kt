package com.practicum.playlistmaker.media_library.playlists

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practicum.playlistmaker.core.presentation.Event
import com.practicum.playlistmaker.media_library.playlists.domain.interactor.PlaylistInteractor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class PlaylistViewModel(
    private val playlistId: Long,
    private val playlistInteractor: PlaylistInteractor
) : ViewModel() {

    private val _screenState = MutableLiveData<PlaylistScreenState>()
    val screenState: LiveData<PlaylistScreenState> = _screenState

    private val _closeScreen = MutableLiveData<Event<Unit>>()
    val closeScreen: LiveData<Event<Unit>> = _closeScreen

    private val _playlistError = MutableLiveData<Event<Unit>>()
    val playlistError: LiveData<Event<Unit>> = _playlistError

    init {
        observePlaylist()
    }

    fun removeTrack(trackId: Long) {
        updatePlaylist {
            playlistInteractor.removeTrackFromPlaylist(playlistId, trackId)
        }
    }

    fun deletePlaylist() {
        updatePlaylist {
            playlistInteractor.deletePlaylist(playlistId)
        }
    }

    private fun updatePlaylist(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _playlistError.value = Event(Unit)
            }
        }
    }

    private fun observePlaylist() {
        viewModelScope.launch {
            playlistInteractor.getPlaylist(playlistId)
                .map { playlist ->
                    playlist?.let {
                        val tracks = playlistInteractor.getPlaylistTracks(it.trackIds)
                        PlaylistScreenState(it, tracks)
                    }
                }
                .catch {
                    _playlistError.value = Event(Unit)
                    _closeScreen.value = Event(Unit)
                }
                .collect { state ->
                    if (state == null) {
                        _closeScreen.value = Event(Unit)
                    } else {
                        _screenState.value = state
                    }
                }
        }
    }
}
