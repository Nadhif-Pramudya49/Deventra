package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors

/** Tinggi lengkung latar halaman yang menutup bagian bawah header navy. */
val DeventraHeaderSheetLip: Dp = 24.dp

/**
 * Header navy dibiarkan lurus; lengkungannya ada di latar halaman (putih) yang naik menutup
 * bagian bawah header dengan sudut atas membulat. Letakkan di dasar Box header.
 */
@Composable
fun DeventraHeaderSheetEdge(
    modifier: Modifier = Modifier,
    color: Color = DeventraColors.Background
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(DeventraHeaderSheetLip)
            .clip(RoundedCornerShape(topStart = DeventraHeaderSheetLip, topEnd = DeventraHeaderSheetLip))
            .background(color)
    )
}
