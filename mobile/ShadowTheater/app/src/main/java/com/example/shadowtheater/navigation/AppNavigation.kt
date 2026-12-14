package com.example.shadowtheater.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.example.shadowtheater.data.MovieStorage
import com.example.shadowtheater.models.*
import com.example.shadowtheater.screens.*

private enum class AppScreen {
    LOGIN, HOME, MOVIES, DETAILS, MOVIE_FORM
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShadowTheaterNavigation() {
    var currentScreen by remember { mutableStateOf(AppScreen.LOGIN) }
    var listScreen by remember { mutableStateOf(AppScreen.HOME) } // kam se vrnemo iz podrobnosti
    var username by remember { mutableStateOf("") }
    var isAdmin by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedId by remember { mutableStateOf<Int?>(null) }
    var menuOpen by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val storage = remember { MovieStorage(context) }

    var movies by remember {
        mutableStateOf(
            storage.loadMovies() ?: listOf(
                "Inception" to 2010,
                "Interstellar" to 2014,
                "The Dark Knight" to 2008,
                "Avatar" to 2009,
                "Titanic" to 1997
            ).mapIndexed { i, (title, year) -> Movie(i + 1, title, year, null, null) }
        )
    }
    var follows by remember { mutableStateOf(storage.loadFollows()) }
    var reviews by remember { mutableStateOf(storage.loadReviews()) }

    // shrani ob vsaki spremembi
    LaunchedEffect(movies, follows, reviews) {
        storage.save(movies, follows, reviews)
    }

    if (currentScreen == AppScreen.LOGIN) {
        Login(
            errorMessage = errorMessage,
            onLogin = { name, password ->
                if ((name == "admin" && password == "admin") ||
                    (name == "user" && password == "user")
                ) {
                    username = name
                    isAdmin = name == "admin"
                    errorMessage = null
                    currentScreen = AppScreen.HOME
                } else {
                    errorMessage = "Incorrect username or password"
                }
            }
        )
        return
    }

    val followedIds = follows.filter { it.userId == username }.map { it.movieId }.toSet()
    val selected = movies.find { it.id == selectedId }

    fun toggleFollow(movieId: Int) {
        val follow = MovieFollow(username, movieId)
        follows = if (follow in follows) follows - follow else follows + follow
    }

    fun openDetails(movieId: Int) {
        selectedId = movieId
        listScreen = currentScreen
        currentScreen = AppScreen.DETAILS
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ShadowTheater") },
                navigationIcon = {
                    Box {
                        TextButton(onClick = { menuOpen = true }) {
                            Text("☰", fontSize = 24.sp)
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Home") },
                                onClick = { menuOpen = false; currentScreen = AppScreen.HOME }
                            )
                            DropdownMenuItem(
                                text = { Text("Movies") },
                                onClick = { menuOpen = false; currentScreen = AppScreen.MOVIES }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Logout", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    menuOpen = false
                                    username = ""
                                    isAdmin = false
                                    currentScreen = AppScreen.LOGIN
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (currentScreen) {
                AppScreen.HOME -> Home(
                    username = username,
                    movies = movies.filter { it.id in followedIds },
                    reviews = reviews,
                    onMovieClick = ::openDetails,
                    onToggleFollow = ::toggleFollow
                )

                AppScreen.MOVIES -> Movies(
                    movies = movies,
                    reviews = reviews,
                    followedIds = followedIds,
                    isAdmin = isAdmin,
                    onMovieClick = ::openDetails,
                    onToggleFollow = ::toggleFollow,
                    onAddMovie = {
                        selectedId = null
                        currentScreen = AppScreen.MOVIE_FORM
                    }
                )

                AppScreen.DETAILS -> if (selected != null) {
                    MovieDetails(
                        movie = selected,
                        username = username,
                        isAdmin = isAdmin,
                        isFollowed = selected.id in followedIds,
                        reviews = reviews.filter { it.movieId == selected.id },
                        onToggleFollow = { toggleFollow(selected.id) },
                        onSaveReview = { rating, text ->
                            // en uporabnik = ena ocena na film
                            val others = reviews.filterNot {
                                it.movieId == selected.id && it.userId == username
                            }
                            val id = (reviews.maxOfOrNull { it.id } ?: 0) + 1
                            reviews = others + Review(id, selected.id, username, rating, text)
                        },
                        onEdit = { currentScreen = AppScreen.MOVIE_FORM },
                        onDelete = {
                            if (isAdmin) {
                                movies = movies.filterNot { it.id == selected.id }
                                follows = follows.filterNot { it.movieId == selected.id }
                                reviews = reviews.filterNot { it.movieId == selected.id }
                                currentScreen = listScreen
                            }
                        },
                        onBack = { currentScreen = listScreen }
                    )
                }

                AppScreen.MOVIE_FORM -> {
                    val back = if (selected != null) AppScreen.DETAILS else AppScreen.MOVIES
                    AddMovie(
                        movie = selected,
                        onSave = { title, year, description, posterUrl ->
                            if (isAdmin) {
                                movies = if (selected == null) {
                                    val id = (movies.maxOfOrNull { it.id } ?: 0) + 1
                                    movies + Movie(id, title, year, description, posterUrl)
                                } else {
                                    movies.map {
                                        if (it.id == selected.id) {
                                            it.copy(
                                                title = title,
                                                year = year,
                                                description = description,
                                                posterUrl = posterUrl
                                            )
                                        } else it
                                    }
                                }
                            }
                            currentScreen = back
                        },
                        onBack = { currentScreen = back }
                    )
                }

                AppScreen.LOGIN -> Unit
            }
        }
    }
}
