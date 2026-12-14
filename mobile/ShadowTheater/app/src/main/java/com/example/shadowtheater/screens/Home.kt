package com.example.shadowtheater.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.shadowtheater.models.Movie
import com.example.shadowtheater.models.Review

@Composable
fun Home(
    username: String,
    movies: List<Movie>,
    reviews: List<Review>,
    onMovieClick: (Int) -> Unit,
    onToggleFollow: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Welcome, $username!", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        if (movies.isEmpty()) {
            Text("You're not following any movies.")
        } else {
            MovieList(
                movies = movies,
                reviews = reviews,
                followedIds = movies.map { it.id }.toSet(),
                onMovieClick = onMovieClick,
                onToggleFollow = onToggleFollow
            )
        }
    }
}
