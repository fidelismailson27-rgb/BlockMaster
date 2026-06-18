package com.blockmaster.game.util

/**
 * Calculates score based on lines cleared, similar to classic block-stacking games.
 * More lines cleared at once yields a higher bonus.
 */
object ScoreCalculator {

    private val SINGLE = 100
    private val DOUBLE = 300
    private val TRIPLE = 500
    private val TETRIS = 800
    private val SOFT_DROP_PER_ROW = 1
    private val HARD_DROP_PER_ROW = 2

    /**
     * Returns the score for clearing the given number of lines at the given level.
     */
    fun linesClearedScore(lines: Int, level: Int): Int {
        val base = when (lines) {
            1 -> SINGLE
            2 -> DOUBLE
            3 -> TRIPLE
            4 -> TETRIS
            else -> 0
        }
        return base * level
    }

    /**
     * Returns the score for soft-dropping a piece by one row.
     */
    fun softDropScore(): Int = SOFT_DROP_PER_ROW

    /**
     * Returns the score for hard-dropping a piece.
     * [rowsDropped] is the number of rows the piece fell.
     */
    fun hardDropScore(rowsDropped: Int): Int = rowsDropped * HARD_DROP_PER_ROW

    /**
     * Calculates the level based on total lines cleared.
     * Level increases every 10 lines.
     */
    fun calculateLevel(totalLines: Int): Int = (totalLines / 10) + 1

    /**
     * Returns the drop interval in milliseconds for the given level.
     * Speed increases as level increases.
     */
    fun dropInterval(level: Int): Long {
        val baseInterval = 800L
        val minInterval = 50L
        val decreasePerLevel = 60L
        return maxOf(minInterval, baseInterval - ((level - 1) * decreasePerLevel))
    }
}
