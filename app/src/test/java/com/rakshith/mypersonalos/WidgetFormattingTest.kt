package com.rakshith.mypersonalos

import com.rakshith.mypersonalos.widget.WidgetFormatting
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetFormattingTest {
    @Test
    fun tasksSummary_coversQuietDoneAndOverdueDays() {
        assertEquals("Nothing scheduled today", WidgetFormatting.tasksSummary(0, 0, 0))
        assertEquals("1 overdue task", WidgetFormatting.tasksSummary(0, 0, 1))
        assertEquals("2 of 4 done today", WidgetFormatting.tasksSummary(4, 2, 0))
        assertEquals("All 3 done today", WidgetFormatting.tasksSummary(3, 3, 0))
        assertEquals("2 of 4 done today · 2 overdue", WidgetFormatting.tasksSummary(4, 2, 2))
    }
}
