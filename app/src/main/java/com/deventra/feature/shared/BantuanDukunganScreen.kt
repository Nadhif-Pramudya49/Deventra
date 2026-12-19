package com.deventra.feature.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraMultilineTextField
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.components.SettingsGroupCard
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens

@Composable
fun BantuanDukunganScreen(
    uiState: BantuanDukunganUiState,
    onToggleFaq: (String) -> Unit,
    onSubjectChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Bantuan & Dukungan",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            // Contact Card Deep Navy
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(
                        Brush.horizontalGradient(
                            listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark)
                        )
                    )
                    .padding(spacing.spaceMd),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(DeventraShapes.Control)
                        .background(DeventraColors.GoldCream),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = null,
                        tint = DeventraColors.NavyDeep,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Layanan Bantuan Deventra UII",
                        style = DeventraThemeTokens.typography.labelLg,
                        color = Color.White
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mail,
                            contentDescription = null,
                            tint = DeventraColors.GoldCream,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "deventra@uii.ac.id • Senin–Jumat 08:00–16:00 WIB",
                            style = DeventraThemeTokens.typography.caption,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            DeventraGoldAccentSectionHeader(title = "Pusat Tanya Jawab")

            // FAQ Accordion Group (permukaan putih)
            SettingsGroupCard(title = "Pertanyaan yang Sering Diajukan") {
                uiState.faqs.forEachIndexed { index, faq ->
                    val expanded = faq.id == uiState.expandedFaqId
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onToggleFaq(faq.id) }
                            .padding(spacing.spaceMd),
                        verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = faq.question,
                                style = DeventraThemeTokens.typography.labelLg,
                                color = DeventraColors.NavyDeep,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            )
                            Icon(
                                imageVector = if (expanded) {
                                    Icons.Rounded.ExpandLess
                                } else {
                                    Icons.Rounded.ExpandMore
                                },
                                contentDescription = if (expanded) "Tutup jawaban" else "Lihat jawaban",
                                tint = DeventraColors.NavyDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (expanded) {
                            Text(
                                text = faq.answer,
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = DeventraColors.OnSurfaceVariant
                            )
                        }
                    }
                    if (index < uiState.faqs.lastIndex) {
                        HorizontalDivider(
                            thickness = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.OutlineVariant
                        )
                    }
                }
            }

            // Help Request Form (permukaan putih)
            SettingsGroupCard(title = "Kirim Pertanyaan atau Kendala") {
                Column(
                    modifier = Modifier.padding(spacing.spaceMd),
                    verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
                ) {
                    DeventraTextField(
                        value = uiState.subject,
                        onValueChange = onSubjectChange,
                        label = "Subjek",
                        placeholder = "Contoh: Kendala unduh e-sertifikat",
                        errorMessage = uiState.subjectError,
                        imeAction = ImeAction.Next
                    )
                    DeventraMultilineTextField(
                        value = uiState.message,
                        onValueChange = onMessageChange,
                        label = "Deskripsi Kendala",
                        placeholder = "Jelaskan kendala yang Anda alami secara singkat...",
                        minLines = 3,
                        errorMessage = uiState.messageError
                    )

                    if (uiState.isSubmitted) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(DeventraShapes.Control)
                                .background(DeventraColors.SuccessContainer)
                                .border(1.dp, DeventraColors.Success, DeventraShapes.Control)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = DeventraColors.Success,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Pesan bantuan telah dikirim ke Administrator Deventra dan akan muncul di notifikasi mereka.",
                                style = DeventraThemeTokens.typography.caption,
                                color = DeventraColors.Success
                            )
                        }
                    }

                    DeventraPrimaryButton(
                        text = "Kirim Pesan Bantuan",
                        onClick = onSubmitClick
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun BantuanDukunganPreview() {
    DeventraTheme {
        BantuanDukunganScreen(
            uiState = BantuanDukunganUiState(),
            onToggleFaq = {},
            onSubjectChange = {},
            onMessageChange = {},
            onSubmitClick = {},
            onBackClick = {}
        )
    }
}
