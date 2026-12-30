package com.example

import com.example.data.PricingCalculator
import com.example.data.SeedMenu
import com.example.data.model.CartItemEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class BillTest {
    @Test
    fun emptyCartHasZeroTotals() {
        val bill = PricingCalculator.calculate(emptyList())
        assertEquals(0.0, bill.subtotal, 0.001)
        assertEquals(0.0, bill.deliveryFee, 0.001)
        assertEquals(0.0, bill.tax, 0.001)
        assertEquals(0.0, bill.total, 0.001)
    }

    @Test
    fun cartUnderThresholdChargesDeliveryFeeAndGst() {
        val items = listOf(
            CartItemEntity(
                cartKey = "8_Full",
                menuItemId = 8,
                name = "Veg Manchurian",
                portion = "Full",
                unitPrice = 130.0,
                imageResName = "img_dumplings",
                quantity = 1
            )
        )
        val bill = PricingCalculator.calculate(items)
        assertEquals(130.0, bill.subtotal, 0.001)
        assertEquals(30.0, bill.deliveryFee, 0.001)
        assertEquals(6.50, bill.tax, 0.001)
        assertEquals(166.50, bill.total, 0.001)
        assertEquals(170.0, bill.remainingForFreeDelivery, 0.001)
    }

    @Test
    fun cartAtOrOverThresholdUnlocksFreeDelivery() {
        val items = listOf(
            CartItemEntity(
                cartKey = "30_Full",
                menuItemId = 30,
                name = "Veg Triple Schezwan Rice",
                portion = "Full",
                unitPrice = 200.0,
                imageResName = "img_wok_kungpao",
                quantity = 2
            )
        )
        val bill = PricingCalculator.calculate(items)
        assertEquals(400.0, bill.subtotal, 0.001)
        assertEquals(0.0, bill.deliveryFee, 0.001)
        assertEquals(20.0, bill.tax, 0.001)
        assertEquals(420.0, bill.total, 0.001)
        assertEquals(0.0, bill.remainingForFreeDelivery, 0.001)
    }

    @Test
    fun seedMenuHasAll41VegDishesFromMenuCard() {
        assertEquals(41, SeedMenu.initialItems.size)
        assertEquals(true, SeedMenu.initialItems.all { it.isVegetarian })
    }
}
