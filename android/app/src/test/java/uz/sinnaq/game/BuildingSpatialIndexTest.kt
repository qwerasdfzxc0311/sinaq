package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildingSpatialIndexTest {
    private fun box(id:Int,minX:Float,maxX:Float,minZ:Float,maxZ:Float) =
        BuildingBox(id,minX,maxX,minZ,maxZ,floatArrayOf(
            minX,minZ,maxX,minZ,maxX,maxZ,minX,maxZ
        ))

    @Test fun findsBuildingsAcrossSpatialCellBoundaries() {
        val index=BuildingSpatialIndex(64f)
        assertTrue(index.add(box(1,63f,65f,10f,12f)))
        assertTrue(index.blocks(64.5f,11f,.6f))
    }

    @Test fun rejectsDistantBuildingsWithoutScanningWholeWorld() {
        val index=BuildingSpatialIndex(64f)
        for(i in 0 until 5000) {
            val x=i*100f
            index.add(box(i,x,x+12f,0f,12f))
        }
        assertFalse(index.blocks(20f,20f,1f))
        // Broad-phase cell lookup may return a same-cell false positive; narrow phase must reject it.
        assertEquals(1,index.candidates(20f,20f,1f).size)
        assertTrue(index.candidates(600000f,20f,1f).isEmpty())
        assertEquals(5000,index.size)
    }

    @Test fun deduplicatesFootprintsInsertedIntoMultipleCells() {
        val index=BuildingSpatialIndex(32f)
        index.add(box(1,-100f,100f,-100f,100f))
        assertEquals(1,index.candidates(0f,0f,2f).size)
    }

    @Test fun findsClosestExteriorApproachForFootprint() {
        val index=BuildingSpatialIndex()
        assertTrue(index.add(box(7,-5f,5f,-4f,4f)))
        val entry=index.nearestEntry(0f,6f,10f)
        assertTrue(entry!=null)
        assertEquals(7,entry!!.buildingId)
        assertEquals(2f,entry.distanceMeters,.001f)
        assertTrue(entry.approachZ>4f)
    }

    @Test fun nearestEntryHonoursRadiusAndChoosesClosestBuilding() {
        val index=BuildingSpatialIndex()
        index.add(box(1,-10f,-6f,-2f,2f))
        index.add(box(2,4f,8f,-2f,2f))
        val entry=index.nearestEntry(0f,0f,12f)
        assertTrue(entry!=null)
        assertEquals(2,entry!!.buildingId)
        assertEquals(4f,entry.distanceMeters,.001f)
        assertEquals(null,index.nearestEntry(100f,100f,2f))
        assertEquals(null,index.nearestEntry(Float.NaN,0f,12f))
    }

    @Test fun clearAndInvalidGeometryAreSafe() {
        val index=BuildingSpatialIndex()
        assertFalse(index.add(BuildingBox(1,0f,1f,0f,1f,floatArrayOf(0f,0f))))
        assertEquals(0,index.size)
        index.add(box(2,0f,10f,0f,10f))
        index.clear()
        assertEquals(0,index.size)
        assertFalse(index.blocks(1f,1f,1f))
    }
}
