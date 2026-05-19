package com.example.cardgameapp.model

data class Card(
    val suit: Suit,
    val rank: Int,             // 1 = A, 11 = J, 12 = Q, 13 = K
    var isFaceUp: Boolean = false
) {
    fun display(): String {
        if (!isFaceUp) return "XX"
        val rankSymbol = when (rank) {
            1 -> "A"
            11 -> "J"
            12 -> "Q"
            13 -> "K"
            else -> rank.toString()
        }
        return "$rankSymbol${suit.symbol}"
    }
}