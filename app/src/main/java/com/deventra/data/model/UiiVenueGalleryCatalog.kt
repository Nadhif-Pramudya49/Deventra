package com.deventra.data.model

import androidx.annotation.DrawableRes
import com.deventra.R

data class VenueGalleryPhoto(
    @param:DrawableRes val imageRes: Int,
    val buildingTag: String,
    val caption: String
)

/**
 * Katalog galeri foto asli gedung-gedung Kampus Terpadu UII untuk memperkaya halaman Detail Acara.
 * Pemilihan galeri dipetakan berdasarkan ID acara maupun lokasi gedung agar acara baru buatan
 * panitia juga otomatis menampilkan foto gedung UII yang relevan.
 */
object UiiVenueGalleryCatalog {

    private val gorGallery = listOf(
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_gor_acara,
            buildingTag = "GOR Ki Bagoes Hadikoesoemo",
            caption = "Suasana tribun penonton saat pertandingan resmi berlangsung di GOR UII."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_gor_depan,
            buildingTag = "Fasad Utama GOR UII",
            caption = "Tampak depan Gedung Olahraga Ki Bagoes Hadikoesoemo Kampus Terpadu UII."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_gor_dalam_1,
            buildingTag = "Arena Lapangan Indoor",
            caption = "Area lapangan indoor luas berstandar kompetisi dengan pencahayaan penuh."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_gor_dalam_2,
            buildingTag = "Lapangan Parket Futsal & Basket",
            caption = "Lapangan parket futsal dan basket beserta tribun bertingkat untuk suporter."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_gor_drone,
            buildingTag = "Tampak Udara GOR UII",
            caption = "Pemandangan udara kawasan GOR Ki Bagoes Hadikoesoemo di Kampus Terpadu UII."
        )
    )

    private val ftiGallery = listOf(
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_fti_depan,
            buildingTag = "Gedung K.H. Mas Mansur (FTI)",
            caption = "Fasad utama Gedung Fakultas Teknologi Industri UII menuju Auditorium FTI Lantai 2."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_fti_drone,
            buildingTag = "Kompleks Gedung FTI UII",
            caption = "Tampak udara gedung perkuliahan, laboratorium terpadu, dan auditorium FTI UII."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_fti_plang,
            buildingTag = "Penanda Fakultas Teknologi Industri",
            caption = "Akses utama jurusan Teknik Informatika, Teknik Industri, dan fasilitas FTI UII."
        )
    )

    private val kaharMuzakkirGallery = listOf(
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_auditorium_kahar_muzakkir,
            buildingTag = "Auditorium Kahar Muzakkir",
            caption = "Gedung Auditorium Prof. K.H. Abdul Kahar Muzakkir untuk seminar dan acara akbar UII."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_kampus_terpadu_aerial,
            buildingTag = "Kawasan Kampus Terpadu",
            caption = "Panorama kawasan inti Kampus Terpadu UII di sekitar auditorium dan rektorat."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_rektorat,
            buildingTag = "Gedung Rektorat GBPH Prabuningrat",
            caption = "Gedung Rektorat UII berdekatan dengan jalur utama menuju Auditorium Kahar Muzakkir."
        )
    )

    private val masjidUlilAlbabGallery = listOf(
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_ulil_albab_depan,
            buildingTag = "Masjid Ulil Albab UII",
            caption = "Fasad depan Masjid Ulil Albab di jantung Kampus Terpadu Universitas Islam Indonesia."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_ulil_albab_interior,
            buildingTag = "Ruang Utama Masjid Ulil Albab",
            caption = "Interior ruang utama masjid yang luas dan tenang untuk kajian maupun bedah buku."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_ulil_albab_aerial,
            buildingTag = "Panorama Masjid Ulil Albab",
            caption = "Tampak udara kubah ikonik Masjid Ulil Albab dan kompleks kampus sekitar."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_ulil_albab_maskot,
            buildingTag = "Kegiatan Kemahasiswaan Ulil Albab",
            caption = "Dokumentasi kegiatan dakwah dan syiar mahasiswa di lingkungan Masjid Ulil Albab."
        )
    )

    private val perpustakaanGallery = listOf(
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_perpustakaan,
            buildingTag = "Perpustakaan Gedung Moh. Hatta",
            caption = "Gedung Perpustakaan Pusat UII (Moh. Hatta) dengan zona riset dan diseminasi ilmiah."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_kampus_terpadu_aerial,
            buildingTag = "Boulevard & Perpustakaan Pusat",
            caption = "Kawasan Kampus Terpadu UII yang terintegrasi dengan gedung perpustakaan dan museum."
        )
    )

    private val fhGallery = listOf(
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_fh_depan,
            buildingTag = "Gedung Fakultas Hukum UII",
            caption = "Gedung megah Fakultas Hukum UII di Kampus Terpadu Jalan Kaliurang km 14,5."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_fh_dalam,
            buildingTag = "Pelataran Dalam Fakultas Hukum",
            caption = "Area halaman dalam dan selasar akses menuju auditorium Fakultas Hukum UII."
        )
    )

    private val rektoratGallery = listOf(
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_rektorat,
            buildingTag = "Gedung Rektorat GBPH Prabuningrat",
            caption = "Gedung Rektorat UII tempat koordinasi lembaga kemahasiswaan dan forum strategis."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_fh_depan,
            buildingTag = "Zona Gedung Hukum & Kepemimpinan",
            caption = "Lingkungan akademik Fakultas Hukum dan gedung pertemuan resmi Kampus Terpadu UII."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_fh_dalam,
            buildingTag = "Selasar Tamu & Delegasi",
            caption = "Area penerimaan peserta dan delegasi forum kepemimpinan mahasiswa UII."
        )
    )

    private val febGallery = listOf(
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_feb_depan,
            buildingTag = "Gedung Fakultas Bisnis & Ekonomika",
            caption = "Pintu masuk utama Gedung Fakultas Bisnis dan Ekonomika (FBE UII)."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_kampus_terpadu_aerial,
            buildingTag = "Ekosistem Kampus UII",
            caption = "Pemandangan kawasan Kampus Terpadu UII yang mendukung kolaborasi mahasiswa."
        )
    )

    private val fkGallery = listOf(
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_fk_depan,
            buildingTag = "Gedung Fakultas Kedokteran UII",
            caption = "Gedung Fakultas Kedokteran UII sebagai pusat seminar kesehatan dan kedokteran."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_fk_plang,
            buildingTag = "Fasilitas Kedokteran & Laboratorium",
            caption = "Petunjuk gedung perkuliahan, laboratorium klinis, dan auditorium Fakultas Kedokteran UII."
        )
    )

    private val kampusTerpaduGallery = listOf(
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_kampus_terpadu_aerial,
            buildingTag = "Boulevard Kampus Terpadu UII",
            caption = "Panorama udara Kampus Terpadu Universitas Islam Indonesia Yogyakarta."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_pmb_banner,
            buildingTag = "Informasi Akademik & PMB UII",
            caption = "Program pengenalan kampus dan penerimaan mahasiswa baru UII."
        ),
        VenueGalleryPhoto(
            imageRes = R.drawable.uii_rektorat,
            buildingTag = "Gedung Rektorat UII",
            caption = "Gedung pusat layanan universitas di kawasan Boulevard UII."
        )
    )

    fun photosFor(event: EventItem): List<VenueGalleryPhoto> {
        return when (event.id) {
            "evt-explore-05" -> gorGallery
            "evt-popular-01", "evt-upcoming-04", "evt-rec-01", "evt-explore-01",
            "evt-org-draft-01", "evt-org-review-01", "evt-admin-review-02", "evt-past-02" -> ftiGallery
            "evt-featured-01", "evt-upcoming-03", "evt-upcoming-05", "evt-past-01" -> kaharMuzakkirGallery
            "evt-explore-04" -> masjidUlilAlbabGallery
            "evt-upcoming-02" -> perpustakaanGallery
            "evt-explore-07" -> fhGallery
            "evt-upcoming-01", "evt-past-03" -> rektoratGallery
            "evt-explore-02", "evt-admin-rejected-01" -> febGallery
            "evt-explore-06" -> fkGallery
            "evt-explore-03" -> kampusTerpaduGallery
            else -> matchByLocation("${event.location} ${event.locationArea}")
        }
    }

    private fun matchByLocation(locationText: String): List<VenueGalleryPhoto> {
        val normalized = locationText.lowercase()
        return when {
            "gor" in normalized || "ki bagoes" in normalized -> gorGallery
            "fti" in normalized || "mas mans" in normalized -> ftiGallery
            "kahar" in normalized || "auditorium" in normalized -> kaharMuzakkirGallery
            "ulil albab" in normalized || "masjid" in normalized -> masjidUlilAlbabGallery
            "perpustakaan" in normalized || "moh. hatta" in normalized -> perpustakaanGallery
            "hukum" in normalized || "fh " in normalized -> fhGallery
            "rektorat" in normalized || "sardjito" in normalized -> rektoratGallery
            "fbe" in normalized || "feb" in normalized || "ekonom" in normalized -> febGallery
            "kedokteran" in normalized || "fk " in normalized -> fkGallery
            else -> kampusTerpaduGallery
        }
    }
}
