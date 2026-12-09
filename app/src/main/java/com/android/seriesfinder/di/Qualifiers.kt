package com.android.seriesfinder.di

import javax.inject.Qualifier

/** Dispatcher para operaciones de entrada/salida (red, cache). */
@Retention(AnnotationRetention.BINARY)
@Qualifier
annotation class IoDispatcher

/** Tiempo de vida (ms) de una entrada de la cache de búsqueda. */
@Retention(AnnotationRetention.BINARY)
@Qualifier
annotation class CacheTtlMillis
