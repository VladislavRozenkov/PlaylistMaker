package com.practicum.playlistmaker

import androidx.lifecycle.ViewModelStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.practicum.playlistmaker.core.domain.model.Track
import com.practicum.playlistmaker.media_library.favorites.domain.interactor.FavoriteTracksInteractor
import com.practicum.playlistmaker.player.domain.interactor.AudioPlayerInteractor
import com.practicum.playlistmaker.player.presentation.MediaViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class MediaViewModelTest {
    @Test
    fun favoriteButton_waitsForDatabase_andRejectsRepeatedClicks() = onMain {
        val favorites = FakeFavorites()
        val store = ViewModelStore()
        val model = MediaViewModel(
            track(),
            SilentPlayer,
            favorites,
            GlobalContext.get().get()
        )
        store.put("player", model)
        try {
            model.onScreenOpened()
            assertTrue(model.screenState.value!!.isFavoriteButtonEnable)
            model.onFavoriteClicked()
            model.onFavoriteClicked()
            assertEquals(1, favorites.addCalls)
            assertFalse(model.screenState.value!!.isFavoriteButtonEnable)
            assertFalse(model.screenState.value!!.isFavorite)
            favorites.state.value = true
            favorites.pending.complete(Unit)
            assertTrue(model.screenState.value!!.isFavorite)
            assertTrue(model.screenState.value!!.isFavoriteButtonEnable)
            model.onFavoriteClicked()
            assertEquals(1, favorites.deleteCalls)
            assertFalse(model.screenState.value!!.isFavorite)
        } finally {
            store.clear()
        }
    }

    @Test
    fun databaseState_overridesNavigation_andWriteFailureAllowsRetry() = onMain {
        val favorites = FakeFavorites().apply { failWrite = true }
        val store = ViewModelStore()
        val model = MediaViewModel(
            track().apply { isFavorite = true },
            SilentPlayer,
            favorites,
            GlobalContext.get().get()
        )
        store.put("player", model)
        try {
            model.onScreenOpened()
            assertFalse(model.screenState.value!!.isFavorite)
            model.onFavoriteClicked()
            assertFalse(model.screenState.value!!.isFavorite)
            assertTrue(model.screenState.value!!.isFavoriteButtonEnable)
            assertNotNull(model.favoriteError.value!!.getContentIfNotHandled())
            assertNull(model.favoriteError.value!!.getContentIfNotHandled())
            model.onFavoriteClicked()
            assertEquals(2, favorites.addCalls)
        } finally {
            store.clear()
        }
    }

    private fun onMain(block: () -> Unit) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(block)
    }

    private fun track() = Track(1, "Track", "Artist", 123000, "", null, null, null, null, null)

    private class FakeFavorites : FavoriteTracksInteractor {
        val state = MutableStateFlow(false)
        val pending = CompletableDeferred<Unit>()
        var addCalls = 0
        var deleteCalls = 0
        var failWrite = false
        override suspend fun addTrack(track: Track) {
            addCalls++
            if (failWrite) error("Simulated database failure")
            pending.await()
        }
        override suspend fun deleteTrack(track: Track) {
            deleteCalls++
            state.value = false
        }
        override fun getFavoriteTracks(): Flow<List<Track>> = flowOf(emptyList())
        override fun observeIsFavorite(trackId: Long): Flow<Boolean> = state
    }

    private object SilentPlayer : AudioPlayerInteractor {
        override fun prepare(url: String, onPrepared: () -> Unit, onCompletion: () -> Unit, onError: () -> Unit) = Unit
        override fun start() = Unit
        override fun pause() = Unit
        override fun seekTo(position: Int) = Unit
        override fun getCurrentPosition() = 0
        override fun release() = Unit
    }
}
