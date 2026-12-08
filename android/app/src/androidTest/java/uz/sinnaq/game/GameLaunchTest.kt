package uz.sinnaq.game

import android.content.pm.ActivityInfo
import android.opengl.GLSurfaceView
import android.view.ViewGroup
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.ext.junit.rules.ActivityScenarioRule
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameLaunchTest {
    @get:Rule val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test fun launchesNativeLandscapeGameSurface() {
        activityRule.scenario.onActivity { activity ->
            assertEquals(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, activity.requestedOrientation)
            val content = activity.findViewById<ViewGroup>(android.R.id.content)
            assertTrue(content.childCount > 0)
            val root = content.getChildAt(0) as ViewGroup
            assertTrue(root.getChildAt(0) is GLSurfaceView)
        }
    }

    @Test fun rendererLoadsOfflineNukusRoadsAndBuildings() {
        val deadline=System.currentTimeMillis()+90000
        while(!GameTelemetry.worldLoaded && System.currentTimeMillis()<deadline) SystemClock.sleep(200)
        assertTrue(GameTelemetry.worldLoaded)
        assertTrue(GameTelemetry.loadedRoads>3000)
        assertTrue(GameTelemetry.loadedBuildings>9000)
        assertTrue(GameTelemetry.availableWorldChunks>10000)
        assertTrue(GameTelemetry.loadedWorldChunks>0)
    }

    @Test fun includesOfflineNukusMapAsset() {
        activityRule.scenario.onActivity { activity ->
            val json = activity.assets.open("world/chunk--1_0.json").bufferedReader().use { it.readText() }
            val chunk = JSONObject(json)
            assertEquals("-1_0", chunk.getString("id"))
            assertTrue(chunk.getJSONArray("roads").length() > 100)
            assertTrue(chunk.getJSONArray("buildings").length() > 1000)
        }
    }

    @Test fun fullRegionalChunkArchiveIsAvailableOffline() {
        val deadline=System.currentTimeMillis()+30000
        while(!GameTelemetry.worldLoaded && System.currentTimeMillis()<deadline) SystemClock.sleep(200)
        assertTrue(GameTelemetry.worldLoaded)
        assertTrue("Full regional manifest must be packaged",GameTelemetry.availableWorldChunks>=13000)
        assertTrue("Nearby offline chunks must be loaded",GameTelemetry.loadedWorldChunks>=4)
        assertEquals("No regional chunk may be silently skipped",0,GameTelemetry.failedWorldChunks)
        assertTrue("Karakalpakstan ADM2 boundaries must be loaded",GameTelemetry.districtCount>=17)
        assertTrue("Global offline POI index must cover the region",GameTelemetry.missionPoiCount>=7000)
        assertEquals("First campaign chapter must target Nukus city", "Nukus shahri",GameTelemetry.missionTargetDistrict)
    }
}
