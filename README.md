# MovieMania - Modern Android TV Streaming App

A premium Netflix-like streaming application for Android TV built with Jetpack Compose. Stream movies, TV shows, and anime with automatic subtitle support (English/Sinhala).

## Features

### 🎬 Content

- **Movies** - Trending, popular, and top-rated movies
- **TV Shows** - Full season and episode browsing
- **Anime** - Dedicated anime section
- **Search** - Fast search across all content types
- **Genres** - Browse by genre/category

### ⭐ User Features

- **No Sign Up Required** - Just install and watch
- **Favorites** - Bookmark your favorite content
- **Continue Watching** - Resume where you left off
- **Automatic Subtitles** - English and Sinhala subtitle support
- **Modern UI** - Netflix-inspired interface optimized for TV
- **Remote Control Friendly** - Full D-pad navigation support

### 🎥 Player Features

- **Integrated Vidsrc Player** - High-quality streaming
- **Quality Control** - Multiple quality options
- **Skip Controls** - 10s forward/backward
- **Auto-play Next Episode** - Seamless TV show binge-watching
- **Auto Season Transitions** - Automatically moves to next season

## Setup Instructions

### Prerequisites

- **Android Studio** (latest version recommended)
- **TMDB API Key** - Get it from [https://www.themoviedb.org/settings/api](https://www.themoviedb.org/settings/api)
- **Android TV Device or Emulator** (API 21+)

### Installation Steps

1. **Clone/Open the project** in Android Studio

2. **Add your TMDB API Key**

   Open `Constants.kt` and replace the placeholder:

   ```kotlin
   // File: app/src/main/java/com/moviemania/app/util/Constants.kt
   const val TMDB_API_KEY = "YOUR_TMDB_API_KEY_HERE"
   ```

   Replace `YOUR_TMDB_API_KEY_HERE` with your actual TMDB API key.

3. **Sync Gradle**

   - Click "Sync Now" when prompted
   - Wait for dependencies to download

4. **Run the App**
   - Connect your Android TV device or start an Android TV emulator
   - Click Run button (green triangle) in Android Studio
   - Select your device/emulator

## Project Structure

```
app/
├── src/main/java/com/moviemania/app/
│   ├── data/
│   │   ├── local/          # Room database (Favorites, Continue Watching)
│   │   ├── model/          # Data models
│   │   ├── preferences/    # DataStore preferences
│   │   ├── remote/         # API services (TMDB, Vidsrc)
│   │   └── repository/     # Data repository layer
│   ├── ui/
│   │   ├── components/     # Reusable UI components
│   │   ├── screens/        # App screens
│   │   ├── theme/          # Theme & styling
│   │   └── viewmodel/      # ViewModels
│   ├── util/               # Utilities & constants
│   ├── MainActivity.kt     # Main entry point
│   └── MovieManiaApplication.kt
└── res/                    # Resources (strings, themes, etc.)
```

## Architecture

- **MVVM Pattern** - Model-View-ViewModel architecture
- **Jetpack Compose** - Modern declarative UI
- **Compose for TV** - TV-optimized components
- **Kotlin Coroutines** - Async operations
- **Room Database** - Local data persistence
- **Retrofit** - REST API communication
- **DataStore** - User preferences
- **Coil** - Image loading
- **Navigation Component** - Screen navigation

## API Integration

### TMDB API

- Fetches movie/TV show metadata
- Provides posters, backdrops, ratings
- Delivers cast information and genres

### Vidsrc API

- Streams content via embedded player
- Format: `https://vidsrc.cc/v2/embed/movie/{tmdbId}`
- TV Shows: `https://vidsrc.cc/v2/embed/tv/{imdbId}/{season}/{episode}`

## Usage Guide

### Navigation

- **D-Pad/Arrow Keys** - Navigate between items
- **OK/Enter** - Select item
- **Back Button** - Go back

### Watching Content

1. Browse or search for content
2. Select a movie/show to see details
3. Click "Play" button
4. Player loads with automatic subtitle support

### TV Shows

- View all seasons and episodes
- Select any episode to play
- Auto-plays next episode when current finishes
- Prompts for next season when season ends

### Settings

- Choose subtitle language (English/Sinhala/Off)
- Preferences saved automatically

## Building for Release

1. **Generate Signed APK**

   ```
   Build > Generate Signed Bundle / APK > APK
   ```

2. **Install on Android TV**
   ```
   adb install app-release.apk
   ```

## Troubleshooting

### Issue: "API Key Invalid"

- Verify TMDB API key in Constants.kt
- Ensure API key is activated on TMDB website

### Issue: "Content Not Loading"

- Check internet connection
- Verify API endpoints are accessible
- Check logcat for network errors

### Issue: "Player Not Working"

- Ensure JavaScript is enabled in WebView
- Check if vidsrc.cc is accessible
- Verify TMDB ID is correct

### Issue: "Focus Not Working"

- Ensure using Compose TV components
- Check focusable modifiers are applied

## Known Limitations

- Subtitle integration depends on vidsrc player capabilities
- Content availability depends on vidsrc database
- Sinhala subtitles availability may vary by content

## Future Enhancements

- [ ] Multiple subtitle sources
- [ ] Chromecast support
- [ ] Multiple user profiles
- [ ] Parental controls
- [ ] Download for offline viewing
- [ ] Voice search
- [ ] Recommendations engine

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose for TV
- **Min SDK**: 21 (Android 5.0)
- **Target SDK**: 35 (Android 15)
- **Architecture**: MVVM
- **Database**: Room
- **Networking**: Retrofit + OkHttp
- **Image Loading**: Coil
- **Async**: Kotlin Coroutines + Flow

## Credits

- **TMDB** - Movie/TV metadata
- **Vidsrc** - Streaming player and content
- **Material Icons** - UI icons
- **Jetpack Compose** - UI framework

## License

This project is for personal use only. Please respect content copyrights and streaming service terms.

---

**Note**: Remember to add your TMDB API key in `Constants.kt` before building!
