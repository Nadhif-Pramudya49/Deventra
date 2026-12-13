# Laporan Implementasi Tahap 1 — Integritas Data Antarpengguna

Proyek: Deventra (Android, Kotlin/Jetpack Compose)
Tanggal: 12 Desember 2026
Cakupan: C-01, H-03, H-04, serta siklus hidup akun. C-02 tidak dikerjakan.
Dasar: `docs/AUDIT_DEVENTRA_2026-12-12.md`

## 1. Executive Summary

Sebelum tahap ini, sertifikat, riwayat, dan notifikasi disimpan tanpa pemilik. Siapa pun yang masuk melihat data yang sama, dan tindakan nyata seperti mendaftar atau check-in tidak mengubah riwayat.

Sekarang setiap data tersebut menyimpan ID akun internal pemiliknya. Kepemilikan diperiksa di repository dan ViewModel, bukan hanya di layar. Riwayat bertambah dari empat tindakan nyata: pendaftaran, pembatalan, check-in, dan penerbitan sertifikat. Saat akun berganti, state layar akun sebelumnya dibuang tanpa menghapus datanya.

| Pemeriksaan | Hasil |
|---|---|
| Unit test | 74 dari 74 lulus (40 lama, 34 baru) |
| Build APK debug | Berhasil |
| Uji interaktif emulator | **Belum dilakukan.** Emulator dihentikan karena memori komputer hampir habis |

## 2. Temuan awal yang diperbaiki

| ID temuan | Masalah | Solusi | File terkait | Status | Bukti pengujian |
|---|---|---|---|---|---|
| C-01 (sertifikat) | Sertifikat tidak punya pemilik, ditampilkan ke semua akun, dan dicocokkan dengan NIM | `participantId` dan `ticketId` wajib diisi pada model; baca, unduh, dan simpan PDF memeriksa pemilik | `DeventraModels`, `ParticipantEventRepository`, `OrganizerEventRepository`, `SertifikatViewModel`, `SertifikatSayaScreen`, `KelolaSertifikatViewModel` | Selesai | `DataIntegrityStage1Test`: skenario 1–5 |
| C-01 (riwayat) | Riwayat global untuk semua akun | `participantId` pada riwayat dan filter akun aktif | `DeventraModels`, `ParticipantEventRepository`, `RiwayatViewModel` | Selesai | skenario 6, 7, 9 |
| H-03 | Notifikasi semua peran bercampur; jumlah belum dibaca dihitung global | `recipientId` wajib diisi; daftar, jumlah belum dibaca, dan tandai dibaca dibatasi akun aktif | `DeventraModels`, `LocalSessionRepository`, `AdminRepository`, `NotifikasiViewModel`, serta ViewModel Beranda, Jelajahi, Tiket, Profil, Ringkasan Panitia, dan Ringkasan Admin | Selesai | skenario 11–15 |
| H-04 | Riwayat hanya data statis | Riwayat dicatat di repository saat tindakan berhasil | `ParticipantEventRepository`, `RiwayatAktivitasScreen` | Selesai | skenario 6, 7, 8, 10, dan test pembatalan |
| H-05 (sebagian siklus akun) | Email dan kata sandi tertinggal pada form setelah login | Form dikosongkan setelah login berhasil; "Ingat saya" hanya menyimpan email | `AuthViewModel` | Selesai | `loginFormForgetsCredentials…`, `rememberMeKeepsTheEmail…` |
| S1-a (ditemukan saat implementasi) | Fallback `?: DemoAccounts…` membuat aksi tanpa sesi tercatat atas nama akun demo | Diganti `NoSessionAccount` dengan ID kosong; aksi ditolak | 14 titik pada ViewModel peserta dan panitia | Selesai | `withoutSession…`, `registeringWithoutSession…`, `organizerActionsWithoutSession…` |
| S1-b (ditemukan saat implementasi) | Panitia tanpa acara (misalnya Siti) melihat daftar peserta, aktivitas, dan sertifikat milik panitia lain | Data peserta hanya dibaca untuk acara milik akun aktif | `DaftarPesertaViewModel`, `KelolaSertifikatViewModel`, `LaporanKehadiranViewModel`, `CheckInViewModel`, `RingkasanPanitiaViewModel` | Selesai | `organizerPanelsDoNotShowAnotherOrganizersParticipants` |
| S1-c (ditemukan saat implementasi) | `EventItem.organizerId` punya nilai bawaan `usr-panitia-01` | Nilai bawaan dihapus; tujuh acara seed diberi pemilik eksplisit | `DeventraModels`, `DemoEventData` | Selesai | Dijaga kompilator: acara tanpa pemilik tidak dapat dikompilasi |
| S1-d (ditemukan saat implementasi) | Preferensi dan isian pengajuan verifikasi terbawa ke akun lain | Disimpan per ID akun | `LocalSessionRepository`, `ProfilViewModel`, `SettingsViewModel` | Selesai | `preferencesAreStoredPerAccount`, `profileFormsDoNotCarryOver…` |

## 3. Daftar file yang dibuat atau diubah

Dibuat:

- `app/src/test/java/com/deventra/DataIntegrityStage1Test.kt`
- `app/src/test/java/com/deventra/AccountLifecycleStage1Test.kt`
- `docs/IMPLEMENTATION_STAGE1_DATA_INTEGRITY.md`

Diubah, relatif terhadap `app/src/main/java/com/deventra/`:

- Model dan akun: `core/auth/RoleAccessManager.kt`, `data/model/DeventraModels.kt`, `data/model/DemoEventData.kt`
- Repository: `AdminRepository.kt`, `LocalSessionRepository.kt`, `OrganizerEventRepository.kt`, `ParticipantEventRepository.kt` di `data/repository/`
- Peserta: `SertifikatViewModel.kt`, `SertifikatSayaScreen.kt`, `RiwayatViewModel.kt`, `RiwayatAktivitasScreen.kt`, `TiketViewModel.kt`, `DetailAcaraViewModel.kt`, `BerandaViewModel.kt`, `JelajahiViewModel.kt`, `ProfilViewModel.kt` di `feature/participant/`
- Panitia: `KelolaSertifikatViewModel.kt`, `CheckInViewModel.kt`, `RingkasanPanitiaViewModel.kt`, `AcaraSayaViewModel.kt`, `BuatAcaraViewModel.kt`, `DetailPengelolaanAcaraViewModel.kt`, `DaftarPesertaViewModel.kt`, `LaporanKehadiranViewModel.kt` di `feature/organizer/`
- Admin, autentikasi, dan layar bersama: `RingkasanAdminViewModel.kt`, `AuthViewModel.kt`, `NotifikasiViewModel.kt`, `PusatNotifikasiScreen.kt` (hanya data pratinjau), `SettingsViewModel.kt` di `feature/`

Test lama yang diubah: `BerandaViewModelTest.kt`. Test itu mengharapkan nama "Ahmad Fauzan" tampil tanpa login, yaitu fallback ke akun demo yang dihapus pada tahap ini. Sekarang test tersebut login lebih dahulu. Semua assertion-nya tetap sama.

## 4. Perubahan model dan struktur data

| Model | Perubahan |
|---|---|
| `CertificateItem` | `participantId` dan `ticketId` tanpa nilai bawaan. `recipientNim` tinggal data cetak |
| `ActivityHistoryItem` | `participantId`, `type`, `ticketId`, `recordedAt`. `attendanceStatus` boleh kosong, karena mendaftar belum berarti hadir |
| `ActivityHistoryType` (baru) | `PENDAFTARAN`, `PEMBATALAN`, `CHECK_IN`, `SERTIFIKAT` |
| `NotificationItem` | `recipientId` tanpa nilai bawaan; `audienceRole` opsional dan hanya konteks |
| `OrganizerActivityItem` | `organizerId` |
| `CheckInValidationResult` | `scannedByOrganizerId` |
| `EventItem` | `organizerId` tidak lagi punya nilai bawaan |

Karena field pemilik tidak punya nilai bawaan, data tanpa pemilik tidak lolos kompilasi.

Migrasi data seed dilakukan eksplisit:

- Tiga sertifikat lama ditetapkan milik `usr-peserta-01`. `cert-001` dan `cert-002` dihubungkan ke `tkt-003` dan `tkt-004`. `cert-003` tidak punya tiket sumber, sehingga `ticketId`-nya `null`.
- Lima notifikasi lama ditetapkan milik `usr-peserta-01`. Kode tiket pada `notif-2` dikoreksi agar sesuai dengan `tkt-001`.
- Riwayat statis diganti riwayat yang diturunkan dari tiket dan sertifikat seed, sehingga Siti, Rizky, Aulia, dan Dimas memiliki riwayatnya sendiri.

## 5. Alur kepemilikan sertifikat

1. Panitia menerbitkan sertifikat dari sebuah tiket. Repository memeriksa bahwa panitia mengelola acara itu dan bahwa akun pemilik tiket ada. Bila akun tidak ditemukan, penerbitan gagal tanpa fallback.
2. `participantId` dan `ticketId` disalin dari tiket. Satu akun hanya memiliki satu sertifikat per acara, dan pencocokan memakai ID akun. Dua akun ber-NIM sama mendapat sertifikat dan nama file PDF yang berbeda.
3. `SertifikatViewModel` hanya memuat sertifikat dengan `participantId` sama dengan akun aktif.
4. Sebelum membuat PDF, layar meminta sertifikat lewat `startPdfExport(id)`. Fungsi itu memeriksa kepemilikan di repository, dan PDF dibuat dari objek yang dikembalikannya. Detail dan unduhan dengan demikian memakai sertifikat yang sama.
5. Penyimpanan PDF oleh panitia memakai jalur terpisah yang memeriksa hak kelola acara.

## 6. Alur riwayat aktivitas

| Tindakan | Titik pencatatan | Pemilik |
|---|---|---|
| Mendaftar | `registerForEvent` | Akun pendaftar |
| Membatalkan | `cancelTicket` | Pemilik tiket; akun lain ditolak |
| Check-in oleh panitia | `markTicketCheckedIn` | Pemilik tiket, bukan panitia pemindai |
| Sertifikat terbit | `addIssuedCertificate` | Pemilik sertifikat |

Setiap entri memakai ID tetap yang dibentuk dari tiket atau sertifikat dan jenis tindakannya, sehingga satu tindakan tidak tercatat dua kali. Pembatalan menambah entri baru dan tidak menghapus catatan pendaftaran.

Penyesuaian tampilan terbatas pada layar Riwayat: label jenis aktivitas, baris "Tercatat", dan subjudul kartu total menjadi "Kehadiran tercatat". Angka total menghitung acara yang hasil kehadirannya sudah diketahui.

## 7. Alur notifikasi

| Notifikasi | Penerima |
|---|---|
| Pendaftaran berhasil | Peserta yang mendaftar |
| E-sertifikat tersedia (baru) | Pemilik sertifikat |
| Hasil moderasi acara | Panitia pemilik acara (`organizerId`) |
| Hasil verifikasi panitia | Akun pemohon |
| Pengajuan verifikasi baru (baru) | Setiap akun Admin, satu notifikasi per akun |

Alur moderasi acara tidak diubah; hanya penerima notifikasinya yang ditetapkan. Menandai dibaca, satu per satu atau semua, hanya berlaku pada notifikasi milik akun aktif.

## 8. Perubahan session isolation

ViewModel hidup selama Activity, sehingga state-nya bertahan melewati logout. `LocalSessionRepository.accountChanges` memancarkan sinyal ketika ID akun berganti, dan ViewModel terkait membuang state sementaranya.

- Dibuang: pratinjau dan umpan balik sertifikat, filter dan pencarian, konfirmasi pendaftaran, form profil dan verifikasi, kata sandi yang sedang diketik, form bantuan, dan hasil check-in terakhir.
- Dipertahankan: tiket, sertifikat, riwayat, notifikasi, dan preferensi setiap akun. Logout hanya mengakhiri sesi.
- Perubahan peran tidak mengganti ID akun, sehingga data pengguna tetap utuh.

## 9. Unit test yang ditambahkan

`DataIntegrityStage1Test` berisi 20 test. Seluruh 18 skenario wajib tercakup:

| Skenario | Test |
|---|---|
| 1 | `certificateIssuedToSitiIsTheOnlyOneShownOnSitiAccount` |
| 2 | `certificateIssuedToSitiIsNotShownOnAhmadAccount` |
| 3 | `certificateWithMismatchedParticipantIdIsNeverShown` |
| 4 | `accountsSharingTheSameNimKeepSeparateCertificates` |
| 5 | `downloadingAnotherAccountsCertificateIsRejected` |
| 6 | `successfulRegistrationIsRecordedInRegistrantsHistoryOnly` |
| 7 | `organizerCheckInUpdatesTheCheckedInParticipantsHistory` |
| 8 | `certificateIssuanceIsRecordedInOwnersHistory` |
| 9 | `ahmadAndSitiHistoriesDoNotOverlap` |
| 10 | `repeatingTheSameActionDoesNotDuplicateHistory` |
| 11 | `ticketNotificationIsOnlyShownToTheRegistrant` |
| 12 | `moderationNotificationIsOnlyShownToTheEventOwner` |
| 13 | `adminNotificationIsShownToAdminButNotToParticipants` |
| 14 | `unreadCountAndMarkAllReadAreScopedToTheActiveAccount` |
| 15, 17 | `switchingAccountRefreshesHistoryAndNotificationsInTheSameViewModel` |
| 16 | `certificateScreenStateOfAhmadIsGoneAfterSitiLogsIn` |
| 18 | `logoutKeepsDataOfEveryAccount` |

Tiga test lainnya memeriksa pembatalan, hasil verifikasi, dan penandaan notifikasi akun lain. `AccountLifecycleStage1Test` menambah 14 test untuk aksi tanpa sesi, kepemilikan tiket dan PDF, serta pergantian akun dan peran.

Bukti bahwa test menangkap bug: 19 test pertama dijalankan pada kode lama dan seluruhnya gagal pada assertion. Test skenario 3 ditulis setelah field `participantId` ada, sehingga tidak pernah dijalankan pada kode lama. Dari 14 test siklus akun, 9 gagal sebelum bagian terkait diperbaiki. Lima lainnya langsung lulus karena perilakunya sudah diperbaiki lebih dahulu.

## 10. Hasil build dan unit test

Perintah: `.\gradlew.bat assembleDebug testDebugUnitTest --max-workers=1 --console=plain`, dengan `JAVA_HOME` ke JBR Android Studio.

Hasil: `BUILD SUCCESSFUL`. APK: `app/build/outputs/apk/debug/app-debug.apk` (24,4 MB).

| Suite | Test | Gagal |
|---|---|---|
| DataIntegrityStage1Test (baru) | 20 | 0 |
| AccountLifecycleStage1Test (baru) | 14 | 0 |
| AdminStage5Test | 8 | 0 |
| OrganizerStage4Test | 6 | 0 |
| ParticipantStage3Test | 8 | 0 |
| TechnicalAuditTest | 4 | 0 |
| AuthViewModelTest | 4 | 0 |
| BerandaViewModelTest | 3 | 0 |
| RoleAccessManagerTest | 3 | 0 |
| ProfilAndSharedViewModelTest | 4 | 0 |
| **Total** | **74** | **0** |

## 11. Hasil pengujian emulator

**Tidak ada pengujian interaktif yang berhasil dilakukan.**

- Emulator `Medium_Phone_API_37.0` berhasil boot dalam sekitar 50 detik (tanpa jendela, RAM 2 GB).
- Emulator dihentikan ketika memori komputer hampir habis; pemakaiannya saat itu 5,4 GB. Aplikasi belum sempat dipasang atau dibuka.
- Emulator tidak dijalankan ulang agar komputer tidak kehabisan memori.

Bukti isolasi pada laporan ini berasal dari unit test pada repository dan ViewModel, bukan dari aplikasi yang berjalan. Yang belum terbukti di perangkat: tampilan layar Riwayat, pembuatan file PDF, dan navigasi saat akun berganti.

Langkah uji manual yang disarankan:

1. Masuk sebagai Ahmad (Peserta) dan catat isi Sertifikat Saya, Riwayat, dan Notifikasi.
2. Keluar, lalu masuk sebagai Siti. Tiga sertifikat dan lima notifikasi Ahmad tidak boleh terlihat.
3. Masuk sebagai Panitia FTI dan terbitkan sertifikat Siti untuk Seminar Nasional Teknologi dan Inovasi.
4. Masuk kembali sebagai Siti. Sertifikat, entri riwayat, dan notifikasinya harus muncul, dan PDF-nya dapat diunduh.
5. Masuk kembali sebagai Ahmad. Datanya harus sama seperti pada langkah 1.

## 12. Temuan yang masih tersisa

- **C-02** belum disentuh, sesuai instruksi.
- **M-08:** bila pembuatan PDF gagal, sertifikat tetap ditandai "sudah diunduh" pada `SertifikatSayaScreen`.
- `savedUri` tersimpan pada sertifikat, bukan per pengguna. Bila panitia menyimpan PDF, peserta pemiliknya juga melihat status "sudah diunduh".
- File PDF di folder Downloads berada di penyimpanan bersama perangkat, di luar kendali isolasi akun aplikasi.
- `cert-003` merujuk Talkshow Karier Digital yang di katalog masih berstatus aktif, dan tidak punya tiket sumber. Ini ketidakkonsistenan seed lama.
- Ketidakhadiran tidak dicatat otomatis karena aplikasi belum punya proses yang menyelesaikan acara.
- Akun baru masih memakai foto profil bawaan Ahmad.
- Kata pencarian dan filter pada layar Admin tidak direset saat akun berganti. Datanya hanya dapat dibuka Admin.

## 13. Risiko yang perlu ditangani sebelum backend

1. Pemeriksaan kepemilikan berjalan di perangkat. Server wajib memeriksanya ulang dari token sesi, bukan dari ID yang dikirim klien.
2. Repository masih mengekspos seluruh data di memori (`certificates`, `notifications`, `tickets`). API sebaiknya hanya mengirim data milik pengguna.
3. Seluruh data hilang saat proses aplikasi berhenti. Penyimpanan permanen perlu kunci per akun.
4. ID akun, sertifikat, dan notifikasi berupa nomor urut lokal; server perlu menerbitkan ID yang unik secara global.
5. Kata sandi akun demo masih tersimpan sebagai teks biasa di kode.

## 14. Kesimpulan kelayakan Tahap 1

| Kriteria | Status |
|---|---|
| Sertifikat memiliki pemilik yang jelas | Terpenuhi |
| Sertifikat tidak terlihat lintas akun | Terpenuhi |
| Riwayat terisolasi per pengguna | Terpenuhi |
| Riwayat diperbarui oleh aktivitas nyata | Terpenuhi |
| Notifikasi terisolasi per penerima | Terpenuhi |
| Unread count benar per akun | Terpenuhi |
| Pergantian akun tidak membawa state sebelumnya | Terpenuhi untuk data pengguna; pengecualian filter layar Admin pada bagian 12 |
| Tidak ada fallback kepemilikan ke akun demo | Terpenuhi |
| Semua unit test lama dan baru lulus | Terpenuhi (74/74) |
| Build APK berhasil | Terpenuhi |

Seluruh kriteria penerimaan terpenuhi pada tingkat kode, unit test, dan build. Uji interaktif di perangkat belum dilakukan, sehingga Tahap 1 layak dilanjutkan dengan catatan langkah manual pada bagian 11 dijalankan lebih dahulu. Pekerjaan berhenti di sini dan C-02 menunggu persetujuan.
