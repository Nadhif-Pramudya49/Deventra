package com.deventra.feature.participant.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.R
import com.deventra.core.components.CompactHorizontalEventCard
import com.deventra.core.components.DeventraBrandHeaderLogo
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraParticipantBottomBar
import com.deventra.core.components.DeventraSearchBar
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
 * watermark arsitektur kampus, search bar penuh tanpa tombol filter tambahan,
 * carousel sorotan, dan navigasi bawah Deep Navy–Muted Gold.
 */
@Composable
fun BerandaScreen(
    uiState: BerandaUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (EventCategory) -> Unit,
    onResetFilters: () -> Unit,
    onNotificationClick: () -> Unit,
    onEventClick: (EventItem) -> Unit,
    onRegisterFeaturedClick: (EventItem) -> Unit,
    onSeeAllClick: (String) -> Unit,
    onBottomTabSelected: (ParticipantNavTab) -> Unit,
    modifier: Modifier = Modifier,
    onProfileClick: () -> Unit = {}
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
                onTabSelected = onBottomTabSelected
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
                            Image(
                                painter = painterResource(id = R.drawable.bg_campus_uii_header),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth(0.68f)
                                    .height(215.dp)
                                    .align(Alignment.TopEnd)
                                    .alpha(0.22f)
                            )
                            // Horizontal & vertical Deep Navy fade so watermark blends seamlessly
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.72f)
                                    .height(225.dp)
                                    .align(Alignment.TopEnd)
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            0.0f to navyTop,
                                            0.38f to Color(0xCC0B2752),
                                            1.0f to Color(0x220B2752)
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.72f)
                                    .height(225.dp)
                                    .align(Alignment.TopEnd)
                                    .background(
                                        brush = Brush.verticalGradient(
                                            0.0f to Color(0x550B2752),
                                            0.68f to Color.Transparent,
                                            1.0f to navyBottom
                                        )
                                    )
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

                                // Gentle arched wave cutout into Background canvas
                                val waveCut = Path().apply {
                                    moveTo(0f, h - 22.dp.toPx())
                                    cubicTo(
                                        w * 0.32f, h - 2.dp.toPx(),
                                        w * 0.70f, h - 2.dp.toPx(),
                                        w, h - 22.dp.toPx()
                                    )
                                    lineTo(w, h + 1.dp.toPx())
                                    lineTo(0f, h + 1.dp.toPx())
                                    close()
                                }
                                drawPath(
                                    path = waveCut,
                                    color = DeventraColors.Background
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
                                    bottom = 28.dp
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
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            if (uiState.unreadNotificationCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .offset(x = (-6).dp, y = 6.dp)
                                                        .size(9.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFFE3BE76))
                                                        .border(1.dp, navyTop, CircleShape)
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
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "Temukan dan ikuti berbagai kegiatan menarik di lingkungan UII.",
                                    style = DeventraThemeTokens.typography.bodyMd.copy(
                                        lineHeight = 19.sp
                                    ),
                                    color = Color.White.copy(alpha = 0.86f)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Search Bar penuh tanpa tombol filter di sampingnya
                            DeventraSearchBar(
                                query = uiState.searchQuery,
                                onQueryChange = onSearchQueryChange,
                                placeholder = "Cari acara, seminar, workshop..."
                            )
                        }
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

                // Horizontal Event Category Shortcuts
                item(key = "category_chips") {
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
                                onClick = { onCategorySelected(category) }
                            )
                        }
                    }
                }

                // Section: Acara Mendatang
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
                                horizontalArrangement = Arrangement.spacedBy(spacing.gutter)
                            ) {
                                items(
                                    items = uiState.upcomingEvents,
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

                // Empty State jika pencarian atau filter tidak menghasilkan acara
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
                                text = "Acara tidak ditemukan",
                                style = DeventraThemeTokens.typography.h3,
                                color = DeventraColors.OnSurface
                            )
                            Text(
                                text = "Coba gunakan kata kunci lain atau ubah filter kategori acara.",
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = DeventraColors.OnSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(spacing.spaceXs))
                            DeventraSecondaryButton(
                                text = "Atur Ulang Filter",
                                onClick = onResetFilters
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

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun BerandaScreenPreview() {
    DeventraTheme {
        BerandaScreen(
            uiState = BerandaUiState(userName = "Ahmad Fauzan"),
            onSearchQueryChange = {},
            onCategorySelected = {},
            onResetFilters = {},
            onNotificationClick = {},
            onEventClick = {},
            onRegisterFeaturedClick = {},
            onSeeAllClick = {},
            onBottomTabSelected = {}
        )
    }
}
