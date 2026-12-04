package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MediaItemModel
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.CinetraAsyncImage
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.formatMillisToTimestamp
import com.example.viewmodel.ContinueWatchingEntry
import com.example.viewmodel.WatchlistUiEntry

@Composable
fun ProfileScreen(
    userName: String,
    watchlistEntries: List<WatchlistUiEntry>,
    watchHistoryEntries: List<ContinueWatchingEntry>,
    onSaveName: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenDetails: (MediaItemModel) -> Unit,
    onPlayHistoryItem: (ContinueWatchingEntry) -> Unit,
    onRemoveWatchlistItem: (String) -> Unit,
    onRemoveHistoryItem: (String) -> Unit,
    onClearWatchHistory: () -> Unit,
    onClearAllLocalData: () -> Unit
) {
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current

    var selectedLibraryTab by remember { mutableIntStateOf(0) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogBody by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("profile_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Profile Header with Avatar + Name + Edit Button
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = strings.profileTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(2.dp, CinemaGold),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_user_avatar_1796405209690),
                                contentDescription = userName
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userName.ifBlank { strings.appName },
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${watchlistEntries.size} ${strings.watchlistTitle} • ${watchHistoryEntries.size} ${strings.watchHistoryTitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(
                            onClick = { showEditNameDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(CharcoalElevated)
                                .testTag("edit_name_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = strings.editName,
                                tint = CinemaGold
                            )
                        }
                    }
                }
            }
        }

        // Language Selection (EN / FR / AR with live RTL switching)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Translate, contentDescription = null, tint = CrimsonPrimary)
                        Text(
                            text = strings.languageLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = lang == currentLanguage
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text(lang.nativeName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrimsonPrimary,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = CharcoalElevated,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_lang_${lang.code}")
                            )
                        }
                    }
                }
            }
        }

        // Watchlist & Watch History Tabs
        item {
            Spacer(modifier = Modifier.height(20.dp))
            TabRow(
                selectedTabIndex = selectedLibraryTab,
                containerColor = ObsidianBg,
                contentColor = TextPrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedLibraryTab]),
                        color = CrimsonPrimary
                    )
                },
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Tab(
                    selected = selectedLibraryTab == 0,
                    onClick = { selectedLibraryTab = 0 },
                    text = { Text(strings.watchlistTitle) },
                    icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                    modifier = Modifier.testTag("profile_tab_watchlist")
                )
                Tab(
                    selected = selectedLibraryTab == 1,
                    onClick = { selectedLibraryTab = 1 },
                    text = { Text(strings.watchHistoryTitle) },
                    icon = { Icon(Icons.Rounded.History, contentDescription = null) },
                    modifier = Modifier.testTag("profile_tab_history")
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Tab Content: Watchlist (empty by default!) or Watch History (empty by default!)
        if (selectedLibraryTab == 0) {
            if (watchlistEntries.isEmpty()) {
                item {
                    EmptyLibraryCard(
                        title = strings.watchlistEmptyTitle,
                        description = strings.watchlistEmptyDesc,
                        testTag = "empty_watchlist_state"
                    )
                }
            } else {
                items(watchlistEntries, key = { "wl_${it.mediaItem.id}" }) { entry ->
                    WatchlistRowCard(
                        entry = entry,
                        onOpen = { onOpenDetails(entry.mediaItem) },
                        onRemove = { onRemoveWatchlistItem(entry.mediaItem.id) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }
            }
        } else {
            if (watchHistoryEntries.isEmpty()) {
                item {
                    EmptyLibraryCard(
                        title = strings.historyEmptyTitle,
                        description = strings.historyEmptyDesc,
                        testTag = "empty_history_state"
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { showClearHistoryDialog = true },
                            modifier = Modifier.testTag("clear_history_button")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.clearHistory, color = ErrorRed)
                        }
                    }
                }
                items(watchHistoryEntries, key = { "wh_${it.history.historyId}" }) { entry ->
                    WatchHistoryRowCard(
                        entry = entry,
                        onPlay = { onPlayHistoryItem(entry) },
                        onRemove = { onRemoveHistoryItem(entry.history.historyId) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // App Information & Clear Local Data
        item {
            Spacer(modifier = Modifier.height(22.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.appInfoSection,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileActionRow(
                            icon = Icons.Rounded.Info,
                            title = strings.aboutApp,
                            subtitle = strings.versionLabel,
                            onClick = {
                                infoDialogTitle = strings.aboutApp
                                infoDialogBody = strings.aboutAppContent
                            }
                        )
                        ProfileActionRow(
                            icon = Icons.Rounded.Shield,
                            title = strings.privacyPolicy,
                            onClick = {
                                infoDialogTitle = strings.privacyPolicy
                                infoDialogBody = strings.privacyPolicyContent
                            }
                        )
                        ProfileActionRow(
                            icon = Icons.Rounded.Description,
                            title = strings.termsConditions,
                            onClick = {
                                infoDialogTitle = strings.termsConditions
                                infoDialogBody = strings.termsConditionsContent
                            }
                        )
                        ProfileActionRow(
                            icon = Icons.Rounded.DeleteForever,
                            title = strings.clearLocalData,
                            tint = ErrorRed,
                            onClick = { showClearAllDialog = true },
                            testTag = "clear_all_local_data_button"
                        )
                    }
                }
            }
        }
    }

    // Edit Name Dialog
    if (showEditNameDialog) {
        var editedName by remember(userName) { mutableStateOf(userName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = CharcoalElevated,
            title = { Text(strings.editName, color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = { Text(strings.enterNameHint) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonPrimary,
                        unfocusedBorderColor = SubtleBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editedName.trim().isNotEmpty()) {
                            onSaveName(editedName.trim())
                            showEditNameDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    Text(strings.saveAction, color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text(strings.cancelAction, color = TextSecondary)
                }
            }
        )
    }

    // Clear Watch History Confirmation
    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            containerColor = CharcoalElevated,
            title = { Text(strings.clearHistory, color = TextPrimary) },
            text = { Text(strings.clearHistoryConfirm, color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearWatchHistory()
                        showClearHistoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text(strings.confirmClearAction, color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text(strings.cancelAction, color = TextSecondary)
                }
            }
        )
    }

    // Clear All Local Data Confirmation
    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            containerColor = CharcoalElevated,
            title = { Text(strings.clearLocalDataConfirmTitle, color = TextPrimary) },
            text = { Text(strings.clearLocalDataConfirmDesc, color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showClearAllDialog = false
                        onClearAllLocalData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text(strings.confirmClearAction, color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text(strings.cancelAction, color = TextSecondary)
                }
            }
        )
    }

    // Legal / Info Dialog
    if (infoDialogTitle != null && infoDialogBody != null) {
        AlertDialog(
            onDismissRequest = {
                infoDialogTitle = null
                infoDialogBody = null
            },
            containerColor = CharcoalElevated,
            title = { Text(infoDialogTitle!!, color = TextPrimary) },
            text = { Text(infoDialogBody!!, color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    infoDialogTitle = null
                    infoDialogBody = null
                }) {
                    Text(strings.closeAction, color = CrimsonPrimary)
                }
            }
        )
    }
}

@Composable
private fun EmptyLibraryCard(
    title: String,
    description: String,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_cinema_1796405209295),
                contentDescription = title,
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WatchlistRowCard(
    entry: WatchlistUiEntry,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(16.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CinetraAsyncImage(
                url = entry.mediaItem.posterUrl,
                contentDescription = entry.mediaItem.title.get(language),
                useLocalHeroFallback = entry.mediaItem.useLocalHeroDrawable,
                modifier = Modifier
                    .size(width = 76.dp, height = 96.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = entry.mediaItem.title.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.mediaItem.releaseYear} • ${entry.mediaItem.genres.firstOrNull()?.localizedLabel(strings).orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.removeAction, tint = ErrorRed)
            }
        }
    }
}

@Composable
private fun WatchHistoryRowCard(
    entry: ContinueWatchingEntry,
    onPlay: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    val progress = (entry.history.positionMs.toFloat() /
        entry.history.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0.02f, 1f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onPlay),
        shape = RoundedCornerShape(16.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 96.dp, height = 68.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    CinetraAsyncImage(
                        url = entry.mediaItem.backdropUrl,
                        contentDescription = entry.mediaItem.title.get(language),
                        useLocalHeroFallback = entry.mediaItem.useLocalHeroDrawable,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianBg.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = strings.resumeAction, tint = TextPrimary)
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = entry.mediaItem.title.get(language),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (entry.history.seasonNumber != null && entry.history.episodeNumber != null) {
                        Text(
                            text = "${strings.seasonLabel} ${entry.history.seasonNumber} • ${strings.episodeLabel} ${entry.history.episodeNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CinemaGold
                        )
                    }
                    Text(
                        text = "${formatMillisToTimestamp(entry.history.positionMs)} / ${formatMillisToTimestamp(entry.history.durationMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.removeAction, tint = ErrorRed)
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = CrimsonPrimary,
                trackColor = SubtleBorder
            )
        }
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tint: androidx.compose.ui.graphics.Color = TextPrimary,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = tint)
            if (subtitle != null) {
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
    }
}
