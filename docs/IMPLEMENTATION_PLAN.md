# Rencana Implementasi Aplikasi Android Deventra (UII)

Dokumen ini merangkum arsitektur, struktur proyek, daftar 37 layar final, hubungan navigasi, komponen reusable, dan tahapan implementasi Jetpack Compose untuk **Deventra**.

---

## 1. Arsitektur Aplikasi

Deventra menerapkan **Clean Modular MVVM + Unidirectional Data Flow (UDF)** berbasis 100% Jetpack Compose:

```
┌──────────────────────────────────────────────────────────┐
│                 Presentation Layer (UI)                  │
│  Jetpack Compose Screens + StateFlow UiState + NavHost   │
├──────────────────────────────────────────────────────────┤
│               Domain & Access Control (RBAC)             │
│       RoleAccessManager + UseCase / Business Rules       │
├──────────────────────────────────────────────────────────┤
│                     Data Layer                           │
│    Repositories (Demo / Remote) + Coil Local Cache       │
└──────────────────────────────────────────────────────────┘
```

- **Satu Aplikasi, Tiga Peran (RBAC):**
  - `PESERTA` (default setelah masuk): menjelajahi acara, mendaftar, melihat tiket & sertifikat, serta mengelola profil.
  - `PANITIA`: diakses lewat **Profil → Mode Panitia**. Hanya aktif jika akun berstatus panitia terverifikasi (`TERVERIFIKASI`). Peserta yang belum terverifikasi diarahkan ke alur pengajuan verifikasi panitia.
  - `ADMIN`: hanya terbuka untuk akun dengan role `ADMIN`. Tidak ada opsi bagi pengguna biasa untuk mengaktifkan role Admin sendiri.
  - **Akun Demo Akademik:** Disiapkan 3 akun pengujian terpisah (`Peserta`, `Panitia Terverifikasi`, `Admin`) untuk demonstrasi tanpa mekanisme pemilihan role bebas di lingkungan produksi.

---

## 2. Struktur Folder Project

```text
Deventra/
├── docs/
│   ├── DESIGN.md
│   ├── IMPLEMENTATION_PLAN.md
│   ├── Laporan_Pengembangan_Deventra_v1.pdf
│   ├── PAB_Ide.pdf
│   └── stitch-reference/          (31 folder layar referensi + screen.png + code.html)
└── app/src/
    ├── main/
    │   ├── res/
    │   │   ├── drawable/          (ic_deventra_crest.xml + aset gambar demo Stitch)
    │   │   ├── font/              (Plus Jakarta Sans Regular, Medium, SemiBold, Bold, ExtraBold)
    │   │   └── values/            (strings.xml, colors.xml, themes.xml)
    │   └── java/com/deventra/
    │       ├── MainActivity.kt
    │       ├── DeventraApp.kt
    │       ├── core/
    │       │   ├── auth/          (RoleAccessManager.kt)
    │       │   ├── designsystem/  (Color.kt, Type.kt, Shape.kt, Spacing.kt, Theme.kt)
    │       │   ├── components/    (DeventraLogo, TopBar, BottomBar, Buttons, TextField, Badges, Cards)
    │       │   └── navigation/    (DeventraRoute.kt, DeventraNavHost.kt)
    │       ├── data/
    │       │   └── model/         (DeventraModels.kt, DemoEventData.kt)
    │       └── feature/
    │           ├── auth/          (Splash, Login, Register, LupaPassword)
    │           ├── participant/
    │           │   └── home/      (BerandaViewModel.kt, BerandaScreen.kt + layar peserta lain)
    │           ├── organizer/     (Ringkasan Panitia, Acara Saya, Buat Acara, Kelola, Peserta, Pemindai QR, Hasil Presensi, Laporan, Sertifikat)
    │           ├── admin/         (Ringkasan Admin, Tinjauan Moderasi & Panitia, Data Acara Mobile, Pengguna, Kategori, Analitik)
    │           └── shared/        (Pusat Notifikasi, Edit Profil, Pengaturan Notifikasi, Privasi, Bantuan)
    └── test/java/com/deventra/    (Unit tests ViewModel & RBAC)
```

---

## 3. Daftar Layar Final (37 Layar) & Hubungan Navigasi

Terdiri dari **31 layar referensi Stitch final** + **6 halaman tambahan** untuk kelengkapan navigasi dan RBAC:

### A. Autentikasi & Pembuka (4 Layar)
1. **SplashScreen** (`splash_screen`) → cek sesi → *Login* / *Beranda* / *Ringkasan Admin*.
2. **LoginScreen** (`login`) → *Register*, *LupaPassword*, atau masuk sesuai role akun (`Beranda` untuk Peserta/Panitia default, `Ringkasan Admin` untuk Admin).
3. **RegisterScreen** (`register`) → kembali ke *Login*.
4. **LupaPasswordScreen** (`lupa_password`) → kirim tautan → *Login*.

### B. Peran Peserta (9 Layar) — *Bottom Nav: Beranda | Jelajahi | Tiket | Profil*
5. **BerandaScreen** (`beranda`) → *PusatNotifikasi*, *JelajahiAcara* (via cari/chip/Lihat Semua), *DetailAcara*.
6. **JelajahiAcaraScreen** (`jelajahi_acara`) → *DetailAcara*.
7. **DetailAcaraScreen** (`detail_acara_2` — **Final dengan Top App Bar Deep Navy `#17365D`**) → *KonfirmasiPendaftaran*.
8. **KonfirmasiPendaftaranScreen** (`konfirmasi_pendaftaran`) → *DetailTiketDigital* / *TiketSaya*.
9. **TiketSayaScreen** (`tiket_saya`) → *DetailTiketDigital*.
10. **DetailTiketDigitalScreen** (`detail_tiket_digital`) → kode QR tiket & status presensi.
11. **SertifikatSayaScreen** (`sertifikat_saya`) + modal pratinjau e-sertifikat.
12. **RiwayatAktivitasScreen** (`riwayat_aktivitas`) → *DetailAcara*, *SertifikatSaya*.
13. **ProfilScreen** (`profil`) → *EditProfil*, *RiwayatAktivitas*, *SertifikatSaya*, *PengaturanNotifikasi*, *PengaturanPrivasi*, *BantuanDukungan*, *Mode Panitia* (via RBAC: ke *RingkasanPanitia* jika terverifikasi atau ke *PengajuanVerifikasiPanitia* jika belum), serta *Keluar* → *Login*.

### C. Halaman Tambahan & RBAC (6 Layar)
14. **PusatNotifikasiScreen** (ikon lonceng pada Top Bar Peserta, Panitia, Admin).
15. **EditProfilScreen** (dari menu *Profil*).
16. **PengaturanNotifikasiScreen** (dari menu *Profil*).
17. **PengaturanPrivasiScreen** (dari menu *Profil*).
18. **BantuanDukunganScreen** (dari menu *Profil*).
19. **PengajuanVerifikasiPanitiaScreen** (gerbang RBAC dari *Profil → Mode Panitia* bagi pengguna belum terverifikasi).

### D. Peran Panitia (9 Layar) — *Bottom Nav: Ringkasan | Acara Saya | Peserta | Profil*
20. **RingkasanPanitiaScreen** (`dashboard_panitia`) → *BuatAcara*, *AcaraSaya*, *DetailPengelolaanAcara*.
21. **AcaraSayaScreen** (`acara_saya`) → *DetailPengelolaanAcara*, *BuatAcara* (lanjut edit draf), *LaporanKehadiran*.
22. **BuatAcaraScreen** (`buat_acara`) → simpan draf / ajukan publikasi → *AcaraSaya*.
23. **DetailPengelolaanAcaraScreen** (`detail_pengelolaan_acara`) → *PemindaiQr*, *BuatAcara* (mode edit), *DaftarPeserta*, *LaporanKehadiran*, *KelolaSertifikat*.
24. **DaftarPesertaScreen** (`daftar_peserta`) → filter status presensi (*Sudah Presensi* / *Belum Presensi*).
25. **PemindaiQrScreen** (`qr_scanner`) + modal input ID tiket manual → *HasilCheckIn*.
26. **HasilCheckInScreen** (`hasil_check_in`) → *PemindaiQr* (*Pindai Tiket Berikutnya*).
27. **LaporanKehadiranScreen** (`laporan_kehadiran`) → ringkasan statistik & ekspor laporan.
28. **KelolaSertifikatScreen** (`kelola_sertifikat`) → pratinjau template & terbitkan sertifikat peserta.

### E. Peran Admin (9 Layar) — *Bottom Nav: Ringkasan | Tinjauan | Pengguna | Profil*
29. **RingkasanAdminScreen** (`dashboard_admin`) → *VerifikasiPanitia*, *ModerasiAcara*, *DataAcara*, *KategoriAcara*, *LaporanAnalitik*.
30. **ModerasiAcaraScreen** (`moderasi_acara`, tab segmented *Tinjauan*) → *DetailReviewAcara*.
31. **DetailReviewAcaraScreen** (`detail_review_acara`) → setujui / tolak pengajuan acara.
32. **VerifikasiPanitiaScreen** (`verifikasi_panitia`, tab segmented *Tinjauan*) → *DetailVerifikasiPanitia*.
33. **DetailVerifikasiPanitiaScreen** (`detail_verifikasi_panitia`) → pratinjau berkas, setujui / tolak panitia.
34. **DataAcaraScreen** (`data_acara` — **Adaptasi Mobile Kartu Vertikal**) → 4 KPI, pencarian & filter, daftar kartu acara & aksi *Lihat Detail* / *Moderasi* → *DetailAcara* / *DetailReviewAcara*.
35. **ManajemenPenggunaScreen** (`manajemen_pengguna`) → kelola akses & status pengguna.
36. **KategoriAcaraScreen** (`kategori_acara`) + modal tambah/edit kategori.
37. **LaporanAnalitikScreen** (`laporan_dan_analitik`) → KPI pertumbuhan, diagram batang ganda bulanan, distribusi kategori, peringkat fakultas.

---

## 4. Komponen yang Dapat Digunakan Kembali

- **Navigasi & Bar Atas:** `DeventraBrandTopBar`, `DeventraNavyTopBar`, `DeventraParticipantBottomBar`, `DeventraOrganizerBottomBar`, `DeventraAdminBottomBar`.
- **Kontrol Interaktif:** `DeventraPrimaryButton`, `DeventraSecondaryButton`, `DeventraDangerButton`, `DeventraSearchBar`, `DeventraTextField`, `DeventraCategoryChip`.
- **Indikator & Media:** `DeventraFeaturedBadge`, `DeventraStatusBadge`, `DeventraEventImage` (Coil + lokal), `QuotaProgressBar`, `QrCodeCanvas`.
- **Kartu & Struktur:** `FeaturedEventCard`, `CompactHorizontalEventCard`, `StandardEventCard`, `SectionHeader`, `KpiStatCard`, `TicketPassCard`, `SettingsMenuRow`, `UserInitialAvatar`, `AnalyticsDoubleBarChart`, `DeventraModalDialog`.

---

## 5. Rencana Implementasi Bertahap

1. **Tahap 1 (Aktif):** Perapihan struktur, dokumentasi final, **Design System lengkap**, RBAC core, dan **Beranda Peserta** + verifikasi build, unit test, dan perbandingan visual Stitch.
2. **Tahap 2 — Autentikasi & Menu Profil:** `Splash`, `Login` (3 akun uji RBAC), `Register`, `LupaPassword`, `Profil`, dan 6 halaman tambahan (`EditProfil`, `PengaturanNotifikasi`, `PengaturanPrivasi`, `BantuanDukungan`, `PusatNotifikasi`, `PengajuanVerifikasiPanitia`).
3. **Tahap 3 — Alur Lengkap Peserta:** `JelajahiAcara`, `DetailAcara` (`detail_acara_2`), `KonfirmasiPendaftaran`, `TiketSaya`, `DetailTiketDigital`, `SertifikatSaya`, `RiwayatAktivitas`.
4. **Tahap 4 — Alur Lengkap Panitia:** `RingkasanPanitia`, `AcaraSaya`, `BuatAcara`, `DetailPengelolaanAcara`, `DaftarPeserta`, `PemindaiQr`, `HasilCheckIn`, `LaporanKehadiran`, `KelolaSertifikat`.
5. **Tahap 5 — Alur Lengkap Admin:** `RingkasanAdmin`, `ModerasiAcara`, `DetailReviewAcara`, `VerifikasiPanitia`, `DetailVerifikasiPanitia`, `DataAcara` (mobile card layout), `ManajemenPengguna`, `KategoriAcara`, `LaporanAnalitik`.
6. **Tahap 6 — Integrasi Navigasi End-to-End & Audit Final:** Pengujian alur RBAC lintas 3 peran, audit seluruh tombol/navigasi, pengujian unit & UI Compose, serta verifikasi kesesuaian visual seluruh layar.
