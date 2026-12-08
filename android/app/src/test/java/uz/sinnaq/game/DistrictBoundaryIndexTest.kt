package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DistrictBoundaryIndexTest {
    private fun point(x:Float,z:Float)=WorldProjection.LocalPoint(x,z)
    private val square=listOf(point(0f,0f),point(10f,0f),point(10f,10f),point(0f,10f))

    @Test fun resolvesDistrictForInsidePointAndRejectsOutsidePoint() {
        val index=DistrictBoundaryIndex(listOf(DistrictBoundary("1","Nukus",listOf(square))))
        assertEquals("Nukus",index.findAt(5f,5f))
        assertNull(index.findAt(20f,5f))
    }

    @Test fun treatsBoundaryEdgeAsInside() {
        val index=DistrictBoundaryIndex(listOf(DistrictBoundary("1","Nukus",listOf(square))))
        assertEquals("Nukus",index.findAt(0f,5f))
    }

    @Test fun supportsDisjointPolygonsForOneDistrict() {
        val second=listOf(point(20f,20f),point(30f,20f),point(30f,30f),point(20f,30f))
        val index=DistrictBoundaryIndex(listOf(DistrictBoundary("1","Muynak",listOf(square,second))))
        assertEquals("Muynak",index.findAt(25f,25f))
    }

    @Test fun rejectsNonFiniteCoordinates() {
        val index=DistrictBoundaryIndex(listOf(DistrictBoundary("1","Nukus",listOf(square))))
        assertNull(index.findAt(Float.NaN,0f))
    }
}
