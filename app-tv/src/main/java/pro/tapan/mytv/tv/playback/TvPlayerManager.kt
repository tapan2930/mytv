package pro.tapan.mytv.tv.playback

import android.content.Context
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import pro.tapan.mytv.core.model.PlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AudioTrackInfo(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String?,
    val isSelected: Boolean
)

data class SubtitleTrackInfo(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String?,
    val isSelected: Boolean
)

data class MediaFormatInfo(
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val frameRate: Float = 0f,
    val videoCodec: String? = null,
    val audioChannels: Int = 0,
    val audioCodec: String? = null,
    val audioSampleRate: Int = 0
) {
    val audioChannelLabel: String?
        get() = when (audioChannels) {
            1 -> "1.0"
            2 -> "2.0"
            6 -> "5.1"
            8 -> "7.1"
            in 3..16 -> "${audioChannels}ch"
            else -> null
        }

    val audioBadgeText: String?
        get() = listOfNotNull(audioCodec, audioChannelLabel)
            .joinToString(" ")
            .takeIf { it.isNotBlank() }
}

@OptIn(UnstableApi::class)
class TvPlayerManager(private val context: Context) {

    private var _exoPlayer: ExoPlayer? = null
    val exoPlayer: ExoPlayer
        get() {
            if (_exoPlayer == null) {
                initPlayer()
            }
            return _exoPlayer!!
        }

    private val scope = CoroutineScope(Dispatchers.Main)
    private var progressPollJob: Job? = null

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _audioTracks = MutableStateFlow<List<AudioTrackInfo>>(emptyList())
    val audioTracks: StateFlow<List<AudioTrackInfo>> = _audioTracks.asStateFlow()

    private val _subtitleTracks = MutableStateFlow<List<SubtitleTrackInfo>>(emptyList())
    val subtitleTracks: StateFlow<List<SubtitleTrackInfo>> = _subtitleTracks.asStateFlow()

    private val _mediaFormatInfo = MutableStateFlow(MediaFormatInfo())
    val mediaFormatInfo: StateFlow<MediaFormatInfo> = _mediaFormatInfo.asStateFlow()

    private val _playbackError = MutableStateFlow<String?>(null)
    val playbackError: StateFlow<String?> = _playbackError.asStateFlow()

    private var currentTitle: String = ""
    private var currentMediaId: String? = null
    private var lastStartPositionMs: Long = 0L
    var currentStreamUrl: String = ""
        private set
    var currentMimeType: String = "video/mp4"
        private set

    var onProgressCallback: ((id: String, title: String, url: String, pos: Long, dur: Long, mime: String) -> Unit)? = null
    var onPlaybackError: ((errorMsg: String) -> Unit)? = null

    private fun initPlayer() {
        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)
        val player = ExoPlayer.Builder(context, renderersFactory).build()
        // Subtitles off by default
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .build()
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updateState()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                updateState()
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e("TvPlayerManager", "ExoPlayer playback error: ${error.message} (code ${error.errorCode})", error)
                val friendlyMsg = when (error.errorCode) {
                    PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
                    PlaybackException.ERROR_CODE_DECODING_FAILED,
                    PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
                    PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES -> {
                        "This TV's built-in video decoder doesn't support this format/resolution (${error.errorCodeName}). Try opening in VLC."
                    }
                    else -> error.localizedMessage ?: "Playback error: ${error.errorCodeName}"
                }
                _playbackError.value = friendlyMsg
                onPlaybackError?.invoke(friendlyMsg)
                updateState()
            }

            override fun onTracksChanged(tracks: Tracks) {
                updateAudioTracks(tracks)
                updateSubtitleTracks(tracks)
                updateMediaFormatInfo(tracks)
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    _mediaFormatInfo.value = _mediaFormatInfo.value.copy(
                        videoWidth = videoSize.width,
                        videoHeight = videoSize.height
                    )
                }
            }
        })
        _exoPlayer = player
        startProgressPolling()
    }

    private fun updateAudioTracks(tracks: Tracks) {
        val list = mutableListOf<AudioTrackInfo>()
        var audioGroupIdx = 0
        for (group in tracks.groups) {
            if (group.type == C.TRACK_TYPE_AUDIO) {
                for (i in 0 until group.length) {
                    val format = group.getTrackFormat(i)
                    val lang = format.language?.uppercase()
                    val label = format.label ?: if (!lang.isNullOrBlank()) "Audio ($lang)" else "Audio Track ${list.size + 1}"
                    list.add(
                        AudioTrackInfo(
                            groupIndex = audioGroupIdx,
                            trackIndex = i,
                            label = label,
                            language = lang,
                            isSelected = group.isTrackSelected(i)
                        )
                    )
                }
                audioGroupIdx++
            }
        }
        _audioTracks.value = list
    }

    fun selectAudioTrack(track: AudioTrackInfo) {
        val audioGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
        if (track.groupIndex in audioGroups.indices) {
            val targetGroup = audioGroups[track.groupIndex]
            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                .buildUpon()
                .setOverrideForType(
                    TrackSelectionOverride(
                        targetGroup.mediaTrackGroup,
                        track.trackIndex
                    )
                )
                .build()
            updateAudioTracks(exoPlayer.currentTracks)
        }
    }

    fun cycleNextAudioTrack() {
        val tracks = _audioTracks.value
        if (tracks.size <= 1) return
        val currentIdx = tracks.indexOfFirst { it.isSelected }.let { if (it >= 0) it else 0 }
        val nextIdx = (currentIdx + 1) % tracks.size
        selectAudioTrack(tracks[nextIdx])
    }

    private fun updateSubtitleTracks(tracks: Tracks) {
        val list = mutableListOf<SubtitleTrackInfo>()
        val isTextDisabled = exoPlayer.trackSelectionParameters.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT)
        var textGroupIdx = 0
        for (group in tracks.groups) {
            if (group.type == C.TRACK_TYPE_TEXT) {
                for (i in 0 until group.length) {
                    val format = group.getTrackFormat(i)
                    val lang = format.language?.uppercase()
                    val label = format.label ?: if (!lang.isNullOrBlank()) "Subtitle ($lang)" else "Subtitle Track ${list.size + 1}"
                    list.add(
                        SubtitleTrackInfo(
                            groupIndex = textGroupIdx,
                            trackIndex = i,
                            label = label,
                            language = lang,
                            isSelected = !isTextDisabled && group.isTrackSelected(i)
                        )
                    )
                }
                textGroupIdx++
            }
        }
        _subtitleTracks.value = list
    }

    fun selectSubtitleTrack(track: SubtitleTrackInfo) {
        val textGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
        if (track.groupIndex in textGroups.indices) {
            val targetGroup = textGroups[track.groupIndex]
            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .setOverrideForType(
                    TrackSelectionOverride(
                        targetGroup.mediaTrackGroup,
                        track.trackIndex
                    )
                )
                .build()
            updateSubtitleTracks(exoPlayer.currentTracks)
        }
    }

    fun disableSubtitles() {
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .build()
        updateSubtitleTracks(exoPlayer.currentTracks)
    }

    private fun updateMediaFormatInfo(tracks: Tracks) {
        var selectedVideoWidth = _mediaFormatInfo.value.videoWidth
        var selectedVideoHeight = _mediaFormatInfo.value.videoHeight
        var selectedFps = 0f
        var selectedVideoCodec: String? = null
        var selectedChannels = 0
        var selectedAudioCodec: String? = null
        var selectedSampleRate = 0

        for (group in tracks.groups) {
            if (group.type == C.TRACK_TYPE_VIDEO && group.length > 0) {
                val idx = (0 until group.length).firstOrNull { group.isTrackSelected(it) } ?: 0
                val fmt = group.getTrackFormat(idx)
                if (fmt.width > 0) selectedVideoWidth = fmt.width
                if (fmt.height > 0) selectedVideoHeight = fmt.height
                if (fmt.frameRate > 0f) selectedFps = fmt.frameRate
                selectedVideoCodec = mapVideoCodec(fmt.sampleMimeType, fmt.codecs)
            } else if (group.type == C.TRACK_TYPE_AUDIO && group.length > 0) {
                val idx = (0 until group.length).firstOrNull { group.isTrackSelected(it) } ?: continue
                val fmt = group.getTrackFormat(idx)
                if (fmt.channelCount > 0) selectedChannels = fmt.channelCount
                if (fmt.sampleRate > 0) selectedSampleRate = fmt.sampleRate
                selectedAudioCodec = mapAudioCodec(fmt.sampleMimeType, fmt.codecs)
            }
        }

        _mediaFormatInfo.value = MediaFormatInfo(
            videoWidth = selectedVideoWidth,
            videoHeight = selectedVideoHeight,
            frameRate = selectedFps,
            videoCodec = selectedVideoCodec,
            audioChannels = selectedChannels,
            audioCodec = selectedAudioCodec,
            audioSampleRate = selectedSampleRate
        )
    }

    private fun mapVideoCodec(mime: String?, codecs: String?): String? {
        val m = mime?.lowercase().orEmpty()
        val c = codecs?.lowercase().orEmpty()
        return when {
            m.contains("hevc") || m.contains("h265") || c.startsWith("hev") || c.startsWith("hvc") -> "HEVC"
            m.contains("avc") || m.contains("h264") || c.startsWith("avc") -> "H.264"
            m.contains("vp9") || c.startsWith("vp09") -> "VP9"
            m.contains("av01") || c.startsWith("av01") -> "AV1"
            m.contains("mp4v") -> "MPEG-4"
            else -> null
        }
    }

    private fun mapAudioCodec(mime: String?, codecs: String?): String? {
        val m = mime?.lowercase().orEmpty()
        val c = codecs?.lowercase().orEmpty()
        return when {
            m.contains("eac3-joc") || c.contains("ec+3") -> "ATMOS"
            m.contains("eac3") -> "EAC3"
            m.contains("ac3") -> "AC3"
            m.contains("dts") -> "DTS"
            m.contains("mp4a") || m.contains("aac") -> "AAC"
            m.contains("opus") -> "OPUS"
            m.contains("vorbis") -> "VORBIS"
            m.contains("flac") -> "FLAC"
            m.contains("mpeg") -> "MP3"
            m.contains("raw") -> "PCM"
            else -> null
        }
    }

    private fun startProgressPolling() {
        progressPollJob?.cancel()
        progressPollJob = scope.launch {
            while (isActive) {
                if (exoPlayer.isPlaying) {
                    updateState()
                }
                delay(1000)
            }
        }
    }

    fun playMediaStream(streamUrl: String, title: String, id: String, mimeType: String = "video/mp4", startPositionMs: Long = 0) {
        currentTitle = title
        currentMediaId = id
        currentStreamUrl = streamUrl
        currentMimeType = mimeType
        lastStartPositionMs = startPositionMs
        _mediaFormatInfo.value = MediaFormatInfo()
        _playbackError.value = null

        // Tear down any previous/errored decoder session cleanly before preparing a new stream
        if (exoPlayer.playbackState != Player.STATE_IDLE || exoPlayer.playerError != null) {
            exoPlayer.stop()
        }

        val mediaItem = MediaItem.fromUri(streamUrl)
        exoPlayer.setMediaItem(mediaItem, startPositionMs)
        // Subtitles off by default on new playback
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .build()
        exoPlayer.playWhenReady = true
        exoPlayer.prepare()
        exoPlayer.play()
        updateState()
    }

    fun retryCurrentStream() {
        val id = currentMediaId ?: return
        if (currentStreamUrl.isBlank()) return
        val resumePos = exoPlayer.currentPosition.takeIf { it > 0L } ?: lastStartPositionMs
        playMediaStream(currentStreamUrl, currentTitle, id, currentMimeType, resumePos)
    }

    fun play() {
        exoPlayer.play()
        updateState()
    }

    fun pause() {
        _exoPlayer?.pause()
        updateState()
    }

    fun togglePlayPause() {
        val player = _exoPlayer ?: return
        if (player.isPlaying) {
            pause()
        } else {
            play()
        }
    }

    fun seekTo(positionMs: Long) {
        _exoPlayer?.seekTo(positionMs)
        updateState()
    }

    fun seekBy(deltaMs: Long) {
        val player = _exoPlayer ?: return
        val newPos = (player.currentPosition + deltaMs).coerceAtLeast(0)
        player.seekTo(newPos)
        updateState()
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.25f, 4.0f)
        exoPlayer.setPlaybackSpeed(clamped)
    }

    fun setVolume(volume: Float) {
        _exoPlayer?.let { player ->
            player.volume = volume.coerceIn(0f, 1f)
            updateState()
        }
    }

    fun stop() {
        _exoPlayer?.let { player ->
            player.stop()
            player.clearMediaItems()
        }
        _mediaFormatInfo.value = MediaFormatInfo()
        _playbackError.value = null
        updateState()
    }

    private fun updateState() {
        val player = _exoPlayer ?: return
        val isEnded = player.playbackState == Player.STATE_ENDED
        val pos = player.currentPosition
        val dur = if (player.duration > 0) player.duration else 0

        _playbackState.value = PlaybackState(
            isPlaying = player.isPlaying,
            positionMs = pos,
            durationMs = dur,
            currentMediaId = currentMediaId,
            title = currentTitle,
            volume = player.volume,
            isEnded = isEnded
        )

        val id = currentMediaId
        if (player.isPlaying && id != null && currentStreamUrl.isNotBlank()) {
            onProgressCallback?.invoke(id, currentTitle, currentStreamUrl, pos, dur, currentMimeType)
        }
    }

    fun release() {
        progressPollJob?.cancel()
        _exoPlayer?.release()
        _exoPlayer = null
    }
}
