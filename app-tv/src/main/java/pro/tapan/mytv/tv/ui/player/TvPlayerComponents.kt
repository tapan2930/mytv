package pro.tapan.mytv.tv.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import coil.request.ImageRequest
import pro.tapan.mytv.core.model.MediaItem
import pro.tapan.mytv.tv.playback.AudioTrackInfo
import pro.tapan.mytv.tv.playback.MediaFormatInfo
import pro.tapan.mytv.tv.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ──────────────────────────────────────────────────────────────
// Component 1: PlayerActionButton (Reusable)
// ──────────────────────────────────────────────────────────────

@Composable
fun PlayerActionButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    accentColor: Color = TvBrandIndigo,
    iconSize: Dp = 17.dp,
    isFocusable: Boolean = true,
    onFocused: (() -> Unit)? = null,
    onDpadUp: (() -> Unit)? = null,
    onDpadDown: (() -> Unit)? = null,
    onDpadLeft: (() -> Unit)? = null,
    onDpadRight: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1.0f,
        animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
        label = "action_btn_scale"
    )

    Box(
        modifier = modifier
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(10.dp))
            .background(if (isFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.85f))
            .border(2.dp, if (isFocused) Color.White else Color.Transparent, RoundedCornerShape(10.dp))
            .onFocusChanged {
                isFocused = it.isFocused
                if (it.isFocused) onFocused?.invoke()
            }
            .focusable(isFocusable)
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                            if (onDpadUp != null) {
                                onDpadUp()
                                true
                            } else false
                        }

                        android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                            if (onDpadDown != null) {
                                onDpadDown()
                                true
                            } else false
                        }

                        android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                        android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT -> {
                            if (onDpadLeft != null) {
                                onDpadLeft()
                                true
                            } else false
                        }

                        android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                        android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> {
                            if (onDpadRight != null) {
                                onDpadRight()
                                true
                            } else false
                        }

                        android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                        android.view.KeyEvent.KEYCODE_ENTER,
                        android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                        android.view.KeyEvent.KEYCODE_BUTTON_A,
                        android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                            if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                onClick()
                            }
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
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Icon(
                icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(iconSize)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 2: PlayerTopBar
// ──────────────────────────────────────────────────────────────

@Composable
fun PlayerTopBar(
    title: String,
    mimeType: String,
    width: Int,
    height: Int,
    mediaFormatInfo: MediaFormatInfo = MediaFormatInfo(),
    positionMs: Long = 0L,
    durationMs: Long = 0L,
    playbackSpeed: Float = 1.0f,
    playlistSize: Int = 0,
    currentPlaylistIndex: Int = -1,
    modifier: Modifier = Modifier
) {
    val effectiveW = if (mediaFormatInfo.videoWidth > 0) mediaFormatInfo.videoWidth else width
    val effectiveH = if (mediaFormatInfo.videoHeight > 0) mediaFormatInfo.videoHeight else height
    val resolutionLabel = when {
        effectiveW >= 3840 || effectiveH >= 2160 -> "4K UHD"
        effectiveW >= 1920 || effectiveH >= 1080 -> "1080p FHD"
        effectiveW >= 1280 || effectiveH >= 720 -> "720p HD"
        effectiveW > 0 || effectiveH > 0 -> "${effectiveH}p"
        else -> null
    }
    val fpsSuffix = if (mediaFormatInfo.frameRate >= 48f) " ${mediaFormatInfo.frameRate.toInt()}fps" else ""
    val endsAtText = remember(positionMs / 10_000L, durationMs, playbackSpeed) {
        if (durationMs > 0L && durationMs > positionMs) {
            val remainingAdjustedMs = ((durationMs - positionMs) / playbackSpeed.coerceAtLeast(0.25f)).toLong()
            val endMillis = System.currentTimeMillis() + remainingAdjustedMs
            "Ends at ${SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(endMillis))}"
        } else null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xF50A0A0A),
                        Color(0xCC0A0A0A),
                        Color(0x660A0A0A),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 32.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Wi-Fi Streaming", fontSize = 12.sp, color = TvTextSecondary)
                    Text("•", fontSize = 12.sp, color = TvTextSecondary)
                    Text(
                        text = mimeType.substringAfter('/').uppercase(),
                        fontSize = 12.sp,
                        color = TvTextSecondary
                    )
                    if (endsAtText != null) {
                        Text("•", fontSize = 12.sp, color = TvTextSecondary)
                        Text(
                            text = endsAtText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TvAccentCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (playlistSize > 1 && currentPlaylistIndex in 0 until playlistSize) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Text(
                            text = "Queue ${currentPlaylistIndex + 1}/$playlistSize",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (resolutionLabel != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(TvAccentCyan.copy(alpha = 0.18f))
                    ) {
                        Text(
                            text = "$resolutionLabel$fpsSuffix",
                            color = TvAccentCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                mediaFormatInfo.videoCodec?.let { vCodec ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(TvSurfaceVariant.copy(alpha = 0.9f))
                    ) {
                        Text(
                            text = vCodec,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                mediaFormatInfo.audioBadgeText?.let { audioBadge ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(TvBrandIndigo.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = audioBadge,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 3: PlayerCenterControls
// ──────────────────────────────────────────────────────────────

@Composable
fun PlayerCenterControls(
    isPlaying: Boolean,
    playFocusRequester: FocusRequester,
    onTogglePlayPause: () -> Unit,
    onRewind: () -> Unit,
    onForward: () -> Unit,
    onDpadUp: () -> Unit,
    onDpadDown: () -> Unit,
    modifier: Modifier = Modifier,
    isFocusable: Boolean = true,
    hasPlaylist: Boolean = false,
    hasPrevious: Boolean = false,
    hasNext: Boolean = false,
    prevFocusRequester: FocusRequester = remember { FocusRequester() },
    rewFocusRequester: FocusRequester = remember { FocusRequester() },
    ffFocusRequester: FocusRequester = remember { FocusRequester() },
    nextFocusRequester: FocusRequester = remember { FocusRequester() },
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {},
    onInteraction: () -> Unit = {}
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (hasPlaylist) {
            var isPrevFocused by remember { mutableStateOf(false) }
            val prevScale by animateFloatAsState(
                targetValue = if (isPrevFocused) 1.10f else 1.0f,
                animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                label = "center_prev_scale"
            )
            Box(
                modifier = Modifier
                    .focusRequester(prevFocusRequester)
                    .graphicsLayer { scaleX = prevScale; scaleY = prevScale }
                    .alpha(if (hasPrevious) 1f else 0.38f)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isPrevFocused) TvSurfaceVariant else Color.White.copy(alpha = 0.1f))
                    .border(2.dp, if (isPrevFocused) Color.White else Color.Transparent, CircleShape)
                    .onFocusChanged {
                        isPrevFocused = it.hasFocus
                        if (it.hasFocus) onInteraction()
                    }
                    .focusable(isFocusable)
                    .onKeyEvent { keyEvent ->
                        if (keyEvent.type == KeyEventType.KeyDown) {
                            when (keyEvent.nativeKeyEvent.keyCode) {
                                android.view.KeyEvent.KEYCODE_DPAD_UP -> { onDpadUp(); true }
                                android.view.KeyEvent.KEYCODE_DPAD_DOWN -> { onDpadDown(); true }
                                android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT -> {
                                    onInteraction()
                                    true // Consume leftmost boundary
                                }
                                android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                                android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> {
                                    onInteraction()
                                    try { rewFocusRequester.requestFocus() } catch (_: Exception) {}
                                    true
                                }
                                android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                android.view.KeyEvent.KEYCODE_ENTER,
                                android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                android.view.KeyEvent.KEYCODE_BUTTON_A,
                                android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                    if (keyEvent.nativeKeyEvent.repeatCount == 0 && hasPrevious) {
                                        onPrevious()
                                    }
                                    true
                                }
                                else -> false
                            }
                        } else false
                    }
                    .clickable(
                        enabled = isFocusable && hasPrevious,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onPrevious() },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    Icons.Filled.SkipPrevious,
                    contentDescription = "Previous in Queue",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // Rewind -10s
        var isRewFocused by remember { mutableStateOf(false) }
        val rewScale by animateFloatAsState(
            targetValue = if (isRewFocused) 1.10f else 1.0f,
            animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
            label = "center_rew_scale"
        )
        Box(
            modifier = Modifier
                .focusRequester(rewFocusRequester)
                .graphicsLayer { scaleX = rewScale; scaleY = rewScale }
                .size(56.dp)
                .clip(CircleShape)
                .background(if (isRewFocused) TvSurfaceVariant else Color.White.copy(alpha = 0.1f))
                .border(2.dp, if (isRewFocused) Color.White else Color.Transparent, CircleShape)
                .onFocusChanged {
                    isRewFocused = it.hasFocus
                    if (it.hasFocus) onInteraction()
                }
                .focusable(isFocusable)
                .onKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        when (keyEvent.nativeKeyEvent.keyCode) {
                            android.view.KeyEvent.KEYCODE_DPAD_UP -> { onDpadUp(); true }
                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> { onDpadDown(); true }
                            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                            android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT -> {
                                onInteraction()
                                if (hasPlaylist) {
                                    try { prevFocusRequester.requestFocus() } catch (_: Exception) {}
                                }
                                true
                            }
                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                            android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> {
                                onInteraction()
                                try { playFocusRequester.requestFocus() } catch (_: Exception) {}
                                true
                            }
                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                            android.view.KeyEvent.KEYCODE_ENTER,
                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                    onRewind()
                                }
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
                ) { onRewind() },
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Icon(
                Icons.Filled.Replay10,
                contentDescription = "Rewind 10s",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }

        // Hero Play/Pause
        var isPlayFocused by remember { mutableStateOf(false) }
        val playScale by animateFloatAsState(
            targetValue = if (isPlayFocused) 1.12f else 1.0f,
            animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
            label = "center_play_scale"
        )
        Box(
            modifier = Modifier
                .focusRequester(playFocusRequester)
                .graphicsLayer { scaleX = playScale; scaleY = playScale }
                .size(72.dp)
                .clip(CircleShape)
                .then(
                    if (isPlayFocused) Modifier.background(TvBrandGradient)
                    else Modifier.background(Color.White.copy(alpha = 0.15f))
                )
                .border(2.5.dp, if (isPlayFocused) Color.White else Color.White.copy(alpha = 0.3f), CircleShape)
                .onFocusChanged {
                    isPlayFocused = it.hasFocus
                    if (it.hasFocus) onInteraction()
                }
                .focusable(isFocusable)
                .onKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        when (keyEvent.nativeKeyEvent.keyCode) {
                            android.view.KeyEvent.KEYCODE_DPAD_UP -> { onDpadUp(); true }
                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> { onDpadDown(); true }
                            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                            android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT -> {
                                onInteraction()
                                try { rewFocusRequester.requestFocus() } catch (_: Exception) {}
                                true
                            }
                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                            android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> {
                                onInteraction()
                                try { ffFocusRequester.requestFocus() } catch (_: Exception) {}
                                true
                            }
                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                            android.view.KeyEvent.KEYCODE_ENTER,
                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                    onTogglePlayPause()
                                }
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
                ) { onTogglePlayPause() },
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isPlaying,
                transitionSpec = {
                    (scaleIn(initialScale = 0.8f, animationSpec = tween(150)) + fadeIn(tween(150)))
                        .togetherWith(scaleOut(targetScale = 0.8f, animationSpec = tween(150)) + fadeOut(tween(150)))
                },
                label = "play_pause_icon"
            ) { playing ->
                androidx.compose.material3.Icon(
                    imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (playing) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        // Forward +10s
        var isFfFocused by remember { mutableStateOf(false) }
        val ffScale by animateFloatAsState(
            targetValue = if (isFfFocused) 1.10f else 1.0f,
            animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
            label = "center_ff_scale"
        )
        Box(
            modifier = Modifier
                .focusRequester(ffFocusRequester)
                .graphicsLayer { scaleX = ffScale; scaleY = ffScale }
                .size(56.dp)
                .clip(CircleShape)
                .background(if (isFfFocused) TvSurfaceVariant else Color.White.copy(alpha = 0.1f))
                .border(2.dp, if (isFfFocused) Color.White else Color.Transparent, CircleShape)
                .onFocusChanged {
                    isFfFocused = it.hasFocus
                    if (it.hasFocus) onInteraction()
                }
                .focusable(isFocusable)
                .onKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        when (keyEvent.nativeKeyEvent.keyCode) {
                            android.view.KeyEvent.KEYCODE_DPAD_UP -> { onDpadUp(); true }
                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> { onDpadDown(); true }
                            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                            android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT -> {
                                onInteraction()
                                try { playFocusRequester.requestFocus() } catch (_: Exception) {}
                                true
                            }
                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                            android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> {
                                onInteraction()
                                if (hasPlaylist) {
                                    try { nextFocusRequester.requestFocus() } catch (_: Exception) {}
                                }
                                true
                            }
                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                            android.view.KeyEvent.KEYCODE_ENTER,
                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                    onForward()
                                }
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
                ) { onForward() },
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Icon(
                Icons.Filled.Forward10,
                contentDescription = "Forward 10s",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }

        if (hasPlaylist) {
            var isNextFocused by remember { mutableStateOf(false) }
            val nextScale by animateFloatAsState(
                targetValue = if (isNextFocused) 1.10f else 1.0f,
                animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                label = "center_next_scale"
            )
            Box(
                modifier = Modifier
                    .focusRequester(nextFocusRequester)
                    .graphicsLayer { scaleX = nextScale; scaleY = nextScale }
                    .alpha(if (hasNext) 1f else 0.38f)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isNextFocused) TvSurfaceVariant else Color.White.copy(alpha = 0.1f))
                    .border(2.dp, if (isNextFocused) Color.White else Color.Transparent, CircleShape)
                    .onFocusChanged {
                        isNextFocused = it.hasFocus
                        if (it.hasFocus) onInteraction()
                    }
                    .focusable(isFocusable)
                    .onKeyEvent { keyEvent ->
                        if (keyEvent.type == KeyEventType.KeyDown) {
                            when (keyEvent.nativeKeyEvent.keyCode) {
                                android.view.KeyEvent.KEYCODE_DPAD_UP -> { onDpadUp(); true }
                                android.view.KeyEvent.KEYCODE_DPAD_DOWN -> { onDpadDown(); true }
                                android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT -> {
                                    onInteraction()
                                    try { ffFocusRequester.requestFocus() } catch (_: Exception) {}
                                    true
                                }
                                android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                                android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> {
                                    onInteraction()
                                    true // Consume rightmost boundary
                                }
                                android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                android.view.KeyEvent.KEYCODE_ENTER,
                                android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                android.view.KeyEvent.KEYCODE_BUTTON_A,
                                android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                    if (keyEvent.nativeKeyEvent.repeatCount == 0 && hasNext) {
                                        onNext()
                                    }
                                    true
                                }
                                else -> false
                            }
                        } else false
                    }
                    .clickable(
                        enabled = isFocusable && hasNext,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onNext() },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    Icons.Filled.SkipNext,
                    contentDescription = "Next in Queue",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 4a: ScrubPreviewCard (Netflix & YouTube Style Preview)
// ──────────────────────────────────────────────────────────────

@Composable
fun ScrubPreviewCard(
    scrubPositionMs: Long,
    scrubAnchorMs: Long,
    trackWidth: Dp,
    progressFraction: Float,
    thumbnailUrl: String?,
    modifier: Modifier = Modifier
) {
    val cardWidth = 168.dp
    val cardHeight = 94.5.dp
    val thumbSize = 18.dp

    // 1. Calculate Thumb Center
    val thumbCenter = (trackWidth - thumbSize) * progressFraction + (thumbSize / 2)

    // 2. Clamp Preview Card X Position within Track Bounds
    val maxCardOffset = (trackWidth - cardWidth).coerceAtLeast(0.dp)
    val idealCardX = thumbCenter - (cardWidth / 2)
    val clampedCardX = idealCardX.coerceIn(0.dp, maxCardOffset)

    // 3. Smooth Horizontal Translation Animation
    val animatedCardX by animateDpAsState(
        targetValue = clampedCardX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "preview_card_glide"
    )

    // 4. Calculate Anchor Pointer Arrow Position Relative to Card
    val arrowXWithinCard = (thumbCenter - animatedCardX).coerceIn(12.dp, cardWidth - 12.dp)

    // 5. Time & Delta Formatting
    val curMin = (scrubPositionMs / 1000) / 60
    val curSec = (scrubPositionMs / 1000) % 60
    val deltaMs = scrubPositionMs - scrubAnchorMs
    val deltaSec = deltaMs / 1000
    val deltaSign = if (deltaSec >= 0) "+" else "-"
    val absSec = kotlin.math.abs(deltaSec)
    val deltaText = "$deltaSign%02d:%02d".format(absSec / 60, absSec % 60)

    // Entrance Animation
    var hasAppeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        hasAppeared = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (hasAppeared) 1f else 0f,
        animationSpec = tween(120),
        label = "preview_alpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (hasAppeared) 1f else 0.85f,
        animationSpec = tween(120),
        label = "preview_scale"
    )

    Column(
        modifier = modifier
            .offset(x = animatedCardX, y = (-cardHeight - 14.dp))
            .graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
            },
        horizontalAlignment = Alignment.Start
    ) {
        // Thumbnail Card Container
        Box(
            modifier = Modifier
                .size(cardWidth, cardHeight)
                .shadow(10.dp, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF141722))
                .border(1.5.dp, TvAccentCyan, RoundedCornerShape(10.dp))
        ) {
            // Coil Video Frame
            if (!thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(thumbnailUrl)
                        .crossfade(150)
                        .build(),
                    contentDescription = "Seek preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Scrim & Time Badge at bottom of Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0xB3000000),
                                Color(0xF00A0A0A)
                            )
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "%02d:%02d".format(curMin, curSec),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "[$deltaText]",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (deltaMs >= 0) TvAccentCyan else TvAccentRed
                        )
                    }
                    Text(
                        text = "Press OK to jump",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFFDDDDDD)
                    )
                }
            }
        }

        // Downward Anchor Pointer (Arrow Triangle)
        Canvas(
            modifier = Modifier
                .offset(x = arrowXWithinCard - 6.dp)
                .size(12.dp, 6.dp)
        ) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2f, size.height)
                close()
            }
            drawPath(path, color = TvAccentCyan)
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 4: PlayerSeekBar
// ──────────────────────────────────────────────────────────────

@Composable
fun PlayerSeekBar(
    positionMs: Long,
    durationMs: Long,
    bufferedFraction: Float,
    isScrubbing: Boolean,
    scrubPositionMs: Long,
    scrubAnchorMs: Long,
    scrubberFocusRequester: FocusRequester,
    previewThumbnailUrl: String? = null,
    onScrubLeft: (repeatCount: Int) -> Unit,
    onScrubRight: (repeatCount: Int) -> Unit,
    onScrubKeyReleased: () -> Unit = {},
    onScrubCommit: () -> Unit,
    onScrubCancel: () -> Unit,
    onDpadUp: () -> Unit,
    onDpadDown: () -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier,
    isFocusable: Boolean = true
) {
    val displayPos = if (isScrubbing) scrubPositionMs else positionMs
    val dur = durationMs.coerceAtLeast(1L)
    val curMin = (displayPos / 1000) / 60
    val curSec = (displayPos / 1000) % 60
    val remMs = (dur - displayPos).coerceAtLeast(0L)
    val remMin = (remMs / 1000) / 60
    val remSec = (remMs / 1000) % 60
    val progressFraction = (displayPos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)

    var isScrubberFocused by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "%02d:%02d".format(curMin, curSec),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (isScrubbing) TvAccentCyan else Color.White
        )

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .focusRequester(scrubberFocusRequester)
                .onFocusChanged {
                    isScrubberFocused = it.isFocused
                    if (it.isFocused) onInteraction()
                    if (!it.isFocused && isScrubbing) onScrubCancel()
                }
                .focusable(isFocusable)
                .onKeyEvent { keyEvent ->
                    when (keyEvent.type) {
                        KeyEventType.KeyDown -> {
                            val repeat = keyEvent.nativeKeyEvent.repeatCount
                            when (keyEvent.nativeKeyEvent.keyCode) {
                                android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT -> {
                                    onScrubLeft(repeat)
                                    onInteraction()
                                    true
                                }
                                android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                                android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> {
                                    onScrubRight(repeat)
                                    onInteraction()
                                    true
                                }
                                android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                android.view.KeyEvent.KEYCODE_ENTER,
                                android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                android.view.KeyEvent.KEYCODE_BUTTON_A,
                                android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                    if (repeat == 0 && isScrubbing) onScrubCommit()
                                    onInteraction()
                                    true
                                }
                                android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                                    if (isScrubbing) onScrubCancel()
                                    onInteraction()
                                    onDpadUp()
                                    true
                                }
                                android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                    if (isScrubbing) onScrubCancel()
                                    onInteraction()
                                    onDpadDown()
                                    true
                                }
                                android.view.KeyEvent.KEYCODE_BACK -> {
                                    if (isScrubbing) {
                                        onScrubCancel()
                                        onInteraction()
                                        true
                                    } else false
                                }
                                else -> false
                            }
                        }
                        KeyEventType.KeyUp -> {
                            when (keyEvent.nativeKeyEvent.keyCode) {
                                android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT,
                                android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                                android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> {
                                    onScrubKeyReleased()
                                    true
                                }
                                else -> false
                            }
                        }
                        else -> false
                    }
                }
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            val trackWidth = maxWidth
            val trackHeight = if (isScrubberFocused) 8.dp else 4.dp

            // Background Track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.15f))
            )

            // Buffered Track
            Box(
                modifier = Modifier
                    .fillMaxWidth(bufferedFraction.coerceIn(0f, 1f))
                    .height(trackHeight)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.3f))
            )

            // Played Progress
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction)
                    .height(trackHeight)
                    .clip(RoundedCornerShape(4.dp))
                    .background(TvBrandGradient)
            )

            // Scene Jump Tick Marks (for videos >= 60s)
            if (durationMs >= 60_000L) {
                for (step in 1..9) {
                    val fraction = step / 10f
                    Box(
                        modifier = Modifier
                            .offset(x = (trackWidth * fraction) - 1.dp)
                            .width(2.dp)
                            .height(trackHeight)
                            .background(Color.Black.copy(alpha = 0.45f))
                    )
                }
            }

            // Thumb
            val thumbSize = if (isScrubberFocused) 18.dp else 10.dp
            val thumbOffset = (trackWidth - thumbSize) * progressFraction

            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(
                        width = if (isScrubberFocused) 2.5.dp else 0.dp,
                        color = if (isScrubberFocused) TvAccentCyan else Color.Transparent,
                        shape = CircleShape
                    )
            )

            // Floating Scrub Preview (Netflix & YouTube Style)
            if (isScrubbing) {
                ScrubPreviewCard(
                    scrubPositionMs = scrubPositionMs,
                    scrubAnchorMs = scrubAnchorMs,
                    trackWidth = trackWidth,
                    progressFraction = progressFraction,
                    thumbnailUrl = previewThumbnailUrl
                )
            }
        }

        Text(
            text = "-%02d:%02d".format(remMin, remSec),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TvTextSecondary
        )
    }
}

// ──────────────────────────────────────────────────────────────
// Component 5: PlayerBottomBar
// ──────────────────────────────────────────────────────────────

@Composable
fun PlayerBottomBar(
    positionMs: Long,
    durationMs: Long,
    bufferedFraction: Float,
    isScrubbing: Boolean,
    scrubPositionMs: Long,
    scrubAnchorMs: Long,
    playbackSpeed: Float,
    activeAudioLabel: String,
    activeSubtitleLabel: String = "",
    queueCount: Int = 0,
    aspectModeLabel: String = "Fit",
    playFocusRequester: FocusRequester,
    scrubberFocusRequester: FocusRequester,
    audioBtnFocusRequester: FocusRequester,
    subtitleBtnFocusRequester: FocusRequester? = null,
    previewThumbnailUrl: String? = null,
    speedBtnFocusRequester: FocusRequester? = null,
    queueBtnFocusRequester: FocusRequester? = null,
    aspectBtnFocusRequester: FocusRequester? = null,
    onScrubLeft: (repeatCount: Int) -> Unit,
    onScrubRight: (repeatCount: Int) -> Unit,
    onScrubKeyReleased: () -> Unit = {},
    onScrubCommit: () -> Unit,
    onScrubCancel: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenSubtitles: () -> Unit = {},
    onOpenSpeed: () -> Unit,
    onOpenQueue: () -> Unit = {},
    onCycleAspect: () -> Unit = {},
    onExternalPlayer: () -> Unit,
    onStop: () -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier,
    isFocusable: Boolean = true
) {
    val actualSubtitleRequester = subtitleBtnFocusRequester ?: remember { FocusRequester() }
    val actualSpeedRequester = speedBtnFocusRequester ?: remember { FocusRequester() }
    val actualQueueRequester = queueBtnFocusRequester ?: remember { FocusRequester() }
    val actualAspectRequester = aspectBtnFocusRequester ?: remember { FocusRequester() }
    val vlcBtnFocusRequester = remember { FocusRequester() }
    val stopBtnFocusRequester = remember { FocusRequester() }
    var lastFocusedBottomRequester by remember { mutableStateOf(audioBtnFocusRequester) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        Color(0x33000000),
                        Color(0xCC0A0A0A),
                        Color(0xFA0A0A0A)
                    )
                )
            )
            .padding(horizontal = 32.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Seekbar
            PlayerSeekBar(
                positionMs = positionMs,
                durationMs = durationMs,
                bufferedFraction = bufferedFraction,
                isScrubbing = isScrubbing,
                scrubPositionMs = scrubPositionMs,
                scrubAnchorMs = scrubAnchorMs,
                scrubberFocusRequester = scrubberFocusRequester,
                previewThumbnailUrl = previewThumbnailUrl,
                onScrubLeft = onScrubLeft,
                onScrubRight = onScrubRight,
                onScrubKeyReleased = onScrubKeyReleased,
                onScrubCommit = onScrubCommit,
                onScrubCancel = onScrubCancel,
                onDpadUp = {
                    onInteraction()
                    try { playFocusRequester.requestFocus() } catch (_: Exception) {}
                },
                onDpadDown = {
                    onInteraction()
                    try { lastFocusedBottomRequester.requestFocus() } catch (_: Exception) {}
                },
                onInteraction = onInteraction,
                isFocusable = isFocusable
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Action Buttons Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Audio
                PlayerActionButton(
                    icon = Icons.Filled.Audiotrack,
                    label = "Audio$activeAudioLabel",
                    focusRequester = audioBtnFocusRequester,
                    isFocusable = isFocusable,
                    onFocused = { lastFocusedBottomRequester = audioBtnFocusRequester },
                    onDpadUp = {
                        onInteraction()
                        try { scrubberFocusRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadLeft = { onInteraction() },
                    onDpadRight = {
                        onInteraction()
                        try { actualSubtitleRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onClick = onOpenAudio
                )

                // Subtitles
                PlayerActionButton(
                    icon = Icons.Filled.ClosedCaption,
                    label = "Subtitles$activeSubtitleLabel",
                    focusRequester = actualSubtitleRequester,
                    isFocusable = isFocusable,
                    onFocused = { lastFocusedBottomRequester = actualSubtitleRequester },
                    onDpadUp = {
                        onInteraction()
                        try { scrubberFocusRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadLeft = {
                        onInteraction()
                        try { audioBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadRight = {
                        onInteraction()
                        try { actualSpeedRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onClick = onOpenSubtitles
                )

                // Speed
                val speedLabel = if (playbackSpeed == 1.0f) "1.0×" else "${playbackSpeed}×"
                PlayerActionButton(
                    icon = Icons.Filled.Speed,
                    label = speedLabel,
                    focusRequester = actualSpeedRequester,
                    isFocusable = isFocusable,
                    onFocused = { lastFocusedBottomRequester = actualSpeedRequester },
                    onDpadUp = {
                        onInteraction()
                        try { scrubberFocusRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadLeft = {
                        onInteraction()
                        try { actualSubtitleRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadRight = {
                        onInteraction()
                        try { actualQueueRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onClick = onOpenSpeed
                )

                // Queue
                val queueLabel = if (queueCount > 0) "Queue ($queueCount)" else "Queue"
                PlayerActionButton(
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    label = queueLabel,
                    focusRequester = actualQueueRequester,
                    isFocusable = isFocusable,
                    onFocused = { lastFocusedBottomRequester = actualQueueRequester },
                    onDpadUp = {
                        onInteraction()
                        try { scrubberFocusRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadLeft = {
                        onInteraction()
                        try { actualSpeedRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadRight = {
                        onInteraction()
                        try { actualAspectRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onClick = onOpenQueue
                )

                // Aspect Ratio
                PlayerActionButton(
                    icon = Icons.Filled.AspectRatio,
                    label = aspectModeLabel,
                    focusRequester = actualAspectRequester,
                    isFocusable = isFocusable,
                    onFocused = { lastFocusedBottomRequester = actualAspectRequester },
                    onDpadUp = {
                        onInteraction()
                        try { scrubberFocusRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadLeft = {
                        onInteraction()
                        try { actualQueueRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadRight = {
                        onInteraction()
                        try { vlcBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onClick = onCycleAspect
                )

                // External Player
                PlayerActionButton(
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    label = "VLC",
                    focusRequester = vlcBtnFocusRequester,
                    isFocusable = isFocusable,
                    onFocused = { lastFocusedBottomRequester = vlcBtnFocusRequester },
                    onDpadUp = {
                        onInteraction()
                        try { scrubberFocusRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadLeft = {
                        onInteraction()
                        try { actualAspectRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadRight = {
                        onInteraction()
                        try { stopBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onClick = onExternalPlayer
                )

                // Stop
                PlayerActionButton(
                    icon = Icons.Filled.Close,
                    label = "Stop",
                    accentColor = TvAccentRed,
                    focusRequester = stopBtnFocusRequester,
                    isFocusable = isFocusable,
                    onFocused = { lastFocusedBottomRequester = stopBtnFocusRequester },
                    onDpadUp = {
                        onInteraction()
                        try { scrubberFocusRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadLeft = {
                        onInteraction()
                        try { vlcBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                    },
                    onDpadRight = { onInteraction() },
                    onClick = onStop
                )
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 6: PlaybackSpeedDrawer (Right-Hand Slide-In)
// ──────────────────────────────────────────────────────────────

@Composable
fun PlaybackSpeedDrawer(
    isOpen: Boolean,
    currentSpeed: Float,
    onSpeedSelected: (Float) -> Unit,
    onDismiss: () -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(200)),
        modifier = modifier
    ) {
        val closeBtnFocusRequester = remember { FocusRequester() }
        val speedFocusRequesters = remember { List(speeds.size) { FocusRequester() } }
        val selectedIndex = remember(currentSpeed) {
            speeds.indexOfFirst { kotlin.math.abs(it - currentSpeed) < 0.01f }.takeIf { it >= 0 } ?: 2
        }

        // Focus selected speed (or close button) when drawer opens
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(80)
            try {
                if (selectedIndex in speedFocusRequesters.indices) {
                    speedFocusRequesters[selectedIndex].requestFocus()
                } else {
                    closeBtnFocusRequester.requestFocus()
                }
            } catch (_: Exception) {}
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // Full-screen Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .pointerInput(isOpen) {
                        detectTapGestures {
                            if (isOpen) onDismiss()
                        }
                    }
            )

            // Drawer Panel pinned strictly to CenterEnd (Right side of the screen)
            AnimatedVisibility(
                visible = isOpen,
                enter = slideInHorizontally(tween(250)) { it },
                exit = slideOutHorizontally(tween(200)) { it },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(360.dp)
                        .background(Color(0xF810121A))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)))
                        .padding(28.dp)
                        .pointerInput(Unit) { detectTapGestures {} }
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Playback Speed", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Select Speed Multiplier", fontSize = 12.sp, color = TvTextSecondary)
                            }

                            var isCloseFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .focusRequester(closeBtnFocusRequester)
                                    .onFocusChanged { isCloseFocused = it.hasFocus }
                                    .focusable(isOpen)
                                    .clip(CircleShape)
                                    .background(if (isCloseFocused) TvBrandIndigo else TvSurfaceVariant)
                                    .border(
                                        width = if (isCloseFocused) 2.dp else 1.dp,
                                        color = if (isCloseFocused) Color.White else Color.White.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    )
                                    .onKeyEvent { keyEvent ->
                                        when (keyEvent.nativeKeyEvent.keyCode) {
                                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                if (keyEvent.type == KeyEventType.KeyDown && speedFocusRequesters.isNotEmpty()) {
                                                    try { speedFocusRequesters.first().requestFocus() } catch (_: Exception) {}
                                                    true
                                                } else false
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                            android.view.KeyEvent.KEYCODE_BACK -> {
                                                if (keyEvent.type == KeyEventType.KeyDown) {
                                                    onDismiss()
                                                }
                                                true
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_UP,
                                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> true
                                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                            android.view.KeyEvent.KEYCODE_ENTER,
                                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                if (keyEvent.type == KeyEventType.KeyUp) {
                                                    onDismiss()
                                                }
                                                true
                                            }
                                            else -> false
                                        }
                                    }
                                    .clickable(
                                        enabled = isOpen,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onDismiss() },
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.material3.Icon(
                                    Icons.Filled.Close, contentDescription = "Close Drawer",
                                    tint = Color.White, modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(speeds) { idx, speed ->
                                val isActive = kotlin.math.abs(speed - currentSpeed) < 0.01f
                                var isItemFocused by remember { mutableStateOf(false) }
                                val itemScale by animateFloatAsState(
                                    targetValue = if (isItemFocused) 1.03f else 1.0f,
                                    animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                                    label = "speed_item_scale"
                                )
                                val isFirst = idx == 0
                                val isLast = idx == speeds.size - 1

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(speedFocusRequesters[idx])
                                        .graphicsLayer { scaleX = itemScale; scaleY = itemScale }
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                isItemFocused -> TvBrandIndigo
                                                isActive -> TvBrandIndigo.copy(alpha = 0.35f)
                                                else -> TvSurfaceVariant.copy(alpha = 0.7f)
                                            }
                                        )
                                        .border(
                                            width = when {
                                                isItemFocused -> 2.dp
                                                isActive -> 1.dp
                                                else -> 0.dp
                                            },
                                            color = when {
                                                isItemFocused -> Color.White
                                                isActive -> TvAccentCyan
                                                else -> Color.Transparent
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .onFocusChanged { isItemFocused = it.hasFocus }
                                        .focusable(isOpen)
                                        .onKeyEvent { keyEvent ->
                                            when (keyEvent.nativeKeyEvent.keyCode) {
                                                android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                                android.view.KeyEvent.KEYCODE_BACK -> {
                                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                                        onDismiss()
                                                    }
                                                    true
                                                }
                                                android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> true
                                                android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                                        if (isFirst) {
                                                            try { closeBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                                                            true
                                                        } else {
                                                            try { speedFocusRequesters[idx - 1].requestFocus() } catch (_: Exception) {}
                                                            true
                                                        }
                                                    } else false
                                                }
                                                android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                                        if (isLast) {
                                                            true
                                                        } else {
                                                            try { speedFocusRequesters[idx + 1].requestFocus() } catch (_: Exception) {}
                                                            true
                                                        }
                                                    } else false
                                                }
                                                android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                                android.view.KeyEvent.KEYCODE_ENTER,
                                                android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                                android.view.KeyEvent.KEYCODE_BUTTON_A,
                                                android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                    if (keyEvent.type == KeyEventType.KeyUp) {
                                                        onSpeedSelected(speed)
                                                        onInteraction()
                                                    }
                                                    true
                                                }
                                                else -> false
                                            }
                                        }
                                        .clickable(
                                            enabled = isOpen,
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            onSpeedSelected(speed)
                                            onInteraction()
                                        }
                                        .padding(horizontal = 16.dp, vertical = 13.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (speed == 1.0f) "1.0× (Normal)" else "${speed}×",
                                            fontSize = 14.sp,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                            color = Color.White
                                        )
                                        if (isActive) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(TvAccentCyan),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                androidx.compose.material3.Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = "Selected",
                                                    tint = TvBackground,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 7: AudioTrackDrawer (Right-Hand Slide-In)
// ──────────────────────────────────────────────────────────────

@Composable
fun AudioTrackDrawer(
    isOpen: Boolean,
    tracks: List<AudioTrackInfo>,
    onTrackSelected: (AudioTrackInfo) -> Unit,
    onDismiss: () -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(200)),
        modifier = modifier
    ) {
        val closeBtnFocusRequester = remember { FocusRequester() }
        val trackFocusRequesters = remember(tracks.size) { List(tracks.size) { FocusRequester() } }
        val selectedIndex = remember(tracks) {
            tracks.indexOfFirst { it.isSelected }.takeIf { it >= 0 } ?: 0
        }

        // Focus selected or first track (or close button) when drawer opens
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(80)
            try {
                if (tracks.isNotEmpty() && selectedIndex in trackFocusRequesters.indices) {
                    trackFocusRequesters[selectedIndex].requestFocus()
                } else {
                    closeBtnFocusRequester.requestFocus()
                }
            } catch (_: Exception) {}
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // Full-screen Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .pointerInput(isOpen) {
                        detectTapGestures {
                            if (isOpen) onDismiss()
                        }
                    }
            )

            // Drawer Panel pinned strictly to CenterEnd (Right side of the screen)
            AnimatedVisibility(
                visible = isOpen,
                enter = slideInHorizontally(tween(250)) { it },
                exit = slideOutHorizontally(tween(200)) { it },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(380.dp)
                        .background(Color(0xF810121A))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)))
                        .padding(28.dp)
                        .pointerInput(Unit) { detectTapGestures {} }
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Audio & Languages", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Select Audio Stream", fontSize = 12.sp, color = TvTextSecondary)
                            }

                            var isCloseFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .focusRequester(closeBtnFocusRequester)
                                    .onFocusChanged { isCloseFocused = it.hasFocus }
                                    .focusable(isOpen)
                                    .clip(CircleShape)
                                    .background(if (isCloseFocused) TvBrandIndigo else TvSurfaceVariant)
                                    .border(
                                        width = if (isCloseFocused) 2.dp else 1.dp,
                                        color = if (isCloseFocused) Color.White else Color.White.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    )
                                    .onKeyEvent { keyEvent ->
                                        when (keyEvent.nativeKeyEvent.keyCode) {
                                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                if (keyEvent.type == KeyEventType.KeyDown && tracks.isNotEmpty() && trackFocusRequesters.isNotEmpty()) {
                                                    try { trackFocusRequesters.first().requestFocus() } catch (_: Exception) {}
                                                    true
                                                } else false
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                            android.view.KeyEvent.KEYCODE_BACK -> {
                                                if (keyEvent.type == KeyEventType.KeyDown) {
                                                    onDismiss()
                                                }
                                                true
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_UP,
                                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> true
                                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                            android.view.KeyEvent.KEYCODE_ENTER,
                                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                if (keyEvent.type == KeyEventType.KeyUp) {
                                                    onDismiss()
                                                }
                                                true
                                            }
                                            else -> false
                                        }
                                    }
                                    .clickable(
                                        enabled = isOpen,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onDismiss() },
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.material3.Icon(
                                    Icons.Filled.Close, contentDescription = "Close Drawer",
                                    tint = Color.White, modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        if (tracks.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No alternate audio tracks available", fontSize = 13.sp, color = TvTextSecondary)
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                itemsIndexed(tracks) { idx, track ->
                                    var isTrackItemFocused by remember { mutableStateOf(false) }
                                    val trackScale by animateFloatAsState(
                                        targetValue = if (isTrackItemFocused) 1.03f else 1.0f,
                                        animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                                        label = "drawer_track_scale"
                                    )
                                    val isFirstTrack = idx == 0
                                    val isLastTrack = idx == tracks.size - 1

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(trackFocusRequesters[idx])
                                            .graphicsLayer { scaleX = trackScale; scaleY = trackScale }
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isTrackItemFocused -> TvBrandIndigo
                                                    track.isSelected -> TvBrandIndigo.copy(alpha = 0.35f)
                                                    else -> TvSurfaceVariant.copy(alpha = 0.7f)
                                                }
                                            )
                                            .border(
                                                width = when {
                                                    isTrackItemFocused -> 2.dp
                                                    track.isSelected -> 1.dp
                                                    else -> 0.dp
                                                },
                                                color = when {
                                                    isTrackItemFocused -> Color.White
                                                    track.isSelected -> TvAccentCyan
                                                    else -> Color.Transparent
                                                },
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .onFocusChanged { isTrackItemFocused = it.hasFocus }
                                            .focusable(isOpen)
                                            .onKeyEvent { keyEvent ->
                                                when (keyEvent.nativeKeyEvent.keyCode) {
                                                    android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                                    android.view.KeyEvent.KEYCODE_BACK -> {
                                                        if (keyEvent.type == KeyEventType.KeyDown) {
                                                            onDismiss()
                                                        }
                                                        true
                                                    }
                                                    android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> true
                                                    android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                                                        if (keyEvent.type == KeyEventType.KeyDown) {
                                                            if (isFirstTrack) {
                                                                try { closeBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                                                                true
                                                            } else {
                                                                try { trackFocusRequesters[idx - 1].requestFocus() } catch (_: Exception) {}
                                                                true
                                                            }
                                                        } else false
                                                    }
                                                    android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                        if (keyEvent.type == KeyEventType.KeyDown) {
                                                            if (isLastTrack) {
                                                                true
                                                            } else {
                                                                try { trackFocusRequesters[idx + 1].requestFocus() } catch (_: Exception) {}
                                                                true
                                                            }
                                                        } else false
                                                    }
                                                    android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                                    android.view.KeyEvent.KEYCODE_ENTER,
                                                    android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                                    android.view.KeyEvent.KEYCODE_BUTTON_A,
                                                    android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                        if (keyEvent.type == KeyEventType.KeyUp) {
                                                            onTrackSelected(track)
                                                            onInteraction()
                                                        }
                                                        true
                                                    }
                                                    else -> false
                                                }
                                            }
                                            .clickable(
                                                enabled = isOpen,
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                onTrackSelected(track)
                                                onInteraction()
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = track.label,
                                                    fontSize = 14.sp,
                                                    fontWeight = if (track.isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = Color.White
                                                )
                                                track.language?.let { lang ->
                                                    Text(
                                                        text = "Language: $lang",
                                                        fontSize = 12.sp,
                                                        color = if (isTrackItemFocused) Color.White.copy(alpha = 0.8f) else TvTextSecondary
                                                    )
                                                }
                                            }
                                            if (track.isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(TvAccentCyan),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    androidx.compose.material3.Icon(
                                                        Icons.Filled.Check,
                                                        contentDescription = "Selected",
                                                        tint = TvBackground,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 7b: SubtitleDrawer (Self-contained scrim + right-hand drawer)
// ──────────────────────────────────────────────────────────────

@Composable
fun SubtitleDrawer(
    isOpen: Boolean,
    tracks: List<pro.tapan.mytv.tv.playback.SubtitleTrackInfo>,
    onTrackSelected: (pro.tapan.mytv.tv.playback.SubtitleTrackInfo) -> Unit,
    onDisableSubtitles: () -> Unit,
    onDismiss: () -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(200)),
        modifier = modifier
    ) {
        val isOffSelected = tracks.none { it.isSelected }
        val selectedIndex = remember(tracks) {
            tracks.indexOfFirst { it.isSelected }
        }
        val closeBtnFocusRequester = remember { FocusRequester() }
        val offBtnFocusRequester = remember { FocusRequester() }
        val trackFocusRequesters = remember(tracks.size) { List(tracks.size) { FocusRequester() } }

        // Focus selected track (or Off button, or close button) when drawer opens
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(80)
            try {
                if (isOffSelected) {
                    offBtnFocusRequester.requestFocus()
                } else if (selectedIndex in trackFocusRequesters.indices) {
                    trackFocusRequesters[selectedIndex].requestFocus()
                } else {
                    closeBtnFocusRequester.requestFocus()
                }
            } catch (_: Exception) {}
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // Full-screen Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .pointerInput(isOpen) {
                        detectTapGestures {
                            if (isOpen) onDismiss()
                        }
                    }
            )

            // Drawer Panel pinned strictly to CenterEnd (Right side of the screen)
            AnimatedVisibility(
                visible = isOpen,
                enter = slideInHorizontally(tween(250)) { it },
                exit = slideOutHorizontally(tween(200)) { it },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(380.dp)
                        .background(Color(0xF810121A))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)))
                        .padding(28.dp)
                        .pointerInput(Unit) { detectTapGestures {} }
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Subtitles & Captions", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Select Subtitle Track", fontSize = 12.sp, color = TvTextSecondary)
                            }

                            var isCloseFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .focusRequester(closeBtnFocusRequester)
                                    .onFocusChanged { isCloseFocused = it.hasFocus }
                                    .focusable(isOpen)
                                    .clip(CircleShape)
                                    .background(if (isCloseFocused) TvBrandIndigo else TvSurfaceVariant)
                                    .border(
                                        width = if (isCloseFocused) 2.dp else 1.dp,
                                        color = if (isCloseFocused) Color.White else Color.White.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    )
                                    .onKeyEvent { keyEvent ->
                                        when (keyEvent.nativeKeyEvent.keyCode) {
                                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                if (keyEvent.type == KeyEventType.KeyDown) {
                                                    try { offBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                                                    true
                                                } else false
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                            android.view.KeyEvent.KEYCODE_BACK -> {
                                                if (keyEvent.type == KeyEventType.KeyDown) {
                                                    onDismiss()
                                                }
                                                true
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_UP,
                                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> true
                                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                            android.view.KeyEvent.KEYCODE_ENTER,
                                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                if (keyEvent.type == KeyEventType.KeyUp) {
                                                    onDismiss()
                                                }
                                                true
                                            }
                                            else -> false
                                        }
                                    }
                                    .clickable(
                                        enabled = isOpen,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onDismiss() },
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.material3.Icon(
                                    Icons.Filled.Close, contentDescription = "Close Drawer",
                                    tint = Color.White, modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // "Off" option - always available
                        var isOffFocused by remember { mutableStateOf(false) }
                        val offScale by animateFloatAsState(
                            targetValue = if (isOffFocused) 1.03f else 1.0f,
                            animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                            label = "drawer_off_scale"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(offBtnFocusRequester)
                                .graphicsLayer { scaleX = offScale; scaleY = offScale }
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isOffFocused -> TvBrandIndigo
                                        isOffSelected -> TvBrandIndigo.copy(alpha = 0.35f)
                                        else -> TvSurfaceVariant.copy(alpha = 0.7f)
                                    }
                                )
                                .border(
                                    width = when {
                                        isOffFocused -> 2.dp
                                        isOffSelected -> 1.dp
                                        else -> 0.dp
                                    },
                                    color = when {
                                        isOffFocused -> Color.White
                                        isOffSelected -> TvAccentCyan
                                        else -> Color.Transparent
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .onFocusChanged { isOffFocused = it.hasFocus }
                                .focusable(isOpen)
                                .onKeyEvent { keyEvent ->
                                    when (keyEvent.nativeKeyEvent.keyCode) {
                                        android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                        android.view.KeyEvent.KEYCODE_BACK -> {
                                            if (keyEvent.type == KeyEventType.KeyDown) {
                                                onDismiss()
                                            }
                                            true
                                        }
                                        android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> true
                                        android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                                            if (keyEvent.type == KeyEventType.KeyDown) {
                                                try { closeBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                                                true
                                            } else false
                                        }
                                        android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                            if (keyEvent.type == KeyEventType.KeyDown) {
                                                if (tracks.isNotEmpty() && trackFocusRequesters.isNotEmpty()) {
                                                    try { trackFocusRequesters.first().requestFocus() } catch (_: Exception) {}
                                                    true
                                                } else true
                                            } else false
                                        }
                                        android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                        android.view.KeyEvent.KEYCODE_ENTER,
                                        android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                        android.view.KeyEvent.KEYCODE_BUTTON_A,
                                        android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                            if (keyEvent.type == KeyEventType.KeyUp) {
                                                onDisableSubtitles()
                                                onInteraction()
                                            }
                                            true
                                        }
                                        else -> false
                                    }
                                }
                                .clickable(
                                    enabled = isOpen,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    onDisableSubtitles()
                                    onInteraction()
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Off",
                                        fontSize = 14.sp,
                                        fontWeight = if (isOffSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Disable subtitles",
                                        fontSize = 12.sp,
                                        color = if (isOffFocused) Color.White.copy(alpha = 0.8f) else TvTextSecondary
                                    )
                                }
                                if (isOffSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(TvAccentCyan),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        androidx.compose.material3.Icon(
                                            Icons.Filled.Check,
                                            contentDescription = "Selected",
                                            tint = TvBackground,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (tracks.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No embedded subtitles found", fontSize = 13.sp, color = TvTextSecondary)
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                itemsIndexed(tracks) { idx, track ->
                                    var isTrackItemFocused by remember { mutableStateOf(false) }
                                    val trackScale by animateFloatAsState(
                                        targetValue = if (isTrackItemFocused) 1.03f else 1.0f,
                                        animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                                        label = "drawer_sub_track_scale"
                                    )
                                    val isFirstTrack = idx == 0
                                    val isLastTrack = idx == tracks.size - 1

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(trackFocusRequesters[idx])
                                            .graphicsLayer { scaleX = trackScale; scaleY = trackScale }
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isTrackItemFocused -> TvBrandIndigo
                                                    track.isSelected -> TvBrandIndigo.copy(alpha = 0.35f)
                                                    else -> TvSurfaceVariant.copy(alpha = 0.7f)
                                                }
                                            )
                                            .border(
                                                width = when {
                                                    isTrackItemFocused -> 2.dp
                                                    track.isSelected -> 1.dp
                                                    else -> 0.dp
                                                },
                                                color = when {
                                                    isTrackItemFocused -> Color.White
                                                    track.isSelected -> TvAccentCyan
                                                    else -> Color.Transparent
                                                },
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .onFocusChanged { isTrackItemFocused = it.hasFocus }
                                            .focusable(isOpen)
                                            .onKeyEvent { keyEvent ->
                                                when (keyEvent.nativeKeyEvent.keyCode) {
                                                    android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                                    android.view.KeyEvent.KEYCODE_BACK -> {
                                                        if (keyEvent.type == KeyEventType.KeyDown) {
                                                            onDismiss()
                                                        }
                                                        true
                                                    }
                                                    android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> true
                                                    android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                                                        if (keyEvent.type == KeyEventType.KeyDown) {
                                                            if (isFirstTrack) {
                                                                try { offBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                                                                true
                                                            } else {
                                                                try { trackFocusRequesters[idx - 1].requestFocus() } catch (_: Exception) {}
                                                                true
                                                            }
                                                        } else false
                                                    }
                                                    android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                        if (keyEvent.type == KeyEventType.KeyDown) {
                                                            if (isLastTrack) {
                                                                true
                                                            } else {
                                                                try { trackFocusRequesters[idx + 1].requestFocus() } catch (_: Exception) {}
                                                                true
                                                            }
                                                        } else false
                                                    }
                                                    android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                                    android.view.KeyEvent.KEYCODE_ENTER,
                                                    android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                                    android.view.KeyEvent.KEYCODE_BUTTON_A,
                                                    android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                        if (keyEvent.type == KeyEventType.KeyUp) {
                                                            onTrackSelected(track)
                                                            onInteraction()
                                                        }
                                                        true
                                                    }
                                                    else -> false
                                                }
                                            }
                                            .clickable(
                                                enabled = isOpen,
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                onTrackSelected(track)
                                                onInteraction()
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = track.label,
                                                    fontSize = 14.sp,
                                                    fontWeight = if (track.isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = Color.White
                                                )
                                                track.language?.let { lang ->
                                                    Text(
                                                        text = "Language: $lang",
                                                        fontSize = 12.sp,
                                                        color = if (isTrackItemFocused) Color.White.copy(alpha = 0.8f) else TvTextSecondary
                                                    )
                                                }
                                            }
                                            if (track.isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(TvAccentCyan),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    androidx.compose.material3.Icon(
                                                        Icons.Filled.Check,
                                                        contentDescription = "Selected",
                                                        tint = TvBackground,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 8: QuickSeekFeedback
// ──────────────────────────────────────────────────────────────

@Composable
fun QuickSeekFeedback(
    feedback: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = feedback != null,
        enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.8f),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = 1.1f),
        modifier = modifier
    ) {
        val isAspectFeedback = feedback?.startsWith("Aspect:") == true
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.82f))
                .border(2.dp, TvAccentCyan, CircleShape)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(
                    imageVector = when {
                        isAspectFeedback -> Icons.Filled.AspectRatio
                        feedback?.startsWith("-") == true -> Icons.Filled.FastRewind
                        else -> Icons.Filled.FastForward
                    },
                    contentDescription = null,
                    tint = TvAccentCyan,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    feedback ?: "",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 7c: QueueDrawer (Right-Hand Slide-In)
// ──────────────────────────────────────────────────────────────

@Composable
fun QueueDrawer(
    isOpen: Boolean,
    items: List<MediaItem>,
    currentIndex: Int,
    thumbnailUrlProvider: (MediaItem) -> String,
    onSelectIndex: (Int) -> Unit,
    onRemoveIndex: (Int) -> Unit,
    onDismiss: () -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(200)),
        modifier = modifier
    ) {
        val scope = rememberCoroutineScope()
        val listState = rememberLazyListState()
        val closeBtnFocusRequester = remember { FocusRequester() }
        val playFocusRequesters = remember { mutableListOf<FocusRequester>() }
        val removeFocusRequesters = remember { mutableListOf<FocusRequester>() }
        while (playFocusRequesters.size < items.size) playFocusRequesters.add(FocusRequester())
        while (removeFocusRequesters.size < items.size) removeFocusRequesters.add(FocusRequester())
        var lastFocusedIndex by remember { mutableStateOf(0) }
        var lastFocusedWasRemove by remember { mutableStateOf(false) }

        // Scroll to active item and request focus when drawer opens
        LaunchedEffect(isOpen) {
            if (isOpen) {
                val targetIdx = currentIndex.takeIf { it in items.indices } ?: 0
                lastFocusedWasRemove = false
                if (items.isNotEmpty()) {
                    lastFocusedIndex = targetIdx
                    listState.scrollToItem(targetIdx)
                    kotlinx.coroutines.delay(60)
                    try {
                        playFocusRequesters[targetIdx].requestFocus()
                    } catch (_: Exception) {
                        try { closeBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                    }
                } else {
                    kotlinx.coroutines.delay(60)
                    try { closeBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                }
            }
        }

        // Keep focus valid if items change dynamically while the drawer is open
        LaunchedEffect(items.size) {
            if (isOpen) {
                if (items.isEmpty()) {
                    try { closeBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                } else {
                    val safeIdx = lastFocusedIndex.coerceIn(0, items.lastIndex)
                    lastFocusedIndex = safeIdx
                    listState.scrollToItem(safeIdx)
                    kotlinx.coroutines.delay(40)
                    val targetReq = if (lastFocusedWasRemove) removeFocusRequesters[safeIdx] else playFocusRequesters[safeIdx]
                    try { targetReq.requestFocus() } catch (_: Exception) {}
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // Full-screen Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .pointerInput(isOpen) {
                        detectTapGestures {
                            if (isOpen) onDismiss()
                        }
                    }
            )

            // Drawer Panel pinned strictly to CenterEnd
            AnimatedVisibility(
                visible = isOpen,
                enter = slideInHorizontally(tween(250)) { it },
                exit = slideOutHorizontally(tween(200)) { it },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(420.dp)
                        .background(Color(0xF810121A))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)))
                        .padding(28.dp)
                        .pointerInput(Unit) { detectTapGestures {} }
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Up Next & Queue", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (items.isEmpty()) "Queue is empty" else "${items.size} items in playlist",
                                    fontSize = 12.sp,
                                    color = TvTextSecondary
                                )
                            }

                            var isCloseFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .focusRequester(closeBtnFocusRequester)
                                    .onFocusChanged { isCloseFocused = it.hasFocus }
                                    .focusable(isOpen)
                                    .clip(CircleShape)
                                    .background(if (isCloseFocused) TvBrandIndigo else TvSurfaceVariant)
                                    .border(
                                        width = if (isCloseFocused) 2.dp else 1.dp,
                                        color = if (isCloseFocused) Color.White else Color.White.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    )
                                    .onKeyEvent { keyEvent ->
                                        if (keyEvent.type == KeyEventType.KeyDown) {
                                            when (keyEvent.nativeKeyEvent.keyCode) {
                                                android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                    if (items.isNotEmpty()) {
                                                        scope.launch {
                                                            listState.animateScrollToItem(0)
                                                            try { playFocusRequesters.first().requestFocus() } catch (_: Exception) {}
                                                        }
                                                    }
                                                    true
                                                }
                                                android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                                android.view.KeyEvent.KEYCODE_BACK -> {
                                                    if (keyEvent.nativeKeyEvent.repeatCount == 0) onDismiss()
                                                    true
                                                }
                                                android.view.KeyEvent.KEYCODE_DPAD_UP,
                                                android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> true
                                                android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                                android.view.KeyEvent.KEYCODE_ENTER,
                                                android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                                android.view.KeyEvent.KEYCODE_BUTTON_A,
                                                android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                    if (keyEvent.nativeKeyEvent.repeatCount == 0) onDismiss()
                                                    true
                                                }
                                                else -> false
                                            }
                                        } else false
                                    }
                                    .clickable(
                                        enabled = isOpen,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onDismiss() },
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.material3.Icon(
                                    Icons.Filled.Close, contentDescription = "Close Queue Drawer",
                                    tint = Color.White, modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        if (items.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Add videos or songs to your playlist from the phone app to see them here.",
                                    fontSize = 13.sp,
                                    color = TvTextSecondary
                                )
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                itemsIndexed(items, key = { idx, item -> "${idx}_${item.id}" }) { idx, item ->
                                    val isCurrent = idx == currentIndex
                                    var isRowFocused by remember { mutableStateOf(false) }
                                    var isRemoveFocused by remember { mutableStateOf(false) }
                                    val rowScale by animateFloatAsState(
                                        targetValue = if (isRowFocused) 1.02f else 1.0f,
                                        animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                                        label = "queue_row_scale"
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Primary Play Row
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .focusRequester(playFocusRequesters[idx])
                                                .graphicsLayer { scaleX = rowScale; scaleY = rowScale }
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    when {
                                                        isRowFocused -> TvBrandIndigo
                                                        isCurrent -> TvBrandIndigo.copy(alpha = 0.35f)
                                                        else -> TvSurfaceVariant.copy(alpha = 0.7f)
                                                    }
                                                )
                                                .border(
                                                    width = when {
                                                        isRowFocused -> 2.dp
                                                        isCurrent -> 1.dp
                                                        else -> 0.dp
                                                    },
                                                    color = when {
                                                        isRowFocused -> Color.White
                                                        isCurrent -> TvAccentCyan
                                                        else -> Color.Transparent
                                                    },
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .onFocusChanged {
                                                    isRowFocused = it.hasFocus
                                                    if (it.hasFocus) {
                                                        lastFocusedIndex = idx
                                                        lastFocusedWasRemove = false
                                                        onInteraction()
                                                    }
                                                }
                                                .focusable(isOpen)
                                                .onKeyEvent { keyEvent ->
                                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                                        when (keyEvent.nativeKeyEvent.keyCode) {
                                                            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                                            android.view.KeyEvent.KEYCODE_BACK -> {
                                                                if (keyEvent.nativeKeyEvent.repeatCount == 0) onDismiss()
                                                                true
                                                            }
                                                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                                                try { removeFocusRequesters[idx].requestFocus() } catch (_: Exception) {}
                                                                true
                                                            }
                                                            android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                                                                if (idx == 0) {
                                                                    try { closeBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                                                                } else {
                                                                    scope.launch {
                                                                        listState.animateScrollToItem(idx - 1)
                                                                        try { playFocusRequesters[idx - 1].requestFocus() } catch (_: Exception) {}
                                                                    }
                                                                }
                                                                true
                                                            }
                                                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                                if (idx < items.lastIndex) {
                                                                    scope.launch {
                                                                        listState.animateScrollToItem(idx + 1)
                                                                        try { playFocusRequesters[idx + 1].requestFocus() } catch (_: Exception) {}
                                                                    }
                                                                }
                                                                true
                                                            }
                                                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                                            android.view.KeyEvent.KEYCODE_ENTER,
                                                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                                                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                                if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                                                    onSelectIndex(idx)
                                                                    onInteraction()
                                                                }
                                                                true
                                                            }
                                                            else -> false
                                                        }
                                                    } else false
                                                }
                                                .clickable(
                                                    enabled = isOpen,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) {
                                                    onSelectIndex(idx)
                                                    onInteraction()
                                                }
                                                .padding(10.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(width = 72.dp, height = 42.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(Color(0xFF141722)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    AsyncImage(
                                                        model = ImageRequest.Builder(LocalContext.current)
                                                            .data(thumbnailUrlProvider(item))
                                                            .crossfade(120)
                                                            .build(),
                                                        contentDescription = item.title,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    if (isCurrent) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .background(Color.Black.copy(alpha = 0.45f)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            androidx.compose.material3.Icon(
                                                                Icons.Filled.PlayArrow,
                                                                contentDescription = "Playing",
                                                                tint = TvAccentCyan,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = item.title,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    val durSec = (item.durationMs / 1000).coerceAtLeast(0L)
                                                    val durText = if (durSec > 0) "%02d:%02d".format(durSec / 60, durSec % 60) else item.mediaType.name
                                                    Text(
                                                        text = if (isCurrent) "Playing • $durText" else "#${idx + 1} • $durText",
                                                        fontSize = 11.sp,
                                                        color = if (isCurrent) TvAccentCyan else TvTextSecondary
                                                    )
                                                }
                                            }
                                        }

                                        // Remove Button
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .focusRequester(removeFocusRequesters[idx])
                                                .onFocusChanged {
                                                    isRemoveFocused = it.hasFocus
                                                    if (it.hasFocus) {
                                                        lastFocusedIndex = idx
                                                        lastFocusedWasRemove = true
                                                        onInteraction()
                                                    }
                                                }
                                                .focusable(isOpen)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isRemoveFocused) TvAccentRed else TvSurfaceVariant.copy(alpha = 0.65f))
                                                .border(
                                                    width = if (isRemoveFocused) 2.dp else 0.dp,
                                                    color = if (isRemoveFocused) Color.White else Color.Transparent,
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .onKeyEvent { keyEvent ->
                                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                                        when (keyEvent.nativeKeyEvent.keyCode) {
                                                            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> {
                                                                try { playFocusRequesters[idx].requestFocus() } catch (_: Exception) {}
                                                                true
                                                            }
                                                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> true
                                                            android.view.KeyEvent.KEYCODE_BACK -> {
                                                                if (keyEvent.nativeKeyEvent.repeatCount == 0) onDismiss()
                                                                true
                                                            }
                                                            android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                                                                if (idx == 0) {
                                                                    try { closeBtnFocusRequester.requestFocus() } catch (_: Exception) {}
                                                                } else {
                                                                    scope.launch {
                                                                        listState.animateScrollToItem(idx - 1)
                                                                        try { removeFocusRequesters[idx - 1].requestFocus() } catch (_: Exception) {}
                                                                    }
                                                                }
                                                                true
                                                            }
                                                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                                if (idx < items.lastIndex) {
                                                                    scope.launch {
                                                                        listState.animateScrollToItem(idx + 1)
                                                                        try { removeFocusRequesters[idx + 1].requestFocus() } catch (_: Exception) {}
                                                                    }
                                                                }
                                                                true
                                                            }
                                                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                                            android.view.KeyEvent.KEYCODE_ENTER,
                                                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                                                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                                if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                                                    onRemoveIndex(idx)
                                                                    onInteraction()
                                                                }
                                                                true
                                                            }
                                                            else -> false
                                                        }
                                                    } else false
                                                }
                                                .clickable(
                                                    enabled = isOpen,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) {
                                                    onRemoveIndex(idx)
                                                    onInteraction()
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            androidx.compose.material3.Icon(
                                                Icons.Filled.Delete,
                                                contentDescription = "Remove from queue",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 10: UpNextOverlay (Netflix-Style Auto-Play Card)
// ──────────────────────────────────────────────────────────────

@Composable
fun UpNextOverlay(
    isVisible: Boolean,
    nextMedia: MediaItem?,
    remainingSeconds: Int,
    thumbnailUrl: String?,
    playNowFocusRequester: FocusRequester,
    onPlayNow: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible && nextMedia != null,
        enter = fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 2 },
        exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 2 },
        modifier = modifier
    ) {
        if (nextMedia != null) {
            val cancelFocusRequester = remember { FocusRequester() }
            var isPlayNowFocused by remember { mutableStateOf(false) }
            var isCancelFocused by remember { mutableStateOf(false) }

            LaunchedEffect(isVisible) {
                if (isVisible) {
                    kotlinx.coroutines.delay(60)
                    try { playNowFocusRequester.requestFocus() } catch (_: Exception) {}
                }
            }

            Box(
                modifier = Modifier
                    .padding(end = 32.dp, bottom = 32.dp)
                    .width(350.dp)
                    .shadow(16.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xF2121520))
                    .border(1.5.dp, TvAccentCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 96.dp, height = 54.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1A1E2E))
                        ) {
                            if (!thumbnailUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(thumbnailUrl)
                                        .crossfade(150)
                                        .build(),
                                    contentDescription = nextMedia.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "UP NEXT IN ${remainingSeconds.coerceAtLeast(1)}s",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TvAccentCyan
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = nextMedia.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Play Now
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(playNowFocusRequester)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isPlayNowFocused) TvBrandIndigo else TvBrandIndigo.copy(alpha = 0.7f))
                                .border(
                                    width = if (isPlayNowFocused) 2.dp else 1.dp,
                                    color = if (isPlayNowFocused) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .onFocusChanged { isPlayNowFocused = it.hasFocus }
                                .focusable(isVisible)
                                .onKeyEvent { keyEvent ->
                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                        when (keyEvent.nativeKeyEvent.keyCode) {
                                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                                try { cancelFocusRequester.requestFocus() } catch (_: Exception) {}
                                                true
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                            android.view.KeyEvent.KEYCODE_DPAD_UP,
                                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> true
                                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                            android.view.KeyEvent.KEYCODE_ENTER,
                                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                if (keyEvent.nativeKeyEvent.repeatCount == 0) onPlayNow()
                                                true
                                            }
                                            else -> false
                                        }
                                    } else false
                                }
                                .clickable(
                                    enabled = isVisible,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onPlayNow() }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Play Now", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        // Cancel
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(cancelFocusRequester)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isCancelFocused) TvAccentRed else TvSurfaceVariant)
                                .border(
                                    width = if (isCancelFocused) 2.dp else 1.dp,
                                    color = if (isCancelFocused) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .onFocusChanged { isCancelFocused = it.hasFocus }
                                .focusable(isVisible)
                                .onKeyEvent { keyEvent ->
                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                        when (keyEvent.nativeKeyEvent.keyCode) {
                                            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> {
                                                try { playNowFocusRequester.requestFocus() } catch (_: Exception) {}
                                                true
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                                            android.view.KeyEvent.KEYCODE_DPAD_UP,
                                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> true
                                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                            android.view.KeyEvent.KEYCODE_ENTER,
                                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                if (keyEvent.nativeKeyEvent.repeatCount == 0) onCancel()
                                                true
                                            }
                                            else -> false
                                        }
                                    } else false
                                }
                                .clickable(
                                    enabled = isVisible,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onCancel() }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Cancel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 9: BufferingIndicator
// ──────────────────────────────────────────────────────────────

@Composable
fun BufferingIndicator(
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(300)),
        exit = fadeOut(tween(300)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = TvAccentCyan,
                strokeWidth = 3.dp
            )
        }
    }
}

// ──────────────────────────────────────────────────────────────
// Component 11: PlayerErrorOverlay (Codec / Playback Failure)
// ──────────────────────────────────────────────────────────────

@Composable
fun PlayerErrorOverlay(
    errorMessage: String?,
    onRetry: () -> Unit,
    onOpenExternalPlayer: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !errorMessage.isNullOrBlank(),
        enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.94f, animationSpec = tween(200)),
        exit = fadeOut(tween(150)),
        modifier = modifier
    ) {
        if (!errorMessage.isNullOrBlank()) {
            val retryFocusRequester = remember { FocusRequester() }
            val vlcFocusRequester = remember { FocusRequester() }
            val closeFocusRequester = remember { FocusRequester() }
            var isRetryFocused by remember { mutableStateOf(false) }
            var isVlcFocused by remember { mutableStateOf(false) }
            var isCloseFocused by remember { mutableStateOf(false) }

            LaunchedEffect(errorMessage) {
                kotlinx.coroutines.delay(60)
                try { vlcFocusRequester.requestFocus() } catch (_: Exception) {}
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .width(540.dp)
                        .shadow(16.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xF8141622))
                        .border(1.5.dp, TvAccentRed.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Playback Error",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TvAccentRed
                    )
                    Text(
                        text = errorMessage,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(retryFocusRequester)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isRetryFocused) TvAccentCyan else TvSurfaceVariant)
                                .border(
                                    width = if (isRetryFocused) 2.dp else 1.dp,
                                    color = if (isRetryFocused) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .onFocusChanged { isRetryFocused = it.isFocused }
                                .focusable()
                                .onKeyEvent { keyEvent ->
                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                        when (keyEvent.nativeKeyEvent.keyCode) {
                                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                                try { vlcFocusRequester.requestFocus() } catch (_: Exception) {}
                                                true
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                            android.view.KeyEvent.KEYCODE_DPAD_UP,
                                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> true
                                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                            android.view.KeyEvent.KEYCODE_ENTER,
                                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                if (keyEvent.nativeKeyEvent.repeatCount == 0) onRetry()
                                                true
                                            }
                                            else -> false
                                        }
                                    } else false
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onRetry() }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Retry",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isRetryFocused) TvBackground else Color.White
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1.2f)
                                .focusRequester(vlcFocusRequester)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isVlcFocused) TvBrandIndigo else TvBrandIndigo.copy(alpha = 0.75f))
                                .border(
                                    width = if (isVlcFocused) 2.dp else 1.dp,
                                    color = if (isVlcFocused) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .onFocusChanged { isVlcFocused = it.isFocused }
                                .focusable()
                                .onKeyEvent { keyEvent ->
                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                        when (keyEvent.nativeKeyEvent.keyCode) {
                                            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> {
                                                try { retryFocusRequester.requestFocus() } catch (_: Exception) {}
                                                true
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                                try { closeFocusRequester.requestFocus() } catch (_: Exception) {}
                                                true
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_UP,
                                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> true
                                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                            android.view.KeyEvent.KEYCODE_ENTER,
                                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                if (keyEvent.nativeKeyEvent.repeatCount == 0) onOpenExternalPlayer()
                                                true
                                            }
                                            else -> false
                                        }
                                    } else false
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onOpenExternalPlayer() }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.Icon(
                                    Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open in VLC", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(closeFocusRequester)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCloseFocused) TvAccentRed else TvSurfaceVariant)
                                .border(
                                    width = if (isCloseFocused) 2.dp else 1.dp,
                                    color = if (isCloseFocused) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .onFocusChanged { isCloseFocused = it.isFocused }
                                .focusable()
                                .onKeyEvent { keyEvent ->
                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                        when (keyEvent.nativeKeyEvent.keyCode) {
                                            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> {
                                                try { vlcFocusRequester.requestFocus() } catch (_: Exception) {}
                                                true
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                                            android.view.KeyEvent.KEYCODE_DPAD_UP,
                                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> true
                                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                            android.view.KeyEvent.KEYCODE_ENTER,
                                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
                                            android.view.KeyEvent.KEYCODE_BUTTON_A,
                                            android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                                                if (keyEvent.nativeKeyEvent.repeatCount == 0) onClose()
                                                true
                                            }
                                            else -> false
                                        }
                                    } else false
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onClose() }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Close", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
