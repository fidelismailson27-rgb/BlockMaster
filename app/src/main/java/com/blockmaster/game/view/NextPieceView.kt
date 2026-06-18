package com.blockmaster.game.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.blockmaster.game.model.TetrominoType

/**
 * Custom View that renders a preview of the next piece.
 */
class NextPieceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var pieceType: TetrominoType? = null
    private var cellSize = 0f

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF0A0A2E.toInt()
        style = Paint.Style.FILL
    }

    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val blockBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
    }

    private val cellRect = RectF()

    /**
     * Updates the next piece type to display.
     */
    fun setNextPiece(type: TetrominoType?) {
        pieceType = type
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Background
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)

        val type = pieceType ?: return
        val shape = type.getShape()
        val shapeSize = shape.size

        cellSize = minOf(width.toFloat() / shapeSize, height.toFloat() / shapeSize)
        val offsetX = (width - cellSize * shapeSize) / 2f
        val offsetY = (height - cellSize * shapeSize) / 2f

        for (r in shape.indices) {
            for (c in shape[r].indices) {
                if (shape[r][c]) {
                    val x = offsetX + c * cellSize
                    val y = offsetY + r * cellSize
                    val padding = 2f

                    blockPaint.color = getBlockColor(type)
                    cellRect.set(x + padding, y + padding, x + cellSize - padding, y + cellSize - padding)
                    canvas.drawRoundRect(cellRect, 3f, 3f, blockPaint)

                    blockBorderPaint.color = darkenColor(getBlockColor(type))
                    canvas.drawRoundRect(cellRect, 3f, 3f, blockBorderPaint)
                }
            }
        }
    }

    private fun getBlockColor(type: TetrominoType): Int = when (type) {
        TetrominoType.I -> 0xFF00E5FF.toInt()
        TetrominoType.O -> 0xFFFFEB3B.toInt()
        TetrominoType.T -> 0xFFAA00FF.toInt()
        TetrominoType.S -> 0xFF76FF03.toInt()
        TetrominoType.Z -> 0xFFFF1744.toInt()
        TetrominoType.J -> 0xFF2979FF.toInt()
        TetrominoType.L -> 0xFFFF9100.toInt()
    }

    private fun darkenColor(color: Int): Int {
        val r = ((color shr 16 and 0xFF) * 0.7f).toInt()
        val g = ((color shr 8 and 0xFF) * 0.7f).toInt()
        val b = ((color and 0xFF) * 0.7f).toInt()
        return Color.rgb(r, g, b)
    }
}
