package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NpcCrowdDensityTest {
    @Test fun activeCommercialAreasHaveHigherDensityThanClosedAreas() {
        assertTrue(NpcCrowdDensity.spawnStride("marketplace",12.0) <
            NpcCrowdDensity.spawnStride("marketplace",23.0))
        assertTrue(NpcCrowdDensity.spawnStride("school",10.0) <
            NpcCrowdDensity.spawnStride("school",20.0))
    }

    @Test fun densityIsDeterministicAndStableForSameInputs() {
        val first=(0 until 500).filter{NpcCrowdDensity.shouldSpawn(it,"shop",12.0,0)}
        val second=(0 until 500).filter{NpcCrowdDensity.shouldSpawn(it,"shop",12.0,0)}
        assertEquals(first,second)
        assertTrue(first.isNotEmpty())
    }

    @Test fun populationBudgetAndInvalidIndicesAreEnforced() {
        assertFalse(NpcCrowdDensity.shouldSpawn(10,"shop",12.0,180))
        assertFalse(NpcCrowdDensity.shouldSpawn(-1,"shop",12.0,0))
        assertFalse(NpcCrowdDensity.shouldSpawn(10,"shop",12.0,0,0))
        assertTrue(NpcCrowdDensity.shouldSpawn(61,"shop",12.0,0,200))
    }

    @Test fun nonFiniteHourUsesSafeDaytimeFallback() {
        assertEquals(NpcCrowdDensity.spawnStride("cafe",12.0),
            NpcCrowdDensity.spawnStride("cafe",Double.NaN))
    }
}
