package com.rakshith.mypersonalos.ui.readlisten.data

import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/** Fetches public RSS/Atom XML directly from the publisher. No proxy, no analytics. */
class FeedFetcher(
    private val client: OkHttpClient = defaultClient()
) {
    suspend fun fetch(url: String): String = withContext(Dispatchers.IO) {
        require(url.startsWith("https://")) { "Only https:// feeds are supported." }
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Aranya/1.3 (Android RSS reader)")
            .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml;q=0.9, */*;q=0.1")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("The feed returned HTTP ${response.code}.")
            }
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) throw IOException("The feed was empty.")
            body.take(MAX_FEED_CHARS)
        }
    }

    companion object {
        private const val MAX_FEED_CHARS = 4_000_000

        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .callTimeout(40, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
}
