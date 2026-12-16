package com.deventra.data.remote

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncDiffTest {

    private fun row(id: String, value: Int) =
        JsonObject(mapOf("id" to JsonPrimitive(id), "value" to JsonPrimitive(value)))

    @Test
    fun `baris baru dikirim sebagai upsert`() {
        val diff = computeSyncDiff(emptyMap(), mapOf("a" to row("a", 1)))
        assertEquals(listOf(row("a", 1)), diff.upserts)
        assertTrue(diff.deletes.isEmpty())
    }

    @Test
    fun `baris berubah dikirim ulang dan baris sama dilewati`() {
        val previous = mapOf("a" to row("a", 1), "b" to row("b", 1))
        val current = mapOf("a" to row("a", 2), "b" to row("b", 1))
        val diff = computeSyncDiff(previous, current)
        assertEquals(listOf(row("a", 2)), diff.upserts)
        assertTrue(diff.deletes.isEmpty())
    }

    @Test
    fun `baris hilang dikirim sebagai delete`() {
        val diff = computeSyncDiff(mapOf("a" to row("a", 1), "b" to row("b", 1)), mapOf("a" to row("a", 1)))
        assertTrue(diff.upserts.isEmpty())
        assertEquals(listOf("b"), diff.deletes)
    }

    @Test
    fun `tanpa perubahan tidak ada yang dikirim`() {
        assertTrue(computeSyncDiff(emptyMap(), emptyMap()).isEmpty)
        val same = mapOf("a" to row("a", 1))
        assertTrue(computeSyncDiff(same, same).isEmpty)
    }
}
