# Deventra

> **Discover. Participate. Organize.**  
> Ekosistem Kegiatan Kampus Terpadu Berbasis Android untuk Universitas Islam Indonesia (UII).

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Repository-17365D)
![Tests](https://img.shields.io/badge/Unit%20Tests-40%2F40%20Passing-27845A)

---

## Deskripsi Project

**Deventra** adalah aplikasi mobile Android native berbasis **Kotlin** dan **Jetpack Compose** yang dirancang sebagai pusat ekosistem kegiatan akademik, organisasi, dan kemahasiswaan di lingkungan **Universitas Islam Indonesia (UII)**.

Deventra menyatukan seluruh siklus hidup kegiatan kampus—mulai dari penemuan acara, pendaftaran bervalidasi kuota, tiket digital QR Code, presensi kehadiran berbasis kamera, penerbitan e-sertifikat PDF, hingga verifikasi panitia dan moderasi acara oleh administrator—ke dalam **satu aplikasi Android** dengan sistem **Role-Based Access Control (RBAC)** untuk tiga peran utama: **Peserta**, **Panitia**, dan **Admin**.

---

## Masalah yang Diangkat

Pengelolaan dan partisipasi kegiatan kampus secara konvensional masih menghadapi berbagai kendala operasional yang berdampak pada mahasiswa, organisasi kemahasiswaan, maupun pihak kampus:

1. **Fragmentasi Informasi Kegiatan Kampus**  
   Poster dan pengumuman seminar, workshop, kompetisi, maupun talkshow tersebar di banyak kanal terpisah (grup pesan, media sosial, papan pengumuman), sehingga mahasiswa sering melewatkan kegiatan relevan atau informasi batas pendaftaran.
2. **Pendaftaran Manual yang Rentan Duplikasi & Kelebihan Kuota**  
   Penggunaan formulir terpisah menyulitkan validasi otomatis terhadap kuota kursi, pencegahan pendaftaran ganda, serta pelacakan status pendaftaran mahasiswa.
3. **Antrean Presensi & Rekap Kehadiran yang Lambat**  
   Pencatatan kehadiran berbasis kertas atau input manual di lokasi acara menimbulkan antrean panjang, rawan kesalahan data, dan menyulitkan evaluasi tingkat kehadiran.
4. **Distribusi E-Sertifikat yang Tidak Terintegrasi**  
   Mahasiswa kerap menunggu lama untuk memperoleh sertifikat kegiatan dan pencatatan SKP karena proses verifikasi kehadiran dan pembuatan file sertifikat masih terpisah.
5. **Minimnya Tata Kelola, Verifikasi Penyelenggara & Moderasi Terpusat**  
   Tanpa mekanisme verifikasi resmi panitia dan moderasi konten kegiatan, pihak direktorat kemahasiswaan kesulitan menjaga kredibilitas penyelenggara, mengaudit aktivitas platform, dan memantau statistik partisipasi kampus.

---

## Solusi & Fitur Utama

### 1. Mode Peserta (Default Setelah Masuk)
- **Beranda & Jelajahi Acara:** Katalog acara unggulan, pencarian instan, serta filter kategori (`Seminar`, `Workshop`, `Kompetisi`, `Talkshow`, `Festival`), tanggal, dan lokasi kampus UII.
- **Detail Acara & Pendaftaran Bervalidasi:** Informasi jadwal, lokasi, penyelenggara terverifikasi, sisa kuota, pencegahan pendaftaran ganda, dan penerbitan tiket instan.
- **Tiket Digital & QR Code Standar (ZXing):** QR Code ISO/IEC 18004 dengan token verifikasi opak (`dvtr://v1/t/<hash>`) tanpa mengekspos data pribadi (PII) di dalam kode QR.
- **Riwayat Aktivitas & E-Sertifikat PDF:** Riwayat kehadiran lengkap serta pratinjau dan unduh sertifikat PDF valid menggunakan Android `PdfDocument` dan `MediaStore`.
- **Pengajuan Verifikasi Panitia & Pengaturan Akun:** Formulir pengajuan izin Mode Panitia, edit profil, pusat notifikasi, pengaturan notifikasi & privasi, serta bantuan/dukungan.

### 2. Mode Panitia (Khusus Akun Terverifikasi)
- **Ringkasan Panitia & Manajemen Acara:** Statistik acara aktif, peserta terdaftar, tingkat kehadiran, pembuatan/pengeditan acara, serta penyimpanan draf.
- **Daftar Peserta & Pencarian:** Pemantauan status pendaftaran dan kehadiran peserta per acara.
- **Pemindai QR Presensi (CameraX + ZXing):** Validasi tiket secara real-time melalui kamera maupun input manual, menolak tiket tidak valid/acara lain/dibatalkan, dan mencegah check-in ganda.
- **Laporan Kehadiran & Kelola Sertifikat:** Rekap hadir/belum hadir, persentase kehadiran, aturan kelayakan sertifikat berbasis kehadiran, penerbitan nomor sertifikat unik, dan ekspor PDF.
- **Selesaikan Acara & Masa Kepanitiaan:** Mulai hari acara, panitia menandai acara *Selesai* sehingga pendaftaran dan presensi ditutup. Bila itu acara aktif terakhirnya, masa kepanitiaan berakhir: akun otomatis kembali menjadi Peserta (tercatat di log Admin dan dikabarkan lewat notifikasi), lalu dapat mengajukan verifikasi panitia lagi kapan saja.

### 3. Mode Admin (Khusus Hak Administrator)
- **Ringkasan Admin:** KPI total pengguna, panitia terverifikasi, acara dipublikasikan, total pendaftaran, antrean tugas prioritas, dan aktivitas platform terbaru.
- **Verifikasi Panitia:** Peninjauan berkas SK organisasi/surat tugas, persetujuan yang langsung mengaktifkan izin Mode Panitia pada akun pemohon, atau penolakan dengan alasan wajib.
- **Moderasi Acara & Data Acara Mobile:** Persetujuan publikasi acara (langsung tersinkron ke katalog Peserta & Panitia), penolakan dengan catatan revisi, serta manajemen data acara berformat kartu vertikal mobile.
- **Manajemen Pengguna & Kategori Acara:** Pencarian pengguna (nama/NIM/email), pengelolaan status aktif/nonaktif & izin panitia, serta CRUD kategori acara.
- **Laporan, Analitik & Log Audit:** Grafik tren publikasi & pendaftaran, kategori terpopuler, serta log audit lengkap dengan waktu dan identitas administrator pelaku.

---

## Contoh Hasil Render Aplikasi

Seluruh tangkapan layar di bawah ini merupakan **hasil render aktual aplikasi Android Deventra** pada emulator Android API 37 (`1080 × 2400`).

### Autentikasi & Identitas Merek

| Splash Screen | Halaman Masuk (Login) |
| :---: | :---: |
| <img src="docs/renders/auth_splash.png" width="220" alt="Splash Screen Deventra" /> | <img src="docs/renders/auth_login.png" width="220" alt="Login Deventra" /> |

### Mode Peserta

| Beranda Peserta | Jelajahi Acara | Detail Acara |
| :---: | :---: | :---: |
| <img src="docs/renders/peserta_beranda.png" width="220" alt="Beranda Peserta" /> | <img src="docs/renders/peserta_jelajahi.png" width="220" alt="Jelajahi Acara" /> | <img src="docs/renders/peserta_detail_acara.png" width="220" alt="Detail Acara" /> |

| Tiket Digital QR | Sertifikat Saya | Profil & Gerbang Mode Panitia |
| :---: | :---: | :---: |
| <img src="docs/renders/peserta_tiket_qr.png" width="220" alt="Tiket Digital QR" /> | <img src="docs/renders/peserta_sertifikat.png" width="220" alt="Sertifikat Saya" /> | <img src="docs/renders/peserta_profil.png" width="220" alt="Profil Peserta" /> |

### Mode Panitia

| Ringkasan Panitia | Acara Saya | Pemindai QR Presensi | Laporan Kehadiran |
| :---: | :---: | :---: | :---: |
| <img src="docs/renders/panitia_dashboard.png" width="200" alt="Ringkasan Panitia" /> | <img src="docs/renders/panitia_acara_saya.png" width="200" alt="Acara Saya" /> | <img src="docs/renders/panitia_qr_scanner.png" width="200" alt="Pemindai QR" /> | <img src="docs/renders/panitia_laporan_kehadiran.png" width="200" alt="Laporan Kehadiran" /> |

### Mode Admin

| Ringkasan Admin | Verifikasi Panitia | Moderasi Acara |
| :---: | :---: | :---: |
| <img src="docs/renders/admin_dashboard.png" width="220" alt="Ringkasan Admin" /> | <img src="docs/renders/admin_verifikasi_panitia.png" width="220" alt="Verifikasi Panitia" /> | <img src="docs/renders/admin_moderasi_acara.png" width="220" alt="Moderasi Acara" /> |

| Manajemen Data Acara | Manajemen Pengguna | Laporan, Analitik & Audit |
| :---: | :---: | :---: |
| <img src="docs/renders/admin_data_acara.png" width="220" alt="Data Acara Mobile" /> | <img src="docs/renders/admin_manajemen_pengguna.png" width="220" alt="Manajemen Pengguna" /> | <img src="docs/renders/admin_laporan_analitik.png" width="220" alt="Laporan dan Analitik" /> |

---

## Identitas Visual & Design System

Deventra menerapkan gaya visual **Institutional Premium** (Light Mode ketat):

| Elemen | Spesifikasi |
| :--- | :--- |
| **Warna Utama** | Deep Navy `#17365D` / Primary `#002043` |
| **Warna Aksen** | Muted Gold `#C5A46D` / `#BA9A64` |
| **Netral & Permukaan** | Background `#F8F9FB`, Surface `#FFFFFF`, Outline `#C4C6CF` |
| **Semantik** | Success `#27845A`, Warning `#B7791F`, Error `#BA1A1A`, Info `#3478B8` |
| **Tipografi** | **Plus Jakarta Sans** (Regular, Medium, SemiBold, Bold, ExtraBold) |
| **Grid & Komponen** | Grid 4dp, tombol & input 48dp, navigasi bawah 4 tab konsisten per peran |

---

## Arsitektur & Tech Stack

- **Bahasa & UI:** Kotlin, Jetpack Compose, Material 3
- **Arsitektur:** MVVM (`ViewModel` + `StateFlow`) dan Repository Pattern (terabstraksi siap integrasi backend)
- **Navigasi & RBAC:** Navigation Compose (`DeventraNavHost`, `RoleAccessManager`, `OrganizerRbacGuard`, `AdminRbacGuard`)
- **Media & Gambar:** Coil Compose (URL poster + fallback aset lokal)
- **QR Code & Kamera:** ZXing Core `3.5.3` (generator & decoder standar) + AndroidX CameraX `1.4.2`
- **Ekspor PDF:** Android `PdfDocument`, `MediaStore.Downloads`, `FileProvider`, dan `PdfRenderer`
- **Backend online (opsional):** Supabase (Auth + Postgres) lewat `supabase-kt` 3.2.6; tanpa kunci Supabase aplikasi berjalan di mode lokal

---

## Struktur Proyek

```text
app/src/main/java/com/deventra/
├── core/
│   ├── auth/           # RoleAccessManager & akun demo RBAC
│   ├── components/     # Komponen reusable (TopBar, BottomBar, Cards, Badges, QR, PDF Dialog)
│   ├── designsystem/   # Color, Typography (Plus Jakarta Sans), Shape, Spacing, Theme
│   ├── navigation/     # DeventraRoute & DeventraNavHost (RBAC-guarded)
│   ├── pdf/            # CertificatePdfManager (generate & simpan PDF sertifikat)
│   └── qr/             # QrCameraFrameDecoder (CameraX + ZXing)
├── data/
│   ├── model/          # Model domain lintas peran & data demo kampus UII
│   ├── remote/         # Sinkronisasi Supabase (SyncEngine, OnlineSession, Reset Data Demo)
│   └── repository/     # Session, Participant, Organizer, dan Admin Repository
└── feature/
    ├── auth/           # Splash, Login, Register, Lupa Password
    ├── participant/    # Beranda, Jelajahi, Detail, Pendaftaran, Tiket QR, Riwayat, Sertifikat, Profil
    ├── organizer/      # Ringkasan, Acara Saya, Buat/Edit, Peserta, Pemindai QR, Laporan, Sertifikat
    ├── admin/          # Ringkasan, Verifikasi Panitia, Moderasi, Data Acara, Pengguna, Kategori, Analitik/Audit
    └── shared/         # Pusat Notifikasi, Pengaturan Notifikasi, Privasi, Bantuan & Dukungan
```

---

## Cara Menjalankan Proyek

1. **Prasyarat:** Android Studio (JDK 17/21), Android SDK API 37, minSdk 24.
2. **Clone repositori:**
   ```bash
   git clone https://github.com/Nadhif-Pramudya49/Deventra.git
   cd Deventra
   ```
3. **Build APK & jalankan unit test:**
   ```bash
   ./gradlew assembleDebug testDebugUnitTest
   ```
   *(Di Windows PowerShell: `.\gradlew.bat assembleDebug testDebugUnitTest`)*
4. **Jalankan di Emulator atau Perangkat Android:** Buka proyek di Android Studio lalu tekan **Run (`app`)**.

### Akun Demo Pengujian (RBAC)

Untuk kebutuhan demonstrasi akademik, tekan tombol **Peserta**, **Panitia**, atau **Admin** di bagian **Coba akun demo** pada halaman **Masuk**, atau isi manual email dan kata sandi berikut:

| Peran | Email UII | Kata Sandi | Akses |
| :--- | :--- | :--- | :--- |
| **Peserta** | `21523001@students.uii.ac.id` | `deventra123` | Mode Peserta (default) |
| **Panitia Terverifikasi** | `panitia.fti@students.uii.ac.id` | `panitia123` | Mode Peserta & Mode Panitia |
| **Admin** | `admin@uii.ac.id` | `admin123` | Panel Administrator |

---

## Menyiapkan Supabase (Tim)

Tanpa langkah ini aplikasi tetap berjalan di **mode lokal** (data hanya di memori HP, hilang saat aplikasi ditutup). Dengan Supabase, semua perubahan tersimpan online sehingga bisa dilihat dari akun lain, termasuk saat logout lalu masuk dengan akun lain di HP yang sama.

1. **Buat proyek:** daftar di [supabase.com](https://supabase.com), buat proyek baru dengan region **Southeast Asia (Singapore)**.
2. **Buat tabel & akun demo:** buka **SQL Editor → New query**, tempel seluruh isi [`supabase/schema.sql`](supabase/schema.sql), lalu **Run**. File ini aman dijalankan ulang dan membuat ke-14 tabel, aturan akses (RLS), fungsi Reset Data Demo, serta akun demo pada tabel di atas.
3. **Matikan konfirmasi email:** **Authentication → Sign In / Providers → Email**, matikan **Confirm email** agar akun yang didaftarkan saat demo bisa langsung masuk.
4. **Salin kunci ke `local.properties`** (file ini tidak di-commit). Ambil dari **Project Settings → API**:
   ```properties
   SUPABASE_URL=https://xxxxxxxx.supabase.co
   SUPABASE_ANON_KEY=kunci-anon-atau-publishable
   ```
   > ⚠️ Pakai hanya kunci **anon / publishable**. Jangan pernah memakai kunci **service_role / secret** di aplikasi.
5. **Build ulang** aplikasi. Saat login pertama, data awal demo diunggah otomatis ke Supabase.

**Saat demo:**
- Proyek Supabase gratis tertidur setelah lama tidak dipakai: buka dashboard proyek beberapa menit sebelum demo untuk membangunkannya.
- H-1 demo, masuk sebagai **Admin → Profil → Reset Data Demo** agar data kembali ke kondisi awal (akun yang didaftarkan saat latihan ikut dihapus; akun demo tetap ada).
- Bila server tidak terjangkau, halaman Masuk menampilkan **Mode lokal** dengan tombol **Coba lagi**. Saat online, pil kecil di atas layar menunjukkan status *Menyimpan… / Tersimpan / Offline — akan dikirim ulang*.

---

## Status Pengujian

- **Unit Test:** `215/215` lulus (`0 failed`, `0 skipped`) mencakup `RoleAccessManagerTest`, `AuthViewModelTest`, `BerandaViewModelTest`, `ProfilAndSharedViewModelTest`, `ParticipantStage3Test`, `TechnicalAuditTest`, `OrganizerStage4Test`, `AdminStage5Test`, serta sinkronisasi Supabase (`SyncEngineTest`, `OnlineSessionTest`, `SchemaContractTest`, `DemoDataResetTest`) dan pemakaian beberapa HP sekaligus (`MultiDeviceIdsTest`, `CheckInRefreshTest`), serta penyelesaian acara (`EventCompletionTest`).
- **Verifikasi Emulator:** Diuji pada Android Emulator API 37 (`Medium_Phone_API_37.0`) meliputi alur Peserta, Panitia, Admin, validasi QR Code, ekspor PDF sertifikat, serta sinkronisasi data lintas peran.

---

> Catatan: Repository lokal tetap menjadi sumber data aplikasi; bila Supabase dikonfigurasi, setiap perubahan disinkronkan ke Supabase dan dimuat ulang saat login.
