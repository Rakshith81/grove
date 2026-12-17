package com.rakshith.mypersonalos

import com.rakshith.mypersonalos.ui.money.AMOUNT_BACKSPACE
import com.rakshith.mypersonalos.ui.money.applyAmountKey
import com.rakshith.mypersonalos.ui.money.formatAmountDisplay
import com.rakshith.mypersonalos.ui.money.guessCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuickAddCategoryTest {

    @Test
    fun amountKeypadBuildsAndEditsAmounts() {
        var amount = ""
        listOf("1", "2", "3", "4", "5", "6", "7").forEach { amount = applyAmountKey(amount, it) }
        assertEquals("1234567", amount)
        assertEquals("12,34,567", formatAmountDisplay(amount))

        amount = applyAmountKey(amount, ".")
        amount = applyAmountKey(amount, "5")
        amount = applyAmountKey(amount, "0")
        assertEquals("1234567.50", amount)
        // Third decimal digit is ignored.
        assertEquals("1234567.50", applyAmountKey(amount, "9"))

        amount = applyAmountKey(amount, AMOUNT_BACKSPACE)
        assertEquals("1234567.5", amount)
        assertEquals("12,34,567.5", formatAmountDisplay(amount))
    }

    @Test
    fun amountKeypadHandlesLeadingZerosAndDecimalStart() {
        assertEquals("0.", applyAmountKey("", "."))
        assertEquals("5", applyAmountKey("0", "5"))
        assertEquals("0.5", applyAmountKey("0.", "5"))
        assertEquals("0.", applyAmountKey("0.", "."))
        // Nine integer digits max.
        assertEquals("123456789", applyAmountKey("123456789", "9"))
        assertEquals("0", formatAmountDisplay(""))
        assertEquals("999", formatAmountDisplay("999"))
        assertEquals("1,234", formatAmountDisplay("1234"))
    }

    @Test
    fun guessCategoryMatchesWholeWordsOnly() {
        assertEquals("Food", guessCategory("Coffee with friends", false))
        assertEquals("Food", guessCategory("swiggy dinner", false))
        assertEquals("Transport", guessCategory("Uber to office", false))
        assertEquals("Rent", guessCategory("December rent", false))
        assertEquals("Groceries", guessCategory("milk and vegetables", false))
        assertEquals("Health", guessCategory("pharmacy tablets", false))
        assertEquals("Entertainment", guessCategory("Netflix", false))
        // "coffee" must not trigger "fee" (Education) and "great" must not trigger "eat".
        assertEquals("Food", guessCategory("coffee", false))
        assertNull(guessCategory("great", false))
        assertNull(guessCategory("", false))

        assertEquals("Salary", guessCategory("June salary", true))
        assertEquals("Freelance", guessCategory("Upwork payout", true))
        assertEquals("Interest", guessCategory("FD interest", true))
        assertEquals("Gift", guessCategory("birthday gift", true))
        assertNull(guessCategory("coffee", true))
    }
}
