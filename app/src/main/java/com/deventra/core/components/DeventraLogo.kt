package com.deventra.core.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deventra.R
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Logo resmi Deventra (perisai akademik Deep Navy dengan monogram D putih dan aksen Muted Gold).
 */
@Composable
fun DeventraCrestLogo(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ic_deventra_crest),
        contentDescription = "Logo Deventra",
        modifier = modifier.size(size)
    )
}

@Composable
fun DeventraBrandTitle(
    modifier: Modifier = Modifier,
    logoSize: Dp = 28.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DeventraCrestLogo(size = logoSize)
        Spacer(modifier = Modifier.width(DeventraThemeTokens.spacing.spaceSm))
        Text(
            text = "Deventra",
            style = DeventraThemeTokens.typography.h2.copy(fontWeight = FontWeight.Bold),
            color = DeventraColors.Primary
        )
    }
}
