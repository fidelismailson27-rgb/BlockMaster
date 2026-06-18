package com.blockmaster.game.model

/**
 * Represents a tetromino piece on the board.
 * Holds the type, rotation state, and position.
 */
class Tetromino(val type: TetrominoType) {

    var rotation: Int = 0
        private set

    var row: Int = 0
    var col: Int = 0

    /**
     * Returns the shape matrix for the current rotation.
     */
    fun getRotatedShape(): Array<BooleanArray> {
        val base = type.getShape()
        var shape = base
        repeat(rotation % 4) {
            shape = rotateMatrix(shape)
        }
        return shape
    }

    /**
     * Returns a shape matrix rotated once clockwise.
     */
    private fun rotateMatrix(matrix: Array<BooleanArray>): Array<BooleanArray> {
        val size = matrix.size
        val rotated = Array(size) { BooleanArray(size) }
        for (r in 0 until size) {
            for (c in 0 until size) {
                rotated[c][size - 1 - r] = matrix[r][c]
            }
        }
        return rotated
    }

    /**
     * Rotates this piece clockwise.
     */
    fun rotateClockwise() {
        rotation = (rotation + 1) % 4
    }

    /**
     * Rotates this piece counter-clockwise.
     */
    fun rotateCounterClockwise() {
        rotation = (rotation + 3) % 4
    }

    /**
     * Returns a copy of this tetromino.
     */
    fun copy(): Tetromino {
        val t = Tetromino(type)
        t.rotation = rotation
        t.row = row
        t.col = col
        return t
    }
}
