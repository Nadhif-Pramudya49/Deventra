package com.deventra.data.remote

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PolymorphicKind
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialKind
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Konversi model aplikasi ↔ baris tabel Supabase. Nama kolom adalah nama properti dalam snake_case
 * (mis. registeredCount → registered_count), enum disimpan sebagai namanya, dan kolom tambahan dari
 * server (mis. updated_at) diabaikan saat membaca.
 */
@OptIn(ExperimentalSerializationApi::class)
object RemoteRows {

    val json: Json = Json {
        namingStrategy = JsonNamingStrategy.SnakeCase
        encodeDefaults = true
        explicitNulls = true
        ignoreUnknownKeys = true
    }

    fun <T> encode(serializer: KSerializer<T>, value: T): JsonObject =
        json.encodeToJsonElement(serializer, value).jsonObject

    fun <T> decode(serializer: KSerializer<T>, row: JsonObject): T =
        json.decodeFromJsonElement(serializer, row)

    /** Untuk data yang disimpan per akun (preferensi, pengajuan verifikasi): kolom kunci + datanya. */
    fun <T> encodeKeyed(keyColumn: String, key: String, serializer: KSerializer<T>, value: T): JsonObject =
        JsonObject(mapOf(keyColumn to JsonPrimitive(key)) + encode(serializer, value))

    fun <T> decodeKeyed(keyColumn: String, serializer: KSerializer<T>, row: JsonObject): Pair<String, T> =
        row.getValue(keyColumn).jsonPrimitive.content to decode(serializer, row)

    /**
     * Kolom tabel untuk sebuah model: nama kolom (snake_case, sama seperti saat dikirim) dan tipe
     * PostgreSQL-nya. Daftar/objek bersarang disimpan sebagai jsonb.
     */
    fun columnsOf(descriptor: SerialDescriptor): List<Pair<String, String>> =
        (0 until descriptor.elementsCount).map { index ->
            val name = JsonNamingStrategy.SnakeCase.serialNameForJson(descriptor, index, descriptor.getElementName(index))
            name to sqlTypeOf(descriptor.getElementDescriptor(index).kind)
        }

    private fun sqlTypeOf(kind: SerialKind): String = when (kind) {
        PrimitiveKind.STRING, PrimitiveKind.CHAR, SerialKind.ENUM -> "text"
        PrimitiveKind.INT, PrimitiveKind.SHORT, PrimitiveKind.BYTE -> "integer"
        PrimitiveKind.LONG -> "bigint"
        PrimitiveKind.BOOLEAN -> "boolean"
        PrimitiveKind.FLOAT, PrimitiveKind.DOUBLE -> "double precision"
        is PolymorphicKind, SerialKind.CONTEXTUAL -> "jsonb"
        else -> "jsonb"
    }
}
