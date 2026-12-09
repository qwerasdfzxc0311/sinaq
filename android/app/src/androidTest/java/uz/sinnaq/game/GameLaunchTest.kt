package uz.sinnaq.game

import android.content.pm.ActivityInfo
import android.opengl.GLSurfaceView
import android.view.ViewGroup
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameLaunchTest {
    @Test fun launchesNativeLandscapeGameSurface() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertEquals(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, activity.requestedOrientation)
                val content = activity.findViewById<ViewGroup>(android.R.id.content)
                assertTrue("Activity content view is empty", content.childCount > 0)
                val root = content.getChildAt(0) as ViewGroup
                assertTrue("Native OpenGL game surface is missing", root.getChildAt(0) is GLSurfaceView)
            }
        }
    }

    @Test fun rendererLoadsOfflineRegionalWorldAndDistrictCoverage() {
        ActivityScenario.launch(MainActivity::class.java).use {
            val deadline=System.currentTimeMillis()+180_000
            while(!GameTelemetry.worldLoaded && System.currentTimeMillis()<deadline) SystemClock.sleep(200)
            assertTrue(
                "World did not finish loading in 180s; notice=${GameTelemetry.notice}, chunks=${GameTelemetry.loadedWorldChunks}, failed=${GameTelemetry.failedWorldChunks}, loadMs=${GameTelemetry.worldLoadMs}",
                GameTelemetry.worldLoaded
            )
            assertTrue("Expected real road geometry; loaded roads=${GameTelemetry.loadedRoads}",GameTelemetry.loadedRoads>3000)
            assertTrue("Expected detailed building geometry; loaded buildings=${GameTelemetry.loadedBuildings}",GameTelemetry.loadedBuildings>9000)
            assertTrue("Full regional manifest missing; available=${GameTelemetry.availableWorldChunks}",GameTelemetry.availableWorldChunks>=13000)
            assertTrue("Nearby offline chunks missing; loaded=${GameTelemetry.loadedWorldChunks}",GameTelemetry.loadedWorldChunks>=4)
            assertEquals("No regional chunk may be silently skipped",0,GameTelemetry.failedWorldChunks)
            assertTrue("Karakalpakstan ADM2 boundaries missing; districts=${GameTelemetry.districtCount}",GameTelemetry.districtCount>=17)
            assertTrue("Global offline POI index incomplete; POIs=${GameTelemetry.missionPoiCount}",GameTelemetry.missionPoiCount>=7000)
            assertEquals("First campaign chapter must target Nukus city", "Nukus shahri",GameTelemetry.missionTargetDistrict)
        }
    }

    @Test fun includesOfflineNukusMapAsset() {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val json=context.assets.open("world/chunk--1_0.json").bufferedReader().use { it.readText() }
        val chunk=JSONObject(json)
        assertEquals("-1_0",chunk.getString("id"))
        assertTrue(chunk.getJSONArray("roads").length()>100)
        assertTrue(chunk.getJSONArray("buildings").length()>1000)
    }
}
