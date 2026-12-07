package com.example.cryptowatch.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class QuoteLoader(
    private val apiUrl: String = API_URL,
    private val apiKey: String = API_KEY
) {

    suspend fun loadQuotes(crypto: Crypto): Result<List<Quote>> = withContext(Dispatchers.IO) {
        runCatching { fetchQuotes(crypto) }
    }

    private fun fetchQuotes(crypto: Crypto): List<Quote> {
        if (apiKey.isBlank()) {
            throw IOException("Не задан API-ключ CryptoCompare")
        }

        val url = String.format(Locale.US, apiUrl, crypto.symbol) + "&api_key=$apiKey"

        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
        }

        try {
            val responseCode = connection.responseCode
            val body = (if (responseCode in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader()
                ?.use { it.readText() }
                .orEmpty()

            val json = JSONObject(body)

            if (responseCode !in 200..299) {
                throw IOException(readErrorMessage(json, responseCode))
            }

            if (json.optString("Response").equals("Error", ignoreCase = true)) {
                throw IOException(readErrorMessage(json, responseCode))
            }

            val quotes = Fiat.entries.mapNotNull { fiat ->
                val price = json.optDouble(fiat.code.uppercase(), Double.NaN)
                if (price.isNaN()) {
                    null
                } else {
                    Quote(
                        symbol = crypto.symbol,
                        currency = fiat.code.uppercase(),
                        price = price
                    )
                }
            }

            if (quotes.isEmpty()) {
                throw IOException("API не вернул котировки для ${crypto.symbol}")
            }

            return quotes
        } finally {
            connection.disconnect()
        }
    }

    private fun readErrorMessage(json: JSONObject, responseCode: Int): String {
        val message = json.optString("Message").ifBlank {
            json.optJSONObject("Err")?.optString("message").orEmpty()
        }
        return message.ifBlank { "HTTP $responseCode" }
    }

    companion object {
        private const val API_URL =
            "https://min-api.cryptocompare.com/data/price?fsym=%s&tsyms=USD,JPY,EUR"
        private const val API_KEY = "https://min-api.cryptocompare.com/data/price?fsym=BTC&tsyms=USD,JPY,EUR&api_key=secret_key"

        private const val TIMEOUT_MS = 15_000
    }
}
