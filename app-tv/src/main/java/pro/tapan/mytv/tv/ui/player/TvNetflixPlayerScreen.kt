package pro.tapan.mytv.tv.ui.player

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import pro.tapan.mytv.core.model.MediaItem
import pro.tapan.mytv.tv.playback.AudioTrackInfo
import pro.tapan.mytv.tv.playback.MediaFormatInfo
import pro.tapan.mytv.tv.playback.SubtitleTrackInfo
import pro.tapan.mytv.tv.ui.TvMainViewModel

@UnstableApi
private enum class VideoResizeOption(val label: String, val mode: Int) {
    FIT("Fit", AspectRatioFrameLayout.RESIZE_MODE_FIT),
    ZOOM("Zoom", AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
    FILL("Fill", AspectRatioFrameLayout.RESIZE_MODE_FILL)
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun TvNetflixPlayerScreen(
    media: MediaItem,
    playbackState: pro.tapan.mytv.core.model.PlaybackState,
    audioTracks: List<AudioTrackInfo>,
    subtitleTracks: List<SubtitleTrackInfo> = emptyList(),
    mediaFormatInfo: MediaFormatInfo = MediaFormatInfo(),
    playbackError: String? = null,
    playlist: List<MediaItem> = emptyList(),
    currentPlaylistIndex: Int = -1,
    viewModel: TvMainViewModel,
    onPlayerViewCreated: (PlayerView?) -> Unit
) {
    // ─── Overlay State ───
    var isControllerVisible by remember { mutableStateOf(true) }
    var isSidePanelOpen by remember { mutableStateOf(false) }
    var isSubtitleDrawerOpen by remember { mutableStateOf(false) }
    var isSpeedSelectorOpen by remember { mutableStateOf(false) }
    var isQueueDrawerOpen by remember { mutableStateOf(false) }
    var userInteractedTime by remember { mutableStateOf(System.currentTimeMillis()) }

    // ─── Aspect Ratio & Up Next Dismissal ───
    var resizeModeIndex by remember { mutableStateOf(0) }
    val currentResizeOption = VideoResizeOption.entries[resizeModeIndex % VideoResizeOption.entries.size]
    var dismissedUpNextMediaId by remember { mutableStateOf<String?>(null) }

    // ─── Scrubbing State ───
    var isScrubbing by remember { mutableStateOf(false) }
    var wasPlayingBeforeScrub by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableStateOf(0L) }
    var scrubAnchorMs by remember { mutableStateOf(0L) }
    var consecutiveScrubCount by remember { mutableStateOf(0) }
    var lastScrubPressTime by remember { mutableStateOf(0L) }

    // ─── Quick Seek & HUD Feedback ───
    var quickSeekFeedback by remember { mutableStateOf<String?>(null) }
    var quickSeekTriggerTime by remember { mutableStateOf(0L) }

    // ─── Playback Speed ───
    var playbackSpeed by remember { mutableStateOf(1.0f) }

    // ─── Buffering ───
    val hasPlaybackError = !playbackError.isNullOrBlank()
    val isBuffering = !hasPlaybackError &&
        playbackState.isPlaying.not() &&
        playbackState.positionMs > 0 &&
        playbackState.durationMs > 0 &&
        !playbackState.isEnded

    // ─── Focus Requesters ───
    val playFocusRequester = remember { FocusRequester() }
    val scrubberFocusRequester = remember { FocusRequester() }
    val audioBtnFocusRequester = remember { FocusRequester() }
    val subtitleBtnFocusRequester = remember { FocusRequester() }
    val speedBtnFocusRequester = remember { FocusRequester() }
    val queueBtnFocusRequester = remember { FocusRequester() }
    val aspectBtnFocusRequester = remember { FocusRequester() }
    val upNextPlayFocusRequester = remember { FocusRequester() }
    val rootFocusRequester = remember { FocusRequester() }
    var lastDrawerTriggerRequester by remember { mutableStateOf<FocusRequester?>(null) }

    // Reset per-media transient state when the playing item changes (e.g. queue auto-advance)
    LaunchedEffect(media.id) {
        isScrubbing = false
        consecutiveScrubCount = 0
        dismissedUpNextMediaId = null
        quickSeekFeedback = null
    }

    // ─── Derived Values ───
    val pos = playbackState.positionMs
    val dur = if (playbackState.durationMs > 0) playbackState.durationMs else media.durationMs
    val isPlaying = playbackState.isPlaying
    val bufferedFraction = if (dur > 0) {
        val exo = viewModel.playerManager.exoPlayer
        (exo.bufferedPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val hasPlaylist = playlist.size > 1
    val hasPrevious = hasPlaylist && currentPlaylistIndex > 0
    val hasNext = hasPlaylist && currentPlaylistIndex in 0 until playlist.lastIndex
    val nextMedia = if (hasNext) playlist[currentPlaylistIndex + 1] else null

    // ─── Scrubbing Logic (Tap + Smooth Hold-to-Seek Acceleration) ───
    fun getScrubStep(repeatCount: Int): Long {
        val now = System.currentTimeMillis()
        val diff = now - lastScrubPressTime
        if (diff < 450L || repeatCount > 0) {
            consecutiveScrubCount++
        } else {
            consecutiveScrubCount = 1
        }
        lastScrubPressTime = now
        return when {
            repeatCount >= 18 || consecutiveScrubCount >= 14 -> 90_000L
            repeatCount >= 8 || consecutiveScrubCount >= 7 -> 45_000L
            repeatCount >= 3 || consecutiveScrubCount >= 3 -> 20_000L
            else -> 10_000L
        }
    }

    fun onScrub(deltaSign: Int, repeatCount: Int = 0) {
        val step = getScrubStep(repeatCount)
        val currentDur = if (playbackState.durationMs > 0) playbackState.durationMs
            else if (media.durationMs > 0) media.durationMs
            else viewModel.playerManager.exoPlayer.duration.takeIf { it > 0 } ?: 0L
        val maxDur = if (currentDur > 0) currentDur else Long.MAX_VALUE
        if (!isScrubbing) {
            isScrubbing = true
            wasPlayingBeforeScrub = playbackState.isPlaying
            if (playbackState.isPlaying) {
                viewModel.playerManager.pause()
            }
            scrubAnchorMs = playbackState.positionMs
            scrubPositionMs = (playbackState.positionMs + (deltaSign * step)).coerceIn(0L, maxDur)
        } else {
            scrubPositionMs = (scrubPositionMs + (deltaSign * step)).coerceIn(0L, maxDur)
        }
        userInteractedTime = System.currentTimeMillis()
    }

    fun resetScrubAcceleration() {
        consecutiveScrubCount = 0
    }

    fun commitScrub() {
        if (isScrubbing) {
            viewModel.playerManager.seekTo(scrubPositionMs)
            if (wasPlayingBeforeScrub) {
                viewModel.playerManager.play()
            }
            isScrubbing = false
            consecutiveScrubCount = 0
            userInteractedTime = System.currentTimeMillis()
        }
    }

    fun cancelScrub() {
        if (isScrubbing) {
            if (wasPlayingBeforeScrub) {
                viewModel.playerManager.play()
            }
            isScrubbing = false
            consecutiveScrubCount = 0
            userInteractedTime = System.currentTimeMillis()
        }
    }

    fun triggerQuickSeek(deltaMs: Long, label: String) {
        viewModel.playerManager.seekBy(deltaMs)
        quickSeekFeedback = label
        quickSeekTriggerTime = System.currentTimeMillis()
        userInteractedTime = System.currentTimeMillis()
    }

    fun showHudFeedback(label: String) {
        quickSeekFeedback = label
        quickSeekTriggerTime = System.currentTimeMillis()
        userInteractedTime = System.currentTimeMillis()
    }

    // ─── Quick Seek / HUD Dismiss ───
    LaunchedEffect(quickSeekTriggerTime) {
        if (quickSeekTriggerTime > 0L) {
            kotlinx.coroutines.delay(950)
            quickSeekFeedback = null
        }
    }

    val isAnyDrawerOpen = isSidePanelOpen || isSubtitleDrawerOpen || isSpeedSelectorOpen || isQueueDrawerOpen
    val remainingMs = (dur - pos).coerceAtLeast(0L)
    val isUpNextVisible = nextMedia != null &&
        dur > 30_000L &&
        remainingMs in 1..15_000L &&
        !playbackState.isEnded &&
        dismissedUpNextMediaId != media.id &&
        !isControllerVisible &&
        !isAnyDrawerOpen &&
        !isScrubbing

    // ─── Auto-Hide (5s) ───
    LaunchedEffect(isControllerVisible, isPlaying, userInteractedTime, isAnyDrawerOpen, isScrubbing) {
        if (isControllerVisible && isPlaying && !isAnyDrawerOpen && !isScrubbing) {
            kotlinx.coroutines.delay(5000L)
            isControllerVisible = false
        }
    }

    val isBackgroundControlsFocusable = isControllerVisible && !isAnyDrawerOpen && !hasPlaybackError
    var wasAnyDrawerOpen by remember { mutableStateOf(false) }

    // Focus restoration & dismissal handlers for drawers
    val dismissAudioDrawer: () -> Unit = {
        isSidePanelOpen = false
        isControllerVisible = true
        userInteractedTime = System.currentTimeMillis()
    }

    val dismissSubtitleDrawer: () -> Unit = {
        isSubtitleDrawerOpen = false
        isControllerVisible = true
        userInteractedTime = System.currentTimeMillis()
    }

    val dismissSpeedDrawer: () -> Unit = {
        isSpeedSelectorOpen = false
        isControllerVisible = true
        userInteractedTime = System.currentTimeMillis()
    }

    val dismissQueueDrawer: () -> Unit = {
        isQueueDrawerOpen = false
        isControllerVisible = true
        userInteractedTime = System.currentTimeMillis()
    }

    // ─── Focus Restoration ───
    LaunchedEffect(isAnyDrawerOpen, isControllerVisible) {
        if (wasAnyDrawerOpen && !isAnyDrawerOpen && isControllerVisible) {
            kotlinx.coroutines.delay(50)
            val target = lastDrawerTriggerRequester ?: playFocusRequester
            try { target.requestFocus() } catch (_: Exception) {
                try { playFocusRequester.requestFocus() } catch (_: Exception) {}
            }
            lastDrawerTriggerRequester = null
        }
        wasAnyDrawerOpen = isAnyDrawerOpen
    }

    LaunchedEffect(isControllerVisible, isUpNextVisible, isAnyDrawerOpen) {
        if (isControllerVisible && !isAnyDrawerOpen) {
            kotlinx.coroutines.delay(60)
            try { playFocusRequester.requestFocus() } catch (_: Exception) {}
        } else if (!isControllerVisible && !isUpNextVisible && !isAnyDrawerOpen) {
            try { rootFocusRequester.requestFocus() } catch (_: Exception) {}
        }
    }

    // Keep center focus safe if playlist shrinks to <= 1 while controls are visible
    var hadPlaylist by remember { mutableStateOf(hasPlaylist) }
    LaunchedEffect(hasPlaylist) {
        if (hadPlaylist && !hasPlaylist && isControllerVisible && !isAnyDrawerOpen) {
            kotlinx.coroutines.delay(40)
            try { playFocusRequester.requestFocus() } catch (_: Exception) {}
        }
        hadPlaylist = hasPlaylist
    }

    // ─── BackHandler Priority Chain ───
    // 0. Close playback on fatal player error
    BackHandler(enabled = hasPlaybackError) {
        viewModel.stopPlayback()
    }

    // 1. Close queue drawer
    BackHandler(enabled = isQueueDrawerOpen) {
        dismissQueueDrawer()
    }

    // 2. Close speed drawer
    BackHandler(enabled = !isQueueDrawerOpen && isSpeedSelectorOpen) {
        dismissSpeedDrawer()
    }

    // 3. Close subtitle drawer
    BackHandler(enabled = !isQueueDrawerOpen && !isSpeedSelectorOpen && isSubtitleDrawerOpen) {
        dismissSubtitleDrawer()
    }

    // 4. Close audio drawer
    BackHandler(enabled = !isQueueDrawerOpen && !isSpeedSelectorOpen && !isSubtitleDrawerOpen && isSidePanelOpen) {
        dismissAudioDrawer()
    }

    // 5. Cancel scrubbing
    BackHandler(enabled = !isAnyDrawerOpen && isScrubbing) {
        cancelScrub()
        try { playFocusRequester.requestFocus() } catch (_: Exception) {}
    }

    // 6. Dismiss Up Next card
    BackHandler(enabled = !isAnyDrawerOpen && !isScrubbing && !isControllerVisible && isUpNextVisible) {
        dismissedUpNextMediaId = media.id
    }

    // 7. Hide controls
    BackHandler(enabled = !isAnyDrawerOpen && !isScrubbing && isControllerVisible) {
        isControllerVisible = false
    }

    // ═══════════════════════════════════════════════
    //  ROOT LAYOUT
    // ═══════════════════════════════════════════════
    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(rootFocusRequester)
            .focusable(!isControllerVisible && !isUpNextVisible && !isAnyDrawerOpen && !hasPlaybackError)
            .onKeyEvent { keyEvent ->
                if (!isControllerVisible && !isUpNextVisible && !isAnyDrawerOpen && !hasPlaybackError && keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                        android.view.KeyEvent.KEYCODE_ENTER,
                        android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                        android.view.KeyEvent.KEYCODE_BUTTON_A,
                        android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                            if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                if (isPlaying || viewModel.playerManager.exoPlayer.isPlaying) {
                                    viewModel.playerManager.pause()
                                }
                                isControllerVisible = true
                                userInteractedTime = System.currentTimeMillis()
                            }
                            true
                        }
                        android.view.KeyEvent.KEYCODE_DPAD_UP,
                        android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                            if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                isControllerVisible = true
                                userInteractedTime = System.currentTimeMillis()
                            }
                            true
                        }
                        android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                        android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT -> {
                            triggerQuickSeek(-10000L, "-10s")
                            true
                        }
                        android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                        android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> {
                            triggerQuickSeek(10000L, "+10s")
                            true
                        }
                        else -> false
                    }
                } else false
            }
            .pointerInput(isControllerVisible, isAnyDrawerOpen) {
                detectTapGestures {
                    if (isControllerVisible && !isAnyDrawerOpen) {
                        isControllerVisible = false
                        userInteractedTime = System.currentTimeMillis()
                    }
                }
            }
    ) {
        // ── Layer 1: Video Surface ──
        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    player = viewModel.playerManager.exoPlayer
                    useController = false
                    resizeMode = currentResizeOption.mode
                    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                    isFocusable = false
                    onPlayerViewCreated(this)
                }
            },
            update = { view ->
                if (view.player != viewModel.playerManager.exoPlayer) {
                    view.player = viewModel.playerManager.exoPlayer
                }
                if (view.resizeMode != currentResizeOption.mode) {
                    view.resizeMode = currentResizeOption.mode
                }
                onPlayerViewCreated(view)
            },
            modifier = Modifier.fillMaxSize()
        )

        // ── Layer 2: Buffering Indicator ──
        BufferingIndicator(
            isVisible = isBuffering && !isControllerVisible,
            modifier = Modifier.align(Alignment.Center)
        )

        // ── Layer 3: Quick Seek / HUD Feedback ──
        QuickSeekFeedback(
            feedback = quickSeekFeedback,
            modifier = Modifier.align(Alignment.Center)
        )

        // ── Layer 4: Top Bar ──
        AnimatedVisibility(
            visible = isControllerVisible,
            enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { -it / 2 },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 2 },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            PlayerTopBar(
                title = media.title,
                mimeType = media.mimeType,
                width = media.width,
                height = media.height,
                mediaFormatInfo = mediaFormatInfo,
                positionMs = pos,
                durationMs = dur,
                playbackSpeed = playbackSpeed,
                playlistSize = playlist.size,
                currentPlaylistIndex = currentPlaylistIndex
            )
        }

        // ── Layer 5: Center Controls ──
        AnimatedVisibility(
            visible = isControllerVisible,
            enter = scaleIn(initialScale = 0.85f, animationSpec = tween(200)) + fadeIn(tween(200)),
            exit = scaleOut(targetScale = 0.85f, animationSpec = tween(200)) + fadeOut(tween(200)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            PlayerCenterControls(
                isPlaying = isPlaying,
                playFocusRequester = playFocusRequester,
                isFocusable = isBackgroundControlsFocusable,
                hasPlaylist = hasPlaylist,
                hasPrevious = hasPrevious,
                hasNext = hasNext,
                onPrevious = {
                    viewModel.playPreviousInQueue()
                    userInteractedTime = System.currentTimeMillis()
                },
                onNext = {
                    viewModel.playNextInQueue()
                    userInteractedTime = System.currentTimeMillis()
                },
                onTogglePlayPause = {
                    viewModel.playerManager.togglePlayPause()
                    userInteractedTime = System.currentTimeMillis()
                },
                onRewind = { triggerQuickSeek(-10000L, "-10s") },
                onForward = { triggerQuickSeek(10000L, "+10s") },
                onDpadUp = {},
                onDpadDown = {
                    userInteractedTime = System.currentTimeMillis()
                    try { scrubberFocusRequester.requestFocus() } catch (_: Exception) {}
                },
                onInteraction = { userInteractedTime = System.currentTimeMillis() }
            )
        }

        // ── Layer 6: Bottom Bar ──
        AnimatedVisibility(
            visible = isControllerVisible,
            enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 2 },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val activeTrack = audioTracks.firstOrNull { it.isSelected } ?: audioTracks.firstOrNull()
            val audioBadgeLabel = activeTrack?.language?.let { " ($it)" } ?: ""

            val activeSubtitleTrack = subtitleTracks.firstOrNull { it.isSelected }
            val subtitleBadgeLabel = when {
                activeSubtitleTrack == null -> ""
                !activeSubtitleTrack.language.isNullOrBlank() -> " (${activeSubtitleTrack.language})"
                else -> " (On)"
            }

            val previewThumbnailUrl = remember(media.id, scrubPositionMs, isScrubbing) {
                if (isScrubbing) {
                    viewModel.getThumbnailUrl(media.id, scrubPositionMs)
                } else null
            }

            PlayerBottomBar(
                positionMs = pos,
                durationMs = dur,
                bufferedFraction = bufferedFraction,
                isScrubbing = isScrubbing,
                scrubPositionMs = scrubPositionMs,
                scrubAnchorMs = scrubAnchorMs,
                previewThumbnailUrl = previewThumbnailUrl,
                playbackSpeed = playbackSpeed,
                activeAudioLabel = audioBadgeLabel,
                activeSubtitleLabel = subtitleBadgeLabel,
                queueCount = playlist.size,
                aspectModeLabel = "Aspect: ${currentResizeOption.label}",
                playFocusRequester = playFocusRequester,
                scrubberFocusRequester = scrubberFocusRequester,
                audioBtnFocusRequester = audioBtnFocusRequester,
                subtitleBtnFocusRequester = subtitleBtnFocusRequester,
                speedBtnFocusRequester = speedBtnFocusRequester,
                queueBtnFocusRequester = queueBtnFocusRequester,
                aspectBtnFocusRequester = aspectBtnFocusRequester,
                isFocusable = isBackgroundControlsFocusable,
                onScrubLeft = { repeatCount -> onScrub(-1, repeatCount) },
                onScrubRight = { repeatCount -> onScrub(+1, repeatCount) },
                onScrubKeyReleased = { resetScrubAcceleration() },
                onScrubCommit = { commitScrub() },
                onScrubCancel = {
                    cancelScrub()
                    try { playFocusRequester.requestFocus() } catch (_: Exception) {}
                },
                onOpenAudio = {
                    lastDrawerTriggerRequester = audioBtnFocusRequester
                    isSidePanelOpen = true
                    userInteractedTime = System.currentTimeMillis()
                },
                onOpenSubtitles = {
                    lastDrawerTriggerRequester = subtitleBtnFocusRequester
                    isSubtitleDrawerOpen = true
                    userInteractedTime = System.currentTimeMillis()
                },
                onOpenSpeed = {
                    lastDrawerTriggerRequester = speedBtnFocusRequester
                    isSpeedSelectorOpen = true
                    userInteractedTime = System.currentTimeMillis()
                },
                onOpenQueue = {
                    lastDrawerTriggerRequester = queueBtnFocusRequester
                    isQueueDrawerOpen = true
                    userInteractedTime = System.currentTimeMillis()
                },
                onCycleAspect = {
                    resizeModeIndex = (resizeModeIndex + 1) % VideoResizeOption.entries.size
                    val nextOpt = VideoResizeOption.entries[resizeModeIndex]
                    showHudFeedback("Aspect: ${nextOpt.label}")
                },
                onExternalPlayer = {
                    viewModel.playInExternalPlayer()
                    userInteractedTime = System.currentTimeMillis()
                },
                onStop = { viewModel.stopPlayback() },
                onInteraction = { userInteractedTime = System.currentTimeMillis() }
            )
        }

        // ── Layer 6b: Netflix-Style Up Next Auto-Play Overlay ──
        UpNextOverlay(
            isVisible = isUpNextVisible,
            nextMedia = nextMedia,
            remainingSeconds = ((remainingMs + 999L) / 1000L).toInt(),
            thumbnailUrl = nextMedia?.let { viewModel.getQueueThumbnailUrl(it.id) },
            playNowFocusRequester = upNextPlayFocusRequester,
            onPlayNow = { viewModel.playNextInQueue() },
            onCancel = { dismissedUpNextMediaId = media.id },
            modifier = Modifier.align(Alignment.BottomEnd)
        )

        // ── Layer 7: Playback Speed Drawer (Right-Hand Slide-In) ──
        PlaybackSpeedDrawer(
            isOpen = isSpeedSelectorOpen,
            currentSpeed = playbackSpeed,
            onSpeedSelected = { speed ->
                playbackSpeed = speed
                viewModel.playerManager.setPlaybackSpeed(speed)
                dismissSpeedDrawer()
            },
            onDismiss = dismissSpeedDrawer,
            onInteraction = { userInteractedTime = System.currentTimeMillis() }
        )

        // ── Layer 8: Audio Track Drawer (Self-contained scrim + right-hand drawer) ──
        AudioTrackDrawer(
            isOpen = isSidePanelOpen,
            tracks = audioTracks,
            onTrackSelected = { track ->
                viewModel.selectAudioTrack(track)
                dismissAudioDrawer()
            },
            onDismiss = dismissAudioDrawer,
            onInteraction = { userInteractedTime = System.currentTimeMillis() }
        )

        // ── Layer 9: Subtitle Drawer (Self-contained scrim + right-hand drawer) ──
        SubtitleDrawer(
            isOpen = isSubtitleDrawerOpen,
            tracks = subtitleTracks,
            onTrackSelected = { track ->
                viewModel.selectSubtitleTrack(track)
                dismissSubtitleDrawer()
            },
            onDisableSubtitles = {
                viewModel.disableSubtitles()
                dismissSubtitleDrawer()
            },
            onDismiss = dismissSubtitleDrawer,
            onInteraction = { userInteractedTime = System.currentTimeMillis() }
        )

        // ── Layer 10: Queue Drawer (Right-Hand Slide-In) ──
        QueueDrawer(
            isOpen = isQueueDrawerOpen,
            items = playlist,
            currentIndex = currentPlaylistIndex,
            thumbnailUrlProvider = { item -> viewModel.getQueueThumbnailUrl(item.id) },
            onSelectIndex = { index ->
                viewModel.playPlaylistIndex(index)
                dismissQueueDrawer()
            },
            onRemoveIndex = { index ->
                viewModel.removePlaylistIndex(index)
            },
            onDismiss = dismissQueueDrawer,
            onInteraction = { userInteractedTime = System.currentTimeMillis() }
        )

        // ── Layer 11: Playback Error Overlay (e.g. Unsupported 4K/HEVC Codec) ──
        PlayerErrorOverlay(
            errorMessage = playbackError,
            onRetry = { viewModel.playerManager.retryCurrentStream() },
            onOpenExternalPlayer = { viewModel.playInExternalPlayer() },
            onClose = { viewModel.stopPlayback() }
        )
    }
}
