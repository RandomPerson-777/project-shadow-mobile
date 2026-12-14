package com.example.shadowtheater.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.shadowtheater.models.Movie
import com.example.shadowtheater.models.Review

@Composable
fun Movies(
    movies: List<Movie>,
    reviews: List<Review>,
    followedIds: Set<Int>,
    isAdmin: Boolean,
    onMovieClick: (Int) -> Unit,
    onToggleFollow: (Int) -> Unit,
    onAddMovie: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Movies", style = MaterialTheme.typography.headlineLarge)

        if (isAdmin) {
            Button(onClick = onAddMovie) {
                Text("Add a movie")
            }
        }

        MovieList(movies, reviews, followedIds, onMovieClick, onToggleFollow)
    }
}

// Skupni seznam za Home in Movies
@Composable
fun MovieList(
    movies: List<Movie>,
    reviews: List<Review>,
    followedIds: Set<Int>,
    onMovieClick: (Int) -> Unit,
    onToggleFollow: (Int) -> Unit
) {
    LazyColumn {
        items(movies, key = { it.id }) { movie ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { onMovieClick(movie.id) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${movie.title} (${movie.year})")
                        Text(
                            averageRating(reviews.filter { it.movieId == movie.id }),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    TextButton(onClick = { onToggleFollow(movie.id) }) {
                        Text(if (movie.id in followedIds) "Unfollow" else "Follow")
                    }
                }
            }
        }
    }
}

fun averageRating(reviews: List<Review>): String =
    if (reviews.isEmpty()) "No ratings yet"
    else "★ %.1f / 5 (%d)".format(reviews.map { it.rating }.average(), reviews.size)
