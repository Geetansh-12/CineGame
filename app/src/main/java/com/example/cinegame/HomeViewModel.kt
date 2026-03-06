package com.example.cinegame // Make sure this matches your folder

import androidx.lifecycle.ViewModel
import com.example.cinegamehub.models.TvShow

class HomeViewModel : ViewModel() {
    // This vault survives theme changes and screen rotations!
    var cachedPopularShows: List<TvShow> = emptyList()
}