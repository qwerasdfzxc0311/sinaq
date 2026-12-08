package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class HostileSpawnPlannerTest {
    @Test fun createsCombatPositionsWhenRemoteRoadDataIsSparse() {
        val target=RoadPoint(100f,200f)
        val points=HostileSpawnPlanner.plan(target,emptyList(),{_,_->false})
        assertEquals(3,points.size)
        assertTrue(points.all{hypot(it.x-target.x,it.z-target.z) in 22f..95f})
        assertEquals(3,points.map{"${(it.x*10).toInt()}:${(it.z*10).toInt()}"}.toSet().size)
    }

    @Test fun avoidsBuildingCollisionAndUsesRoadPointsFirst() {
        val target=RoadPoint(0f,0f)
        val road=RoadPoint(30f,0f)
        val points=HostileSpawnPlanner.plan(target,listOf(road),{x,z->x in 29f..31f && z in -1f..1f})
        assertEquals(3,points.size)
        assertTrue(points.none{it==road})
        assertTrue(points.all{hypot(it.x,it.z)>=22f})
    }

    @Test fun returnsNoPositionsWhenAllGroundIsBlocked() {
        val points=HostileSpawnPlanner.plan(RoadPoint(0f,0f),emptyList(),{_,_->true})
        assertTrue(points.isEmpty())
    }
}
