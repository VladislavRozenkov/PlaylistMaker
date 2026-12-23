package com.practicum.playlistmaker.search.presentation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.databinding.ItemTrackBinding
import com.practicum.playlistmaker.core.domain.model.Track
import com.practicum.playlistmaker.core.presentation.formatTrackTime

class TrackAdapter(private val tracks: MutableList<Track>) : RecyclerView.Adapter<TrackAdapter.TrackViewHolder>() {

    var onClick: ((Track) -> Unit)? = null
    var onLongClick: ((Track) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val binding = ItemTrackBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        val track = tracks[position]

        holder.bind(track)

        holder.itemView.setOnClickListener {
            onClick?.invoke(track)
        }

        onLongClick?.let { listener ->
            holder.itemView.setOnLongClickListener {
                listener(track)
                true
            }
        }
    }

    override fun getItemCount() = tracks.size

    class TrackViewHolder(private val binding: ItemTrackBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(track: Track) {
            binding.trackName.text = track.trackName
            binding.artistName.text = track.artistName
            binding.tvTrackTime.text = formatTrackTime(track.trackTimeMillis)

            Glide.with(binding.ivArt.context)
                .load(track.artworkUrl100)
                .placeholder(R.drawable.snake)
                .error(R.drawable.snake)
                .transform(CenterCrop(), RoundedCorners(2))
                .into(binding.ivArt)
        }

    }

    fun updateTracks(newTracks: List<Track>) {
        tracks.clear()
        tracks.addAll(newTracks)
        notifyDataSetChanged()
    }
}
