package com.deventra.feature.participant.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.deventra.core.components.DeventraAdaptivePosterCard
import com.deventra.core.components.DeventraFullscreenPosterDialog
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraQuotaProgressBar
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraZoomableBox
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.share.DeventraShareHelper
import com.deventra.data.model.UiiVenueGalleryCatalog
import com.deventra.data.model.VenueGalleryPhoto
import com.deventra.data.repository.LocalOrganizationRepository
import kotlinx.coroutines.launch

@Composable
fun DetailAcaraScreen(
    uiState: DetailAcaraUiState,
    onBackClick: () -> Unit,
    onRegisterClick: (String) -> Unit,
    onOpenTicketClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onOrganizerClick: ((String) -> Unit)? = null
) {
    val spacing = DeventraThemeTokens.spacing
    val event = uiState.event
    val existingTicket = uiState.existingTicket
    val resolvedOrg = remember(event.id, event.organizationId, event.organizer) {
        LocalOrganizationRepository.findOrganizationForEvent(event)
    }
    val venuePhotos = remember(event.id, event.location, event.locationArea) {
        UiiVenueGalleryCatalog.photosFor(event)
    }
    var selectedGalleryIndex by remember { mutableStateOf<Int?>(null) }
    var showPosterLightbox by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    DeventraStatusBarIconEffect(lightIcons = true)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Detail Acara",
                onBackClick = onBackClick,
                onShareClick = {
                    val shareBody = buildString {
                        appendLine(event.title)
                        appendLine("Penyelenggara: ${event.organizer}")
                        appendLine("Jadwal: ${event.dateTime}")
                        appendLine("Lokasi: ${event.location}")
                        appendLine("Sisa Kuota: ${event.remainingQuota}/${event.totalQuota}")
                        append("Daftar melalui aplikasi Deventra UII.")
                    }
                    val launched = DeventraShareHelper.sharePlainText(
                        context = context,
                        chooserTitle = "Bagikan Acara",
                        subject = event.title,
                        text = shareBody
                    )
                    if (!launched) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Tidak ditemukan aplikasi berbagi di perangkat ini.")
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = DeventraColors.SurfaceContainerLowest,
                shadowElevation = DeventraThemeTokens.elevation.bottomBar
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    HorizontalDivider(
                        thickness = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.OutlineVariant
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.margin, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when {
                            existingTicket != null -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Anda sudah terdaftar",
                                        style = DeventraThemeTokens.typography.labelMd,
                                        color = DeventraColors.Success
                                    )
                                    Text(
                                        text = "#${existingTicket.ticketCode}",
                                        style = DeventraThemeTokens.typography.labelMd,
                                        color = DeventraColors.DeepNavy
                                    )
                                }
                                DeventraPrimaryButton(
                                    text = "Lihat Tiket Digital",
                                    leadingIcon = Icons.Rounded.ConfirmationNumber,
                                    onClick = { onOpenTicketClick(existingTicket.id) }
                                )
                            }

                            event.isCompleted -> {
                                DeventraSecondaryButton(
                                    text = "Acara Telah Selesai",
                                    enabled = false,
                                    onClick = {}
                                )
                            }

                            event.isQuotaFull -> {
                                Text(
                                    text = "Kuota peserta untuk acara ini telah terpenuhi.",
                                    style = DeventraThemeTokens.typography.caption,
                                    color = DeventraColors.Error
                                )
                                DeventraPrimaryButton(
                                    text = "Kuota Penuh",
                                    enabled = false,
                                    onClick = {}
                                )
                            }

                            else -> {
                                DeventraPrimaryButton(
                                    text = "Daftar Sekarang",
                                    onClick = { onRegisterClick(event.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            DeventraAdaptivePosterCard(
                posterUrl = event.posterUrl,
                localImageRes = event.localImageRes,
                contentDescription = event.title,
                onClick = { showPosterLightbox = true }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DeventraStatusBadge(
                    text = event.category.label,
                    containerColor = DeventraColors.NavyDeep,
                    contentColor = Color.White
                )
                DeventraGoldHighlightBadge(text = event.priceLabel)
                if (existingTicket != null) {
                    DeventraSemanticBadge(
                        text = "Terdaftar",
                        tone = SemanticTone.SUCCESS
                    )
                } else if (event.isQuotaFull) {
                    DeventraSemanticBadge(
                        text = "Kuota Penuh",
                        tone = SemanticTone.ERROR
                    )
                }
            }

            Text(
                text = event.title,
                style = DeventraThemeTokens.typography.h1,
                color = DeventraColors.NavyDeep
            )

            // Kartu Penyelenggara
            val canOpenOrg = resolvedOrg != null && onOrganizerClick != null
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.SurfaceContainerLowest)
                    .border(
                        width = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.OutlineVariant,
                        shape = DeventraShapes.Card
                    )
                    .then(
                        if (canOpenOrg) {
                            Modifier.clickable(
                                role = Role.Button,
                                onClickLabel = "Lihat profil resmi ${resolvedOrg.name}",
                                onClick = { onOrganizerClick(resolvedOrg.id) }
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(spacing.spaceMd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(DeventraShapes.Control)
                        .background(DeventraColors.NavyDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.organizer,
                        style = DeventraThemeTokens.typography.labelLg,
                        color = DeventraColors.OnSurface
                    )
                    Text(
                        text = if (canOpenOrg) {
                            "Lihat profil resmi & riwayat admin"
                        } else {
                            "Penyelenggara Terverifikasi UII"
                        },
                        style = DeventraThemeTokens.typography.caption,
                        color = if (canOpenOrg) DeventraColors.NavyDeep else DeventraColors.OnSurfaceVariant
                    )
                }
                if (event.isOrganizerVerified) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Terverifikasi",
                        tint = DeventraColors.GoldMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (canOpenOrg) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = DeventraColors.NavyDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            DeventraGoldAccentSectionHeader(title = "Informasi Acara")

            // Kartu Metadata Jadwal, Lokasi, Batas, dan Kuota
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.SurfaceContainerLowest)
                    .border(
                        width = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.OutlineVariant,
                        shape = DeventraShapes.Card
                    )
                    .padding(spacing.spaceMd),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MetadataRow(
                    icon = Icons.Rounded.CalendarToday,
                    label = "Tanggal & Waktu",
                    value = event.dateTime
                )
                HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))
                MetadataRow(
                    icon = Icons.Rounded.LocationOn,
                    label = "Lokasi Pelaksanaan",
                    value = event.location
                )
                HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))
                MetadataRow(
                    icon = Icons.Rounded.EventAvailable,
                    label = "Batas Pendaftaran",
                    value = event.registrationDeadline
                )
                HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetadataRow(
                        icon = Icons.Rounded.Group,
                        label = "Kuota Peserta",
                        value = if (event.isQuotaFull) {
                            "Kuota penuh (${event.registeredCount}/${event.totalQuota} peserta)"
                        } else {
                            "Sisa ${event.remainingQuota} dari ${event.totalQuota} kuota"
                        },
                        valueColor = if (event.isQuotaFull) DeventraColors.Error else DeventraColors.NavyDeep
                    )
                    DeventraQuotaProgressBar(
                        registeredCount = event.registeredCount,
                        totalQuota = event.totalQuota
                    )
                }
            }

            if (event.benefits.isNotEmpty()) {
                DeventraGoldAccentSectionHeader(
                    title = "Benefit & Fasilitas",
                    badgeText = "${event.benefits.size} Benefit",
                    badgeIcon = Icons.Rounded.WorkspacePremium
                )

                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    event.benefits.forEach { benefit ->
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(DeventraColors.SurfaceContainerLowest)
                                .border(
                                    width = DeventraThemeTokens.dimensions.borderWidth,
                                    color = DeventraColors.GoldMuted,
                                    shape = CircleShape
                                )
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = DeventraColors.NavyDeep,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = benefit.label,
                                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.SemiBold),
                                color = DeventraColors.NavyDeep
                            )
                        }
                    }
                }
            }

            if (venuePhotos.isNotEmpty()) {
                DeventraGoldAccentSectionHeader(
                    title = "Galeri Gedung & Lokasi",
                    badgeText = "${venuePhotos.size} Foto",
                    badgeIcon = Icons.Rounded.PhotoLibrary
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(venuePhotos) { index, photo ->
                        Box(
                            modifier = Modifier
                                .width(224.dp)
                                .height(142.dp)
                                .clip(DeventraShapes.Card)
                                .border(
                                    width = DeventraThemeTokens.dimensions.borderWidth,
                                    color = DeventraColors.OutlineVariant,
                                    shape = DeventraShapes.Card
                                )
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = "Perbesar foto ${photo.buildingTag}",
                                    onClick = { selectedGalleryIndex = index }
                                )
                        ) {
                            Image(
                                painter = painterResource(id = photo.imageRes),
                                contentDescription = photo.caption,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color.Transparent,
                                                DeventraColors.NavyDark.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                                    .clip(CircleShape)
                                    .background(DeventraColors.NavyDeep.copy(alpha = 0.86f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = photo.buildingTag,
                                    style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                                    color = DeventraColors.GoldCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = photo.caption,
                                style = DeventraThemeTokens.typography.caption,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            DeventraGoldAccentSectionHeader(title = "Deskripsi Acara")

            // Deskripsi Acara
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.SurfaceContainerLowest)
                    .border(
                        width = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.OutlineVariant,
                        shape = DeventraShapes.Card
                    )
                    .padding(spacing.spaceMd),
                verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
            ) {
                Text(
                    text = event.description.ifBlank {
                        "Kegiatan akademik dan kemahasiswaan Universitas Islam Indonesia terbuka bagi sivitas akademika."
                    },
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Control)
                        .background(DeventraColors.GoldCream)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = DeventraColors.NavyDeep,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Benefit Peserta: E-Sertifikat resmi UII & pengakuan ${event.skpPoints}.",
                        style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.SemiBold),
                        color = DeventraColors.NavyDeep
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.spaceSm))
        }
    }

    if (showPosterLightbox) {
        DeventraFullscreenPosterDialog(
            title = event.title,
            posterUrl = event.posterUrl,
            localImageRes = event.localImageRes,
            onDismiss = { showPosterLightbox = false }
        )
    }

    val activeIdx = selectedGalleryIndex
    if (activeIdx != null && activeIdx in venuePhotos.indices) {
        VenueGalleryLightboxDialog(
            photos = venuePhotos,
            currentIndex = activeIdx,
            onIndexChange = { selectedGalleryIndex = it },
            onDismiss = { selectedGalleryIndex = null }
        )
    }
}

@Composable
private fun VenueGalleryLightboxDialog(
    photos: List<VenueGalleryPhoto>,
    currentIndex: Int,
    onIndexChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val photo = photos[currentIndex]
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(DeventraShapes.Large)
                .background(DeventraColors.SurfaceContainerLowest)
                .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Large)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = photo.buildingTag,
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.NavyDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Foto ${currentIndex + 1} dari ${photos.size}",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup galeri",
                        tint = DeventraColors.NavyDeep
                    )
                }
            }

            DeventraZoomableBox(
                resetKey = currentIndex,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.NavyDark)
                    .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Card)
            ) {
                Image(
                    painter = painterResource(id = photo.imageRes),
                    contentDescription = photo.caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Text(
                text = "Cubit atau ketuk 2x pada foto untuk memperbesar.",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )

            Text(
                text = photo.caption,
                style = DeventraThemeTokens.typography.bodyMd,
                color = DeventraColors.OnSurface
            )

            if (photos.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(DeventraShapes.Control)
                            .border(1.dp, DeventraColors.NavyDeep, DeventraShapes.Control)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = "Foto sebelumnya"
                            ) {
                                val prev = if (currentIndex == 0) photos.lastIndex else currentIndex - 1
                                onIndexChange(prev)
                            }
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = DeventraColors.NavyDeep,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Sebelumnya",
                            style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                            color = DeventraColors.NavyDeep
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(DeventraShapes.Control)
                            .background(DeventraColors.NavyDeep)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = "Foto berikutnya"
                            ) {
                                val next = (currentIndex + 1) % photos.size
                                onIndexChange(next)
                            }
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Berikutnya",
                            style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = DeventraColors.GoldMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetadataRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = DeventraColors.OnSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(DeventraShapes.Control)
                .background(DeventraColors.PrimaryFixed),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DeventraColors.NavyDeep,
                modifier = Modifier.size(16.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
            Text(
                text = value,
                style = DeventraThemeTokens.typography.labelLg,
                color = valueColor
            )
        }
    }
}
