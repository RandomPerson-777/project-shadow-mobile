package com.example.shadowtheater.models

data class Comment(
    val id: Int,
    val reviewId: Int,
    val userId: String,
    val text: String
)