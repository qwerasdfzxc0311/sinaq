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

    @Test fun choosesMostSpecificBoundaryWhenCityIsNestedInsideDistrict() {
        val district=listOf(point(0f,0f),point(100f,0f),point(100f,100f),point(0f,100f))
        val city=listOf(point(20f,20f),point(40f,20f),point(40f,40f),point(20f,40f))
        val index=DistrictBoundaryIndex(listOf(
            DistrictBoundary("district","Nukus tumani",listOf(district)),
            DistrictBoundary("city","Nukus shahri",listOf(city))
        ))
        assertEquals("Nukus shahri",index.findAt(30f,30f))
        assertEquals("Nukus tumani",index.findAt(70f,70f))
    }

    @Test fun usesCoarseLookupForDetailedInteriorAndExactLookupNearBoundary() {
        val detailed=ArrayList<WorldProjection.LocalPoint>()
        for(i in 0..300) detailed.add(point(i* (10_000f/300f),0f))
        for(i in 0..300) detailed.add(point(10_000f,i* (10_000f/300f)))
        for(i in 0..300) detailed.add(point(10_000f-i* (10_000f/300f),10_000f))
        for(i in 0..300) detailed.add(point(0f,10_000f-i* (10_000f/300f)))
        val index=DistrictBoundaryIndex(listOf(DistrictBoundary("detailed","Mo‘ynoq",listOf(detailed))))
        assertEquals("Mo‘ynoq",index.findAt(5_000f,5_000f))
        assertEquals("Mo‘ynoq",index.findAt(10f,5_000f))
        assertNull(index.findAt(-100f,5_000f))
    }

    @Test fun rejectsNonFiniteCoordinates() {
        val index=DistrictBoundaryIndex(listOf(DistrictBoundary("1","Nukus",listOf(square))))
        assertNull(index.findAt(Float.NaN,0f))
    }
}
