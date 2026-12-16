package com.turkmenksiy.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.net.URL

class CatalogRepository(private val context: Context) {

    private val baseUrl = "https://raw.githubusercontent.com/turkmenskiy808mafia-hue/turkmenksiy-catalog/main/"

    private val json = Json { ignoreUnknownKeys = true }

    private val catalogCache = File(context.cacheDir, "catalog.json")

    suspend fun loadCatalog(forceRefresh: Boolean = false): Catalog {
        return withContext(Dispatchers.IO) {
            if (!forceRefresh && catalogCache.exists()) {
                try {
                    return@withContext json.decodeFromString<Catalog>(catalogCache.readText())
                } catch (_: Exception) { }
            }
            val text = fetchUrl("${baseUrl}catalog.json")
            catalogCache.writeText(text)
            json.decodeFromString<Catalog>(text)
        }
    }

    suspend fun downloadPaintingFile(painting: CatalogPainting, filename: String): File {
        return withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "paintings/${painting.id}").apply { mkdirs() }
            val file = File(dir, filename)
            if (file.exists() && file.length() > 0) return@withContext file
            val url = "${baseUrl}${painting.path}/$filename"
            file.writeBytes(fetchBytes(url))
            file
        }
    }

    private fun fetchUrl(url: String): String {
        return URL(url).openStream().bufferedReader().use { it.readText() }
    }

    private fun fetchBytes(url: String): ByteArray {
        return URL(url).openStream().use { it.readBytes() }
    }
}
