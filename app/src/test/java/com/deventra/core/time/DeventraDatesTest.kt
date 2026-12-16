package com.deventra.core.time

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.util.TimeZone

class DeventraDatesTest {

    /** 16 Desember 2026 pukul 10:00 WIB. */
    private val now = Instant.parse("2026-12-16T03:00:00Z").toEpochMilli()
    private lateinit var originalZone: TimeZone

    @Before
    fun rememberZone() {
        originalZone = TimeZone.getDefault()
    }

    @After
    fun restoreZone() {
        TimeZone.setDefault(originalZone)
    }

    @Test
    fun `tanggal acara relatif berformat lengkap WIB`() {
        assertEquals("22 Desember 2026 • 09:00 WIB", DeventraDates.dateTime(6, 9, nowMillis = now))
        assertEquals("8 Desember 2026", DeventraDates.date(-8, nowMillis = now))
    }

    @Test
    fun `tanggal pendek untuk admin dan audit`() {
        assertEquals("12 Des 2026 • 09:40 WIB", DeventraDates.shortDateTime(-4, 9, 40, nowMillis = now))
        assertEquals("12 Des 2026", DeventraDates.shortDate(-4, nowMillis = now))
    }

    @Test
    fun `offset melewati pergantian tahun`() {
        assertEquals("5 Januari 2027 • 13:30 WIB", DeventraDates.dateTime(20, 13, 30, nowMillis = now))
    }

    @Test
    fun `jam sekarang selalu WIB walau zona HP berbeda`() {
        assertEquals("10:00 WIB", DeventraDates.nowTime(nowMillis = now))
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Makassar"))
        assertEquals("10:00 WIB", DeventraDates.nowTime(nowMillis = now))
        assertEquals("16 Desember 2026 • 10:00 WIB", DeventraDates.nowDateTime(nowMillis = now))
        assertEquals("16 Des 2026 • 10:00 WIB", DeventraDates.nowShortDateTime(nowMillis = now))
    }

    @Test
    fun `bulan romawi dan tahun berjalan`() {
        assertEquals("XII", DeventraDates.romanMonth(0, nowMillis = now))
        assertEquals("I", DeventraDates.romanMonth(20, nowMillis = now))
        assertEquals(2026, DeventraDates.currentYear(nowMillis = now))
    }

    @Test
    fun `tahun akademik berganti pada bulan Agustus`() {
        assertEquals("2026/2027", DeventraDates.academicYear(nowMillis = now))
        val march2027 = Instant.parse("2027-03-01T03:00:00Z").toEpochMilli()
        assertEquals("2026/2027", DeventraDates.academicYear(nowMillis = march2027))
        val july2026 = Instant.parse("2026-07-15T03:00:00Z").toEpochMilli()
        assertEquals("2025/2026", DeventraDates.academicYear(nowMillis = july2026))
    }

    @Test
    fun `epoch millis sesuai jam WIB`() {
        val expected = Instant.parse("2026-12-17T16:59:00Z").toEpochMilli() // 17 Des 23:59 WIB
        assertEquals(expected, DeventraDates.epochMillis(1, 23, 59, nowMillis = now))
    }
}
