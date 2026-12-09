package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Test

class GraphicsProfilesTest {
    @Test fun qualityProfilesHaveMonotonicBudgets() {
        val low=GraphicsProfiles.forQuality(0)
        val medium=GraphicsProfiles.forQuality(1)
        val high=GraphicsProfiles.forQuality(2)
        assertEquals(65f,low.pedestrianDistanceMeters,0f)
        assertEquals(85f,medium.pedestrianDistanceMeters,0f)
        assertEquals(105f,high.pedestrianDistanceMeters,0f)
        assertEquals(2,low.trafficVehicleLimit)
        assertEquals(3,medium.trafficVehicleLimit)
        assertEquals(4,high.trafficVehicleLimit)
        assertEquals(4,low.streetLampLimit)
        assertEquals(7,medium.streetLampLimit)
        assertEquals(10,high.streetLampLimit)
        assertEquals(.5f,low.weatherParticleScale,0f)
        assertEquals(.75f,medium.weatherParticleScale,0f)
        assertEquals(1f,high.weatherParticleScale,0f)
    }

    @Test fun invalidQualityLevelsAreClamped() {
        assertEquals(GraphicsProfiles.forQuality(0),GraphicsProfiles.forQuality(-100))
        assertEquals(GraphicsProfiles.forQuality(2),GraphicsProfiles.forQuality(100))
    }
}
