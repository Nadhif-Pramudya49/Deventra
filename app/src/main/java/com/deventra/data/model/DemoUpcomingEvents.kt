package com.deventra.data.model

import androidx.annotation.DrawableRes
import com.deventra.R
import com.deventra.core.time.DeventraDates

/**
 * 50 acara demo tambahan di gedung-gedung Kampus Terpadu UII, semuanya bertanggal mulai besok
 * (tidak ada yang hari ini). Tanggal dihitung dari hari ini, jadi data selalu "akan datang" kapan pun
 * aplikasi dijalankan. Foto memakai foto asli gedung UII yang sesuai dengan lokasi acara.
 */
object DemoUpcomingEvents {

    /** Lokasi acara beserta foto gedung UII yang dipakai untuk posternya. */
    private enum class Venue(val location: String, val area: String, @param:DrawableRes val photos: List<Int>) {
        KAHAR(
            "Auditorium Prof. K.H. Abdul Kahar Muzakkir UII", "Auditorium Kahar Muzakir",
            listOf(R.drawable.uii_auditorium_kahar_muzakkir, R.drawable.uii_kampus_terpadu_aerial)
        ),
        FTI(
            "Auditorium FTI Lantai 2, Gedung K.H. Mas Mansur UII", "Gedung FTI UII",
            listOf(R.drawable.uii_fti_depan, R.drawable.uii_fti_drone, R.drawable.uii_fti_plang)
        ),
        FTI_LAB(
            "Laboratorium Terpadu FTI, Gedung K.H. Mas Mansur UII", "Gedung FTI UII",
            listOf(R.drawable.uii_fti_plang, R.drawable.uii_fti_depan, R.drawable.uii_fti_drone)
        ),
        GOR(
            "GOR Ki Bagoes Hadikoesoemo UII", "GOR Ki Bagoes Hadikoesoemo",
            listOf(
                R.drawable.uii_gor_acara, R.drawable.uii_gor_dalam_2, R.drawable.uii_gor_depan,
                R.drawable.uii_gor_dalam_1, R.drawable.uii_gor_drone
            )
        ),
        ULIL_ALBAB(
            "Masjid Ulil Albab UII", "Masjid Ulil Albab UII",
            listOf(
                R.drawable.uii_ulil_albab_depan, R.drawable.uii_ulil_albab_interior,
                R.drawable.uii_ulil_albab_aerial, R.drawable.uii_ulil_albab_maskot
            )
        ),
        PERPUSTAKAAN(
            "Perpustakaan Pusat (Gedung Moh. Hatta) UII", "Kampus Terpadu UII",
            listOf(R.drawable.uii_perpustakaan)
        ),
        FH(
            "Ruang Sidang Utama Fakultas Hukum UII", "Kampus Terpadu UII",
            listOf(R.drawable.uii_fh_depan, R.drawable.uii_fh_dalam)
        ),
        FBE(
            "Gedung Fakultas Bisnis dan Ekonomika UII", "Kampus Terpadu UII",
            listOf(R.drawable.uii_feb_depan)
        ),
        FK(
            "Ruang Kuliah Umum Fakultas Kedokteran UII", "Kampus Terpadu UII",
            listOf(R.drawable.uii_fk_depan, R.drawable.uii_fk_plang)
        ),
        REKTORAT(
            "Gedung Rektorat GBPH Prabuningrat UII", "Kampus Terpadu UII",
            listOf(R.drawable.uii_rektorat)
        ),
        BOULEVARD(
            "Boulevard Kampus Terpadu UII", "Kampus Terpadu UII",
            listOf(R.drawable.uii_kampus_terpadu_aerial, R.drawable.uii_pmb_banner)
        )
    }

    private val SKP = EventBenefit.SKP_SERTIFIKAT
    private val SNACK = EventBenefit.KONSUMSI
    private val HADIAH = EventBenefit.HADIAH
    private val MERCH = EventBenefit.MERCHANDISE
    private val MENTOR = EventBenefit.RELASI_MENTORING
    private val MODUL = EventBenefit.MATERI_MODUL

    private fun event(
        no: Int,
        title: String,
        category: EventCategory,
        dayOffset: Int,
        hour: Int,
        minute: Int = 0,
        venue: Venue,
        organizer: String,
        organizationId: String = "",
        quota: Int,
        registered: Int,
        skp: String = "2 SKP",
        about: String,
        benefits: List<EventBenefit>
    ): EventItem {
        require(dayOffset >= 1) { "Acara demo harus mulai besok, bukan hari ini" }
        return EventItem(
            id = "evt-demo-%02d".format(no),
            organizerId = "usr-panitia-other",
            title = title,
            category = category,
            dateTime = DeventraDates.dateTime(dayOffset, hour, minute),
            location = venue.location,
            organizer = organizer,
            statusLabel = if (registered >= quota) "Kuota Penuh" else "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = venue.photos[no % venue.photos.size],
            description = "$about\n\nBertempat di ${venue.location}, Kampus Terpadu UII, Jl. Kaliurang Km 14,5 " +
                "Yogyakarta. Terbuka untuk mahasiswa UII lintas fakultas. Daftar lewat Deventra dan tunjukkan " +
                "QR tiket digital kepada panitia saat check-in.",
            // Pendaftaran ditutup malam sebelum hari acara.
            registrationDeadline = DeventraDates.dateTime(dayOffset - 1, 23, 59),
            totalQuota = quota,
            registeredCount = registered.coerceAtMost(quota),
            dateBucket = if (dayOffset < 7) EventDateFilter.MINGGU_INI else EventDateFilter.BULAN_INI,
            locationArea = venue.area,
            skpPoints = skp,
            organizationId = organizationId,
            benefits = benefits
        )
    }

    val events: List<EventItem> = listOf(
        event(1, "Workshop Jetpack Compose untuk Pemula", EventCategory.WORKSHOP, 1, 9, venue = Venue.FTI_LAB,
            organizer = "Himpunan Mahasiswa Informatika (HMIF) UII", organizationId = "org-fti", quota = 60, registered = 38,
            about = "Praktik langsung membangun antarmuka aplikasi Android modern dengan Jetpack Compose: layout, state, dan navigasi antarlayar.",
            benefits = listOf(SKP, MODUL, SNACK)),
        event(2, "Seminar Perlindungan Data Pribadi di Era Digital", EventCategory.SEMINAR, 1, 13, venue = Venue.FH,
            organizer = "Lembaga Eksekutif Mahasiswa FH UII", organizationId = "org-fh", quota = 150, registered = 97,
            about = "Membahas hak-hak pemilik data, kewajiban penyelenggara sistem elektronik, dan cara mahasiswa melindungi data pribadinya di media sosial.",
            benefits = listOf(SKP, SNACK)),
        event(3, "Turnamen Bulu Tangkis Antar-Fakultas", EventCategory.KOMPETISI, 2, 8, venue = Venue.GOR,
            organizer = "UKM Bulu Tangkis UII", quota = 96, registered = 64, skp = "3 SKP",
            about = "Pertandingan ganda putra, ganda putri, dan ganda campuran antarfakultas dengan sistem gugur. Juara mendapat piala dan uang pembinaan.",
            benefits = listOf(SKP, HADIAH, MERCH)),
        event(4, "Kajian Tematik: Etika Bermedia Sosial", EventCategory.SEMINAR, 2, 16, venue = Venue.ULIL_ALBAB,
            organizer = "Takmir Masjid Ulil Albab UII", organizationId = "org-ulil-albab", quota = 300, registered = 142,
            about = "Kajian ba'da Ashar tentang adab menyebarkan informasi, menghindari hoaks, dan menjaga lisan di ruang digital menurut ajaran Islam.",
            benefits = listOf(SKP, SNACK)),
        event(5, "Talkshow Karier: Menembus Industri Teknologi", EventCategory.TALKSHOW, 3, 10, venue = Venue.KAHAR,
            organizer = "Direktorat Pengembangan Karier dan Alumni UII", quota = 400, registered = 286,
            about = "Alumni UII yang bekerja di perusahaan teknologi berbagi pengalaman menyiapkan CV, portofolio, dan menghadapi wawancara kerja.",
            benefits = listOf(SKP, MENTOR, SNACK)),
        event(6, "Pelatihan Penulisan Artikel Ilmiah Bereputasi", EventCategory.WORKSHOP, 3, 13, venue = Venue.PERPUSTAKAAN,
            organizer = "Perpustakaan Pusat UII", quota = 80, registered = 51,
            about = "Langkah menyusun artikel jurnal: memilih topik, menelusuri literatur, menulis abstrak, hingga memilih jurnal tujuan yang tepat.",
            benefits = listOf(SKP, MODUL)),
        event(7, "Donor Darah dan Cek Kesehatan Gratis", EventCategory.FESTIVAL, 4, 8, venue = Venue.FK,
            organizer = "Tim Bantuan Medis FK UII", organizationId = "org-fk", quota = 200, registered = 133, skp = "1 SKP",
            about = "Kegiatan donor darah bersama PMI serta pemeriksaan tekanan darah, gula darah, dan konsultasi kesehatan gratis untuk sivitas UII.",
            benefits = listOf(SKP, SNACK, MERCH)),
        event(8, "Lomba Debat Hukum Konstitusi", EventCategory.KOMPETISI, 4, 9, venue = Venue.FH,
            organizer = "Komunitas Peradilan Semu FH UII", organizationId = "org-fh", quota = 48, registered = 48, skp = "3 SKP",
            about = "Debat beregu tentang isu-isu ketatanegaraan aktual dengan juri dosen hukum tata negara. Setiap tim terdiri dari tiga mahasiswa.",
            benefits = listOf(SKP, HADIAH)),
        event(9, "Workshop Analisis Data dengan Python", EventCategory.WORKSHOP, 5, 9, venue = Venue.FTI_LAB,
            organizer = "Laboratorium Sains Data FTI UII", organizationId = "org-fti", quota = 60, registered = 44,
            about = "Mengolah dan memvisualisasikan data dengan pandas dan matplotlib, dilanjutkan studi kasus data akademik sederhana.",
            benefits = listOf(SKP, MODUL, SNACK)),
        event(10, "Seminar Literasi Keuangan Mahasiswa", EventCategory.SEMINAR, 5, 13, venue = Venue.FBE,
            organizer = "Himpunan Mahasiswa Akuntansi FBE UII", organizationId = "org-fbe", quota = 180, registered = 109,
            about = "Mengatur uang saku, menabung, mengenal investasi syariah yang aman, dan menghindari jebakan pinjaman online ilegal.",
            benefits = listOf(SKP, SNACK)),
        event(11, "Festival Kuliner Nusantara Mahasiswa", EventCategory.FESTIVAL, 6, 15, venue = Venue.BOULEVARD,
            organizer = "Dewan Permusyawaratan Mahasiswa (DPM) UII", quota = 500, registered = 212, skp = "1 SKP",
            about = "Bazar kuliner khas daerah dari paguyuban mahasiswa se-Nusantara, lengkap dengan panggung hiburan dan lomba memasak antarpaguyuban.",
            benefits = listOf(SKP, SNACK, HADIAH)),
        event(12, "Kompetisi Futsal Piala Rektor UII", EventCategory.KOMPETISI, 6, 8, venue = Venue.GOR,
            organizer = "UKM Futsal UII", quota = 160, registered = 128, skp = "3 SKP",
            about = "Turnamen futsal antarprogram studi memperebutkan Piala Rektor. Pertandingan babak penyisihan hingga final berlangsung dua hari.",
            benefits = listOf(SKP, HADIAH, MERCH)),
        event(13, "Talkshow Kesehatan Mental Mahasiswa", EventCategory.TALKSHOW, 7, 10, venue = Venue.KAHAR,
            organizer = "Unit Layanan Konseling UII", quota = 350, registered = 221,
            about = "Mengenali stres akademik, cara menjaga keseimbangan kuliah dan organisasi, serta kapan perlu mencari bantuan profesional.",
            benefits = listOf(SKP, SNACK)),
        event(14, "Workshop Desain UI/UX dengan Figma", EventCategory.WORKSHOP, 8, 9, venue = Venue.FTI_LAB,
            organizer = "Himpunan Mahasiswa Informatika (HMIF) UII", organizationId = "org-fti", quota = 60, registered = 60,
            about = "Dari riset pengguna sampai prototipe interaktif: peserta merancang satu alur aplikasi mobile menggunakan Figma.",
            benefits = listOf(SKP, MODUL, SNACK)),
        event(15, "Seminar Ekonomi Syariah dan Industri Halal", EventCategory.SEMINAR, 8, 13, venue = Venue.FBE,
            organizer = "Pusat Studi Ekonomi Islam FBE UII", organizationId = "org-fbe", quota = 200, registered = 118,
            about = "Peluang industri halal Indonesia, peran perbankan syariah, dan kesiapan lulusan ekonomi menghadapi kebutuhan pasar halal global.",
            benefits = listOf(SKP, SNACK, MODUL)),
        event(16, "Diskusi Buku Sejarah Peradaban Islam", EventCategory.SEMINAR, 9, 15, 30, venue = Venue.PERPUSTAKAAN,
            organizer = "Perpustakaan Pusat UII", quota = 120, registered = 67,
            about = "Diskusi buku tentang masa keemasan ilmu pengetahuan di dunia Islam dan pelajaran yang bisa diambil bagi kampus masa kini.",
            benefits = listOf(SKP, SNACK)),
        event(17, "Hackathon Solusi Kampus Hijau", EventCategory.KOMPETISI, 10, 8, venue = Venue.FTI,
            organizer = "Fakultas Teknologi Industri UII", organizationId = "org-fti", quota = 90, registered = 63, skp = "3 SKP",
            about = "Lomba 24 jam membuat purwarupa aplikasi atau alat untuk menghemat energi, air, dan mengurangi sampah di lingkungan kampus.",
            benefits = listOf(SKP, HADIAH, MENTOR, SNACK)),
        event(18, "Pelatihan Bantuan Hidup Dasar (BHD)", EventCategory.WORKSHOP, 10, 8, venue = Venue.FK,
            organizer = "Fakultas Kedokteran UII", organizationId = "org-fk", quota = 70, registered = 52,
            about = "Pelatihan resusitasi jantung paru (RJP) dan pertolongan pertama tersedak dengan manekin, dipandu dokter dan instruktur bersertifikat.",
            benefits = listOf(SKP, MODUL)),
        event(19, "Pentas Seni dan Musik Akustik Malam Minggu", EventCategory.SENI_BUDAYA, 11, 19, venue = Venue.BOULEVARD,
            organizer = "UKM Seni Musik UII", quota = 600, registered = 248, skp = "1 SKP",
            about = "Penampilan band akustik, puisi, dan teater mini dari UKM seni UII di panggung terbuka Boulevard kampus.",
            benefits = listOf(SKP, SNACK)),
        event(20, "Talkshow Kewirausahaan Mahasiswa", EventCategory.TALKSHOW, 12, 10, venue = Venue.FBE,
            organizer = "Inkubator Bisnis FBE UII", organizationId = "org-fbe", quota = 220, registered = 140,
            about = "Pengusaha muda alumni UII berbagi kisah memulai usaha sejak kuliah, mengelola modal kecil, dan memasarkan produk secara digital.",
            benefits = listOf(SKP, MENTOR, SNACK)),
        event(21, "Seminar Nasional Bangunan Tahan Gempa", EventCategory.SEMINAR, 12, 9, venue = Venue.KAHAR,
            organizer = "Himpunan Mahasiswa Teknik Sipil UII", quota = 300, registered = 176,
            about = "Membahas perencanaan struktur tahan gempa, material ramah lingkungan, dan pelajaran dari gempa-gempa besar di Indonesia.",
            benefits = listOf(SKP, SNACK, MODUL)),
        event(22, "Turnamen Basket 3x3 Mahasiswa", EventCategory.KOMPETISI, 13, 8, venue = Venue.GOR,
            organizer = "UKM Basket UII", quota = 72, registered = 50, skp = "3 SKP",
            about = "Kompetisi basket 3 lawan 3 kategori putra dan putri. Setiap tim berisi tiga pemain inti dan satu pemain cadangan.",
            benefits = listOf(SKP, HADIAH, MERCH)),
        event(23, "Kajian Fikih Muamalah Kontemporer", EventCategory.SEMINAR, 14, 16, venue = Venue.ULIL_ALBAB,
            organizer = "Takmir Masjid Ulil Albab UII", organizationId = "org-ulil-albab", quota = 300, registered = 119,
            about = "Hukum jual beli daring, dompet digital, dan paylater dalam tinjauan fikih muamalah, disertai sesi tanya jawab.",
            benefits = listOf(SKP, SNACK)),
        event(24, "Workshop Public Speaking dan Presentasi", EventCategory.WORKSHOP, 14, 13, venue = Venue.REKTORAT,
            organizer = "Lembaga Eksekutif Mahasiswa (LEM) UII", quota = 100, registered = 74,
            about = "Teknik membuka presentasi, mengatur napas dan intonasi, serta praktik tampil di depan forum dengan umpan balik langsung.",
            benefits = listOf(SKP, MODUL, SNACK)),
        event(25, "Lomba Karya Tulis Ilmiah Nasional", EventCategory.KOMPETISI, 15, 8, venue = Venue.PERPUSTAKAAN,
            organizer = "UKM Penalaran dan Riset UII", quota = 60, registered = 39, skp = "3 SKP",
            about = "Babak final presentasi karya tulis ilmiah bertema inovasi untuk Indonesia berkelanjutan di hadapan dewan juri.",
            benefits = listOf(SKP, HADIAH, MENTOR)),
        event(26, "Seminar Hukum Ketenagakerjaan bagi Fresh Graduate", EventCategory.SEMINAR, 16, 9, venue = Venue.FH,
            organizer = "Fakultas Hukum UII", organizationId = "org-fh", quota = 160, registered = 88,
            about = "Memahami kontrak kerja, hak cuti, upah lembur, dan masa percobaan agar lulusan baru tidak dirugikan saat mulai bekerja.",
            benefits = listOf(SKP, SNACK)),
        event(27, "Festival Film Pendek Mahasiswa", EventCategory.SENI_BUDAYA, 17, 18, 30, venue = Venue.KAHAR,
            organizer = "UKM Sinematografi UII", quota = 450, registered = 203, skp = "1 SKP",
            about = "Pemutaran dan penjurian film pendek karya mahasiswa, dilanjutkan diskusi bersama para sutradara muda.",
            benefits = listOf(SKP, HADIAH, SNACK)),
        event(28, "Workshop Dasar Cloud Computing dan DevOps", EventCategory.WORKSHOP, 18, 9, venue = Venue.FTI_LAB,
            organizer = "Himpunan Mahasiswa Informatika (HMIF) UII", organizationId = "org-fti", quota = 60, registered = 41,
            about = "Mengenal layanan cloud, kontainer Docker, dan alur CI/CD sederhana untuk menerbitkan aplikasi web secara otomatis.",
            benefits = listOf(SKP, MODUL, SNACK)),
        event(29, "Talkshow Studi Lanjut dan Beasiswa Luar Negeri", EventCategory.TALKSHOW, 19, 13, venue = Venue.REKTORAT,
            organizer = "Kantor Urusan Internasional UII", quota = 250, registered = 167,
            about = "Tips memilih kampus tujuan, menyiapkan tes bahasa, menulis esai beasiswa, dan pengalaman alumni yang kuliah di luar negeri.",
            benefits = listOf(SKP, MENTOR)),
        event(30, "Seminar Gizi Seimbang untuk Remaja", EventCategory.SEMINAR, 20, 9, venue = Venue.FK,
            organizer = "Fakultas Kedokteran UII", organizationId = "org-fk", quota = 150, registered = 72,
            about = "Pola makan sehat bagi mahasiswa sibuk, bahaya diet ekstrem, dan cara memilih jajanan yang tetap bergizi.",
            benefits = listOf(SKP, SNACK)),
        event(31, "Kompetisi Robotik Tingkat SMA/SMK", EventCategory.KOMPETISI, 21, 8, venue = Venue.GOR,
            organizer = "Tim Robotika UII", quota = 120, registered = 86, skp = "3 SKP",
            about = "Lomba robot line follower dan robot transporter untuk siswa SMA/SMK se-DIY dan Jawa Tengah, dengan mahasiswa UII sebagai panitia dan pendamping.",
            benefits = listOf(SKP, HADIAH, MERCH)),
        event(32, "Pelatihan Kepemimpinan Organisasi Mahasiswa", EventCategory.WORKSHOP, 22, 8, venue = Venue.REKTORAT,
            organizer = "Yayasan Badan Wakaf (YBW) UII", organizationId = "org-ybw", quota = 120, registered = 95,
            about = "Pelatihan manajemen organisasi, penyusunan program kerja, dan kepemimpinan berintegritas bagi pengurus lembaga kemahasiswaan.",
            benefits = listOf(SKP, MENTOR, SNACK)),
        event(33, "Tabligh Akbar dan Doa Bersama Sivitas UII", EventCategory.SEMINAR, 23, 19, 30, venue = Venue.ULIL_ALBAB,
            organizer = "Takmir Masjid Ulil Albab UII", organizationId = "org-ulil-albab", quota = 800, registered = 365,
            about = "Tausiyah tentang semangat menuntut ilmu dan doa bersama untuk kelancaran studi seluruh sivitas akademika UII.",
            benefits = listOf(SKP, SNACK)),
        event(34, "Seminar Pengenalan Pasar Modal Syariah", EventCategory.SEMINAR, 24, 13, venue = Venue.FBE,
            organizer = "Galeri Investasi Syariah FBE UII", organizationId = "org-fbe", quota = 180, registered = 131,
            about = "Mengenal saham syariah, reksa dana syariah, dan cara membuka rekening efek dengan modal kecil secara aman.",
            benefits = listOf(SKP, MODUL)),
        event(35, "Lomba Desain Poster Digital", EventCategory.KOMPETISI, 25, 9, venue = Venue.FTI,
            organizer = "UKM Desain Grafis UII", quota = 80, registered = 46, skp = "3 SKP",
            about = "Lomba desain poster bertema toleransi dan kampus inklusif. Karya terbaik dipamerkan di area publik Kampus Terpadu UII.",
            benefits = listOf(SKP, HADIAH)),
        event(36, "Talkshow Startup Digital dan Pendanaan", EventCategory.TALKSHOW, 26, 13, venue = Venue.FTI,
            organizer = "Fakultas Teknologi Industri UII", organizationId = "org-fti", quota = 250, registered = 158,
            about = "Membangun startup dari tugas kuliah: validasi ide, membentuk tim, dan mengenal pendanaan awal bagi rintisan mahasiswa.",
            benefits = listOf(SKP, MENTOR, SNACK)),
        event(37, "Workshop Fotografi Arsitektur Kampus", EventCategory.WORKSHOP, 27, 8, venue = Venue.BOULEVARD,
            organizer = "UKM Fotografi UII", quota = 50, registered = 33,
            about = "Teknik komposisi, perspektif, dan pencahayaan pagi untuk memotret bangunan, dilanjutkan hunting foto di sekitar kampus.",
            benefits = listOf(SKP, MODUL)),
        event(38, "Klinik Peradilan Semu (Moot Court)", EventCategory.WORKSHOP, 28, 9, venue = Venue.FH,
            organizer = "Komunitas Peradilan Semu FH UII", organizationId = "org-fh", quota = 60, registered = 37,
            about = "Simulasi persidangan perkara pidana: menyusun berkas dakwaan, pledoi, hingga praktik beracara di ruang sidang.",
            benefits = listOf(SKP, MODUL, MENTOR)),
        event(39, "Festival Budaya Daerah Mahasiswa UII", EventCategory.SENI_BUDAYA, 29, 15, venue = Venue.BOULEVARD,
            organizer = "Dewan Permusyawaratan Mahasiswa (DPM) UII", quota = 700, registered = 296, skp = "1 SKP",
            about = "Parade pakaian adat, tari daerah, dan pameran budaya dari paguyuban mahasiswa daerah yang berkuliah di UII.",
            benefits = listOf(SKP, SNACK, HADIAH)),
        event(40, "Turnamen Voli Antar-Angkatan", EventCategory.KOMPETISI, 30, 8, venue = Venue.GOR,
            organizer = "UKM Bola Voli UII", quota = 120, registered = 78, skp = "3 SKP",
            about = "Pertandingan bola voli indoor antarangkatan kategori putra dan putri dengan sistem setengah kompetisi.",
            benefits = listOf(SKP, HADIAH, MERCH)),
        event(41, "Seminar Kecerdasan Buatan untuk Layanan Kesehatan", EventCategory.SEMINAR, 32, 9, venue = Venue.KAHAR,
            organizer = "Kolaborasi FTI dan FK UII", organizationId = "org-fti", quota = 350, registered = 214,
            about = "Pemanfaatan AI untuk membaca citra medis, membantu diagnosis, dan tantangan etika data pasien dalam riset kesehatan.",
            benefits = listOf(SKP, SNACK, MODUL)),
        event(42, "Workshop Manajemen Waktu dan Produktivitas", EventCategory.WORKSHOP, 34, 13, venue = Venue.PERPUSTAKAAN,
            organizer = "Unit Layanan Konseling UII", quota = 90, registered = 58,
            about = "Membuat jadwal belajar realistis, teknik Pomodoro, dan mengatasi kebiasaan menunda tugas kuliah.",
            benefits = listOf(SKP, MODUL)),
        event(43, "Talkshow Perempuan dan Kepemimpinan", EventCategory.TALKSHOW, 36, 10, venue = Venue.KAHAR,
            organizer = "Lembaga Eksekutif Mahasiswa (LEM) UII", quota = 300, registered = 172,
            about = "Pemimpin perempuan dari kalangan akademisi dan profesional berbagi pengalaman memimpin organisasi dan tim kerja.",
            benefits = listOf(SKP, MENTOR, SNACK)),
        event(44, "Kompetisi Business Plan Mahasiswa", EventCategory.KOMPETISI, 38, 8, venue = Venue.FBE,
            organizer = "Inkubator Bisnis FBE UII", organizationId = "org-fbe", quota = 75, registered = 49, skp = "3 SKP",
            about = "Presentasi rencana bisnis di depan juri praktisi. Tim terbaik mendapat modal awal dan pendampingan inkubator selama tiga bulan.",
            benefits = listOf(SKP, HADIAH, MENTOR)),
        event(45, "Pelatihan Tahsin Al-Qur'an", EventCategory.WORKSHOP, 40, 16, venue = Venue.ULIL_ALBAB,
            organizer = "Takmir Masjid Ulil Albab UII", organizationId = "org-ulil-albab", quota = 100, registered = 81,
            about = "Memperbaiki bacaan Al-Qur'an: makharijul huruf, hukum tajwid dasar, dan praktik membaca bersama pembimbing.",
            benefits = listOf(SKP, MODUL)),
        event(46, "Seminar Etika Profesi Kedokteran", EventCategory.SEMINAR, 42, 9, venue = Venue.FK,
            organizer = "Fakultas Kedokteran UII", organizationId = "org-fk", quota = 200, registered = 126,
            about = "Prinsip etika kedokteran, kerahasiaan pasien, dan komunikasi efektif antara dokter dan pasien di era digital.",
            benefits = listOf(SKP, SNACK)),
        event(47, "Lomba Pemrograman Kompetitif", EventCategory.KOMPETISI, 44, 8, venue = Venue.FTI_LAB,
            organizer = "Himpunan Mahasiswa Informatika (HMIF) UII", organizationId = "org-fti", quota = 90, registered = 57, skp = "3 SKP",
            about = "Lomba memecahkan soal algoritma secara beregu dalam waktu lima jam, mengikuti format kompetisi pemrograman tingkat nasional.",
            benefits = listOf(SKP, HADIAH, MERCH)),
        event(48, "Festival Olahraga dan Fun Run Kampus", EventCategory.FESTIVAL, 46, 6, 30, venue = Venue.GOR,
            organizer = "Direktorat Kemahasiswaan UII", quota = 1000, registered = 534, skp = "1 SKP",
            about = "Lari santai 5 km mengelilingi Kampus Terpadu UII dengan titik start dan finish di GOR, dilanjutkan senam bersama dan undian doorprize.",
            benefits = listOf(SKP, MERCH, HADIAH, SNACK)),
        event(49, "Talkshow Inovasi Pengelolaan Sampah Kampus", EventCategory.TALKSHOW, 50, 13, venue = Venue.REKTORAT,
            organizer = "UKM Pecinta Lingkungan UII", quota = 200, registered = 93,
            about = "Program bank sampah, pengurangan plastik sekali pakai, dan peran mahasiswa menjadikan UII kampus yang lebih hijau.",
            benefits = listOf(SKP, SNACK)),
        event(50, "Expo Hasil Penelitian Mahasiswa UII", EventCategory.FESTIVAL, 55, 9, venue = Venue.KAHAR,
            organizer = "Direktorat Penelitian dan Pengabdian Masyarakat UII", quota = 600, registered = 277, skp = "2 SKP",
            about = "Pameran poster dan purwarupa hasil penelitian mahasiswa lintas fakultas, lengkap dengan sesi presentasi terbuka bagi pengunjung.",
            benefits = listOf(SKP, SNACK, MODUL))
    )
}
