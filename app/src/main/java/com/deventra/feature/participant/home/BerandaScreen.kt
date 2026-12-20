package com.deventra.feature.participant.home

import com.deventra.core.components.chipIcon
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.core.components.CompactHorizontalEventCard
import com.deventra.core.components.DeventraBrandHeaderLogo
import com.deventra.core.components.DeventraCampusBackdrop
import com.deventra.core.components.DeventraHeaderSheetEdge
import com.deventra.core.components.DeventraHeaderSheetLip
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraParticipantBottomBar
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraStatusBarProtection
import com.deventra.core.components.FeaturedHeroCarousel
import com.deventra.core.components.ParticipantNavTab
import com.deventra.core.components.SectionHeader
import com.deventra.core.components.StandardEventCard
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventItem

/**
 * Layar Beranda Peserta dengan header Deep Navy institusional UII beraksen lengkung emas,
 * watermark arsitektur kampus, pintasan pencarian ke Jelajahi, carousel sorotan,
 * pintasan kategori, dan navigasi bawah Deep Navy–Muted Gold. Pencarian & filter sebenarnya ada di Jelajahi.
 */
@Composable
fun BerandaScreen(
    uiState: BerandaUiState,
    onSearchClick: () -> Unit,
    onCategorySelected: (EventCategory) -> Unit,
    onNotificationClick: () -> Unit,
    onEventClick: (EventItem) -> Unit,
    onRegisterFeaturedClick: (EventItem) -> Unit,
    onSeeAllClick: (String) -> Unit,
    onBottomTabSelected: (ParticipantNavTab) -> Unit,
    modifier: Modifier = Modifier,
    onProfileClick: () -> Unit = {},
    onScanClick: (() -> Unit)? = null,
    onOrganizerModeClick: () -> Unit = {}
) {
    DeventraStatusBarIconEffect(lightIcons = true)

    val spacing = DeventraThemeTokens.spacing
    val dimensions = DeventraThemeTokens.dimensions

    val glass = rememberDeventraGlassState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        bottomBar = {
            DeventraParticipantBottomBar(
                glassState = glass,
                selectedTab = ParticipantNavTab.BERANDA,
                onTabSelected = onBottomTabSelected,
                onScanClick = onScanClick
            )
        }
    ) { innerPadding ->
        val listState = rememberLazyListState()
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .deventraGlassSource(glass),
                contentPadding = PaddingValues(bottom = spacing.spaceLg).plusBottom(innerPadding.calculateBottomPadding()),
                verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
            ) {
                // Deep Navy Institutional Hero Header (sesuai Gambar 1)
                item(key = "campus_hero_header") {
                    val navyTop = Color(0xFF0B2752)
                    val navyBottom = Color(0xFF071C3E)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(navyTop, navyBottom)
                                )
                            )
                    ) {
                        // Subtle monochrome-blended campus architecture watermark on top-right
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                        ) {
                            // Foto Boulevard UII dikaburkan dan dilapisi Deep Navy (pola teks-di-atas-foto
                            // Material/NN/g), sehingga tulisan gapura tidak bertabrakan dengan sapaan.
                            DeventraCampusBackdrop(
                                modifier = Modifier.matchParentSize(),
                                scrimTop = 0.50f,
                                scrimBottom = 0.80f,
                                verticalBias = -0.2f,
                                textSideScrim = 0.55f,
                                blurRadius = 6.dp
                            )

                            // Elegant gold ribbon sweep + curved bottom canvas cutout
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val w = size.width
                                val h = size.height

                                // Gold curved accent ribbon on lower-right
                                val goldRibbon = Path().apply {
                                    moveTo(w * 0.44f, h - 14.dp.toPx())
                                    cubicTo(
                                        w * 0.65f, h - 38.dp.toPx(),
                                        w * 0.84f, h - 62.dp.toPx(),
                                        w + 6.dp.toPx(), h - 72.dp.toPx()
                                    )
                                    lineTo(w + 6.dp.toPx(), h - 60.dp.toPx())
                                    cubicTo(
                                        w * 0.85f, h - 50.dp.toPx(),
                                        w * 0.67f, h - 28.dp.toPx(),
                                        w * 0.48f, h - 10.dp.toPx()
                                    )
                                    close()
                                }
                                drawPath(
                                    path = goldRibbon,
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0x00C99A42),
                                            Color(0xFFDAB05C),
                                            Color(0xFFE7C477)
                                        )
                                    )
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(
                                    start = spacing.margin,
                                    end = spacing.margin,
                                    top = 12.dp,
                                    bottom = 16.dp + DeventraHeaderSheetLip
                                )
                        ) {
                            // Top Row: White/Gold Deventra Logo + UII (left), Circular Bell + Avatar (right)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DeventraBrandHeaderLogo(
                                    subtitle = "Universitas Islam Indonesia",
                                    logoSize = 32.dp,
                                    onDarkSurface = true
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    IconButton(onClick = onNotificationClick) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.08f))
                                                .border(
                                                    width = 1.dp,
                                                    color = Color.White.copy(alpha = 0.28f),
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Notifications,
                                                contentDescription = if (uiState.unreadNotificationCount > 0) {
                                                    "Notifikasi, ada pesan belum dibaca"
                                                } else {
                                                    "Notifikasi"
                                                },
                                                tint = DeventraColors.GoldMuted,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            if (uiState.unreadNotificationCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .offset(x = (-6).dp, y = 6.dp)
                                                        .size(10.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFFEF4444))
                                                        .border(1.5.dp, navyTop, CircleShape)
                                                )
                                            }
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable(onClick = onProfileClick),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        DeventraEventImage(
                                            posterUrl = uiState.userAvatarUrl,
                                            localImageRes = uiState.userLocalAvatarRes,
                                            contentDescription = "Profil ${uiState.userName}",
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .border(2.dp, Color.White, CircleShape)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Greeting Headline & Subtitle
                            Column(
                                modifier = Modifier.fillMaxWidth(0.80f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Halo, ${uiState.userName}! \uD83D\uDC4B",
                                    style = DeventraThemeTokens.typography.h1.copy(
                                        fontSize = 22.sp,
                                        lineHeight = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        shadow = GreetingTextShadow
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "Temukan dan ikuti berbagai kegiatan menarik di lingkungan UII.",
                                    style = DeventraThemeTokens.typography.bodyMd.copy(
                                        lineHeight = 19.sp,
                                        shadow = GreetingTextShadow
                                    ),
                                    color = Color.White.copy(alpha = 0.90f)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Pintasan pencarian: membuka Jelajahi, satu-satunya tempat cari & filter acara
                            BerandaSearchShortcut(
                                placeholder = "Cari acara, seminar, workshop...",
                                onClick = onSearchClick
                            )
                        }

                        // Header navy lurus; lengkungan ada di latar halaman (putih)
                        DeventraHeaderSheetEdge(modifier = Modifier.align(Alignment.BottomCenter))
                    }
                }

                // Tombol kapsul Mode Panitia (di bawah pencarian, di atas carousel banner)
                if (uiState.organizerPillState != BerandaOrganizerPillState.HIDDEN) {
                    item(key = "organizer_mode_capsule") {
                        BerandaOrganizerModeCapsule(
                            state = uiState.organizerPillState,
                            onClick = onOrganizerModeClick,
                            modifier = Modifier.padding(horizontal = spacing.margin)
                        )
                    }
                }

                // Featured Hero Carousel + Page Indicators (tetap tampil di semua kategori)
                if (uiState.featuredBannerEvents.isNotEmpty()) {
                    item(key = "featured_hero_carousel") {
                        FeaturedHeroCarousel(
                            events = uiState.featuredBannerEvents,
                            onEventClick = onEventClick,
                            onDetailClick = onRegisterFeaturedClick
                        )
                    }
                }

                // Section: Acara Mendatang + filter kategori langsung di tempat
                if (uiState.upcomingEvents.isNotEmpty()) {
                    item(key = "upcoming_section") {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)) {
                            SectionHeader(
                                title = "Acara Mendatang",
                                actionText = "Lihat Semua",
                                onActionClick = { onSeeAllClick("Acara Mendatang") },
                                modifier = Modifier.padding(horizontal = spacing.margin)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = spacing.margin),
                                horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                            ) {
                                items(
                                    items = uiState.categories,
                                    key = { it.name }
                                ) { category ->
                                    DeventraCategoryChip(
                                        label = category.label,
                                        selected = category == uiState.selectedCategory,
                                        leadingIcon = category.chipIcon(),
                                        onClick = { onCategorySelected(category) }
                                    )
                                }
                            }
                            // Isi daftar berganti pudar saat kategori diganti; daftar kembali ke awal.
                            AnimatedContent(
                                targetState = uiState.selectedCategory,
                                transitionSpec = {
                                    (fadeIn(tween(220, delayMillis = 60)) + slideInHorizontally(tween(320)) { it / 12 })
                                        .togetherWith(fadeOut(tween(120)))
                                },
                                label = "upcomingFilter"
                            ) { category ->
                                val events = if (category == EventCategory.SEMUA) {
                                    uiState.upcomingEvents
                                } else {
                                    uiState.upcomingEvents.filter { it.category == category }
                                }
                                if (events.isEmpty()) {
                                    Text(
                                        text = "Belum ada acara ${category.label.lowercase()} mendatang.",
                                        style = DeventraThemeTokens.typography.bodyMd,
                                        color = DeventraColors.OnSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = spacing.margin, vertical = spacing.spaceMd)
                                    )
                                } else {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = spacing.margin),
                                        horizontalArrangement = Arrangement.spacedBy(spacing.gutter)
                                    ) {
                                        items(
                                            items = events,
                                            key = { it.id }
                                        ) { event ->
                                            CompactHorizontalEventCard(
                                                event = event,
                                                onClick = { onEventClick(event) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section: Acara Populer
                if (uiState.popularEvents.isNotEmpty()) {
                    item(key = "popular_section") {
                        Column(
                            modifier = Modifier.padding(horizontal = spacing.margin),
                            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
                        ) {
                            SectionHeader(
                                title = "Acara Populer",
                                actionText = "Lihat Semua",
                                onActionClick = { onSeeAllClick("Acara Populer") }
                            )
                            uiState.popularEvents.forEach { event ->
                                StandardEventCard(
                                    event = event,
                                    onClick = { onEventClick(event) }
                                )
                            }
                        }
                    }
                }

                // Section: Rekomendasi Untukmu
                if (uiState.recommendedEvents.isNotEmpty()) {
                    item(key = "recommended_section") {
                        Column(
                            modifier = Modifier.padding(horizontal = spacing.margin),
                            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
                        ) {
                            SectionHeader(
                                title = "Rekomendasi Untukmu",
                                actionText = "Lihat Semua",
                                onActionClick = { onSeeAllClick("Rekomendasi Untukmu") }
                            )
                            uiState.recommendedEvents.forEach { event ->
                                StandardEventCard(
                                    event = event,
                                    onClick = { onEventClick(event) }
                                )
                            }
                        }
                    }
                }

                // Empty State jika belum ada acara yang dipublikasikan
                if (!uiState.hasAnyVisibleEvents) {
                    item(key = "empty_state") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.margin)
                                .clip(DeventraShapes.Card)
                                .background(DeventraColors.SurfaceContainerLowest)
                                .border(dimensions.borderWidth, DeventraColors.OutlineVariant, DeventraShapes.Card)
                                .padding(spacing.spaceLg),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                        ) {
                            Text(
                                text = "Belum ada acara",
                                style = DeventraThemeTokens.typography.h3,
                                color = DeventraColors.OnSurface
                            )
                            Text(
                                text = "Belum ada acara kampus yang dipublikasikan. Cek kembali nanti atau buka Jelajahi.",
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = DeventraColors.OnSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(spacing.spaceXs))
                            DeventraSecondaryButton(
                                text = "Buka Jelajahi",
                                onClick = onSearchClick
                            )
                        }
                    }
                }
            }

            // Header navy ikut tergulir; jaga jam & ikon status bar tetap terbaca saat konten di bawahnya.
            DeventraStatusBarProtection(
                visible = {
                    listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
                }
            )
        }
    }
}

@Composable
private fun BerandaOrganizerModeCapsule(
    state: BerandaOrganizerPillState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isVerified = state == BerandaOrganizerPillState.VERIFIED
    val containerColor = if (isVerified) Color(0xFF154384) else Color(0xFFFACC15)
    val contentColor = if (isVerified) Color.White else Color(0xFF1E293B)
    val subTextColor = Color(0xFF422006)
    val borderColor = if (isVerified) Color.Transparent else Color(0xFFD97706)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (isVerified) 48.dp else 52.dp)
            .clip(CircleShape)
            .background(containerColor)
            .then(
                if (!isVerified) {
                    Modifier.border(width = 1.dp, color = borderColor, shape = CircleShape)
                } else {
                    Modifier
                }
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (isVerified) Icons.Rounded.VerifiedUser else Icons.Rounded.Schedule,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Mode Panitia",
                style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1
            )
            if (!isVerified) {
                Text(
                    text = "Menunggu verifikasi",
                    style = DeventraThemeTokens.typography.caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = subTextColor,
                    maxLines = 1
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun BerandaScreenPreview() {
    DeventraTheme {
        BerandaScreen(
            uiState = BerandaUiState(userName = "Ahmad Fauzan"),
            onSearchClick = {},
            onCategorySelected = {},
            onNotificationClick = {},
            onEventClick = {},
            onRegisterFeaturedClick = {},
            onSeeAllClick = {},
            onBottomTabSelected = {}
        )
    }
}

/** Tampilan kolom cari yang bisa diketuk; pencarian sebenarnya dilakukan di Jelajahi. */
@Composable
private fun BerandaSearchShortcut(
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = DeventraThemeTokens.dimensions.inputHeight)
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .clickable(role = Role.Button, onClickLabel = "Buka Jelajahi", onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = DeventraColors.OnSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = placeholder,
            style = DeventraThemeTokens.typography.bodyMd,
            color = DeventraColors.OnSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

/** Bayangan tipis di belakang teks sapaan, rapat ke huruf agar tidak terlihat timbul. */
private val GreetingTextShadow = Shadow(color = Color.Black.copy(alpha = 0.35f), offset = Offset(0f, 1f), blurRadius = 6f)
