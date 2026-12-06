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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tv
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import pro.tapan.mytv.core.model.InstallStatus
import pro.tapan.mytv.core.model.MediaType
import pro.tapan.mytv.core.network.client.ConnectionState
import pro.tapan.mytv.core.network.storage.LastPlayedMedia
import pro.tapan.mytv.core.network.storage.PlayedMediaItem
import pro.tapan.mytv.core.network.storage.SettingsRepository
import pro.tapan.mytv.core.network.update.AppUpdateInfo
import pro.tapan.mytv.core.network.update.AppUpdateState
import pro.tapan.mytv.core.network.update.AppVersionComparator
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


@Composable
fun TvSettingsScreen(viewModel: TvMainViewModel) {
    val preferredPlayer by viewModel.preferredPlayer.collectAsState(initial = SettingsRepository.PLAYER_BUILTIN)
    val updateState by viewModel.appUpdateState.collectAsState()
    val installedVersion = viewModel.installedAppVersion
    val lifecycleOwner = LocalLifecycleOwner.current
    var showUnpairConfirmDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isUpdateModalOpen = updateState is AppUpdateState.UpdateAvailable ||
        updateState is AppUpdateState.Downloading ||
        updateState is AppUpdateState.Verifying ||
        updateState is AppUpdateState.ReadyToInstall

    BackHandler(enabled = isUpdateModalOpen) {
        viewModel.dismissAppUpdate()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text("Settings & Preferences", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TvTextPrimary)
            Spacer(modifier = Modifier.height(20.dp))

            // Preference: Default Player Choice
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Default Player Engine", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TvTextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Choose whether to play streams using the built-in ExoPlayer or automatically launch VLC / MX Player on TV.",
                    fontSize = 14.sp,
                    color = TvTextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    var isExoFocused by remember { mutableStateOf(false) }
                    val isExoSelected = preferredPlayer == SettingsRepository.PLAYER_BUILTIN
                    val exoScale by animateFloatAsState(
                        targetValue = if (isExoFocused) 1.04f else 1.0f,
                        animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                        label = "exo_scale"
                    )
                    val exoBorderColor by animateColorAsState(
                        targetValue = if (isExoFocused) Color.White else if (isExoSelected) TvAccentCyan else Color.White.copy(alpha = 0.12f),
                        animationSpec = tween(110),
                        label = "exo_border"
                    )

                    // ExoPlayer Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = exoScale
                                scaleY = exoScale
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (isExoFocused) Modifier.background(TvBrandGradient)
                                else if (isExoSelected) Modifier.background(TvSurfaceVariant)
                                else Modifier.background(TvBackground)
                            )
                            .border(
                                width = if (isExoFocused) 2.5.dp else 1.5.dp,
                                color = exoBorderColor,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .onFocusChanged { isExoFocused = it.isFocused }
                            .focusable()
                            .clickable { viewModel.updatePreferredPlayer(SettingsRepository.PLAYER_BUILTIN) }
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Tv,
                                        contentDescription = null,
                                        tint = if (isExoFocused) Color.White else if (isExoSelected) TvAccentCyan else TvTextSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Built-in ExoPlayer",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isExoFocused) Color.White else if (isExoSelected) TvAccentCyan else TvTextPrimary
                                    )
                                }

                                if (isExoSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Selected",
                                        tint = if (isExoFocused) Color.White else TvAccentCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Hardware-accelerated TV player with seamless Netflix-style OSD, audio scrubbing, and subtitle controls.",
                                fontSize = 13.sp,
                                color = if (isExoFocused) Color.White.copy(alpha = 0.9f) else TvTextSecondary
                            )
                        }
                    }

                    var isExtFocused by remember { mutableStateOf(false) }
                    val isExtSelected = preferredPlayer == SettingsRepository.PLAYER_EXTERNAL
                    val extScale by animateFloatAsState(
                        targetValue = if (isExtFocused) 1.04f else 1.0f,
                        animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                        label = "ext_scale"
                    )
                    val extBorderColor by animateColorAsState(
                        targetValue = if (isExtFocused) Color.White else if (isExtSelected) TvAccentCyan else Color.White.copy(alpha = 0.12f),
                        animationSpec = tween(110),
                        label = "ext_border"
                    )

                    // External Player Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = extScale
                                scaleY = extScale
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (isExtFocused) Modifier.background(TvBrandGradient)
                                else if (isExtSelected) Modifier.background(TvSurfaceVariant)
                                else Modifier.background(TvBackground)
                            )
                            .border(
                                width = if (isExtFocused) 2.5.dp else 1.5.dp,
                                color = extBorderColor,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .onFocusChanged { isExtFocused = it.isFocused }
                            .focusable()
                            .clickable { viewModel.updatePreferredPlayer(SettingsRepository.PLAYER_EXTERNAL) }
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        tint = if (isExtFocused) Color.White else if (isExtSelected) TvAccentCyan else TvTextSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "External Player",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isExtFocused) Color.White else if (isExtSelected) TvAccentCyan else TvTextPrimary
                                    )
                                }

                                if (isExtSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Selected",
                                        tint = if (isExtFocused) Color.White else TvAccentCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Launches VLC for Android, MX Player, or Kodi when a stream arrives for exotic codecs or custom filters.",
                                fontSize = 13.sp,
                                color = if (isExtFocused) Color.White.copy(alpha = 0.9f) else TvTextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Updates Section
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("App Updates", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TvTextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Installed: v${installedVersion.versionName} (Build ${installedVersion.versionCode}) • Check GitHub Releases for new TV client updates.",
                    fontSize = 13.sp,
                    color = TvTextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = TvSurfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SystemUpdate,
                                contentDescription = null,
                                tint = TvAccentCyan,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "My TV Client",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TvTextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val (statusText, statusColor) = when (val state = updateState) {
                                    AppUpdateState.Idle -> "Ready to check for updates" to TvTextSecondary
                                    AppUpdateState.Checking -> "Checking GitHub releases..." to TvAccentCyan
                                    is AppUpdateState.UpToDate -> "You are on the latest version (v${state.currentVersionName})" to TvAccentGreen
                                    is AppUpdateState.NoReleasesFound -> "No published releases found yet" to TvTextSecondary
                                    is AppUpdateState.UpdateAvailable -> "Update ${state.update.tagName} available (${AppVersionComparator.formatFileSize(state.update.sizeBytes)})" to TvAccentCyan
                                    is AppUpdateState.Downloading -> "Downloading ${(state.progress * 100).toInt()}%..." to TvAccentCyan
                                    is AppUpdateState.Verifying -> "Verifying checksum..." to TvAccentCyan
                                    is AppUpdateState.ReadyToInstall -> "Update ${state.update.tagName} ready to install" to TvAccentGreen
                                    is AppUpdateState.Error -> state.message to TvAccentRed
                                }
                                Text(
                                    text = statusText,
                                    fontSize = 13.sp,
                                    color = statusColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        var isCheckUpdateFocused by remember { mutableStateOf(false) }
                        val checkUpdateScale by animateFloatAsState(
                            targetValue = if (isCheckUpdateFocused) 1.05f else 1.0f,
                            animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                            label = "check_update_scale"
                        )
                        val checkUpdateBorder by animateColorAsState(
                            targetValue = if (isCheckUpdateFocused) Color.White else Color.White.copy(alpha = 0.15f),
                            animationSpec = tween(110),
                            label = "check_update_border"
                        )

                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = checkUpdateScale
                                    scaleY = checkUpdateScale
                                }
                                .clip(RoundedCornerShape(10.dp))
                                .then(
                                    if (isCheckUpdateFocused) Modifier.background(Color.White)
                                    else Modifier.background(TvBrandGradient)
                                )
                                .border(
                                    width = if (isCheckUpdateFocused) 2.dp else 1.dp,
                                    color = checkUpdateBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .onFocusChanged { isCheckUpdateFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    when (val state = updateState) {
                                        is AppUpdateState.ReadyToInstall -> viewModel.installReadyAppUpdate()
                                        is AppUpdateState.Checking,
                                        is AppUpdateState.Downloading,
                                        is AppUpdateState.Verifying -> Unit
                                        else -> viewModel.checkForAppUpdate()
                                    }
                                }
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (updateState is AppUpdateState.Checking) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = if (isCheckUpdateFocused) TvBackground else Color.White
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = null,
                                        tint = if (isCheckUpdateFocused) TvBackground else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (updateState) {
                                        is AppUpdateState.Checking -> "Checking..."
                                        is AppUpdateState.ReadyToInstall -> "Install Update"
                                        else -> "Check for Updates"
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCheckUpdateFocused) TvBackground else Color.White
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Unpair Button
            var isUnpairFocused by remember { mutableStateOf(false) }
            val unpairScale by animateFloatAsState(
                targetValue = if (isUnpairFocused) 1.04f else 1.0f,
                animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                label = "unpair_scale"
            )
            val unpairBorderColor by animateColorAsState(
                targetValue = if (isUnpairFocused) Color.White else Color.Transparent,
                animationSpec = tween(110),
                label = "unpair_border"
            )

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = unpairScale
                        scaleY = unpairScale
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isUnpairFocused) Color.White else TvAccentRed)
                    .border(
                        width = if (isUnpairFocused) 2.dp else 1.dp,
                        color = unpairBorderColor,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .onFocusChanged { isUnpairFocused = it.isFocused }
                    .focusable()
                    .clickable { showUnpairConfirmDialog = true }
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Unpair / Disconnect from Saved Phone",
                    fontSize = 14.sp,
                    color = if (isUnpairFocused) TvBackground else Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                color = TvSurfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Connection Security:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TvAccentCyan)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "The TV client saves the phone's port and authentication token in encrypted preferences so you do not need to re-enter credentials every time.",
                        fontSize = 13.sp,
                        color = TvTextSecondary
                    )
                }
            }
        }

        // TV Unpair Modal Confirmation Dialog
        if (showUnpairConfirmDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = TvSurfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, TvAccentRed),
                    modifier = Modifier.width(420.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = null,
                            tint = TvAccentRed,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Unpair from Saved Phone?",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This will disconnect current sessions and clear saved authentication tokens. You will need to pair again with the QR code.",
                            fontSize = 13.sp,
                            color = TvTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            var isConfirmFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isConfirmFocused) Color.White else TvAccentRed)
                                    .border(
                                        width = if (isConfirmFocused) 2.dp else 1.dp,
                                        color = if (isConfirmFocused) Color.White else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .onFocusChanged { isConfirmFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        showUnpairConfirmDialog = false
                                        viewModel.unpairAndDisconnect()
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Unpair",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isConfirmFocused) TvBackground else Color.White
                                )
                            }

                            var isCancelFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isCancelFocused) Color.White else TvSurface)
                                    .border(
                                        width = if (isCancelFocused) 2.dp else 1.dp,
                                        color = if (isCancelFocused) Color.White else Color.White.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .onFocusChanged { isCancelFocused = it.isFocused }
                                    .focusable()
                                    .clickable { showUnpairConfirmDialog = false }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Cancel",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCancelFocused) TvBackground else TvTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // TV App Update Modal Overlay
        if (isUpdateModalOpen) {
            TvUpdateModalOverlay(
                updateState = updateState,
                onDownload = { viewModel.downloadAppUpdate(it) },
                onInstall = { viewModel.installReadyAppUpdate() },
                onDismiss = { viewModel.dismissAppUpdate() }
            )
        }
    }
}

@Composable
private fun TvUpdateModalOverlay(
    updateState: AppUpdateState,
    onDownload: (AppUpdateInfo) -> Unit,
    onInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    val primaryFocusRequester = remember { FocusRequester() }

    LaunchedEffect(updateState::class) {
        try {
            primaryFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = TvSurfaceVariant,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, TvAccentCyan),
            modifier = Modifier.width(520.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.SystemUpdate,
                    contentDescription = null,
                    tint = TvAccentCyan,
                    modifier = Modifier.size(38.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                when (updateState) {
                    is AppUpdateState.UpdateAvailable -> {
                        val update = updateState.update
                        Text(
                            text = "Update Available (${update.tagName})",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Current: v${updateState.currentVersionName}  →  New: ${update.tagName}" +
                                if (update.sizeBytes > 0L) " (${AppVersionComparator.formatFileSize(update.sizeBytes)})" else "",
                            fontSize = 13.sp,
                            color = TvAccentCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (update.releaseNotes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(TvBackground.copy(alpha = 0.6f))
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = update.releaseNotes,
                                    fontSize = 12.sp,
                                    color = TvTextSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TvModalActionButton(
                                text = "Download & Update",
                                defaultBg = TvAccentCyan,
                                defaultTextColor = TvBackground,
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(primaryFocusRequester),
                                onClick = { onDownload(update) }
                            )
                            TvModalActionButton(
                                text = "Later",
                                defaultBg = TvSurface,
                                defaultTextColor = TvTextPrimary,
                                modifier = Modifier.weight(1f),
                                onClick = onDismiss
                            )
                        }
                    }

                    is AppUpdateState.Downloading -> {
                        val pct = (updateState.progress * 100).toInt()
                        Text(
                            text = "Downloading ${updateState.update.tagName}",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { updateState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = TvAccentCyan,
                            trackColor = TvBackground
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "$pct% • ${AppVersionComparator.formatFileSize(updateState.downloadedBytes)} / ${AppVersionComparator.formatFileSize(updateState.totalBytes)}",
                            fontSize = 13.sp,
                            color = TvTextSecondary
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        TvModalActionButton(
                            text = "Cancel Download",
                            defaultBg = TvAccentRed,
                            defaultTextColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(primaryFocusRequester),
                            onClick = onDismiss
                        )
                    }

                    is AppUpdateState.Verifying -> {
                        Text(
                            text = "Verifying Update",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = TvAccentCyan,
                            trackColor = TvBackground
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Checking APK integrity and SHA-256 signature...",
                            fontSize = 13.sp,
                            color = TvTextSecondary
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        TvModalActionButton(
                            text = "Cancel",
                            defaultBg = TvSurface,
                            defaultTextColor = TvTextPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(primaryFocusRequester),
                            onClick = onDismiss
                        )
                    }

                    is AppUpdateState.ReadyToInstall -> {
                        val needsPermission = updateState.needsUnknownSourcePermission
                        Text(
                            text = if (needsPermission) "Permission Required" else "Ready to Update",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (needsPermission) {
                                "${updateState.update.tagName} is downloaded and verified. Allow installing unknown apps in TV Settings, then return to update."
                            } else {
                                "${updateState.update.tagName} has been downloaded and verified. Select Install Update to launch the Android TV updater."
                            },
                            fontSize = 13.sp,
                            color = TvTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TvModalActionButton(
                                text = if (needsPermission) "Open Settings" else "Install Update",
                                defaultBg = TvAccentGreen,
                                defaultTextColor = TvBackground,
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(primaryFocusRequester),
                                onClick = onInstall
                            )
                            TvModalActionButton(
                                text = "Later",
                                defaultBg = TvSurface,
                                defaultTextColor = TvTextPrimary,
                                modifier = Modifier.weight(1f),
                                onClick = onDismiss
                            )
                        }
                    }

                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun TvModalActionButton(
    text: String,
    defaultBg: Color,
    defaultTextColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isFocused) Color.White else defaultBg)
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (isFocused) TvBackground else defaultTextColor
        )
    }
}
