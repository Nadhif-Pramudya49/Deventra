package com.deventra.data.remote

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncDiffTest {

    private fun row(id: String, value: Int, other: String = "x") = JsonObject(
        mapOf("id" to JsonPrimitive(id), "value" to JsonPrimitive(value), "other" to JsonPrimitive(other))
    )

    @Test
    fun `baris baru dikirim utuh sebagai sisipan`() {
        val diff = computeSyncDiff(emptyMap(), mapOf("a" to row("a", 1)))
        assertEquals(listOf(row("a", 1)), diff.inserts)
        assertTrue(diff.updates.isEmpty())
        assertTrue(diff.deletes.isEmpty())
    }

    @Test
    fun `baris berubah hanya mengirim kolom yang berubah dan baris sama dilewati`() {
        val previous = mapOf("a" to row("a", 1), "b" to row("b", 1))
        val current = mapOf("a" to row("a", 2), "b" to row("b", 1))
        val diff = computeSyncDiff(previous, current)
        assertTrue(diff.inserts.isEmpty())
        assertEquals(listOf(RowUpdate("a", JsonObject(mapOf("value" to JsonPrimitive(2))))), diff.updates)
    }

    @Test
    fun `kolom yang dihitung server tidak pernah dikirim untuk baris lama`() {
        val previous = mapOf("a" to row("a", 1))
        val onlyCounter = computeSyncDiff(previous, mapOf("a" to row("a", 2)), serverManagedColumns = setOf("value"))
        assertTrue(onlyCounter.isEmpty)

        val withOther = computeSyncDiff(previous, mapOf("a" to row("a", 2, other = "y")), setOf("value"))
        assertEquals(listOf(RowUpdate("a", JsonObject(mapOf("other" to JsonPrimitive("y"))))), withOther.updates)

        val inserted = computeSyncDiff(emptyMap(), mapOf("a" to row("a", 2)), setOf("value"))
        assertEquals(listOf(row("a", 2)), inserted.inserts)
    }

    @Test
    fun `baris hilang dikirim sebagai delete`() {
        val diff = computeSyncDiff(mapOf("a" to row("a", 1), "b" to row("b", 1)), mapOf("a" to row("a", 1)))
        assertTrue(diff.inserts.isEmpty() && diff.updates.isEmpty())
        assertEquals(listOf("b"), diff.deletes)
    }

    @Test
    fun `tanpa perubahan tidak ada yang dikirim`() {
        assertTrue(computeSyncDiff(emptyMap(), emptyMap()).isEmpty)
        val same = mapOf("a" to row("a", 1))
        assertTrue(computeSyncDiff(same, same).isEmpty)
    }
}
