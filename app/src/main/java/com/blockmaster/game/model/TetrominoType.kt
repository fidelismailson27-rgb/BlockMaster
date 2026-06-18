package com.blockmaster.game.model

/**
 * Represents the seven standard tetromino types.
 * Each type has a unique shape matrix and color.
 */
enum class TetrominoType {

    I, O, T, S, Z, J, L;

    /**
     * Returns the shape matrix for this tetromino type.
     * Each row is an array of booleans indicating block presence.
     */
    fun getShape(): Array<BooleanArray> = when (this) {
        I -> arrayOf(
            booleanArrayOf(false, false, false, false),
            booleanArrayOf(true, true, true, true),
            booleanArrayOf(false, false, false, false),
            booleanArrayOf(false, false, false, false)
        )
        O -> arrayOf(
            booleanArrayOf(true, true),
            booleanArrayOf(true, true)
        )
        T -> arrayOf(
            booleanArrayOf(false, true, false),
            booleanArrayOf(true, true, true),
            booleanArrayOf(false, false, false)
        )
        S -> arrayOf(
            booleanArrayOf(false, true, true),
            booleanArrayOf(true, true, false),
            booleanArrayOf(false, false, false)
        )
        Z -> arrayOf(
            booleanArrayOf(true, true, false),
            booleanArrayOf(false, true, true),
            booleanArrayOf(false, false, false)
        )
        J -> arrayOf(
            booleanArrayOf(true, false, false),
            booleanArrayOf(true, true, true),
            booleanArrayOf(false, false, false)
        )
        L -> arrayOf(
            booleanArrayOf(false, false, true),
            booleanArrayOf(true, true, true),
            booleanArrayOf(false, false, false)
        )
    }

    /**
     * Returns the size of the shape matrix (always square).
     */
    fun getShapeSize(): Int = getShape().size
}
