---
name: Deventra UII
colors:
  surface: '#f8f9fb'
  surface-dim: '#d9dadc'
  surface-bright: '#f8f9fb'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f2f4f6'
  surface-container: '#edeef0'
  surface-container-high: '#e7e8ea'
  surface-container-highest: '#e1e2e4'
  on-surface: '#191c1e'
  on-surface-variant: '#43474e'
  inverse-surface: '#2e3132'
  inverse-on-surface: '#f0f1f3'
  outline: '#74777f'
  outline-variant: '#c4c6cf'
  surface-tint: '#435f89'
  primary: '#002043'
  on-primary: '#ffffff'
  primary-container: '#17365d'
  on-primary-container: '#84a0cd'
  inverse-primary: '#acc8f7'
  secondary: '#3c618a'
  on-secondary: '#ffffff'
  secondary-container: '#aacffe'
  on-secondary-container: '#335881'
  tertiary: '#2d1d00'
  on-tertiary: '#ffffff'
  tertiary-container: '#483205'
  on-tertiary-container: '#ba9a64'
  muted-gold-accent: '#c5a46d'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  success: '#27845a'
  warning: '#b7791f'
  info: '#3478b8'
  primary-fixed: '#d5e3ff'
  primary-fixed-dim: '#acc8f7'
  on-primary-fixed: '#001c3b'
  on-primary-fixed-variant: '#2b486f'
  secondary-fixed: '#d2e4ff'
  secondary-fixed-dim: '#a5c9f8'
  on-secondary-fixed: '#001d36'
  on-secondary-fixed-variant: '#214971'
  tertiary-fixed: '#ffdea9'
  tertiary-fixed-dim: '#e5c188'
  on-tertiary-fixed: '#271900'
  on-tertiary-fixed-variant: '#5b4315'
  background: '#f8f9fb'
  on-background: '#191c1e'
  surface-variant: '#e1e2e4'
typography:
  display:
    fontFamily: Plus Jakarta Sans
    fontSize: 28sp
    fontWeight: '700'
    lineHeight: 36sp
    letterSpacing: -0.02em
  h1:
    fontFamily: Plus Jakarta Sans
    fontSize: 24sp
    fontWeight: '700'
    lineHeight: 32sp
    letterSpacing: -0.015em
  h2:
    fontFamily: Plus Jakarta Sans
    fontSize: 20sp
    fontWeight: '600'
    lineHeight: 28sp
    letterSpacing: -0.01em
  h3:
    fontFamily: Plus Jakarta Sans
    fontSize: 18sp
    fontWeight: '600'
    lineHeight: 24sp
    letterSpacing: -0.005em
  body-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 16sp
    fontWeight: '400'
    lineHeight: 24sp
  body-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 14sp
    fontWeight: '400'
    lineHeight: 20sp
  label-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 14sp
    fontWeight: '600'
    lineHeight: 20sp
  label-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 12sp
    fontWeight: '600'
    lineHeight: 16sp
  caption:
    fontFamily: Plus Jakarta Sans
    fontSize: 12sp
    fontWeight: '500'
    lineHeight: 16sp
rounded:
  sm: 4dp
  default: 8dp
  control: 10dp
  card: 12dp
  lg: 16dp
  full: 9999dp
spacing:
  space-xs: 4dp
  space-sm: 8dp
  space-md: 16dp
  gutter: 16dp
  margin: 20dp
  space-lg: 24dp
  space-xl: 32dp
---

# Sistem Desain Deventra UII

Dokumen ini menjadi acuan tunggal implementasi UI Jetpack Compose native untuk **Deventra** — ekosistem kegiatan kampus Universitas Islam Indonesia (UII) yang mencakup peran **Peserta**, **Panitia**, dan **Admin**.

---

## 1. Identitas Merek & Gaya Visual

Deventra mengusung estetika **Institutional Premium**: modern, minimalis, terstruktur, dan berwibawa. Antarmuka mengutamakan ruang putih yang lega, garis tepi struktural tipis `1dp`, serta penggunaan warna yang terkendali.

- **Mode Tampilan:** Ketat **Light Mode** (tanpa mode gelap).
- **Tagline Merek:** `"Discover. Participate. Organize."` (dipertahankan pada layar pembuka).
- **Bahasa Antarmuka:** Seluruh teks UI, label, pesan status, dan tombol menggunakan **Bahasa Indonesia** yang santun, ringkas, dan jelas, dengan ketentuan terminologi:
  - `Dashboard` → **Ringkasan**
  - `Review` → **Tinjauan**
  - `Draft` → **Draf**
  - `QR Scanner` → **Pemindai QR**
  - `Check-in` → **Presensi**
  - Kategori **Workshop** dan **Talkshow** tetap dipertahankan.

---

## 2. Sistem Warna

| Token | Nilai Hex | Fungsi Utama |
|---|---|---|
| `Primary` | `#002043` | Ikon merek, aksen teks judul penting, border chip aktif |
| `DeepNavy` (`PrimaryContainer`) | `#17365D` | Warna merek utama, tombol aksi utama, Top App Bar Panitia/Admin/Detail, progress bar |
| `Secondary` | `#3C618A` | Tautan *"Lihat Semua"*, ikon sekunder, elemen interaktif pendukung |
| `PrimaryFixed` | `#D5E3FF` | Latar pill tab navigasi aktif, chip terpilih, badge *"Tersedia"* |
| `MutedGold` (`OnTertiaryContainer`) | `#BA9A64` | Aksen eksklusif logo crest, bingkai Pemindai QR, batang chart kedua |
| `MutedGoldAccent` | `#C5A46D` | Aksen emas seremonial dan indikator verifikasi |
| `TertiaryFixed` | `#FFDEA9` | Latar badge eksklusif (*"Unggulan"*, *"Gratis"*, *"Terverifikasi"*, *"Menunggu Tinjauan"*) |
| `OnTertiaryFixedVariant` | `#5B4315` | Teks & ikon di atas `TertiaryFixed` |
| `Background` / `Surface` | `#F8F9FB` | Kanvas utama aplikasi (`#F7F8FA` ekuivalen di varian Detail Acara) |
| `SurfaceContainerLowest` | `#FFFFFF` | Permukaan kartu, Top Bar Peserta, Bottom Navigation, kolom pencarian |
| `SurfaceContainerLow` | `#F2F4F6` | Chip nonaktif, kotak ikon metadata, wadah nested |
| `OutlineVariant` | `#C4C6CF` | Garis tepi struktural `1dp` pada kartu, input, divider |
| `OnSurface` | `#191C1E` | Teks utama dan judul |
| `OnSurfaceVariant` | `#43474E` | Teks sekunder, deskripsi, dan metadata |
| `Error` / `ErrorContainer` | `#BA1A1A` / `#FFDAD6` | Status ditolak/batal, tombol keluar, titik indikator notifikasi |
| `Success` / `Warning` / `Info` | `#27845A` / `#B7791F` / `#3478B8` | Komunikasi status semantik |

---

## 3. Tipografi (`Plus Jakarta Sans`)

Seluruh peran tipografi menggunakan keluarga font **Plus Jakarta Sans** yang dibundel secara lokal di `app/src/main/res/font/` (lisensi **SIL Open Font License 1.1**):
- `plus_jakarta_sans_regular.ttf` (400)
- `plus_jakarta_sans_medium.ttf` (500)
- `plus_jakarta_sans_semibold.ttf` (600)
- `plus_jakarta_sans_bold.ttf` (700)
- `plus_jakarta_sans_extrabold.ttf` (800)

Skala tipografi:
- **Display:** `28sp`, Bold (700), line-height `36sp`, letter-spacing `-0.02em`
- **H1:** `24sp`, Bold (700), line-height `32sp`, letter-spacing `-0.015em`
- **H2:** `20sp`, SemiBold (600), line-height `28sp`, letter-spacing `-0.01em`
- **H3:** `18sp`, SemiBold (600), line-height `24sp`, letter-spacing `-0.005em`
- **Body Large:** `16sp`, Regular (400), line-height `24sp`
- **Body Medium:** `14sp`, Regular (400), line-height `20sp`
- **Label Large:** `14sp`, SemiBold (600), line-height `20sp`
- **Label Medium:** `12sp`, SemiBold (600), line-height `16sp`
- **Caption:** `12sp`, Medium (500), line-height `16sp`

---

## 4. Tata Letak, Jarak, Bentuk & Elevasi

- **Target Viewport:** Mobile portrait Android (`393 × 852 dp`) berbasis unit kelipatan `4dp`.
- **Padding & Margin:** Padding horizontal tepi layar `20dp` (`margin`), jarak antar kartu grid `16dp` (`gutter`), jarak antar section vertikal `24dp` (`space-lg`), padding internal kartu `16dp` (`space-md`), jarak elemen rapat `4dp`–`8dp`.
- **Bentuk (*Shapes*):**
  - Kartu acara, modal sheet, kartu tiket: `12dp`
  - Tombol utama dan input teks: `10dp`–`12dp` (tombol primer berdimensi tinggi tetap `48dp`)
  - Chip filter dan pill status: penuh (`CircleShape`), tag persegi ringkas `8dp`
- **Elevasi:** Mengandalkan pemisahan tonal (`#F8F9FB` vs `#FFFFFF`) dan border `1dp` (`#C4C6CF`), dengan shadow sangat halus hanya pada bar melayang (Top Bar / Bottom Bar).

---

## 5. Pengelolaan Aset Gambar, Ikon, & Lisensi

1. **Aset Lokal Statis & Demo Stitch (`res/drawable/`):**
   - Logo crest Deventra dikonversi langsung dari vektor SVG referensi Stitch menjadi `ic_deventra_crest.xml`.
   - Foto demo kegiatan dari hasil ekspor Google Stitch disimpan lokal di `app/src/main/res/drawable/` agar tampilan selalu identik secara visual dan tersedia secara luring (*offline fallback*).
2. **Aset Dinamis Backend (`Coil`):**
   - Komponen `DeventraEventImage` memuat poster acara dari URL menggunakan **Coil** (`AsyncImage`) dengan dukungan memory & disk cache lokal, serta menggunakan gambar drawable lokal sebagai placeholder/fallback.
3. **Ikon (`Material Icons Extended`):**
   - Mengikuti referensi `code.html` Stitch yang menggunakan *Material Symbols Outlined* (74 ikon unik), implementasi Android menggunakan paket `androidx.compose.material:material-icons-extended` (lisensi **Apache License 2.0**) dengan gaya Outlined sebagai standar dan Filled untuk item navigasi aktif / ikon terverifikasi.

---

## 6. Keputusan Khusus Layar

1. **Detail Acara (`detail_acara_2`):**
   - Menggunakan desain `detail_acara_2` dengan **Top App Bar Deep Navy (`#17365D`)** yang memuat tombol kembali, judul *"Detail Acara"*, dan tombol bagikan di atas poster 16:9.
2. **Data Acara (`data_acara`):**
   - Layar referensi `data_acara` yang semula berformat desktop (`1600×1570`) diadaptasi ke tata letak **kartu vertikal mobile Android (`393×852`)** dengan mempertahankan seluruh elemen penting: 4 statistik KPI (grid 2×2), pencarian & filter kategori/status/tanggal, daftar kartu acara dengan informasi panitia, kuota peserta, badge status publikasi, serta tombol aksi pengelolaan (*Lihat Detail*, *Moderasi*).
3. **Halaman Tambahan Menu Profil & Notifikasi:**
   - Menambahkan 5 halaman fungsional konsisten dengan design system: *Edit Profil*, *Pengaturan Notifikasi*, *Pengaturan Privasi*, *Bantuan & Dukungan*, dan *Pusat Notifikasi*, serta alur *Verifikasi Panitia* bagi peserta yang ingin mengakses Mode Panitia.
