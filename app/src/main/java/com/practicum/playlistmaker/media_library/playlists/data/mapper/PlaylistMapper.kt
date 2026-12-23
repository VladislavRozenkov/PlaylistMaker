package com.practicum.playlistmaker.media_library.playlists.data.mapper

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.practicum.playlistmaker.core.domain.model.Track
import com.practicum.playlistmaker.media_library.playlists.data.db.PlaylistEntity
import com.practicum.playlistmaker.media_library.playlists.data.db.PlaylistTrackEntity
import com.practicum.playlistmaker.media_library.playlists.domain.model.Playlist

class PlaylistMapper {

    private val gson = Gson()

    private val trackIdsType =
        object : TypeToken<List<Long>>() {}.type

    fun toEntity(playlist: Playlist): PlaylistEntity {
        return PlaylistEntity(
            id = playlist.id,
            name = playlist.name,
            description = playlist.description,
            coverPath = playlist.coverPath,
            trackIdsJson = gson.toJson(playlist.trackIds),
            trackCount = playlist.trackCount
        )
    }

    fun getTrackIds(trackIdsJson: String): List<Long> {
        return gson.fromJson<List<Long>>(trackIdsJson, trackIdsType)
            ?: emptyList()
    }

    fun toDomain(entity: PlaylistEntity): Playlist {
        return Playlist(
            id = entity.id,
            name = entity.name,
            description = entity.description,
            coverPath = entity.coverPath,
            trackIds = getTrackIds(entity.trackIdsJson)
        )
    }

    fun mapTrackToEntity(track: Track): PlaylistTrackEntity {
        return PlaylistTrackEntity(
            trackId = track.trackId,
            trackName = track.trackName,
            artistName = track.artistName,
            trackTimeMillis = track.trackTimeMillis,
            artworkUrl100 = track.artworkUrl100,
            collectionName = track.collectionName,
            releaseDate = track.releaseDate,
            primaryGenreName = track.primaryGenreName,
            country = track.country,
            previewUrl = track.previewUrl,
            addedAt = System.currentTimeMillis()
        )
    }

    fun mapEntityToTrack(entity: PlaylistTrackEntity): Track {
        return Track(
            trackId = entity.trackId,
            trackName = entity.trackName,
            artistName = entity.artistName,
            trackTimeMillis = entity.trackTimeMillis,
            artworkUrl100 = entity.artworkUrl100,
            collectionName = entity.collectionName,
            releaseDate = entity.releaseDate,
            primaryGenreName = entity.primaryGenreName,
            country = entity.country,
            previewUrl = entity.previewUrl
        )
    }
}
