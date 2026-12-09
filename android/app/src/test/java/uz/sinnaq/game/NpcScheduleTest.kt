package uz.sinnaq.game

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NpcScheduleTest {
    @Test fun schoolsAndKindergartensFollowDaytimeHours() {
        assertFalse(NpcSchedule.isOutdoors("school",6.9))
        assertTrue(NpcSchedule.isOutdoors("school",7.0))
        assertTrue(NpcSchedule.isOutdoors("kindergarten",12.0))
        assertFalse(NpcSchedule.isOutdoors("kindergarten",18.0))
    }

    @Test fun shopsAndRestaurantsUseDifferentOpeningHours() {
        assertTrue(NpcSchedule.isOutdoors("marketplace",8.0))
        assertFalse(NpcSchedule.isOutdoors("shop",22.0))
        assertTrue(NpcSchedule.isOutdoors("restaurant",23.5))
        assertFalse(NpcSchedule.isOutdoors("restaurant",1.0))
    }

    @Test fun scheduleWrapsHoursAndHandlesInvalidInput() {
        assertTrue(NpcSchedule.isOutdoors("house",30.0))
        assertTrue(NpcSchedule.isOutdoors("house",-1.0).not())
        assertTrue(NpcSchedule.isOutdoors("unknown",Double.NaN))
    }
}
