package com.example.cinegame

import com.google.gson.annotations.SerializedName
import java.io.Serializable

// RAWG wraps the list of games in a "results" array
data class GameResponse(
    @SerializedName("results") val results: List<Game>
)

data class Game(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,

    // RAWG uses "background_image" instead of "image"
    @SerializedName("background_image") val backgroundImage: String?,

    @SerializedName("rating") val rating: Double?,

    // We can use this for your sorting filters later!
    @SerializedName("released") val released: String?
) : Serializable