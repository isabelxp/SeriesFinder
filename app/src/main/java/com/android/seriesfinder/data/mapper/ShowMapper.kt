package com.android.seriesfinder.data.mapper

import com.android.seriesfinder.data.remote.dto.ShowDto
import com.android.seriesfinder.domain.model.Show

/**
 * Convierte un [ShowDto] de red en el modelo de dominio [Show].
 * Devuelve null si falta el id (un show sin id no es utilizable).
 */
fun ShowDto.toDomain(): Show? {
    val safeId = id ?: return null
    return Show(
        id = safeId,
        name = name.orEmpty(),
        summary = summary.stripHtml().ifBlank { null },
        genres = genres ?: emptyList(),
        status = status,
        premiered = premiered,
        ended = ended,
        rating = rating?.average,
        network = network?.name,
        language = language,
        mediumImageUrl = image?.medium,
        originalImageUrl = image?.original,
        officialSite = officialSite,
    )
}

/**
 * El resumen de TVMaze llega en HTML (<p>...</p>). Lo limpiamos con una
 * función pura para que sea testeable sin el framework de Android.
 */
internal fun String?.stripHtml(): String {
    if (this.isNullOrEmpty()) return ""
    return this
        .replace(Regex("<[^>]*>"), "")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace(Regex("\\s+"), " ")
        .trim()
}
