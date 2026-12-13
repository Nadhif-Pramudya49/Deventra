package com.deventra.feature.participant.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.deventra.core.components.CompactHorizontalEventCard
import com.deventra.core.components.DeventraBrandTopBar
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraParticipantBottomBar
import com.deventra.core.components.DeventraSearchBar
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.FeaturedEventCard
import com.deventra.core.components.ParticipantNavTab
import com.deventra.core.components.SectionHeader
import com.deventra.core.components.StandardEventCard
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventItem

/**
 * Layar Beranda Peserta yang diterjemahkan dari docs/stitch-reference/beranda/.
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
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val dimensions = DeventraThemeTokens.dimensions

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraBrandTopBar(
                hasUnreadNotifications = uiState.unreadNotificationCount > 0,
                onNotificationClick = onNotificationClick
            )
        },
        bottomBar = {
            DeventraParticipantBottomBar(
                selectedTab = ParticipantNavTab.BERANDA,
                onTabSelected = onBottomTabSelected
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = spacing.spaceMd, bottom = spacing.spaceLg),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceLg)
        ) {
            // Greeting Header
            item(key = "greeting") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin),
                    verticalArrangement = Arrangement.spacedBy(spacing.spaceXs)
                ) {
                    Text(
                        text = "Halo, ${uiState.userName}",
                        style = DeventraThemeTokens.typography.h1,
                        color = DeventraColors.OnSurface
                    )
                    Text(
                        text = "Temukan kegiatan kampus UII hari ini",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            }

            // Search Bar
            item(key = "search_bar") {
                DeventraSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "Cari seminar, workshop, atau kompetisi...",
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            // Featured Event Banner Card
            if (uiState.featuredEvent != null) {
                item(key = "featured_event") {
                    FeaturedEventCard(
                        event = uiState.featuredEvent,
                        onCardClick = { onEventClick(uiState.featuredEvent) },
                        onRegisterClick = { onRegisterFeaturedClick(uiState.featuredEvent) },
                        modifier = Modifier.padding(horizontal = spacing.margin)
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
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun BerandaScreenPreview() {
    DeventraTheme {
        BerandaScreen(
            uiState = BerandaUiState(),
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
