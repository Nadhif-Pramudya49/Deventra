package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.qr.EventRegistrationQrCodec

/**
 * Input kode 6 karakter bergaya OTP: `[ ][ ][ ] – [ ][ ][ ]`.
 * Otomatis huruf kapital, maksimal 6 karakter, dan mendukung tempel (paste) dengan/tanpa tanda hubung.
 */
@Composable
fun DeventraOtpCodeInput(
    code: String,
    onCodeChange: (String) -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val totalLength = EventRegistrationQrCodec.SHORT_CODE_LENGTH
    BasicTextField(
        value = code,
        onValueChange = { raw ->
            onCodeChange(
                EventRegistrationQrCodec.normalizeShortCode(raw).take(totalLength)
            )
        },
        singleLine = true,
        cursorBrush = SolidColor(Color.Transparent),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Done
        ),
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (index in 0 until totalLength) {
                    if (index == 3) {
                        Text(
                            text = "–",
                            style = DeventraThemeTokens.typography.h3.copy(fontWeight = FontWeight.Bold),
                            color = DeventraColors.NavyDeep,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                    val char = code.getOrNull(index)
                    val isFocusedSlot = index == code.length.coerceAtMost(totalLength - 1) &&
                        code.length < totalLength
                    val borderColor = when {
                        isFocusedSlot -> DeventraColors.NavyDeep
                        char != null -> DeventraColors.GoldMuted
                        else -> DeventraColors.OutlineVariant
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(DeventraShapes.Small)
                            .background(DeventraColors.Background)
                            .border(
                                width = if (isFocusedSlot || char != null) 1.5.dp else 1.dp,
                                color = borderColor,
                                shape = DeventraShapes.Small
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char?.toString().orEmpty(),
                            style = DeventraThemeTokens.typography.h3.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = DeventraColors.NavyDeep,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    )
}
