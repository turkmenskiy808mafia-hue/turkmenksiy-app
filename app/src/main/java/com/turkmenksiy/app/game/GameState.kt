package com.turkmenksiy.app.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class GameState(
    val meta: PaintingMeta,
    val palette: Palette,
    val regionData: RegionData
) {
    var selectedColorId by mutableStateOf(regionData.firstUnfinishedColorId())
        private set

    private val undoStack = mutableListOf<Int>()

    var completedCount by mutableStateOf(0)
        private set

    val totalCount: Int get() = regionData.allRegionIds.size

    val progress: Float
        get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount

    fun selectColor(colorId: Int) {
        selectedColorId = colorId
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()

    fun undo() {
        val last = undoStack.removeLastOrNull() ?: return
        if (regionData.uncolorRegion(last)) {
            completedCount = (completedCount - 1).coerceAtLeast(0)
        }
    }

    /**
     * Восстановление сохранённого прогресса при старте экрана.
     * Цвет применяется к региону, счётчик увеличивается внутри.
     */
    fun restoreCompleted(regionId: Int) {
        if (!regionData.isColored(regionId)) {
            if (regionData.colorRegion(regionId)) {
                completedCount++
            }
        }
    }

    fun tryColorAt(regionId: Int): ColorResult {
        if (regionId < 0) return ColorResult.Invalid
        if (regionData.isColored(regionId)) return ColorResult.AlreadyColored
        val regionColor = regionData.colorOf(regionId) ?: return ColorResult.Invalid
        if (regionColor != selectedColorId) return ColorResult.WrongColor
        if (regionData.colorRegion(regionId)) {
            undoStack.add(regionId)
            completedCount++
            return ColorResult.Success
        }
        return ColorResult.Invalid
    }

    fun hint(): Int? {
        val region = regionData.findUncoloredRegion(selectedColorId)
            ?: regionData.findAnyUncoloredRegion()
            ?: return null
        if (regionData.colorRegion(region)) {
            undoStack.add(region)
            completedCount++
            return region
        }
        return null
    }

    enum class ColorResult { Success, WrongColor, AlreadyColored, Invalid }
}
