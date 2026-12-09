package com.ip312.labs.abilities

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShopRulesTest {

    @Test
    fun purchase_deductsPriceAndAddsOneCharge() {
        val result = ShopRules.purchase(coins = 100, owned = 1, type = AbilityType.BOMB)

        assertEquals(
            PurchaseResult.Success(coins = 100 - AbilityType.BOMB.price, charges = 2),
            result
        )
    }

    @Test
    fun purchase_failsWhenNotEnoughCoins_andReportsMissingAmount() {
        val result = ShopRules.purchase(coins = 10, owned = 0, type = AbilityType.FREEZE)

        assertEquals(
            PurchaseResult.NotEnoughCoins(missing = AbilityType.FREEZE.price - 10),
            result
        )
    }

    @Test
    fun purchase_failsWhenChargeLimitIsReached_evenWithPlentyOfCoins() {
        val result = ShopRules.purchase(
            coins = 10_000,
            owned = Economy.MAX_CHARGES,
            type = AbilityType.SLOW
        )

        assertEquals(PurchaseResult.LimitReached, result)
    }

    @Test
    fun purchase_allowsBuyingTheLastChargeBelowTheLimit() {
        val result = ShopRules.purchase(
            coins = AbilityType.MULTI_STRIKE.price,
            owned = Economy.MAX_CHARGES - 1,
            type = AbilityType.MULTI_STRIKE
        )

        assertEquals(
            PurchaseResult.Success(coins = 0, charges = Economy.MAX_CHARGES),
            result
        )
    }

    @Test
    fun fromId_findsEveryAbility_andRejectsUnknownIds() {
        for (type in AbilityType.entries) {
            assertEquals(type, AbilityType.fromId(type.id))
        }

        assertNull(AbilityType.fromId("unknown"))
    }
}
