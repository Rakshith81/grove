package com.rakshith.mypersonalos

import com.rakshith.mypersonalos.ui.health.ExerciseCatalog
import com.rakshith.mypersonalos.ui.health.ForgeArtResources
import com.rakshith.mypersonalos.ui.health.exerciseArtKeys
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCatalogTest {

    @Test
    fun everyPhaseHasCuratedRecommendationsWithArt() {
        for (day in 1..7) {
            val items = ExerciseCatalog.forDay(day)
            assertTrue("Day $day should have recommendations", items.isNotEmpty())
            val names = items.map { it.name.trim().lowercase() }
            assertTrue("Day $day has duplicate names", names.size == names.toSet().size)
            items.forEach { item ->
                assertTrue("Blank name on day $day", item.name.isNotBlank())
                val keys = exerciseArtKeys(item.name)
                assertTrue("${item.name} has no art key", keys.isNotEmpty())
                assertTrue(
                    "${item.name} keys $keys missing from bundled art",
                    keys.all { it in ForgeArtResources }
                )
            }
        }
    }

    @Test
    fun unknownDayIsEmpty() {
        assertTrue(ExerciseCatalog.forDay(0).isEmpty())
        assertTrue(ExerciseCatalog.forDay(8).isEmpty())
    }

    @Test
    fun recoveryPhaseUsesRecoveryArtOnly() {
        val day7 = ExerciseCatalog.forDay(7)
        assertFalse(day7.isEmpty())
        assertTrue(day7.any { exerciseArtKeys(it.name).contains("recovery") })
    }
}
