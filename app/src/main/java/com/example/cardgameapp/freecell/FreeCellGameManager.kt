package com.example.cardgameapp.freecell

import com.example.cardgameapp.model.Card
import com.example.cardgameapp.model.Deck

class FreeCellGameManager {

    val freeCells = List(4) { mutableListOf<Card>() }
    val foundations = List(4) { mutableListOf<Card>() }
    val tableau: MutableList<MutableList<Card>> = MutableList(8) { mutableListOf() }

    fun initializeGame() {
        freeCells.forEach { it.clear() }
        foundations.forEach { it.clear() }
        tableau.forEach { it.clear() }

        val deck = Deck()
        val cards = deck.createFullDeck(repeatCount = 1)  // FreeCell은 1벌만 사용

        for (i in 0 until cards.size) {
            val columnIndex = i % 8
            cards[i].isFaceUp = true
            tableau[columnIndex].add(cards[i])
        }
    }


    fun copyColumns(): List<List<Card>> {
        return tableau.map { it.toList() }
    }




}