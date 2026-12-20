package com.deventra.core.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.deventra.R
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SectionHeader(
    title: String,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = DeventraThemeTokens.typography.h2,
            color = DeventraColors.OnSurface
        )
        Text(
            text = actionText,
            style = DeventraThemeTokens.typography.labelMd,
            color = DeventraColors.Secondary,
            modifier = Modifier
                .clip(DeventraShapes.Small)
                .clickable(onClick = onActionClick)
                .padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun FeaturedHeroCarousel(
    events: List<EventItem>,
    onEventClick: (EventItem) -> Unit,
    onDetailClick: (EventItem) -> Unit,
    modifier: Modifier = Modifier,
    autoScrollEnabled: Boolean = true,
    autoScrollIntervalMs: Long = 4000L
) {
    if (events.isEmpty()) return

    key(events.size) {
        val isLooping = events.size > 1
        val virtualCount = if (isLooping) Int.MAX_VALUE else 1
        val startPage = if (isLooping) {
            (virtualCount / 2) - ((virtualCount / 2) % events.size)
        } else {
            0
        }
        val pagerState = rememberPagerState(initialPage = startPage, pageCount = { virtualCount })
        val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
        val lifecycleOwner = LocalLifecycleOwner.current
        val scope = rememberCoroutineScope()
        var manualResetTick by remember { mutableIntStateOf(0) }

        LaunchedEffect(autoScrollEnabled, autoScrollIntervalMs, events.size, isDragged, manualResetTick, pagerState) {
            if (!autoScrollEnabled || !isLooping || isDragged) return@LaunchedEffect
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    delay(autoScrollIntervalMs)
                    if (!pagerState.isScrollInProgress && pagerState.currentPage < virtualCount - 1) {
                        pagerState.animateScrollToPage(
                            page = pagerState.currentPage + 1,
                            animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
                        )
                    }
                }
            }
        }

        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = DeventraThemeTokens.spacing.margin),
                pageSpacing = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val item = events[page % events.size]
                FeaturedHeroBannerCard(
                    event = item,
                    heroImageOverrideRes = if (item.id == "evt-featured-01") {
                        R.drawable.uii_auditorium_kahar_muzakkir
                    } else {
                        null
                    },
                    onCardClick = { onEventClick(item) },
                    onDetailClick = { onDetailClick(item) }
                )
            }

            if (isLooping) {
                val currentRealIndex = pagerState.currentPage % events.size
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(events.size) { index ->
                        val isSelected = currentRealIndex == index
                        val dotWidth by animateDpAsState(
                            targetValue = if (isSelected) 18.dp else 6.dp,
                            animationSpec = tween(durationMillis = 250),
                            label = "heroDotWidth"
                        )
                        Box(
                            modifier = Modifier
                                .size(width = dotWidth, height = 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) DeventraColors.DeepNavy else DeventraColors.OutlineVariant
                                )
                                .clickable(role = Role.Button) {
                                    val targetPage = (pagerState.currentPage + (index - currentRealIndex))
                                        .coerceIn(0, virtualCount - 1)
                                    manualResetTick++
                                    scope.launch {
                                        pagerState.animateScrollToPage(
                                            page = targetPage,
                                            animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
                                        )
                                    }
                                }
                                .semantics {
                                    contentDescription = "Sorotan ${index + 1} dari ${events.size}"
                                }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FeaturedHeroBannerCard(
    event: EventItem,
    onCardClick: () -> Unit,
    onDetailClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes heroImageOverrideRes: Int? = null
) {
    val badgeText = when (event.id) {
        "evt-featured-01" -> "Seminar Nasional"
        else -> event.category.label
    }
    val shortDate = event.dateTime.substringBefore(" •").trim()
    val shortLocation = event.location.removeSuffix(" UII").trim()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(198.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0A2754))
            .clickable(onClick = onCardClick)
    ) {
        // Right-anchored campus / event photography
        Box(
            modifier = Modifier
                .fillMaxWidth(0.66f)
                .fillMaxHeight()
                .align(Alignment.CenterEnd)
        ) {
            if (heroImageOverrideRes != null) {
                Image(
                    painter = painterResource(id = heroImageOverrideRes),
                    contentDescription = event.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                DeventraEventImage(
                    posterUrl = event.posterUrl,
                    localImageRes = event.localImageRes,
                    contentDescription = event.title,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Smooth Deep Navy editorial gradient blending photo into crisp text zone
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        0.0f to Color(0xFF0A2754),
                        0.46f to Color(0xFF0D2E61),
                        0.66f to Color(0xD90D2E61),
                        0.84f to Color(0x4D0D2E61),
                        1.0f to Color.Transparent
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(0.76f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(DeventraColors.MutedGoldAccent)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = DeventraThemeTokens.typography.caption.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }

                Text(
                    text = event.title,
                    style = DeventraThemeTokens.typography.h2.copy(
                        fontSize = 18.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = shortDate,
                            style = DeventraThemeTokens.typography.caption.copy(fontSize = 11.sp),
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = shortLocation,
                            style = DeventraThemeTokens.typography.caption.copy(fontSize = 11.sp),
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Surface(
                onClick = onDetailClick,
                shape = RoundedCornerShape(10.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Lihat Detail",
                        style = DeventraThemeTokens.typography.labelMd.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = DeventraColors.DeepNavy
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = DeventraColors.DeepNavy,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedEventCard(
    event: EventItem,
    onCardClick: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderWidth = DeventraThemeTokens.dimensions.borderWidth
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(borderWidth, DeventraColors.OutlineVariant, DeventraShapes.Card)
            .clickable(onClick = onCardClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(DeventraColors.SurfaceContainer)
        ) {
            DeventraEventImage(
                posterUrl = event.posterUrl,
                localImageRes = event.localImageRes,
                contentDescription = event.title,
                modifier = Modifier.fillMaxSize()
            )
            DeventraFeaturedBadge(
                text = event.statusLabel,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DeventraThemeTokens.spacing.spaceMd),
            verticalArrangement = Arrangement.spacedBy(DeventraThemeTokens.spacing.spaceSm)
        ) {
            Text(
                text = event.title,
                style = DeventraThemeTokens.typography.h3,
                color = DeventraColors.OnSurface
            )

            EventMetadataList(
                dateTime = event.dateTime,
                location = event.location,
                iconSizeDp = 16
            )

            Spacer(modifier = Modifier.height(DeventraThemeTokens.spacing.spaceXs))

            DeventraPrimaryButton(
                text = "Daftar Sekarang",
                onClick = onRegisterClick
            )
        }
    }
}

@Composable
fun CompactHorizontalEventCard(
    event: EventItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimensions = DeventraThemeTokens.dimensions
    Column(
        modifier = modifier
            .width(dimensions.compactEventCardWidth)
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(dimensions.borderWidth, DeventraColors.OutlineVariant, DeventraShapes.Card)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(DeventraColors.SurfaceContainer)
        ) {
            DeventraEventImage(
                posterUrl = event.posterUrl,
                localImageRes = event.localImageRes,
                contentDescription = event.title,
                modifier = Modifier.fillMaxSize()
            )
            DeventraStatusBadge(
                text = event.statusLabel,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DeventraThemeTokens.spacing.spaceMd),
            verticalArrangement = Arrangement.spacedBy(DeventraThemeTokens.spacing.spaceSm)
        ) {
            Text(
                text = event.title,
                style = DeventraThemeTokens.typography.h3,
                color = DeventraColors.OnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            EventMetadataList(
                dateTime = event.dateTime,
                location = event.location,
                iconSizeDp = 15
            )
        }
    }
}

@Composable
fun StandardEventCard(
    event: EventItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderWidth = DeventraThemeTokens.dimensions.borderWidth
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(borderWidth, DeventraColors.OutlineVariant, DeventraShapes.Card)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(DeventraColors.SurfaceContainer)
        ) {
            DeventraEventImage(
                posterUrl = event.posterUrl,
                localImageRes = event.localImageRes,
                contentDescription = event.title,
                modifier = Modifier.fillMaxSize()
            )
            DeventraStatusBadge(
                text = event.statusLabel,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DeventraThemeTokens.spacing.spaceMd),
            verticalArrangement = Arrangement.spacedBy(DeventraThemeTokens.spacing.spaceSm)
        ) {
            Text(
                text = event.title,
                style = DeventraThemeTokens.typography.h3,
                color = DeventraColors.OnSurface
            )
            EventMetadataList(
                dateTime = event.dateTime,
                location = event.location,
                iconSizeDp = 15
            )
        }
    }
}

@Composable
private fun EventMetadataList(
    dateTime: String,
    location: String,
    iconSizeDp: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(DeventraThemeTokens.spacing.spaceXs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.CalendarToday,
                contentDescription = null,
                tint = DeventraColors.Primary,
                modifier = Modifier.size(iconSizeDp.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = dateTime,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = DeventraColors.Primary,
                modifier = Modifier.size(iconSizeDp.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = location,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
