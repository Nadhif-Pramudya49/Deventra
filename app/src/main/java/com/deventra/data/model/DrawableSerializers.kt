package com.deventra.data.model

import com.deventra.R
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * ID drawable (R.drawable.*) bisa berubah tiap build, jadi di server gambar bawaan disimpan
 * sebagai nama entrinya, mis. "uii_fti_depan".
 */
object DrawableNames {
    private val byName: Map<String, Int> = mapOf(
        "avatar_ahmad_fauzan" to R.drawable.avatar_ahmad_fauzan,
        "poster_informatics_expo" to R.drawable.poster_informatics_expo,
        "poster_pelatihan_python_docker" to R.drawable.poster_pelatihan_python_docker,
        "poster_leadership_academy" to R.drawable.poster_leadership_academy,
        "poster_ngaji_gus_baha" to R.drawable.poster_ngaji_gus_baha,
        "uii_auditorium_kahar_muzakkir" to R.drawable.uii_auditorium_kahar_muzakkir,
        "uii_gor_depan" to R.drawable.uii_gor_depan,
        "uii_gor_acara" to R.drawable.uii_gor_acara,
        "uii_gor_dalam_1" to R.drawable.uii_gor_dalam_1,
        "uii_gor_dalam_2" to R.drawable.uii_gor_dalam_2,
        "uii_gor_drone" to R.drawable.uii_gor_drone,
        "uii_fti_depan" to R.drawable.uii_fti_depan,
        "uii_fti_drone" to R.drawable.uii_fti_drone,
        "uii_fti_plang" to R.drawable.uii_fti_plang,
        "uii_fh_depan" to R.drawable.uii_fh_depan,
        "uii_fh_dalam" to R.drawable.uii_fh_dalam,
        "uii_feb_depan" to R.drawable.uii_feb_depan,
        "uii_fk_depan" to R.drawable.uii_fk_depan,
        "uii_fk_plang" to R.drawable.uii_fk_plang,
        "uii_perpustakaan" to R.drawable.uii_perpustakaan,
        "uii_rektorat" to R.drawable.uii_rektorat,
        "uii_kampus_terpadu_aerial" to R.drawable.uii_kampus_terpadu_aerial,
        "uii_ulil_albab_depan" to R.drawable.uii_ulil_albab_depan,
        "uii_ulil_albab_interior" to R.drawable.uii_ulil_albab_interior,
        "uii_ulil_albab_aerial" to R.drawable.uii_ulil_albab_aerial,
        "uii_ulil_albab_maskot" to R.drawable.uii_ulil_albab_maskot,
        "uii_pmb_banner" to R.drawable.uii_pmb_banner
    )
    private val byId: Map<Int, String> = byName.entries.associate { (name, id) -> id to name }

    /**
     * Nama lama dari foto yang dulu tersimpan ganda (isinya identik dengan foto uii_*). Data yang sudah
     * tersimpan di server dengan nama lama tetap menampilkan foto yang sama.
     */
    private val legacyAliases: Map<String, String> = mapOf(
        "event_auditorium_uii" to "uii_ulil_albab_depan",
        "event_festival_seni" to "uii_kampus_terpadu_aerial",
        "event_forum_kepemimpinan" to "uii_rektorat",
        "event_kompetisi_pemrograman" to "uii_fti_drone",
        "event_pelatihan_uiux" to "uii_fti_plang",
        "event_seminar_teknologi" to "uii_fh_depan",
        "event_simposium_riset" to "uii_perpustakaan",
        "event_talkshow_karier" to "uii_feb_depan",
        "event_workshop_ai" to "uii_fti_depan",
        "poster_seminar_nasional" to "uii_auditorium_kahar_muzakkir",
        "bg_campus_uii_header" to "uii_auditorium_kahar_muzakkir"
    )

    fun nameOf(resId: Int): String? = byId[resId]

    fun idOf(name: String?, fallback: Int): Int =
        name?.let { byName[legacyAliases[it] ?: it] } ?: fallback
}

/** Gambar acara; nama tak dikenal (mis. gambar sudah dihapus) memakai foto auditorium. */
object EventImageSerializer : KSerializer<Int> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.deventra.EventImage", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Int) =
        encoder.encodeString(DrawableNames.nameOf(value).orEmpty())

    override fun deserialize(decoder: Decoder): Int =
        DrawableNames.idOf(decoder.decodeString().ifEmpty { null }, fallback = R.drawable.uii_ulil_albab_depan)
}

/** Avatar lokal; 0 berarti tanpa avatar lokal dan disimpan sebagai string kosong. */
object AvatarImageSerializer : KSerializer<Int> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.deventra.AvatarImage", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Int) =
        encoder.encodeString(DrawableNames.nameOf(value).orEmpty())

    override fun deserialize(decoder: Decoder): Int {
        val name = decoder.decodeString()
        if (name.isEmpty()) return 0
        return DrawableNames.idOf(name, fallback = R.drawable.avatar_ahmad_fauzan)
    }
}
