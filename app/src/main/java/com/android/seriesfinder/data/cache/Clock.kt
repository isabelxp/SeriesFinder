package com.android.seriesfinder.data.cache

/**
 * Abstracción del reloj para poder controlar el tiempo en los tests
 * (verificación de expiración de cache).
 */
fun interface Clock {
    fun now(): Long
}
