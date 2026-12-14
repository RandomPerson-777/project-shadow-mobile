package com.example.shadowtheater.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.shadowtheater.models.Movie
import com.example.shadowtheater.models.Review

@Composable
fun MovieDetails(
    movie: Movie,
    username: String,
    isAdmin: Boolean,
    isFollowed: Boolean,
    reviews: List<Review>,
    onToggleFollow: () -> Unit,
    onSaveReview: (Int, String?) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    val myReview = reviews.find { it.userId == username }
    var rating by remember(movie.id) { mutableStateOf(myReview?.rating ?: 0) }
    var text by remember(movie.id) { mutableStateOf(myReview?.text ?: "") }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(movie.title, style = MaterialTheme.typography.headlineMedium)
        Text("${movie.year}")
        Text(averageRating(reviews))

        movie.posterUrl?.let { url ->
            var failed by remember(url) { mutableStateOf(false) }
            Spacer(modifier = Modifier.height(12.dp))
            if (failed) {
                Text("Couldn't load the poster.")
            } else {
                AsyncImage(
                    model = url,
                    contentDescription = "Poster for ${movie.title}",
                    contentScale = ContentScale.Fit,
                    onError = { failed = true },
                    modifier = Modifier.fillMaxWidth().height(320.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(movie.description ?: "No description yet.")
        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onToggleFollow) {
            Text(if (isFollowed) "Unfollow" else "Follow")
        }

        if (isAdmin) {
            Row {
                OutlinedButton(onClick = onEdit) { Text("Edit movie") }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = { confirmDelete = true }) {
                    Text("Delete movie", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Your review", style = MaterialTheme.typography.titleLarge)

        Row {
            for (star in 1..5) {
                Text(
                    text = if (star <= rating) "★" else "☆",
                    fontSize = 36.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { rating = star }
                        .padding(4.dp)
                )
            }
        }

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Write a review (optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Button(
            onClick = { onSaveReview(rating, text.trim().ifEmpty { null }) },
            enabled = rating > 0
        ) {
            Text(if (myReview == null) "Save review" else "Update review")
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Reviews", style = MaterialTheme.typography.titleLarge)

        if (reviews.isEmpty()) {
            Text("No reviews yet.")
        }
        reviews.forEach { review ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${review.userId}  " + "★".repeat(review.rating) + "☆".repeat(5 - review.rating))
                    review.text?.let { Text(it) }
                }
            }
        }

        TextButton(onClick = onBack) {
            Text("Back")
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete movie?") },
            text = { Text("\"${movie.title}\" and its reviews will be removed.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}
