package com.example.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.model.LiveChannelModel
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.LiveBadgePill
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private enum class LiveSheet {
    NONE,
    AUDIO,
    SUBTITLES
}

@OptIn(UnstableApi::class)
@Composable
fun LivePlayerScreen(
    initialChannelId: String,
    channels: List<LiveChannelModel>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current

    var currentIndex by remember(initialChannelId, channels) {
        mutableIntStateOf(channels.indexOfFirst { it.id == initialChannelId }.coerceAtLeast(0))
    }
    val channel = channels.getOrElse(currentIndex) { channels.first() }

    var isFullscreen by remember { mutableStateOf(true) }
    var controlsVisible by remember { mutableStateOf(true) }
    var showEpgDrawer by remember { mutableStateOf(false) }
    var activeSheet by remember { mutableStateOf(LiveSheet.NONE) }
    var isBuffering by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var usingFallback by remember(channel.id) { mutableStateOf(false) }
    var retryToken by remember { mutableIntStateOf(0) }

    var selectedSubtitle by remember { mutableStateOf(strings.offOption) }
    var selectedAudio by remember { mutableStateOf("Stereo") }

    // Manage landscape & immersive fullscreen
    DisposableEffect(isFullscreen) {
        val activity = context as? Activity
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        val window = activity?.window
        val controller = if (window != null) WindowCompat.getInsetsController(window, view) else null

        if (isFullscreen) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }

        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            activity?.requestedOrientation = originalOrientation
        }
    }

    val exoPlayer = remember { ExoPlayer.Builder(context).build() }

    val activeUrl = if (usingFallback) channel.fallbackStreamUrl else channel.streamUrl

    LaunchedEffect(channel.id, activeUrl, retryToken) {
        hasError = false
        isBuffering = true
        exoPlayer.setMediaItem(MediaItem.fromUri(activeUrl))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
            }

            override fun onPlayerError(error: PlaybackException) {
                if (!usingFallback) {
                    usingFallback = true
                } else {
                    hasError = true
                    isBuffering = false
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(controlsVisible, showEpgDrawer, activeSheet) {
        if (controlsVisible && !showEpgDrawer && activeSheet == LiveSheet.NONE) {
            delay(5000L)
            controlsVisible = false
        }
    }

    fun switchChannel(delta: Int) {
        if (channels.isNotEmpty()) {
            currentIndex = (currentIndex + delta + channels.size) % channels.size
            controlsVisible = true
        }
    }

    BackHandler {
        if (showEpgDrawer) showEpgDrawer = false else onBack()
    }

    val currentProgram = channel.epgSchedule.firstOrNull()
    val nextProgram = channel.epgSchedule.getOrNull(1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_CHANNEL_UP, KeyEvent.KEYCODE_DPAD_UP -> {
                            switchChannel(1)
                            true
                        }
                        KeyEvent.KEYCODE_CHANNEL_DOWN, KeyEvent.KEYCODE_DPAD_DOWN -> {
                            switchChannel(-1)
                            true
                        }
                        else -> {
                            controlsVisible = true
                            false
                        }
                    }
                } else false
            }
            .clickable { controlsVisible = !controlsVisible }
            .testTag("live_player_screen")
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    keepScreenOn = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (isBuffering && !hasError) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(color = CrimsonPrimary)
                Text(strings.buffering, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
            }
        }

        if (hasError) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalElevated,
                border = BorderStroke(1.dp, CrimsonPrimary)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(strings.liveStreamError, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = {
                            usingFallback = false
                            retryToken++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.retryStream)
                    }
                }
            }
        }

        // Overlay HUD
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ObsidianBg.copy(alpha = 0.85f),
                                Color.Transparent,
                                ObsidianBg.copy(alpha = 0.92f)
                            )
                        )
                    )
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                // Top Bar: Back to Channels + Channel Logo & Name + LIVE indicator + Fullscreen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onBack)
                                .testTag("live_player_back_button"),
                            color = CharcoalSurface.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backToChannels, tint = TextPrimary)
                                Text(strings.backToChannels, color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(channel.accentColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(channel.logoInitials, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${channel.number} • ${channel.name}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                LiveBadgePill(label = strings.liveBadge)
                            }
                            Text(
                                text = channel.resolutionBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = LiveEmerald
                            )
                        }
                    }

                    IconButton(
                        onClick = { isFullscreen = !isFullscreen },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CharcoalSurface.copy(alpha = 0.75f))
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            contentDescription = if (isFullscreen) strings.exitFullscreen else strings.fullscreen,
                            tint = TextPrimary
                        )
                    }
                }

                // Bottom EPG Banner + Channel Switcher + Audio/Subtitles
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CharcoalSurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${strings.nowPlaying}: ${currentProgram?.title?.get(language).orEmpty()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            if (nextProgram != null) {
                                Text(
                                    text = "${strings.upNext}: ${nextProgram.title.get(language)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CinemaGold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlayerOptionPill(
                                icon = Icons.Filled.SkipPrevious,
                                label = strings.previousChannel,
                                onClick = { switchChannel(-1) }
                            )
                            PlayerOptionPill(
                                icon = Icons.Filled.SkipNext,
                                label = strings.nextChannel,
                                onClick = { switchChannel(1) }
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlayerOptionPill(
                                icon = Icons.Filled.Schedule,
                                label = strings.channelGuide,
                                onClick = { showEpgDrawer = !showEpgDrawer }
                            )
                            PlayerOptionPill(
                                icon = Icons.Filled.Audiotrack,
                                label = strings.audioTrack,
                                onClick = { activeSheet = LiveSheet.AUDIO }
                            )
                            PlayerOptionPill(
                                icon = Icons.Filled.ClosedCaption,
                                label = strings.subtitles,
                                onClick = { activeSheet = LiveSheet.SUBTITLES }
                            )
                        }
                    }
                }
            }
        }

        // Slide-over Channel & EPG Switcher Panel
        if (showEpgDrawer) {
            Surface(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(320.dp)
                    .padding(12.dp),
                shape = RoundedCornerShape(20.dp),
                color = CharcoalSurface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.channelGuide, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        IconButton(onClick = { showEpgDrawer = false }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.closeAction, tint = TextPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(channels.indices.toList()) { idx ->
                            val ch = channels[idx]
                            val isSelected = idx == currentIndex
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        currentIndex = idx
                                        showEpgDrawer = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) CrimsonPrimary.copy(alpha = 0.24f) else CharcoalElevated,
                                border = BorderStroke(1.dp, if (isSelected) CrimsonPrimary else SubtleBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(ch.accentColorHex)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(ch.logoInitials, style = MaterialTheme.typography.labelSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${ch.number} • ${ch.name}", style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
                                        Text(
                                            ch.epgSchedule.firstOrNull()?.title?.get(language).orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        when (activeSheet) {
            LiveSheet.AUDIO -> {
                SelectionOptionDialog(
                    title = strings.audioTrack,
                    options = listOf("Stereo", "Dolby Digital", "Original"),
                    selected = selectedAudio,
                    onSelect = {
                        selectedAudio = it
                        activeSheet = LiveSheet.NONE
                    },
                    onDismiss = { activeSheet = LiveSheet.NONE }
                )
            }
            LiveSheet.SUBTITLES -> {
                SelectionOptionDialog(
                    title = strings.subtitles,
                    options = listOf(strings.offOption, "English", "Français", "العربية"),
                    selected = selectedSubtitle,
                    onSelect = { choice ->
                        selectedSubtitle = choice
                        val disabled = choice == strings.offOption
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                            .buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, disabled)
                            .build()
                        activeSheet = LiveSheet.NONE
                    },
                    onDismiss = { activeSheet = LiveSheet.NONE }
                )
            }
            LiveSheet.NONE -> {}
        }
    }
}
