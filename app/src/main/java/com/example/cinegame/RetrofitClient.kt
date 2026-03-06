package com.example.cinegamehub.api

import com.example.cinegamehub.Constants
import com.example.cinegamehub.RawgApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // 1. Your existing TVMaze connection (Movies & Shows)
    val api: TvMazeApi by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TvMazeApi::class.java)
    }

    // 2. Your NEW RAWG connection (Video Games)
    val rawgApi: RawgApi by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.RAWG_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RawgApi::class.java)
    }
}