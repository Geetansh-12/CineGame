package com.example.cinegame // Make sure this matches your actual package name!

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
// Note: If your Game model is in a different folder, you will need to import it here!

class GameAdapter(
    private var games: List<Game>,
    private val onGameClick: (Game) -> Unit
) : RecyclerView.Adapter<GameAdapter.GameViewHolder>() {

    class GameViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgPoster: ImageView = itemView.findViewById(R.id.imgPoster)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GameViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_game, parent, false)
        return GameViewHolder(view)
    }

    override fun onBindViewHolder(holder: GameViewHolder, position: Int) {
        val game = games[position]

        // 1. Set the Title
        holder.tvTitle.text = game.name

        // 2. Load the Background Image using Glide
        // 2. Load the Background Image using Glide with Smooth Fade
        if (!game.backgroundImage.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(game.backgroundImage)
                .transition(DrawableTransitionOptions.withCrossFade(500)) // 500 millisecond fade-in!
                .placeholder(android.R.color.darker_gray) // Shows a clean gray box while fetching
                .into(holder.imgPoster)
        } else {
            // Fallback if the game has no image
            holder.imgPoster.setImageResource(android.R.color.darker_gray)
        }

        // 3. Handle Clicks to open the GameDetailFragment
        holder.itemView.setOnClickListener {
            onGameClick(game)
        }
    }

    override fun getItemCount(): Int = games.size
}