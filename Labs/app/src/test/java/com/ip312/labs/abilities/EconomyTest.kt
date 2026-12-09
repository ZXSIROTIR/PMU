package com.ip312.labs.abilities

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EconomyTest {

    @Test
    fun coinsForScore_givesOneCoinPerTenPoints() {
        assertEquals(25, Economy.coinsForScore(250))
        assertEquals(25, Economy.coinsForScore(259))
    }

    @Test
    fun coinsForScore_givesNothingForSmallOrNegativeScores() {
        assertEquals(0, Economy.coinsForScore(9))
        assertEquals(0, Economy.coinsForScore(0))
        assertEquals(0, Economy.coinsForScore(-30))
    }

    @Test
    fun startingCoins_coverAtLeastOneAbilityPurchase() {
        val cheapest = AbilityType.entries.minOf { it.price }

        assertTrue(Economy.STARTING_COINS >= cheapest)
    }
}
