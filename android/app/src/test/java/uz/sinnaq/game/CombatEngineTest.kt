package uz.sinnaq.game
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
class CombatEngineTest {
    @Test fun hitRequiresTargetInFrontAndInRange() {
        assertTrue(CombatEngine.canMeleeHit(0f,0f,0f,0f,-2f))
        assertFalse(CombatEngine.canMeleeHit(0f,0f,0f,0f,2f))
        assertFalse(CombatEngine.canMeleeHit(0f,0f,0f,0f,-4f))
    }
    @Test fun attackCooldownPreventsRapidRepeatedHits() {
        assertFalse(CombatEngine.cooldownReady(.3f,0f))
        assertTrue(CombatEngine.cooldownReady(.7f,0f))
    }
    @Test fun damageNeverProducesNegativeHealth() {
        assertEquals(65,CombatEngine.applyDamage(100,35))
        assertEquals(0,CombatEngine.applyDamage(10,50))
    }
}
