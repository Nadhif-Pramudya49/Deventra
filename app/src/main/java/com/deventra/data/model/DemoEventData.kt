package com.deventra.data.model

import com.deventra.R
import com.deventra.core.time.DeventraDates

/**
 * Menyediakan data acara realistis dari ekosistem kegiatan kampus Universitas Islam Indonesia (UII).
 * Seluruh gambar bawaan menggunakan foto asli gedung dan kegiatan Kampus Terpadu UII tanpa aset AI generatif.
 */
object DemoEventRepository {

    val exploreCategories: List<EventCategory> = listOf(
        EventCategory.SEMUA,
        EventCategory.SEMINAR,
        EventCategory.WORKSHOP,
        EventCategory.KOMPETISI,
        EventCategory.TALKSHOW,
        EventCategory.FESTIVAL
    )

    val exploreLocationFilters: List<String> = listOf(
        "Semua Lokasi",
        "Auditorium Kahar Muzakir",
        "Gedung FTI UII",
        "GOR Ki Bagoes Hadikoesoemo",
        "Masjid Ulil Albab UII",
        "Kampus Terpadu UII"
    )

    val featuredEvent = EventItem(
        id = "evt-featured-01",
        organizerId = "usr-panitia-01",
        title = "Seminar Nasional Teknologi dan Inovasi",
        category = EventCategory.SEMINAR,
        dateTime = DeventraDates.dateTime(0, 8, 30),
        location = "Auditorium Prof. K.H. Abdul Kahar Muzakkir UII",
        organizer = "Panitia Mahasiswa FTI UII",
        statusLabel = "Unggulan",
        isFeatured = true,
        posterUrl = null,
        localImageRes = R.drawable.uii_auditorium_kahar_muzakkir,
        description = "Seminar nasional unggulan Universitas Islam Indonesia di Auditorium Prof. K.H. Abdul Kahar Muzakkir yang mempertemukan akademisi, peneliti kecerdasan buatan, arsitek sistem cloud, dan alumni industri teknologi nasional.\n\nAgenda utama meliputi sesi Keynote tentang kedaulatan digital Indonesia, panel diskusi kolaborasi riset kampus–industri, sesi tanya jawab interaktif, serta pameran purwarupa inovasi mahasiswa lintas fakultas. Tersedia ruang auditorium utama berkapasitas besar, sertifikat resmi, dan pengakuan 2 SKP.",
        registrationDeadline = DeventraDates.dateTime(0, 23, 59),
        totalQuota = 300,
        registeredCount = 245,
        priceLabel = "Gratis",
        dateBucket = EventDateFilter.HARI_INI,
        locationArea = "Auditorium Kahar Muzakir",
        skpPoints = "2 SKP",
        organizationId = "org-fti",
        benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.KONSUMSI, EventBenefit.MATERI_MODUL, EventBenefit.RELASI_MENTORING)
    )

    val upcomingEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-upcoming-01",
            title = "Kuliah Umum YBW UII Leadership Academy",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(0, 9),
            location = "Gedung Rektorat GBPH Prabuningrat & FH UII",
            organizer = "Yayasan Badan Wakaf (YBW) UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.poster_leadership_academy,
            description = "Kuliah umum dalam rangkaian YBW UII Leadership Academy, program pengembangan kepemimpinan mahasiswa yang diselenggarakan Yayasan Badan Wakaf (YBW) UII.\n\nSesi ini menghadirkan dua narasumber utama yang membahas kepemimpinan berintegritas dan amanah berlandaskan nilai-nilai Islam, dilanjutkan tanya jawab interaktif. Terbuka untuk mahasiswa UII lintas fakultas.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 220,
            registeredCount = 168,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Kampus Terpadu UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-other",
            organizationId = "org-ybw",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.KONSUMSI, EventBenefit.RELASI_MENTORING)
        ),
        EventItem(
            id = "evt-upcoming-02",
            title = "Simposium Riset & Karya Ilmiah Nasional UII",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(0, 13),
            location = "Perpustakaan Pusat (Gedung Moh. Hatta) UII",
            organizer = "UKM Penalaran & Riset UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_perpustakaan,
            description = "Ajang presentasi poster ilmiah, diseminasi riset mahasiswa, serta klinik penyusunan artikel jurnal bereputasi dan proposal Program Kreativitas Mahasiswa (PKM) di Gedung Perpustakaan Pusat Moh. Hatta UII.\n\nDilengkapi sesi pendampingan metodologi oleh reviewer nasional, penelusuran literatur ilmiah, serta kompetisi paper terbaik lintas klaster saintek dan soshum.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 150,
            registeredCount = 92,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Kampus Terpadu UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-other",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.MATERI_MODUL, EventBenefit.HADIAH)
        ),
        // Acara asli UII: tanggalnya tetap (tidak mengikuti hari ini).
        EventItem(
            id = "evt-upcoming-03",
            title = "Ngaji bareng Gus Baha",
            category = EventCategory.SEMINAR,
            dateTime = "4 Januari 2027 • 08:30 WIB - 12:00 WIB",
            location = "Auditorium Prof. K.H. Abdul Kahar Muzakkir UII",
            organizer = "Universitas Islam Indonesia & Pusat Studi Al-Qur'an",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.poster_ngaji_gus_baha,
            description = "Ngaji bareng K.H. Ahmad Baha'uddin Nursalim (Gus Baha) dan Dr. M. Quraish Shihab, Lc., M.A. dengan tema \"Al-Qur'an Sumber Harapan Sepanjang Zaman\".\n\nAcara berlangsung pukul 08.30–12.00 WIB di Auditorium Prof. K.H. Abdul Kahar Muzakkir, Kampus Terpadu UII, Jl. Kaliurang Km. 14,5 Yogyakarta, dan terbuka untuk umum. Siaran langsung tersedia di uii.id/ngajibarengUII.",
            registrationDeadline = "3 Januari 2027 • 23:59 WIB",
            totalQuota = 500,
            registeredCount = 320,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Auditorium Kahar Muzakir",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-01",
            organizationId = "org-ulil-albab",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.KONSUMSI)
        ),
        EventItem(
            id = "evt-upcoming-04",
            title = "Pelatihan Akademik Python & Docker",
            category = EventCategory.WORKSHOP,
            dateTime = "29 Desember 2026 • 09:00 WIB",
            location = "Lab. IF 4.1 & 4.2, Gedung K.H. Mas Mansur (FTI UII)",
            organizer = "Himpunan Mahasiswa Informatika (HMIF) UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.poster_pelatihan_python_docker,
            description = "Pelatihan akademik untuk mahasiswa Informatika UII, dimulai pukul 09.00 WIB sampai selesai dan gratis.\n\nKetentuan peserta:\n1. Pelatihan Python untuk mahasiswa semester 1 di Lab. IF 4.1.\n2. Pelatihan Docker untuk mahasiswa semester 3 di Lab. IF 4.2.",
            registrationDeadline = "28 Desember 2026 • 23:59 WIB",
            totalQuota = 80,
            registeredCount = 0,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-01",
            organizationId = "org-fti",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.MATERI_MODUL, EventBenefit.RELASI_MENTORING)
        ),
        EventItem(
            id = "evt-upcoming-05",
            title = "Informatics Expo 2026 Vol. 2",
            category = EventCategory.FESTIVAL,
            dateTime = "7 Januari 2027 • 08:00 WIB - 15:00 WIB",
            location = "Auditorium Prof. K.H. Abdul Kahar Muzakkir UII",
            organizer = "Informatika UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.poster_informatics_expo,
            description = "Informatics Expo 2026 Vol. 2 mengusung tema \"A Space for Ideas and Innovation\" dan terbuka untuk umum pukul 08.00–15.00 WIB.\n\nRangkaian acara meliputi pameran karya mahasiswa Informatika, kompetisi e-sports, merchandise Informatics gratis, serta photobooth eksklusif.",
            registrationDeadline = "6 Januari 2027 • 23:59 WIB",
            totalQuota = 500,
            registeredCount = 0,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Auditorium Kahar Muzakir",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-01",
            organizationId = "org-fti",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.MERCHANDISE, EventBenefit.HADIAH, EventBenefit.KONSUMSI)
        )
    )

    val popularEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-popular-01",
            organizerId = "usr-panitia-01",
            title = "Seminar & Workshop Cyber Security dan AI",
            category = EventCategory.WORKSHOP,
            dateTime = DeventraDates.dateTime(0, 9),
            location = "Auditorium FTI Lantai 2, Gedung K.H. Mas Mansur UII",
            organizer = "Himpunan Mahasiswa Informatika (HMIF) UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_fti_depan,
            description = "Seminar dan praktik intensif keamanan siber modern serta penerapan kecerdasan buatan yang digelar di Auditorium FTI Lantai 2, Gedung K.H. Mas Mansur UII.\n\nMateri mencakup pengujian kerentanan aplikasi web dan mobile berbasis standar OWASP, teknik mitigasi kebocoran data, simulasi deteksi intrusi jaringan, hingga pemanfaatan AI secara aman. Peserta dibimbing langsung oleh praktisi Red Team industri dan dosen Jurusan Informatika FTI UII.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 120,
            registeredCount = 86,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "2 SKP",
            organizationId = "org-fti",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.MATERI_MODUL, EventBenefit.KONSUMSI)
        )
    )

    val recommendedEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-rec-01",
            organizerId = "usr-panitia-01",
            title = "Pelatihan UI/UX Design & Mobile Prototyping",
            category = EventCategory.WORKSHOP,
            dateTime = DeventraDates.dateTime(0, 10),
            location = "Ruang Studio Desain, Gedung K.H. Mas Mansur (FTI UII)",
            organizer = "Komunitas Desain Digital & Informatics UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_fti_plang,
            description = "Kelas praktik merancang design system, riset pengalaman pengguna, wireframing, dan interactive prototyping aplikasi Android menggunakan studi kasus produk nyata di lingkungan FTI UII.\n\nSetiap peserta membawa pulang portofolio studi kasus terstruktur beserta feedback langsung dari alumni Product Designer UII.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 90,
            registeredCount = 58,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "2 SKP",
            organizationId = "org-fti",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.MATERI_MODUL, EventBenefit.RELASI_MENTORING)
        )
    )

    val exploreAdditionalEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-explore-01",
            organizerId = "usr-panitia-01",
            title = "Kompetisi Pemrograman & Capture The Flag FTI UII",
            category = EventCategory.KOMPETISI,
            dateTime = DeventraDates.dateTime(0, 9),
            location = "Gedung K.H. Mas Mansur (FTI UII)",
            organizer = "HMIF & HMTI Fakultas Teknologi Industri UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_fti_drone,
            description = "Kompetisi pemecahan masalah algoritmik dan tantangan keamanan siber Capture The Flag (CTF) tingkat universitas di kompleks Gedung FTI UII.\n\nMenguji penguasaan struktur data, efisiensi algoritma, analisis forensik digital, serta kekompakan tim dengan hadiah pembinaan dan 3 SKP prestasi.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 100,
            registeredCount = 82,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "3 SKP",
            organizationId = "org-fti",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.HADIAH, EventBenefit.MERCHANDISE)
        ),
        EventItem(
            id = "evt-explore-02",
            title = "Talkshow Karier Digital & Ekonomi Kreatif FBE UII",
            category = EventCategory.TALKSHOW,
            dateTime = DeventraDates.dateTime(0, 13, 30),
            location = "Hall Utama Fakultas Bisnis dan Ekonomika (FBE UII)",
            organizer = "Panitia Mahasiswa FBE UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_feb_depan,
            description = "Diskusi interaktif mengenai peluang karier di ekosistem bisnis digital, manajemen produk, pemasaran berbasis data, serta penyusunan portofolio profesional bagi mahasiswa FBE dan seluruh sivitas UII.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 250,
            registeredCount = 205,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Kampus Terpadu UII",
            skpPoints = "1 SKP",
            organizerId = "usr-panitia-other",
            organizationId = "org-fbe",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.RELASI_MENTORING, EventBenefit.KONSUMSI)
        ),
        EventItem(
            id = "evt-explore-03",
            title = "Pekan Milad, Open House PMB & Festival Budaya UII",
            category = EventCategory.FESTIVAL,
            dateTime = DeventraDates.dateTime(0, 15),
            location = "Boulevard Kampus Terpadu Universitas Islam Indonesia",
            organizer = "UKM Seni Budaya & Direktorat Pemasaran UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_kampus_terpadu_aerial,
            description = "Perayaan semarak Kampus Terpadu UII yang menggabungkan pameran program studi & informasi PMB, pentas seni mahasiswa, bazar kewirausahaan muda, serta tur pengenalan fasilitas gedung di sepanjang Boulevard UII.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 500,
            registeredCount = 380,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Kampus Terpadu UII",
            skpPoints = "1 SKP",
            organizerId = "usr-panitia-other",
            organizationId = "org-ybw",
            benefits = listOf(EventBenefit.KONSUMSI, EventBenefit.HADIAH, EventBenefit.MERCHANDISE)
        ),
        EventItem(
            id = "evt-explore-04",
            title = "Bedah Buku Kepemimpinan Islam & Etika Digital",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(0, 15, 30),
            location = "Masjid Ulil Albab Kampus Terpadu UII",
            organizer = "Takmir Masjid Ulil Albab & DPPAI UII",
            statusLabel = "Kuota Penuh",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_ulil_albab_depan,
            description = "Kajian ilmiah dan bedah buku mengenai nilai-nilai kepemimpinan profetik, amanah keilmuan, dan etika bermedia sosial bagi generasi muda muslim di ruang utama Masjid Ulil Albab UII.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 100,
            registeredCount = 100,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Masjid Ulil Albab UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-other",
            organizationId = "org-ulil-albab",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.KONSUMSI)
        ),
        EventItem(
            id = "evt-explore-05",
            organizerId = "usr-panitia-01",
            title = "Turnamen Futsal Piala Rektor & Campus League UII",
            category = EventCategory.KOMPETISI,
            dateTime = DeventraDates.dateTime(0, 14, 0),
            location = "GOR Ki Bagoes Hadikoesoemo Kampus Terpadu UII",
            organizer = "UKM Olahraga UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_gor_acara,
            description = "Turnamen futsal resmi antarfakultas dan undangan antaruniversitas yang berlangsung di lapangan parket indoor berstandar nasional GOR Ki Bagoes Hadikoesoemo Kampus Terpadu UII.\n\nDilengkapi wasit bersertifikat asosiasi, tribun suporter bertingkat yang tertib, pos tim medis siaga, siaran langsung skor pertandingan, serta perebutan Piala Bergilir Rektor UII dan medali juara.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 320,
            registeredCount = 264,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "GOR Ki Bagoes Hadikoesoemo",
            skpPoints = "2 SKP",
            benefits = listOf(EventBenefit.HADIAH, EventBenefit.MERCHANDISE, EventBenefit.KONSUMSI)
        ),
        EventItem(
            id = "evt-explore-06",
            organizerId = "usr-panitia-other",
            title = "Seminar Nasional Kesehatan Mental & Gizi Mahasiswa UII",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(0, 10, 30),
            location = "Auditorium Gedung Fakultas Kedokteran UII",
            organizer = "Panitia Mahasiswa FK UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_fk_depan,
            description = "Seminar kesehatan promotif–preventif bersama dokter spesialis dan psikolog klinis Fakultas Kedokteran UII untuk membantu mahasiswa menjaga keseimbangan kesehatan mental, manajemen stres akademik, serta pola gizi seimbang di masa perkuliahan.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 180,
            registeredCount = 132,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Kampus Terpadu UII",
            skpPoints = "2 SKP",
            organizationId = "org-fk",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.KONSUMSI, EventBenefit.MATERI_MODUL)
        ),
        EventItem(
            id = "evt-explore-07",
            organizerId = "usr-panitia-other",
            title = "Kuliah Umum Perlindungan Data Pribadi & Hukum Siber",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(0, 13, 0),
            location = "Auditorium Utama Fakultas Hukum UII",
            organizer = "Panitia Mahasiswa FH UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_fh_depan,
            description = "Kuliah umum bersama pakar hukum siber dan praktisi regulasi digital di Gedung Fakultas Hukum UII yang membedah Undang-Undang Pelindungan Data Pribadi (UU PDP), etika kecerdasan buatan, serta mekanisme penyelesaian sengketa transaksi elektronik.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 240,
            registeredCount = 185,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Kampus Terpadu UII",
            skpPoints = "2 SKP",
            organizationId = "org-fh",
            benefits = listOf(EventBenefit.SKP_SERTIFIKAT, EventBenefit.MATERI_MODUL, EventBenefit.RELASI_MENTORING)
        )
    )

    val completedPastEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-past-01",
            organizerId = "usr-panitia-01",
            title = "Seminar Nasional Inovasi AI",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(-8, 9),
            location = "Auditorium Prof. K.H. Abdul Kahar Muzakkir UII",
            organizer = "Fakultas Teknologi Industri UII",
            statusLabel = "Selesai",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_auditorium_kahar_muzakkir,
            description = "Seminar nasional mengenai implementasi kecerdasan buatan pada industri kreatif dan pendidikan tinggi di Auditorium Kahar Muzakkir UII.",
            registrationDeadline = DeventraDates.dateTime(-10, 23, 59),
            totalQuota = 250,
            registeredCount = 250,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Auditorium Kahar Muzakir",
            isCompleted = true,
            skpPoints = "2 SKP",
            organizationId = "org-fti"
        ),
        EventItem(
            id = "evt-past-02",
            organizerId = "usr-panitia-01",
            title = "Workshop UI/UX Design Dasar",
            category = EventCategory.WORKSHOP,
            dateTime = DeventraDates.dateTime(-17, 13),
            location = "Gedung K.H. Mas Mansur (FTI UII)",
            organizer = "HMTI Universitas Islam Indonesia",
            statusLabel = "Selesai",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_fti_plang,
            description = "Workshop pengenalan riset pengguna, wireframe, dan sistem desain antarmuka aplikasi Android di Gedung FTI UII.",
            registrationDeadline = DeventraDates.dateTime(-19, 23, 59),
            totalQuota = 80,
            registeredCount = 78,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Gedung FTI UII",
            isCompleted = true,
            skpPoints = "2 SKP"
        ),
        EventItem(
            id = "evt-past-03",
            organizerId = "usr-panitia-01",
            title = "Kuliah Umum YBW UII Leadership Academy (Sesi Perdana)",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(-50, 8, 30),
            location = "Gedung Rektorat GBPH Prabuningrat UII",
            organizer = "Yayasan Badan Wakaf (YBW) UII",
            statusLabel = "Selesai",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.poster_leadership_academy,
            description = "Sesi perdana kuliah umum YBW UII Leadership Academy yang membuka rangkaian program pengembangan kepemimpinan mahasiswa UII bersama dua narasumber utama.",
            registrationDeadline = DeventraDates.dateTime(-52, 23, 59),
            totalQuota = 180,
            registeredCount = 165,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Kampus Terpadu UII",
            isCompleted = true,
            skpPoints = "1 SKP",
            organizationId = "org-ybw"
        )
    )

    val organizerDraftAndReviewEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-org-draft-01",
            title = "Pelatihan Cloud Computing UII",
            category = EventCategory.WORKSHOP,
            dateTime = DeventraDates.dateTime(0, 9),
            location = "Lab Komputasi FTI Lantai 2, Gedung K.H. Mas Mansur UII",
            organizer = "Panitia Mahasiswa FTI UII",
            statusLabel = "Draf",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_fti_depan,
            description = "Draf agenda pelatihan arsitektur cloud native dan containerization untuk mahasiswa Teknik Informatika dan Teknik Industri UII.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 120,
            registeredCount = 0,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-01",
            publishStatus = EventPublishStatus.DRAF,
            organizationId = "org-fti"
        ),
        EventItem(
            id = "evt-org-review-01",
            title = "Simposium Keamanan Siber Kampus",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(0, 9),
            location = "Auditorium FTI Lantai 2 UII",
            organizer = "Panitia Mahasiswa FTI UII",
            statusLabel = "Menunggu Tinjauan",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_fti_drone,
            description = "Simposium penguatan keamanan sistem informasi kampus, audit jaringan, dan kesadaran privasi data mahasiswa.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 150,
            registeredCount = 0,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-01",
            publishStatus = EventPublishStatus.MENUNGGU_TINJAUAN,
            organizationId = "org-fti"
        )
    )

    val adminModerationSeedEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-admin-review-02",
            title = "Kompetisi Inovasi Digital Mahasiswa UII",
            category = EventCategory.KOMPETISI,
            dateTime = DeventraDates.dateTime(0, 8),
            location = "Gedung K.H. Mas Mansur (FTI UII)",
            organizer = "Panitia Mahasiswa FTI UII",
            statusLabel = "Menunggu Tinjauan",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_fti_drone,
            description = "Kompetisi pengembangan solusi perangkat lunak dan kecerdasan buatan tingkat mahasiswa UII dengan juri praktisi industri.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 100,
            registeredCount = 0,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "3 SKP",
            organizerId = "usr-panitia-other",
            publishStatus = EventPublishStatus.MENUNGGU_TINJAUAN,
            submittedAt = DeventraDates.shortDateTime(-4, 9, 40),
            organizationId = "org-fti"
        ),
        EventItem(
            id = "evt-admin-rejected-01",
            title = "Simposium Ekonomi Syariah Mahasiswa",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(0, 9),
            location = "Aula Fakultas Bisnis dan Ekonomika (FBE UII)",
            organizer = "KSEI UII",
            statusLabel = "Ditolak",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.uii_feb_depan,
            description = "Simposium ekonomi syariah dan keuangan inklusif mahasiswa Fakultas Bisnis dan Ekonomika UII.",
            registrationDeadline = DeventraDates.dateTime(0, 23, 59),
            totalQuota = 150,
            registeredCount = 0,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Kampus Terpadu UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-other",
            publishStatus = EventPublishStatus.DITOLAK,
            moderationNotes = "Lampirkan surat rekomendasi resmi dari Fakultas Bisnis dan Ekonomika UII.",
            submittedAt = DeventraDates.shortDateTime(-7, 11, 15),
            moderatedBy = "Admin Kemahasiswaan",
            moderatedAt = DeventraDates.shortDateTime(-6, 14, 20),
            organizationId = "org-fbe"
        )
    )

    val allActiveEvents: List<EventItem>
        get() = listOf(featuredEvent) +
            upcomingEvents +
            popularEvents +
            recommendedEvents +
            exploreAdditionalEvents +
            DemoUpcomingEvents.events

    val allOrganizerSeedEvents: List<EventItem>
        get() = (allActiveEvents + organizerDraftAndReviewEvents + adminModerationSeedEvents + completedPastEvents)
            .distinctBy { it.id }

    val allEvents: List<EventItem>
        get() = allActiveEvents + completedPastEvents

    fun findById(eventId: String): EventItem? {
        return allOrganizerSeedEvents.firstOrNull { it.id == eventId }
    }
}

/** Kode tiket demo selalu memakai tahun berjalan, mis. "DEV-2026-88421". */
object DemoTicketCodes {
    fun code(serial: Int): String = "DEV-${DeventraDates.currentYear()}-$serial"
}
