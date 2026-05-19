package com.example.cardgameapp.freecell

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.cardgameapp.R
import com.example.cardgameapp.model.Card
import com.example.cardgameapp.model.Suit
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.widget.Toast
import com.example.cardgameapp.RecordActivity
import com.example.cardgameapp.model.record.FreeCellGameRecord
import com.example.cardgameapp.util.RecordStorage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.pow

class FreeCellActivity : AppCompatActivity() {
    private lateinit var gameManager: FreeCellGameManager

    private var selectedCellType: CellType? = null  // FreeCell, Foundation, Tableau 구분
    private var selectedCellIndex: Int? = null       // 각 영역의 인덱스 (ex: Tableau 0~7)
    private var selectedCardIndex: Int? = null       // Tableau 내 카드 인덱스

    private lateinit var tvMoves: TextView

    private var moveCount = 0

    private lateinit var tvTime: TextView
    private var elapsedSeconds = 0
    private var timerHandler = android.os.Handler()
    private lateinit var timerRunnable: Runnable

    private val undoStack = mutableListOf<Triple<List<List<Card>>, List<List<Card>>, List<List<Card>>>>()  // 게임판 상태 복사본 저장
    private val MAX_UNDO_SIZE = 10


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_freecell)

        gameManager = FreeCellGameManager()
        gameManager.initializeGame()

        tvMoves = findViewById(R.id.tvMoves)
        tvTime = findViewById(R.id.tvTime)

        timerRunnable = object : Runnable {
            override fun run() {
                elapsedSeconds++
                val minutes = elapsedSeconds / 60
                val seconds = elapsedSeconds % 60
                tvTime.text = String.format("시간: %02d:%02d", minutes, seconds)
                timerHandler.postDelayed(this, 1000)
            }
        }

        startTimer()
        renderGameBoard()
        updateUI()

        findViewById<Button>(R.id.btnUndo).setOnClickListener {
            undoMove()
        }

        findViewById<Button>(R.id.btnNewGame).setOnClickListener {
            stopTimer()
            gameManager.initializeGame()
            moveCount = 0
            startTimer()
            updateUI()
            renderGameBoard()
        }
    }

    private fun renderGameBoard() {
        // 1. Free Cells
        val freeCellContainer = findViewById<LinearLayout>(R.id.freeCellsContainer)
        for (i in 0 until 4) {
            val cell = gameManager.freeCells.getOrNull(i)
            val card = cell?.firstOrNull()
            val view = freeCellContainer.getChildAt(i) as TextView
            view.text = card?.display() ?: "⬜"
            view.setTextColor(getCardTextColor(card))
            view.setBackgroundColor(if (isSelected(CellType.FREECELL, i)) Color.YELLOW else Color.TRANSPARENT)
            view.setOnClickListener {
                handleCardClick(CellType.FREECELL, i, 0)
            }
        }

        // 2. Foundations
        val foundationContainer = findViewById<LinearLayout>(R.id.foundationContainer)
        for (i in 0 until 4) {
            val pile = gameManager.foundations.getOrNull(i)
            val card = pile?.lastOrNull()
            val view = foundationContainer.getChildAt(i) as TextView
            view.text = card?.display() ?: "⬜"
            view.setTextColor(getCardTextColor(card))
            view.setBackgroundColor(if (isSelected(CellType.FOUNDATION, i)) Color.YELLOW else Color.TRANSPARENT)
            view.setOnClickListener {
                handleCardClick(CellType.FOUNDATION, i, 0)
            }
        }

        // 3. Tableau
        val tableauContainer = findViewById<LinearLayout>(R.id.tableauContainer)
        tableauContainer.removeAllViews()

        gameManager.tableau.forEachIndexed { colIndex, column ->
            val columnLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 0, 0, 0)
            }

            if (column.isEmpty()) {
                val emptyView = createCardView(null, isSelected(CellType.TABLEAU, colIndex))
                emptyView.setOnClickListener {
                    handleCardClick(CellType.TABLEAU, colIndex, -1)
                }
                columnLayout.addView(emptyView)
            } else {
                column.forEachIndexed { cardIndex, card ->
                    val cardView = createCardView(card, isSelected(CellType.TABLEAU, colIndex, cardIndex))
                    cardView.setOnClickListener {
                        handleCardClick(CellType.TABLEAU, colIndex, cardIndex)
                    }
                    columnLayout.addView(cardView)
                }
            }

            tableauContainer.addView(columnLayout)
        }
    }

    private fun getCardTextColor(card: Card?): Int {
        return when (card?.suit) {
            Suit.HEARTS, Suit.DIAMONDS -> Color.RED
            else -> Color.BLACK
        }
    }

    private fun isSelected(type: CellType, index: Int, cardIndex: Int? = null): Boolean {
        return selectedCellType == type &&
                selectedCellIndex == index &&
                (cardIndex == null || selectedCardIndex == cardIndex)
    }

    private fun handleCardClick(cellType: CellType, cellIndex: Int, cardIndex: Int) {
        onCardClicked(cellType, cellIndex, cardIndex)
    }

    private fun undoMove() {
        if (undoStack.isEmpty()) {
            Toast.makeText(this, "되돌릴 수 있는 이동이 없습니다", Toast.LENGTH_SHORT).show()
            return
        }

        val (freeCellsPrev, foundationsPrev, tableauPrev) = undoStack.removeAt(undoStack.size - 1)

        // 기존 데이터 클리어
        gameManager.freeCells.forEach { it.clear() }
        gameManager.foundations.forEach { it.clear() }
        gameManager.tableau.forEach { it.clear() }

        // 상태 복원
        freeCellsPrev.forEachIndexed { i, list -> gameManager.freeCells[i].addAll(list) }
        foundationsPrev.forEachIndexed { i, list -> gameManager.foundations[i].addAll(list) }
        tableauPrev.forEachIndexed { i, list -> gameManager.tableau[i].addAll(list) }

        moveCount++
        updateUI()
        renderGameBoard()
    }


    private fun updateUI() {
        tvMoves.text = "움직임: $moveCount"
    }

    private fun createCardView(card: Card?, isSelected: Boolean = false): TextView {
        return TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(45.dp, 40.dp)
            gravity = Gravity.CENTER
            textSize = 10f
            setPadding(2, 2, 2, 2)

            text = card?.display() ?: "⬜"
            setTextColor(getCardTextColor(card))

            // 선택된 카드면 배경색 노란색, 아니면 투명
            setBackgroundColor(if (isSelected) Color.YELLOW else Color.TRANSPARENT)
        }
    }


    val Int.dp: Int
        get() = (this * Resources.getSystem().displayMetrics.density).roundToInt()

    fun onCardClicked(cellType: CellType, cellIndex: Int, cardIndex: Int = 0) {
        val game = gameManager // FreeCellGameManager 인스턴스

        // 1) 이미 선택된 카드가 없는 상태 -> 클릭한 카드 선택
        if (selectedCellType == null) {
            // 선택 가능 여부 체크 (예: 카드가 실제로 존재하는지)
            val card = when(cellType) {
                CellType.FREECELL -> game.freeCells[cellIndex].firstOrNull()
                CellType.FOUNDATION -> game.foundations[cellIndex].lastOrNull()
                CellType.TABLEAU -> {
                    val col = game.tableau[cellIndex]
                    if (cardIndex >= col.size) null else col[cardIndex]
                }
            } ?: return // 카드가 없으면 무시

            if (cellType == CellType.TABLEAU) {
                val column = game.tableau[cellIndex]
                if (!isValidMovingStack(column, cardIndex)) {
                    Toast.makeText(this, "올바른 연속된 카드 뭉치만 선택할 수 있습니다", Toast.LENGTH_SHORT).show()
                    return
                }
            }

            // 선택 상태 저장
            selectedCellType = cellType
            selectedCellIndex = cellIndex
            selectedCardIndex = cardIndex

            // UI에 선택 표시 (카드 배경색 변경)
            renderGameBoard()
            return
        }

        // 2) 이미 선택된 카드가 있을 때
        // 클릭한 카드가 같은 카드면 선택 취소
        if (selectedCellType == cellType && selectedCellIndex == cellIndex && selectedCardIndex == cardIndex) {
            selectedCellType = null
            selectedCellIndex = null
            selectedCardIndex = null
            renderGameBoard()
            return
        }

        // 3) 선택한 카드 이동 시도
        val success = moveSelectedCardsTo(cellType, cellIndex, cardIndex)
        if (success) {
            selectedCellType = null
            selectedCellIndex = null
            selectedCardIndex = null

            // 이동 성공 후 UI 갱신
            renderGameBoard()
            checkWinCondition()
        } else {
            // 이동 실패 알림
            Toast.makeText(this, "이동할 수 없습니다", Toast.LENGTH_SHORT).show()
        }
    }


    fun checkWinCondition() {
        val allComplete = gameManager.foundations.all { it.size == 13 }

        if (allComplete)
            showWinDialog()

    }

    private fun showWinDialog() {
        stopTimer() // 타이머 멈춤

        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val record = FreeCellGameRecord(dateStr, elapsedSeconds, moveCount)
        RecordStorage.saveRecord(this, record)


        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("🎉 승리하셨습니다!")
        builder.setMessage("축하합니다! 게임을 클리어했습니다.")

        builder.setPositiveButton("새 게임") { _, _ ->
            gameManager.initializeGame()
            undoStack.clear()
            renderGameBoard()
            updateUI()
        }

        builder.setNegativeButton("기록 보기") { _, _ ->
            val intent = Intent(this, RecordActivity::class.java)
            startActivity(intent)
        }

        builder.setCancelable(false)
        builder.show()
    }


    fun moveSelectedCardsTo(targetType: CellType, targetIndex: Int, cardIndex: Int?): Boolean {
        // 1. 이동 전 상태 저장 (undo를 위해)
        saveStateForUndo()

        val sourceType = selectedCellType ?: return false
        val sourceIndex = selectedCellIndex ?: return false
        val sourceCardIndex = selectedCardIndex ?: return false

        val game = gameManager

        // 이동할 카드 추출
        val movingCard = when (sourceType) {
            CellType.FREECELL -> game.freeCells[sourceIndex].firstOrNull()
            CellType.FOUNDATION -> null // Foundation에서 이동 불가
            CellType.TABLEAU -> game.tableau[sourceIndex].getOrNull(sourceCardIndex)
        } ?: return false

        // 도착지에 따른 처리
        val success = when (targetType) {
            CellType.FREECELL -> {
                if (game.freeCells[targetIndex].isEmpty()) {
                    removeCardFromSource()
                    game.freeCells[targetIndex].add(movingCard)
                    true
                } else false
            }
            CellType.FOUNDATION -> {
                val foundation = game.foundations[targetIndex]
                if (canMoveToFoundation(movingCard, foundation)) {
                    removeCardFromSource()
                    foundation.add(movingCard)
                    true
                } else false
            }
            CellType.TABLEAU -> {
                val destColumn = game.tableau[targetIndex]
                when (sourceType) {
                    CellType.FREECELL -> {
                        // freecell -> tableau는 한 장 이동
                        if (canMoveToTableau(movingCard, destColumn)) {
                            removeCardFromSource()
                            destColumn.add(movingCard)
                            true
                        } else false
                    }
                    CellType.TABLEAU -> {
                        // tableau -> tableau는 여러 장 이동 가능
                        val sourceColumn = game.tableau[sourceIndex]
                        val movingStack = sourceColumn.subList(sourceCardIndex, sourceColumn.size)

                        if (!canStackMoveToTableau(movingStack, destColumn)) return false

                        val maxMovable = getMaxMovableCardCount()
                        if (movingStack.size > maxMovable) return false

                        for (card in movingStack) {
                            destColumn.add(card)
                        }
                        repeat(movingStack.size) {
                            sourceColumn.removeAt(sourceColumn.size - 1)
                        }
                        true
                    }
                    else -> false
                }
            }
        }

        if (!success) {
            // 이동 실패 시 저장했던 undo 상태는 제거 (이동 안 됐으니 저장도 무효)
            undoStack.removeAt(undoStack.size - 1)
        } else {
            // 이동 성공 시 이동 횟수 증가
            moveCount++
            updateUI()
        }

        return success
    }

    private fun isValidMovingStack(column: List<Card>, startIndex: Int): Boolean {
        // startIndex부터 끝까지 카드가 올바르게 연속되어야 함
        if (startIndex >= column.size) return false

        for (i in startIndex until column.size - 1) {
            val current = column[i]
            val next = column[i + 1]
            if (!current.isOppositeColor(next) || current.rank != next.rank + 1) {
                return false
            }
        }
        return true
    }


    private fun canStackMoveToTableau(stack: List<Card>, destColumn: List<Card>): Boolean {
        if (stack.isEmpty()) return false

        // 스택 내 카드들이 연속적이고 규칙에 맞는지 확인
        for (i in 0 until stack.size - 1) {
            val c1 = stack[i]
            val c2 = stack[i + 1]
            if (!c1.isOppositeColor(c2) || c1.rank != c2.rank + 1) return false
        }

        if (destColumn.isEmpty()) return true
        val targetCard = destColumn.last()
        return stack.first().isOppositeColor(targetCard) && stack.first().rank + 1 == targetCard.rank
    }

    private fun getMaxMovableCardCount(): Int {
        val emptyFreeCells = gameManager.freeCells.count { it.isEmpty() }
        val emptyTableaus = gameManager.tableau.count { it.isEmpty() }

        return ((emptyFreeCells + 1) * 2.0.pow(emptyTableaus)).toInt()
    }

    private fun canMoveToFoundation(card: Card, foundation: List<Card>): Boolean {
        if (foundation.isEmpty()) {
            return card.rank == 1 // Ace
        }
        val top = foundation.last()
        return card.suit == top.suit && card.rank == top.rank + 1
    }



    private fun removeCardFromSource() {
        val game = gameManager
        when (selectedCellType) {
            CellType.FREECELL -> game.freeCells[selectedCellIndex!!].removeFirstOrNull()
            CellType.TABLEAU -> game.tableau[selectedCellIndex!!].removeAt(selectedCardIndex!!)
            else -> {}
        }
    }

    private fun canMoveToTableau(card: Card, column: List<Card>): Boolean {
        if (column.isEmpty()) return true
        val targetCard = column.last()
        return card.isOppositeColor(targetCard) && card.rank + 1 == targetCard.rank
    }

    fun Card.isOppositeColor(other: Card): Boolean {
        val redSuits = setOf(Suit.HEARTS, Suit.DIAMONDS)
        return (redSuits.contains(this.suit)) != (redSuits.contains(other.suit))
    }

    private fun startTimer() {
        elapsedSeconds = 0
        timerHandler.post(timerRunnable)
    }

    private fun stopTimer() {
        timerHandler.removeCallbacks(timerRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopTimer()
    }


    private fun saveStateForUndo() {
        val freeCellsCopy = gameManager.freeCells.map { it.toList() }
        val foundationsCopy = gameManager.foundations.map { it.toList() }
        val tableauCopy = gameManager.tableau.map { it.toList() }

        undoStack.add(Triple(freeCellsCopy, foundationsCopy, tableauCopy))

        if (undoStack.size > MAX_UNDO_SIZE) {
            undoStack.removeAt(0)
        }
    }

}
