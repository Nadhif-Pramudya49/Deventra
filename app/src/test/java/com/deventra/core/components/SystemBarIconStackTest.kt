package com.deventra.core.components

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Navigation Compose menyusun layar baru lebih dulu dan membuang layar lama setelah transisi,
 * sehingga permintaan warna ikon system bar dari layar yang paling akhir masuk harus menang,
 * bukan nilai "sebelumnya" yang dipulihkan layar lama saat dibuang.
 */
class SystemBarIconStackTest {

    private val login = Any()
    private val beranda = Any()
    private val jelajahi = Any()
    private val editProfil = Any()

    @Test
    fun `tanpa permintaan memakai default ikon gelap`() {
        val stack = SystemBarIconStack()
        assertEquals(false, stack.remove(Any()))
    }

    @Test
    fun `layar lama yang dibuang belakangan tidak menimpa layar baru`() {
        val stack = SystemBarIconStack()
        stack.push(login, lightIcons = false)
        assertEquals(true, stack.push(beranda, lightIcons = true))
        // Login dibuang setelah transisi selesai: Beranda (navy) tetap berikon terang.
        assertEquals(true, stack.remove(login))
    }

    @Test
    fun `pindah antar tab berbar navy tetap ikon terang`() {
        val stack = SystemBarIconStack()
        stack.push(beranda, lightIcons = true)
        stack.push(jelajahi, lightIcons = true)
        assertEquals(true, stack.remove(beranda))
    }

    @Test
    fun `kembali dari layar terang ke layar navy memulihkan ikon terang`() {
        val stack = SystemBarIconStack()
        stack.push(beranda, lightIcons = true)
        assertEquals(false, stack.push(editProfil, lightIcons = false))
        assertEquals(false, stack.remove(beranda))
        // Tombol kembali: Beranda masuk lagi, lalu Edit Profil dibuang.
        assertEquals(true, stack.push(beranda, lightIcons = true))
        assertEquals(true, stack.remove(editProfil))
        assertEquals(false, stack.remove(beranda))
    }

    @Test
    fun `push ulang token yang sama tidak menggandakan entri`() {
        val stack = SystemBarIconStack()
        stack.push(beranda, lightIcons = true)
        stack.push(beranda, lightIcons = true)
        stack.push(editProfil, lightIcons = false)
        assertEquals(true, stack.remove(editProfil))
        assertEquals(false, stack.remove(beranda))
    }
}
