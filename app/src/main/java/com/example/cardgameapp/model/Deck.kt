package com.example.cardgameapp.model

class Deck {
    private val cards: MutableList<Card> = mutableListOf()

    fun createFullDeck(repeatCount: Int = 1): List<Card> {
        cards.clear()
        repeat(repeatCount) {
            for (suit in Suit.values()) {
                for (rank in 1..13) {
                    cards.add(Card(suit, rank))
                }
            }
        }
        cards.shuffle()
        return cards.toList()
    }

    fun drawCard(): Card? {
        return if (cards.isNotEmpty()) cards.removeAt(0) else null
    }

    fun size(): Int = cards.size

    fun isEmpty(): Boolean = cards.isEmpty()
}