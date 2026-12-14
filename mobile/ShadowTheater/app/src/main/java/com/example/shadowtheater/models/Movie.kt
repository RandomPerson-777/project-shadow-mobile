package com.example.shadowtheater.models

data class Movie(
    val id: Int,
    val title: String,
    val year: Int,
    val description: String?,
    val posterUrl: String?
)
