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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.model.EpisodeModel
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.formatMillisToTimestamp
import kotlinx.coroutines.delay

private enum class VodControlSheet {
    NONE,
    SUBTITLES,
    AUDIO,
    QUALITY,
    SPEED
}

@OptIn(UnstableApi::class)
@Composable
fun VodPlayerScreen(
    mediaItem: MediaItemModel,
    initialEpisodeId: String?,
    autoPlayNextEpisode: Boolean,
    onToggleAutoPlayNext: (Boolean) -> Unit,
    onLoadResumePosition: suspend (String, String?) -> Long,
    onSaveProgress: (mediaId: String, episodeId: String?, seasonNumber: Int?, episodeNumber: Int?, MediaType, Long, Long) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current

    val allEpisodes = remember(mediaItem) {
        mediaItem.seasons.flatMap { it.episodes }
    }
    var currentEpisode by remember(mediaItem.id, initialEpisodeId) {
        mutableStateOf(
            if (mediaItem.type == MediaType.SERIES) {
                allEpisodes.firstOrNull { it.id == initialEpisodeId } ?: allEpisodes.firstOrNull()
            } else null
        )
    }

    val nextEpisode: EpisodeModel? = remember(currentEpisode, allEpisodes) {
        val cur = currentEpisode ?: return@remember null
        val idx = allEpisodes.indexOfFirst { it.id == cur.id }
        if (idx >= 0 && idx + 1 < allEpisodes.size) allEpisodes[idx + 1] else null
    }

    val streamUri = currentEpisode?.streamUrl ?: mediaItem.streamUrl
    val displayTitle = if (currentEpisode != null) {
        "${mediaItem.title.get(language)} • S${currentEpisode!!.seasonNumber}E${currentEpisode!!.episodeNumber}: ${currentEpisode!!.title.get(language)}"
    } else {
        mediaItem.title.get(language)
    }

    // Force immersive landscape mode while watching VOD
    DisposableEffect(Unit) {
        val activity = context as? Activity
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val window = activity?.window
        val controller = if (window != null) WindowCompat.getInsetsController(window, view) else null
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            activity?.requestedOrientation = originalOrientation
        }
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var currentPosMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }
    var controlsVisible by remember { mutableStateOf(true) }
    var activeSheet by remember { mutableStateOf(VodControlSheet.NONE) }

    var selectedSubtitle by remember { mutableStateOf(strings.offOption) }
    var selectedAudio by remember { mutableStateOf("Original (Stereo)") }
    var selectedQuality by remember { mutableStateOf(strings.qualityAuto) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }

    var showNextCountdown by remember { mutableStateOf(false) }
    var countdownSeconds by remember { mutableIntStateOf(5) }
    var hasRecordedStart by remember(currentEpisode?.id, mediaItem.id) { mutableStateOf(false) }

    // Prepare media & resume from last saved position
    LaunchedEffect(streamUri) {
        showNextCountdown = false
        val resumeMs = onLoadResumePosition(mediaItem.id, currentEpisode?.id)
        exoPlayer.setMediaItem(MediaItem.fromUri(streamUri))
        exoPlayer.prepare()
        if (resumeMs > 3_000L) {
            exoPlayer.seekTo(resumeMs)
        }
        exoPlayer.playWhenReady = true
    }

    // Player listener & periodic progress tracker
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing && !hasRecordedStart) {
                    hasRecordedStart = true
                    onSaveProgress(
                        mediaItem.id,
                        currentEpisode?.id,
                        currentEpisode?.seasonNumber,
                        currentEpisode?.episodeNumber,
                        mediaItem.type,
                        exoPlayer.currentPosition,
                        exoPlayer.duration.coerceAtLeast(1L)
                    )
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_ENDED && nextEpisode != null && autoPlayNextEpisode) {
                    showNextCountdown = true
                    countdownSeconds = 5
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            if (hasRecordedStart || exoPlayer.currentPosition > 1000L) {
                onSaveProgress(
                    mediaItem.id,
                    currentEpisode?.id,
                    currentEpisode?.seasonNumber,
                    currentEpisode?.episodeNumber,
                    mediaItem.type,
                    exoPlayer.currentPosition,
                    exoPlayer.duration.coerceAtLeast(1L)
                )
            }
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Poll position and persist progress periodically once playback started
    LaunchedEffect(exoPlayer, currentEpisode?.id) {
        var ticks = 0
        while (true) {
            currentPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration
            if (dur != C.TIME_UNSET && dur > 0L) {
                durationMs = dur
            }
            if (exoPlayer.isPlaying) {
                ticks++
                if (ticks % 4 == 0) {
                    hasRecordedStart = true
                    onSaveProgress(
                        mediaItem.id,
                        currentEpisode?.id,
                        currentEpisode?.seasonNumber,
                        currentEpisode?.episodeNumber,
                        mediaItem.type,
                        currentPosMs,
                        durationMs
                    )
                }
            }
            delay(500L)
        }
    }

    // Auto-hide controls after 5s
    LaunchedEffect(controlsVisible, isPlaying, activeSheet) {
        if (controlsVisible && isPlaying && activeSheet == VodControlSheet.NONE) {
            delay(5000L)
            controlsVisible = false
        }
    }

    // Auto-play next episode countdown
    LaunchedEffect(showNextCountdown) {
        if (showNextCountdown) {
            while (countdownSeconds > 0 && showNextCountdown) {
                delay(1000L)
                countdownSeconds--
            }
            if (showNextCountdown && nextEpisode != null) {
                currentEpisode = nextEpisode
                showNextCountdown = false
            }
        }
    }

    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                            controlsVisible = true
                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                            controlsVisible = true
                            exoPlayer.seekTo((exoPlayer.currentPosition + 10_000L).coerceAtMost(durationMs))
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_MEDIA_REWIND -> {
                            controlsVisible = true
                            exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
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
            .testTag("vod_player_screen")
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

        if (isBuffering) {
            CircularProgressIndicator(
                color = CrimsonPrimary,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Custom Cinema Player Controls Overlay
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
                                ObsidianBg.copy(alpha = 0.8f),
                                ObsidianBg.copy(alpha = 0.25f),
                                ObsidianBg.copy(alpha = 0.9f)
                            )
                        )
                    )
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                // Top Bar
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
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(CharcoalSurface.copy(alpha = 0.7f))
                                .testTag("player_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.closeAction, tint = TextPrimary)
                        }
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (mediaItem.type == MediaType.SERIES) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(strings.autoPlayNext, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Switch(
                                checked = autoPlayNextEpisode,
                                onCheckedChange = onToggleAutoPlayNext,
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = CrimsonPrimary,
                                    checkedThumbColor = TextPrimary
                                )
                            )
                        }
                    }
                }

                // Center Play / Rewind / Forward
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(36.dp)
                ) {
                    IconButton(
                        onClick = {
                            exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
                        },
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(CharcoalSurface.copy(alpha = 0.6f))
                            .testTag("player_rewind_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay10,
                            contentDescription = "-10s",
                            tint = TextPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                        },
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(CrimsonPrimary)
                            .testTag("player_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else strings.playAction,
                            tint = TextPrimary,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            exoPlayer.seekTo((exoPlayer.currentPosition + 10_000L).coerceAtMost(durationMs))
                        },
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(CharcoalSurface.copy(alpha = 0.6f))
                            .testTag("player_forward_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forward10,
                            contentDescription = "+10s",
                            tint = TextPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // Bottom Progress + Track / Quality / Speed / Next Episode Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = formatMillisToTimestamp(currentPosMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                        Slider(
                            value = currentPosMs.toFloat(),
                            onValueChange = { newPos ->
                                currentPosMs = newPos.toLong()
                                exoPlayer.seekTo(currentPosMs)
                            },
                            valueRange = 0f..durationMs.coerceAtLeast(1L).toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = CrimsonPrimary,
                                activeTrackColor = CrimsonPrimary,
                                inactiveTrackColor = SubtleBorder
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatMillisToTimestamp(durationMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlayerOptionPill(
                                icon = Icons.Filled.ClosedCaption,
                                label = "${strings.subtitles}: $selectedSubtitle",
                                onClick = { activeSheet = VodControlSheet.SUBTITLES }
                            )
                            PlayerOptionPill(
                                icon = Icons.Filled.Audiotrack,
                                label = strings.audioTrack,
                                onClick = { activeSheet = VodControlSheet.AUDIO }
                            )
                            PlayerOptionPill(
                                icon = Icons.Filled.HighQuality,
                                label = selectedQuality,
                                onClick = { activeSheet = VodControlSheet.QUALITY }
                            )
                            PlayerOptionPill(
                                icon = Icons.Filled.Speed,
                                label = "${playbackSpeed}x",
                                onClick = { activeSheet = VodControlSheet.SPEED }
                            )
                        }

                        if (nextEpisode != null) {
                            Button(
                                onClick = { currentEpisode = nextEpisode },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CinemaGold,
                                    contentColor = ObsidianBg
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("player_next_episode_button")
                            ) {
                                Text(strings.nextEpisode, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Filled.SkipNext, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }

        // Next Episode Countdown Overlay
        if (showNextCountdown && nextEpisode != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(28.dp),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalElevated.copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, CinemaGold)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${strings.startingNextIn} ${countdownSeconds}s",
                        style = MaterialTheme.typography.labelLarge,
                        color = CinemaGold
                    )
                    Text(
                        text = "S${nextEpisode.seasonNumber}E${nextEpisode.episodeNumber}: ${nextEpisode.title.get(language)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { showNextCountdown = false }) {
                            Text(strings.cancelAutoPlay, color = TextSecondary)
                        }
                        Button(
                            onClick = {
                                currentEpisode = nextEpisode
                                showNextCountdown = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                        ) {
                            Text(strings.playImmediately, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Selection Dialogs for Subtitles, Audio, Quality, Playback Speed
        when (activeSheet) {
            VodControlSheet.SUBTITLES -> {
                val options = listOf(strings.offOption, "English", "Français", "العربية")
                SelectionOptionDialog(
                    title = strings.subtitles,
                    options = options,
                    selected = selectedSubtitle,
                    onSelect = { choice ->
                        selectedSubtitle = choice
                        val disabled = choice == strings.offOption
                        val langCode = when (choice) {
                            "English" -> "en"
                            "Français" -> "fr"
                            "العربية" -> "ar"
                            else -> null
                        }
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                            .buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, disabled)
                            .apply { if (langCode != null) setPreferredTextLanguage(langCode) }
                            .build()
                        activeSheet = VodControlSheet.NONE
                    },
                    onDismiss = { activeSheet = VodControlSheet.NONE }
                )
            }

            VodControlSheet.AUDIO -> {
                val options = listOf("Original (Stereo)", "English 5.1", "Français", "العربية")
                SelectionOptionDialog(
                    title = strings.audioTrack,
                    options = options,
                    selected = selectedAudio,
                    onSelect = { choice ->
                        selectedAudio = choice
                        val langCode = when {
                            choice.startsWith("English") -> "en"
                            choice.startsWith("Français") -> "fr"
                            choice.startsWith("العربية") -> "ar"
                            else -> null
                        }
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                            .buildUpon()
                            .apply { if (langCode != null) setPreferredAudioLanguage(langCode) }
                            .build()
                        activeSheet = VodControlSheet.NONE
                    },
                    onDismiss = { activeSheet = VodControlSheet.NONE }
                )
            }

            VodControlSheet.QUALITY -> {
                val options = listOf(strings.qualityAuto, "1080p HD", "720p HD", "480p SD", "360p")
                SelectionOptionDialog(
                    title = strings.videoQuality,
                    options = options,
                    selected = selectedQuality,
                    onSelect = { choice ->
                        selectedQuality = choice
                        val builder = exoPlayer.trackSelectionParameters.buildUpon()
                        when (choice) {
                            "1080p HD" -> builder.setMaxVideoSize(1920, 1080)
                            "720p HD" -> builder.setMaxVideoSize(1280, 720)
                            "480p SD" -> builder.setMaxVideoSize(854, 480)
                            "360p" -> builder.setMaxVideoSize(640, 360)
                            else -> builder.clearVideoSizeConstraints()
                        }
                        exoPlayer.trackSelectionParameters = builder.build()
                        activeSheet = VodControlSheet.NONE
                    },
                    onDismiss = { activeSheet = VodControlSheet.NONE }
                )
            }

            VodControlSheet.SPEED -> {
                val speeds = listOf("0.5x", "0.75x", "1.0x", "1.25x", "1.5x", "2.0x")
                SelectionOptionDialog(
                    title = strings.playbackSpeed,
                    options = speeds,
                    selected = "${playbackSpeed}x",
                    onSelect = { choice ->
                        val parsed = choice.removeSuffix("x").toFloatOrNull() ?: 1.0f
                        playbackSpeed = parsed
                        exoPlayer.setPlaybackSpeed(parsed)
                        activeSheet = VodControlSheet.NONE
                    },
                    onDismiss = { activeSheet = VodControlSheet.NONE }
                )
            }

            VodControlSheet.NONE -> {}
        }
    }
}

@Composable
fun PlayerOptionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = CharcoalSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = label, tint = TextPrimary, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
        }
    }
}

@Composable
fun SelectionOptionDialog(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalElevated,
        title = { Text(title, color = TextPrimary) },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(option) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = option == selected,
                            onClick = { onSelect(option) },
                            colors = RadioButtonDefaults.colors(selectedColor = CrimsonPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(option, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.closeAction, color = CrimsonPrimary)
            }
        }
    )
}
