package com.example.cinegamehub.models

import com.google.gson.annotations.SerializedName
import java.io.Serializable

// TVMaze sends a list of Shows directly. We don't need a "Response" wrapper.
data class TvShow(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,

    // Image is a nested object in TVMaze (it has "medium" and "original")
    @SerializedName("image") val image: ImageContainer?,

    @SerializedName("rating") val rating: RatingContainer?,

    @SerializedName("summary") val summary: String?,
    @SerializedName("officialSite") val officialSite: String?,

    // ADDED THIS LINE: Grabs the premiere date (e.g., "2024-02-14")
    @SerializedName("premiered") val premiered: String?

) : Serializable


// Helper classes to handle the nested data
data class ImageContainer(
    @SerializedName("medium") val mediumUrl: String,
    @SerializedName("original") val originalUrl: String
) : Serializable

data class RatingContainer(
    @SerializedName("average") val average: Double?
) : Serializable

data class SearchResult(
    @SerializedName("show") val show: TvShow
)