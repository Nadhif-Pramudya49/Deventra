package com.deventra.core.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassBottomBarTest {

    private val ltr = LayoutDirection.Ltr

    @Test
    fun `padding tanpa bawah agar daftar bergulir di belakang bar kaca`() {
        val scaffold = PaddingValues(start = 4.dp, top = 56.dp, end = 6.dp, bottom = 88.dp)
        val result = scaffold.withoutBottom(ltr)
        assertEquals(4.dp, result.calculateStartPadding(ltr))
        assertEquals(56.dp, result.calculateTopPadding())
        assertEquals(6.dp, result.calculateEndPadding(ltr))
        assertEquals(0.dp, result.calculateBottomPadding())
    }

    @Test
    fun `padding isi daftar ditambah tinggi bar agar item terakhir tidak tertutup`() {
        val content = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        val result = content.plusBottom(88.dp, ltr)
        assertEquals(16.dp, result.calculateStartPadding(ltr))
        assertEquals(12.dp, result.calculateTopPadding())
        assertEquals(16.dp, result.calculateEndPadding(ltr))
        assertEquals(100.dp, result.calculateBottomPadding())
    }

    private fun contrast(a: Color, b: Color): Float {
        val (light, dark) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (light + 0.05f) / (dark + 0.05f)
    }

    @Test
    fun `label putih tetap terbaca di atas kaca walau latar belakang putih`() {
        listOf(true, false).forEach { blurSupported ->
            val glass = DeventraColors.NavyDeep.copy(alpha = glassTintAlpha(blurSupported))
            val worstCase = glass.compositeOver(Color.White)
            val ratio = contrast(Color.White, worstCase)
            assertTrue("blur=$blurSupported kontras $ratio", ratio >= 4.5f)
        }
    }

    @Test
    fun `kaca tanpa blur dibuat lebih pekat`() {
        assertTrue(glassTintAlpha(blurSupported = false) > glassTintAlpha(blurSupported = true))
    }
}
