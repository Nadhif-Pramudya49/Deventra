package com.deventra.core.navigation

sealed class DeventraRoute(val route: String) {
    data object Splash : DeventraRoute("splash")
    data object Login : DeventraRoute("login")
    data object Register : DeventraRoute("register")
    data object LupaPassword : DeventraRoute("lupa_password")
    data object PanduanLogin : DeventraRoute("panduan_login")
    data object TiketOffline : DeventraRoute("tiket_offline")

    data object Beranda : DeventraRoute("beranda")
    data object Jelajahi : DeventraRoute("jelajahi")
    data object PemindaiRegistrasi : DeventraRoute("pemindai_registrasi")
    data object Tiket : DeventraRoute("tiket")
    data object Profil : DeventraRoute("profil")

    data object EditProfil : DeventraRoute("edit_profil")
    data object PengajuanVerifikasiPanitia : DeventraRoute("pengajuan_verifikasi_panitia")
    data object PengajuanAkunOfficial : DeventraRoute("pengajuan_akun_official?orgId={orgId}") {
        fun createRoute(orgId: String = ""): String {
            return if (orgId.isBlank()) "pengajuan_akun_official" else "pengajuan_akun_official?orgId=$orgId"
        }
    }
    data object ProfilInstansi : DeventraRoute("profil_instansi/{orgId}") {
        fun createRoute(orgId: String): String = "profil_instansi/$orgId"
    }
    data object Notifikasi : DeventraRoute("notifikasi")
    data object PengaturanNotifikasi : DeventraRoute("pengaturan_notifikasi")
    data object PengaturanPrivasi : DeventraRoute("pengaturan_privasi")
    data object BantuanDukungan : DeventraRoute("bantuan_dukungan")

    data object DetailAcara : DeventraRoute("detail_acara/{eventId}") {
        fun createRoute(eventId: String): String = "detail_acara/$eventId"
    }

    data object KonfirmasiPendaftaran : DeventraRoute("konfirmasi_pendaftaran/{eventId}") {
        fun createRoute(eventId: String): String = "konfirmasi_pendaftaran/$eventId"
    }

    data object DetailTiket : DeventraRoute("detail_tiket/{ticketId}") {
        fun createRoute(ticketId: String): String = "detail_tiket/$ticketId"
    }

    data object RiwayatAktivitas : DeventraRoute("riwayat_aktivitas")
    data object SertifikatSaya : DeventraRoute("sertifikat_saya?certId={certId}") {
        fun createRoute(certId: String = ""): String {
            return if (certId.isBlank()) "sertifikat_saya" else "sertifikat_saya?certId=$certId"
        }
    }

    // Rute Panitia (Tahap 4 — dilindungi RBAC Terverifikasi)
    data object RingkasanPanitia : DeventraRoute("panitia/ringkasan")
    data object AcaraSaya : DeventraRoute("panitia/acara_saya")
    data object BuatAcara : DeventraRoute("panitia/buat_acara?eventId={eventId}") {
        fun createRoute(eventId: String = ""): String {
            return if (eventId.isBlank()) "panitia/buat_acara" else "panitia/buat_acara?eventId=$eventId"
        }
    }

    data object DetailPengelolaanAcara : DeventraRoute("panitia/kelola_acara/{eventId}") {
        fun createRoute(eventId: String): String = "panitia/kelola_acara/$eventId"
    }

    data object DaftarPeserta : DeventraRoute("panitia/daftar_peserta?eventId={eventId}") {
        fun createRoute(eventId: String = ""): String {
            return if (eventId.isBlank()) "panitia/daftar_peserta" else "panitia/daftar_peserta?eventId=$eventId"
        }
    }

    data object PemindaiQr : DeventraRoute("panitia/pemindai_qr/{eventId}") {
        fun createRoute(eventId: String): String = "panitia/pemindai_qr/$eventId"
    }

    data object HasilCheckIn : DeventraRoute("panitia/hasil_check_in/{eventId}") {
        fun createRoute(eventId: String): String = "panitia/hasil_check_in/$eventId"
    }

    data object LaporanKehadiran : DeventraRoute("panitia/laporan_kehadiran/{eventId}") {
        fun createRoute(eventId: String): String = "panitia/laporan_kehadiran/$eventId"
    }

    data object KelolaSertifikat : DeventraRoute("panitia/kelola_sertifikat/{eventId}") {
        fun createRoute(eventId: String): String = "panitia/kelola_sertifikat/$eventId"
    }

    data object ProfilPanitia : DeventraRoute("panitia/profil")

    // Rute Administrator (Tahap 5 — dilindungi RBAC Admin)
    data object RingkasanAdmin : DeventraRoute("admin/ringkasan")
    data object VerifikasiPanitia : DeventraRoute("admin/verifikasi_panitia")
    data object DetailVerifikasiPanitia : DeventraRoute("admin/verifikasi_panitia/{applicationId}") {
        fun createRoute(applicationId: String): String = "admin/verifikasi_panitia/$applicationId"
    }

    data object ModerasiAcara : DeventraRoute("admin/moderasi_acara")
    data object DetailReviewAcara : DeventraRoute("admin/moderasi_acara/{eventId}") {
        fun createRoute(eventId: String): String = "admin/moderasi_acara/$eventId"
    }

    data object DataAcaraAdmin : DeventraRoute("admin/data_acara")
    data object ManajemenPengguna : DeventraRoute("admin/pengguna")
    data object KategoriAcara : DeventraRoute("admin/kategori")
    data object LaporanAnalitik : DeventraRoute("admin/laporan_analitik")
    data object DirektoriInstansiAdmin : DeventraRoute("admin/instansi_official")
    data object ProfilAdmin : DeventraRoute("admin/profil")
}
