package com.turkmenksiy.app.data

import kotlinx.serialization.Serializable

@Serializable
data class Catalog(
    val version: Int = 1,
    val paintings: List<CatalogPainting> = emptyList()
)

@Serializable
data class CatalogPainting(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val width: Int,
    val height: Int,
    val colorCount: Int,
    val regionCount: Int,
    val path: String
)

@Serializable
data class RegionsFile(
    val regions: List<RegionEntry> = emptyList()
)

@Serializable
data class RegionEntry(
    val id: Int,
    val colorId: Int
)
