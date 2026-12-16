# DEVENTRA — Laporan Regression Testing & Final Quality Improvement

**Tanggal:** 13 Desember 2026  
**Status Git:** Perubahan hanya berada di working tree lokal (**belum di-commit dan belum di-push ke GitHub** sesuai instruksi).  
**Cakupan Pekerjaan:** Regression Testing (Tahap 1), Penyelesaian UX/Fungsionalitas/Aksesibilitas (Tahap 2), dan Kesiapan Arsitektur Backend (Tahap 3).

---

## 1. Ringkasan Hasil Regression Testing

Pengujian regresi menyeluruh dilakukan setelah perbaikan integritas data Tahap 1–5 serta penyelesaian perbaikan UX, aksesibilitas, dan kesiapan arsitektur backend:

| Metode Verifikasi | Cakupan | Status | Keterangan Faktual |
| :--- | :--- | :--- | :--- |
| **Build APK (`:app:assembleDebug`)** | Kompilasi penuh Kotlin/Compose, resources, dan packaging APK | **LULUS** | `app-debug.apk` (`24.621.742` bytes) terbangun tanpa error (`BUILD SUCCESSFUL`). |
| **JVM Unit & Cross-Role Integration Tests (`:app:testDebugUnitTest`)** | 13 suite pengujian (86 test case) mencakup lifecycle akun, isolasi data, RBAC 3 peran, QR/PDF, CSV, deadline, moderasi, token sesi, DI, dan alur E2E lintas peran | **LULUS (86/86)** | `tests=86, failures=0, errors=0, skipped=0`. Termasuk suite baru `FullRegressionE2ETest` dan `QualityAndBackendReadinessTest`. |
| **Android Static Analysis (`:app:lintDebug`)** | Audit API compatibility (`NewApi`), Compose rules, manifest, keamanan statis, dan resource | **LULUS (0 Error)** | 2 error `NewApi` ditemukan dan diperbaiki; hasil akhir `0 errors, 60 warnings`. |
| **Runtime Emulator API 37 (`Medium_Phone_API_37.0`)** | Pengujian UI visual, Intent Share Sheet, MediaStore file write nyata, dan logcat pada perangkat virtual | **TERKENDALA RAM HOST** | Gagal pada 2 percobaan boot akibat keterbatasan commit virtual memory host (`FreeVirtGB = 3,76 GB`; proses emulator crash OOM `glib/gmem.c:169: failed to allocate 8448 bytes`). |

**Kesimpulan Umum Regresi:** Seluruh logika bisnis lintas peran, validasi batas pendaftaran, alur moderasi Admin ↔ Panitia ↔ Peserta, check-in QR (valid/duplikat/lintas-acara/tidak valid), isolasi akun, sinkronisasi kategori aktif, pembangkitan CSV/PDF, serta RBAC **terverifikasi lulus 100%** melalui `assembleDebug`, `86/86` unit & integration test JVM, dan `lintDebug` (0 error). Verifikasi visual dan *OS system sheet* pada emulator API 37 belum dapat diselesaikan pada sesi ini karena keterbatasan RAM/virtual memory host dan didokumentasikan secara terbuka pada Bagian 5.

---

## 2. Daftar Masalah yang Ditemukan

### A. Masalah Baru yang Ditemukan Selama Audit Lanjutan & Lint (Sudah Diperbaiki)

1. **[High] Error `NewApi` pada Penyimpanan MediaStore (`CertificatePdfManager.kt` & `DeventraCsvExporter.kt`)**
   - **Deskripsi:** Pemanggilan `MediaStore.Downloads.EXTERNAL_CONTENT_URI` di dalam fungsi `saveWithMediaStore(...)` memicu 2 error `NewApi` pada `:app:lintDebug` karena `minSdk = 24` sedangkan konstanta tersebut membutuhkan API 29 (`Build.VERSION_CODES.Q`). Meskipun pemanggilannya sudah dibungkus `if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)`, fungsi privat belum dianotasi `@RequiresApi(Build.VERSION_CODES.Q)`.
   - **Solusi:** Menambahkan `@RequiresApi(Build.VERSION_CODES.Q)` dan import `androidx.annotation.RequiresApi` pada `CertificatePdfManager.saveWithMediaStore` dan `DeventraCsvExporter.saveWithMediaStore`.

2. **[Medium] Inkonsistensi Badge Notifikasi Belum Dibaca di 5 Layar Sekunder Panitia & Admin**
   - **Deskripsi:** Layar utama (`BerandaScreen`, `JelajahiAcaraScreen`, `TiketSayaScreen`, `ProfilScreen`, `RingkasanPanitiaScreen`, `ProfilPanitiaScreen`, `RingkasanAdminScreen`, `ProfilAdminScreen`) sudah menampilkan indikator badge notifikasi belum dibaca, tetapi 5 layar sekunder yang memakai `DeventraNavyTopBar` + `Icons.Outlined.Notifications` (`ModerasiAcaraScreen`, `VerifikasiPanitiaScreen`, `ManajemenPenggunaScreen`, `KelolaSertifikatScreen`, `HasilCheckInScreen`) selalu menampilkan ikon lonceng polos tanpa titik status unread.
   - **Solusi:** Menambahkan `showTrailingBadge: Boolean = false` dan semantic `contentDescription` unread pada `DeventraNavyTopBar`, meneruskan `hasUnreadNotifications` di kelima layar tersebut, serta menyambungkannya ke `RingkasanAdminViewModel` dan `RingkasanPanitiaViewModel` di `DeventraNavHost.kt`.

3. **[Medium] Touch Target Avatar Top Bar Panitia & Admin di Bawah 48dp**
   - **Deskripsi:** Avatar profil pada `DeventraOrganizerBrandTopBar` (`DeventraTopBar.kt`) dan `DeventraAdminBrandTopBar` (`DeventraAdminComponents.kt`) memiliki area klik `.size(34.dp).clickable(...)`, di bawah standar minimum aksesibilitas touch target Android `48.dp`.
   - **Solusi:** Membungkus avatar visual `34.dp` di dalam `Box(modifier = Modifier.size(48.dp).clip(CircleShape).clickable(...), contentAlignment = Alignment.Center)` tanpa mengubah ukuran visual desain.

### B. Temuan Minor / Peringatan Lint yang Masih Tersisa (Non-Blocking)

4. **[Low] Peringatan Compose `ModifierParameter` (3 lokasi)**
   - **Lokasi:** `DeventraBadges.kt:40`, `DeventraStateComponents.kt:40`, `SertifikatSayaScreen.kt:76` (`modifier: Modifier = Modifier` bukan parameter opsional pertama).
   - **Dampak:** Peringatan konvensi API Compose; tidak memengaruhi fungsi maupun rendering UI.

5. **[Low] Peringatan `EmptySuperCall` (23 ViewModel) & `UnusedResources` / `IconLocation`**
   - **Deskripsi:** `super.onCleared()` kosong di 23 ViewModel, `values/colors.xml` + `event_seminar_teknologi.jpg` tidak terpakai, serta aset `.jpg` berada di `res/drawable/` daripada `drawable-nodpi/`. Juga terdapat warning deprecation `Icons.Outlined.EventNote` dan `Icons.Outlined.FactCheck` saat kompilasi Kotlin (disarankan pindah ke `Icons.AutoMirrored.Outlined.*`).
   - **Dampak:** Tidak menyebabkan error build ataupun gangguan runtime; menjadi kandidat perapian P2 sebelum rilis publik.

---

## 3. Perbaikan yang Dilakukan

### Tahap 2 — Penyelesaian UX, Fungsionalitas, dan Aksesibilitas

1. **Tombol Bagikan Menggunakan Android Share Intent (`DeventraShareHelper.kt`)**
   - Mengganti callback snackbar/placeholder menjadi `Intent.ACTION_SEND` + `Intent.createChooser(...)` melalui `DeventraShareHelper.sharePlainText(...)` pada:
     - `DetailAcaraScreen.kt`: membagikan judul acara, jadwal, lokasi, dan penyelenggara UII.
     - `DetailTiketDigitalScreen.kt`: membagikan ringkasan tiket digital tanpa membocorkan payload QR opak/PII peserta.
     - `LaporanKehadiranScreen.kt`: membagikan ringkasan metrik kehadiran acara.

2. **Ekspor CSV Nyata Berstandar RFC 4180 (`DeventraCsvExporter.kt`, `file_paths.xml`)**
   - Menghasilkan file CSV UTF-8 dengan BOM (`\uFEFF`) dan escaping koma/tanda kutip/baris baru untuk:
     - Daftar peserta acara (`DaftarPesertaViewModel.exportAttendeesCsv` + `DaftarPesertaScreen`).
     - Laporan kehadiran acara (`LaporanKehadiranViewModel.exportReport(context)` + `LaporanKehadiranScreen`).
     - Log audit & laporan platform Admin (`LaporanAnalitikViewModel.exportAuditCsv` + `LaporanAnalitikScreen`).
   - Disimpan ke `MediaStore.Downloads` (`Downloads/Deventra/`) pada Android 10+ dan `Documents/Deventra/` via `FileProvider` (`exports/` ditambahkan ke `file_paths.xml`) pada API 24–28.

3. **Dialog Konfirmasi untuk Tindakan Admin Berdampak Besar**
   - `ModerasiAcaraScreen.kt`: dialog konfirmasi `AlertDialog` sebelum menyetujui publikasi acara langsung dari daftar antrean.
   - `ManajemenPenggunaScreen.kt`: dialog konfirmasi `AlertDialog` sebelum menonaktifkan/mengaktifkan akun serta sebelum memberikan/mencabut hak akses Panitia, disertai pelokalan teks label peran.

4. **IME Next/Done Focus Form, Multiline Deskripsi, DatePicker/TimePicker & Validasi Deadline**
   - `DeventraTextField.kt`: integrasi `LocalFocusManager` (`moveFocus(FocusDirection.Down)` pada `ImeAction.Next`, `clearFocus()` pada `Done`/`Search`), tinggi minimum `48.dp`, `minimumInteractiveComponentSize()` pada tombol ikon akhir, dan `semantics` error/live region.
   - `EventDeadlineValidator.kt` & `DeventraModels.kt`: penambahan `registrationDeadlineEpochMillis` pada `EventItem` dan `OrganizerEventFormInput`, serta fungsi validasi urutan tanggal (`deadlineMillis <= eventDateMillis`) dan kadaluarsa pendaftaran (`isRegistrationDeadlinePassed`).
   - `ParticipantEventRepository.kt`: pemblokiran otomatis pendaftaran jika `publishStatus != DIPUBLIKASIKAN` atau `EventDeadlineValidator.isRegistrationDeadlinePassed` bernilai `true`.
   - `BuatAcaraViewModel.kt` & `BuatAcaraScreen.kt`: penggantian input tanggal/waktu teks polos menjadi Material 3 `DatePickerDialog` dan `TimePicker`, penggunaan `DeventraMultilineTextField` untuk deskripsi, validasi batas pendaftaran tidak melewati tanggal acara, serta tombol `"Ajukan Publikasi"` yang jelas alur tinjauannya.

5. **Sinkronisasi Kategori Aktif Admin & Konsistensi Badge Notifikasi**
   - `BuatAcaraViewModel` mengobservasi `AdminRepository.categories` secara reaktif sehingga kategori yang dinonaktifkan Admin otomatis hilang dari pilihan di formulir acara Panitia.
   - `DeventraTopBar.kt` & `DeventraAdminComponents.kt` menyeragamkan indikator badge unread dan aksesibilitasnya di seluruh layar Peserta, Panitia, dan Admin (`ModerasiAcaraScreen`, `VerifikasiPanitiaScreen`, `ManajemenPenggunaScreen`, `KelolaSertifikatScreen`, `HasilCheckInScreen`).

6. **Komponen State Reusable & Aksesibilitas (`DeventraStateComponents.kt`, `DeventraBadges.kt`, `DeventraBottomBar.kt`, `DeventraButtons.kt`)**
   - Membuat komponen reusable `DeventraLoadingCard`, `DeventraErrorBanner`, `DeventraSuccessBanner`, dan `DeventraEmptyStateCard`.
   - Menambahkan `isLoading: Boolean = false` beserta indikator progres pada `DeventraPrimaryButton`.
   - Mempergelap warna teks `SemanticTone.WARNING` pada `DeventraBadges.kt` menjadi `#7A4B00` untuk kontras WCAG AA, menambahkan `minimumInteractiveComponentSize()` serta semantik `Role.Tab` pada `DeventraCategoryChip` dan seluruh 3 bottom bar (`DeventraParticipantBottomBar`, `DeventraOrganizerBottomBar`, `DeventraAdminBottomBar`).

### Tahap 3 — Persiapan Arsitektur Backend

1. **Kontrak State Standar (`UiLoadState.kt`):** mendefinisikan `UiLoadState<out T>` (`Loading`, `Success`, `Error`) dan `AsyncActionState` (`isSubmitting`, `errorMessage`, `successMessage`), diadopsi pada `BerandaViewModel` dan `DetailAcaraViewModel` tanpa merusak kompatibilitas state yang sudah berjalan.
2. **Abstraksi Repository Lengkap (`RepositoryInterfaces.kt`):** menambahkan interface `SessionRepository` (diimplementasikan `LocalSessionRepository`) dan `ParticipantRepository` (diimplementasikan `ParticipantEventRepository`), melengkapi interface `OrganizerEventRepository` dan `AdminRepository` yang sudah ada.
3. **Pengelolaan Token Sesi (`SessionTokenStore.kt`):** menambahkan `AuthSessionToken`, `SessionTokenStore`, dan `InMemorySessionTokenStore` yang diintegrasikan ke `LocalSessionRepository` (token diterbitkan saat `login`/`register` dan dibersihkan saat `logout`/`resetForTest`).
4. **Dependency Injection Ringan (`DeventraServiceLocator.kt`):** menyediakan titik injeksi tunggal (`sessionRepository`, `participantRepository`, `organizerRepository`, `adminRepository`, `tokenStore`, `environmentConfig`) beserta `overrideRepositoriesForTest(...)` dan `resetToDefaults()`.
5. **Pemisahan Konfigurasi Demo vs Produksi (`AppEnvironmentConfig.kt` & `app/build.gradle.kts`):** mengaktifkan `buildConfig = true` dan membatasi fitur `"Akun Uji Demo Akademik"` di `LoginScreen.kt` berdasarkan `AppEnvironmentConfig.allowDemoQuickLogin` (`BuildConfig.DEBUG`), sehingga build rilis produksi tidak mengekspos tombol quick-login demo.

---

## 4. Hasil Build, Lint, dan Seluruh Unit Test

### A. Hasil Build APK & Android Lint
- **Perintah:** `.\gradlew.bat -g "D:\Android\GradleHome" assembleDebug testDebugUnitTest lintDebug --max-workers=1 --console=plain`
- **Status:** `BUILD SUCCESSFUL in 2m 48s`
- **Artefak APK:** `app/build/outputs/apk/debug/app-debug.apk` (`24.621.742` bytes)
- **Android Lint (`lint-results-debug.txt`):** `0 errors, 60 warnings`

### B. Ringkasan Seluruh Unit Test (13 Suite — 86/86 Lulus)

| Suite Pengujian | Jumlah Test | Gagal | Error | Dilewati | Durasi |
| :--- | :---: | :---: | :---: | :---: | :---: |
| `com.deventra.AccountLifecycleStage1Test` | 14 | 0 | 0 | 0 | 0.436s |
| `com.deventra.AdminStage5Test` | 8 | 0 | 0 | 0 | 0.067s |
| `com.deventra.core.auth.RoleAccessManagerTest` | 3 | 0 | 0 | 0 | 0.001s |
| `com.deventra.DataIntegrityStage1Test` | 20 | 0 | 0 | 0 | 0.271s |
| `com.deventra.EventModerationAndIntegrityTest` | 5 | 0 | 0 | 0 | 0.050s |
| `com.deventra.feature.auth.AuthViewModelTest` | 4 | 0 | 0 | 0 | 0.021s |
| `com.deventra.feature.participant.home.BerandaViewModelTest` | 3 | 0 | 0 | 0 | 0.015s |
| `com.deventra.feature.participant.profile.ProfilAndSharedViewModelTest` | 4 | 0 | 0 | 0 | 0.028s |
| `com.deventra.FullRegressionE2ETest` *(Baru)* | 3 | 0 | 0 | 0 | 0.108s |
| `com.deventra.OrganizerStage4Test` | 6 | 0 | 0 | 0 | 0.118s |
| `com.deventra.ParticipantStage3Test` | 8 | 0 | 0 | 0 | 0.063s |
| `com.deventra.QualityAndBackendReadinessTest` *(Baru)* | 4 | 0 | 0 | 0 | 0.022s |
| `com.deventra.TechnicalAuditTest` | 4 | 0 | 0 | 0 | 0.071s |
| **TOTAL** | **86** | **0** | **0** | **0** | — |

---

## 5. Hasil Pengujian Emulator beserta Bukti Screenshot

Pengujian runtime pada Android Emulator API 37 (`Medium_Phone_API_37.0`) **tidak dapat diselesaikan karena keterbatasan commit virtual memory dan RAM fisik host** pada perangkat pengujian saat ini:

- **Spesifikasi Memori Host Terukur:** Total RAM fisik `15,8 GB`, sisa memori bebas saat idle `~4,8–6,4 GB`, dan sisa virtual commit memory sebelum emulator jalan tinggal `3,76 GB` dari `17,8 GB`. Emulator secara internal mencatat peringatan: `Suggested minimum system RAM to run avd 'Medium_Phone_API_37.0' is 16384 MiB (available: 16179 MiB)`.
- **Percobaan 1 (Task `task-1506`, snapshot `default_boot`):** Emulator melampaui batas alokasi proses (`Failed to create process resource`), sehingga `emulator-5554` berstatus `offline` di `adb` dan instalasi APK tertahan (`waiting for device`).
- **Percobaan 2 (Task `task-1528`, cold boot `-no-snapshot-load -no-snapshot-save -memory 2560`):** Guest berhasil boot dalam `41931 ms`, tetapi sesaat setelahnya proses emulator host mengalami crash Out-Of-Memory fatal:
  ```text
  INFO         | Boot completed in 41931 ms
  pc_memory_init: above 4g size: 40000000
  ** (process:20772): ERROR **: 23:52:29.585: C:/buildbot/src/googleplex-android/emu-37-3-release/external/glib/glib/gmem.c:169: failed to allocate 8448 bytes
  ```
- **Bukti Screenshot:** Tidak ada screenshot runtime emulator baru yang diklaim atau dilampirkan karena proses emulator mati OOM sebelum APK terinstal.
- **Alternatif Pengujian yang Dapat Dipertanggungjawabkan:**
  1. Menambahkan `FullRegressionE2ETest` untuk menguji langsung alur end-to-end lintas ViewModel + Repository (login/logout, isolasi data antar-akun, Panitia buat & edit acara -> antrean moderasi Admin -> tolak/setujui -> muncul di katalog Peserta -> pendaftaran & blokir daftar ganda -> check-in QR valid/duplikat/lintas-acara/invalid -> penerbitan sertifikat khusus peserta hadir -> badge notifikasi per penerima -> RBAC 3 peran).
  2. Menambahkan `QualityAndBackendReadinessTest` untuk menguji ekspor CSV RFC 4180, penolakan deadline kedaluwarsa & acara belum dipublikasikan, sinkronisasi kategori aktif Admin ke `BuatAcaraViewModel`, siklus hidup `AuthSessionToken`, serta pemisahan konfigurasi rilis (`AppEnvironmentConfig`).
  3. Menjalankan `:app:lintDebug` penuh dan memperbaiki seluruh error statis hingga `0 errors`.
- **Skrip Siap Pakai untuk Eksekusi Ulang:** Skrip otomatisasi `regression_e2e.ps1` tersedia di direktori scratch sesi untuk dijalankan langsung ketika perangkat fisik Android terhubung via USB Debugging atau pada host dengan RAM/pagefile yang memadai (`FreeVirtGB >= 8 GB`).

---

## 6. Fitur yang Belum Berfungsi / Terbatas pada Simulasi Lokal

1. **Integrasi Backend REST/GraphQL & Persistensi Lokal:** Seluruh repository (`LocalSessionRepository`, `ParticipantEventRepository`, `LocalOrganizerEventRepository`, `LocalAdminRepository`) masih berjalan secara in-memory dan mereset ke data seed awal setiap aplikasi ditutup penuh.
2. **Pemulihan Kata Sandi Nyata (Lupa Password) & Verifikasi Email UII:** Masih berupa validasi domain lokal + umpan balik simulasi tanpa pengiriman email SMTP/OTP dari server.
3. **Upload Dokumen SK Verifikasi Panitia & Poster Acara Eksternal:** Pengajuan verifikasi hanya menyimpan nama file/metadata lokal, belum mengunggah berkas biner PDF/gambar ke object storage; poster kustom Panitia memakai preset drawable lokal.
4. **Verifikasi Runtime Interaksi OS Android pada Perubahan Tahap 2:** Penulisan fisik file CSV ke `MediaStore.Downloads`, pembukaan system Share Sheet pada tombol Bagikan, rendering dialog `DatePicker`/`TimePicker` baru, serta `CameraX` barcode live preview belum diuji langsung di emulator API 37 pada build terakhir karena kegagalan RAM emulator di atas (meskipun kompilasi, tipe API, dan `lintDebug` 0-error sudah terverifikasi).

---

## 7. Risiko yang Masih Tersisa

1. **Risiko Kesenjangan Verifikasi UI Runtime:** Meskipun seluruh logika ViewModel, navigasi parameter, dan API level sudah dikompilasi dan diuji `0 errors` oleh Lint serta `86/86` unit test, perilaku sentuhan, penutupan keyboard, dan Permission/MediaStore di Android 15–17 (API 37) wajib diuji di perangkat fisik / emulator bermemori cukup sebelum rilis atau demo langsung.
2. **Volatilitas State & Token In-Memory:** `InMemorySessionTokenStore` dan seluruh repository belum dipersistensikan menggunakan `EncryptedSharedPreferences` / `DataStore` / `Room`, sehingga proses *app kill* oleh OS akan menghapus sesi dan data transaksi lokal.
3. **Penggunaan `CoroutineScope(Dispatchers.Unconfined)` di ViewModel:** Pola ini menjaga kemudahan unit testing sinkron saat ini, namun ketika beralih ke panggilan I/O jaringan Retrofit (`suspend fun` pada IO dispatcher), ViewModel sebaiknya bermigrasi bertahap ke `viewModelScope` dengan dispatcher yang dapat diinjeksi.
4. **Kepercayaan Sisi Klien untuk Sertifikat & Validasi QR:** Token QR sudah opak (tanpa PII), tetapi validasi presensi saat ini tetap mengandalkan state lokal di perangkat Panitia sehingga sinkronisasi multi-panitia (beberapa petugas pemindai di pintu berbeda) baru akan konsisten sepenuhnya setelah terhubung ke API backend terpusat.
5. **60 Warning Non-Blocking pada Android Lint:** Terdiri atas peringatan versi dependency (`GradleDependency` / `NewerVersionAvailable`), `EmptySuperCall` pada ViewModel, `ModifierParameter` pada 3 composable, dan `IconLocation`/`UnusedResources` aset drawable.

---

## 8. Kesiapan Proyek Menuju Integrasi Backend

Secara arsitektural, Deventra dinilai **SIAP** untuk memulai fase integrasi backend secara bertahap (inkremental per modul) tanpa perlu menulis ulang layar Jetpack Compose:

- **Abstraksi Kontrak Repository Lengkap:** `SessionRepository`, `ParticipantRepository`, `OrganizerEventRepository`, dan `AdminRepository` telah mendefinisikan batas data yang bersih antara layer UI/ViewModel dan sumber data.
- **Injeksi Terpusat Ringan:** `DeventraServiceLocator` memungkinkan penggantian implementasi `Local*Repository` dengan implementasi jaringan (`RemoteSessionRepository`, dll.) atau implementasi hybrid + cache `Room` secara bertahap (dapat dibantu migrasi ke Hilt/Koin bila jumlah modul membesar).
- **Kesiapan Sesi & Keamanan Build:** `SessionTokenStore` + `AuthSessionToken` telah memodelkan lifecycle `accessToken`/`refreshToken` dan masa berlaku token saat login/logout, sementara `AppEnvironmentConfig` + `BuildConfig.DEBUG` memastikan endpoint `staging`/`prod` dan quick-login akun demo terpisah otomatis pada build `release`.
- **Kontrak UI Asinkron:** `UiLoadState` & `AsyncActionState` serta komponen `DeventraStateComponents` sudah tersedia agar setiap pemanggilan API jaringan dapat langsung menampilkan status *loading*, *retryable error*, dan *success* secara seragam.

---

## 9. Daftar File yang Dibuat dan Diubah

*(Status `git status --short`: seluruh perubahan belum di-commit maupun di-push ke GitHub.)*

### File Baru (`??`)
- `app/src/main/java/com/deventra/core/auth/SessionTokenStore.kt`
- `app/src/main/java/com/deventra/core/components/DeventraStateComponents.kt`
- `app/src/main/java/com/deventra/core/config/AppEnvironmentConfig.kt`
- `app/src/main/java/com/deventra/core/di/DeventraServiceLocator.kt`
- `app/src/main/java/com/deventra/core/export/DeventraCsvExporter.kt`
- `app/src/main/java/com/deventra/core/share/DeventraShareHelper.kt`
- `app/src/main/java/com/deventra/core/state/UiLoadState.kt`
- `app/src/main/java/com/deventra/core/time/EventDeadlineValidator.kt`
- `app/src/main/java/com/deventra/data/repository/RepositoryInterfaces.kt`
- `app/src/test/java/com/deventra/EventModerationAndIntegrityTest.kt`
- `app/src/test/java/com/deventra/FullRegressionE2ETest.kt`
- `app/src/test/java/com/deventra/QualityAndBackendReadinessTest.kt`
- `docs/REGRESSION_AND_FINAL_QUALITY_REPORT.md`

### File yang Diubah (`M`)
- `app/build.gradle.kts`
- `app/src/main/java/com/deventra/core/components/DeventraAdminComponents.kt`
- `app/src/main/java/com/deventra/core/components/DeventraBadges.kt`
- `app/src/main/java/com/deventra/core/components/DeventraBottomBar.kt`
- `app/src/main/java/com/deventra/core/components/DeventraButtons.kt`
- `app/src/main/java/com/deventra/core/components/DeventraTextField.kt`
- `app/src/main/java/com/deventra/core/components/DeventraTopBar.kt`
- `app/src/main/java/com/deventra/core/navigation/DeventraNavHost.kt`
- `app/src/main/java/com/deventra/core/pdf/CertificatePdfManager.kt`
- `app/src/main/java/com/deventra/data/model/DeventraModels.kt`
- `app/src/main/java/com/deventra/data/repository/AdminRepository.kt`
- `app/src/main/java/com/deventra/data/repository/LocalSessionRepository.kt`
- `app/src/main/java/com/deventra/data/repository/OrganizerEventRepository.kt`
- `app/src/main/java/com/deventra/data/repository/ParticipantEventRepository.kt`
- `app/src/main/java/com/deventra/feature/admin/analytics/LaporanAnalitikScreen.kt`
- `app/src/main/java/com/deventra/feature/admin/analytics/LaporanAnalitikViewModel.kt`
- `app/src/main/java/com/deventra/feature/admin/review/ModerasiAcaraScreen.kt`
- `app/src/main/java/com/deventra/feature/admin/review/VerifikasiPanitiaScreen.kt`
- `app/src/main/java/com/deventra/feature/admin/users/ManajemenPenggunaScreen.kt`
- `app/src/main/java/com/deventra/feature/auth/LoginScreen.kt`
- `app/src/main/java/com/deventra/feature/organizer/certificates/KelolaSertifikatScreen.kt`
- `app/src/main/java/com/deventra/feature/organizer/checkin/HasilCheckInScreen.kt`
- `app/src/main/java/com/deventra/feature/organizer/events/BuatAcaraScreen.kt`
- `app/src/main/java/com/deventra/feature/organizer/events/BuatAcaraViewModel.kt`
- `app/src/main/java/com/deventra/feature/organizer/participants/DaftarPesertaScreen.kt`
- `app/src/main/java/com/deventra/feature/organizer/participants/DaftarPesertaViewModel.kt`
- `app/src/main/java/com/deventra/feature/organizer/report/LaporanKehadiranScreen.kt`
- `app/src/main/java/com/deventra/feature/organizer/report/LaporanKehadiranViewModel.kt`
- `app/src/main/java/com/deventra/feature/participant/certificates/SertifikatSayaScreen.kt`
- `app/src/main/java/com/deventra/feature/participant/detail/DetailAcaraScreen.kt`
- `app/src/main/java/com/deventra/feature/participant/detail/DetailAcaraViewModel.kt`
- `app/src/main/java/com/deventra/feature/participant/home/BerandaViewModel.kt`
- `app/src/main/java/com/deventra/feature/participant/tickets/DetailTiketDigitalScreen.kt`
- `app/src/main/res/xml/file_paths.xml`
- `app/src/test/java/com/deventra/OrganizerStage4Test.kt`
