package com.deventra.core.auth

import com.deventra.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoleAccessManagerTest {

    @Test
    fun pesertaAccount_defaultsToParticipantAndRequiresOrganizerVerification() {
        val peserta = DemoAccounts.peserta

        assertTrue(RoleAccessManager.canAccessParticipant(peserta))
        assertFalse(RoleAccessManager.canSwitchToOrganizerMode(peserta))
        assertTrue(RoleAccessManager.requiresOrganizerVerification(peserta))
        assertFalse(RoleAccessManager.canAccessAdmin(peserta))
        assertEquals(UserRole.PESERTA, RoleAccessManager.defaultLandingRole(peserta))
    }

    @Test
    fun verifiedPanitiaAccount_canAccessOrganizerModeButNotAdmin() {
        val panitia = DemoAccounts.panitiaTerverifikasi

        assertTrue(RoleAccessManager.canAccessParticipant(panitia))
        assertTrue(RoleAccessManager.canSwitchToOrganizerMode(panitia))
        assertFalse(RoleAccessManager.requiresOrganizerVerification(panitia))
        assertFalse(RoleAccessManager.canAccessAdmin(panitia))
        assertEquals(UserRole.PESERTA, RoleAccessManager.defaultLandingRole(panitia))
    }

    @Test
    fun adminAccount_hasAdminAccessAndAdminLandingRole() {
        val admin = DemoAccounts.admin

        assertTrue(RoleAccessManager.canAccessAdmin(admin))
        assertEquals(UserRole.ADMIN, RoleAccessManager.defaultLandingRole(admin))
    }
}
