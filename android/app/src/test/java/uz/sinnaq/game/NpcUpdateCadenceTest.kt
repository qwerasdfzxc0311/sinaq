package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NpcUpdateCadenceTest {
    @Test fun nearPedestriansReceiveHighestUpdateRate() {
        assertEquals(.10f,NpcUpdateCadence.intervalSeconds(0f),.0001f)
        assertEquals(.10f,NpcUpdateCadence.intervalSeconds(28f),.0001f)
    }

    @Test fun cadenceDecreasesWithDistance() {
        val near=NpcUpdateCadence.intervalSeconds(20f)
        val mid=NpcUpdateCadence.intervalSeconds(45f)
        val far=NpcUpdateCadence.intervalSeconds(90f)
        val distant=NpcUpdateCadence.intervalSeconds(180f)
        assertTrue(near<mid && mid<far && far<distant)
    }

    @Test fun invalidDistanceUsesSafestLowFrequencyTier() {
        assertEquals(1.2f,NpcUpdateCadence.intervalSeconds(Float.NaN),.0001f)
        assertEquals(1.2f,NpcUpdateCadence.intervalSeconds(Float.POSITIVE_INFINITY),.0001f)
        assertEquals(1.2f,NpcUpdateCadence.intervalSeconds(-1f),.0001f)
    }

    @Test fun accumulatedTimeIsPreservedUntilAnUpdateIsDue() {
        val first=NpcUpdateCadence.consumeElapsed(.04f,.03f,.10f)
        assertEquals(0f,first.first,.0001f)
        assertEquals(.07f,first.second,.0001f)
        val second=NpcUpdateCadence.consumeElapsed(first.second,.05f,.10f)
        assertEquals(.12f,second.first,.0001f)
        assertEquals(0f,second.second,.0001f)
    }

    @Test fun elapsedAndFrameDeltaAreSanitizedAndBounded() {
        val result=NpcUpdateCadence.consumeElapsed(Float.NaN,Float.POSITIVE_INFINITY,.10f)
        assertEquals(.25f,result.first,.0001f)
        assertEquals(0f,result.second,.0001f)
        val capped=NpcUpdateCadence.consumeElapsed(1.4f,.25f,.10f)
        assertEquals(.75f,capped.first,.0001f)
        assertEquals(.75f,capped.second,.0001f)
    }
}
