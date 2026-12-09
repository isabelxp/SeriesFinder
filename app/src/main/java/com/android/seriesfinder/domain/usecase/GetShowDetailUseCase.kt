package com.android.seriesfinder.domain.usecase

import com.android.seriesfinder.domain.model.Show
import com.android.seriesfinder.domain.repository.ShowRepository
import javax.inject.Inject

/** Caso de uso que recupera el detalle de una serie concreta. */
class GetShowDetailUseCase @Inject constructor(
    private val repository: ShowRepository,
) {
    suspend operator fun invoke(id: Int): Show = repository.getShowDetail(id)
}
