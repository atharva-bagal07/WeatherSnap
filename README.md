# WeatherSnap 🌤️

A production-quality Android app that lets users search live weather for any city, capture photo evidence using a custom camera screen, compress the image, add notes, and save weather reports locally.

---

## Features

- **Live Weather Search** — City suggestions via geocoding API with 400ms debounce and in-memory cache. No repeated network calls for the same query.
- **Custom Camera Screen** — Built with CameraX (not Intent). Full camera preview with capture and automatic image compression.
- **Image Compression** — Original image compressed to 60% JPEG quality. Before/after file sizes shown in KB with percentage saved.
- **Local Reports** — Weather snapshot + compressed image + notes saved to Room database. Reports persist across app restarts.
- **Saved Reports Screen** — All reports displayed with photo, weather data, compression stats, timestamp, and notes. Delete with confirmation dialog.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Repository pattern |
| DI | Hilt |
| Navigation | Navigation Compose with animated transitions |
| Networking | Retrofit + OkHttp (debug-only logging interceptor) |
| Local DB | Room |
| Camera | CameraX |
| Image Loading | Coil |
| Async | Kotlin Coroutines + StateFlow |

---

## API

No API key required. Uses [Open-Meteo](https://open-meteo.com/) free APIs:

- **Geocoding:** `https://geocoding-api.open-meteo.com/v1/search`
- **Weather:** `https://api.open-meteo.com/v1/forecast`

Weather fields fetched: `temperature_2m`, `relative_humidity_2m`, `wind_speed_10m`, `surface_pressure`, `weather_code`

---

## Project Structure

    com.example.weathersnap
    ├── data
    │   ├── local
    │   │   ├── dao          # ReportDao
    │   │   └── entity       # ReportEntity
    │   ├── remote
    │   │   ├── api          # GeocodingApiService, WeatherApiService
    │   │   └── model        # ApiModels (DTOs)
    │   └── repository       # WeatherRepository, ReportRepository
    ├── di                   # NetworkModule, DatabaseModule
    ├── domain
    │   └── model            # City, WeatherInfo, WeatherCode mapper
    ├── ui
    │   ├── navigation       # WeatherSnapNavGraph, Screen sealed class
    │   ├── screens
    │   │   ├── weather      # WeatherScreen + WeatherViewModel
    │   │   ├── createreport # CreateReportScreen + CreateReportViewModel
    │   │   ├── camera       # CameraScreen + CapturedImageResult
    │   │   └── reports      # SavedReportsScreen + SavedReportsViewModel
    │   ├── theme            # Color, Typography, Theme
    │   └── components       # Shared composables
    └── utils                # FileUtils (FileProvider URI helper)

    ---

## Setup

1. Clone the repo
2. Open in Android Studio Hedgehog or newer
3. Let Gradle sync complete
4. Run on a physical device or emulator with API 26+
5. No API keys needed — works out of the box

> **Note:** Camera feature requires a physical device or an emulator with camera support enabled.

---

## Developer Judgment Challenge

### Problem: Data loss when navigating Camera → back → CreateReport

When the user taps "Capture Photo" on the Create Report screen, the app navigates to the Camera screen. After capture, it navigates back. The challenge: how do you pass the captured image result back without losing it, and how do you prevent duplicate saves if the user rotates the screen or the process is killed mid-flow?

### My Approach: Shared ViewModel scoped to the back stack entry

Instead of passing image paths as navigation arguments (fragile, size-limited) or using a global singleton (hard to clean up), I scoped `CreateReportViewModel` to the `create_report` back stack entry:

```kotlin
// In NavGraph — Camera screen gets the same ViewModel instance as CreateReport
val createReportEntry = remember(navController) {
    navController.getBackStackEntry(Screen.CreateReport.route)
}
val createReportViewModel: CreateReportViewModel = hiltViewModel(createReportEntry)
```

This means:
- `CameraScreen` and `CreateReportScreen` share the **exact same ViewModel instance**
- When camera captures an image, it calls `createReportViewModel.onImageCaptured(result)` directly
- The image result lives in `StateFlow` inside the ViewModel — survives navigation, rotation, and back stack changes
- When the user leaves `CreateReport` entirely (saves or backs out), the ViewModel is automatically cleared by the Navigation component, cleaning up state

### Why not SavedStateHandle?

`SavedStateHandle` would serialize/deserialize across process death but `CapturedImageResult` contains file paths — if the process is killed, the temp files may also be gone, making the saved paths useless. Storing paths in `SavedStateHandle` would give a false sense of recovery. The ViewModel approach is honest: if the process dies during capture, the user retakes the photo. This is the correct tradeoff.

### Duplicate save prevention

The `isSaved` flag in `CreateReportUiState` is set to `true` after a successful Room insert and triggers a `LaunchedEffect` to navigate away. The Save button is disabled while `isSaving` is true, and a second guard `if (state.isSaving || state.isSaved) return` makes double-tap saves impossible.

### Temp file cleanup

Three cleanup points prevent indefinite file leaks:
1. **Retake photo** — previous temp files (original + compressed) deleted before storing new ones
2. **After save** — original (uncompressed) file deleted; compressed file kept since it's referenced by the saved report
3. **ViewModel cleared without saving** — `onCleared()` deletes both temp files if the report was never saved

### Weather snapshot integrity

Weather data is captured into `WeatherInfo` at city selection time and passed into `CreateReportViewModel` via `setWeather()`. It is never re-fetched during report creation. The Room entity stores a complete snapshot of all weather fields at save time — the saved report always reflects conditions at the moment the user selected the city.

---

## Debug-only Network Logging

OkHttp logging interceptor is only active in debug builds:

```kotlin
if (BuildConfig.ENABLE_LOGGING) {
    addInterceptor(HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    })
}
```

`buildConfigField` is defined in both `debug` and `release` build types. Production builds never log network traffic.

---

## Testing

### Unit Tests — 22/22 Passing

Run with:
```bash
./gradlew test
```

| Test Class | Tests | What's Covered |
|-----------|-------|----------------|
| `WeatherRepositoryTest` | 6 | City search mapping, cache hit on repeated query, empty results, network failure, weather data mapping, WMO weather code conversion |
| `WeatherViewModelTest` | 6 | Initial idle state, query update, short query clears suggestions, city select → success state, city select → error state, selectedWeather flow updated |
| `CreateReportViewModelTest` | 10 | Initial empty state, setWeather, onImageCaptured, onNotesChanged, save blocked without weather, save blocked without image, save success sets isSaved, save failure sets error, duplicate save prevention |

### Compose UI Tests — 8/8 Passing

Run with:
```bash
./gradlew connectedAndroidTest
```

Requires a connected device or running emulator.

| Test | What's Verified |
|------|----------------|
| `weatherCard_showsCityName` | City name renders correctly in weather card |
| `weatherCard_showsTemperature` | Temperature badge renders with correct value |
| `weatherCard_showsCondition` | Weather condition text renders |
| `weatherCard_showsHumidity` | Humidity stat chip renders |
| `weatherCard_showsCreateReportButton` | Create Report button is present |
| `weatherCard_createReportButton_isClickable` | Button triggers navigation callback |
| `savedReports_emptyState_showsMessage` | Empty state title renders when no reports |
| `savedReports_emptyState_showsSubtitle` | Empty state subtitle renders |

---

## Screen Recording

_Add your screen recording link here_
