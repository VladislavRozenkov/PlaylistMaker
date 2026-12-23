package com.practicum.playlistmaker.player.presentation

import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.databinding.ItemPlaylistBottomSheetBinding
import com.practicum.playlistmaker.media_library.playlists.domain.model.Playlist
import com.practicum.playlistmaker.media_library.playlists.getTrackCountText
import java.io.File

class BottomSheetPlaylistViewHolder(
    private val binding: ItemPlaylistBottomSheetBinding
) : RecyclerView.ViewHolder(binding.root) {

    init {
        binding.playlistCoverContainer.clipToOutline = true
    }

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
                .error(R.drawable.snake)
                .into(binding.playlistCover)
        } else {
            Glide.with(binding.playlistCover)
                .clear(binding.playlistCover)

            binding.playlistCover.isVisible = false
            binding.playlistPlaceholder.isVisible = true
        }
    }
}
