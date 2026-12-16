package com.deventra

import androidx.compose.ui.graphics.toArgb
import com.deventra.core.components.AdminNavTab
import com.deventra.core.components.OrganizerNavTab
import com.deventra.core.components.ParticipantNavTab
import com.deventra.core.designsystem.DeventraColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Verifikasi konsistensi token visual dan struktur bottom navigation lintas semua peran pada Wave 1.
 */
class Wave1NavigationConsistencyTest {

    @Test
    fun allRoleBottomTabsKeepFourPrimaryDestinationsWithoutNotificationTab() {
        val participantLabels = ParticipantNavTab.entries.map { it.label }
        val organizerLabels = OrganizerNavTab.entries.map { it.label }
        val adminLabels = AdminNavTab.entries.map { it.label }

        assertEquals(listOf("Beranda", "Jelajahi", "Tiket", "Profil"), participantLabels)
        assertEquals(listOf("Ringkasan", "Acara Saya", "Peserta", "Profil"), organizerLabels)
        assertEquals(listOf("Ringkasan", "Tinjauan", "Pengguna", "Profil"), adminLabels)

        assertFalse(participantLabels.any { it.contains("Notifikasi", ignoreCase = true) })
        assertFalse(organizerLabels.any { it.contains("Notifikasi", ignoreCase = true) })
        assertFalse(adminLabels.any { it.contains("Notifikasi", ignoreCase = true) })
    }

    @Test
    fun wave1OfficialInstitutionalNavyGoldPaletteTokensMatchSpecification() {
        assertEquals(0xFF0B2752.toInt(), DeventraColors.NavyDeep.toArgb())
        assertEquals(0xFF071C3E.toInt(), DeventraColors.NavyDark.toArgb())
        assertEquals(0xFFE3BE76.toInt(), DeventraColors.GoldMuted.toArgb())
        assertEquals(0xFFF7F8FA.toInt(), DeventraColors.Background.toArgb())
    }
}
