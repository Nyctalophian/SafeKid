package com.example.safekid.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safekid.data.filter.DomainFilterResult
import com.example.safekid.data.filter.DomainStatus
import com.example.safekid.data.model.BlockedDomainItem
import com.example.safekid.ui.components.SafeKidTopAppBar
import com.example.safekid.ui.filter.FilterUiState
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

private val PlaceholderGray = Color(0xFF94A3B8)
private val SyncCardBg = Color(0xFFF8FAFC)
private val OldBadgeText = Color(0xFF64748B)
private val OldBadgeBg = Color(0xFFF1F5F9)
private val BlockedIconBg = Color(0xFFFEE2E2)

private const val TAB_BLOCKED = 0
private const val TAB_ALLOWED = 1

@Composable
fun FilterScreen(
    uiState: FilterUiState,
    onSearchQueryChange: (String) -> Unit,
    onNewDomainInputChange: (String) -> Unit,
    onSelectTab: (Int) -> Unit,
    onAddRule: () -> Unit,
    onDomainCheckInputChange: (String) -> Unit,
    onCheckDomain: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onRemoveRule: (BlockedDomainItem) -> Unit = {}
) {
    val allowedDomains = uiState.allowedDomains
    val isBlockedTab = uiState.selectedTab == TAB_BLOCKED
    val sourceList = if (isBlockedTab) uiState.blockedDomains else allowedDomains
    val visibleList = remember(sourceList, uiState.searchQuery) {
        val query = uiState.searchQuery.trim()
        if (query.isEmpty()) sourceList
        else sourceList.filter { it.domainName.contains(query, ignoreCase = true) }
    }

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

            // Domain Check Card
            item {
                DomainCheckCard(
                    domainInput = uiState.domainCheckInput,
                    result = uiState.domainCheckResult,
                    isCheckingDomain = uiState.isCheckingDomain,
                    onInputChange = onDomainCheckInputChange,
                    onCheck = onCheckDomain
                )
            }

            // Tab Filter (Diblokir vs Diizinkan)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TabChip(
                        label = "Diblokir (${uiState.blockedDomains.size})",
                        selected = isBlockedTab,
                        onClick = { onSelectTab(TAB_BLOCKED) }
                    )
                    TabChip(
                        label = "Diizinkan (${allowedDomains.size})",
                        selected = uiState.selectedTab == TAB_ALLOWED,
                        onClick = { onSelectTab(TAB_ALLOWED) }
                    )
                }
            }

            // Add Rule Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Tambah Aturan Situs",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Masukkan domain yang ingin ditambahkan ke daftar blokir.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val canAdd = uiState.newDomainInput.isNotBlank()

                        OutlinedTextField(
                            value = uiState.newDomainInput,
                            onValueChange = onNewDomainInputChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Contoh: example.com") },
                            shape = RoundedCornerShape(12.dp),
                            colors = filterTextFieldColors(),
                            singleLine = true,
                            isError = uiState.errorMessage != null,
                            supportingText = uiState.errorMessage?.let { message ->
                                { Text(text = message, fontSize = 11.sp, color = RedAlert) }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { if (canAdd) onAddRule() }
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = onAddRule,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = canAdd,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tambah Aturan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Section Header + Count Badge
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBlockedTab) "Daftar Domain Terblokir" else "Daftar Domain Diizinkan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isBlockedTab) RedAlertBg else GreenAllowedBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${visibleList.size} domain",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isBlockedTab) RedAlert else GreenAllowed
                        )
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
                            text = "Cari domain terdaftar",
                            fontSize = 12.sp,
                            color = PlaceholderGray
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = PlaceholderGray,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = filterTextFieldColors(),
                    singleLine = true
                )
            }

            // Domain List or Empty State
            if (visibleList.isEmpty()) {
                item {
                    val message = when {
                        uiState.searchQuery.isNotBlank() -> "Tidak ada domain yang cocok dengan pencarian"
                        isBlockedTab -> "Belum ada domain yang diblokir"
                        else -> "Belum ada domain yang diizinkan"
                    }
                    EmptyStateCard(message = message)
                }
            } else {
                items(visibleList, key = { it.id }) { domain ->
                    DomainItemCard(
                        item = domain,
                        isAllowed = !isBlockedTab,
                        onRemove = if (isBlockedTab) ({ onRemoveRule(domain) }) else null
                    )
                }
            }

            // Sync Information Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SyncCardBg),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Sync,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Aturan lokal demo",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Perubahan aturan berlaku untuk pemeriksaan lokal dan belum tersinkron ke perangkat anak.",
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
private fun filterTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = SurfaceWhite,
    unfocusedContainerColor = SurfaceWhite,
    focusedBorderColor = PrimaryTeal,
    unfocusedBorderColor = CardBorder
)

@Composable
private fun TabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = SurfaceWhite,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        },
        shape = RoundedCornerShape(20.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = PrimaryTeal,
            selectedLabelColor = SurfaceWhite,
            containerColor = SurfaceWhite,
            labelColor = TextSecondary
        )
    )
}

@Composable
fun DomainItemCard(
    item: BlockedDomainItem,
    isAllowed: Boolean = false,
    onRemove: (() -> Unit)? = null
) {
    val isNew = item.badgeType == "Baru"
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(
            1.dp,
            if (isNew && !isAllowed) RedAlertBorder else CardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            val accent = if (isAllowed) GreenAllowed else RedAlert
            val iconBg = when {
                isAllowed -> GreenAllowedBg
                isNew -> RedAlertBg
                else -> BlockedIconBg
            }
            val icon = when {
                isAllowed -> Icons.Outlined.Check
                isNew -> Icons.Rounded.Block
                item.domainName.contains("casino", ignoreCase = true) -> Icons.Outlined.GridOn
                item.domainName.contains("chat", ignoreCase = true) -> Icons.Outlined.Forum
                else -> Icons.Rounded.BugReport
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.domainName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isNew) GreenAllowedBg else OldBadgeBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.badgeType,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNew) GreenAllowed else OldBadgeText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.addedTime} • ${item.categoryReason}",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                if (item.securityNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.securityNote,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = accent
                    )
                }
            }

            if (onRemove != null) Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "Opsi untuk ${item.domainName}",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Hapus aturan", fontSize = 13.sp, color = RedAlert) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = RedAlert,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onRemove()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DomainCheckCard(
    domainInput: String,
    result: DomainFilterResult?,
    isCheckingDomain: Boolean,
    onInputChange: (String) -> Unit,
    onCheck: () -> Unit
) {
    val canCheck = domainInput.isNotBlank() && !isCheckingDomain

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Pemeriksaan Domain",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = "Periksa apakah suatu situs diizinkan, diblokir, atau perlu ditinjau.",
                fontSize = 12.sp,
                color = TextSecondary
            )

            Text(
                text = "Pemeriksaan demo lokal; hasilnya tidak menunjukkan bahwa situs dikunjungi perangkat anak.",
                fontSize = 11.sp,
                color = TextSecondary
            )

            OutlinedTextField(
                value = domainInput,
                onValueChange = onInputChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Contoh: example.com") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = filterTextFieldColors(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = { if (canCheck) onCheck() }
                )
            )

            Button(
                onClick = onCheck,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                enabled = canCheck
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isCheckingDomain) "Memeriksa..." else "Periksa Domain")
            }

            result?.let {
                val status = when (it.status) {
                    DomainStatus.ALLOWED -> "Diizinkan"
                    DomainStatus.BLOCKED -> "Diblokir"
                    DomainStatus.REVIEW -> "Perlu Ditinjau"
                }

                val statusColor = when (it.status) {
                    DomainStatus.ALLOWED -> Color(0xFF16A34A)
                    DomainStatus.BLOCKED -> Color(0xFFDC2626)
                    DomainStatus.REVIEW -> Color(0xFFD97706)
                }

                HorizontalDivider(color = CardBorder)

                Text(
                    text = "Hasil Pemeriksaan",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Text(
                    text = status,
                    fontSize = 15.sp,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = it.reason,
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                Text(
                    text = "Hasil demo ini sudah dicatat di Riwayat Aktivitas.",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
