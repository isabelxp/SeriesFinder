package com.android.seriesfinder.presentation.common

import java.io.IOException

/** Traduce una excepción a un mensaje legible para el usuario. */
fun Throwable.toUserMessage(): String = when (this) {
    is IOException -> "No hay conexión. Revisa tu internet e inténtalo de nuevo."
    else -> "Ocurrió un error al cargar. Inténtalo de nuevo."
}
