// Nach AirPlayVideoPlayer aus android-airplay-server von jqssun und dessen Fork von elfensky (beide GPL-3.0),
// für Jellydroid gekürzt und angepasst.
package de.jellydroid.launcher.airplay

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Surface
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient

/** Meldung an den Sender. duration = -1 heißt „Wiedergabe beendet“, 0 heißt unbekannt oder live. */
internal class CastInfo(val position: Float, val duration: Float, val rate: Float, val ready: Boolean, val ended: Boolean = false)

/**
 * AirPlay-Video: Das iPhone schickt nur die Adresse, der Fernseher lädt und spielt selbst (Fotos, Safari, YouTube).
 * ExoPlayer läuft auf dem Hauptthread. Die Oberfläche liest [AirPlayState.cast], der Sender bekommt [onInfo].
 */
@OptIn(UnstableApi::class)
internal class VideoCast(private val context: Context, private val onInfo: (CastInfo) -> Unit) {

    private val main = Handler(Looper.getMainLooper())
    private var player: ExoPlayer? = null
    private var surface: Surface? = null
    private var gain = 1f
    private var triedH264 = false

    // Gilt, bis der Sprung ausgeführt ist: ein pausiertes iPhone fragt die neue Stelle nur einmal ab
    @Volatile private var pendingSeek = -1f

    private val https by lazy {
        OkHttpClient.Builder()
            // CLEARTEXT: eine https-Playlist darf http-Abschnitte enthalten
            .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS, ConnectionSpec.CLEARTEXT))
            .build()
    }

    private val tick = object : Runnable {
        override fun run() { report(); main.postDelayed(this, 250) }
    }

    private val listener = object : Player.Listener {
        override fun onPlayerError(error: PlaybackException) {
            val p = player ?: return
            val item = p.currentMediaItem
            // ExoPlayer erkennt HLS nur an der Endung .m3u8, manche Seiten schicken die Adresse ohne
            if (error.errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED && item?.localConfiguration?.mimeType == null && item != null) {
                p.setMediaItem(item.buildUpon().setMimeType(MimeTypes.APPLICATION_M3U8).build(), p.currentPosition.coerceAtLeast(0))
                p.prepare()
                return
            }
            // Nur Fehlercode und Status, nie die Adresse: sie kann Zugangsschlüssel enthalten
            val status = generateSequence<Throwable>(error) { it.cause }.take(8)
                .filterIsInstance<HttpDataSource.InvalidResponseCodeException>().firstOrNull()?.responseCode
            Log.w(TAG, "AirPlay-Video: ${error.errorCodeName}" + (status?.let { ", HTTP $it" } ?: ""))
            // Decoder kommt mit HEVC nicht zurecht: einmal mit H.264 versuchen, falls der Stream es anbietet
            if (!triedH264 && error.errorCode in 4000..4999) {
                triedH264 = true
                p.trackSelectionParameters = p.trackSelectionParameters.buildUpon().setPreferredVideoMimeTypes(MimeTypes.VIDEO_H264).build()
                p.prepare()
                return
            }
            fail()
        }

        // Am Ende stehen bleiben: der Sender erfährt es über „ended“ und beendet selbst oder startet das nächste Video
        override fun onPlaybackStateChanged(state: Int) = report()
        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) = report()
        override fun onTimelineChanged(timeline: Timeline, reason: Int) = report()
        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            AirPlayState.cast?.title = mediaMetadata.title?.toString().orEmpty()
        }
        override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.height > 0) AirPlayState.cast?.aspect = videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height
        }
    }

    // Wie oft /play kam und welches davon gerade spielt
    private var requested = 0
    private var current = 0

    /** Meldungen eines überholten Players verfallen: sonst hält das iPhone das nächste Video für beendet. */
    @Synchronized private fun send(info: CastInfo) { if (requested == current) onInfo(info) }

    /** Kommt vom Server-Thread. */
    fun play(location: String, startSeconds: Float) {
        val n = synchronized(this) {
            onInfo(CastInfo(startSeconds, 0f, 0f, ready = false))
            ++requested
        }
        main.post { start(location, startSeconds, n) }
    }

    private fun start(location: String, startSeconds: Float, n: Int) {
        release()
        synchronized(this) { current = n }
        triedH264 = false
        AirPlayState.cast = CastState()
        val p = ExoPlayer.Builder(context, DefaultRenderersFactory(context).setEnableDecoderFallback(true))
            .setMediaSourceFactory(sources(location))
            .build()
        p.addListener(listener)
        // Mit Audiofokus: andere Player am Fernseher halten an
        p.setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true)
        surface?.let { p.setVideoSurface(it) }
        p.volume = gain
        player = p
        p.setMediaItem(MediaItem.fromUri(location), (startSeconds.coerceAtLeast(0f) * 1000).toLong())
        p.playWhenReady = true
        p.prepare()
        main.postDelayed(tick, 250)
    }

    /** Öffentliche Adressen (https) über OkHttp mit HTTP/2, alles aus dem Heimnetz direkt. */
    private fun sources(location: String): DefaultMediaSourceFactory {
        val http = if (Uri.parse(location).scheme.equals("https", ignoreCase = true)) OkHttpDataSource.Factory(https).setUserAgent(SAFARI)
        else DefaultHttpDataSource.Factory().setAllowCrossProtocolRedirects(true)
        return DefaultMediaSourceFactory(DefaultDataSource.Factory(context, http))
    }

    fun seekTo(seconds: Float) {
        pendingSeek = seconds
        main.post {
            player?.seekTo((seconds * 1000).toLong())
            if (pendingSeek == seconds) pendingSeek = -1f
            report()
        }
    }

    fun setRate(rate: Float) = main.post {
        val p = player ?: return@post
        if (rate > 0f) p.playbackParameters = PlaybackParameters(rate.coerceIn(0.1f, 8f))
        p.playWhenReady = rate > 0f
    }

    fun setGain(value: Float) = main.post { gain = value; player?.volume = value }

    fun togglePlay() = main.post {
        val p = player ?: return@post
        if (p.playbackState == Player.STATE_ENDED) { p.seekTo(0); p.playWhenReady = true } else p.playWhenReady = !p.playWhenReady
    }

    fun attach(s: Surface) = main.post { surface = s; player?.setVideoSurface(s) }

    fun detach(s: Surface) {
        // Sofort, solange die Fläche noch gültig ist (kommt vom Hauptthread)
        if (surface !== s) return
        surface = null
        player?.setVideoSurface(null)
    }

    /** Meldung nach einem Fehler schließen. */
    fun dismiss() { if (player == null) AirPlayState.cast = null }

    /** Beenden und dem Sender melden, dass Schluss ist. */
    fun stop() = main.post {
        // Nach einem Fehler bleibt die Meldung stehen, bis die Ansicht sie schließt
        if (player == null) return@post
        release()
        send(CastInfo(0f, -1f, 0f, ready = false))
        AirPlayState.cast = null
    }

    /** Fehler: Meldung stehen lassen, bis jemand zurückgeht. Der Sender bekommt das Ende gemeldet. */
    private fun fail() {
        release()
        send(CastInfo(0f, -1f, 0f, ready = false))
        AirPlayState.cast?.failed = true
    }

    private fun release() {
        main.removeCallbacks(tick)
        pendingSeek = -1f
        player?.let { it.removeListener(listener); it.release() }
        player = null
    }

    private fun report() {
        val p = player ?: return
        val dur = p.duration
        val pos = pendingSeek.takeIf { it >= 0f } ?: (p.currentPosition.coerceAtLeast(0) / 1000f)
        val live = p.isCurrentMediaItemLive
        val state = p.playbackState
        // Bereit heißt: die Länge steht fest. So lange wartet das iPhone mit seiner Zeitleiste.
        val ready = if (live) state == Player.STATE_READY else dur != C.TIME_UNSET
        // Nachladen ist keine Pause: bei Tempo 0 würde das iPhone selbst pausieren
        val running = p.playWhenReady && (state == Player.STATE_READY || state == Player.STATE_BUFFERING && ready)
        send(CastInfo(pos, if (dur == C.TIME_UNSET) 0f else dur / 1000f, if (running) p.playbackParameters.speed else 0f, ready, state == Player.STATE_ENDED))
        AirPlayState.cast?.let {
            it.positionMs = (pos * 1000).toLong()
            it.durationMs = if (dur == C.TIME_UNSET || live) 0 else dur
            it.playing = p.playWhenReady && state != Player.STATE_ENDED
            it.loading = state == Player.STATE_BUFFERING || state == Player.STATE_IDLE
        }
    }

    private companion object {
        const val TAG = "JellydroidAirPlay"
        // Manche Videoserver liefern nur an Browser aus; der Link kommt ohnehin aus Safari
        const val SAFARI = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1"
    }
}
