# MovieApp

A simple Android movie browsing app built with MVVM architecture. Uses TMDB API to fetch trending and now playing movies.

## Features

- Browse trending movies
- View now playing movies
- Search movies with debounce
- Bookmark movies (stored locally with Realm)
- Movie details with poster, rating, genres
- Offline support - cached data shown when no network
- Deeplink support (`movieapp://movie/{id}`)

## Tech Stack

- **Kotlin**
- **MVVM** - ViewModel + LiveData
- **Coroutines** - async operations
- **Retrofit** - networking
- **Realm** - local database
- **Glide** - image loading
- **Material 3** - UI components

## Project Structure

```
app/src/main/java/com/example/demo/
├── data/
│   ├── local/           # Realm entities
│   ├── ApiService.kt    # Retrofit API definitions
│   ├── RetrofitClient.kt
│   ├── UiState.kt       # Sealed class for Loading/Success/Error
│   └── *Response.kt     # API response models
├── repository/
│   ├── MovieRepository.kt
│   └── BookmarkRepository.kt
├── vm/
│   ├── HomeViewModel.kt
│   ├── SearchViewModel.kt
│   ├── BookmarksViewModel.kt
│   └── MovieDetailViewModel.kt
├── ui/
│   ├── MainActivity.kt
│   ├── HomeFragment.kt
│   ├── SearchFragment.kt
│   ├── BookmarksFragment.kt
│   └── MovieDetailActivity.kt
└── adapter/
    ├── MovieAdapter.kt
    └── MovieHorizontalAdapter.kt
```

## Setup

1. Clone the repo
2. Get your TMDB API token from [themoviedb.org/settings/api](https://www.themoviedb.org/settings/api)
3. Replace the token in `RetrofitClient.kt`:
   ```kotlin
   private const val AUTH_TOKEN = "Bearer YOUR_TOKEN_HERE"
   ```
4. Build and run

## API Endpoints Used

- `GET /trending/movie/day` - Trending movies
- `GET /movie/now_playing` - Now playing movies
- `GET /search/movie` - Search movies
- `GET /movie/{movie_id}` - Movie details

## Screenshots

*Add screenshots here*

## Notes

- Min SDK: 24
- Target SDK: 34
- Built with Android Studio

---

Feel free to use this as a starting point for your own movie app or interview prep.

