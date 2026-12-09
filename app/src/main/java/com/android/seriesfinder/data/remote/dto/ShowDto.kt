package com.android.seriesfinder.data.remote.dto

/**
 * Representa el objeto "show" de TVMaze, tanto en /search/shows como en /shows/{id}.
 * Todos los campos son nullable porque la API puede omitirlos.
 */
data class ShowDto(
    val id: Int? = null,
    val name: String? = null,
    val genres: List<String>? = null,
    val status: String? = null,
    val premiered: String? = null,
    val ended: String? = null,
    val officialSite: String? = null,
    val language: String? = null,
    val summary: String? = null,
    val rating: RatingDto? = null,
    val network: NetworkDto? = null,
    val image: ImageDto? = null,
)

data class RatingDto(
    val average: Double? = null,
)

data class NetworkDto(
    val name: String? = null,
)

data class ImageDto(
    val medium: String? = null,
    val original: String? = null,
)
