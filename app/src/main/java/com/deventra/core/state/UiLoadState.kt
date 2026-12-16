package com.deventra.core.state

/**
 * Kontrak state pemuatan data standar untuk seluruh ViewModel Deventra
 * agar UI menangani fase Loading, Success, dan Error secara seragam
 * ketika integrasi backend/API diaktifkan.
 */
sealed interface UiLoadState<out T> {
    data object Loading : UiLoadState<Nothing>
    data class Success<T>(val data: T) : UiLoadState<T>
    data class Error(
        val message: String,
        val retryable: Boolean = true
    ) : UiLoadState<Nothing>
}

/**
 * Status aksi asinkron (misalnya simpan draf, publikasi, daftar acara, atau moderasi)
 * untuk mencegah klik ganda dan menampilkan umpan balik error/sukses secara konsisten.
 */
data class AsyncActionState(
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
