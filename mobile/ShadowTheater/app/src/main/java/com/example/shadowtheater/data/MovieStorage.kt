package com.example.shadowtheater.data

import android.content.Context
import com.example.shadowtheater.models.*
import org.json.JSONArray
import org.json.JSONObject

class MovieStorage(context: Context) {
    private val prefs =
        context.getSharedPreferences("shadowtheater", Context.MODE_PRIVATE)

    // null = še nič shranjenega (prvi zagon)
    fun loadMovies(): List<Movie>? = load("movies") {
        Movie(
            id = it.getInt("id"),
            title = it.getString("title"),
            year = it.getInt("year"),
            description = it.stringOrNull("description"),
            posterUrl = it.stringOrNull("posterUrl")
        )
    }

    fun loadFollows(): List<MovieFollow> = load("follows") {
        MovieFollow(it.getString("userId"), it.getInt("movieId"))
    } ?: emptyList()

    fun loadReviews(): List<Review> = load("reviews") {
        Review(
            id = it.getInt("id"),
            movieId = it.getInt("movieId"),
            userId = it.getString("userId"),
            rating = it.getInt("rating"),
            text = it.stringOrNull("text")
        )
    } ?: emptyList()

    fun save(movies: List<Movie>, follows: List<MovieFollow>, reviews: List<Review>) {
        prefs.edit()
            .putString("movies", toJson(movies) {
                put("id", it.id)
                put("title", it.title)
                put("year", it.year)
                put("description", it.description)
                put("posterUrl", it.posterUrl)
            })
            .putString("follows", toJson(follows) {
                put("userId", it.userId)
                put("movieId", it.movieId)
            })
            .putString("reviews", toJson(reviews) {
                put("id", it.id)
                put("movieId", it.movieId)
                put("userId", it.userId)
                put("rating", it.rating)
                put("text", it.text)
            })
            .apply()
    }

    private fun <T> load(key: String, parse: (JSONObject) -> T): List<T>? {
        val json = prefs.getString(key, null) ?: return null
        val array = JSONArray(json)
        return List(array.length()) { parse(array.getJSONObject(it)) }
    }

    private fun <T> toJson(items: List<T>, write: JSONObject.(T) -> Unit): String =
        JSONArray(items.map { item -> JSONObject().apply { write(item) } }).toString()

    private fun JSONObject.stringOrNull(key: String): String? =
        if (has(key)) getString(key) else null
}
