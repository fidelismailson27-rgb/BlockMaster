package com.blockmaster.game.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blockmaster.game.model.Board
import com.blockmaster.game.model.GameState
import com.blockmaster.game.model.Tetromino
import com.blockmaster.game.model.TetrominoType
import com.blockmaster.game.util.ScoreCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * ViewModel that manages the game state and logic for Block Master.
 * Follows MVVM architecture - no Android framework dependencies.
 */
class GameViewModel : ViewModel() {

    private val board = Board(20, 10)

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _level = MutableStateFlow(1)
    val level: StateFlow<Int> = _level.asStateFlow()

    private val _linesCleared = MutableStateFlow(0)
    val linesCleared: StateFlow<Int> = _linesCleared.asStateFlow()

    private val _gameState = MutableStateFlow(GameState.IDLE)
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _currentPiece = MutableStateFlow<Tetromino?>(null)
    val currentPiece: StateFlow<Tetromino?> = _currentPiece.asStateFlow()

    private val _nextPiece = MutableStateFlow<TetrominoType?>(null)
    val nextPiece: StateFlow<TetrominoType?> = _nextPiece.asStateFlow()

    private val _boardCells = MutableStateFlow(Array(20) { Array(10) { null as TetrominoType? } })
    val boardCells: StateFlow<Array<Array<TetrominoType?>>> = _boardCells.asStateFlow()

    private val _ghostRow = MutableStateFlow(0)
    val ghostRow: StateFlow<Int> = _ghostRow.asStateFlow()

    private var dropJob: Job? = null
    private val random = Random.Default

    private val allTypes = TetrominoType.entries.toTypedArray()

    /**
     * Starts a new game.
     */
    fun startGame() {
        board.reset()
        _score.value = 0
        _level.value = 1
        _linesCleared.value = 0
        _gameState.value = GameState.PLAYING
        _nextPiece.value = randomType()
        spawnPiece()
        startDropLoop()
    }

    /**
     * Toggles between paused and playing states.
     */
    fun togglePause() {
        when (_gameState.value) {
            GameState.PLAYING -> {
                _gameState.value = GameState.PAUSED
                dropJob?.cancel()
            }
            GameState.PAUSED -> {
                _gameState.value = GameState.PLAYING
                startDropLoop()
            }
            else -> {}
        }
    }

    /**
     * Moves the current piece one column to the left.
     */
    fun moveLeft() {
        if (_gameState.value != GameState.PLAYING) return
        val piece = _currentPiece.value ?: return
        piece.col--
        if (!board.isValidPosition(piece)) {
            piece.col++
        }
        updateGhost()
        notifyBoardChanged()
    }

    /**
     * Moves the current piece one column to the right.
     */
    fun moveRight() {
        if (_gameState.value != GameState.PLAYING) return
        val piece = _currentPiece.value ?: return
        piece.col++
        if (!board.isValidPosition(piece)) {
            piece.col--
        }
        updateGhost()
        notifyBoardChanged()
    }

    /**
     * Rotates the current piece clockwise with wall kick support.
     */
    fun rotate() {
        if (_gameState.value != GameState.PLAYING) return
        val piece = _currentPiece.value ?: return

        piece.rotateClockwise()
        if (!board.isValidPosition(piece)) {
            // Wall kick attempts
            if (!tryWallKick(piece, 1, 0) &&
                !tryWallKick(piece, -1, 0) &&
                !tryWallKick(piece, 0, -1) &&
                !tryWallKick(piece, 1, -1) &&
                !tryWallKick(piece, -1, -1)
            ) {
                piece.rotateCounterClockwise()
            }
        }
        updateGhost()
        notifyBoardChanged()
    }

    /**
     * Performs a soft drop (moves piece down one row).
     */
    fun softDrop() {
        if (_gameState.value != GameState.PLAYING) return
        val piece = _currentPiece.value ?: return
        piece.row++
        if (!board.isValidPosition(piece)) {
            piece.row--
            lockAndSpawn()
        } else {
            _score.value += ScoreCalculator.softDropScore()
        }
        updateGhost()
        notifyBoardChanged()
    }

    /**
     * Performs a hard drop (instantly drops piece to lowest position).
     */
    fun hardDrop() {
        if (_gameState.value != GameState.PLAYING) return
        val piece = _currentPiece.value ?: return
        var dropCount = 0
        piece.row++
        while (board.isValidPosition(piece)) {
            piece.row++
            dropCount++
        }
        piece.row--
        dropCount--
        _score.value += ScoreCalculator.hardDropScore(dropCount)
        lockAndSpawn()
        notifyBoardChanged()
    }

    /**
     * Tries a wall kick offset after rotation.
     */
    private fun tryWallKick(piece: Tetromino, colOffset: Int, rowOffset: Int): Boolean {
        piece.col += colOffset
        piece.row += rowOffset
        if (board.isValidPosition(piece)) {
            return true
        }
        piece.col -= colOffset
        piece.row -= rowOffset
        return false
    }

    /**
     * Spawns a new piece at the top of the board.
     */
    private fun spawnPiece() {
        val type = _nextPiece.value ?: randomType()
        _nextPiece.value = randomType()
        val piece = Tetromino(type)
        piece.col = (board.cols - type.getShapeSize()) / 2
        piece.row = 0

        if (!board.isValidPosition(piece)) {
            _gameState.value = GameState.GAME_OVER
            dropJob?.cancel()
            _currentPiece.value = null
            return
        }

        _currentPiece.value = piece
        updateGhost()
        notifyBoardChanged()
    }

    /**
     * Locks the current piece and spawns a new one.
     */
    private fun lockAndSpawn() {
        val piece = _currentPiece.value ?: return
        board.lockPiece(piece)
        val cleared = board.clearLines()
        if (cleared > 0) {
            _linesCleared.value += cleared
            _score.value += ScoreCalculator.linesClearedScore(cleared, _level.value)
            _level.value = ScoreCalculator.calculateLevel(_linesCleared.value)
        }
        spawnPiece()
    }

    /**
     * Updates the ghost piece position (shows where piece will land).
     */
    private fun updateGhost() {
        val piece = _currentPiece.value ?: return
        val ghost = piece.copy()
        ghost.row++
        while (board.isValidPosition(ghost)) {
            ghost.row++
        }
        ghost.row--
        _ghostRow.value = ghost.row
    }

    /**
     * Starts the automatic drop loop.
     */
    private fun startDropLoop() {
        dropJob?.cancel()
        dropJob = viewModelScope.launch {
            while (_gameState.value == GameState.PLAYING) {
                delay(ScoreCalculator.dropInterval(_level.value))
                if (_gameState.value == GameState.PLAYING) {
                    autoDrop()
                }
            }
        }
    }

    /**
     * Automatically drops the piece by one row.
     */
    private fun autoDrop() {
        val piece = _currentPiece.value ?: return
        piece.row++
        if (!board.isValidPosition(piece)) {
            piece.row--
            lockAndSpawn()
        }
        updateGhost()
        notifyBoardChanged()
    }

    /**
     * Notifies observers that the board needs to be redrawn.
     */
    private fun notifyBoardChanged() {
        val cells = Array(board.rows) { r ->
            Array(board.cols) { c -> board.getCell(r, c) }
        }
        // Overlay current piece
        _currentPiece.value?.let { piece ->
            val shape = piece.getRotatedShape()
            for (r in shape.indices) {
                for (c in shape[r].indices) {
                    if (shape[r][c]) {
                        val br = piece.row + r
                        val bc = piece.col + c
                        if (br in 0 until board.rows && bc in 0 until board.cols) {
                            cells[br][bc] = piece.type
                        }
                    }
                }
            }
        }
        _boardCells.value = cells
    }

    /**
     * Generates a random tetromino type.
     */
    private fun randomType(): TetrominoType = allTypes[random.nextInt(allTypes.size)]

    /**
     * Gets the color resource name for a tetromino type.
     */
    fun getPieceColor(type: TetrominoType?): Int {
        return when (type) {
            TetrominoType.I -> 0xFF00E5FF.toInt()
            TetrominoType.O -> 0xFFFFEB3B.toInt()
            TetrominoType.T -> 0xFFAA00FF.toInt()
            TetrominoType.S -> 0xFF76FF03.toInt()
            TetrominoType.Z -> 0xFFFF1744.toInt()
            TetrominoType.J -> 0xFF2979FF.toInt()
            TetrominoType.L -> 0xFFFF9100.toInt()
            null -> 0xFF000000.toInt()
        }
    }

    override fun onCleared() {
        super.onCleared()
        dropJob?.cancel()
    }
}
