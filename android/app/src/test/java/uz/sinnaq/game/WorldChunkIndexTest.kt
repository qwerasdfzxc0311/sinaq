package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldChunkIndexTest {
    private val chunks = listOf(
        WorldChunkMeta("west", "chunks/west.json", -2000f, -1000f, 0f, 1000f),
        WorldChunkMeta("east", "chunks/east.json", 0f, -1000f, 2000f, 1000f),
        WorldChunkMeta("north", "chunks/north.json", -1000f, 1000f, 1000f, 3000f),
        WorldChunkMeta("far", "chunks/far.json", 12000f, 12000f, 14000f, 14000f)
    )

    @Test fun includesChunksWhoseBoundsIntersectTheStreamingRadius() {
        val result = WorldChunkIndex(chunks).nearby(-5f, 5f, 10f)
        assertEquals(setOf("west", "east"), result.map { it.id }.toSet())
    }

    @Test fun selectsNearestChunksFirstAndHonorsBudget() {
        val result = WorldChunkIndex(chunks).nearby(100f, 100f, 5000f, maxChunks = 2)
        assertEquals(listOf("east", "west"), result.map { it.id })
    }

    @Test fun rejectsInvalidQueryAndDoesNotInventDistantChunks() {
        val index = WorldChunkIndex(chunks)
        assertTrue(index.nearby(Float.NaN, 0f, 100f).isEmpty())
        assertTrue(index.nearby(0f, 0f, -1f).isEmpty())
        assertTrue(index.nearby(0f, 0f, 50f).size <= 2)
    }

    @Test fun retainsRemoteMissionTargetChunkAlongsidePlayerChunks() {
        val index=WorldChunkIndex(chunks)
        val playerChunks=index.nearby(100f,100f,1800f,maxChunks=10)
        val targetChunks=index.nearby(13000f,13000f,260f,maxChunks=2)
        val desired=(playerChunks+targetChunks).distinctBy{it.id}.take(12)
        assertTrue(desired.any{it.id=="east"})
        assertTrue(desired.any{it.id=="far"})
    }

    @Test fun distanceUsesChunkRectangleNotItsCenter() {
        val chunk = chunks.first()
        assertEquals(0f, chunk.distanceSquared(-100f, 0f), 0f)
        assertEquals(100f, chunk.distanceSquared(10f, 0f), 0f)
    }
}
