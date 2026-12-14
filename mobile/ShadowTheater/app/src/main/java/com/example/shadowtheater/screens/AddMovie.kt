package com.example.shadowtheater.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.shadowtheater.models.Movie

// movie == null pomeni dodajanje, sicer urejanje
@Composable
fun AddMovie(
    movie: Movie?,
    onSave: (String, Int, String?, String?) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(movie?.title ?: "") }
    var year by remember { mutableStateOf(movie?.year?.toString() ?: "") }
    var description by remember { mutableStateOf(movie?.description ?: "") }
    var posterUrl by remember { mutableStateOf(movie?.posterUrl ?: "") }

    val yearNumber = year.toIntOrNull()
    val valid = title.isNotBlank() && yearNumber != null && yearNumber in 1888..2100

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            if (movie == null) "Add a movie" else "Edit movie",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Movie title") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = year,
            onValueChange = { year = it },
            label = { Text("Release year") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description (optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        OutlinedTextField(
            value = posterUrl,
            onValueChange = { posterUrl = it },
            label = { Text("Poster image link (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (valid) {
                    onSave(
                        title.trim(),
                        yearNumber!!,
                        description.trim().ifEmpty { null },
                        posterUrl.trim().ifEmpty { null }
                    )
                }
            },
            enabled = valid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save movie")
        }

        TextButton(onClick = onBack) {
            Text("Cancel")
        }
    }
}
