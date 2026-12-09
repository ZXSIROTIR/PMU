package com.ip312.labs.abilities

object Economy {

    const val STARTING_COINS = 100

    const val MAX_CHARGES = 5

    const val POINTS_PER_COIN = 10

    fun coinsForScore(score: Int): Int =
        if (score <= 0) 0 else score / POINTS_PER_COIN
}
