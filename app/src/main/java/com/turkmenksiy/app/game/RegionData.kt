package com.turkmenksiy.app.game

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor

class RegionData(
    val regionMask: IntArray,
    val width: Int,
    val height: Int,
    val colorIdByRegion: Map<Int, Int>
) {
    val allRegionIds: Set<Int> = colorIdByRegion.keys
    private val colored = mutableSetOf<Int>()

    var progressBitmap: Bitmap? = null
    private var currentPalette: Palette = Palette(emptyMap())

    fun setPalette(p: Palette) { currentPalette = p }

    fun isColored(regionId: Int): Boolean = regionId in colored

    fun colorOf(regionId: Int): Int? = colorIdByRegion[regionId]

    fun colorRegion(regionId: Int): Boolean {
        if (regionId in colored) return false
        colored.add(regionId)
        repaintRegion(regionId)
        return true
    }

    fun uncolorRegion(regionId: Int): Boolean {
        if (regionId !in colored) return false
        colored.remove(regionId)
        eraseRegion(regionId)
        return true
    }

    fun firstUnfinishedColorId(): Int {
        for (rid in allRegionIds) {
            if (rid !in colored) return colorIdByRegion[rid] ?: 1
        }
        return 1
    }

    fun findUncoloredRegion(colorId: Int): Int? {
        for (rid in allRegionIds) {
            if (rid !in colored && colorIdByRegion[rid] == colorId) return rid
        }
        return null
    }

    fun findAnyUncoloredRegion(): Int? {
        for (rid in allRegionIds) {
            if (rid !in colored) return rid
        }
        return null
    }

    fun regionCenter(rid: Int): Pair<Int, Int>? {
        var sx = 0L; var sy = 0L; var n = 0
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (regionMask[y * width + x] == rid) { sx += x; sy += y; n++ }
            }
        }
        return if (n == 0) null else (sx / n).toInt() to (sy / n).toInt()
    }

    private fun repaintRegion(regionId: Int) {
        val bmp = progressBitmap ?: return
        val colorId = colorIdByRegion[regionId] ?: return
        val color = PaletteColors.get(colorId, currentPalette) ?: return
        val bounds = boundsOfRegion(regionId) ?: return
        for (y in bounds.top..bounds.bottom) {
            for (x in bounds.left..bounds.right) {
                val idx = y * width + x
                if (regionMask[idx] == regionId) bmp.setPixel(x, y, color)
            }
        }
    }

    private fun eraseRegion(regionId: Int) {
        val bmp = progressBitmap ?: return
        val bounds = boundsOfRegion(regionId) ?: return
        for (y in bounds.top..bounds.bottom) {
            for (x in bounds.left..bounds.right) {
                val idx = y * width + x
                if (regionMask[idx] == regionId) bmp.setPixel(x, y, AndroidColor.TRANSPARENT)
            }
        }
    }

    data class Bounds(val left: Int, val top: Int, val right: Int, val bottom: Int)

    private fun boundsOfRegion(regionId: Int): Bounds? {
        var l = width; var t = height; var r = -1; var b = -1
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (regionMask[y * width + x] == regionId) {
                    if (x < l) l = x
                    if (x > r) r = x
                    if (y < t) t = y
                    if (y > b) b = y
                }
            }
        }
        return if (r < 0) null else Bounds(l, t, r, b)
    }
}

object PaletteColors {
    private val cache = mutableMapOf<Int, Int>()
    fun get(colorId: Int, palette: Palette): Int? {
        cache[colorId]?.let { return it }
        val hex = palette.colors[colorId.toString()] ?: return null
        val c = try {
            AndroidColor.parseColor(hex)
        } catch (e: Exception) {
            return null
        }
        cache[colorId] = c
        return c
    }
}
