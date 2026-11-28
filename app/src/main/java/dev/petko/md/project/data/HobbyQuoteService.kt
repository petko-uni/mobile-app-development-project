package dev.petko.md.project.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

internal data class HobbyQuote(val text: String, val author: String)

internal object HobbyQuoteService {
    suspend fun fetchQuote(): HobbyQuote = withContext(Dispatchers.IO) {
        val connection = URL("https://zenquotes.io/api/random").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            connection.setRequestProperty("Accept", "application/json")

            if (connection.responseCode !in 200..299) {
                throw IOException("Quote service returned HTTP ${connection.responseCode}")
            }

            val response = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val quotes = JSONArray(response)
            if (quotes.length() == 0) {
                throw IOException("Quote service returned no quotes")
            }

            val quote = quotes.getJSONObject(0)
            val text = quote.getString("q").trim()
            val author = quote.getString("a").trim()
            if (text.isEmpty() || author.isEmpty()) {
                throw JSONException("Quote service returned an incomplete quote")
            }
            HobbyQuote(text, author)
        } finally {
            connection.disconnect()
        }
    }
}
