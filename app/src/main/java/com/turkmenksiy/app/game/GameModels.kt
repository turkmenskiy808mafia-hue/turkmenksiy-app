package com.turkmenksiy.app.game

import kotlinx.serialization.Serializable

@Serializable
data class Palette(
    val colors: Map<String, String>
)

@Serializable
data class RegionInfo(
    val id: Int,
    val colorId: Int
)

@Serializable
data class PaintingMeta(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val width: Int,
    val height: Int
)
