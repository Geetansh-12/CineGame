package com.example.cinegame

import androidx.lifecycle.ViewModel
import com.example.cinegame.Game // Import your Game model!

class GameViewModel : ViewModel() {
    // Now it specifically holds Game data!
    var cachedPopularGames: List<Game> = emptyList()
}