package com.deventra.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Menguji penyimpanan preferensi di atas `DataStore<Preferences>` (kunci, nilai bawaan, `edit {}`).
 * Penyimpan berkasnya diganti versi di memori: penulisan berkas DataStore memakai rename atomik
 * yang hanya dijamin di Android, dan test JVM tidak boleh menulis ke folder temp sistem.
 */
class DataStorePreferencesTest {

    /** DataStore<Preferences> di memori dengan semantik yang sama: pembaruan berurutan, data berupa Flow. */
    private class MemoryPreferencesDataStore : DataStore<Preferences> {
        private val state = MutableStateFlow(emptyPreferences())
        private val writeLock = Mutex()
        override val data: StateFlow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            writeLock.withLock { transform(state.value).also { state.value = it } }
    }

    @Test
    fun rememberMe_bawaanMatiLaluTersimpan() = runBlocking {
        val store = DataStoreRememberMeStore(MemoryPreferencesDataStore())
        assertFalse(store.isRemembered())

        store.setRemembered(true)
        assertTrue(store.isRemembered())

        store.setRemembered(false)
        assertFalse(store.isRemembered())
    }

    @Test
    fun rememberMe_memakaiKunciLamaAgarIkutMigrasiSharedPreferences() = runBlocking {
        val dataStore = MemoryPreferencesDataStore()
        DataStoreRememberMeStore(dataStore).setRemembered(true)
        assertEquals(setOf("remember_me"), dataStore.data.value.asMap().keys.map { it.name }.toSet())
    }

    @Test
    fun tampilanJelajahi_bawaanDaftarLaluGridTersimpan() = runBlocking {
        val dataStore = MemoryPreferencesDataStore()
        val prefs = DataStoreUiPreferences(dataStore)
        assertEquals(ExploreLayout.LIST, prefs.exploreLayout.first())

        prefs.setExploreLayout(ExploreLayout.GRID)

        assertEquals(ExploreLayout.GRID, prefs.exploreLayout.first())
        // Objek baru di atas DataStore yang sama membaca nilai yang sudah disimpan.
        assertEquals(ExploreLayout.GRID, DataStoreUiPreferences(dataStore).exploreLayout.first())
    }

    @Test
    fun nilaiTersimpanTakDikenal_kembaliKeDaftar() = runBlocking {
        val dataStore = MemoryPreferencesDataStore()
        dataStore.edit { it[stringPreferencesKey("explore_layout")] = "KARUSEL" }

        assertEquals(ExploreLayout.LIST, DataStoreUiPreferences(dataStore).exploreLayout.first())
        assertEquals(ExploreLayout.LIST, null.toExploreLayout())
    }
}
