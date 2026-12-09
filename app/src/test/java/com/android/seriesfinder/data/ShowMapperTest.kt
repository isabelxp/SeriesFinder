package com.android.seriesfinder.data

import com.android.seriesfinder.data.mapper.toDomain
import com.android.seriesfinder.data.remote.dto.ImageDto
import com.android.seriesfinder.data.remote.dto.NetworkDto
import com.android.seriesfinder.data.remote.dto.RatingDto
import com.android.seriesfinder.data.remote.dto.ShowDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShowMapperTest {

    @Test
    fun `strips html tags from summary`() {
        val dto = ShowDto(id = 1, name = "Lost", summary = "<p>Hello <b>world</b></p>")

        val show = dto.toDomain()

        assertEquals("Hello world", show?.summary)
    }

    @Test
    fun `returns null when id is missing`() {
        assertNull(ShowDto(id = null, name = "No id").toDomain())
    }

    @Test
    fun `maps nested rating network and image`() {
        val dto = ShowDto(
            id = 2,
            name = "Show",
            genres = listOf("Drama", "Crime"),
            premiered = "2008-01-20",
            rating = RatingDto(average = 8.5),
            network = NetworkDto(name = "HBO"),
            image = ImageDto(medium = "m.jpg", original = "o.jpg"),
        )

        val show = dto.toDomain()!!

        assertEquals(8.5, show.rating!!, 0.0)
        assertEquals("HBO", show.network)
        assertEquals("o.jpg", show.originalImageUrl)
        assertEquals(listOf("Drama", "Crime"), show.genres)
        assertEquals("2008", show.premiereYear)
    }
}
