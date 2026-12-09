package com.android.seriesfinder.data.remote.dto

/**
 * Cada elemento de /search/shows?q= viene envuelto en { score, show }.
 */
data class SearchResultDto(
    val score: Double? = null,
    val show: ShowDto? = null,
)
