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
 * Custom View that renders the game board grid and pieces.
 * Uses hardware-accelerated Canvas drawing for smooth 60 FPS rendering.
 */
class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val boardRows = 20
    private val boardCols = 10
    private var cellSize = 0f
    private var offsetX = 0f
    private var offsetY = 0f

    private var boardCells: Array<Array<TetrominoType?>> = Array(boardRows) { Array(boardCols) { null } }
    private var ghostRow: Int = -1
    private var currentPieceType: TetrominoType? = null
    private var currentPieceRow: Int = 0
    private var currentPieceCol: Int = 0
    private var currentPieceShape: Array<BooleanArray> = emptyArray()

    private val boardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF0A0A2E.toInt()
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1A1A4E.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }

    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val blockBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
    }

    private val ghostPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    private val cellRect = RectF()

    /**
     * Updates the board data for rendering.
     */
    fun updateBoard(cells: Array<Array<TetrominoType?>>) {
        boardCells = cells
        invalidate()
    }

    /**
     * Updates ghost piece position.
     */
    fun updateGhostRow(row: Int) {
        ghostRow = row
    }

    /**
     * Updates the current piece overlay data.
     */
    fun updateCurrentPiece(type: TetrominoType?, row: Int, col: Int, shape: Array<BooleanArray>) {
        currentPieceType = type
        currentPieceRow = row
        currentPieceCol = col
        currentPieceShape = shape
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val maxCellW = w.toFloat() / boardCols
        val maxCellH = h.toFloat() / boardRows
        cellSize = minOf(maxCellW, maxCellH)
        offsetX = (w - cellSize * boardCols) / 2f
        offsetY = (h - cellSize * boardRows) / 2f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Board background
        canvas.drawRect(offsetX, offsetY, offsetX + cellSize * boardCols, offsetY + cellSize * boardRows, boardPaint)

        // Grid lines
        for (r in 0..boardRows) {
            val y = offsetY + r * cellSize
            canvas.drawLine(offsetX, y, offsetX + cellSize * boardCols, y, gridPaint)
        }
        for (c in 0..boardCols) {
            val x = offsetX + c * cellSize
            canvas.drawLine(x, offsetY, x, offsetY + cellSize * boardRows, gridPaint)
        }

        // Locked cells
        for (r in 0 until boardRows) {
            for (c in 0 until boardCols) {
                boardCells[r][c]?.let { type ->
                    drawBlock(canvas, r, c, type)
                }
            }
        }

        // Ghost piece
        if (currentPieceType != null && ghostRow > currentPieceRow) {
            drawGhostPiece(canvas)
        }

        // Current piece
        drawCurrentPiece(canvas)
    }

    /**
     * Draws a single block cell with 3D-like effect.
     */
    private fun drawBlock(canvas: Canvas, row: Int, col: Int, type: TetrominoType) {
        val x = offsetX + col * cellSize
        val y = offsetY + row * cellSize
        val padding = 1f

        // Main color
        blockPaint.color = getBlockColor(type)
        cellRect.set(x + padding, y + padding, x + cellSize - padding, y + cellSize - padding)
        canvas.drawRoundRect(cellRect, 3f, 3f, blockPaint)

        // Border
        blockBorderPaint.color = darkenColor(getBlockColor(type))
        canvas.drawRoundRect(cellRect, 3f, 3f, blockBorderPaint)

        // Highlight (top-left)
        blockPaint.color = lightenColor(getBlockColor(type))
        cellRect.set(x + padding, y + padding, x + cellSize * 0.5f, y + padding + cellSize * 0.3f)
        canvas.drawRoundRect(cellRect, 3f, 3f, blockPaint)
    }

    /**
     * Draws the ghost piece (preview of where the piece will land).
     */
    private fun drawGhostPiece(canvas: Canvas) {
        if (currentPieceType == null) return
        val color = getBlockColor(currentPieceType!!)
        ghostPaint.color = color and 0x40FFFFFF.toInt()

        for (r in currentPieceShape.indices) {
            for (c in currentPieceShape[r].indices) {
                if (currentPieceShape[r][c]) {
                    val boardRow = ghostRow + r
                    val boardCol = currentPieceCol + c
                    if (boardRow in 0 until boardRows && boardCol in 0 until boardCols) {
                        val x = offsetX + boardCol * cellSize
                        val y = offsetY + boardRow * cellSize
                        cellRect.set(x + 2f, y + 2f, x + cellSize - 2f, y + cellSize - 2f)
                        canvas.drawRoundRect(cellRect, 3f, 3f, ghostPaint)
                    }
                }
            }
        }
    }

    /**
     * Draws the current piece on the board.
     */
    private fun drawCurrentPiece(canvas: Canvas) {
        if (currentPieceType == null || currentPieceShape.isEmpty()) return

        for (r in currentPieceShape.indices) {
            for (c in currentPieceShape[r].indices) {
                if (currentPieceShape[r][c]) {
                    val boardRow = currentPieceRow + r
                    val boardCol = currentPieceCol + c
                    if (boardRow in 0 until boardRows && boardCol in 0 until boardCols) {
                        drawBlock(canvas, boardRow, boardCol, currentPieceType!!)
                    }
                }
            }
        }
    }

    /**
     * Returns the color for a tetromino type.
     */
    private fun getBlockColor(type: TetrominoType): Int = when (type) {
        TetrominoType.I -> 0xFF00E5FF.toInt()
        TetrominoType.O -> 0xFFFFEB3B.toInt()
        TetrominoType.T -> 0xFFAA00FF.toInt()
        TetrominoType.S -> 0xFF76FF03.toInt()
        TetrominoType.Z -> 0xFFFF1744.toInt()
        TetrominoType.J -> 0xFF2979FF.toInt()
        TetrominoType.L -> 0xFFFF9100.toInt()
    }

    /**
     * Returns a darker version of a color.
     */
    private fun darkenColor(color: Int): Int {
        val r = ((color shr 16 and 0xFF) * 0.7f).toInt()
        val g = ((color shr 8 and 0xFF) * 0.7f).toInt()
        val b = ((color and 0xFF) * 0.7f).toInt()
        return Color.rgb(r, g, b)
    }

    /**
     * Returns a lighter version of a color.
     */
    private fun lightenColor(color: Int): Int {
        val r = minOf(255, ((color shr 16 and 0xFF) * 1.3f).toInt())
        val g = minOf(255, ((color shr 8 and 0xFF) * 1.3f).toInt())
        val b = minOf(255, ((color and 0xFF) * 1.3f).toInt())
        return Color.rgb(r, g, b)
    }
}
