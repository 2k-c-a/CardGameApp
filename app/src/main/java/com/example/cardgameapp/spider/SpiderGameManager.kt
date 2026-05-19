package com.example.cardgameapp.spider

import com.example.cardgameapp.model.Card
import com.example.cardgameapp.model.Suit

class SpiderGameManager(private val difficulty: SpiderDifficulty) {

    val columns: MutableList<MutableList<Card>> = MutableList(10) { mutableListOf() }
    val stock: MutableList<Card> = mutableListOf()

    fun initializeGame() {
        if (columns.size < 10) {
            columns.clear()
            repeat(10) { columns.add(mutableListOf()) }
        } else {
            for (column in columns) {
                column.clear()
            }
        }

        stock.clear()

        val fullDeck = generateDeck(difficulty.suitCount)
        fullDeck.shuffle()

        // 10개 열에 카드 분배 (앞 4열에 6장, 나머지에 5장)
        var cardIndex = 0
        for (i in 0 until 10) {
            val columnSize = if (i < 4) 6 else 5
            repeat(columnSize) {
                val card = fullDeck[cardIndex++]
                columns[i].add(card)
            }
        }

        // 각 열의 마지막 카드 공개
        columns.forEach { column ->
            if (column.isNotEmpty()) column.last().isFaceUp = true
        }

        // 나머지 카드는 stock에 저장
        stock.addAll(fullDeck.subList(cardIndex, fullDeck.size))
    }

    private fun generateDeck(suitCount: Int): MutableList<Card> {
        val suits = when (suitCount) {
            1 -> listOf(Suit.SPADES)
            2 -> listOf(Suit.SPADES, Suit.HEARTS)
            4 -> listOf(Suit.SPADES, Suit.HEARTS, Suit.DIAMONDS, Suit.CLUBS)
            else -> listOf(Suit.SPADES)
        }

        val deck = mutableListOf<Card>()
        val repeatCount = 104 / (13 * suits.size)  // 104장을 suit 종류에 맞춰 반복

        repeat(repeatCount) {
            for (suit in suits) {
                for (rank in 1..13) {
                    deck.add(Card(suit, rank))
                }
            }
        }

        return deck
    }


    fun dealNewRow() {
        if (columns.any { it.isEmpty() }) return

        for (i in 0 until 10) {
            val card = stock.removeAt(0)
            card.isFaceUp = true
            columns[i].add(card)
        }
    }

    fun printGameState() {
        for ((index, column) in columns.withIndex()) {
            println("열 ${index + 1}: " + column.joinToString(" ") { it.display() })
        }
        println("남은 카드 수: ${stock.size}")
    }

    fun copyColumns(): List<MutableList<Card>> {
        return columns.map { column -> column.map { it.copy() }.toMutableList() }
    }

    fun restoreColumns(savedColumns: List<MutableList<Card>>) {
        columns.forEach { it.clear() }
        savedColumns.forEachIndexed { index, savedColumn ->
            columns[index].addAll(savedColumn.map { it.copy() })
        }
    }
}
