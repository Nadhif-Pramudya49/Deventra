package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventItem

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
