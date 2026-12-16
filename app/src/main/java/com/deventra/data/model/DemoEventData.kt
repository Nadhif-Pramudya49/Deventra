package com.deventra.data.model

import com.deventra.R
import com.deventra.core.time.DeventraDates

/**
 * Menyediakan data acara contoh realistis dari lingkungan kampus UII sesuai desain Stitch.
 * Setiap acara menyertakan URL poster asli Stitch serta aset drawable lokal untuk fallback luring.
 */
object DemoEventRepository {

    val berandaCategories: List<EventCategory> = listOf(
        EventCategory.SEMUA,
        EventCategory.SEMINAR,
        EventCategory.WORKSHOP,
        EventCategory.KOMPETISI,
        EventCategory.SENI_BUDAYA
    )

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
        "Student Center UII",
        "Kampus Terpadu UII"
    )

    val featuredEvent = EventItem(
        id = "evt-featured-01",
        organizerId = "usr-panitia-01",
        title = "Seminar Nasional Teknologi dan Inovasi",
        category = EventCategory.SEMINAR,
        dateTime = DeventraDates.dateTime(3, 8, 30),
        location = "Auditorium Kahar Muzakir UII",
        organizer = "BEM Fakultas Teknologi Industri UII",
        statusLabel = "Unggulan",
        isFeatured = true,
        posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCixi6jVrOFWAFiB7pBuANwTueNeXzLiJagMv680Ik90t_4KiLNj-WY3DBnamwOAYX4kkxKDoxYMb9XXGw2wCCn1rpJvinZ5uvUlljlWs8OpYRRmPW1yWUG81wByLV57VZe1kKeuV7iZFvPC0s_Qa2oj3RgYc0upEPhg1z_7uKuAocjB1P8AqrAXcdTA6iSfjJTIGDQx6u8XmzriqGFXAb02LH9KpY05W-AQbaSm-Or",
        localImageRes = R.drawable.poster_seminar_nasional,
        description = "Seminar nasional tahunan Fakultas Teknologi Industri UII yang menghadirkan praktisi teknologi, peneliti kecerdasan buatan, dan alumni industri digital untuk membahas masa depan transformasi teknologi Indonesia serta inovasi berkelanjutan di lingkungan kampus.",
        registrationDeadline = DeventraDates.dateTime(1, 23, 59),
        totalQuota = 300,
        registeredCount = 245,
        priceLabel = "Gratis",
        dateBucket = EventDateFilter.MINGGU_INI,
        locationArea = "Auditorium Kahar Muzakir",
        skpPoints = "2 SKP"
    )

    val upcomingEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-upcoming-01",
            title = "Forum Kepemimpinan Mahasiswa",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(5, 9),
            location = "Gedung Kuliah Umum Prof. Sardjito",
            organizer = "LEM Universitas Islam Indonesia",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAbyQDCskXxzHHxgR-UpJZMiFdvTmeKD2eIzfX5HUKc-KnIshhY4q0hRp-LXBn3Yf8i58tyYBFC6_s55N72jqKKvevHdg2_ygawx0Tm9yYUJJAlnt2JxYfjlk3Rtyy6Qxn6CN3wyN5vuvJoOQZurh355BFz9qQbHev2KpLoAoV1C2pdyYWsCa2fLUKE-vHZ1E2qZ4MLTmRu_G3FQVbPsmClWGlLST2avnTxdymeRoVm",
            localImageRes = R.drawable.event_forum_kepemimpinan,
            description = "Forum strategis penguatan kapasitas kepemimpinan mahasiswa UII lintas fakultas bersama tokoh alumni nasional dan aktivis organisasi kemahasiswaan.",
            registrationDeadline = DeventraDates.dateTime(3, 23, 59),
            totalQuota = 220,
            registeredCount = 168,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.MINGGU_INI,
            locationArea = "Kampus Terpadu UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-other"
        ),
        EventItem(
            id = "evt-upcoming-02",
            title = "Simposium Riset & Karya Ilmiah",
            category = EventCategory.KOMPETISI,
            dateTime = DeventraDates.dateTime(9, 13),
            location = "Perpustakaan Pusat UII",
            organizer = "UKM Penalaran & Riset UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDq7siQpeaLDrMsoYPUPwMZviazPZ3KIP8c3AE3w0NLm8g1Krahu-NnAo4i-PGMkx0THhAQOejssvZj9ULa8I6--MeCMOfa2TFFjTaobmggWrF_sa44d3wdp27h1jbPPDQ23hMdOmuyhTuQqbIGflDEy4XjY9_KiJt4JA7GXlwFQ0023l97zhqmwvYSfvLD7pZmgJ7pPnsjPETsPVOBpV_tRJ6C03lXNcz7dn7FYuxq",
            localImageRes = R.drawable.event_simposium_riset,
            description = "Ajang presentasi poster ilmiah, diseminasi riset mahasiswa, serta klinik penyusunan artikel jurnal bereputasi dan PKM tingkat nasional.",
            registrationDeadline = DeventraDates.dateTime(7, 23, 59),
            totalQuota = 150,
            registeredCount = 92,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Kampus Terpadu UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-other"
        )
    )

    val popularEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-popular-01",
            organizerId = "usr-panitia-01",
            title = "Workshop Artificial Intelligence",
            category = EventCategory.WORKSHOP,
            dateTime = DeventraDates.dateTime(12, 9),
            location = "Lab Terpadu Fakultas Teknologi Industri UII",
            organizer = "Himpunan Mahasiswa Informatika UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAVSkFnqv68cvN80ZG4wsWeBDR0nOohEiygojWHDSssdIbyZqYSO__SIdniGj3snj0OQKRJUFFbKiUjhRLRMNqAHIrvRRaaGdfWkPkof6Yj9N3WE09A5Hkyp_VwLm9KvR5Fue1z1u_JulNdLNi9IeTgYMRIbbla6YfnXJYToSPZM3l2LTlDak7hbbX7DiSk9N2-6_RDWadYHimjbY3KFNz1-dOAVtB6XSf2ooBhTWMu",
            localImageRes = R.drawable.event_workshop_ai,
            description = "Pelatihan langsung membangun model pembelajaran mesin dan integrasi Generative AI untuk aplikasi mobile dan web menggunakan studi kasus nyata di kampus UII.",
            registrationDeadline = DeventraDates.dateTime(10, 21),
            totalQuota = 80,
            registeredCount = 64,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "2 SKP"
        )
    )

    val recommendedEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-rec-01",
            organizerId = "usr-panitia-01",
            title = "Pelatihan UI/UX Design",
            category = EventCategory.WORKSHOP,
            dateTime = DeventraDates.dateTime(16, 10),
            location = "Ruang Kreatif Student Center UII",
            organizer = "Komunitas Desain Digital UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuC2m5mgp8LHFEIDzVOItSwb8YyNeRpKL0VGVnltg5oLR57isuFr9sjURB8CxT0hXEvTRNlBvl255GbB-lTujpCJGvoruBkBfxnGQ4iNCSi3dv9Sev3LyaNqTvUyBwV_vy6ZeX7cBgWCWiEOBrJAmfN6EHolFqaCKCfNL9rLq8cWh3NbOprhnifEtbjfu9gBPwwHoSoZnvCLc7w0v1CSIEcaOWADvWSlsShcVx5mWJ-3",
            localImageRes = R.drawable.event_pelatihan_uiux,
            description = "Sesi praktik merancang sistem desain, wireframing, dan prototyping aplikasi mobile modern bersama praktisi Product Design alumni FTI UII.",
            registrationDeadline = DeventraDates.dateTime(14, 23, 59),
            totalQuota = 90,
            registeredCount = 58,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Student Center UII",
            skpPoints = "2 SKP"
        )
    )

    val exploreAdditionalEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-explore-01",
            organizerId = "usr-panitia-01",
            title = "Kompetisi Pemrograman Mahasiswa",
            category = EventCategory.KOMPETISI,
            dateTime = DeventraDates.dateTime(6, 9),
            location = "Gedung K.H. Mas Mansyur (FTI UII)",
            organizer = "HMTI & Informatika UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAi_jxaRf0njZ-M-upNTefp45l0TNigC5vuRm2aYJT7kNDaICdsLoT5p57H3ywkaIfXl9aKmEx01lZDzEhCHOMDK0Q7gmg-t_ornohzDRrFkHoEQrS97vGkIA-huF3wyIcLgIlhBYRkWgll9gFQH3BPUTdG0f67xwvcNaXSIl3yMOZGlQtnGrfcdSM48_gG5GrXBqq5eLpvZAmJL39vMyaDPbUoKRlEDggFNvNRVVqK",
            localImageRes = R.drawable.event_kompetisi_pemrograman,
            description = "Kompetisi algoritma dan pemrograman kompetitif tingkat universitas untuk mengasah logika pemecahan masalah, struktur data, dan kerja tim mahasiswa UII.",
            registrationDeadline = DeventraDates.dateTime(4, 23, 59),
            totalQuota = 100,
            registeredCount = 82,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.MINGGU_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "3 SKP"
        ),
        EventItem(
            id = "evt-explore-02",
            title = "Talkshow Karier Digital",
            category = EventCategory.TALKSHOW,
            dateTime = DeventraDates.dateTime(20, 13, 30),
            location = "Student Center UII",
            organizer = "Direktorat Pembinaan Kemahasiswaan UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCgGpbAtlrnfi8_LbEVJy8aDZsSQrBbXBB5ZZx_qDbrBI2bmkBccD6nWQ9LlPQJmiB5KYqKXt7n0IK8k4Hl65c-yjrvlTlXwFlmGIeYzbr3klSIBNbnnvNkIR-is5AWjCklmrZqvJnR1m5Ob4Ehg16u0_QBlFouYsunp86eZWZizXIcSUBrAjcx11pXxktTpCQ22yBk5cSWrM5gSsmvAp8C5bNLX6WN-oJo_wHuY_G1",
            localImageRes = R.drawable.event_talkshow_karier,
            description = "Diskusi interaktif mengenai persiapan karier di industri teknologi, penyusunan portofolio proyek kampus, serta kiat menghadapi wawancara teknis.",
            registrationDeadline = DeventraDates.dateTime(18, 23, 59),
            totalQuota = 250,
            registeredCount = 205,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Student Center UII",
            skpPoints = "1 SKP",
            organizerId = "usr-panitia-other"
        ),
        EventItem(
            id = "evt-explore-03",
            title = "Festival Seni dan Budaya UII",
            category = EventCategory.FESTIVAL,
            dateTime = DeventraDates.dateTime(26, 15),
            location = "Boulevard Kampus Terpadu UII",
            organizer = "UKM Seni & Budaya UII",
            statusLabel = "Tersedia",
            isFeatured = false,
            posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDt5NqHQfz_mwmHQaPifwz3g_sCyG_Q67x1lqbOOjmg5RpyxlvWYI88MPm1W1yT05pM-Kv8ZvbCeCNdIfH5uoPRmVbGqLv9gSVXDapICTNvtb2H0Byf48W9UR9XpWlkNV3ZPXRdubVSGvXUHfQhhHDMlpmeaB18YYqWNUmwFIzrQhlL1J4qdwWUv4DV_4XcK7ObeuebXq3Bint3uXAB3-ke8TNlpk-tu5fGGQYd0LCZ",
            localImageRes = R.drawable.event_festival_seni,
            description = "Pekan apresiasi seni, pameran karya kreatif mahasiswa, pertunjukan musik akustik, dan bazar kuliner UMKM binaan mahasiswa di Kampus Terpadu UII.",
            registrationDeadline = DeventraDates.dateTime(25, 18),
            totalQuota = 500,
            registeredCount = 380,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Kampus Terpadu UII",
            skpPoints = "1 SKP",
            organizerId = "usr-panitia-other"
        ),
        EventItem(
            id = "evt-explore-04",
            title = "Bedah Buku Kepemimpinan Islam",
            category = EventCategory.SEMINAR,
            dateTime = "Hari Ini • 15:30 WIB",
            location = "Auditorium Kahar Muzakir UII",
            organizer = "DPPAI Universitas Islam Indonesia",
            statusLabel = "Kuota Penuh",
            isFeatured = false,
            posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDZBqjPsToMTQzHBkvU8nU-knYTLck10IH3nVMP1MdrjlkNb5rD5bez4yLzNmE-weVi6ClR3iywMfRvxXF4bVXR91JGNlaJkM50NkcfikjQRXzLvo-5bI1lnn9dxagYs7aUiPBn9y0k_iOhN_gpYUrt533iFUtYLOLnDTWc9BQjN662YoTv-wzTF-0pOn-rqd4fGDgo3EpXkLSRc2eAjG5u_9a4Cb3nEOyY_1Wgc1I2",
            localImageRes = R.drawable.event_auditorium_uii,
            description = "Kajian dan bedah buku nilai-nilai kepemimpinan profetik di era transformasi digital bagi mahasiswa UII.",
            registrationDeadline = "Hari Ini • 13:00 WIB",
            totalQuota = 100,
            registeredCount = 100,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.HARI_INI,
            locationArea = "Auditorium Kahar Muzakir",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-other"
        )
    )

    val completedPastEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-past-01",
            organizerId = "usr-panitia-01",
            title = "Seminar Nasional Inovasi AI",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(-8, 9),
            location = "Auditorium Kahar Muzakir UII",
            organizer = "Fakultas Teknologi Industri UII",
            statusLabel = "Selesai",
            isFeatured = false,
            posterUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCixi6jVrOFWAFiB7pBuANwTueNeXzLiJagMv680Ik90t_4KiLNj-WY3DBnamwOAYX4kkxKDoxYMb9XXGw2wCCn1rpJvinZ5uvUlljlWs8OpYRRmPW1yWUG81wByLV57VZe1kKeuV7iZFvPC0s_Qa2oj3RgYc0upEPhg1z_7uKuAocjB1P8AqrAXcdTA6iSfjJTIGDQx6u8XmzriqGFXAb02LH9KpY05W-AQbaSm-Or",
            localImageRes = R.drawable.poster_seminar_nasional,
            description = "Seminar nasional mengenai implementasi kecerdasan buatan pada industri kreatif dan pendidikan tinggi.",
            registrationDeadline = DeventraDates.dateTime(-10, 23, 59),
            totalQuota = 250,
            registeredCount = 250,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Auditorium Kahar Muzakir",
            isCompleted = true,
            skpPoints = "2 SKP"
        ),
        EventItem(
            id = "evt-past-02",
            organizerId = "usr-panitia-01",
            title = "Workshop UI/UX Design Dasar",
            category = EventCategory.WORKSHOP,
            dateTime = DeventraDates.dateTime(-17, 13),
            location = "Gedung K.H. Mas Mansyur (FTI UII)",
            organizer = "HMTI Universitas Islam Indonesia",
            statusLabel = "Selesai",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.event_pelatihan_uiux,
            description = "Workshop pengenalan riset pengguna, wireframe, dan sistem desain antarmuka aplikasi Android.",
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
            title = "Forum Kepemimpinan Mahasiswa UII",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(-50, 8, 30),
            location = "Student Center UII",
            organizer = "LEM Universitas Islam Indonesia",
            statusLabel = "Selesai",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.event_forum_kepemimpinan,
            description = "Forum pengembangan kepemimpinan organisasi kemahasiswaan di Kampus Terpadu UII.",
            registrationDeadline = DeventraDates.dateTime(-52, 23, 59),
            totalQuota = 180,
            registeredCount = 165,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Student Center UII",
            isCompleted = true,
            skpPoints = "1 SKP"
        )
    )

    val organizerDraftAndReviewEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-org-draft-01",
            title = "Pelatihan Cloud Computing UII",
            category = EventCategory.WORKSHOP,
            dateTime = DeventraDates.dateTime(40, 9),
            location = "Lab Komputasi FTI UII",
            organizer = "BEM Fakultas Teknologi Industri UII",
            statusLabel = "Draf",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.event_workshop_ai,
            description = "Draf agenda pelatihan arsitektur cloud native untuk mahasiswa Teknik Informatika dan Teknik Industri UII.",
            registrationDeadline = DeventraDates.dateTime(38, 23, 59),
            totalQuota = 120,
            registeredCount = 0,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-01",
            publishStatus = EventPublishStatus.DRAF
        ),
        EventItem(
            id = "evt-org-review-01",
            title = "Simposium Keamanan Siber Kampus",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(45, 9),
            location = "Auditorium FTI UII",
            organizer = "BEM Fakultas Teknologi Industri UII",
            statusLabel = "Menunggu Tinjauan",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.event_auditorium_uii,
            description = "Simposium penguatan keamanan sistem informasi kampus dan kesadaran privasi data mahasiswa.",
            registrationDeadline = DeventraDates.dateTime(43, 23, 59),
            totalQuota = 150,
            registeredCount = 0,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-01",
            publishStatus = EventPublishStatus.MENUNGGU_TINJAUAN
        )
    )

    val adminModerationSeedEvents: List<EventItem> = listOf(
        EventItem(
            id = "evt-admin-review-02",
            title = "Kompetisi Inovasi Digital Mahasiswa UII",
            category = EventCategory.KOMPETISI,
            dateTime = DeventraDates.dateTime(60, 8),
            location = "Gedung K.H. Mas Mansyur (FTI UII)",
            organizer = "LEM FTI UII",
            statusLabel = "Menunggu Tinjauan",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.event_kompetisi_pemrograman,
            description = "Kompetisi pengembangan solusi perangkat lunak dan kecerdasan buatan tingkat mahasiswa UII dengan juri praktisi industri.",
            registrationDeadline = DeventraDates.dateTime(55, 23, 59),
            totalQuota = 100,
            registeredCount = 0,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Gedung FTI UII",
            skpPoints = "3 SKP",
            organizerId = "usr-panitia-other",
            publishStatus = EventPublishStatus.MENUNGGU_TINJAUAN,
            submittedAt = DeventraDates.shortDateTime(-4, 9, 40)
        ),
        EventItem(
            id = "evt-admin-rejected-01",
            title = "Simposium Ekonomi Syariah Mahasiswa",
            category = EventCategory.SEMINAR,
            dateTime = DeventraDates.dateTime(50, 9),
            location = "Aula FBE UII, Condongcatur",
            organizer = "KSEI UII",
            statusLabel = "Ditolak",
            isFeatured = false,
            posterUrl = null,
            localImageRes = R.drawable.event_auditorium_uii,
            description = "Simposium ekonomi syariah dan keuangan inklusif mahasiswa Fakultas Bisnis dan Ekonomika UII.",
            registrationDeadline = DeventraDates.dateTime(47, 23, 59),
            totalQuota = 150,
            registeredCount = 0,
            priceLabel = "Gratis",
            dateBucket = EventDateFilter.BULAN_INI,
            locationArea = "Kampus Terpadu UII",
            skpPoints = "2 SKP",
            organizerId = "usr-panitia-other",
            publishStatus = EventPublishStatus.DITOLAK,
            moderationNotes = "Lampirkan surat rekomendasi resmi dari Fakultas Bisnis dan Ekonomika UII.",
            submittedAt = DeventraDates.shortDateTime(-7, 11, 15),
            moderatedBy = "Admin Kemahasiswaan",
            moderatedAt = DeventraDates.shortDateTime(-6, 14, 20)
        )
    )

    val allActiveEvents: List<EventItem>
        get() = listOf(featuredEvent) +
            upcomingEvents +
            popularEvents +
            recommendedEvents +
            exploreAdditionalEvents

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
