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
 * sebagai nama entrinya, mis. "event_workshop_ai".
 */
object DrawableNames {
    private val byName: Map<String, Int> = mapOf(
        "avatar_ahmad_fauzan" to R.drawable.avatar_ahmad_fauzan,
        "event_auditorium_uii" to R.drawable.event_auditorium_uii,
        "event_festival_seni" to R.drawable.event_festival_seni,
        "event_forum_kepemimpinan" to R.drawable.event_forum_kepemimpinan,
        "event_kompetisi_pemrograman" to R.drawable.event_kompetisi_pemrograman,
        "event_pelatihan_uiux" to R.drawable.event_pelatihan_uiux,
        "event_seminar_teknologi" to R.drawable.event_seminar_teknologi,
        "event_simposium_riset" to R.drawable.event_simposium_riset,
        "event_talkshow_karier" to R.drawable.event_talkshow_karier,
        "event_workshop_ai" to R.drawable.event_workshop_ai,
        "poster_informatics_expo" to R.drawable.poster_informatics_expo,
        "poster_pelatihan_python_docker" to R.drawable.poster_pelatihan_python_docker,
        "poster_leadership_academy" to R.drawable.poster_leadership_academy,
        "poster_ngaji_gus_baha" to R.drawable.poster_ngaji_gus_baha,
        "poster_seminar_nasional" to R.drawable.poster_seminar_nasional,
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

    fun nameOf(resId: Int): String? = byId[resId]

    fun idOf(name: String?, fallback: Int): Int = name?.let { byName[it] } ?: fallback
}

/** Gambar acara; nama tak dikenal (mis. gambar sudah dihapus) memakai foto auditorium. */
object EventImageSerializer : KSerializer<Int> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.deventra.EventImage", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Int) =
        encoder.encodeString(DrawableNames.nameOf(value).orEmpty())

    override fun deserialize(decoder: Decoder): Int =
        DrawableNames.idOf(decoder.decodeString().ifEmpty { null }, fallback = R.drawable.event_auditorium_uii)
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
