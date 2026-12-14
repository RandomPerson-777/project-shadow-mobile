package com.example.shadowtheater.models

data class Review(
    val id: Int,
    val movieId: Int,
    val userId: String,
    val rating: Int,
    val text: String?
)