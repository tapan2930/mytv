package pro.tapan.mytv.tv.ui

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import pro.tapan.mytv.core.model.InstallStatus
import pro.tapan.mytv.core.model.MediaItem
import pro.tapan.mytv.core.model.MediaType
import pro.tapan.mytv.core.network.client.ConnectionState
import pro.tapan.mytv.core.network.storage.LastPlayedMedia
import pro.tapan.mytv.core.network.storage.PlayedMediaHistoryHelper
import pro.tapan.mytv.core.network.storage.PlayedMediaItem
import pro.tapan.mytv.core.network.storage.SettingsRepository
import pro.tapan.mytv.tv.playback.AudioTrackInfo
import pro.tapan.mytv.tv.ui.theme.TvAccentBlue
import pro.tapan.mytv.tv.ui.theme.TvAccentCyan
import pro.tapan.mytv.tv.ui.theme.TvAccentGreen
import pro.tapan.mytv.tv.ui.theme.TvAccentPrimary
import pro.tapan.mytv.tv.ui.theme.TvAccentRed
import pro.tapan.mytv.tv.ui.theme.TvBackground
import pro.tapan.mytv.tv.ui.theme.TvBrandGradient
import pro.tapan.mytv.tv.ui.theme.TvBrandIndigo
import pro.tapan.mytv.tv.ui.theme.TvBrandPurple
import pro.tapan.mytv.tv.ui.theme.TvCardGradient
import pro.tapan.mytv.tv.ui.theme.TvStreamGradient
import pro.tapan.mytv.tv.ui.theme.TvSurface
import pro.tapan.mytv.tv.ui.theme.TvSurfaceVariant
import pro.tapan.mytv.tv.ui.theme.TvTextPrimary
import pro.tapan.mytv.tv.ui.theme.TvTextSecondary


private enum class LibraryCategory(val label: String) {
    ALL("All"),
    VIDEO("Videos"),
    AUDIO("Music"),
    IMAGE("Photos")
}

private sealed interface StandbyActionTarget {
    val focusKey: String
    val title: String

    data class HistoryTarget(
        val item: PlayedMediaItem,
        override val focusKey: String
    ) : StandbyActionTarget {
        override val title: String get() = item.title
    }

    data class QueueTarget(
        val item: MediaItem,
        val index: Int,
        override val focusKey: String
    ) : StandbyActionTarget {
        override val title: String get() = item.title
    }

    data class LibraryTarget(
        val item: MediaItem,
        override val focusKey: String
    ) : StandbyActionTarget {
        override val title: String get() = item.title
    }
}

private data class StandbyModalAction(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val isDestructive: Boolean = false,
    val isPrimary: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun TvStandbyScreen(
    viewModel: TvMainViewModel,
    playedHistory: List<PlayedMediaItem>,
    isResuming: Boolean,
    resumeError: String?,
    connectedDeviceName: String?
) {
    val connState by viewModel.connectionState.collectAsState()
    val isProbingSubnet by viewModel.isProbingSubnet.collectAsState()
    val playlist by viewModel.playlist.collectAsState()
    val currentPlaylistIndex by viewModel.currentPlaylistIndex.collectAsState()
    val phoneLibrary by viewModel.phoneLibrary.collectAsState()
    val isLoadingLibrary by viewModel.isLoadingLibrary.collectAsState()
    val libraryError by viewModel.libraryError.collectAsState()
    val activeServerHost by viewModel.activeServerHost.collectAsState()
    val isConnected = connState is ConnectionState.Connected

    var showCompletedInHistory by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf(LibraryCategory.ALL) }
    var activeActionTarget by remember { mutableStateOf<StandbyActionTarget?>(null) }
    var lastModalFocusKey by remember { mutableStateOf<String?>(null) }
    val queueHasFocusRef = remember { booleanArrayOf(false) }

    val cardFocusRequesters = remember { mutableMapOf<String, FocusRequester>() }
    fun requesterFor(key: String): FocusRequester = cardFocusRequesters.getOrPut(key) { FocusRequester() }

    val categoryFocusRequesters = remember { LibraryCategory.entries.associateWith { FocusRequester() } }
    val hubFallbackFocusRequester = remember { FocusRequester() }

    val isModalOpen = activeActionTarget != null
    val isBackgroundFocusable = !isModalOpen

    // Restore focus to the exact card (or hub fallback if deleted) when action modal closes
    var wasModalOpen by remember { mutableStateOf(false) }
    LaunchedEffect(isModalOpen) {
        if (wasModalOpen && !isModalOpen) {
            kotlinx.coroutines.delay(45)
            val key = lastModalFocusKey
            val restored = if (key != null) {
                runCatching { cardFocusRequesters[key]?.requestFocus() }.isSuccess
            } else false
            if (!restored) {
                runCatching { hubFallbackFocusRequester.requestFocus() }
            }
            lastModalFocusKey = null
        }
        wasModalOpen = isModalOpen
    }

    // Keep focus inside the hub if the server clears the queue while a queue card was focused
    LaunchedEffect(playlist.size) {
        if (playlist.isEmpty() && queueHasFocusRef[0] && !isModalOpen) {
            queueHasFocusRef[0] = false
            kotlinx.coroutines.delay(30)
            runCatching { hubFallbackFocusRequester.requestFocus() }
        }
    }

    val pinnedItems = remember(playedHistory) {
        playedHistory.filter { it.isPinned }
    }
    val completedCount = remember(playedHistory) {
        playedHistory.count { !it.isPinned && PlayedMediaHistoryHelper.isCompleted(it) }
    }
    val visibleHistory = remember(playedHistory, showCompletedInHistory) {
        if (showCompletedInHistory) {
            playedHistory
        } else {
            playedHistory.filter { it.isPinned || !PlayedMediaHistoryHelper.isCompleted(it) }
        }
    }
    val resumeItem = visibleHistory.firstOrNull()
    val otherItems = if (visibleHistory.size > 1) visibleHistory.drop(1) else emptyList()

    val filteredLibrary = remember(phoneLibrary, selectedCategory) {
        when (selectedCategory) {
            LibraryCategory.ALL -> phoneLibrary
            LibraryCategory.VIDEO -> phoneLibrary.filter { it.mediaType == MediaType.VIDEO }
            LibraryCategory.AUDIO -> phoneLibrary.filter { it.mediaType == MediaType.AUDIO }
            LibraryCategory.IMAGE -> phoneLibrary.filter { it.mediaType == MediaType.IMAGE }
        }
    }
    val libraryRows = remember(filteredLibrary) { filteredLibrary.chunked(4) }

    val showHub = playedHistory.isNotEmpty() || playlist.isNotEmpty() || isConnected || phoneLibrary.isNotEmpty()

    Box(modifier = Modifier.fillMaxSize()) {
        if (showHub) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                resumeError?.let { err ->
                    item(key = "resume_error") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = TvAccentRed.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(err, fontSize = 14.sp, color = TvAccentRed, modifier = Modifier.weight(1f))
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(TvAccentRed)
                                        .focusable(isBackgroundFocusable)
                                        .clickable(enabled = isBackgroundFocusable) { viewModel.clearResumeError() }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Dismiss", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Header Row: Section Title + Server Pill + History Controls
                item(key = "hub_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (playedHistory.isNotEmpty()) "Continue Watching" else "Now Playing Hub",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TvTextPrimary
                            )

                            // Scoped Server Indicator Pill
                            Surface(
                                color = if (isConnected) TvAccentGreen.copy(alpha = 0.15f) else TvSurfaceVariant,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(if (isConnected) TvAccentGreen else TvAccentCyan)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = connectedDeviceName ?: if (isConnected) "Connected Phone" else "Offline Cache",
                                        color = if (isConnected) TvAccentGreen else TvTextSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (playedHistory.isNotEmpty()) {
                                StandbyChipButton(
                                    label = if (showCompletedInHistory) "All History" else "In Progress Only",
                                    icon = Icons.Filled.FilterList,
                                    isSelected = !showCompletedInHistory,
                                    isFocusable = isBackgroundFocusable,
                                    focusRequester = hubFallbackFocusRequester,
                                    onClick = { showCompletedInHistory = !showCompletedInHistory }
                                )

                                if (completedCount > 0) {
                                    StandbyChipButton(
                                        label = "Clear Completed ($completedCount)",
                                        icon = Icons.Filled.Check,
                                        isSelected = false,
                                        isFocusable = isBackgroundFocusable,
                                        onClick = { viewModel.clearCompletedHistory() }
                                    )
                                }

                                StandbyChipButton(
                                    label = "Clear History",
                                    icon = Icons.Filled.Close,
                                    isSelected = false,
                                    isDestructive = true,
                                    isFocusable = isBackgroundFocusable,
                                    onClick = { viewModel.clearHistory() }
                                )
                            } else if (!isConnected) {
                                StandbyChipButton(
                                    label = if (isProbingSubnet) "Probing..." else "Find Phone",
                                    icon = Icons.Filled.Search,
                                    isSelected = false,
                                    isFocusable = isBackgroundFocusable && !isProbingSubnet,
                                    focusRequester = hubFallbackFocusRequester,
                                    onClick = {
                                        viewModel.probeSubnet()
                                        viewModel.selectTab(TvTab.CONNECTION)
                                    }
                                )
                            }
                        }
                    }
                }

                // 1. Active Server Playlist Queue
                if (playlist.isNotEmpty()) {
                    item(key = "server_queue_section") {
                        Column(modifier = Modifier.padding(top = 2.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 24.dp, end = 24.dp, bottom = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.QueueMusic,
                                        contentDescription = null,
                                        tint = TvAccentCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Server Queue (${playlist.size})",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TvTextPrimary
                                    )
                                }
                                Text(
                                    text = "Hold OK or Menu for options",
                                    fontSize = 11.sp,
                                    color = TvTextSecondary
                                )
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                itemsIndexed(playlist, key = { idx, item -> "queue_${idx}_${item.id}" }) { idx, qItem ->
                                    val key = "queue_${idx}_${qItem.id}"
                                    TvQueueCard(
                                        item = qItem,
                                        index = idx,
                                        isActive = idx == currentPlaylistIndex,
                                        thumbnailUrl = viewModel.getQueueThumbnailUrl(qItem.id),
                                        focusRequester = requesterFor(key),
                                        isFocusable = isBackgroundFocusable,
                                        onFocusedChanged = { focused -> queueHasFocusRef[0] = focused },
                                        onPlay = { viewModel.playPlaylistIndex(idx) },
                                        onOpenActions = {
                                            lastModalFocusKey = key
                                            activeActionTarget = StandbyActionTarget.QueueTarget(qItem, idx, key)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Pinned Favorites
                if (pinnedItems.isNotEmpty()) {
                    item(key = "pinned_favorites_section") {
                        Column(modifier = Modifier.padding(top = 2.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 24.dp, end = 24.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.PushPin,
                                    contentDescription = null,
                                    tint = TvAccentCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Pinned Favorites (${pinnedItems.size})",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TvTextPrimary
                                )
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(pinnedItems, key = { "pin_${it.id}_${it.serverId}" }) { mediaItem ->
                                    val key = "pin_${mediaItem.id}_${mediaItem.serverId}"
                                    TvPlayedMediaCard(
                                        item = mediaItem,
                                        activeServerHost = activeServerHost,
                                        viewModel = viewModel,
                                        isResuming = isResuming,
                                        isFocusable = isBackgroundFocusable,
                                        focusRequester = requesterFor(key),
                                        onOpenActions = {
                                            lastModalFocusKey = key
                                            activeActionTarget = StandbyActionTarget.HistoryTarget(mediaItem, key)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Featured Video That Resumes (Hero Card)
                resumeItem?.let { item ->
                    item(key = "resume_hero_${item.id}") {
                        val heroKey = "hero_${item.id}_${item.serverId}"
                        Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                            TvResumeHeroCard(
                                item = item,
                                activeServerHost = activeServerHost,
                                viewModel = viewModel,
                                isResuming = isResuming,
                                isFocusable = isBackgroundFocusable,
                                optionsFocusRequester = requesterFor(heroKey),
                                onOpenActions = {
                                    lastModalFocusKey = heroKey
                                    activeActionTarget = StandbyActionTarget.HistoryTarget(item, heroKey)
                                }
                            )
                        }
                    }
                }

                // 4. Other Videos Played / Left
                if (otherItems.isNotEmpty()) {
                    item(key = "other_history_section") {
                        Column(modifier = Modifier.padding(top = 2.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 24.dp, end = 24.dp, bottom = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Recent History (${otherItems.size})",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TvTextSecondary
                                )
                                Text(
                                    text = "Hold OK or Menu to Pin / Remove",
                                    fontSize = 11.sp,
                                    color = TvTextSecondary
                                )
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(otherItems, key = { "hist_${it.id}_${it.serverId}" }) { mediaItem ->
                                    val key = "hist_${mediaItem.id}_${mediaItem.serverId}"
                                    TvPlayedMediaCard(
                                        item = mediaItem,
                                        activeServerHost = activeServerHost,
                                        viewModel = viewModel,
                                        isResuming = isResuming,
                                        isFocusable = isBackgroundFocusable,
                                        focusRequester = requesterFor(key),
                                        onOpenActions = {
                                            lastModalFocusKey = key
                                            activeActionTarget = StandbyActionTarget.HistoryTarget(mediaItem, key)
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else if (playedHistory.isNotEmpty() && visibleHistory.isEmpty()) {
                    item(key = "all_completed_empty") {
                        Surface(
                            color = TvSurfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                        ) {
                            Text(
                                text = "All recent items are completed. Switch to \"All History\" above to view them.",
                                fontSize = 13.sp,
                                color = TvTextSecondary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                // 5. Phone Library Browser (Pull Mode via /api/media/list)
                if (isConnected || phoneLibrary.isNotEmpty()) {
                    item(key = "phone_library_header") {
                        Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.FolderOpen,
                                        contentDescription = null,
                                        tint = TvAccentCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Phone Library (${filteredLibrary.size})",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TvTextPrimary
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LibraryCategory.entries.forEach { cat ->
                                        StandbyChipButton(
                                            label = cat.label,
                                            icon = when (cat) {
                                                LibraryCategory.ALL -> Icons.Filled.FolderOpen
                                                LibraryCategory.VIDEO -> Icons.Filled.Videocam
                                                LibraryCategory.AUDIO -> Icons.Filled.Audiotrack
                                                LibraryCategory.IMAGE -> Icons.Filled.Photo
                                            },
                                            isSelected = selectedCategory == cat,
                                            isFocusable = isBackgroundFocusable,
                                            focusRequester = categoryFocusRequesters[cat],
                                            onClick = { selectedCategory = cat }
                                        )
                                    }

                                    StandbyChipButton(
                                        label = if (isLoadingLibrary) "Loading..." else "Refresh",
                                        icon = Icons.Filled.Refresh,
                                        isSelected = false,
                                        isFocusable = isBackgroundFocusable,
                                        focusRequester = if (playedHistory.isEmpty() && isConnected) hubFallbackFocusRequester else null,
                                        onClick = { if (!isLoadingLibrary) viewModel.fetchPhoneLibrary() }
                                    )
                                }
                            }
                        }
                    }

                    if (isLoadingLibrary && phoneLibrary.isEmpty()) {
                        item(key = "phone_library_loading") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = TvAccentCyan,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Loading scanned media from phone...", fontSize = 13.sp, color = TvTextSecondary)
                            }
                        }
                    } else if (libraryError != null && phoneLibrary.isEmpty()) {
                        item(key = "phone_library_error") {
                            Surface(
                                color = TvAccentRed.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(libraryError ?: "Error loading library", fontSize = 13.sp, color = TvAccentRed)
                                    StandbyChipButton(
                                        label = "Retry",
                                        icon = Icons.Filled.Refresh,
                                        isSelected = false,
                                        isFocusable = isBackgroundFocusable,
                                        onClick = { viewModel.fetchPhoneLibrary() }
                                    )
                                }
                            }
                        }
                    } else if (filteredLibrary.isEmpty()) {
                        item(key = "phone_library_empty") {
                            Surface(
                                color = TvSurfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (selectedCategory == LibraryCategory.ALL) {
                                            "No scanned videos, music, or photos found on the phone."
                                        } else {
                                            "No ${selectedCategory.label.lowercase()} found in the phone's scanned folder."
                                        },
                                        fontSize = 13.sp,
                                        color = TvTextSecondary
                                    )
                                    if (selectedCategory != LibraryCategory.ALL) {
                                        StandbyChipButton(
                                            label = "Show All",
                                            icon = Icons.Filled.FolderOpen,
                                            isSelected = false,
                                            isFocusable = isBackgroundFocusable,
                                            onClick = { selectedCategory = LibraryCategory.ALL }
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = libraryRows,
                            key = { rowIdx, rowItems -> "lib_row_${selectedCategory.name}_${rowIdx}_${rowItems.firstOrNull()?.id.orEmpty()}" }
                        ) { rowIdx, rowItems ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowItems.forEachIndexed { colIdx, libItem ->
                                    val key = "lib_${libItem.id}"
                                    val isRightEdge = colIdx == rowItems.lastIndex
                                    TvLibraryMediaCard(
                                        item = libItem,
                                        thumbnailUrl = viewModel.getQueueThumbnailUrl(libItem.id),
                                        isFocusable = isBackgroundFocusable,
                                        focusRequester = requesterFor(key),
                                        consumeRightEdge = isRightEdge,
                                        onDpadUpFromTopRow = if (rowIdx == 0) {
                                            { runCatching { categoryFocusRequesters[selectedCategory]?.requestFocus() } }
                                        } else null,
                                        onPlay = { viewModel.playPhoneLibraryItem(libItem) },
                                        onOpenActions = {
                                            lastModalFocusKey = key
                                            activeActionTarget = StandbyActionTarget.LibraryTarget(libItem, key)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(4 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Fallback Standby View when Disconnected and History/Queue/Library are Empty
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                resumeError?.let { err ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = TvAccentRed.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .padding(bottom = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(err, fontSize = 14.sp, color = TvAccentRed, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(TvAccentRed)
                                    .clickable { viewModel.clearResumeError() }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Dismiss", fontSize = 12.sp, color = TvTextPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                TvDiscoveryRadar(isConnected = isConnected)

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    color = if (isConnected) TvAccentGreen.copy(alpha = 0.15f) else TvAccentCyan.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) TvAccentGreen else TvAccentCyan)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isConnected) "Connected to ${connectedDeviceName ?: "Phone"} • Ready to Cast"
                            else "Listening for Phone on Wi-Fi...",
                            color = if (isConnected) TvAccentGreen else TvAccentCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = "Ready to Cast",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Open the My TV app on your phone connected to the same Wi-Fi network.",
                    fontSize = 15.sp,
                    color = TvTextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select any Video, Music, Photo, or APK to stream or install instantly.",
                    fontSize = 14.sp,
                    color = TvTextSecondary
                )

                if (!isConnected) {
                    Spacer(modifier = Modifier.height(20.dp))
                    var isFastProbeFocused by remember { mutableStateOf(false) }

                    val fastProbeScale by animateFloatAsState(
                        targetValue = if (isFastProbeFocused) 1.08f else 1.0f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                        label = "fast_probe_scale"
                    )
                    val fastProbeBorderColor by animateColorAsState(
                        targetValue = if (isFastProbeFocused) Color.White else TvAccentCyan.copy(alpha = 0.5f),
                        animationSpec = tween(180),
                        label = "fast_probe_border"
                    )

                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = fastProbeScale
                                scaleY = fastProbeScale
                            }
                            .clip(RoundedCornerShape(8.dp))
                            .then(
                                if (isFastProbeFocused) Modifier.background(TvBrandGradient)
                                else Modifier.background(TvSurfaceVariant)
                            )
                            .border(
                                width = if (isFastProbeFocused) 2.dp else 1.dp,
                                color = fastProbeBorderColor,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .onFocusChanged { isFastProbeFocused = it.isFocused }
                            .focusable(!isProbingSubnet)
                            .clickable(enabled = !isProbingSubnet) {
                                viewModel.probeSubnet()
                                viewModel.selectTab(TvTab.CONNECTION)
                            }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isProbingSubnet) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Probing Wi-Fi Subnet...", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = if (isFastProbeFocused) Color.White else TvAccentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "1-Click Subnet Fast-Probe for Phone",
                                    fontSize = 14.sp,
                                    color = if (isFastProbeFocused) Color.White else TvTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Focused TV Action Modal (Pin / Remove / Restart / Queue)
        activeActionTarget?.let { target ->
            BackHandler { activeActionTarget = null }

            val actions = when (target) {
                is StandbyActionTarget.HistoryTarget -> listOf(
                    StandbyModalAction(
                        label = "Resume Playback",
                        icon = Icons.Filled.PlayArrow,
                        isPrimary = true
                    ) {
                        activeActionTarget = null
                        viewModel.playHistoryItem(target.item, restart = false)
                    },
                    StandbyModalAction(
                        label = "Restart from Beginning",
                        icon = Icons.Filled.Replay
                    ) {
                        activeActionTarget = null
                        viewModel.playHistoryItem(target.item, restart = true)
                    },
                    StandbyModalAction(
                        label = if (target.item.isPinned) "Unpin from Favorites" else "Pin to Favorites",
                        icon = Icons.Filled.PushPin
                    ) {
                        viewModel.togglePinHistoryItem(target.item)
                        activeActionTarget = null
                    },
                    StandbyModalAction(
                        label = "Remove from History",
                        icon = Icons.Filled.Delete,
                        isDestructive = true
                    ) {
                        viewModel.removeHistoryItem(target.item)
                        activeActionTarget = null
                    }
                )
                is StandbyActionTarget.QueueTarget -> listOf(
                    StandbyModalAction(
                        label = "Play Now",
                        icon = Icons.Filled.PlayArrow,
                        isPrimary = true
                    ) {
                        activeActionTarget = null
                        viewModel.playPlaylistIndex(target.index)
                    },
                    StandbyModalAction(
                        label = "Remove from Queue",
                        icon = Icons.Filled.Delete,
                        isDestructive = true
                    ) {
                        viewModel.removePlaylistIndex(target.index)
                        activeActionTarget = null
                    }
                )
                is StandbyActionTarget.LibraryTarget -> listOf(
                    StandbyModalAction(
                        label = "Play on TV",
                        icon = Icons.Filled.PlayArrow,
                        isPrimary = true
                    ) {
                        activeActionTarget = null
                        viewModel.playPhoneLibraryItem(target.item)
                    },
                    StandbyModalAction(
                        label = "Add to Queue",
                        icon = Icons.Filled.Add
                    ) {
                        viewModel.addPhoneLibraryItemToQueue(target.item)
                        activeActionTarget = null
                    }
                )
            }

            StandbyActionOverlay(
                title = target.title,
                subtitle = when (target) {
                    is StandbyActionTarget.HistoryTarget -> if (target.item.isPinned) "Pinned Favorite" else "Watch History"
                    is StandbyActionTarget.QueueTarget -> "Server Queue #${target.index + 1}"
                    is StandbyActionTarget.LibraryTarget -> "Phone Library • ${target.item.mediaType.name}"
                },
                actions = actions,
                onDismiss = { activeActionTarget = null }
            )
        }
    }
}

@Composable
private fun Modifier.tvStandbyCardInput(
    enabled: Boolean,
    consumeRightEdge: Boolean = false,
    onDpadUp: (() -> Unit)? = null,
    onPrimaryClick: () -> Unit,
    onOpenActions: () -> Unit
): Modifier {
    var longPressTriggered by remember { mutableStateOf(false) }
    return this
        .onKeyEvent { keyEvent ->
            if (!enabled) return@onKeyEvent false
            when (keyEvent.type) {
                KeyEventType.KeyDown -> {
                    val repeat = keyEvent.nativeKeyEvent.repeatCount
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        android.view.KeyEvent.KEYCODE_MENU,
                        android.view.KeyEvent.KEYCODE_INFO -> {
                            if (repeat == 0) onOpenActions()
                            true
                        }
                        android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                        android.view.KeyEvent.KEYCODE_ENTER,
                        android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                        android.view.KeyEvent.KEYCODE_BUTTON_A,
                        android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                            if (repeat == 0) {
                                longPressTriggered = false
                            } else if (repeat >= 4 && !longPressTriggered) {
                                longPressTriggered = true
                                onOpenActions()
                            }
                            true
                        }
                        android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                            if (onDpadUp != null) {
                                onDpadUp()
                                true
                            } else false
                        }
                        android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                        android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> consumeRightEdge
                        else -> false
                    }
                }
                KeyEventType.KeyUp -> {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                        android.view.KeyEvent.KEYCODE_ENTER,
                        android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                        android.view.KeyEvent.KEYCODE_BUTTON_A,
                        android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                            if (!longPressTriggered) {
                                onPrimaryClick()
                            }
                            longPressTriggered = false
                            true
                        }
                        else -> false
                    }
                }
                else -> false
            }
        }
        .pointerInput(enabled) {
            if (enabled) {
                detectTapGestures(
                    onTap = { onPrimaryClick() },
                    onLongPress = { onOpenActions() }
                )
            }
        }
}

@Composable
private fun StandbyChipButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    isFocusable: Boolean,
    isDestructive: Boolean = false,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.03f else 1.0f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "standby_chip_scale"
    )
    val bgColor = when {
        isFocused && isDestructive -> TvAccentRed.copy(alpha = 0.35f)
        isFocused -> TvBrandIndigo
        isSelected -> TvAccentCyan.copy(alpha = 0.22f)
        else -> TvSurfaceVariant.copy(alpha = 0.65f)
    }
    val borderColor = when {
        isFocused && isDestructive -> TvAccentRed
        isFocused -> Color.White
        isSelected -> TvAccentCyan
        else -> Color.White.copy(alpha = 0.14f)
    }

    Box(
        modifier = Modifier
            .zIndex(if (isFocused) 1f else 0f)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(width = 1.5.dp, color = borderColor, shape = RoundedCornerShape(8.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(isFocusable)
            .onKeyEvent { keyEvent ->
                if (isFocusable && keyEvent.type == KeyEventType.KeyDown && keyEvent.nativeKeyEvent.repeatCount == 0) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                        android.view.KeyEvent.KEYCODE_ENTER,
                        android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                        android.view.KeyEvent.KEYCODE_BUTTON_A,
                        android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                            onClick()
                            true
                        }
                        else -> false
                    }
                } else false
            }
            .clickable(
                enabled = isFocusable,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(horizontal = 11.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = when {
                    isFocused -> Color.White
                    isSelected -> TvAccentCyan
                    else -> TvTextSecondary
                },
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = when {
                    isFocused -> Color.White
                    isSelected -> TvAccentCyan
                    else -> TvTextSecondary
                }
            )
        }
    }
}

@Composable
fun TvResumeHeroCard(
    item: PlayedMediaItem,
    viewModel: TvMainViewModel,
    isResuming: Boolean,
    activeServerHost: String? = null,
    isFocusable: Boolean = true,
    optionsFocusRequester: FocusRequester? = null,
    onOpenActions: () -> Unit = {}
) {
    var isResumeFocused by remember { mutableStateOf(false) }
    var isRestartFocused by remember { mutableStateOf(false) }
    var isOptionsFocused by remember { mutableStateOf(false) }
    var isRestarting by remember { mutableStateOf(false) }

    LaunchedEffect(isResuming) {
        if (!isResuming) {
            isRestarting = false
        }
    }

    val isCardFocused = isResumeFocused || isRestartFocused || isOptionsFocused

    val host = activeServerHost?.takeIf { it.isNotBlank() }
        ?: item.serverHost.ifBlank { "127.0.0.1" }
    val port = if (viewModel.connectedPort > 0) viewModel.connectedPort else 8844
    val thumbUrl = "http://$host:$port/api/media/thumbnail/${item.id}"

    val posMin = (item.positionMs / 1000) / 60
    val posSec = (item.positionMs / 1000) % 60
    val durMin = (item.durationMs / 1000) / 60
    val durSec = (item.durationMs / 1000) % 60
    val progress = if (item.durationMs > 0) (item.positionMs.toFloat() / item.durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    val isCompleted = PlayedMediaHistoryHelper.isCompleted(item)
    val timeLeftSec = ((item.durationMs - item.positionMs).coerceAtLeast(0L)) / 1000
    val timeLeftText = if (timeLeftSec >= 60) "${timeLeftSec / 60}m left" else "${timeLeftSec}s left"

    val resumeScale by animateFloatAsState(
        targetValue = if (isResumeFocused) 1.04f else 1.0f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "hero_resume_scale"
    )
    val restartScale by animateFloatAsState(
        targetValue = if (isRestartFocused) 1.04f else 1.0f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "hero_restart_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(TvSurfaceVariant.copy(alpha = 0.95f))
            .border(
                width = 1.5.dp,
                color = if (isCardFocused) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 16:9 Thumbnail
            Box(
                modifier = Modifier
                    .width(200.dp)
                    .height(112.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0F111A))
                    .pointerInput(isResuming, isFocusable) {
                        if (!isResuming && isFocusable) {
                            detectTapGestures {
                                isRestarting = false
                                viewModel.playHistoryItem(item, restart = false)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = thumbUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (item.isPinned) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(TvAccentCyan.copy(alpha = 0.9f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("PINNED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TvBackground)
                    }
                }

                // Overlaid Duration Badge on bottom-right
                if (item.durationMs > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.75f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "%02d:%02d".format(durMin, durSec),
                            fontSize = 12.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Progress Bar at bottom of thumbnail
                if (progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .align(Alignment.BottomCenter)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .background(if (isCompleted) TvAccentGreen else TvAccentCyan)
                        )
                    }
                }

                // Play / Replay icon overlay when a button on card is focused
                if (isCardFocused) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isRestartFocused) Icons.Filled.Replay else Icons.Filled.PlayArrow,
                            contentDescription = if (isRestartFocused) "Restart" else "Resume",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Info column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .pointerInput(isResuming, isFocusable) {
                        if (!isResuming && isFocusable) {
                            detectTapGestures {
                                isRestarting = false
                                viewModel.playHistoryItem(item, restart = false)
                            }
                        }
                    },
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(TvAccentCyan.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "RESUME",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TvAccentCyan
                        )
                    }

                    if (isCompleted) {
                        Text(
                            text = "• Completed",
                            fontSize = 13.sp,
                            color = TvAccentGreen,
                            fontWeight = FontWeight.Medium
                        )
                    } else if (item.durationMs > 0) {
                        Text(
                            text = "• $timeLeftText",
                            fontSize = 13.sp,
                            color = TvTextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = item.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TvTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (item.durationMs > 0) {
                        "Paused at %02d:%02d of %02d:%02d".format(posMin, posSec, durMin, durSec)
                    } else {
                        "Paused at %02d:%02d".format(posMin, posSec)
                    },
                    fontSize = 14.sp,
                    color = TvTextSecondary
                )
            }

            // Right side action buttons: Resume + Restart + Options
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Resume Button
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = resumeScale
                            scaleY = resumeScale
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isResumeFocused) Color.White else TvBrandIndigo)
                        .border(
                            width = if (isResumeFocused) 2.dp else 1.dp,
                            color = if (isResumeFocused) Color.White else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .onFocusChanged { isResumeFocused = it.isFocused }
                        .focusable(isFocusable && !isResuming)
                        .onKeyEvent { keyEvent ->
                            if (keyEvent.type == KeyEventType.KeyDown && keyEvent.nativeKeyEvent.repeatCount == 0) {
                                when (keyEvent.nativeKeyEvent.keyCode) {
                                    android.view.KeyEvent.KEYCODE_MENU,
                                    android.view.KeyEvent.KEYCODE_INFO -> {
                                        onOpenActions()
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                    android.view.KeyEvent.KEYCODE_ENTER,
                                    android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                    android.view.KeyEvent.KEYCODE_BUTTON_A,
                                    android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                        if (!isResuming) {
                                            isRestarting = false
                                            viewModel.playHistoryItem(item, restart = false)
                                            true
                                        } else false
                                    }
                                    else -> false
                                }
                            } else false
                        }
                        .clickable(enabled = isFocusable && !isResuming) {
                            isRestarting = false
                            viewModel.playHistoryItem(item, restart = false)
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isResuming && !isRestarting) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                color = if (isResumeFocused) TvBackground else Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Resuming...",
                                fontSize = 14.sp,
                                color = if (isResumeFocused) TvBackground else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "Resume",
                                tint = if (isResumeFocused) TvBackground else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Resume",
                                fontSize = 14.sp,
                                color = if (isResumeFocused) TvBackground else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Restart Button
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = restartScale
                            scaleY = restartScale
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isRestartFocused) Color.White else TvSurfaceVariant)
                        .border(
                            width = if (isRestartFocused) 2.dp else 1.dp,
                            color = if (isRestartFocused) Color.White else Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .onFocusChanged { isRestartFocused = it.isFocused }
                        .focusable(isFocusable && !isResuming)
                        .onKeyEvent { keyEvent ->
                            if (keyEvent.type == KeyEventType.KeyDown && keyEvent.nativeKeyEvent.repeatCount == 0) {
                                when (keyEvent.nativeKeyEvent.keyCode) {
                                    android.view.KeyEvent.KEYCODE_MENU,
                                    android.view.KeyEvent.KEYCODE_INFO -> {
                                        onOpenActions()
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                    android.view.KeyEvent.KEYCODE_ENTER,
                                    android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                    android.view.KeyEvent.KEYCODE_BUTTON_A,
                                    android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                        if (!isResuming) {
                                            isRestarting = true
                                            viewModel.playHistoryItem(item, restart = true)
                                            true
                                        } else false
                                    }
                                    else -> false
                                }
                            } else false
                        }
                        .clickable(enabled = isFocusable && !isResuming) {
                            isRestarting = true
                            viewModel.playHistoryItem(item, restart = true)
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isResuming && isRestarting) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                color = if (isRestartFocused) TvBackground else Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Restarting...",
                                fontSize = 14.sp,
                                color = if (isRestartFocused) TvBackground else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Replay,
                                contentDescription = "Restart",
                                tint = if (isRestartFocused) TvBackground else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Restart",
                                fontSize = 14.sp,
                                color = if (isRestartFocused) TvBackground else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Options Button (Pin / Remove)
                Box(
                    modifier = Modifier
                        .then(if (optionsFocusRequester != null) Modifier.focusRequester(optionsFocusRequester) else Modifier)
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isOptionsFocused) Color.White else TvSurfaceVariant)
                        .border(
                            width = if (isOptionsFocused) 2.dp else 1.dp,
                            color = if (isOptionsFocused) Color.White else Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .onFocusChanged { isOptionsFocused = it.isFocused }
                        .focusable(isFocusable && !isResuming)
                        .onKeyEvent { keyEvent ->
                            if (isFocusable && keyEvent.type == KeyEventType.KeyDown && keyEvent.nativeKeyEvent.repeatCount == 0) {
                                when (keyEvent.nativeKeyEvent.keyCode) {
                                    android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                    android.view.KeyEvent.KEYCODE_ENTER,
                                    android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                    android.view.KeyEvent.KEYCODE_BUTTON_A,
                                    android.view.KeyEvent.KEYCODE_BUTTON_SELECT,
                                    android.view.KeyEvent.KEYCODE_MENU,
                                    android.view.KeyEvent.KEYCODE_INFO -> {
                                        onOpenActions()
                                        true
                                    }
                                    else -> false
                                }
                            } else false
                        }
                        .clickable(enabled = isFocusable && !isResuming) { onOpenActions() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "Options",
                        tint = if (isOptionsFocused) TvBackground else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TvPlayedMediaCard(
    item: PlayedMediaItem,
    viewModel: TvMainViewModel,
    isResuming: Boolean,
    activeServerHost: String? = null,
    isFocusable: Boolean = true,
    focusRequester: FocusRequester? = null,
    onOpenActions: () -> Unit = {}
) {
    var isFocused by remember { mutableStateOf(false) }
    val cardScale by animateFloatAsState(
        targetValue = if (isFocused) 1.025f else 1.0f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "item_scale"
    )

    val host = activeServerHost?.takeIf { it.isNotBlank() }
        ?: item.serverHost.ifBlank { "127.0.0.1" }
    val port = if (viewModel.connectedPort > 0) viewModel.connectedPort else 8844
    val thumbUrl = "http://$host:$port/api/media/thumbnail/${item.id}"

    val durMin = (item.durationMs / 1000) / 60
    val durSec = (item.durationMs / 1000) % 60
    val progress = if (item.durationMs > 0) (item.positionMs.toFloat() / item.durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    val isCompleted = PlayedMediaHistoryHelper.isCompleted(item)
    val timeLeftSec = ((item.durationMs - item.positionMs).coerceAtLeast(0L)) / 1000
    val timeLeftText = if (timeLeftSec >= 60) "${timeLeftSec / 60}m left" else "${timeLeftSec}s left"

    Column(
        modifier = Modifier
            .width(175.dp)
            .zIndex(if (isFocused) 1f else 0f)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) TvSurfaceVariant else TvSurfaceVariant.copy(alpha = 0.85f))
            .border(
                width = 2.dp,
                color = if (isFocused) Color.White else if (item.isPinned) TvAccentCyan.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(isFocusable && !isResuming)
            .tvStandbyCardInput(
                enabled = isFocusable && !isResuming,
                onPrimaryClick = { viewModel.playHistoryItem(item) },
                onOpenActions = onOpenActions
            )
            .padding(10.dp)
    ) {
        // 16:9 Thumbnail
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(98.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0F111A)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = thumbUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            if (item.isPinned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(TvAccentCyan.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.PushPin,
                        contentDescription = "Pinned",
                        tint = TvBackground,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            // Duration Pill
            if (item.durationMs > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.75f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "%02d:%02d".format(durMin, durSec),
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Progress Bar at bottom of thumbnail
            if (progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.BottomCenter)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .background(if (isCompleted) TvAccentGreen else TvAccentCyan)
                    )
                }
            }

            if (isFocused) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Title
        Text(
            text = item.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isFocused) Color.White else TvTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(3.dp))

        // Remaining or Completed status
        Text(
            text = if (isCompleted) "Completed"
            else if (item.durationMs > 0) timeLeftText
            else "Played",
            fontSize = 12.sp,
            color = if (isCompleted) TvAccentGreen else TvTextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TvQueueCard(
    item: MediaItem,
    index: Int,
    isActive: Boolean,
    thumbnailUrl: String,
    focusRequester: FocusRequester,
    isFocusable: Boolean,
    onFocusedChanged: (Boolean) -> Unit,
    onPlay: () -> Unit,
    onOpenActions: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.025f else 1.0f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "standby_queue_scale"
    )
    val durSec = (item.durationMs / 1000).coerceAtLeast(0L)
    val durText = if (durSec > 0) "%02d:%02d".format(durSec / 60, durSec % 60) else item.mediaType.name

    Column(
        modifier = Modifier
            .width(175.dp)
            .zIndex(if (isFocused) 1f else 0f)
            .focusRequester(focusRequester)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) TvBrandIndigo.copy(alpha = 0.28f) else if (isFocused) TvSurfaceVariant else TvSurfaceVariant.copy(alpha = 0.85f))
            .border(
                width = 2.dp,
                color = if (isFocused) Color.White else if (isActive) TvAccentCyan else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp)
            )
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusedChanged(it.isFocused)
            }
            .focusable(isFocusable)
            .tvStandbyCardInput(
                enabled = isFocusable,
                onPrimaryClick = onPlay,
                onOpenActions = onOpenActions
            )
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(94.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0F111A)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isActive) TvAccentCyan else Color.Black.copy(alpha = 0.75f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (isActive) "ACTIVE" else "#${index + 1}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) TvBackground else Color.White
                )
            }
            if (isFocused) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isFocused) Color.White else TvTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = durText,
            fontSize = 12.sp,
            color = if (isActive) TvAccentCyan else TvTextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TvLibraryMediaCard(
    item: MediaItem,
    thumbnailUrl: String,
    isFocusable: Boolean,
    focusRequester: FocusRequester,
    consumeRightEdge: Boolean,
    onDpadUpFromTopRow: (() -> Unit)?,
    onPlay: () -> Unit,
    onOpenActions: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.025f else 1.0f,
        animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
        label = "library_card_scale"
    )
    val durSec = (item.durationMs / 1000).coerceAtLeast(0L)
    val subtitleText = when {
        item.mediaType == MediaType.IMAGE -> "Photo"
        durSec > 0 -> "%02d:%02d • %s".format(durSec / 60, durSec % 60, item.mediaType.name.lowercase().replaceFirstChar { it.uppercase() })
        else -> item.mediaType.name.lowercase().replaceFirstChar { it.uppercase() }
    }

    Column(
        modifier = modifier
            .zIndex(if (isFocused) 1f else 0f)
            .focusRequester(focusRequester)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) TvSurfaceVariant else TvSurfaceVariant.copy(alpha = 0.85f))
            .border(
                width = 2.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(isFocusable)
            .tvStandbyCardInput(
                enabled = isFocusable,
                consumeRightEdge = consumeRightEdge,
                onDpadUp = onDpadUpFromTopRow,
                onPrimaryClick = onPlay,
                onOpenActions = onOpenActions
            )
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0F111A)),
            contentAlignment = Alignment.Center
        ) {
            if (item.mediaType == MediaType.AUDIO) {
                Icon(
                    Icons.Filled.Audiotrack,
                    contentDescription = item.title,
                    tint = TvAccentCyan,
                    modifier = Modifier.size(34.dp)
                )
            } else {
                AsyncImage(
                    model = thumbnailUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (isFocused) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isFocused) Color.White else TvTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitleText,
            fontSize = 11.sp,
            color = TvTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StandbyActionOverlay(
    title: String,
    subtitle: String,
    actions: List<StandbyModalAction>,
    onDismiss: () -> Unit
) {
    val actionRequesters = remember(actions.size) { List(actions.size) { FocusRequester() } }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(50)
        if (actionRequesters.isNotEmpty()) {
            runCatching { actionRequesters.first().requestFocus() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .pointerInput(Unit) { detectTapGestures { onDismiss() } },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(420.dp)
                .shadow(16.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFA121520))
                .border(1.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                .pointerInput(Unit) { detectTapGestures {} }
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = subtitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TvAccentCyan
            )
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            actions.forEachIndexed { idx, action ->
                var isFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(actionRequesters[idx])
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                isFocused && action.isDestructive -> TvAccentRed
                                isFocused -> TvBrandIndigo
                                action.isPrimary -> TvBrandIndigo.copy(alpha = 0.35f)
                                else -> TvSurfaceVariant.copy(alpha = 0.85f)
                            }
                        )
                        .border(
                            width = if (isFocused) 2.dp else 1.dp,
                            color = if (isFocused) Color.White else Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .onFocusChanged { isFocused = it.isFocused }
                        .focusable()
                        .onKeyEvent { keyEvent ->
                            if (keyEvent.type == KeyEventType.KeyDown) {
                                when (keyEvent.nativeKeyEvent.keyCode) {
                                    android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                                        if (idx > 0) runCatching { actionRequesters[idx - 1].requestFocus() }
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                        if (idx < actions.lastIndex) runCatching { actionRequesters[idx + 1].requestFocus() }
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                    android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> true
                                    android.view.KeyEvent.KEYCODE_BACK -> {
                                        if (keyEvent.nativeKeyEvent.repeatCount == 0) onDismiss()
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                    android.view.KeyEvent.KEYCODE_ENTER,
                                    android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                    android.view.KeyEvent.KEYCODE_BUTTON_A,
                                    android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                        if (keyEvent.nativeKeyEvent.repeatCount == 0) action.onClick()
                                        true
                                    }
                                    else -> false
                                }
                            } else false
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { action.onClick() }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = action.icon,
                            contentDescription = action.label,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = action.label,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

