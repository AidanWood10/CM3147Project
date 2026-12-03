
package com.example.clickergame

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class LeaderboardEntry(
    val playerName: String,
    val score: Int,
    val timestamp: Long
)

class FirebaseRepository {

    private val databaseUrl =
        BuildConfig.FIREBASE_DATABASE_URL.trimEnd('/')

    private val apiKey =
        BuildConfig.FIREBASE_API_KEY

    private var idToken: String? = null

    private suspend fun authenticate(): String =
        withContext(Dispatchers.IO) {

            idToken?.let {
                return@withContext it
            }

            val url = URL(
                "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$apiKey"
            )

            val connection =
                url.openConnection() as HttpURLConnection

            try {
                connection.requestMethod = "POST"
                connection.doOutput = true

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                connection.outputStream.use {
                    it.write(
                        """{"returnSecureToken":true}"""
                            .toByteArray()
                    )
                }

                val responseCode =
                    connection.responseCode

                val responseStream =
                    if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                val response =
                    responseStream.bufferedReader()
                        .use { it.readText() }

                if (responseCode !in 200..299) {
                    throw Exception(
                        "Firebase authentication failed: $response"
                    )
                }

                val token =
                    JSONObject(response).getString("idToken")

                idToken = token

                token

            } finally {
                connection.disconnect()
            }
        }

    suspend fun uploadScore(
        playerName: String,
        score: Int
    ) = withContext(Dispatchers.IO) {

        val token = authenticate()

        val data = JSONObject().apply {
            put("playerName", playerName)
            put("score", score)
            put("timestamp", System.currentTimeMillis())
        }

        val encodedToken =
            URLEncoder.encode(token, "UTF-8")

        val url = URL(
            "$databaseUrl/leaderboard.json?auth=$encodedToken"
        )

        val connection =
            url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.doOutput = true

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            connection.outputStream.use {
                it.write(data.toString().toByteArray())
            }

            val responseCode =
                connection.responseCode

            if (responseCode !in 200..299) {

                val error = connection.errorStream
                    ?.bufferedReader()
                    ?.use { it.readText() }

                throw Exception(
                    "Score upload failed: $responseCode $error"
                )
            }

        } finally {
            connection.disconnect()
        }
    }

    suspend fun getLeaderboard(): List<LeaderboardEntry> =
        withContext(Dispatchers.IO) {

            val token = authenticate()

            val encodedToken =
                URLEncoder.encode(token, "UTF-8")

            val url = URL(
                "$databaseUrl/leaderboard.json" +
                        "?orderBy=%22score%22" +
                        "&limitToLast=10" +
                        "&auth=$encodedToken"
            )

            val connection =
                url.openConnection() as HttpURLConnection

            try {
                connection.requestMethod = "GET"

                val responseCode =
                    connection.responseCode

                val responseStream =
                    if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                val response =
                    responseStream.bufferedReader()
                        .use { it.readText() }

                if (responseCode !in 200..299) {
                    throw Exception(
                        "Leaderboard download failed: $responseCode $response"
                    )
                }

                if (response == "null") {
                    return@withContext emptyList()
                }

                val json = JSONObject(response)

                val entries =
                    mutableListOf<LeaderboardEntry>()

                val keys = json.keys()

                while (keys.hasNext()) {

                    val item =
                        json.getJSONObject(keys.next())

                    entries.add(
                        LeaderboardEntry(
                            playerName = item.optString(
                                "playerName",
                                "Player"
                            ),
                            score = item.optInt("score"),
                            timestamp = item.optLong("timestamp")
                        )
                    )
                }

                entries.sortedByDescending {
                    it.score
                }

            } finally {
                connection.disconnect()
            }
        }
}
