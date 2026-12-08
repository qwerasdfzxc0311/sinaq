package uz.sinnaq.game
import org.junit.Assert.assertEquals
import org.junit.Test
class WorldProjectionTest {
    @Test fun originMapsToZero() {
        val p=WorldProjection.toLocal(WorldProjection.ORIGIN_LON,WorldProjection.ORIGIN_LAT)
        assertEquals(0f,p.x,0.001f); assertEquals(0f,p.z,0.001f)
    }
    @Test fun eastIsPositiveXAndNorthIsNegativeZ() {
        val origin=WorldProjection.toLocal(59.6166,42.4619)
        val east=WorldProjection.toLocal(59.6176,42.4619)
        val north=WorldProjection.toLocal(59.6166,42.4629)
        assertEquals(true,east.x>origin.x); assertEquals(true,north.z<origin.z)
        assertEquals(82f,east.x,1.5f); assertEquals(-111.32f,north.z,1.5f)
    }
}
