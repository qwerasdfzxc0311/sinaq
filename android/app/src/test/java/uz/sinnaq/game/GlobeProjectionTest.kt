package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobeProjectionTest {
    @Test fun geographicCoordinatesRoundTripOnEarthSphere() {
        val point=GlobeProjection.toSphere(42.4619,59.6166)!!
        val geographic=GlobeProjection.toGeographic(point)!!
        assertEquals(42.4619,geographic.latitude,1e-8)
        assertEquals(59.6166,geographic.longitude,1e-8)
        assertEquals(0.0,geographic.altitudeKm,1e-8)
    }

    @Test fun altitudeChangesDistanceFromEarthCenter() {
        val ground=GlobeProjection.toSphere(0.0,0.0)!!
        val orbit=GlobeProjection.toSphere(0.0,0.0,408.0)!!
        assertEquals(408.0,kotlin.math.sqrt(orbit.x*orbit.x+orbit.y*orbit.y+orbit.z*orbit.z)-kotlin.math.sqrt(ground.x*ground.x+ground.y*ground.y+ground.z*ground.z),1e-8)
    }

    @Test fun invalidCoordinatesAreRejected() {
        assertNull(GlobeProjection.toSphere(91.0,0.0))
        assertNull(GlobeProjection.toSphere(0.0,181.0))
        assertNull(GlobeProjection.toSphere(Double.NaN,0.0))
        assertNull(GlobeProjection.toGeographic(GlobePoint(0.0,0.0,0.0)))
    }

    @Test fun earthCompletesOneRotationPerGameDay() {
        assertEquals(0.0,GlobeProjection.earthRotationRadians(0.0),1e-8)
        assertEquals(0.0,GlobeProjection.earthRotationRadians(WorldClock.GAME_SECONDS_PER_DAY),1e-8)
        assertEquals(kotlin.math.PI,GlobeProjection.earthRotationRadians(WorldClock.GAME_SECONDS_PER_DAY/2.0),1e-8)
        val point=GlobeProjection.toSphere(0.0,0.0)!!
        val rotated=GlobeProjection.rotate(point,kotlin.math.PI/2)
        assertTrue(kotlin.math.abs(rotated.z)>6000.0)
    }
}
