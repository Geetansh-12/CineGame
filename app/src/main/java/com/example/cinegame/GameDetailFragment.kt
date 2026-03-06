package com.example.cinegame // Update this if it sits in a different folder!

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide

class GameDetailFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_game_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Get the Game Data passed from the GameAdapter
        val game = arguments?.getSerializable("game_data") as? Game

        if (game == null) return

        // 2. Find UI Elements (Matching the specific game IDs)
        val imgPoster: ImageView = view.findViewById(R.id.imgGamePoster)
        val tvTitle: TextView = view.findViewById(R.id.tvGameTitle)
        val tvRating: TextView = view.findViewById(R.id.tvGameRating)
        val tvSummary: TextView = view.findViewById(R.id.tvGameSummary)
        val btnTrailer: Button = view.findViewById(R.id.btnGameTrailer)
        val btnPlay: Button = view.findViewById(R.id.btnGamePlay)

        // 3. Populate Data
        tvTitle.text = game.name
        tvRating.text = "Rating: ${game.rating ?: "N/A"}"

        // RAWG's basic list doesn't give full descriptions, so we show the release date instead!
        tvSummary.text = "Released on: ${game.released ?: "Unknown Date"}"

        // Load image (RAWG uses 'background_image')
        if (!game.backgroundImage.isNullOrEmpty()) {
            Glide.with(this)
                .load(game.backgroundImage)
                .into(imgPoster)
        }

        // 4. WATCH TRAILER Button (Opens YouTube)
        btnTrailer.setOnClickListener {
            val query = "${game.name} official gameplay trailer"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$query"))
            startActivity(intent)
        }

        // 5. PLAY GAME Button (Opens Google Search for store links)
        btnPlay.setOnClickListener {
            val query = "Buy ${game.name} game"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$query"))
            startActivity(intent)
        }
    }
}