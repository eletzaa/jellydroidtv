package de.jellydroid.launcher.player

import android.content.Context
import android.os.Handler
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.ForwardingAudioSink
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import de.jellydroid.launcher.jellyfin.JellyfinClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Qualitätsstufe: null = Original. */
data class Quality(val label: String, val short: String, val bitrate: Long?)

sealed interface Sleep {
    data object Off : Sleep
    data object EndOfMedium : Sleep
    data class At(val atMillis: Long) : Sleep
}

/**
 * Hält ExoPlayer, die Jellyfin-Sitzung und alle Einstellungen des Players.
 * Die Oberfläche liest nur die Compose-Werte und ruft die Funktionen auf.
 */
@OptIn(UnstableApi::class)
class PlayerController(private val context: Context, client: JellyfinClient, private val scope: CoroutineScope, private val onExit: () -> Unit) {
    val api = PlayerApi(client)

    // ---------- Zustand für die Oberfläche ----------
    var item by mutableStateOf<PlayItem?>(null); private set
    var source by mutableStateOf<Source?>(null); private set
    var error by mutableStateOf<String?>(null); private set
    var loading by mutableStateOf(true); private set
    var positionMs by mutableLongStateOf(0L); private set
    var durationMs by mutableLongStateOf(0L); private set
    var playing by mutableStateOf(false); private set
    var episodes by mutableStateOf<List<Episode>>(emptyList()); private set
    var intro by mutableStateOf<Segment?>(null); private set
    var outro by mutableStateOf<Segment?>(null); private set
    /** Untertiteltext, der gerade sichtbar ist (eigene Darstellung der Text-Untertitel). */
    var subText by mutableStateOf<String?>(null); private set
    /** Bild-Untertitel von Exo (PGS bei Direct Play). */
    var exoCues by mutableStateOf<CueGroup?>(null); private set
    var videoAspect by mutableFloatStateOf(16f / 9f); private set

    // Einstellungen
    var quality by mutableIntStateOf(0); private set
    var audioIndex by mutableIntStateOf(-1); private set
    var audioDelayMs by mutableIntStateOf(0); private set
    var channels by mutableIntStateOf(0); private set // 0 Original, 1 = 5.1, 2 = Stereo
    var subIndex by mutableIntStateOf(-1); private set
    var subSize by mutableIntStateOf(1); private set
    var subDelayMs by mutableIntStateOf(0); private set
    var zoom by mutableIntStateOf(ZOOM.indexOf(100)); private set
    var sleep by mutableStateOf<Sleep>(Sleep.Off); private set
    var perf by mutableStateOf(false)

    // Nächste Folge
    var nextShownAt by mutableLongStateOf(0L); private set
    /** Abgelaufene Zeit des Countdowns; zählt nur, solange abgespielt wird. */
    var nextElapsedMs by mutableLongStateOf(0L); private set
    private var lastTickAt = 0L
    private var nextOff = false

    // Leistungsanzeige
    var droppedFrames by mutableIntStateOf(0); private set
    var audioDecoded by mutableStateOf(false); private set

    private var subLines: List<SubLine> = emptyList()
    private var subJob: Job? = null
    private var openJob: Job? = null
    private var lastReport = 0L
    private var started = false

    @Volatile private var audioOffsetUs = 0L

    /** Ton-Verzögerung: die Tonuhr meldet ihre Zeit verschoben, das Bild folgt ihr. */
    private val renderers = object : DefaultRenderersFactory(context) {
        override fun buildAudioSink(context: Context, enableFloatOutput: Boolean, enableAudioTrackPlaybackParams: Boolean): AudioSink? {
            val sink = super.buildAudioSink(context, enableFloatOutput, enableAudioTrackPlaybackParams) ?: return null
            return object : ForwardingAudioSink(sink) {
                override fun getCurrentPositionUs(sourceEnded: Boolean): Long {
                    val p = super.getCurrentPositionUs(sourceEnded)
                    return if (p == AudioSink.CURRENT_POSITION_NOT_SET) p else p - audioOffsetUs
                }
            }
        }
    }.setEnableDecoderFallback(true)

    private val http = DefaultHttpDataSource.Factory()
        .setUserAgent("Jellydroid")
        .setConnectTimeoutMs(10_000).setReadTimeoutMs(20_000)
        .setAllowCrossProtocolRedirects(true)
        .setDefaultRequestProperties(mapOf("Authorization" to client.authHeader(), "X-Emby-Authorization" to client.authHeader()))

    val exo: ExoPlayer = ExoPlayer.Builder(context, renderers)
        .setMediaSourceFactory(DefaultMediaSourceFactory(http))
        .setSeekBackIncrementMs(10_000).setSeekForwardIncrementMs(10_000)
        .build().apply {
            // Text-Untertitel zeichnet der Player selbst
            trackSelectionParameters = trackSelectionParameters.buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build()
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying; reportSoon() }
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_READY) { loading = false; durationMs = duration.takeIf { it > 0 } ?: durationMs; if (!started) onStarted() }
                    if (state == Player.STATE_BUFFERING) loading = true
                    if (state == Player.STATE_ENDED) onEnded()
                }
                override fun onPlayerError(e: PlaybackException) { error = "Wiedergabe fehlgeschlagen (${e.errorCodeName.removePrefix("ERROR_CODE_").lowercase().replace('_', ' ')})"; loading = false }
                override fun onCues(cueGroup: CueGroup) { exoCues = cueGroup }
                override fun onVideoSizeChanged(size: androidx.media3.common.VideoSize) {
                    if (size.width > 0 && size.height > 0) videoAspect = size.width * size.pixelWidthHeightRatio / size.height
                }
                override fun onTracksChanged(tracks: androidx.media3.common.Tracks) = applyTracks()
            })
            addAnalyticsListener(object : AnalyticsListener {
                override fun onDroppedVideoFrames(eventTime: AnalyticsListener.EventTime, count: Int, elapsedMs: Long) { droppedFrames += count }
                override fun onAudioDecoderInitialized(eventTime: AnalyticsListener.EventTime, decoderName: String, initializedTimestampMs: Long, initializationDurationMs: Long) { audioDecoded = true }
            })
        }

    init {
        active = this
        scope.launch { while (isActive) { tick(); delay(100) } }
    }

    // ---------- Laden ----------

    /** Wie ein Titel startet. null = wie üblich (gemerkte Stelle, Standardspuren). */
    data class Start(val posMs: Long? = null, val audio: Int? = null, val sub: Int? = null, val playing: Boolean = true)

    /** Spielt einen Titel; läuft schon einer, wird der vorher bei Jellyfin beendet. */
    fun open(itemId: String, opt: Start = Start()) {
        val old = item; val oldSrc = source; val pos = exo.currentPosition
        if (old != null) exo.stop()
        loading = true; error = null
        openJob?.cancel()
        openJob = scope.launch {
            if (old != null && oldSrc != null && started) { started = false; withContext(Dispatchers.IO) { runCatching { api.stopped(old, oldSrc, pos) } } }
            try {
                val it = withContext(Dispatchers.IO) { api.item(itemId) }
                if (it.seriesId != old?.seriesId) episodes = emptyList()
                val resume = if (it.durationMs > 0 && it.resumeMs > it.durationMs * 0.95) 0L else it.resumeMs
                start(it, opt.posMs?.let { p -> if (it.durationMs > 0) p.coerceAtMost((it.durationMs - 1000).coerceAtLeast(0)) else p } ?: resume, opt)
                it.seriesId?.let { sid -> episodes = runCatching { withContext(Dispatchers.IO) { api.episodes(sid) } }.getOrDefault(episodes) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: "Titel nicht abspielbar"; loading = false
            }
        }
    }

    private suspend fun start(it: PlayItem, posMs: Long, opt: Start) {
        item = it; durationMs = it.durationMs; positionMs = posMs
        intro = null; outro = null; nextShownAt = 0L; nextElapsedMs = 0L; nextOff = false; started = false; droppedFrames = 0; audioDecoded = false
        subLines = emptyList(); subText = null; exoCues = null
        audioIndex = -1; subIndex = -1
        val src = withContext(Dispatchers.IO) { api.playbackInfo(it, DeviceProfile.build(context, maxChannels()), qualities().getOrNull(quality)?.bitrate, opt.audio, null, false) }
        audioIndex = opt.audio?.takeIf { a -> src.audio.any { t -> t.index == a } } ?: src.defaultAudio
        // Standard-Untertitel nur, wenn erzwungen (z. B. fremdsprachige Stellen)
        subIndex = opt.sub?.takeIf { s -> s < 0 || src.subs.any { t -> t.index == s } }?.coerceAtLeast(-1)
            ?: src.subs.firstOrNull { it.index == src.defaultSub && it.isForced }?.index ?: -1
        play(src, posMs, opt.playing)
        // Bild-Untertitel kann nur Jellyfin einbrennen, wenn umgerechnet wird
        if (opt.sub != null && !src.directPlay && currentSub()?.isImageSub == true) reload()
        if (subIndex >= 0) loadSubs()
        scope.launch {
            val (i, o) = withContext(Dispatchers.IO) { api.segments(it.id) }
            intro = i; outro = o
        }
    }

    private fun play(src: Source, posMs: Long, playing: Boolean = true) {
        source = src
        val mi = MediaItem.Builder().setUri(src.url)
        if (!src.directPlay) mi.setMimeType(MimeTypes.APPLICATION_M3U8)
        exo.setMediaItem(mi.build(), posMs)
        exo.prepare()
        exo.playWhenReady = playing
        applyTracks()
    }

    private fun maxChannels(): Int? = when (channels) { 1 -> 6; 2 -> 2; else -> null }

    /** Stellt Ton, Qualität oder Kanäle um: neu bei Jellyfin anfragen, an derselben Stelle weiter. */
    private fun reload() {
        val it = item ?: return
        val old = source ?: return
        val pos = exo.currentPosition
        val burn = currentSub()?.isImageSub == true && quality > 0
        loading = true
        scope.launch {
            try {
                val src = withContext(Dispatchers.IO) {
                    api.playbackInfo(it, DeviceProfile.build(context, maxChannels()), qualities().getOrNull(quality)?.bitrate, audioIndex.takeIf { it >= 0 }, subIndex.takeIf { it >= 0 }, burn)
                }
                if (src.directPlay && old.directPlay && src.url.substringBefore("&PlaySessionId") == old.url.substringBefore("&PlaySessionId")) {
                    source = src.copy(url = old.url, playSessionId = old.playSessionId); applyTracks(); loading = false
                } else {
                    withContext(Dispatchers.IO) { runCatching { api.stopped(it, old, pos) } }
                    started = false
                    play(src, pos, exo.playWhenReady)
                }
            } catch (e: Exception) {
                error = e.message ?: "Umschalten fehlgeschlagen"; loading = false
            }
        }
    }

    /** Wählt in Exo die Ton- und Bild-Untertitelspur passend zu den Jellyfin-Spuren (nur Direct Play). */
    private fun applyTracks() {
        val src = source ?: return
        val b = exo.trackSelectionParameters.buildUpon()
        b.clearOverridesOfType(C.TRACK_TYPE_AUDIO).clearOverridesOfType(C.TRACK_TYPE_TEXT)
        if (src.directPlay) {
            val audioGroups = exo.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
            val k = src.audio.filter { !it.isExternal }.indexOfFirst { it.index == audioIndex }
            audioGroups.getOrNull(k)?.let { b.setOverrideForType(TrackSelectionOverride(it.mediaTrackGroup, 0)) }
        }
        val sub = currentSub()
        val exoSub = src.directPlay && sub != null && sub.isImageSub
        b.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !exoSub)
        if (exoSub) {
            val textGroups = exo.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
            val k = src.subs.filter { !it.isExternal }.indexOfFirst { it.index == subIndex }
            textGroups.getOrNull(k)?.let { b.setOverrideForType(TrackSelectionOverride(it.mediaTrackGroup, 0)) }
        } else exoCues = null
        exo.trackSelectionParameters = b.build()
    }

    private fun currentSub(): Track? = source?.subs?.firstOrNull { it.index == subIndex }

    private fun loadSubs() {
        subJob?.cancel(); subLines = emptyList(); subText = null
        val it = item ?: return; val src = source ?: return; val sub = currentSub() ?: return
        if (sub.isImageSub) return
        subJob = scope.launch {
            subLines = runCatching { withContext(Dispatchers.IO) { Srt.parse(api.subtitleSrt(it.id, src.id, sub.index)) } }.getOrDefault(emptyList())
        }
    }

    // ---------- Einstellungen ----------

    fun qualities(): List<Quality> {
        val s = source
        val h = s?.videoHeight ?: 1080
        val orig = if (s == null) "Original" else listOfNotNull("Original", resLabel(s.videoWidth, s.videoHeight), s.bitrate.takeIf { it > 0 }?.let { mbit(it) }).joinToString(" · ")
        val steps = listOf(Quality("4K · 20 Mbit/s", "4K", 20_000_000), Quality("1080p · 10 Mbit/s", "1080p", 10_000_000), Quality("720p · 4 Mbit/s", "720p", 4_000_000), Quality("480p · 2 Mbit/s", "480p", 2_000_000))
        return listOf(Quality(orig, listOfNotNull("Original", s?.let { resLabel(it.videoWidth, it.videoHeight) }).joinToString(" · "), null)) +
            steps.filter { st -> h >= 1800 || st.short != "4K" }
    }

    fun chooseQuality(i: Int) { if (i != quality) { quality = i; reload() } }
    fun chooseAudio(index: Int) { if (index != audioIndex) { audioIndex = index; reload() } }
    fun chooseChannels(c: Int) { if (c != channels) { channels = c; reload() } }
    fun stepAudioDelay(d: Int) { audioDelayMs = (audioDelayMs + d * 10).coerceIn(-2000, 2000); audioOffsetUs = -audioDelayMs * 1000L }
    fun chooseSub(index: Int) {
        if (index == subIndex) return
        val wasBurned = currentSub()?.isImageSub == true && quality > 0
        subIndex = index
        val burn = currentSub()?.isImageSub == true && quality > 0
        if (burn || wasBurned) reload() else applyTracks()
        loadSubs()
    }
    fun stepSubSize(d: Int) { subSize = (subSize + d).coerceIn(0, 2) }
    fun stepSubDelay(d: Int) { subDelayMs = (subDelayMs + d * 100).coerceIn(-10_000, 10_000) }
    fun stepZoom(d: Int) { zoom = (zoom + d).coerceIn(0, ZOOM.lastIndex) }
    fun chooseSleep(s: Sleep) { sleep = s }

    // ---------- Steuerung ----------

    fun togglePlay() { if (exo.isPlaying) exo.pause() else { if (exo.playbackState == Player.STATE_ENDED) exo.seekTo(0); exo.play() } }
    fun seekTo(ms: Long) {
        exo.seekTo(ms.coerceIn(0, (durationMs - 1000).coerceAtLeast(0)))
        positionMs = exo.currentPosition
        if (nextShownAt > 0 && ms < nextAtMs()) { nextShownAt = 0L; nextElapsedMs = 0L }
        reportSoon()
    }
    fun pause() = exo.pause()
    fun jump(deltaMs: Long) = seekTo(exo.currentPosition + deltaMs)
    fun skipIntro() { intro?.let { seekTo(it.endMs) } }

    fun nextEpisode(): Episode? {
        val it = item ?: return null
        val i = episodes.indexOfFirst { e -> e.id == it.id }
        return if (i >= 0) episodes.getOrNull(i + 1) else null
    }

    fun prevEpisode(): Episode? {
        val it = item ?: return null
        val i = episodes.indexOfFirst { e -> e.id == it.id }
        return if (i > 0) episodes[i - 1] else null
    }

    fun playNext() { nextEpisode()?.let { playEpisode(it.id) } }
    fun playPrev() { prevEpisode()?.let { playEpisode(it.id) } }
    fun dismissNext() { nextOff = true; nextShownAt = 0L; nextElapsedMs = 0L }

    fun playEpisode(id: String) = open(id)

    /** Ab hier erscheint die Karte „Nächste Folge“: Abspann laut Jellyfin, sonst 30 s vor Schluss. */
    private fun nextAtMs(): Long = outro?.startMs?.takeIf { it > 0 } ?: (durationMs - 30_000)

    private fun onEnded() {
        if (sleep == Sleep.EndOfMedium) { sleep = Sleep.Off; exit(); return }
        if (nextEpisode() != null) playNext() else exit()
    }

    private fun onStarted() {
        started = true
        val it = item ?: return; val src = source ?: return
        val pos = exo.currentPosition
        scope.launch(Dispatchers.IO) { runCatching { api.started(it, src, pos, audioIndex.takeIf { a -> a >= 0 }, subIndex.takeIf { s -> s >= 0 }) } }
        lastReport = System.currentTimeMillis()
    }

    private fun reportSoon() { lastReport = 0L }

    private fun tick() {
        if (exo.playbackState == Player.STATE_IDLE) return
        positionMs = exo.currentPosition
        if (exo.duration > 0) durationMs = exo.duration
        // Untertitel
        if (subLines.isNotEmpty()) {
            val t = Srt.at(subLines, positionMs - subDelayMs)
            if (t != subText) subText = t
        } else if (subText != null) subText = null
        // Nächste Folge
        if (nextShownAt == 0L && !nextOff && sleep != Sleep.EndOfMedium && durationMs > 60_000 && positionMs >= nextAtMs() && nextEpisode() != null && playing) {
            nextShownAt = System.currentTimeMillis(); nextElapsedMs = 0L
        }
        val t = System.currentTimeMillis()
        if (nextShownAt > 0 && exo.isPlaying) nextElapsedMs += (t - lastTickAt).coerceIn(0, 500)
        lastTickAt = t
        if (nextShownAt > 0 && nextElapsedMs >= 10_000) { nextShownAt = 0L; nextElapsedMs = 0L; playNext() }
        // Sleeptimer
        (sleep as? Sleep.At)?.let { if (System.currentTimeMillis() >= it.atMillis) { sleep = Sleep.Off; exo.pause(); exit(); return } }
        // Fortschritt alle 10 s
        val now = System.currentTimeMillis()
        if (started && now - lastReport > 10_000) {
            lastReport = now
            val it = item; val src = source
            if (it != null && src != null) {
                val pos = positionMs; val paused = !exo.isPlaying; val a = audioIndex.takeIf { x -> x >= 0 }; val s = subIndex.takeIf { x -> x >= 0 }
                scope.launch(Dispatchers.IO) { runCatching { api.progress(it, src, pos, paused, a, s) } }
            }
        }
    }

    private var exited = false

    /** Beenden: Stand an Jellyfin melden (Weiterschauen), Player freigeben. */
    fun exit() {
        if (exited) return
        exited = true
        if (active === this) active = null
        val it = item; val src = source; val pos = exo.currentPosition
        exo.pause()
        if (it != null && src != null && started) {
            // eigener Scope: die Activity ist gleich weg, die Meldung soll trotzdem ankommen
            CoroutineScope(Dispatchers.IO).launch { runCatching { api.stopped(it, src, pos) } }
        }
        started = false // sonst meldet tick() die Pause noch nach dem Ende
        Handler(context.mainLooper).post { exo.release() }
        onExit()
    }

    fun bufferSec(): Long = ((exo.bufferedPosition - exo.currentPosition) / 1000).coerceAtLeast(0)

    companion object {
        /** Der laufende Player (für die Handy-App). Nur im Hauptthread benutzen. */
        var active: PlayerController? = null; private set
        val ZOOM = listOf(50, 75, 90, 100, 110, 120, 130, 140, 150, 175, 200)
        fun mbit(bps: Long) = String.format(java.util.Locale.GERMANY, "%.1f Mbit/s", bps / 1_000_000.0).replace(",0 ", " ")
        fun resLabel(w: Int, h: Int) = when {
            w >= 3200 || h >= 1800 -> "4K"; w >= 1800 || h >= 1000 -> "1080p"; w >= 1200 || h >= 700 -> "720p"; w > 0 -> "${h}p"; else -> null
        }
    }
}
