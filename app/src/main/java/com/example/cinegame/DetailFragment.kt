package com.example.cinegame  // <--- Kept it simple for your folder

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.cinegamehub.models.TvShow // Make sure this matches your model location

class DetailFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Make sure you created fragment_detail.xml in res/layout previously
        return inflater.inflate(R.layout.fragment_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Get the Show Data passed from Home
        val show = arguments?.getSerializable("show_data") as? TvShow

        if (show == null) return

        // 2. Setup UI
        val imgPoster: ImageView = view.findViewById(R.id.imgFullPoster)
        val tvTitle: TextView = view.findViewById(R.id.tvDetailTitle)
        val tvRating: TextView = view.findViewById(R.id.tvDetailRating)
        val tvSummary: TextView = view.findViewById(R.id.tvDetailSummary)
        val btnTrailer: Button = view.findViewById(R.id.btnTrailer)
        val btnWatch: Button = view.findViewById(R.id.btnWatch)

        tvTitle.text = show.name
        tvRating.text = "Rating: ${show.rating?.average ?: "N/A"}"

        // Convert HTML summary to normal text
        tvSummary.text = android.text.Html.fromHtml(show.summary ?: "No description available.", android.text.Html.FROM_HTML_MODE_COMPACT)

        if (show.image != null) {
            Glide.with(this).load(show.image.originalUrl).into(imgPoster)
        }

        // 3. WATCH TRAILER Logic (Opens YouTube Search)
        btnTrailer.setOnClickListener {
            val query = "${show.name} trailer"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$query"))
            startActivity(intent)
        }

        // 4. WATCH WEBSITE Logic (Opens Official Site)
        btnWatch.setOnClickListener {
            if (!show.officialSite.isNullOrEmpty()) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(show.officialSite))
                startActivity(intent)
            } else {
                Toast.makeText(context, "No official link available", Toast.LENGTH_SHORT).show()
            }
        }
    }
}