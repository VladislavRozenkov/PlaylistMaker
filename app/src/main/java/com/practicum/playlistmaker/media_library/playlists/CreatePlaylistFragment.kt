package com.practicum.playlistmaker.media_library.playlists

import android.net.Uri
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.databinding.FragmentCreatePlaylistBinding
import kotlin.math.roundToInt
import org.koin.androidx.viewmodel.ext.android.viewModel

open class CreatePlaylistFragment : Fragment(R.layout.fragment_create_playlist) {

    protected open val viewModel: CreatePlaylistViewModel by viewModel()
    protected open val saveErrorMessage = R.string.playlist_creation_error

    private val pickCoverLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onCoverSelected(uri)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentCreatePlaylistBinding.bind(view)
        binding.playlistCoverContainer.clipToOutline = true

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            root.updatePadding(bottom = (keyboard.bottom - bars.bottom).coerceAtLeast(0))
            insets
        }

        binding.playlistNameEditText.doAfterTextChanged { text ->
            viewModel.onNameChanged(text.toString())
        }

        viewModel.isCreateEnabled.observe(viewLifecycleOwner) { isEnabled ->
            binding.createPlaylistButton.isEnabled = isEnabled
        }

        binding.toolbar.setNavigationOnClickListener {
            attemptExit(binding)
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            attemptExit(binding)
        }

        binding.playlistCoverContainer.setOnClickListener {
            pickCoverLauncher.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        viewModel.coverUri.observe(viewLifecycleOwner) { uri ->
            if (uri != null) {
                showCover(binding, uri)
            }
        }

        binding.createPlaylistButton.setOnClickListener {
            viewModel.savePlaylist(
                name = binding.playlistNameEditText.text.toString(),
                description = binding.playlistDescriptionEditText.text.toString()
            )
        }

        viewModel.saveResult.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { result ->
                when (result) {
                    is CreatePlaylistSaveResult.Success -> {
                        onPlaylistSaved(result.name)
                    }

                    CreatePlaylistSaveResult.Error -> {
                        Toast.makeText(
                            requireContext(),
                            saveErrorMessage,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    protected fun showCover(binding: FragmentCreatePlaylistBinding, uri: Uri) {
        binding.playlistCoverPlaceholder.isVisible = false
        binding.playlistCoverImage.isVisible = true

        Glide.with(this)
            .load(uri)
            .centerCrop()
            .error(R.drawable.snake)
            .into(binding.playlistCoverImage)
    }

    protected open fun onPlaylistSaved(name: String) {
        val activity = requireActivity()

        val message = getString(
            R.string.playlist_created,
            name
        )

        findNavController().navigateUp()

        val snackbar = Snackbar.make(
            activity.findViewById(android.R.id.content),
            message,
            Snackbar.LENGTH_LONG
        )
            .setBackgroundTint(
                ContextCompat.getColor(
                    activity,
                    R.color.snackbar_background
                )
            )
            .setTextColor(
                ContextCompat.getColor(
                    activity,
                    R.color.snackbar_text
                )
            )

        val density = resources.displayMetrics.density

        val height = (48 * density).roundToInt()
        val margin = (16 * density).roundToInt()

        snackbar.view.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            height,
            Gravity.BOTTOM
        ).apply {
            setMargins(margin, 0, margin, margin)
        }

        val textView = snackbar.view.findViewById<TextView>(
            com.google.android.material.R.id.snackbar_text
        )

        textView.apply {
            typeface = ResourcesCompat.getFont(
                activity,
                R.font.ys_display_regular
            )

            setTextSize(
                TypedValue.COMPLEX_UNIT_SP,
                14f
            )

            letterSpacing = 0f
            gravity = Gravity.CENTER
            textAlignment = View.TEXT_ALIGNMENT_CENTER
        }

        snackbar.show()
    }

    protected open fun attemptExit(binding: FragmentCreatePlaylistBinding) {

        val hasUnsavedData =
            !binding.playlistNameEditText.text.isNullOrEmpty() ||
                    !binding.playlistDescriptionEditText.text.isNullOrEmpty() ||
                    viewModel.coverUri.value != null

        if (!hasUnsavedData) {
            findNavController().navigateUp()
            return
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.finish_playlist_creation)
            .setMessage(R.string.unsaved_playlist_data)
            .setNegativeButton(R.string.cancel_playlist_creation, null)
            .setPositiveButton(R.string.finish_playlist_creation_button) { _, _ ->
                findNavController().navigateUp()
            }
            .show()
    }
}
