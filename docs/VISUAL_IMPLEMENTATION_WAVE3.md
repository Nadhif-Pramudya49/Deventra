# Laporan Implementasi Visual — Wave 3 (Identitas Pembuka & Autentikasi)

Tanggal: 14 Desember 2026  
Cakupan: 4 layar autentikasi (`SplashScreen`, `LoginScreen`, `RegisterScreen`, `LupaPasswordScreen`), penggantian logo Splash & Android 12+ System Splash, header Deep Navy bersama, penyelarasan ikon Rounded pada `DeventraTextField`, serta pengaturan ikon status bar & system navigation bar.

---

## 1. Ringkasan Perubahan

Wave 3 menyelaraskan seluruh alur pembuka dan autentikasi ke identitas **Institutional Premium Navy & Gold** (`NavyDeep #0B2752`, `NavyDark #071C3E`, `GoldMuted #E3BE76`, `GoldCream #F6E3B4`, `Background #F7F8FA`, `SurfaceContainerLowest #FFFFFF`, tipografi `Plus Jakarta Sans`) tanpa mengubah logika autentikasi, validasi form, maupun *Role-Based Access Control (RBAC)*.

### Daftar File Baru & Diubah

| Jenis | File | Ringkasan Perubahan |
|---|---|---|
| Baru | `app/src/main/java/com/deventra/feature/auth/AuthNavyHeader.kt` | Komponen header Deep Navy bersama (`AuthNavyBrandHeader`) bergradien `NavyDeep -> NavyDark` dengan sudut bawah membulat `28.dp`, tekstur halus `R.drawable.bg_campus_uii_header`, `DeventraBrandHeaderLogo(..., onDarkSurface = true)` + subjudul `Universitas Islam Indonesia`, aksen garis `GoldMuted`, dan tombol kembali `Icons.AutoMirrored.Rounded.ArrowBack` (`48.dp` touch target) bila `showBackButton = true`. |
| Baru | `app/src/main/res/values-v31/themes.xml` | Konfigurasi Android 12+ system splash screen pada `Theme.Deventra`: `android:windowSplashScreenBackground = @color/navy_deep`, `android:windowSplashScreenAnimatedIcon = @drawable/ic_deventra_mark_dark`, `android:windowSplashScreenIconBackgroundColor = @color/navy_deep`. |
| Diubah | `app/src/main/res/values/colors.xml` | Menambahkan token `<color name="navy_deep">#FF0B2752</color>` tanpa menghapus warna existing. |
| Diubah | `app/src/main/java/com/deventra/core/components/DeventraTopBar.kt` | Memperluas `DeventraStatusBarIconEffect(lightIcons, lightNavigationIcons = null)` secara *backward-compatible* agar layar dapat mengontrol ikon *system navigation bar* sekaligus ikon *status bar*. |
| Diubah | `app/src/main/java/com/deventra/core/components/DeventraTextField.kt` | Mengganti seluruh ikon internal `Outlined` (`Close`, `Search`, `Visibility`, `VisibilityOff`) ke `Icons.Rounded.*` dan memperbarui warna fokus/kursor ke `DeventraColors.NavyDeep`. |
| Diubah | `app/src/main/java/com/deventra/feature/auth/SplashScreen.kt` | Mengganti logo Splash menjadi logo resmi Deventra (`R.drawable.ic_launcher_foreground`, ukuran `144.dp`) di atas latar Deep Navy penuh (`NavyDeep -> NavyDark`) dengan latar kampus halus, wordmark `"DEVENTRA"`, garis `GoldMuted`, tagline `"Discover. Participate. Organize."` (`GoldCream`), 3 titik animasi, footer `"Universitas Islam Indonesia"`, serta `DeventraStatusBarIconEffect(lightIcons = true, lightNavigationIcons = true)`. |
| Diubah | `app/src/main/java/com/deventra/feature/auth/LoginScreen.kt` | Menggunakan `AuthNavyBrandHeader`, membungkus form login dalam kartu surface putih (`SurfaceContainerLowest`), mengganti seluruh ikon ke `Icons.Rounded.*` (`Mail`, `Lock`, `WarningAmber`), memperbesar touch target interaksi ke `heightIn(min = 48.dp)`, menambahkan `imePadding()`, mempertahankan `allowDemoQuickLogin` & dialog akun uji RBAC, serta `DeventraStatusBarIconEffect(lightIcons = true, lightNavigationIcons = false)`. |
| Diubah | `app/src/main/java/com/deventra/feature/auth/RegisterScreen.kt` | Menggunakan `AuthNavyBrandHeader` dengan tombol kembali ke Login, membungkus 5 field pendaftaran + CTA utama dalam kartu surface putih (`SurfaceContainerLowest`), mengganti seluruh ikon ke `Icons.Rounded.*` (`Person`, `Badge`, `Mail`, `Lock`, `WarningAmber`), menambahkan `imePadding()`, serta `DeventraStatusBarIconEffect(lightIcons = true, lightNavigationIcons = false)`. |
| Diubah | `app/src/main/java/com/deventra/feature/auth/LupaPasswordScreen.kt` | Menggunakan `AuthNavyBrandHeader` dengan tombol kembali agar konsisten dengan Login dan Register, membungkus form pemulihan dalam kartu surface putih berikon `Icons.Rounded.LockReset` di atas `GoldCream`, memperbarui kartu umpan balik `submittedEmail` (`Icons.Rounded.MarkEmailRead` + `PrimaryFixed`) dan tautan kembali (`Icons.AutoMirrored.Rounded.ArrowBack`, `heightIn(min = 48.dp)`), serta `DeventraStatusBarIconEffect(lightIcons = true, lightNavigationIcons = false)`. |

---

## 2. Verifikasi Navigasi & Ketentuan Teknis

- **Alur `Splash → Login → Register → Lupa Password`** diverifikasi pada `app/src/main/java/com/deventra/core/navigation/DeventraNavHost.kt` (baris 254–321):
  - `DeventraRoute.Splash`: setelah `1400ms` memeriksa `LocalSessionRepository.currentUser.value`; jika belum login mengarah ke `DeventraRoute.Login` dengan `popUpTo(Splash) { inclusive = true }`.
  - `DeventraRoute.Login`: `onForgotPasswordClick` mereset feedback dan menavigasi ke `DeventraRoute.LupaPassword`; `onRegisterClick` menavigasi ke `DeventraRoute.Register`; `onLoginClick` menjalankan `authViewModel.submitLogin` dan memetakan landing screen lewat `RoleAccessManager.defaultLandingRole`.
  - `DeventraRoute.Register`: `onBackToLoginClick` memanggil `navController.popBackStack()`; `onRegisterClick` memanggil `authViewModel.submitRegister` dan menuju `navigateToLanding(landingRole)`.
  - `DeventraRoute.LupaPassword`: `onBackToLoginClick` memanggil `navController.popBackStack()`; `onSubmitClick` memanggil `authViewModel.submitForgotPassword`.
- **Integritas Logika & Regresi:** Tidak ada perubahan pada `AuthViewModel.kt`, `RoleAccessManager.kt`, `LocalSessionRepository.kt`, Beranda, Jelajahi, seluruh layar Wave 1, maupun seluruh layar Wave 2. Tidak ditemukan lagi `Icons.Outlined` di paket `feature/auth` maupun `DeventraTextField.kt`.

---

## 3. Hasil Build, Unit Test, & Android Lint (Sekuensial)

Semua tugas dijalankan terpisah satu per satu dengan `GRADLE_USER_HOME=D:\Android\GradleHome`, `TEMP/TMP=D:\Android\Temp`, `'-Dorg.gradle.jvmargs=-Xmx1536m'`, `'-Dkotlin.daemon.jvm.options=-Xmx768m'`, dan `--max-workers=1 --console=plain`:

1. **`assembleDebug`:**
   - Status: **BUILD SUCCESSFUL** (`2m 4s`, exit code `0`).
   - Output APK terbaru untuk pengujian perangkat fisik: `app/build/outputs/apk/debug/app-debug.apk` (**26.336.612 bytes**, timestamp `14/12/2026 10.14.15`).
2. **`testDebugUnitTest`:**
   - Status: **BUILD SUCCESSFUL** (`41s`, exit code `0`).
   - Ringkasan seluruh XML di `app/build/test-results/testDebugUnitTest/*.xml`: **14 test suite, 89 unit test, 0 failures, 0 errors, 0 skipped**:
     - `AccountLifecycleStage1Test` (14), `AdminStage5Test` (8), `RoleAccessManagerTest` (3), `DataIntegrityStage1Test` (20), `EventModerationAndIntegrityTest` (5), `AuthViewModelTest` (4), `BerandaViewModelTest` (4), `ProfilAndSharedViewModelTest` (4), `FullRegressionE2ETest` (3), `OrganizerStage4Test` (6), `ParticipantStage3Test` (8), `QualityAndBackendReadinessTest` (4), `TechnicalAuditTest` (4), `Wave1NavigationConsistencyTest` (2).
3. **`lintDebug`:**
   - Status: **BUILD SUCCESSFUL** (`3m 1s`, exit code `0`), diikuti `--stop` (`1 Daemon stopped`).
   - Ringkasan `app/build/reports/lint-results-debug.html`: **0 errors, 61 warnings** (sama dengan baseline Wave 1–2; nol error dan nol warning baru dari Wave 3 maupun `values-v31/themes.xml`).

---

## 4. Kondisi RAM, Perangkat / Emulator, & Keterbatasan Verifikasi

- **Kapasitas Memori Host Aktual:**
  - Awal sesi verifikasi (setelah Android Studio & emulator ditutup): `FreePhysGB = 7,0 GB`, `FreeVirtGB = 3,78 GB` dari `17,8 GB`.
  - Setelah `lintDebug` & `--stop`: `FreePhysGB = 5,83 GB`, `FreeVirtGB = 3,22 GB` dari `17,8 GB`.
- **Perangkat (`adb devices`):** Tidak ada perangkat Android fisik maupun emulator yang terpasang.
- **Keputusan Emulator & Pengujian Visual:** Karena `FreeVirtGB` berada di kisaran `3,22–3,78 GB` sedangkan AVD `Medium_Phone_API_37.0` membutuhkan 4096 MiB dan berisiko memicu *out-of-memory* kembali, emulator tidak dijalankan secara paksa. Oleh karena itu **screenshot dan pengujian rendering langsung di perangkat belum dapat diambil pada tahap ini** — APK siap diuji pada perangkat Android fisik melalui `app/build/outputs/apk/debug/app-debug.apk`.

---

## 5. Kesiapan Menuju Wave 4

- Tidak ada `git commit` maupun `git push` yang dilakukan.
- Siap melanjutkan ke **Wave 4 — Pengaturan, Notifikasi, & Fitur Pendukung Lainnya** (`EditProfilScreen`, `PengajuanVerifikasiPanitiaScreen`, `PusatNotifikasiScreen`, `PengaturanNotifikasiScreen`, `PengaturanPrivasiScreen`, `BantuanDukunganScreen`, `PemindaiQrScreen`, `HasilCheckInScreen`, `DetailVerifikasiPanitiaScreen`, `DetailReviewAcaraScreen`, `KategoriAcaraScreen`) setelah mendapat persetujuan Anda.
