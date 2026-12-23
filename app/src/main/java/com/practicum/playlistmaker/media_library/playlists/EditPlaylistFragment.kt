package com.practicum.playlistmaker.media_library.playlists

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.databinding.FragmentCreatePlaylistBinding
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import java.io.File

class EditPlaylistFragment : CreatePlaylistFragment() {

    override val viewModel: EditPlaylistViewModel by viewModel {
        parametersOf(requireArguments().getLong(ARG_PLAYLIST_ID))
    }

    override val saveErrorMessage = R.string.playlist_update_error

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentCreatePlaylistBinding.bind(view)

        binding.toolbar.setTitle(R.string.edit_playlist_title)
        binding.createPlaylistButton.setText(R.string.save_playlist)

        viewModel.playlist.observe(viewLifecycleOwner) { playlist ->
            if (playlist == null) {
                Toast.makeText(
                    requireContext(),
                    R.string.playlist_error,
                    Toast.LENGTH_SHORT
                ).show()
                findNavController().navigateUp()
                return@observe
            }

            if (savedInstanceState == null) {
                binding.playlistNameEditText.setText(playlist.name)
                binding.playlistDescriptionEditText.setText(playlist.description)
            }

            if (viewModel.coverUri.value == null && playlist.coverPath != null) {
                showCover(binding, Uri.fromFile(File(playlist.coverPath)))
            }
        }
    }

    override fun attemptExit(binding: FragmentCreatePlaylistBinding) {
        findNavController().navigateUp()
    }

    override fun onPlaylistSaved(name: String) {
        findNavController().navigateUp()
    }

    companion object {
        private const val ARG_PLAYLIST_ID = "playlistId"

        fun createArgs(playlistId: Long): Bundle {
            return bundleOf(ARG_PLAYLIST_ID to playlistId)
        }
    }
}
