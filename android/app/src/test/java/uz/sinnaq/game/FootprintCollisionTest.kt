package uz.sinnaq.game
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
class FootprintCollisionTest {
    private val square=floatArrayOf(-1f,-1f,1f,-1f,1f,1f,-1f,1f)
    @Test fun detectsInsideAndOutsidePoints() {
        assertTrue(FootprintCollision.contains(0f,0f,square))
        assertFalse(FootprintCollision.contains(3f,0f,square))
    }
    @Test fun respectsConcaveBuildingFootprints() {
        val lShape=floatArrayOf(0f,0f,4f,0f,4f,1f,1f,1f,1f,4f,0f,4f)
        assertTrue(FootprintCollision.contains(.5f,3f,lShape))
        assertFalse(FootprintCollision.contains(3f,3f,lShape))
    }
    @Test fun collisionUsesFootprintRatherThanOnlyBoundingBox() {
        val lShape=floatArrayOf(0f,0f,4f,0f,4f,1f,1f,1f,1f,4f,0f,4f)
        assertFalse(FootprintCollision.blocks(3f,3f,.2f,0f,4f,0f,4f,lShape))
        assertTrue(FootprintCollision.blocks(.5f,3f,.2f,0f,4f,0f,4f,lShape))
    }
    @Test fun catchesSmallFootprintWhollyInsidePlayerBounds() {
        val tiny=floatArrayOf(.10f,.10f,.16f,.10f,.10f,.16f)
        assertTrue(FootprintCollision.blocks(0f,0f,.2f,.10f,.16f,.10f,.16f,tiny))
    }
}
