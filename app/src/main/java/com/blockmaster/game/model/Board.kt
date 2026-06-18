package com.blockmaster.game.model

/**
 * Represents the game board grid.
 * The board is a 2D array where each cell is either null (empty) or a TetrominoType (filled).
 */
class Board(val rows: Int = 20, val cols: Int = 10) {

    private val grid: MutableList<MutableList<TetrominoType?>> = MutableList(rows) { MutableList(cols) { null } }

    /**
     * Checks if the given tetromino position is valid (within bounds and no collision).
     */
    fun isValidPosition(tetromino: Tetromino): Boolean {
        val shape = tetromino.getRotatedShape()
        for (r in shape.indices) {
            for (c in shape[r].indices) {
                if (shape[r][c]) {
                    val boardRow = tetromino.row + r
                    val boardCol = tetromino.col + c
                    if (boardRow < 0 || boardRow >= rows || boardCol < 0 || boardCol >= cols) {
                        return false
                    }
                    if (grid[boardRow][boardCol] != null) {
                        return false
                    }
                }
            }
        }
        return true
    }

    /**
     * Locks the tetromino onto the board.
     */
    fun lockPiece(tetromino: Tetromino) {
        val shape = tetromino.getRotatedShape()
        for (r in shape.indices) {
            for (c in shape[r].indices) {
                if (shape[r][c]) {
                    val boardRow = tetromino.row + r
                    val boardCol = tetromino.col + c
                    if (boardRow in 0 until rows && boardCol in 0 until cols) {
                        grid[boardRow][boardCol] = tetromino.type
                    }
                }
            }
        }
    }

    /**
     * Clears completed lines and returns the number of lines cleared.
     */
    fun clearLines(): Int {
        var linesCleared = 0
        val rowsToRemove = mutableListOf<Int>()

        for (r in 0 until rows) {
            if (grid[r].all { it != null }) {
                rowsToRemove.add(r)
                linesCleared++
            }
        }

        for (r in rowsToRemove.sortedDescending()) {
            grid.removeAt(r)
            grid.add(MutableList(cols) { null })
        }

        return linesCleared
    }

    /**
     * Gets the type at a given position, or null if empty.
     */
    fun getCell(row: Int, col: Int): TetrominoType? {
        return if (row in 0 until rows && col in 0 until cols) {
            grid[row][col]
        } else {
            null
        }
    }

    /**
     * Checks if the board is in a game over state (top row has blocks).
     */
    fun isTopRowOccupied(): Boolean {
        return grid[0].any { it != null }
    }

    /**
     * Resets the board to empty.
     */
    fun reset() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                grid[r][c] = null
            }
        }
    }

    /**
     * Gets the grid data for rendering.
     */
    fun getGrid(): Array<Array<TetrominoType?>> {
        return Array(rows) { r -> Array(cols) { c -> grid[r][c] } }
    }
}
