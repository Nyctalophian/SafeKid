package com.example.safekid.ui.screen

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.safekid.data.model.ChildDevice
import com.example.safekid.ui.components.SafeKidTopAppBar
import com.example.safekid.ui.home.HomeUiState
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
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToActivity: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToNotifications: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            SafeKidTopAppBar(
                onOpenFavorites = onNavigateToFavorites,
                onOpenNotifications = onNavigateToNotifications,
                unreadNotificationCount = uiState.alertCount
            )
        },
        containerColor = BackgroundLight
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UserGreetingCard(uiState.childDevices.firstOrNull())
            DemoModeNotice()
            AlertNotificationCard(
                alertCount = uiState.alertCount,
                onCheckClick = onNavigateToNotifications
            )
            DailySummaryCard(activities = uiState.recentActivities)

            Text(
                text = "Aktivitas Terbaru",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            if (uiState.recentActivities.isEmpty()) {
                EmptyStateCard(message = "Belum ada aktivitas terbaru")
            } else {
                uiState.recentActivities.take(3).forEach { activity ->
                    ActivityItemCard(
                        item = activity,
                        onClick = { onNavigateToDetail(activity.id) }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToActivity() }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lihat Semua Aktivitas (${uiState.recentActivities.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = PrimaryTeal,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            TipsSafeKidCard()
        }
    }
}

@Composable
fun UserGreetingCard(childDevice: ChildDevice?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE2E8F0)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF94A3B8))
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Selamat datang, Wali demo",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFF1F5F9))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhoneAndroid,
                    contentDescription = null,
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Perangkat demo: ${childDevice?.deviceName ?: "Belum terdaftar"}",
                    fontSize = 13.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFDCFCE7))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(GreenAllowed)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (childDevice?.isActive == true) "Contoh aktif" else "Contoh offline",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenAllowed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DemoModeNotice() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
    ) {
        Text(
            text = "Mode demo lokal. Aktivitas dan status perangkat di sini bukan hasil pemantauan jaringan anak.",
            modifier = Modifier.padding(12.dp),
            fontSize = 12.sp,
            color = Color(0xFF92400E)
        )
    }
}

@Composable
fun AlertNotificationCard(alertCount: Int, onCheckClick: () -> Unit) {
    val containerBg = if (alertCount > 0) RedAlertBg else Color(0xFFF0FDF4)
    val borderCol = if (alertCount > 0) RedAlertBorder else Color(0xFFBBF7D0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderCol)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (alertCount > 0) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (alertCount > 0) RedAlert else GreenAllowed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (alertCount > 0) "Notifikasi Baru ($alertCount)" else "Tidak ada notifikasi berisiko baru",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (alertCount > 0) "Ada catatan demo berisiko untuk ditinjau" else "Belum ada peringatan dari pemeriksaan demo lokal",
                    fontSize = 12.sp,
                    color = Color(0xFF475569),
                    modifier = Modifier.weight(1f)
                )
                if (alertCount > 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Periksa >",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal,
                        modifier = Modifier.clickable { onCheckClick() }
                    )
                }
            }
        }
    }
}

@Composable
fun DailySummaryCard(activities: List<ActivityItem>) {
    val reviewCount = activities.count { it.status == ActivityStatus.PERLU_DITINJAU }
    val recordedCount = activities.size
    val durationText = "Tidak tersedia"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Ringkasan Aktivitas Hari Ini",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0EA5E9))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Durasi", fontSize = 11.sp, color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = durationText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { 0f },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(4.dp)
                            .clip(CircleShape),
                        color = PrimaryTeal,
                        trackColor = Color(0xFFE2E8F0)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Dicatat", fontSize = 11.sp, color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$recordedCount catatan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (activities.isEmpty()) "Belum ada data demo" else "Catatan demo lokal",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(RedAlert)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Perlu Cek", fontSize = 11.sp, color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$reviewCount domain",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (reviewCount > 0) RedAlert else TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.Inbox,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun ActivityItemCard(
    item: ActivityItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.status == ActivityStatus.PERLU_DITINJAU) RedAlertBg else SurfaceWhite
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = androidx.compose.foundation.BorderStroke(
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
                ActivityStatus.DIZINKAN -> if (item.category == "Game") Color(0xFFF1F5F9) else GreenAllowedBg
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                when (item.status) {
                    ActivityStatus.PERLU_DITINJAU -> Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = RedAlert,
                        modifier = Modifier.size(20.dp)
                    )
                    ActivityStatus.DIBLOKIR -> Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = RedAlert,
                        modifier = Modifier.size(20.dp)
                    )
                    ActivityStatus.DIZINKAN -> {
                        if (item.category == "Game") {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = null,
                                tint = Color(0xFF334155),
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Book,
                                contentDescription = null,
                                tint = GreenAllowed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.domainName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.status == ActivityStatus.PERLU_DITINJAU || item.status == ActivityStatus.DIBLOKIR) RedAlert else PrimaryTeal
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.timestamp} • ${item.duration} • ${item.category}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val badgeBg = when (item.status) {
                ActivityStatus.DIZINKAN -> GreenAllowedBg
                ActivityStatus.PERLU_DITINJAU -> Color(0xFFFEE2E2)
                ActivityStatus.DIBLOKIR -> RedAlertBg
            }
            val badgeText = when (item.status) {
                ActivityStatus.DIZINKAN -> "Diizinkan"
                ActivityStatus.PERLU_DITINJAU -> "Perlu ditinjau"
                ActivityStatus.DIBLOKIR -> "Diblokir"
            }
            val badgeColor = when (item.status) {
                ActivityStatus.DIZINKAN -> GreenAllowed
                ActivityStatus.PERLU_DITINJAU -> RedAlert
                ActivityStatus.DIBLOKIR -> RedAlert
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = badgeColor
                )
            }
        }
    }
}

@Composable
fun TipsSafeKidCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Lightbulb,
                contentDescription = null,
                tint = Color(0xFF2563EB),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Tips Safe Kid",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E40AF)
                )
                Text(
                    text = "Bicarakan aturan penggunaan internet dan pantau situs secara berkala.",
                    fontSize = 12.sp,
                    color = Color(0xFF1E3A8A)
                )
            }
        }
    }
}
