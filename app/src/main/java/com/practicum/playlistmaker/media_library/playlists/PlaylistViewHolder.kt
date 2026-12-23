package com.practicum.playlistmaker.media_library.playlists

import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.practicum.playlistmaker.databinding.ItemPlaylistBinding
import com.practicum.playlistmaker.media_library.playlists.domain.model.Playlist
import java.io.File

class PlaylistViewHolder(
    private val binding: ItemPlaylistBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(playlist: Playlist) {

        binding.playlistName.text = playlist.name

        binding.playlistTrackCount.text =
            binding.root.context.getTrackCountText(playlist.trackCount)

        val coverFile = playlist.coverPath?.let { File(it) }

        if (coverFile != null && coverFile.isFile) {

            binding.playlistPlaceholder.isVisible = false
            binding.playlistCover.isVisible = true

            Glide.with(binding.playlistCover)
                .load(coverFile)
                .centerCrop()
                .into(binding.playlistCover)

        } else {

            Glide.with(binding.playlistCover)
                .clear(binding.playlistCover)

            binding.playlistCover.isVisible = false
            binding.playlistPlaceholder.isVisible = true
        }
    }
}
