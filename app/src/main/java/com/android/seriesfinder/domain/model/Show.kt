package com.android.seriesfinder.domain.model

/**
 * Modelo de dominio de una serie. Es independiente de la API y de Android:
 * la capa de datos mapea los DTO de TVMaze a este modelo.
 */
data class Show(
    val id: Int,
    val name: String,
    val summary: String?,
    val genres: List<String>,
    val status: String?,
    val premiered: String?,
    val ended: String?,
    val rating: Double?,
    val network: String?,
    val language: String?,
    val mediumImageUrl: String?,
    val originalImageUrl: String?,
    val officialSite: String?,
) {
    /** Año de estreno derivado de [premiered] (formato yyyy-MM-dd). */
    val premiereYear: String? get() = premiered?.take(4)?.ifBlank { null }
}
