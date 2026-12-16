package com.deventra.core.auth

import com.deventra.data.model.UserRole

/** Akun demo untuk tombol masuk cepat di halaman Masuk; sama persis dengan tabel di README. */
data class DemoLoginAccount(
    val role: UserRole,
    val label: String,
    val email: String,
    val password: String
)

object DemoLoginAccounts {
    val peserta = DemoLoginAccount(UserRole.PESERTA, "Peserta", "21523001@students.uii.ac.id", "deventra123")
    val panitia = DemoLoginAccount(UserRole.PANITIA, "Panitia", "panitia.fti@students.uii.ac.id", "panitia123")
    val admin = DemoLoginAccount(UserRole.ADMIN, "Admin", "admin@uii.ac.id", "admin123")

    val all: List<DemoLoginAccount> = listOf(peserta, panitia, admin)
}
