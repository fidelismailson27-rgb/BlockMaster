package com.blockmaster.game.model

/**
 * Represents the current state of the game.
 */
enum class GameState {
    /** Game is waiting to start */
    IDLE,

    /** Game is actively being played */
    PLAYING,

    /** Game is paused */
    PAUSED,

    /** Game is over */
    GAME_OVER
}
