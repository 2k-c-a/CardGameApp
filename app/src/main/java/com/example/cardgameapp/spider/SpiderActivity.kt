package com.example.cardgameapp.spider

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cardgameapp.R
import com.example.cardgameapp.RecordActivity
import com.example.cardgameapp.model.Card
import com.example.cardgameapp.model.record.GameRecord
import com.example.cardgameapp.model.record.SpiderGameRecord
import com.example.cardgameapp.util.DifficultySettings
import com.example.cardgameapp.util.RecordStorage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class SpiderActivity : AppCompatActivity() {

    private lateinit var gameManager: SpiderGameManager

    private var selectedColumnIndex: Int? = null
    private var selectedCardIndex: Int? = null
    private lateinit var tvRemainingRows: TextView
    private var startTimeMillis: Long = 0L

    private var score: Int = 500
    private lateinit var tvScore: TextView

    private lateinit var difficulty: SpiderDifficulty

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        difficulty = DifficultySettings.getDifficulty(this)

        startTimeMillis = System.currentTimeMillis()
        setContentView(R.layout.activity_spider)

        tvScore = findViewById(R.id.tvScore)
        updateScoreUI()

        tvRemainingRows = findViewById(R.id.tvRemainingRows)  // 가장 먼저 초기화

        val difficulty = DifficultySettings.getDifficulty(this)

        gameManager = SpiderGameManager(difficulty)
        gameManager.initializeGame()

        renderGameBoard()
        updateRemainingRows()

        val btnUndo = findViewById<Button>(R.id.btnUndo)
        btnUndo.setOnClickListener {
            undoMove()
        }

        val btnDealNewRow = findViewById<Button>(R.id.btnDealNewRow)
        btnDealNewRow.setOnClickListener {
            if (gameManager.columns.any { it.isEmpty() }) {
                Toast.makeText(this, "빈 열이 있습니다. 새 카드 줄을 배분할 수 없습니다.", Toast.LENGTH_SHORT).show()
            } else if (gameManager.stock.isEmpty()) {
                Toast.makeText(this, "남은 카드가 없습니다.", Toast.LENGTH_SHORT).show()
            } else {
                saveStateForUndo()
                gameManager.dealNewRow()
                renderGameBoard()
                updateRemainingRows()
            }
        }

        val btnNewGame = findViewById<Button>(R.id.btnNewGame)
        btnNewGame.setOnClickListener {
            gameManager.initializeGame()
            undoStack.clear()
            selectedColumnIndex = null
            selectedCardIndex = null
            renderGameBoard()
            updateRemainingRows()
            Toast.makeText(this, "새 게임이 시작되었습니다.", Toast.LENGTH_SHORT).show()
            score = 500
            updateScoreUI()

        }

    }


    private fun updateRemainingRows() {

        val cardsPerRow = 10
        val remainingRows = gameManager.stock.size / cardsPerRow

        tvRemainingRows.text = "남은 줄: $remainingRows"
    }

    private fun renderGameBoard() {
        val columnContainer = findViewById<LinearLayout>(R.id.columnContainer)
        columnContainer.removeAllViews()

        for (colIndex in 0 until 10) {
            val column = gameManager.columns[colIndex]

            val columnView = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(8, 0, 8, 0)
            }

            if (column.isEmpty()) {
                // 빈 열일 경우에도 공간을 차지하는 빈 카드 뷰 추가
                val emptyView = TextView(this).apply {
                    text = "⬜"
                    textSize = 12f
                    gravity = Gravity.CENTER
                    setTextColor(Color.LTGRAY)
                    setPadding(2, 4, 2, 4)
                    setBackgroundColor(Color.TRANSPARENT)
                    setOnClickListener {
                        handleCardClick(colIndex, -1) // 빈 열 클릭
                    }
                }
                columnView.addView(emptyView)
            } else {
                for ((cardIndex, card) in column.withIndex()) {
                    val cardView = TextView(this).apply {
                        text = card.display()
                        textSize = 12f
                        setTextColor(Color.BLACK)
                        setPadding(8, 4, 8, 4)
                        setBackgroundColor(
                            when {
                                selectedColumnIndex == colIndex && selectedCardIndex == cardIndex -> Color.YELLOW
                                card.isFaceUp -> Color.WHITE
                                else -> Color.LTGRAY
                            }
                        )

                        setOnClickListener {
                            handleCardClick(colIndex, cardIndex)
                        }
                    }
                    columnView.addView(cardView)
                }
            }

            columnContainer.addView(columnView)
        }
    }


    private fun handleCardClick(colIndex: Int, cardIndex: Int) {
        if (cardIndex == -1) {
            // 빈칸 클릭 처리 (예: 카드 이동 대상 선택, 카드 놓기 등)
            // 예시: 선택된 카드가 있다면 빈칸으로 이동 시도
            if (selectedColumnIndex != null && selectedCardIndex != null) {
                moveCards(selectedColumnIndex!!, selectedCardIndex!!, colIndex)
                selectedColumnIndex = null
                selectedCardIndex = null
                renderGameBoard()
            }
            return
        }

        val clickedCard = gameManager.columns[colIndex][cardIndex]

        // 카드가 뒤집힌 상태면 선택 불가
        if (!clickedCard.isFaceUp) return

        if (selectedColumnIndex == null) {
            selectedColumnIndex = colIndex
            selectedCardIndex = cardIndex
        } else {
            if (selectedColumnIndex == colIndex && selectedCardIndex == cardIndex) {
                selectedColumnIndex = null
                selectedCardIndex = null
            } else {
                moveCards(selectedColumnIndex!!, selectedCardIndex!!, colIndex)
                selectedColumnIndex = null
                selectedCardIndex = null
            }
        }

        renderGameBoard()
    }

    private fun moveCards(fromCol: Int, fromIndex: Int, toCol: Int) {
        saveStateForUndo()
        val fromColumn = gameManager.columns[fromCol]
        val toColumn = gameManager.columns[toCol]
        val movingCards = fromColumn.subList(fromIndex, fromColumn.size).toList()

        if (!isMovableSequence(movingCards)) return
        if (!canDropOnTop(movingCards, toColumn)) return

        toColumn.addAll(movingCards)
        fromColumn.subList(fromIndex, fromColumn.size).clear()
        score -= 1
        updateScoreUI()

        if (fromColumn.isNotEmpty()) {
            fromColumn.last().isFaceUp = true
        }

        checkAndRemoveCompletedSets()
    }

    private fun isMovableSequence(cards: List<Card>): Boolean {
        if (cards.isEmpty()) return false
        for (i in 0 until cards.size - 1) {
            val current = cards[i]
            val next = cards[i + 1]
            if (!current.isFaceUp || !next.isFaceUp) return false
            if (current.rank != next.rank + 1) return false
            if (current.suit != next.suit) return false  // 무늬 같아야 함
        }
        return true
    }

    private fun canDropOnTop(movingCards: List<Card>, destinationColumn: List<Card>): Boolean {
        if (movingCards.isEmpty()) return false
        val topCard = movingCards.first()

        // 도착 열이 비어있으면 무조건 허용
        if (destinationColumn.isEmpty()) return true

        val destTop = destinationColumn.last()

        // rank가 1 작으면 무늬 상관없이 OK
        return topCard.rank == destTop.rank - 1
    }

    private fun checkAndRemoveCompletedSets() {
        for (column in gameManager.columns) {
            if (column.size < 13) continue

            val last13 = column.takeLast(13)

            if (isCompleteSet(last13)) {
                repeat(13) { column.removeAt(column.size - 1) }

                score += 100
                updateScoreUI()

                if (column.isNotEmpty()) {
                    column.last().isFaceUp = true
                }
            }
        }

        if (isGameWon()) {
            showWinDialog()

            val durationSeconds = getElapsedTimeSeconds()
            saveGameRecord(durationSeconds)

        }
    }

    private fun isGameWon(): Boolean {
        return gameManager.columns.all { it.isEmpty() } && gameManager.stock.isEmpty()
    }



    fun saveGameRecord(durationSeconds: Int) {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val now = formatter.format(Date())

        val record = SpiderGameRecord(
            difficulty = difficulty,
            score = score,
            _date = now,
            _durationSeconds = durationSeconds
        )

        RecordStorage.saveRecord(this, record)
    }

    private fun showWinDialog() {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("🎉 승리하셨습니다!")
        builder.setMessage("축하합니다! 게임을 클리어했습니다.")

        builder.setPositiveButton("새 게임") { _, _ ->
            gameManager.initializeGame()
            undoStack.clear()
            renderGameBoard()
            updateRemainingRows()
        }

        builder.setNegativeButton("기록 보기") { _, _ ->
            val intent = Intent(this, RecordActivity::class.java)
            startActivity(intent)
        }

        builder.setCancelable(false)
        builder.show()
    }


    private fun isCompleteSet(cards: List<Card>): Boolean {
        if (cards.size != 13) return false

        // K(13)부터 A(1)까지 연속, 같은 슈트인지 체크
        for (i in 0 until 12) {
            val current = cards[i]
            val next = cards[i + 1]

            if (!current.isFaceUp || !next.isFaceUp) return false
            if (current.suit != next.suit) return false
            if (current.rank != next.rank + 1) return false
        }

        // 첫 카드는 K(13), 마지막 카드는 A(1)인지 확인
        return cards.first().rank == 13 && cards.last().rank == 1
    }

    private val undoStack = mutableListOf<List<MutableList<Card>>>()

    private fun saveStateForUndo() {
        val snapshot = gameManager.copyColumns()
        undoStack.add(snapshot)
        // 저장 상태가 10개 초과하면 가장 오래된 상태 삭제
        if (undoStack.size > 10) {
            undoStack.removeAt(0)
        }
    }

    private fun undoMove() {
        if (undoStack.isNotEmpty()) {
            val lastState = undoStack.removeAt(undoStack.size - 1)
            gameManager.restoreColumns(lastState)
            selectedColumnIndex = null
            selectedCardIndex = null
            renderGameBoard()
        }
    }

    private fun getElapsedTimeSeconds(): Int {
        val now = System.currentTimeMillis()
        return ((now - startTimeMillis) / 1000).toInt()
    }

    private fun updateScoreUI() {
        tvScore.text = "점수: $score"
    }

}