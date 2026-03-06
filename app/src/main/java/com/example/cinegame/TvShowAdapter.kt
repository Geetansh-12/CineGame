package com.example.cinegamehub.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cinegame.R
import com.example.cinegamehub.models.TvShow
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
// ... imports ...

class TvShowAdapter(
    private val shows: List<TvShow>,
    private val onItemClick: (TvShow) -> Unit
) : RecyclerView.Adapter<TvShowAdapter.ShowViewHolder>() {
    class ShowViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgPoster: ImageView = view.findViewById(R.id.imgPoster)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvRating: TextView = view.findViewById(R.id.tvRating)
        // REMOVED tvSummary
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShowViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tv_show, parent, false)
        return ShowViewHolder(view)
    }

    override fun onBindViewHolder(holder: ShowViewHolder, position: Int) {
        val show = shows[position]

        holder.tvTitle.text = show.name
        holder.tvRating.text = "${show.rating?.average ?: "N/A"}" // Just the number

        // Load the image
        if (show.image != null) {
            val safeImageUrl = show.image.mediumUrl.replace("http://", "https://")

            Glide.with(holder.itemView.context)
                .load(safeImageUrl)
                .transition(DrawableTransitionOptions.withCrossFade(500)) // 500ms fade-in!
                .placeholder(android.R.color.darker_gray)
                .into(holder.imgPoster)
        } else {
            holder.imgPoster.setImageResource(android.R.color.darker_gray)
        }

        // ==========================================
        // THE MISSING PIECE: THIS MAKES IT CLICKABLE
        // ==========================================
        holder.itemView.setOnClickListener {
            onItemClick(show)
        }
    }

    override fun getItemCount() = shows.size
}