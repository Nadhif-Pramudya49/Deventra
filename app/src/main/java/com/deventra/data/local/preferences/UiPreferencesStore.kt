package com.deventra.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Cara kartu acara ditampilkan di layar Jelajahi. */
enum class ExploreLayout(val label: String) {
    /** Satu kolom, kartu besar (bawaan). */
    LIST("Daftar"),

    /** Dua kolom (LazyVerticalGrid), kartu ringkas. */
    GRID("Grid")
}

/** Preferensi tampilan yang bertahan setelah aplikasi ditutup. */
interface UiPreferencesStore {
    val exploreLayout: Flow<ExploreLayout>
    suspend fun setExploreLayout(layout: ExploreLayout)
}

/** Implementasi nyata: DataStore Preferences berkas `deventra_ui`. */
class DataStoreUiPreferences(private val dataStore: DataStore<Preferences>) : UiPreferencesStore {

    override val exploreLayout: Flow<ExploreLayout> = dataStore.safeData()
        .map { prefs -> prefs[KEY_EXPLORE_LAYOUT].toExploreLayout() }
        .distinctUntilChanged()

    override suspend fun setExploreLayout(layout: ExploreLayout) {
        dataStore.edit { prefs -> prefs[KEY_EXPLORE_LAYOUT] = layout.name }
    }

    private companion object {
        val KEY_EXPLORE_LAYOUT = stringPreferencesKey("explore_layout")
    }
}

/** Implementasi di memori untuk unit test JVM dan sebelum DataStore dipasang di MainActivity. */
class InMemoryUiPreferences(initial: ExploreLayout = ExploreLayout.LIST) : UiPreferencesStore {
    private val _exploreLayout = MutableStateFlow(initial)
    override val exploreLayout: StateFlow<ExploreLayout> = _exploreLayout.asStateFlow()

    override suspend fun setExploreLayout(layout: ExploreLayout) {
        _exploreLayout.value = layout
    }
}

/** Nilai tersimpan yang tidak dikenal (mis. dari versi aplikasi lain) kembali ke tampilan Daftar. */
internal fun String?.toExploreLayout(): ExploreLayout =
    ExploreLayout.entries.firstOrNull { it.name == this } ?: ExploreLayout.LIST
