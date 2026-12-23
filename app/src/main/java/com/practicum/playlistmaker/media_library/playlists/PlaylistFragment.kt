package com.practicum.playlistmaker.media_library.playlists

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.addCallback
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.createBitmap
import androidx.core.graphics.get
import androidx.core.graphics.withScale
import androidx.core.os.bundleOf
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.marginBottom
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.DrawableImageViewTarget
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.core.domain.model.Track
import com.practicum.playlistmaker.databinding.FragmentPlaylistBinding
import com.practicum.playlistmaker.player.presentation.BottomSheetPlaylistViewHolder
import com.practicum.playlistmaker.player.presentation.MediaFragment
import com.practicum.playlistmaker.search.presentation.TrackAdapter
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import java.io.File

class PlaylistFragment : Fragment(R.layout.fragment_playlist) {

    private val viewModel: PlaylistViewModel by viewModel {
        parametersOf(requireArguments().getLong(ARG_PLAYLIST_ID))
    }

    private var dialog: Dialog? = null
    private val coverSample = createBitmap(3, 3)
    private val sampleCanvas = Canvas(coverSample)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentPlaylistBinding.bind(view)
        val tracksAdapter = TrackAdapter(ArrayList())

        binding.tracksRecyclerView.adapter = tracksAdapter

        tracksAdapter.onClick = { track ->
            findNavController().navigate(
                R.id.action_playlistFragment_to_mediaFragment,
                MediaFragment.createArgs(track)
            )
        }

        tracksAdapter.onLongClick = { track ->
            showRemoveTrackDialog(track)
        }

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.shareButton.setOnClickListener {
            sharePlaylist()
        }

        setupBottomSheet(binding)
        setupPlaylistMenu(binding)

        viewModel.screenState.observe(viewLifecycleOwner) { state ->
            render(binding, state)
            tracksAdapter.updateTracks(state.tracks)
        }

        viewModel.playlistError.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(
                    requireContext(),
                    if (viewModel.screenState.value == null) {
                        R.string.playlist_error
                    } else {
                        R.string.playlist_update_error
                    },
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        viewModel.closeScreen.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                findNavController().navigateUp()
            }
        }
    }

    private fun setupBottomSheet(binding: FragmentPlaylistBinding) {
        val behavior = BottomSheetBehavior.from(binding.tracksBottomSheet)
        val minSheetHeight = resources.getDimensionPixelSize(
            R.dimen.playlist_tracks_peek_height
        )

        binding.playlistHeader.addOnLayoutChangeListener { header, _, _, _, _, _, _, _, _ ->
            val button = binding.shareButton
            val infoHeight = button.bottom + button.marginBottom - binding.coverImage.bottom
            val availableHeight = header.height - infoHeight
            val coverHeight = minOf(
                header.width,
                maxOf(binding.toolbar.measuredHeight, availableHeight - minSheetHeight)
            )

            if (binding.coverImage.height != coverHeight) {
                binding.coverImage.updateLayoutParams<ConstraintLayout.LayoutParams> {
                    dimensionRatio = null
                    height = coverHeight
                }
            }

            behavior.peekHeight = maxOf(0, availableHeight - coverHeight)
            updateBackArrowColor(binding)
        }
    }

    private fun render(
        binding: FragmentPlaylistBinding,
        state: PlaylistScreenState
    ) {
        val playlist = state.playlist

        binding.playlistTitle.text = playlist.name
        binding.playlistDescription.text = playlist.description
        binding.playlistDescription.isVisible = playlist.description.isNotBlank()

        binding.playlistInfo.text = getString(
            R.string.playlist_info,
            requireContext().getPlaylistDurationText(state.durationMinutes),
            requireContext().getTrackCountText(state.tracks.size)
        )

        binding.emptyMessage.isVisible = state.tracks.isEmpty()
        binding.tracksRecyclerView.isVisible = state.tracks.isNotEmpty()
        BottomSheetPlaylistViewHolder(binding.playlistMenu.playlist).bind(playlist)

        Glide.with(this)
            .load(playlist.coverPath?.let { File(it) })
            .centerCrop()
            .disallowHardwareConfig()
            .placeholder(R.drawable.playlist_placeholder)
            .error(R.drawable.playlist_placeholder)
            .into(object : DrawableImageViewTarget(binding.coverImage) {
                override fun setResource(resource: Drawable?) {
                    super.setResource(resource)
                    updateBackArrowColor(binding)
                }
            })
    }

    private fun updateBackArrowColor(binding: FragmentPlaylistBinding) {
        val toolbar = binding.toolbar
        val arrowSize = toolbar.navigationIcon?.intrinsicWidth ?: return
        val margin = (toolbar.height - arrowSize) / 2
        val left = if (toolbar.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
            toolbar.width - margin - arrowSize
        } else {
            margin
        }

        // Берём 9 точек под стрелкой с учётом размера и положения обложки.
        val scale = coverSample.width.toFloat() / arrowSize
        sampleCanvas.drawColor(toolbar.context.getColor(R.color.light_gray))
        sampleCanvas.withScale(scale, scale) {
            translate(-left.toFloat(), -margin.toFloat())
            binding.coverImage.draw(this)
        }

        val black = toolbar.context.getColor(R.color.black)
        val white = toolbar.context.getColor(R.color.white)
        var darkPixels = 0

        for (x in 0 until coverSample.width) {
            for (y in 0 until coverSample.height) {
                val pixel = coverSample[x, y]
                val whiteContrast = ColorUtils.calculateContrast(white, pixel)
                val blackContrast = ColorUtils.calculateContrast(black, pixel)
                if (whiteContrast > blackContrast) {
                    darkPixels++
                }
            }
        }

        val color = if (darkPixels > coverSample.width * coverSample.height / 2) white else black
        if (toolbar.navigationIconTint != color) {
            toolbar.setNavigationIconTint(color)
        }
    }

    private fun setupPlaylistMenu(binding: FragmentPlaylistBinding) {
        val menu = binding.playlistMenu
        val behavior = BottomSheetBehavior.from(menu.root)
        behavior.state = BottomSheetBehavior.STATE_HIDDEN

        val backCallback = requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            enabled = false
        ) {
            behavior.state = BottomSheetBehavior.STATE_HIDDEN
        }

        behavior.addBottomSheetCallback(
            object : BottomSheetBehavior.BottomSheetCallback() {
                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    val isVisible = newState != BottomSheetBehavior.STATE_HIDDEN
                    binding.overlay.isVisible = isVisible
                    backCallback.isEnabled = isVisible
                }

                override fun onSlide(bottomSheet: View, slideOffset: Float) {}
            }
        )

        menu.root.doOnLayout {
            val isExpanded = behavior.state == BottomSheetBehavior.STATE_EXPANDED
            binding.overlay.isVisible = isExpanded
            backCallback.isEnabled = isExpanded
        }

        binding.menuButton.setOnClickListener {
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
        }

        binding.overlay.setOnClickListener {
            behavior.state = BottomSheetBehavior.STATE_HIDDEN
        }

        menu.sharePlaylist.setOnClickListener {
            behavior.state = BottomSheetBehavior.STATE_HIDDEN
            sharePlaylist()
        }

        menu.editPlaylist.setOnClickListener {
            val playlist = viewModel.screenState.value?.playlist ?: return@setOnClickListener
            behavior.state = BottomSheetBehavior.STATE_HIDDEN
            findNavController().navigate(
                R.id.action_playlistFragment_to_editPlaylistFragment,
                EditPlaylistFragment.createArgs(playlist.id)
            )
        }

        menu.deletePlaylist.setOnClickListener {
            behavior.state = BottomSheetBehavior.STATE_HIDDEN
            showDeletePlaylistDialog()
        }
    }

    private fun showRemoveTrackDialog(track: Track) {
        dialog = MaterialAlertDialogBuilder(requireContext())
            .setMessage(R.string.remove_track_question)
            .setNegativeButton(R.string.no_button, null)
            .setPositiveButton(R.string.yes_button) { _, _ ->
                viewModel.removeTrack(track.trackId)
            }
            .show()
    }

    private fun showDeletePlaylistDialog() {
        dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_playlist)
            .setMessage(R.string.delete_playlist_question)
            .setNegativeButton(R.string.cancel_playlist_creation, null)
            .setPositiveButton(R.string.delete_button) { _, _ ->
                viewModel.deletePlaylist()
            }
            .show()
    }

    private fun sharePlaylist() {
        val state = viewModel.screenState.value ?: return

        if (state.tracks.isEmpty()) {
            Toast.makeText(
                requireContext(),
                R.string.empty_playlist_share,
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val trackCount = requireContext().getTrackCountText(state.tracks.size)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, state.getShareText(trackCount))
        }

        try {
            startActivity(
                Intent.createChooser(shareIntent, getString(R.string.share_via))
            )
        } catch (exception: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                R.string.toastText,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        dialog?.dismiss()
        dialog = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_PLAYLIST_ID = "playlistId"

        fun createArgs(playlistId: Long): Bundle {
            return bundleOf(ARG_PLAYLIST_ID to playlistId)
        }
    }
}
