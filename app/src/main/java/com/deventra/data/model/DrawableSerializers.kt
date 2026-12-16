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
        "poster_seminar_nasional" to R.drawable.poster_seminar_nasional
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
