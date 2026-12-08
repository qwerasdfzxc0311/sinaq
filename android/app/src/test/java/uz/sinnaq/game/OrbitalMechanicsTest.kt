package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrbitalMechanicsTest {
    private val earth=OrbitalMechanics.bodies.first { it.id=="earth" }
    private val moon=OrbitalMechanics.bodies.first { it.id=="moon" }
    private val mars=OrbitalMechanics.bodies.first { it.id=="mars" }

    @Test fun earthGravityAndLowOrbitVelocityArePhysicallyPlausible() {
        assertEquals(9.82,OrbitalMechanics.gravityAtAltitude(earth,0.0)!!,.03)
        val iss=OrbitalMechanics.circularOrbitSpeedMps(earth,408.0)!!
        assertTrue(iss in 7600.0..7800.0)
        assertTrue(OrbitalMechanics.escapeVelocityMps(earth,0.0)!!>11000.0)
    }

    @Test fun planetaryGravityReflectsDifferentMassesAndRadii() {
        assertEquals(1.62,OrbitalMechanics.gravityAtAltitude(moon,0.0)!!,.04)
        assertEquals(3.71,OrbitalMechanics.gravityAtAltitude(mars,0.0)!!,.05)
    }

    @Test fun atmosphereAndDragFallWithAltitude() {
        val sea=OrbitalMechanics.atmosphericDensity(earth,0.0)
        val high=OrbitalMechanics.atmosphericDensity(earth,100.0)
        assertTrue(sea>high)
        val drag=OrbitalMechanics.dragAccelerationMps2(earth,0.0,100.0,.5,2.0,1000.0)!!
        assertTrue(drag>0.0)
        assertEquals(0.0,OrbitalMechanics.atmosphericDensity(moon,0.0),0.0)
    }

    @Test fun rocketEquationAndOrbitPeriodRejectInvalidInputs() {
        val delta=OrbitalMechanics.idealDeltaVelocityMps(10000.0,5000.0,300.0)!!
        assertTrue(delta>2000.0)
        assertNull(OrbitalMechanics.idealDeltaVelocityMps(5000.0,10000.0,300.0))
        assertNull(OrbitalMechanics.circularOrbitSpeedMps(earth,-1.0))
        assertTrue(OrbitalMechanics.orbitalPeriodSeconds(earth,408.0)!! in 5000.0..6000.0)
    }
}
