package com.movtery.zalithlauncher.ui.screens.content.home

import org.junit.Assert.assertEquals
import org.junit.Test

class ParseOrderTest {
    private val default = listOf(0, 1, 2, 3)

    @Test
    fun validOrderIsKept() = assertEquals(listOf(2, 0, 3, 1), parseOrder("2,0,3,1"))

    @Test
    fun badOrdersFallBack() {
        listOf(null, "", "0,1,2", "0,0,1,2", "0,1,2,4", "a,b,c,d").forEach { assertEquals(default, parseOrder(it)) }
    }
}
