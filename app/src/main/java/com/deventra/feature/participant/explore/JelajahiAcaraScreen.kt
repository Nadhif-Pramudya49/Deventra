package com.deventra.feature.participant.explore

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.chipIcon
import com.deventra.core.components.DeventraDarkBrandTopBar
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraFilterChipDropdown
import com.deventra.core.components.DeventraParticipantBottomBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSearchBar
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.ParticipantNavTab
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventBenefit
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventDateFilter
import com.deventra.data.model.EventItem
import com.deventra.data.local.preferences.ExploreLayout
import kotlinx.coroutines.delay

/**
 * Layar Jelajahi Acara sesuai referensi Gambar 3: Top Bar Deep Navy, tajuk beraksen emas,
 * badge acara aktif krem-emas, chip kategori berikon, filter tanggal & lokasi, dan kartu acara
 * berpanel bawah Deep Navy dengan tombol CTA Muted Gold.
 */
@Composable
fun JelajahiAcaraScreen(
    uiState: JelajahiUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (EventCategory) -> Unit,
    onDateFilterSelected: (String) -> Unit,
    onLocationSelected: (String) -> Unit,
    onResetFilters: () -> Unit,
    onNotificationClick: () -> Unit,
    onEventClick: (EventItem) -> Unit,
    onBottomTabSelected: (ParticipantNavTab) -> Unit,
    modifier: Modifier = Modifier,
    onScanClick: (() -> Unit)? = null,
    onBenefitSelected: (EventBenefit?) -> Unit = {},
    onSearchFocusConsumed: () -> Unit = {},
    onLayoutChange: (ExploreLayout) -> Unit = {}
) {
    DeventraStatusBarIconEffect(lightIcons = true)

    val spacing = DeventraThemeTokens.spacing
    val deepNavy = Color(0xFF0B2752)
    val gridState = rememberLazyGridState()
    val isGrid = uiState.layout == ExploreLayout.GRID
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val glass = rememberDeventraGlassState()

    LaunchedEffect(uiState.shouldFocusSearch) {
        if (uiState.shouldFocusSearch) {
            gridState.scrollToItem(0)
            delay(150)
            runCatching {
                searchFocusRequester.requestFocus()
                keyboardController?.show()
            }
            onSearchFocusConsumed()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraDarkBrandTopBar(
                hasUnreadNotifications = uiState.unreadNotificationCount > 0,
                onNotificationClick = onNotificationClick
            )
        },
        bottomBar = {
            DeventraParticipantBottomBar(
                glassState = glass,
                selectedTab = ParticipantNavTab.JELAJAHI,
                onTabSelected = onBottomTabSelected,
                onScanClick = onScanClick
            )
        }
    ) { innerPadding ->
        // Satu LazyVerticalGrid untuk seluruh layar: bagian atas memakai lebar penuh (GridItemSpan),
        // kartu acara 1 kolom (Daftar) atau 2 kolom (Grid) sesuai pilihan pengguna.
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isGrid) 2 else 1),
            state = gridState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding.withoutBottom())
                .deventraGlassSource(glass),
            contentPadding = PaddingValues(vertical = spacing.spaceMd).plusBottom(innerPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            // Section Title + Active Count Pill
            fullLineItem(key = "title") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Jelajahi Acara",
                            style = DeventraThemeTokens.typography.h1.copy(
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = deepNavy
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFF6E3B4))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = deepNavy,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${uiState.events.size} Acara Aktif",
                            style = DeventraThemeTokens.typography.labelMd.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = deepNavy
                        )
                    }
                }
            }

            // Search Bar
            fullLineItem(key = "search") {
                DeventraSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "Cari acara, organisasi, atau topik...",
                    focusRequester = searchFocusRequester,
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            // Category Chips with Icons
            fullLineItem(key = "categories") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    items(uiState.categories, key = { it.name }) { category ->
                        DeventraCategoryChip(
                            label = category.label,
                            selected = category == uiState.selectedCategory,
                            leadingIcon = category.chipIcon(),
                            onClick = { onCategorySelected(category) }
                        )
                    }
                }
            }

            // Date & Location Dropdown Filters
            fullLineItem(key = "date_location") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    DeventraFilterChipDropdown(
                        selectedValue = uiState.selectedDateFilter.label,
                        options = EventDateFilter.entries.map { it.label },
                        onSelected = onDateFilterSelected,
                        isActiveFilter = uiState.selectedDateFilter != EventDateFilter.SEMUA,
                        leadingIcon = Icons.Outlined.CalendarToday,
                        modifier = Modifier.weight(1f)
                    )
                    DeventraFilterChipDropdown(
                        selectedValue = uiState.selectedLocation,
                        options = uiState.locationOptions,
                        onSelected = onLocationSelected,
                        isActiveFilter = uiState.selectedLocation != "Semua Lokasi",
                        leadingIcon = Icons.Outlined.LocationOn,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Benefit Filter Chips
            fullLineItem(key = "benefits") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    item(key = "benefit_all") {
                        DeventraCategoryChip(
                            label = "Semua Benefit",
                            selected = uiState.selectedBenefit == null,
                            onClick = { onBenefitSelected(null) }
                        )
                    }
                    items(EventBenefit.entries, key = { it.name }) { benefit ->
                        DeventraCategoryChip(
                            label = benefit.label,
                            selected = uiState.selectedBenefit == benefit,
                            onClick = { onBenefitSelected(benefit) }
                        )
                    }
                }
            }

            // Event Cards or Empty State
            if (uiState.events.isEmpty()) {
                fullLineItem(key = "empty") {
                    ExploreEmptyStateCard(
                        onResetFilters = onResetFilters,
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            } else {
                fullLineItem(key = "layout_toggle") {
                    ExploreLayoutToggle(
                        selected = uiState.layout,
                        onSelected = onLayoutChange,
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
                itemsIndexed(uiState.events, key = { _, event -> event.id }) { index, event ->
                    val registered = uiState.registeredEventIds.contains(event.id)
                    if (isGrid) {
                        // Kolom kiri: margin layar di kiri; kolom kanan: margin di kanan. Celah tengah = spaceSm.
                        val half = spacing.spaceSm / 2
                        val cellPadding = if (index % 2 == 0) {
                            Modifier.padding(start = spacing.margin, end = half)
                        } else {
                            Modifier.padding(start = half, end = spacing.margin)
                        }
                        ExploreEventGridCard(
                            event = event,
                            isAlreadyRegistered = registered,
                            onClick = { onEventClick(event) },
                            modifier = Modifier.animateItem().then(cellPadding)
                        )
                    } else {
                        ExploreEventCard(
                            event = event,
                            isAlreadyRegistered = registered,
                            onClick = { onEventClick(event) },
                            modifier = Modifier.animateItem().padding(horizontal = spacing.margin)
                        )
                    }
                }
            }

            fullLineItem(key = "bottom_spacer") { Spacer(modifier = Modifier.height(spacing.spaceSm)) }
        }
    }
}

/** Item grid selebar satu baris penuh (judul, pencarian, filter, keadaan kosong). */
private fun LazyGridScope.fullLineItem(
    key: String,
    content: @Composable LazyGridItemScope.() -> Unit
) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }, content = content)
}

/** Pilihan tampilan Daftar / Grid (segmented, dapat diakses pembaca layar sebagai tombol radio). */
@Composable
private fun ExploreLayoutToggle(
    selected: ExploreLayout,
    onSelected: (ExploreLayout) -> Unit,
    modifier: Modifier = Modifier
) {
    val deepNavy = Color(0xFF0B2752)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Tampilan",
            style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.SemiBold),
            color = DeventraColors.OnSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(DeventraColors.SurfaceContainer)
                .padding(3.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            ExploreLayout.entries.forEach { layout ->
                val isSelected = layout == selected
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isSelected) deepNavy else Color.Transparent)
                        .selectable(
                            selected = isSelected,
                            onClick = { onSelected(layout) },
                            role = Role.RadioButton
                        )
                        .semantics { contentDescription = "Tampilan ${layout.label}" }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (layout == ExploreLayout.GRID) Icons.Outlined.GridView else Icons.Outlined.ViewAgenda,
                        contentDescription = null,
                        tint = if (isSelected) Color.White else deepNavy,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = layout.label,
                        style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isSelected) Color.White else deepNavy
                    )
                }
            }
        }
    }
}

/** Kartu ringkas untuk tampilan Grid 2 kolom: poster, judul 2 baris, tanggal, lokasi, sisa kuota. */
@Composable
private fun ExploreEventGridCard(
    event: EventItem,
    isAlreadyRegistered: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deepNavy = Color(0xFF0B2752)
    val warmCream = Color(0xFFF6E3B4)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(deepNavy)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .background(DeventraColors.SurfaceContainer)
        ) {
            DeventraEventImage(
                posterUrl = event.posterUrl,
                localImageRes = event.localImageRes,
                contentDescription = event.title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(deepNavy)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = event.category.label,
                    style = DeventraThemeTokens.typography.caption.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
            }
            when {
                isAlreadyRegistered -> Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(warmCream)
                        .padding(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Terdaftar",
                        tint = deepNavy,
                        modifier = Modifier.size(13.dp)
                    )
                }
                event.isQuotaFull -> Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(DeventraColors.ErrorContainer)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Penuh",
                        style = DeventraThemeTokens.typography.caption.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                        color = DeventraColors.OnErrorContainer
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = event.title,
                style = DeventraThemeTokens.typography.bodyMd.copy(
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                // Selalu 2 baris agar kartu sebaris sama tinggi.
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            ExploreGridMetaLine(icon = Icons.Outlined.CalendarToday, text = event.dateTime)
            ExploreGridMetaLine(icon = Icons.Outlined.LocationOn, text = event.location)
            Text(
                text = if (event.isQuotaFull) "Kuota penuh" else "Sisa ${event.remainingQuota} kuota",
                style = DeventraThemeTokens.typography.caption.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                color = if (event.isQuotaFull) Color(0xFFFCA5A5) else warmCream
            )
        }
    }
}

@Composable
private fun ExploreGridMetaLine(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            style = DeventraThemeTokens.typography.caption.copy(fontSize = 11.sp),
            color = Color.White.copy(alpha = 0.88f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ExploreEventCard(
    event: EventItem,
    isAlreadyRegistered: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deepNavy = Color(0xFF0B2752)
    val deepNavyDarker = Color(0xFF071C3E)
    val warmGold = Color(0xFFE3BE76)
    val warmCream = Color(0xFFF6E3B4)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(deepNavy)
            .clickable(onClick = onClick)
    ) {
        // Poster Header with Category & Registration Status Badges + Curved Gold Accent
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9.4f)
                .background(DeventraColors.SurfaceContainer)
        ) {
            DeventraEventImage(
                posterUrl = event.posterUrl,
                localImageRes = event.localImageRes,
                contentDescription = event.title,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom subtle navy & gold sweep transitioning into lower navy panel
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val goldSweep = Path().apply {
                    moveTo(w * 0.62f, h)
                    cubicTo(
                        w * 0.78f, h - 8.dp.toPx(),
                        w * 0.90f, h - 24.dp.toPx(),
                        w, h - 38.dp.toPx()
                    )
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = goldSweep,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFC99D4A), Color(0xFFE6C378))
                    )
                )

                val navyCut = Path().apply {
                    moveTo(w * 0.68f, h)
                    cubicTo(
                        w * 0.82f, h - 4.dp.toPx(),
                        w * 0.92f, h - 14.dp.toPx(),
                        w, h - 24.dp.toPx()
                    )
                    lineTo(w, h + 1.dp.toPx())
                    close()
                }
                drawPath(path = navyCut, color = deepNavy)
            }

            // Category Pill (Top-Left)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(deepNavy)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = event.category.label,
                    style = DeventraThemeTokens.typography.labelMd.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color.White
                )
            }

            // Registered / Quota Full Pill (Top-Right)
            when {
                isAlreadyRegistered -> {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(warmCream)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = deepNavy,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Terdaftar",
                            style = DeventraThemeTokens.typography.labelMd.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = deepNavy
                        )
                    }
                }

                event.isQuotaFull -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(DeventraColors.ErrorContainer)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Kuota Penuh",
                            style = DeventraThemeTokens.typography.labelMd.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = DeventraColors.OnErrorContainer
                        )
                    }
                }
            }
        }

        // Deep Navy Information Panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(deepNavy, deepNavyDarker)
                    )
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.04f),
                    radius = size.width * 0.42f,
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.88f, size.height * 0.72f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = event.title,
                    style = DeventraThemeTokens.typography.h2.copy(
                        fontSize = 19.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExploreMetadataLine(
                        icon = Icons.Outlined.AccountBalance,
                        text = event.organizer
                    )
                    ExploreMetadataLine(
                        icon = Icons.Outlined.CalendarToday,
                        text = event.dateTime
                    )
                    ExploreMetadataLine(
                        icon = Icons.Outlined.LocationOn,
                        text = event.location
                    )
                }

                if (event.benefits.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(event.benefits.take(3), key = { it.name }) { benefit ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(warmCream.copy(alpha = 0.20f))
                                    .border(
                                        width = 0.8.dp,
                                        color = warmGold.copy(alpha = 0.55f),
                                        shape = CircleShape
                                    )
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = benefit.label,
                                    style = DeventraThemeTokens.typography.caption.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = warmCream
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(top = 2.dp),
                    thickness = 1.dp,
                    color = Color.White.copy(alpha = 0.16f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Groups,
                            contentDescription = null,
                            tint = if (event.isQuotaFull) Color(0xFFFCA5A5) else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (event.isQuotaFull) {
                                "Kuota Penuh (${event.totalQuota}/${event.totalQuota})"
                            } else {
                                "Sisa ${event.remainingQuota} kuota"
                            },
                            style = DeventraThemeTokens.typography.labelMd.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = if (event.isQuotaFull) Color(0xFFFCA5A5) else Color.White
                        )
                    }

                    Surface(
                        onClick = onClick,
                        shape = CircleShape,
                        color = warmGold
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Lihat Detail",
                                style = DeventraThemeTokens.typography.labelMd.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = deepNavy
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = deepNavy,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreMetadataLine(
    icon: ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = DeventraThemeTokens.typography.bodyMd.copy(fontSize = 13.sp),
            color = Color.White.copy(alpha = 0.90f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ExploreEmptyStateCard(
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .padding(spacing.spaceLg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
    ) {
        Icon(
            imageVector = Icons.Outlined.EventBusy,
            contentDescription = null,
            tint = DeventraColors.Secondary,
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = "Tidak ada acara yang cocok",
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.OnSurface
        )
        Text(
            text = "Coba ubah kata kunci pencarian, kategori, tanggal, atau lokasi kampus.",
            style = DeventraThemeTokens.typography.bodyMd,
            color = DeventraColors.OnSurfaceVariant
        )
        Spacer(modifier = Modifier.height(spacing.spaceXs))
        DeventraPrimaryButton(
            text = "Atur Ulang Filter",
            onClick = onResetFilters
        )
    }
}
