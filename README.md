# 🎬 SeriesFinder

Buscador de series para Android. Escribe un título, busca contra la API pública de
**[TVMaze](https://www.tvmaze.com/api)** y abre el detalle de cada serie. Construido con
**Jetpack Compose**, **arquitectura limpia** (Data / Domain / Presentation) y patrón **MVI**.

<p align="center">
  <img src="docs/screenshots/01-splash.png" width="250"/>
  <img src="docs/screenshots/02-search.png" width="250"/>
  <img src="docs/screenshots/03-detail.png" width="250"/>
</p>

<p align="center"><sub>Splash · Búsqueda · Detalle (las capturas son maquetas del diseño en modo oscuro)</sub></p>

---

## ✨ Qué hace

- **Pantalla de búsqueda**: campo de texto + lista de resultados (póster, título, año, géneros y valoración).
- **Búsqueda con cancelación**: al escribir una nueva consulta, la anterior se cancela y nunca se muestran resultados antiguos.
- **Cache por query (5 min)**: si hay un resultado vigente en memoria, se devuelve sin tocar la red.
- **Pantalla de detalle**: póster centrado + valoración, géneros, estado, emisión, cadena, idioma y resumen.
- **Modo oscuro** con acento ámbar en toda la app, y splash con logo propio.

---

## 🧱 Arquitectura

Separación clara en tres capas, con dependencias apuntando siempre hacia el dominio:

```
Presentation  ──►  Domain  ◄──  Data
(Compose, MVI)   (modelos,     (API, cache,
                  casos de uso,  repositorio)
                  interfaces)
```

- **Domain**: modelo `Show`, interfaz `ShowRepository` y casos de uso (`SearchShowsUseCase`,
  `GetShowDetailUseCase`). No conoce Android ni Retrofit.
- **Data**: `TvMazeApi` (Retrofit), DTOs + `mapper` a dominio, `InMemorySearchCache` y
  `ShowRepositoryImpl` (orquesta cache + red).
- **Presentation**: Compose + **MVI**. Cada pantalla tiene su *Contract* (State / Intent / Effect),
  su *ViewModel* y su *Screen*.

### Flujo MVI (búsqueda)

```
Screen ──Intent──► ViewModel ──► UseCase ──► Repository ──► (cache | red)
   ▲                   │
   └──── UiState ◄──────┘   (Effect: navegar al detalle)
```

---

## 🧰 Stack técnico

| Área | Herramienta |
|---|---|
| UI | Jetpack Compose (Material 3) |
| Asincronía | Kotlin Coroutines + Flow |
| Inyección de dependencias | Hilt |
| Red | Retrofit + OkHttp + Gson |
| Imágenes | Coil |
| Navegación | Navigation Compose |
| Tests | JUnit4, MockK, Coroutines-Test, Turbine |

---

## 🚫 Cancelación de tareas

En `SearchViewModel` el texto alimenta un pipeline reactivo:

```kotlin
query
    .debounce(350)              // evita una petición por tecla
    .distinctUntilChanged()     // ignora textos repetidos
    .flatMapLatest { ... }      // CANCELA la búsqueda anterior y su llamada de red
```

`flatMapLatest` cancela la corrutina en curso en cuanto llega una query nueva, por lo que una
respuesta vieja nunca llega a pintarse en pantalla.

---

## 🗃️ Cache por query con expiración

`InMemorySearchCache` guarda los resultados por query con un TTL de **5 minutos** (configurable
en `CacheModule`). El repositorio:

1. Normaliza la query y consulta la cache.
2. Si hay una entrada **vigente**, la devuelve **sin llamar a la red**.
3. Si no existe o **ha expirado**, pide a la red y **actualiza** la cache.

El reloj está abstraído (`Clock`), lo que permite probar la expiración de forma determinista.

---

## 📁 Estructura

```
app/src/main/java/com/android/seriesfinder/
├── data/
│   ├── cache/        # InMemorySearchCache, Clock, CacheEntry
│   ├── mapper/       # ShowDto -> Show (+ limpieza de HTML del resumen)
│   ├── remote/       # TvMazeApi (Retrofit) + dto/
│   └── repository/   # ShowRepositoryImpl (cache + red)
├── domain/
│   ├── model/        # Show
│   ├── repository/   # ShowRepository (interfaz)
│   └── usecase/      # SearchShowsUseCase, GetShowDetailUseCase
├── di/               # Hilt: Network, Cache, Repository, Dispatcher
├── presentation/
│   ├── navigation/   # NavHost + rutas
│   ├── splash/       # SplashScreen
│   ├── search/       # MVI: Contract, ViewModel, Screen + components/
│   ├── detail/       # MVI: Contract, ViewModel, Screen
│   └── common/       # mapeo de errores a mensajes
└── ui/theme/         # tema oscuro (colores, tipografía)
```

---

## ▶️ Cómo ejecutar

Requisitos: Android Studio reciente (AGP 9.4, Gradle 9.6, JDK 17), un dispositivo o emulador con
**API 24+**.

```bash
# Compilar e instalar en un dispositivo/emulador conectado
./gradlew installDebug

# O abre el proyecto en Android Studio y pulsa Run ▶
```

No requiere clave de API: TVMaze es pública.

---

## ✅ Tests

```bash
./gradlew testDebugUnitTest
```

Cobertura de los tests unitarios:

- **Domain** (`SearchShowsUseCaseTest`): caso de uso con repositorio **mockeado** (query vacía no
  llama al repo; query válida delega y devuelve el resultado).
- **Data / cache** (`InMemorySearchCacheTest`, `ShowRepositoryImplTest`): devuelve cacheado antes
  del TTL, expira después, 2ª llamada dentro del TTL **sin red**, y vuelve a red tras expirar.
- **Mapper** (`ShowMapperTest`): limpieza de HTML y mapeo de campos anidados.
- **Presentación** (`SearchViewModelTest`): emite resultados tras el debounce y, ante escritura
  rápida, solo ejecuta la última query (cancelación).

---

## 📝 Créditos

Datos de series proporcionados por la **API de [TVMaze](https://www.tvmaze.com/api)**.
