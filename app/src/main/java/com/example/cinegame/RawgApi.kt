package com.example.cinegamehub

import com.example.cinegame.GameResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface RawgApi {

    @GET("games")
    fun getPopularGames(
        @Query("key") apiKey: String="a10396d809d0403899189ffc39767a53", // You must pass your RAWG key here
        @Query("ordering") ordering: String = "-added", // Sorts by popularity
        @Query("page_size") pageSize: Int = 20
    ): Call<GameResponse>

    @GET("games")
    fun searchGames(
        @Query("key") apiKey: String,
        @Query("search") searchQuery: String
    ): Call<GameResponse>
}