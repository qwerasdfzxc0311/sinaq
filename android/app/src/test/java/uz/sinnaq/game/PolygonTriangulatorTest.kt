package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PolygonTriangulatorTest {
    private fun p(x:Float,z:Float)=WorldProjection.LocalPoint(x,z)
    private fun triangleArea(points:List<WorldProjection.LocalPoint>,indices:List<Int>):Float {
        var total=0f
        for(i in indices.indices step 3) {
            val a=points[indices[i]]; val b=points[indices[i+1]]; val c=points[indices[i+2]]
            total+=abs((b.x-a.x)*(c.z-a.z)-(b.z-a.z)*(c.x-a.x))*.5f
        }
        return total
    }

    @Test fun triangulatesConcaveLShapeWithoutFillingItsNotch() {
        val points=listOf(p(0f,0f),p(4f,0f),p(4f,1f),p(1f,1f),p(1f,4f),p(0f,4f),p(0f,0f))
        val indices=PolygonTriangulator.triangulate(points)
        assertEquals(12,indices.size)
        assertEquals(7f,triangleArea(points,indices),.0001f)
    }

    @Test fun handlesClockwiseAndCounterClockwisePolygons() {
        val ccw=listOf(p(0f,0f),p(5f,0f),p(5f,3f),p(0f,3f))
        val cw=ccw.reversed()
        assertEquals(15f,triangleArea(ccw,PolygonTriangulator.triangulate(ccw)),.0001f)
        assertEquals(15f,triangleArea(cw,PolygonTriangulator.triangulate(cw)),.0001f)
    }

    @Test fun removesDuplicateClosingAndCollinearVertices() {
        val points=listOf(p(0f,0f),p(2f,0f),p(4f,0f),p(4f,4f),p(0f,4f),p(0f,0f))
        val indices=PolygonTriangulator.triangulate(points)
        assertTrue(indices.size>=6)
        assertEquals(16f,triangleArea(points,indices),.0001f)
    }

    @Test fun rejectsDegenerateAndNonFiniteInput() {
        assertTrue(PolygonTriangulator.triangulate(listOf(p(0f,0f),p(1f,1f),p(2f,2f))).isEmpty())
        assertTrue(PolygonTriangulator.triangulate(listOf(p(0f,0f),p(Float.NaN,1f),p(1f,0f))).isEmpty())
    }
}
