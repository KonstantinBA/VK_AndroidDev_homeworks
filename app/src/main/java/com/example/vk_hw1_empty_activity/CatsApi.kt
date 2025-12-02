package com.example.vk_hw1_empty_activity

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Загрузка одной страницы списка котиков из CATAAS.
 */
suspend fun loadCatsPage(
    baseUrl: String,
    page: Int,
    pageSize: Int
): List<String> = withContext(Dispatchers.IO) {
    val skip = page * pageSize
    val url = URL("$baseUrl/api/cats?skip=$skip&limit=$pageSize")

    val connection = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 5_000
        readTimeout = 5_000
        setRequestProperty("Accept", "application/json")
    }

    try {
        val code = connection.responseCode
        if (code !in 200..299) {
            throw IOException("HTTP error code $code")
        }

        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val jsonArray = JSONArray(body)

        val ids = mutableListOf<String>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val id = when {
                obj.has("id") -> obj.getString("id")
                obj.has("_id") -> obj.getString("_id")
                else -> continue
            }
            ids.add(id)
        }

        ids
    } finally {
        connection.disconnect()
    }
}
