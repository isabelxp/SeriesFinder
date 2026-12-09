package com.android.seriesfinder.util

import com.android.seriesfinder.data.cache.Clock
import com.android.seriesfinder.domain.model.Show

/** Reloj controlable para probar la expiración de la cache. */
class TestClock(var current: Long = 0L) : Clock {
    override fun now(): Long = current
}

fun testShow(
    id: Int = 1,
    name: String = "Lost",
    genres: List<String> = listOf("Drama"),
    rating: Double? = 8.0,
): Show = Show(
    id = id,
    name = name,
    summary = "Resumen de $name",
    genres = genres,
    status = "Ended",
    premiered = "2004-09-22",
    ended = "2010-05-23",
    rating = rating,
    network = "ABC",
    language = "English",
    mediumImageUrl = null,
    originalImageUrl = null,
    officialSite = null,
)
