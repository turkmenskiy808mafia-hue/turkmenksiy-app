package com.turkmenksiy.app.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface

object DemoPainting {

    const val W = 200
    const val H = 200

    val meta = PaintingMeta(
        id = "demo",
        title = "Демо-круг",
        category = "demo",
        difficulty = "easy",
        width = W,
        height = H
    )

    val palette = Palette(
        colors = mapOf(
            "1" to "#E85A4F",
            "2" to "#F2B544",
            "3" to "#4FA36B",
            "4" to "#4F7CAC"
        )
    )

    fun buildRegionData(): RegionData {
        val mask = IntArray(W * H)
        val colorByRegion = mutableMapOf<Int, Int>()

        val cx = W / 2f
        val cy = H / 2f

        for (y in 0 until H) {
            for (x in 0 until W) {
                val dx = x - cx
                val dy = y - cy
                val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                val angle = kotlin.math.atan2(dy, dx) * 180f / Math.PI.toFloat() + 180f

                val regionId = when {
                    dist < 30f -> 1
                    dist < 60f && angle < 90f -> 2
                    dist < 60f && angle < 180f -> 3
                    dist < 60f -> 4
                    dist < 90f && angle < 90f -> 5
                    dist < 90f && angle < 180f -> 6
                    dist < 90f -> 7
                    else -> 0
                }
                mask[y * W + x] = regionId
            }
        }

        colorByRegion[1] = 4
        colorByRegion[2] = 1
        colorByRegion[3] = 2
        colorByRegion[4] = 3
        colorByRegion[5] = 2
        colorByRegion[6] = 1
        colorByRegion[7] = 4

        return RegionData(mask, W, H, colorByRegion)
    }

    fun buildNumberedBitmap(regionData: RegionData): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(AndroidColor.WHITE)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }

        for (y in 0 until H) {
            for (x in 0 until W) {
                val id = regionData.regionMask[y * W + x]
                if (x + 1 < W && regionData.regionMask[y * W + (x + 1)] != id) {
                    canvas.drawLine(x.toFloat() + 1, y.toFloat(), x.toFloat() + 1, y.toFloat() + 1, paint)
                }
                if (y + 1 < H && regionData.regionMask[(y + 1) * W + x] != id) {
                    canvas.drawLine(x.toFloat(), y.toFloat() + 1, x.toFloat() + 1, y.toFloat() + 1, paint)
                }
            }
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }

        val boundsMap = HashMap<Int, IntArray>()
        for (y in 0 until H) {
            for (x in 0 until W) {
                val id = regionData.regionMask[y * W + x]
                if (id == 0) continue
                val b = boundsMap.getOrPut(id) { intArrayOf(x, y, x, y, 0) }
                if (x < b[0]) b[0] = x
                if (y < b[1]) b[1] = y
                if (x > b[2]) b[2] = x
                if (y > b[3]) b[3] = y
                b[4]++
            }
        }
        for ((id, b) in boundsMap) {
            val cx2 = (b[0] + b[2]) / 2f
            val cy2 = (b[1] + b[3]) / 2f
            val colorId = regionData.colorOf(id) ?: 1
            canvas.drawText(colorId.toString(), cx2, cy2 + 6f, textPaint)
        }

        return bmp
    }
}
