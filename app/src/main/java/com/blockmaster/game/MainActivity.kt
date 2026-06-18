package com.blockmaster.game

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.blockmaster.game.model.GameState
import com.blockmaster.game.view.GameView
import com.blockmaster.game.view.NextPieceView
import com.blockmaster.game.viewmodel.GameViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Main Activity that hosts the game.
 * Binds UI elements to the ViewModel following MVVM architecture.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: GameViewModel
    private lateinit var gameView: GameView
    private lateinit var nextPieceView: NextPieceView
    private lateinit var tvScore: TextView
    private lateinit var tvLevel: TextView
    private lateinit var tvLines: TextView
    private lateinit var btnPause: Button

    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var gameOverDialog: AlertDialog? = null
    private var pauseDialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[GameViewModel::class.java]

        gameView = findViewById(R.id.gameView)
        nextPieceView = findViewById(R.id.nextPieceView)
        tvScore = findViewById(R.id.tvScore)
        tvLevel = findViewById(R.id.tvLevel)
        tvLines = findViewById(R.id.tvLines)
        btnPause = findViewById(R.id.btnPause)

        setupButtons()
        observeState()

        if (viewModel.gameState.value == GameState.IDLE) {
            viewModel.startGame()
        }
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnLeft).setOnClickListener { viewModel.moveLeft() }
        findViewById<Button>(R.id.btnRight).setOnClickListener { viewModel.moveRight() }
        findViewById<Button>(R.id.btnRotate).setOnClickListener { viewModel.rotate() }
        findViewById<Button>(R.id.btnSoftDrop).setOnClickListener { viewModel.softDrop() }
        findViewById<Button>(R.id.btnHardDrop).setOnClickListener { viewModel.hardDrop() }
        btnPause.setOnClickListener { viewModel.togglePause() }
    }

    private fun observeState() {
        activityScope.launch {
            viewModel.score.collectLatest { score ->
                tvScore.text = score.toString()
            }
        }

        activityScope.launch {
            viewModel.level.collectLatest { level ->
                tvLevel.text = level.toString()
            }
        }

        activityScope.launch {
            viewModel.linesCleared.collectLatest { lines ->
                tvLines.text = lines.toString()
            }
        }

        activityScope.launch {
            viewModel.nextPiece.distinctUntilChanged().collectLatest { type ->
                nextPieceView.setNextPiece(type)
            }
        }

        activityScope.launch {
            viewModel.boardCells.collectLatest { cells ->
                gameView.updateBoard(cells)
            }
        }

        activityScope.launch {
            viewModel.currentPiece.collectLatest { piece ->
                if (piece != null) {
                    gameView.updateCurrentPiece(
                        piece.type,
                        piece.row,
                        piece.col,
                        piece.getRotatedShape()
                    )
                }
            }
        }

        activityScope.launch {
            viewModel.ghostRow.collectLatest { row ->
                gameView.updateGhostRow(row)
            }
        }

        activityScope.launch {
            viewModel.gameState.distinctUntilChanged().collectLatest { state ->
                when (state) {
                    GameState.GAME_OVER -> showGameOver()
                    GameState.PAUSED -> showPaused()
                    else -> {
                        dismissDialogs()
                        btnPause.text = getString(R.string.pause_button)
                    }
                }
            }
        }
    }

    private fun showGameOver() {
        if (isFinishing) return
        dismissDialogs()
        gameOverDialog = AlertDialog.Builder(this, R.style.Theme_BlockMaster)
            .setTitle(R.string.game_over_title)
            .setMessage(getString(R.string.final_score, viewModel.score.value))
            .setCancelable(false)
            .setPositiveButton(R.string.restart_button) { _, _ ->
                viewModel.startGame()
            }
            .setNegativeButton(R.string.pause_button) { _, _ ->
                finish()
            }
            .create()
        gameOverDialog?.show()
    }

    private fun showPaused() {
        if (isFinishing) return
        dismissDialogs()
        pauseDialog = AlertDialog.Builder(this, R.style.Theme_BlockMaster)
            .setTitle(R.string.game_paused_title)
            .setCancelable(false)
            .setPositiveButton(R.string.resume_button) { _, _ ->
                viewModel.togglePause()
            }
            .setNegativeButton(R.string.restart_button) { _, _ ->
                viewModel.startGame()
            }
            .create()
        pauseDialog?.show()
        btnPause.text = getString(R.string.resume_button)
    }

    private fun dismissDialogs() {
        pauseDialog?.dismiss()
        pauseDialog = null
        gameOverDialog?.dismiss()
        gameOverDialog = null
    }

    override fun onPause() {
        super.onPause()
        if (viewModel.gameState.value == GameState.PLAYING) {
            viewModel.togglePause()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        dismissDialogs()
        activityScope.cancel()
    }
}
