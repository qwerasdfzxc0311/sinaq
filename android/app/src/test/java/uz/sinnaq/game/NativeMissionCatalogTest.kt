package uz.sinnaq.game
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
class NativeMissionCatalogTest {
    @Test fun containsAllTenChaptersAndThirtyMissions() {
        assertEquals(10,NativeMissionCatalog.chapters.size)
        assertEquals(30,NativeMissionCatalog.steps.size)
        assertEquals("Qaytish",NativeMissionCatalog.step(0).chapterTitle)
        assertEquals("So‘nggi chegara",NativeMissionCatalog.step(29).chapterTitle)
    }
    @Test fun branchChoicesAreAuthoredAndIdentifiable() {
        val branchSteps=NativeMissionCatalog.steps.filter{it.choices.isNotEmpty()}
        assertTrue(branchSteps.size>=4)
        assertTrue(branchSteps.all{it.choices.size==2})
    }
    @Test fun campaignTargetsProgressThroughRealAdministrativeDistricts() {
        assertEquals("Nukus shahri",NativeMissionCatalog.step(0).preferredDistrict)
        assertEquals("Xo‘jayli tumani",NativeMissionCatalog.step(3).preferredDistrict)
        assertEquals("Mo‘ynoq tumani",NativeMissionCatalog.step(15).preferredDistrict)
        assertEquals("Beruniy tumani",NativeMissionCatalog.step(24).preferredDistrict)
        assertEquals("Bo‘zatov tumani",NativeMissionCatalog.step(27).preferredDistrict)
        assertEquals(17,NativeMissionCatalog.steps.mapNotNull{it.preferredDistrict}.toSet().size)
    }

    @Test fun targetResolverPrefersTheAuthoredDistrictBeforeNearestCityPoi() {
        val pois=listOf(
            MissionPoi("nukus","Nukus school","school",5f,0f,"Nukus shahri"),
            MissionPoi("xoj","Xo‘jayli school","school",12000f,0f,"Xo‘jayli tumani")
        )
        val target=NativeMissionCatalog.resolveTarget(3,pois,RoadPoint(0f,0f),emptySet())
        assertNotNull(target)
        assertEquals("Xo‘jayli tumani",target!!.district)
        assertEquals("xoj",target.id)
    }

    @Test fun targetResolverPrefersMissionRelevantRealPoiKind() {
        val pois=listOf(
            MissionPoi("a","Cafe","cafe",10f,0f),
            MissionPoi("b","School","school",60f,0f)
        )
        val target=NativeMissionCatalog.resolveTarget(3,pois,RoadPoint(0f,0f),emptySet())
        assertNotNull(target)
        assertEquals("school",target!!.kind)
    }
}
