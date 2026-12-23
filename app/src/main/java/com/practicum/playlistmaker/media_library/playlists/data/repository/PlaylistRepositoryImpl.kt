package com.practicum.playlistmaker.media_library.playlists.data.repository

import androidx.room.withTransaction
import com.practicum.playlistmaker.core.domain.model.Track
import com.practicum.playlistmaker.media_library.favorites.data.db.AppDatabase
import com.practicum.playlistmaker.media_library.playlists.data.db.PlaylistDao
import com.practicum.playlistmaker.media_library.playlists.data.db.PlaylistTrackDao
import com.practicum.playlistmaker.media_library.playlists.data.db.PlaylistTrackEntity
import com.practicum.playlistmaker.media_library.playlists.data.mapper.PlaylistMapper
import com.practicum.playlistmaker.media_library.playlists.data.storage.PlaylistCoverStorage
import com.practicum.playlistmaker.media_library.playlists.domain.model.Playlist
import com.practicum.playlistmaker.media_library.playlists.domain.repository.PlaylistRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class PlaylistRepositoryImpl(
    private val dao: PlaylistDao,
    private val mapper: PlaylistMapper,
    private val coverStorage: PlaylistCoverStorage,
    private val playlistTrackDao: PlaylistTrackDao,
    private val database: AppDatabase
) : PlaylistRepository {

    override suspend fun addTrackToPlaylist(
        track: Track,
        playlist: Playlist
    ) = withContext(Dispatchers.IO) {

        database.withTransaction {
            val entity = dao.getPlaylistById(playlist.id) ?: return@withTransaction
            val currentPlaylist = mapper.toDomain(entity)

            if (track.trackId in currentPlaylist.trackIds) {
                return@withTransaction
            }

            val updatedPlaylist = currentPlaylist.copy(
                trackIds = currentPlaylist.trackIds + track.trackId
            )

            playlistTrackDao.insertTrack(mapper.mapTrackToEntity(track))
            dao.updatePlaylist(
                mapper.toEntity(updatedPlaylist)
            )
        }
    }

    override suspend fun createPlaylist(
        playlist: Playlist,
        coverUri: String?
    ): Long = withContext(Dispatchers.IO) {

        val savedCoverPath = coverUri?.let {
            coverStorage.saveCover(it)
        }

        try {
            val playlistWithCover = playlist.copy(
                coverPath = savedCoverPath
            )

            dao.insertPlaylist(
                mapper.toEntity(playlistWithCover)
            )
        } catch (error: Exception) {
            savedCoverPath?.let {
                File(it).delete()
            }
            throw error
        }
    }

    override suspend fun updatePlaylist(
        playlist: Playlist,
        coverUri: String?
    ) = withContext(Dispatchers.IO) {
        val savedCoverPath = coverUri?.let { coverStorage.saveCover(it) }

        val oldCoverPath = try {
            database.withTransaction {
                val current = checkNotNull(dao.getPlaylistById(playlist.id))
                dao.updatePlaylist(
                    current.copy(
                        name = playlist.name,
                        description = playlist.description,
                        coverPath = savedCoverPath ?: current.coverPath
                    )
                )
                current.coverPath
            }
        } catch (error: Exception) {
            savedCoverPath?.let { File(it).delete() }
            throw error
        }

        if (savedCoverPath != null && oldCoverPath != null) {
            File(oldCoverPath).delete()
        }
    }

    override suspend fun removeTrackFromPlaylist(
        playlistId: Long,
        trackId: Long
    ) = database.withTransaction {
        val entity = dao.getPlaylistById(playlistId) ?: return@withTransaction
        val playlist = mapper.toDomain(entity)
        if (trackId !in playlist.trackIds) return@withTransaction

        val updatedPlaylist = playlist.copy(
            trackIds = playlist.trackIds - trackId
        )

        dao.updatePlaylist(mapper.toEntity(updatedPlaylist))
        deleteUnusedTracks(listOf(trackId))
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        withContext(Dispatchers.IO) {
            val coverPath = database.withTransaction {
                val entity = dao.getPlaylistById(playlistId) ?: return@withTransaction null

                dao.deletePlaylist(playlistId)
                deleteUnusedTracks(mapper.getTrackIds(entity.trackIdsJson))
                entity.coverPath
            }

            coverPath?.let { File(it).delete() }
        }
    }

    private suspend fun deleteUnusedTracks(trackIds: List<Long>) {
        if (trackIds.isEmpty()) return

        val unusedIds = trackIds.toMutableSet()
        for (json in dao.getAllTrackIds()) {
            unusedIds.removeAll(mapper.getTrackIds(json).toSet())
            if (unusedIds.isEmpty()) return
        }

        unusedIds.chunked(QUERY_LIMIT).forEach { ids ->
            playlistTrackDao.deleteTracks(ids)
        }
    }

    override fun getPlaylists(): Flow<List<Playlist>> {
        return dao.getPlaylists().map { entities ->
            entities.map { entity ->
                mapper.toDomain(entity)
            }
        }
    }

    override fun getPlaylist(playlistId: Long): Flow<Playlist?> {
        return dao.observePlaylist(playlistId)
            .distinctUntilChanged()
            .map { entity ->
                entity?.let { mapper.toDomain(it) }
            }
    }

    override suspend fun getPlaylistTracks(
        trackIds: List<Long>
    ): List<Track> = withContext(Dispatchers.IO) {
        if (trackIds.isEmpty()) return@withContext emptyList()

        val tracksById = mutableMapOf<Long, PlaylistTrackEntity>()
        for (ids in trackIds.chunked(QUERY_LIMIT)) {
            for (track in playlistTrackDao.getTracksByIds(ids)) {
                tracksById[track.trackId] = track
            }
        }

        val tracks = mutableListOf<Track>()
        for (id in trackIds.reversed()) {
            val track = tracksById[id] ?: continue
            tracks.add(mapper.mapEntityToTrack(track))
        }

        tracks
    }

    companion object {
        private const val QUERY_LIMIT = 900
    }
}
