# Laporan Audit Komprehensif Aplikasi Deventra

**Tanggal audit:** 12 Desember 2026
**Cakupan:** UI/UX, konsistensi design system, fungsionalitas lintas peran, navigasi, aksesibilitas, kualitas kode, stabilitas teknis, dan kesiapan keamanan.
**Basis kode:** `app/src/main` (102 file Kotlin, ±25.900 baris), `docs/DESIGN.md`, `docs/IMPLEMENTATION_PLAN.md`, 31 referensi Google Stitch di `docs/stitch-reference/`.
**Status kode:** Tidak ada file kode yang diubah selama audit.

---

## Legenda Tingkat Bukti

Setiap temuan diberi label sumber bukti:

| Label | Arti |
|---|---|
| **[KODE]** | Terverifikasi dengan membaca source code (fungsi, baris, alur data) |
| **[TEST]** | Terverifikasi melalui unit test yang dijalankan |
| **[VISUAL-REF]** | Dibandingkan dengan screenshot referensi Google Stitch |
| **[BELUM]** | Belum dapat diverifikasi secara runtime (emulator tidak berhasil berjalan) |

> **Keterbatasan utama:** Emulator `Medium_Phone_API_37.0` dijalankan namun **tidak berhasil boot dalam ±20 menit** (status `adb: offline`). RAM bebas hanya ±2,3 GB, dan di root proyek terdapat 4 log crash JVM (`hs_err_pid*.log`) bertipe *Out of Memory*. Karena itu **tidak ada screenshot aktual aplikasi** dalam audit ini. Penilaian visual didasarkan pada pembacaan kode komposabel dan perbandingan dengan referensi Stitch, **bukan** tampilan runtime. Kamera fisik dan perangkat Android juga tidak tersedia.

---

## 1. Executive Summary

**Kesimpulan umum:** Deventra adalah prototipe akademik yang **di atas rata-rata dari sisi struktur dan disiplin design system**, tetapi **belum layak disebut aplikasi yang matang**. Kelemahannya terutama ada pada **integritas data antarpengguna, keterhubungan alur lintas peran, dan aksesibilitas**, bukan pada tampilan permukaan.

| Pertanyaan | Jawaban singkat |
|---|---|
| Apakah sudah terlihat profesional? | **Cukup profesional** di tingkat kode tampilan: token warna/tipografi dipakai secara disiplin dan struktur layar mengikuti Stitch. Belum dapat dikonfirmasi pada layar nyata. |
| Apakah desain sudah konsisten? | **Sebagian.** Warna dan tipografi konsisten; radius, spacing (±44% literal dp tidak kelipatan 4), ukuran touch target, dan perilaku tombol belum konsisten. |
| Apakah identitas *Institutional Premium* terasa? | **Ya, pada level konsep** (Deep Navy dominan, gold sebagai aksen kecil, kartu ber-border 1dp). Ada beberapa elemen yang menurunkan kesan premium (tombol Keluar merah penuh, satu foto avatar untuk semua akun, form Buat Acara yang lebih sederhana dari Stitch). |
| Apakah nyaman digunakan? | **Cukup** untuk demo terpandu. Ada masalah usability nyata: tombol *Next* keyboard tidak memindahkan fokus, form tanggal berupa teks bebas, back stack tab bawah yang menumpuk, dan umpan balik palsu (tombol Bagikan/Ekspor). |
| Apakah seluruh fungsi utama bekerja? | **Tidak seluruhnya.** Pendaftaran, tiket QR, check-in, penerbitan sertifikat, dan PDF bekerja. Namun **Sertifikat Saya dan Riwayat tidak difilter per pengguna**, **alur moderasi Admin tidak pernah menerima acara buatan Panitia**, dan **Riwayat Aktivitas tidak pernah diperbarui**. |
| Kelemahan terbesar? | (1) Kebocoran data sertifikat/riwayat antarakun, (2) alur Panitia → Admin → Peserta yang tidak tersambung, (3) seluruh keamanan dan state bersifat sisi-klien dan di memori. |
| Layak lanjut ke integrasi backend? | **Ya, dengan syarat.** Arsitektur repository sudah memberi titik sambung yang wajar, tetapi item **P0** pada Bagian 9 harus diselesaikan dulu agar backend tidak mewarisi model data yang salah (tidak ada `participantId` pada sertifikat/riwayat, status moderasi yang tidak dipakai, tidak ada model Loading/Error). |

---

## 2. Product Quality Scorecard

| # | Kategori | Skor | Alasan konkret |
|---|---|---|---|
| 1 | Visual Design | **7** | Komposisi layar mengikuti Stitch dengan setia (Beranda, Detail Acara navy, Pemindai QR berbingkai gold). Dikurangi karena belum terverifikasi runtime, form Buat Acara jauh lebih sederhana dari referensi, dan avatar yang sama untuk semua akun. |
| 2 | Konsistensi Design System | **6** | Hanya 1 file memakai `Color(0x…)` langsung dan tidak ada `fontSize` hardcoded di luar tema. Namun token tidak sama dengan spesifikasi resmi di brief, radius tombol primer/sekunder berbeda, dan ±270 dari 617 literal `dp` tidak mengikuti grid 4. |
| 3 | Typography | **8** | Plus Jakarta Sans dibundel (5 bobot), skala Display–Caption tepat sesuai spesifikasi termasuk line-height. Dikurangi karena tidak ada dukungan *font scaling* pada input bertinggi tetap 48dp. |
| 4 | Color Harmony | **7** | Deep Navy menjadi identitas utama dan gold dipakai hemat (23 pemakaian). Dikurangi karena teks gold `#BA9A64` di atas putih hanya 2,66:1, dan nilai netral/semantik berbeda dari spesifikasi resmi. |
| 5 | Button & Component Quality | **6** | Komponen dasar reusable tersedia dan tinggi 48dp. Kekurangan: tidak ada state *loading*, radius tidak seragam, chip setinggi ±32dp, toggle sandi 28dp, tiga implementasi bottom bar yang terduplikasi. |
| 6 | Iconography | **7** | Satu keluarga ikon (Material Outlined, Filled untuk tab aktif), sesuai DESIGN.md. Ukuran ikon bervariasi (14/18/20/22/44dp) tanpa skala resmi; 103 ikon `contentDescription = null` termasuk beberapa yang bermakna. |
| 7 | Layout & Spacing | **6** | Margin layar 20dp dan pola kartu konsisten. Banyak nilai di luar grid (10dp ×74, 6dp ×55, 14dp ×31, 18dp ×22, 15dp ×16). |
| 8 | User Experience | **6** | Empty state ada di 18 titik, konfirmasi logout/batal tiket tersedia. Kekurangan: umpan balik palsu, tidak ada konfirmasi aksi Admin yang berdampak besar, input tanggal teks bebas, tombol *Next* keyboard tidak bekerja. |
| 9 | Navigation | **6** | Seluruh rute Panitia/Admin dijaga guard RBAC yang reaktif. Kekurangan: back stack tab bawah menumpuk, NavHost 1.293 baris, pola back tidak seragam antarmode. |
| 10 | Functional Completeness | **6** | Alur inti Peserta dan check-in berfungsi dan teruji. Gagal pada isolasi data per pengguna, alur moderasi, sinkronisasi riwayat, dan beberapa fitur hanya simulasi. |
| 11 | Accessibility | **4** | Label input tidak terhubung secara semantik, error tidak diumumkan, chip dan tab tanpa `Role`/status *selected*, target sentuh < 48dp, kontras gold gagal AA, input tinggi tetap. |
| 12 | Code Quality | **6** | Pemisahan UI–ViewModel–Repository jelas dan ada interface repository. Kekurangan: 24 ViewModel diinstansiasi di root NavHost, `CoroutineScope(Dispatchers.Unconfined)` buatan sendiri di setiap VM, 13 fallback ke akun demo, 0 `stringResource`. |
| 13 | Technical Stability | **6** | Build sukses, 40/40 unit test lulus. Risiko: semua state hilang saat proses mati, `remember` tanpa `rememberSaveable`, riwayat OOM pada mesin build, release build tanpa R8. |
| 14 | Security Readiness | **3** | Wajar untuk demo lokal, tetapi: kata sandi plaintext tertanam di source, pemilih akun demo di layar Login, otorisasi hanya di klien, token QR deterministik dengan salt yang tertanam, kata sandi tetap terisi setelah logout. |
| 15 | **Overall Product Quality** | **6** | Prototipe yang rapi dan terstruktur, layak dipresentasikan sebagai MVP akademik dengan catatan. Belum siap produksi. |

---

## 3. Audit Per Peran

### 3.1 Peserta

**Visual [KODE][VISUAL-REF]:** Beranda, Jelajahi, Detail Acara (top bar navy), Tiket, dan Profil memetakan struktur Stitch secara dekat. Kartu acara, badge "Unggulan" bernuansa gold, dan chip kategori sesuai referensi. Tombol "Keluar" berupa tombol merah penuh selebar layar terasa berat untuk gaya *Institutional Premium*.

**UX:**
- Pendaftaran dua langkah (Detail → Konfirmasi) jelas, dan sudah ada pencegahan pendaftaran ganda serta validasi kuota.
- Tombol Bagikan pada Detail Acara menampilkan "Tautan … berhasil disalin" **tanpa menyalin apa pun** (`DetailAcaraScreen.kt:79`). Hal yang sama terjadi pada Detail Tiket.
- Status MENUNGGU pada pengajuan Panitia: menekan "Mode Panitia" membuka formulir pengajuan lagi, bukan halaman status.

**Fungsi:**

| Fitur | Status | Bukti |
|---|---|---|
| Login/Logout | Berfungsi (lokal) | `LocalSessionRepository.login/logout` [KODE][TEST] |
| Beranda, Search, Filter | Berfungsi | `BerandaViewModelTest` [TEST] |
| Detail Acara | Berfungsi, dengan cacat: ID tidak dikenal menampilkan acara unggulan, bukan pesan error | `DetailAcaraViewModel.kt` fallback `featuredEvent` [KODE] |
| Pendaftaran + cegah ganda + kuota | Berfungsi | `registerForEvent` [KODE][TEST] |
| Batas waktu pendaftaran | **Tidak divalidasi** | `registerForEvent` tidak membaca `registrationDeadline` [KODE] |
| Tiket QR | Berfungsi, payload tanpa PII | `TechnicalAuditTest` [TEST] |
| Riwayat Aktivitas | **Rusak:** data statis global, tidak difilter per pengguna, tidak pernah diperbarui | `_activityHistory` hanya ditulis saat inisialisasi/reset [KODE] |
| Sertifikat | **Rusak:** semua sertifikat semua pengguna tampil | `SertifikatViewModel` tanpa filter [KODE] |
| PDF Sertifikat | Berfungsi (PdfDocument + MediaStore + verifikasi PdfRenderer); cacat pada jalur gagal | `SertifikatSayaScreen.kt:~96` [KODE] |
| Notifikasi | **Global**, tidak per pengguna/peran | `NotifikasiViewModel` [KODE] |
| Profil/Edit/Pengaturan | Berfungsi di memori; preferensi tidak persisten | [KODE] |

### 3.2 Panitia

**Visual [KODE][VISUAL-REF]:** Ringkasan Panitia dan Pemindai QR sangat dekat dengan Stitch (bingkai gold, panel "Verifikasi Manual"). Form **Buat Acara** menyimpang jauh dari referensi: Stitch memiliki unggah poster, dropdown kategori, deskripsi multi-baris, serta pemilih tanggal dan waktu. Implementasi memakai preset poster, input deskripsi satu baris, dan tanggal/waktu berupa teks bebas.

**UX:**
- Default tanggal "25 Mei 2025" dan batas "22 Mei 2025" sudah lewat; tidak ada validasi urutan waktu maupun hubungan batas pendaftaran dengan tanggal acara.
- Ekspor CSV (Daftar Peserta) dan Ekspor Laporan hanya menampilkan pesan "siap diekspor" **(simulasi)**.

**Fungsi:**

| Fitur | Status | Bukti |
|---|---|---|
| Akses berdasarkan verifikasi | Berfungsi; guard reaktif di semua rute | `OrganizerRbacGuard` [KODE][TEST] |
| Kepemilikan acara | Dicek di repository untuk edit, check-in, sertifikat; **tidak** dicek untuk melihat Laporan Kehadiran | `canManageEvent` [KODE] |
| Buat/Edit/Draf | Berfungsi, **dengan cacat** (lihat H-01) | [KODE][TEST] |
| Publikasi & Tinjauan | **Tidak melalui Admin** (lihat C-02) | `createEvent` [KODE] |
| Pemindai QR (CameraX + ZXing) | Kode lengkap; decoder teruji di unit test; **kamera belum diuji** | `OrganizerStage4Test` [TEST], [BELUM] |
| QR duplikat, acara lain, tiket batal | Ditolak dengan benar | `validateAndCheckIn` [KODE][TEST] |
| Laporan Kehadiran | Perhitungan benar | [TEST] |
| Penerbitan sertifikat | Berfungsi; syarat check-in ditegakkan | [TEST] |

### 3.3 Admin

**Visual [KODE][VISUAL-REF]:** Ringkasan Admin mengikuti Stitch (kartu KPI 2×2, "Tugas Menunggu Tindakan", navigasi cepat). Dialog detail pengguna menampilkan enum mentah (`PESERTA`, `PANITIA`).

**UX:**
- Tombol "Setujui" cepat di daftar Moderasi, Nonaktifkan Pengguna, dan Cabut Izin Panitia dieksekusi **dengan satu ketukan tanpa konfirmasi**.
- Kategori yang dikelola Admin **tidak dipakai** oleh form Panitia (`BuatAcaraViewModel.selectableCategories` hardcoded) maupun filter Peserta (enum `EventCategory`). Kategori baru tanpa `linkedCategory` tidak berdampak apa pun.

**Fungsi:**

| Fitur | Status | Bukti |
|---|---|---|
| Pembatasan akses Admin | Berfungsi di UI dan repository (`requireAdmin`) | [KODE][TEST] |
| Verifikasi Panitia approve/reject | Berfungsi dan tersinkron ke akun pengguna | `AdminStage5Test` [TEST] |
| Moderasi acara | Berfungsi **hanya untuk acara seed**; tidak memeriksa status asal | [KODE] |
| Data Acara, Pengguna | Berfungsi | [KODE][TEST] |
| Kategori | Berfungsi secara data; **kosmetik** secara bisnis | [KODE] |
| Laporan & Analitik | KPI dihitung dari data; tren bulanan **seed statis**; ekspor **simulasi** | `seedMonthlyTrends` [KODE] |
| Log Audit | Berfungsi untuk aksi Admin; tidak mencatat aksi Panitia | `appendAuditLog` [KODE] |

### 3.4 Uji Alur Lintas Peran (analisis kode)

| Langkah | Hasil |
|---|---|
| Panitia membuat acara | Langsung `DIPUBLIKASIKAN` (atau `DRAF`); tidak pernah `MENUNGGU_TINJAUAN`. |
| Admin menyetujui acara | **Tidak terjadi**: acara tidak masuk antrean moderasi. |
| Acara muncul di katalog Peserta | Ya, langsung setelah Panitia menekan Publikasikan. |
| Peserta mendaftar | Berfungsi; kuota bertambah; notifikasi (global) dibuat. |
| Panitia check-in | Berfungsi; status tiket berubah; laporan ikut berubah. |
| Riwayat Peserta diperbarui | **Tidak.** |
| Peserta memperoleh sertifikat | Sertifikat terbit, tetapi **tampil di "Sertifikat Saya" milik semua akun**. |

---

## 4. Audit Design System

### 4.1 Warna — perbedaan token dengan spesifikasi resmi [KODE]

Implementasi mengikuti `DESIGN.md`, yaitu palet Material 3 hasil ekspor Stitch, **bukan** spesifikasi pada brief audit. Saat ini ada dua sumber kebenaran.

| Peran | Spesifikasi resmi | Implementasi (`Color.kt`) | Status |
|---|---|---|---|
| Deep Navy | `#17365D` | `DeepNavy = #17365D` | Sesuai |
| Royal Blue 700 | `#244B73` | Tidak ada (`Secondary = #3C618A`) | Menyimpang |
| Primary 100 | `#E9EFF5` | `PrimaryFixed = #D5E3FF` | Menyimpang (lebih jenuh/biru) |
| Muted Gold | `#C5A46D` | `MutedGold = #BA9A64`; `MutedGoldAccent = #C5A46D` | Dua nilai gold |
| Background | `#F7F8FA` | `#F8F9FB` | Hampir sama |
| Surface | `#FFFFFF` | `Surface = #F8F9FB` (putih = `SurfaceContainerLowest`) | Menyimpang secara semantik |
| Text Primary | `#17212F` | `#191C1E` | Menyimpang (netral, bukan navy-tinted) |
| Text Secondary | `#64748B` | `#43474E` | Menyimpang (lebih gelap) |
| Border | `#D8DEE6` | `#C4C6CF` | Menyimpang (lebih tegas) |
| Disabled | `#A7B0BC` | Tidak ada token | Hilang |
| Danger | `#C44747` | `#BA1A1A` | Menyimpang (lebih merah menyala) |
| Success/Warning/Info | `#27845A / #B7791F / #3478B8` | Sama | Sesuai |
| Primary tambahan | — | `Primary = #002043` | Tidak ada di spesifikasi |

**Kontras (dihitung):** OnSurfaceVariant pada background 8,86:1 ✔; gold `#BA9A64` pada putih **2,66:1 ✘** (dipakai untuk teks 12sp "E-SERTIFIKAT KEIKUTSERTAAN"); Warning pada WarningContainer **3,31:1 ✘** untuk teks 12sp; Success/Info pada container ±4,0:1 (sedikit di bawah AA 4,5:1).

### 4.2 Typography [KODE]
Skala sesuai spesifikasi termasuk line-height dan letter-spacing. Tidak ada `fontSize` hardcoded di luar `Type.kt` dan tidak ada `MaterialTheme.typography` yang tercampur. ExtraBold (800) dibundel tetapi tidak ada di skala resmi.

### 4.3 Tombol [KODE]
- Tinggi 48dp ✔. Radius **tidak seragam**: Primary dan Danger 12dp (`Card`), Secondary 10dp (`Control`). Ketika berdampingan (misalnya "Simpan Draf" dan "Publikasikan"), sudutnya tampak berbeda.
- Tidak ada parameter `isLoading`. State disabled memakai `SurfaceContainerHigh`, bukan token Disabled `#A7B0BC`.
- Semua tombol `fillMaxWidth()` secara paksa, sehingga tombol inline (misalnya "Tinjau" di kartu) harus dibuat ulang ad-hoc.

### 4.4 Ikon [KODE]
Gaya seragam (Material Outlined/Filled). Ukuran bervariasi: 14, 18, 20, 22, 44dp, tanpa token. Pada bottom bar, ikon diberi `contentDescription = label` dan label teks juga ditampilkan, sehingga TalkBack membacanya dua kali.

### 4.5 Kartu & Badge [KODE]
Kartu: radius 12dp, border 1dp, tanpa shadow; konsisten. Badge memakai **dua bentuk**: `DeventraStatusBadge`/`FeaturedBadge` 8dp, sedangkan `DeventraSemanticBadge` berbentuk pill. Status sudah memakai kombinasi warna dan teks ✔.

### 4.6 Input [KODE]
`DeventraTextField`: tinggi tetap 48dp dan selalu `singleLine`. Label berupa `Text` terpisah yang tidak terhubung secara semantik ke `BasicTextField`. Error tidak diumumkan ke pembaca layar. `KeyboardActions(onAny = { onImeAction() })` dengan default `{}` **menimpa perilaku bawaan**, sehingga tombol *Next* tidak memindahkan fokus. `DeventraMultilineTextField` sudah ada tetapi tidak dipakai untuk Deskripsi Acara.

### 4.7 Top Bar & Bottom Navigation [KODE]
Empat varian top bar (Brand putih, Navy, Organizer/Admin brand, White back). Bottom bar 4 item ✔, tetapi tiga implementasi hampir identik (Peserta, Panitia, Admin) dan tab dibuat dengan `clickable` tanpa `Role.Tab`/`selected`. `enableEdgeToEdge` memakai scrim status bar putih untuk semua layar; pada layar dengan top bar navy, kemungkinan muncul strip putih di atas bar navy **[BELUM]**.

### 4.8 Spacing & Radius [KODE]
- Token spacing hanya memuat 4/8/16/20/24/32. **12dp dan 40dp dari spesifikasi tidak ada**, sehingga developer memakai literal.
- Radius: spesifikasi XS4/SM8/MD12/LG16/XL20; implementasi 4/8/**10**/12/16 tanpa **20dp** (dipakai literal di sheet pemindai QR).
- 617 literal `dp` di layar; ±270 bukan kelipatan 4 (di luar border 1dp).

---

## 5. Temuan Masalah

### Critical

**C-01 — Sertifikat dan Riwayat Aktivitas bocor antarpengguna**
- **File:** `feature/participant/certificates/SertifikatViewModel.kt`, `feature/participant/history/RiwayatViewModel.kt`, `data/model/DeventraModels.kt` (`CertificateItem`, `ActivityHistoryItem`), `data/repository/ParticipantEventRepository.kt`
- **Bukti [KODE]:** `SertifikatViewModel` mengumpulkan `ParticipantEventRepository.certificates` tanpa filter pengguna. `CertificateItem` dan `ActivityHistoryItem` tidak memiliki `participantId`. `RiwayatViewModel` memakai `history.size` dan `certificates.size` global. Ketika Panitia menerbitkan sertifikat untuk Siti (`upsertIssuedCertificate`), sertifikat itu muncul di "Sertifikat Saya" milik Ahmad, akun baru, dan akun lain. Pencocokan sertifikat memakai NIM, padahal akun demo Peserta dan Panitia memiliki NIM yang sama (`21523001`).
- **Dampak:** Pengguna melihat dan dapat mengunduh PDF sertifikat atas nama orang lain. Ini merusak kepercayaan dan merupakan kebocoran data pribadi (nama, NIM).
- **Rekomendasi:** Tambahkan `participantId` pada `CertificateItem` dan `ActivityHistoryItem`, filter di ViewModel berdasarkan `currentUser.id`, dan cocokkan sertifikat berdasarkan `ticketId`/`participantId`, bukan NIM.
- **Prioritas:** P0

**C-02 — Alur moderasi Admin tidak pernah menerima acara Panitia; acara yang ditolak dapat dipublikasikan ulang**
- **File:** `data/repository/OrganizerEventRepository.kt` (`createEvent` baris ±160, `updateEvent` baris ±225), `feature/admin/review/TinjauanAdminViewModel.kt`
- **Bukti [KODE]:** `publishDirectly = true` langsung menghasilkan `DIPUBLIKASIKAN` dan sinkron ke katalog. Status `MENUNGGU_TINJAUAN` hanya muncul pada data seed. Antrean moderasi hanya berisi acara seed. Acara berstatus `DITOLAK` yang diedit lalu dipublikasikan kembali langsung menjadi `DIPUBLIKASIKAN`. Teks Stitch menyebut "Panitia belum terverifikasi akan melalui peninjauan admin", tetapi hanya Panitia terverifikasi yang dapat membuka Mode Panitia, sehingga cabang tersebut tidak pernah terjadi.
- **Dampak:** Alur bisnis "Panitia membuat → Admin menyetujui → tampil di katalog" tidak dapat didemonstrasikan dengan data nyata. Keputusan penolakan Admin dapat dilewati.
- **Rekomendasi:** Tetapkan aturan produk secara eksplisit. Opsi yang disarankan: acara baru → `MENUNGGU_TINJAUAN`; acara `DITOLAK` yang direvisi wajib kembali ke `MENUNGGU_TINJAUAN`. Jika publikasi langsung tetap dipertahankan, ubah peran Admin menjadi moderasi pasca-publikasi (takedown) dan sesuaikan label serta dokumen.
- **Prioritas:** P0

### High

**H-01 — Edit acara terpublikasi lalu "Simpan Draf" menghasilkan state ganda yang tidak konsisten**
- **File:** `OrganizerEventRepository.kt` (`updateEvent`, `getEventById`, `getEventsForOrganizer`)
- **Bukti [KODE]:** Status `DRAF` disimpan di `_managedEvents`, tetapi versi lama tetap ada di katalog Peserta (sinkron hanya jika dipublikasikan). `getEventById` dan `getEventsForOrganizer` **mengutamakan versi katalog**, sehingga perubahan draf tidak terlihat oleh Panitia sendiri dan acara tetap tampil bagi Peserta.
- **Dampak:** Panitia mengira acaranya ditarik ke draf, padahal masih publik dengan data lama.
- **Rekomendasi:** Jadikan satu sumber kebenaran untuk acara. Saat berubah ke non-publikasi, hapus acara dari katalog.
- **Prioritas:** P0

**H-02 — Moderasi Admin tidak memeriksa status asal; penolakan acara terbit tidak menangani peserta terdaftar**
- **File:** `AdminRepository.kt` (`approveEvent`, `rejectEvent`), `OrganizerEventRepository.applyAdminModeration`
- **Bukti [KODE]:** Draf dapat "disetujui". Acara `DIPUBLIKASIKAN` yang ditolak dihapus dari katalog, tetapi tiket peserta tetap `AKTIF` dan peserta tidak diberi notifikasi khusus.
- **Rekomendasi:** Terapkan *state machine* status acara (transisi yang diizinkan), lalu tangani tiket terdampak (batalkan atau beri notifikasi).
- **Prioritas:** P0

**H-03 — Notifikasi bersifat global untuk semua akun dan peran**
- **File:** `LocalSessionRepository.notifications`, `NotifikasiViewModel.kt`, `ProfilPanitia/ProfilAdmin` (memakai `berandaState.unreadNotificationCount`)
- **Bukti [KODE]:** `NotificationItem` tidak memiliki `recipientId`. Notifikasi moderasi Admin tampil di Peserta, dan "Tiket Digital Terbit" tampil di Admin.
- **Rekomendasi:** Tambahkan `recipientId`/`audienceRole`, lalu filter per pengguna.
- **Prioritas:** P0

**H-04 — Riwayat Aktivitas statis**
- **File:** `ParticipantEventRepository._activityHistory`
- **Bukti [KODE]:** Variabel hanya ditulis saat inisialisasi dan `resetForTest`. Pendaftaran, check-in, dan penerbitan sertifikat tidak menambah riwayat.
- **Rekomendasi:** Turunkan riwayat dari tiket dan sertifikat milik pengguna (*derived state*), bukan daftar terpisah.
- **Prioritas:** P0

**H-05 — State ViewModel bertahan lintas sesi; kata sandi tetap terisi setelah logout**
- **File:** `core/navigation/DeventraNavHost.kt:106–133`, `feature/auth/AuthViewModel.kt`
- **Bukti [KODE]:** 24 ViewModel dibuat di root NavHost (scope Activity) dan tidak pernah dibersihkan. `loginState` (email dan kata sandi) tidak direset saat login berhasil maupun logout. Filter, pilihan tab, dan acara terpilih juga terbawa ke akun berikutnya.
- **Dampak:** Pada perangkat bersama, pengguna berikutnya melihat kredensial pengguna sebelumnya.
- **Rekomendasi:** Scope ViewModel per destinasi atau per *nested graph* (`viewModel()` di dalam `composable {}`), dan reset state auth saat login/logout.
- **Prioritas:** P0

**H-06 — Back stack tab bawah Peserta menumpuk**
- **File:** `DeventraNavHost.kt:158–172` (`navigateBottomTab`)
- **Bukti [KODE] [BELUM]:** `popUpTo(navController.graph.findStartDestination().id)` menunjuk `Splash`, padahal Splash sudah dihapus dari back stack (`popUpTo(0) inclusive`). Navigation Compose mengabaikan `popUpTo` ke destinasi yang tidak ada, sehingga setiap perpindahan tab menambah entri. Akibatnya tombol Back sistem menelusuri riwayat tab, dan `saveState/restoreState` tidak efektif.
- **Rekomendasi:** `popUpTo(DeventraRoute.Beranda.route) { saveState = true }`, atau jadikan tab Peserta sebagai *nested graph* dengan start destination Beranda.
- **Prioritas:** P1 (perlu dikonfirmasi di emulator)

**H-07 — Aksesibilitas input formulir**
- **File:** `core/components/DeventraTextField.kt`
- **Bukti [KODE]:** Label tidak terhubung secara semantik, error tanpa `semantics { error(...) }`/live region, tinggi tetap 48dp dengan `singleLine` (teks terpotong pada skala font besar), toggle sandi 28dp, dan `onAny` menimpa perilaku bawaan sehingga *Next* tidak memindahkan fokus.
- **Rekomendasi:** Gunakan `OutlinedTextField` M3 yang diberi gaya Deventra, atau tambahkan `Modifier.semantics { contentDescription = label }`, `heightIn(min = 48.dp)`, dan `KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })`.
- **Prioritas:** P1

**H-08 — Keamanan sepenuhnya sisi-klien** *(keterbatasan arsitektur demo, bukan bug; wajib ditangani sebelum backend)*
- **File:** `LocalSessionRepository.kt` (kata sandi plaintext `deventra123`, `panitia123`, `admin123`), `AuthViewModel.fillDemoAccount`, `LoginScreen.kt` (dialog "Akun Uji Demo Akademik"), `ParticipantEventRepository.QR_TOKEN_SALT`, `AndroidManifest.xml` (`allowBackup=true`, aturan backup kosong), `app/build.gradle.kts` (release tanpa R8)
- **Bukti [KODE]:** Otorisasi hanya di klien. Token QR = SHA-256 dari salt tertanam + ID berurutan, sehingga dapat diprediksi siapa pun yang memiliki APK. Pemilih akun demo, termasuk Admin, ada di layar produksi.
- **Rekomendasi:** Pindahkan autentikasi ke server (token sesi + refresh, disimpan di EncryptedSharedPreferences/DataStore terenkripsi). Otorisasi wajib di server. Token QR berupa nilai acak atau tanda tangan HMAC sisi server. Hapus kredensial dan pemilih demo dari build release (`BuildConfig.DEBUG`), aktifkan R8, dan atur `dataExtractionRules`.
- **Prioritas:** P0 (sebelum backend)

### Medium

| ID | File/Halaman | Masalah | Bukti | Dampak | Rekomendasi | Prioritas |
|---|---|---|---|---|---|---|
| M-01 | `core/designsystem/Color.kt`, `docs/DESIGN.md` | Token warna menyimpang dari spesifikasi resmi (tabel 4.1); dua sumber kebenaran | [KODE] | Identitas visual tidak dapat dipertanggungjawabkan ke satu acuan | Tetapkan satu spesifikasi; selaraskan `Color.kt` dan perbarui DESIGN.md | P1 |
| M-02 | `DeventraButtons.kt`, `Shape.kt` | Radius Primary 12dp vs Secondary 10dp; tidak ada XL 20dp; badge 8dp vs pill | [KODE] | Detail tidak rapi saat tombol berdampingan | Satu radius untuk semua tombol (12dp), tambahkan token XL | P2 |
| M-03 | Seluruh layar | ±270 literal dp di luar grid 4 (10, 6, 14, 18, 15, 22dp) | [KODE] | Ritme visual tidak presisi | Tambahkan token 12dp/40dp; ganti literal dengan token | P2 |
| M-04 | `DeventraBadges.kt` (chip), `DeventraTextField.kt`, top bar avatar 34dp | Target sentuh < 48dp; chip/tab tanpa `Role` dan `selected` | [KODE] | Sulit diketuk; TalkBack tidak memahami status | `minimumInteractiveComponentSize()`, `Modifier.selectable(role = Role.Tab)` | P1 |
| M-05 | Detail Acara, Detail Tiket, Laporan, Daftar Peserta, Analitik, Pengajuan Verifikasi, Buat Acara | Umpan balik palsu: "berhasil disalin" tanpa salin, "siap diekspor" tanpa file, dokumen dan poster berupa preset | [KODE] | Pengguna dibohongi oleh UI | Implementasikan (Share Intent, `ClipboardManager`, ekspor CSV via SAF, file picker) atau tandai "Segera hadir" | P1 |
| M-06 | `BuatAcaraScreen.kt`, `BuatAcaraViewModel.kt` | Tanggal/waktu teks bebas dengan default yang sudah lewat; deskripsi satu baris; kategori hardcoded yang mengabaikan pengelolaan kategori Admin | [KODE][VISUAL-REF] | Data acara tidak valid; fitur Kategori Admin tidak berdampak | `DatePickerDialog`/`TimePicker`, `DeventraMultilineTextField`, kategori dari `LocalAdminRepository.categories` aktif | P1 |
| M-07 | `ModerasiAcaraScreen.kt:312`, `ManajemenPenggunaScreen.kt:266,284` | Setujui cepat, nonaktifkan pengguna, dan cabut izin tanpa konfirmasi | [KODE] | Aksi berdampak besar mudah tersentuh tidak sengaja | Dialog konfirmasi yang menyebut objek dan konsekuensinya | P1 |
| M-08 | `SertifikatSayaScreen.kt` (`handleSaveAndVerifyPdf`) | Saat PDF gagal, `onDownloadPdfClick` menandai sertifikat **sudah diunduh**; logika I/O di composable | [KODE] | Status unduhan salah | Hapus pemanggilan itu di jalur gagal; pindahkan ekspor ke ViewModel/use case | P1 |
| M-09 | `DetailAcaraViewModel`, `CheckInViewModel`, `DaftarPesertaViewModel`, 13 lokasi `?: DemoAccounts.*` | Fallback ke data demo saat ID atau sesi tidak ditemukan | [KODE] | Bug tersembunyi; konten salah tampil tanpa error | Tampilkan state "Tidak ditemukan"; arahkan ke Login jika sesi null | P0 |
| M-10 | `LocalSessionRepository.kt` | Semua akun (termasuk perempuan dan Admin) memakai foto `avatar_ahmad_fauzan` | [KODE] | Identitas membingungkan; tidak profesional | Avatar inisial (`UserInitialAvatar`) sebagai default | P2 |
| M-11 | Semua `*UiState` | Tidak ada model Loading/Error; hanya ada 1 `CircularProgressIndicator` | [KODE] | Backend akan memerlukan restrukturisasi seluruh layar | `sealed interface UiState { Loading, Success, Error }` atau field `isLoading/error` | P0 |
| M-12 | `ParticipantEventRepository.registerForEvent`, `ProfilScreen` | Batas pendaftaran tidak divalidasi; status MENUNGGU membuka form ulang | [KODE] | Pendaftaran setelah tenggat; pengajuan berulang | Validasi tenggat; halaman status pengajuan | P1 |
| M-13 | Seluruh proyek | 0 `stringResource`, 0 `rememberSaveable`; orientasi tidak dikunci | [KODE] | State dialog/input hilang saat rotasi; tidak siap i18n | Pindahkan string ke `strings.xml`; `rememberSaveable` untuk state UI lokal | P2 |
| M-14 | `SertifikatSayaScreen.kt:394`, `KelolaSertifikatScreen.kt:232`, `DeventraSemanticBadge` | Kontras gold 2,66:1 dan Warning 3,31:1 untuk teks 12sp | [KODE] | Gagal WCAG AA | Gunakan `OnTertiaryFixedVariant #5B4315` untuk teks gold; gelapkan teks Warning | P2 |
| M-15 | `DeventraNavHost.kt` (Laporan Kehadiran) | Laporan acara dapat dibuka tanpa cek kepemilikan (hanya guard peran) | [KODE] | Risiko kebocoran data jika deep link ditambahkan nanti | Terapkan `canManageEvent` pada semua rute `{eventId}` Panitia | P1 |

### Low

| ID | Masalah | Bukti | Rekomendasi | Prioritas |
|---|---|---|---|---|
| L-01 | Enum mentah tampil ke pengguna (`PESERTA`, `TERVERIFIKASI`) di dialog Pengguna dan detail Log Audit | `ManajemenPenggunaScreen`, `AdminRepository.updateUserOrganizerAccess` [KODE] | Label berbahasa Indonesia | P3 |
| L-02 | Data demo tidak konsisten: Peserta dan Panitia bernama dan ber-NIM sama; registrasi tidak cek NIM unik dan fakultas selalu FTI | `RoleAccessManager.DemoAccounts`, `LocalSessionRepository.register` [KODE] | Data seed yang unik; validasi NIM unik; pilihan fakultas | P2 |
| L-03 | Tanggal hardcoded campur 2024/2025/2026 ("12 Des 2026 • Baru saja", "Baru saja") | Seed dan repository [KODE] | Gunakan waktu nyata (`java.time`) | P2 |
| L-04 | Baris "Status Organisasi" dan avatar pada Profil Panitia/Admin dapat diklik tanpa aksi | `ProfilPanitiaScreen.kt:178`, `ProfilAdminScreen.kt:79` [KODE] | Jadikan non-klik atau beri tujuan | P3 |
| L-05 | `DeventraNavHost.kt` 1.293 baris dengan boilerplate guard berulang; tiga bottom bar duplikat | [KODE] | Pecah per peran (`participantGraph()`, `organizerGraph()`, `adminGraph()`); satu `DeventraBottomBar(tabs)` generik | P2 |
| L-06 | Tombol Keluar merah penuh terasa berat | `ProfilScreen` [KODE][VISUAL-REF] | Tombol outlined/teks berwarna Danger dengan konfirmasi | P3 |
| L-07 | Kebersihan repo: ±12 MB `hs_err_pid*.log`/`replay_pid*.log` di root; `JAVA_HOME` mengarah ke JDK 9 | Root proyek [KODE] | Hapus log, tambahkan ke `.gitignore`; arahkan ke JBR/JDK 17+ | P2 |
| L-08 | Analyzer QR men-decode frame resolusi penuh dengan `TRY_HARDER`; flag `hasDispatchedScan` ditulis dari thread analyzer | `QrCameraFrameDecoder.kt`, `PemindaiQrScreen.kt` [KODE] | `setTargetResolution`/crop area viewfinder; flag `AtomicBoolean` | P2 |

---

## 6. Rekomendasi Visual Improvement

1. **Kunci satu palet.** Jadikan spesifikasi resmi sebagai acuan: Text Primary `#17212F` (netral bernuansa navy terasa lebih premium daripada `#191C1E`), border `#D8DEE6` yang lebih lembut agar kartu tidak terasa "dikotak-kotakkan", dan Danger `#C44747` yang lebih tenang. Tambahkan token `Disabled #A7B0BC` dan `Primary100 #E9EFF5`. Ganti latar tab aktif/chip terpilih dari `#D5E3FF` (biru terang khas template M3) ke `#E9EFF5` agar lebih institusional.
2. **Satu gold.** Hapus `MutedGold #BA9A64` dan gunakan `#C5A46D` hanya untuk elemen non-teks (garis, ikon, bingkai). Untuk teks bernuansa emas, gunakan `#5B4315` di atas `#FFDEA9`.
3. **Tombol.** Satu radius 12dp untuk semua tombol; tambahkan varian `DeventraTertiaryButton` (teks navy, tanpa border) dan `size = Compact` (40dp, tidak full width) untuk aksi di dalam kartu; tambahkan `isLoading` dengan `CircularProgressIndicator` 18dp. Ubah "Keluar" menjadi tombol outlined berwarna Danger.
4. **Skala ikon.** Tetapkan tiga ukuran: 16dp (metadata), 20dp (aksi/inline), 24dp (navigasi). Ganti 14/18/22dp.
5. **Grid 4dp.** Tambahkan `space12` dan `space40`, lalu ganti 10→12, 6→8, 14→16, 18→20, 15→16, dan 22→24.
6. **Avatar.** Gunakan avatar inisial ber-latar Deep Navy dengan huruf putih (atau gold untuk Admin) sebagai default.
7. **Form Buat Acara.** Samakan dengan Stitch: area unggah poster bergaris putus, dropdown kategori, textarea deskripsi, field tanggal/waktu dengan ikon kalender/jam yang membuka picker, serta tombol "Simpan Draf | Publikasikan" berdampingan di bottom bar.
8. **Status bar.** Pada layar ber-top bar navy, gunakan `SystemBarStyle.dark(navy)` atau biarkan top bar menggambar di bawah status bar agar tidak ada strip putih (perlu dicek di emulator).
9. **Kurangi kepadatan.** Pada Ringkasan Admin/Panitia, batasi "Aktivitas Terbaru" ke 3 item dengan tautan "Lihat semua" agar layar tidak terlalu panjang.

---

## 7. Rekomendasi UX dan Functional Improvement

1. Filter sertifikat, riwayat, tiket, dan notifikasi berdasarkan `currentUser.id` (C-01, H-03, H-04).
2. Tetapkan dan terapkan *state machine* status acara (DRAF → MENUNGGU_TINJAUAN → DIPUBLIKASIKAN/DITOLAK → SELESAI) di satu tempat (C-02, H-01, H-02).
3. Ganti seluruh umpan balik palsu dengan aksi nyata atau label "Segera hadir" (M-05).
4. Tambahkan dialog konfirmasi untuk aksi Admin yang berdampak (M-07).
5. Perbaiki IME *Next*, gunakan picker tanggal/waktu, dan validasi urutan tanggal serta tenggat (H-07, M-06, M-12).
6. Tampilkan halaman status "Pengajuan sedang ditinjau" untuk akun MENUNGGU/DITOLAK, termasuk alasan penolakan.
7. Perbaiki back stack tab bawah (H-06) dan seragamkan perilaku Back di Mode Panitia/Admin.
8. Gunakan kategori Admin sebagai sumber pilihan kategori di Buat Acara dan Jelajahi.
9. Reset form Login setelah login dan logout; "Ingat saya" harus berfungsi (persistensi sesi) atau disembunyikan.
10. Tampilkan state "Data tidak ditemukan" alih-alih acara unggulan saat ID tidak valid.

---

## 8. Audit Kualitas Kode dan Arsitektur

**Kekuatan [KODE]:**
- Struktur package per fitur dan per peran jelas (`feature/participant|organizer|admin|shared`, `core/*`, `data/*`).
- Interface `OrganizerEventRepository` dan `AdminRepository` memungkinkan implementasi Remote di kemudian hari.
- Otorisasi berlapis: guard UI reaktif (`collectAsState` pada `currentUser`) ditambah pemeriksaan di repository (`requireAdmin`, `canManageEvent`).
- QR: payload opak tanpa PII; validasi duplikat, acara berbeda, dan tiket batal; decoder diuji dengan ZXing sungguhan.
- PDF: dibuat dengan `PdfDocument`, disimpan via MediaStore (API 29+) atau FileProvider, lalu diverifikasi ulang dengan `PdfRenderer`.
- CameraX: unbind saat dispose, executor dimatikan, permintaan izin dengan fallback input manual.

**Risiko sebelum backend:**

| Area | Masalah | Risiko |
|---|---|---|
| Scope ViewModel | 24 VM di root NavHost, hidup selama Activity | Kebocoran state antarsesi; memori bertahan; sulit diuji per layar |
| Coroutine | Setiap VM membuat `CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)` alih-alih `viewModelScope` | Tidak idiomatis; saat repository menjadi suspend/IO, callback berjalan di thread pemanggil dan bisa memperbarui UI dari background |
| Repository | `object` singleton global yang saling memanggil (Participant ↔ Organizer ↔ Admin ↔ Session) | Ketergantungan melingkar; sulit di-*mock*; perlu DI (Hilt/Koin) |
| Model data | Tidak ada `participantId` pada sertifikat/riwayat, tidak ada `recipientId` pada notifikasi, tanggal berupa `String` | Skema API akan mewarisi kekurangan ini |
| State UI | Tidak ada Loading/Error; semua operasi sinkron | Setiap layar harus diubah saat jaringan masuk |
| Persistensi | Tidak ada (Room/DataStore) | Sesi dan data hilang saat proses mati |
| Logika di UI | Ekspor PDF dan klip-snackbar dijalankan di composable | Sulit diuji; rawan saat rotasi |
| String | Semua literal di Kotlin | Tidak siap lokalisasi; sulit direview |
| Build | Release `optimization.enable = false`; heap Gradle 2 GB dan riwayat OOM | APK 24,6 MB (debug); risiko build tidak stabil di mesin tim |
| Testing | 40 unit test (repository/VM); **0 UI test** (`androidTest` kosong); tidak ada test untuk isolasi data per pengguna atau alur moderasi Panitia → Admin | Test hijau tidak menjamin bebas bug: C-01 dan C-02 lolos. `createAndEditEventSyncsWithParticipantCatalog` justru mengukuhkan perilaku bypass moderasi |

---

## 9. Prioritas Improvement Roadmap

### P0 — Harus diperbaiki sebelum integrasi backend

| Prioritas | Improvement | Alasan | Dampak | Estimasi Kompleksitas |
|---|---|---|---|---|
| P0 | Tambahkan kepemilikan data (`participantId`, `recipientId`) dan filter per pengguna untuk sertifikat, riwayat, dan notifikasi | C-01, H-03 | Menghilangkan kebocoran data; skema API benar sejak awal | Sedang |
| P0 | State machine status acara + alur moderasi yang benar | C-02, H-01, H-02 | Alur lintas peran dapat didemonstrasikan; kontrak API jelas | Sedang |
| P0 | Riwayat sebagai derived state dari tiket dan sertifikat | H-04 | Konsistensi lintas peran | Rendah |
| P0 | Scope ViewModel per destinasi/graph, ganti scope manual dengan `viewModelScope`, reset state auth | H-05 | Tidak ada state bocor antarakun | Sedang |
| P0 | Model UiState Loading/Error + hapus fallback demo | M-09, M-11 | Siap untuk operasi jaringan | Sedang |
| P0 | Rancang keamanan server: auth token, otorisasi server-side, token QR acak/HMAC, keluarkan kredensial demo dari release | H-08 | Prasyarat keamanan minimum | Tinggi |
| P0 | Perkenalkan DI dan ubah repository menjadi interface + implementasi Local/Remote | Arsitektur | Penggantian backend tanpa menyentuh UI | Sedang |

### P1 — Sebaiknya diperbaiki sebelum rilis

| Prioritas | Improvement | Alasan | Dampak | Estimasi Kompleksitas |
|---|---|---|---|---|
| P1 | Perbaiki back stack tab bawah | H-06 | Navigasi Back sesuai ekspektasi | Rendah |
| P1 | Aksesibilitas input, chip, dan tab (semantics, 48dp, IME) | H-07, M-04 | Dapat digunakan pembaca layar; form lebih cepat diisi | Sedang |
| P1 | Ganti umpan balik palsu dengan aksi nyata atau "Segera hadir" | M-05 | Kejujuran UI | Sedang |
| P1 | Form Buat Acara sesuai Stitch (picker, multiline, kategori Admin, unggah poster) | M-06 | Data valid; fitur Kategori bermakna | Sedang |
| P1 | Dialog konfirmasi aksi Admin | M-07 | Mencegah kesalahan fatal | Rendah |
| P1 | Perbaiki jalur gagal PDF dan pindahkan ekspor ke ViewModel | M-08 | Status unduhan benar | Rendah |
| P1 | Validasi tenggat pendaftaran dan halaman status pengajuan Panitia | M-12 | Aturan bisnis lengkap | Rendah |
| P1 | Cek kepemilikan pada semua rute `{eventId}` Panitia | M-15 | Defense in depth | Rendah |
| P1 | Satukan token warna dengan spesifikasi resmi | M-01 | Identitas visual tunggal | Rendah |
| P1 | Persistensi sesi (DataStore terenkripsi) dan "Ingat saya" | H-08 | Sesi tidak hilang | Sedang |

### P2 — Penyempurnaan kualitas

| Prioritas | Improvement | Alasan | Dampak | Estimasi Kompleksitas |
|---|---|---|---|---|
| P2 | Normalisasi radius, grid 4dp, dan skala ikon | M-02, M-03 | Kerapian premium | Sedang |
| P2 | Kontras teks gold dan Warning | M-14 | Lulus WCAG AA | Rendah |
| P2 | Avatar inisial default | M-10 | Identitas jelas | Rendah |
| P2 | `strings.xml` dan `rememberSaveable` | M-13 | Siap i18n; tahan rotasi | Sedang |
| P2 | Pecah NavHost per peran; bottom bar generik | L-05 | Maintainability | Sedang |
| P2 | Optimasi analyzer QR | L-08 | Pemindaian lebih ringan di perangkat murah | Rendah |
| P2 | Bersihkan repo dan konfigurasi JDK; aktifkan R8 | L-07, H-08 | Build stabil dan APK lebih kecil | Rendah |
| P2 | Tambahkan UI test Compose untuk alur kritis | Testing | Regresi terdeteksi | Sedang |

### P3 — Pengembangan jangka panjang

| Prioritas | Improvement | Alasan | Dampak | Estimasi Kompleksitas |
|---|---|---|---|---|
| P3 | Push notification (FCM) dan pengingat acara | Produk | Keterlibatan pengguna | Tinggi |
| P3 | Verifikasi keaslian sertifikat via QR/URL publik | Kepercayaan | Sertifikat dapat diverifikasi pihak ketiga | Sedang |
| P3 | Check-in offline dengan sinkronisasi | Operasional lapangan | Andal di area sinyal lemah | Tinggi |
| P3 | Analitik real-time dan ekspor laporan resmi (PDF/XLSX) | Admin | Pelaporan institusi | Sedang |
| P3 | Integrasi SSO UII | Identitas | Tanpa pendaftaran manual | Tinggi |
| P3 | Label bahasa untuk enum/log, polishing mikro-interaksi | L-01, L-04, L-06 | Kesan matang | Rendah |

---

## 10. Kesimpulan Kelayakan

- **Layak sebagai MVP akademik?** **Ya.** Cakupan 37 layar, tiga peran, RBAC, QR + CameraX, dan PDF nyata melampaui ekspektasi umum proyek mata kuliah. Struktur kodenya dapat dipertanggungjawabkan.
- **Cukup baik untuk dipresentasikan?** **Ya, dengan skenario demo terkontrol.** Hindari menunjukkan "Sertifikat Saya" setelah Panitia menerbitkan sertifikat untuk akun lain, hindari mengklaim alur "Admin menyetujui acara buatan Panitia", dan jangan menekan tombol Bagikan/Ekspor sebagai bukti fitur. Idealnya C-01 dan C-02 diperbaiki terlebih dahulu karena perbaikannya relatif kecil.
- **Wajib diperbaiki sebelum integrasi backend:** seluruh item **P0** (kepemilikan data, state machine acara, riwayat turunan, scope ViewModel, model Loading/Error, desain keamanan server, DI/interface repository).
- **Wajib diselesaikan sebelum rilis publik:** P0 + P1 secara penuh, termasuk autentikasi dan otorisasi server-side, persistensi sesi terenkripsi, penghapusan akun demo dari build release, aksesibilitas formulir, penghapusan umpan balik palsu, uji perangkat nyata (kamera, berbagai ukuran layar, skala font), serta UI test untuk alur kritis.

**Jawaban jujur:** Deventra **sudah terlihat rapi dan berniat premium**, tetapi **belum dapat disebut "benar-benar bagus dan siap"**. Masalah terbesarnya bukan estetika, melainkan **kebenaran data dan keterhubungan alur bisnis** yang tidak tertangkap oleh unit test yang ada.

---

## 11. Appendix

### A. Halaman yang diaudit (melalui kode)
Splash, Login, Register, Lupa Password · Beranda, Jelajahi, Detail Acara, Konfirmasi Pendaftaran, Tiket Saya, Detail Tiket Digital, Riwayat Aktivitas, Sertifikat Saya, Profil, Edit Profil, Pengajuan Verifikasi Panitia · Pusat Notifikasi, Pengaturan Notifikasi, Pengaturan Privasi, Bantuan & Dukungan · Ringkasan Panitia, Acara Saya, Buat/Edit Acara, Detail Pengelolaan Acara, Daftar Peserta, Pemindai QR, Hasil Check-in, Laporan Kehadiran, Kelola Sertifikat, Profil Panitia · Ringkasan Admin, Verifikasi Panitia, Detail Verifikasi, Moderasi Acara, Detail Review Acara, Data Acara, Manajemen Pengguna, Kategori Acara, Laporan & Analitik (termasuk Log Audit), Profil Admin.

Kedalaman pemeriksaan: navigasi, repository, dan ViewModel dibaca penuh. Layar dibaca pada bagian yang relevan dengan temuan (handler aksi, dialog, label, komponen). Tidak semua baris tata letak setiap layar ditelusuri satu per satu.

### B. File penting yang diperiksa
`core/navigation/DeventraNavHost.kt`, `DeventraRoute.kt`, `core/auth/RoleAccessManager.kt`, `core/designsystem/*` (Color, Type, Shape, Spacing, Theme), `core/components/DeventraButtons.kt`, `DeventraBadges.kt`, `DeventraTextField.kt`, `DeventraBottomBar.kt`, `DeventraTopBar.kt`, `core/qr/QrCameraFrameDecoder.kt`, `core/pdf/CertificatePdfManager.kt`, `data/model/DeventraModels.kt`, `data/repository/*` (Session, Participant, Organizer, Admin), seluruh ViewModel Peserta/Panitia/Admin, `PemindaiQrScreen.kt`, `BuatAcaraScreen.kt`, `SertifikatSayaScreen.kt`, `DetailAcaraScreen.kt`, `LoginScreen.kt`, `ModerasiAcaraScreen.kt`, `ManajemenPenggunaScreen.kt`, `PengajuanVerifikasiPanitiaScreen.kt`, `AndroidManifest.xml`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, `docs/DESIGN.md`, `docs/IMPLEMENTATION_PLAN.md`.

### C. Unit test yang dijalankan
Perintah: `gradlew --no-daemon testDebugUnitTest assembleDebug` (JDK: Android Studio JBR).

| Suite | Test | Gagal |
|---|---|---|
| AdminStage5Test | 8 | 0 |
| OrganizerStage4Test | 6 | 0 |
| ParticipantStage3Test | 8 | 0 |
| TechnicalAuditTest | 4 | 0 |
| RoleAccessManagerTest | 3 | 0 |
| AuthViewModelTest | 4 | 0 |
| BerandaViewModelTest | 3 | 0 |
| ProfilAndSharedViewModelTest | 4 | 0 |
| **Total** | **40** | **0** |

Instrumented/UI test: tidak ada (`app/src/androidTest` kosong).

### D. Hasil build
`BUILD SUCCESSFUL in 3m 49s`. APK debug: `app/build/outputs/apk/debug/app-debug.apk` (24,6 MB). Peringatan: fitur Gradle deprecated (tidak kompatibel dengan Gradle 10). Catatan lingkungan: `JAVA_HOME` sistem menunjuk JDK 9.0.4 (terlalu lama), sehingga build dijalankan dengan JBR Android Studio.

### E. Screenshot yang digunakan
- **Referensi Stitch** (`docs/stitch-reference/*/screen.png`): beranda, dashboard_admin, dashboard_panitia, detail_acara_2, detail_tiket_digital, qr_scanner, buat_acara, login, profil.
- **Screenshot aktual aplikasi:** **tidak ada**, karena emulator gagal boot.

### F. Skenario yang dianalisis (melalui penelusuran kode, bukan runtime)
1. Login tiga akun demo → landing sesuai peran.
2. Peserta mendaftar → tiket QR → batalkan → kuota kembali.
3. Panitia membuat acara → publikasi → muncul di katalog (tanpa Admin).
4. Panitia mengedit acara terbit → Simpan Draf → state ganda.
5. Panitia check-in: valid, duplikat, acara lain, tiket batal, kode tidak dikenal.
6. Panitia menerbitkan sertifikat → muncul di semua akun Peserta.
7. Admin menyetujui/menolak verifikasi → peran pengguna berubah secara reaktif.
8. Admin menolak acara terbit → hilang dari katalog, tiket tetap aktif.
9. Logout → Login: kredensial sebelumnya masih terisi.
10. Pergantian tab bawah berulang → back stack menumpuk.

### G. Hal yang belum dapat diverifikasi
- Tampilan aktual semua layar, render font, kontras nyata, dan potensi teks terpotong.
- Perilaku back stack, IME *Next*, dan strip status bar pada layar navy (terindikasi dari kode).
- Pemindaian kamera nyata, torch, dan izin kamera.
- Penyimpanan PDF ke MediaStore dan pembukaan oleh penampil PDF eksternal.
- Responsivitas pada layar kecil/besar, rotasi, dan skala font 130–200%.
- Performa dan jank pada perangkat kelas menengah.
