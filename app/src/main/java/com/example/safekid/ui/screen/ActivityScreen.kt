package com.example.safekid.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safekid.data.model.ActivityItem
import com.example.safekid.data.model.ActivityStatus
import com.example.safekid.ui.activity.ActivityUiState
import com.example.safekid.ui.components.SafeKidTopAppBar
import com.example.safekid.ui.theme.BackgroundLight
import com.example.safekid.ui.theme.CardBorder
import com.example.safekid.ui.theme.GreenAllowed
import com.example.safekid.ui.theme.GreenAllowedBg
import com.example.safekid.ui.theme.PrimaryTeal
import com.example.safekid.ui.theme.RedAlert
import com.example.safekid.ui.theme.RedAlertBg
import com.example.safekid.ui.theme.RedAlertBorder
import com.example.safekid.ui.theme.SurfaceWhite
import com.example.safekid.ui.theme.TextPrimary
import com.example.safekid.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityScreen(
    uiState: ActivityUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (Int) -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToFavorites: () -> Unit
) {
    val filters = listOf(
        "Semua (${uiState.totalCount})",
        "Perlu Ditinjau (${uiState.reviewCount})",
        "Diblokir (${uiState.blockedCount})"
    )
    val todayLabel = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())

    Scaffold(
        topBar = {
            SafeKidTopAppBar(onOpenFavorites = onNavigateToFavorites)
        },
        containerColor = BackgroundLight
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Device Selector Box
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFCBD5E1)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF64748B))
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Perangkat demo: Agus (Galaxy Tab A)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Status contoh; belum tersambung ke pemantauan",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Cari domain atau nama situs...",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceWhite,
                        unfocusedContainerColor = SurfaceWhite,
                        focusedBorderColor = PrimaryTeal,
                        unfocusedBorderColor = CardBorder
                    ),
                    singleLine = true
                )
            }

            // Filter Chips Row
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filters.size) { index ->
                        val isSelected = uiState.selectedFilterIndex == index
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectFilter(index) },
                            label = {
                                Text(
                                    text = filters[index],
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryTeal,
                                selectedLabelColor = SurfaceWhite,
                                containerColor = SurfaceWhite,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = CardBorder,
                                selectedBorderColor = PrimaryTeal
                            )
                        )
                    }
                }
            }

            // Date Picker Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Hari ini, $todayLabel",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "Waktu perangkat",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(GreenAllowedBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Ganti ∨",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GreenAllowed
                            )
                        }
                    }
                }
            }

            // Log List Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LOG RIWAYAT DOMAIN",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569)
                    )
                    Text(
                        text = "Demo lokal",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GreenAllowed
                    )
                }
            }

            // Empty State handling if no activity logs exist
            if (uiState.activities.isEmpty()) {
                item {
                    EmptyStateCard(
                        message = if (uiState.searchQuery.isBlank() && uiState.selectedFilterIndex == 0) {
                            "Belum ada catatan demo. Gunakan Pemeriksaan Domain untuk membuat catatan."
                        } else {
                            "Tidak ada aktivitas yang cocok dengan pencarian atau filter ini."
                        }
                    )
                }
            } else {
                items(uiState.activities, key = { it.id }) { activity ->
                    LogItemCard(
                        item = activity,
                        onClick = { onNavigateToDetail(activity.id) }
                    )
                }
            }

            // Footer Protected Notice
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Data pemeriksaan demo lokal",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Riwayat ini tidak berasal dari pemantauan lalu lintas internet perangkat anak.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun LogItemCard(
    item: ActivityItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(
            1.dp,
            if (item.status == ActivityStatus.PERLU_DITINJAU) RedAlertBorder else CardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val iconBg = when (item.status) {
                ActivityStatus.PERLU_DITINJAU -> RedAlertBg
                ActivityStatus.DIBLOKIR -> RedAlertBg
                ActivityStatus.DIZINKAN -> if (item.category.contains("Edukasi")) Color(0xFFE0F2FE) else GreenAllowedBg
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                when {
                    item.status == ActivityStatus.PERLU_DITINJAU -> Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = RedAlert,
                        modifier = Modifier.size(18.dp)
                    )
                    item.status == ActivityStatus.DIBLOKIR -> Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        tint = RedAlert,
                        modifier = Modifier.size(18.dp)
                    )
                    item.domainName.contains("youtube") -> Icon(
                        imageVector = Icons.Outlined.PlayCircle,
                        contentDescription = null,
                        tint = Color(0xFF0284C7),
                        modifier = Modifier.size(18.dp)
                    )
                    item.category == "Game" -> Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = Color(0xFF334155),
                        modifier = Modifier.size(18.dp)
                    )
                    else -> Icon(
                        imageVector = Icons.Outlined.Book,
                        contentDescription = null,
                        tint = GreenAllowed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.domainName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.status == ActivityStatus.PERLU_DITINJAU) Color(0xFF1D4ED8) else if (item.status == ActivityStatus.DIBLOKIR) RedAlert else TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.timestamp} • ${item.duration} • ${item.category}",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val tagBg = when (item.status) {
                ActivityStatus.DIZINKAN -> GreenAllowedBg
                ActivityStatus.PERLU_DITINJAU -> Color(0xFFFEE2E2)
                ActivityStatus.DIBLOKIR -> RedAlertBg
            }
            val tagColor = when (item.status) {
                ActivityStatus.DIZINKAN -> GreenAllowed
                ActivityStatus.PERLU_DITINJAU -> RedAlert
                ActivityStatus.DIBLOKIR -> RedAlert
            }
            val tagLabel = when (item.status) {
                ActivityStatus.DIZINKAN -> "Diizinkan"
                ActivityStatus.PERLU_DITINJAU -> "Perlu ditinjau"
                ActivityStatus.DIBLOKIR -> "Diblokir"
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(tagBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tagLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tagColor
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
                        contentDescription = null,
                        tint = tagColor,
                        modifier = Modifier.size(9.dp)
                    )
                }
            }
        }
    }
}
