// AirPlay receiver for Jellydroid. Flow (start, callbacks, MAC address) based on android-airplay-server
// by jqssun (GPL-3.0), reduced to screen mirroring and video.
package de.jellydroid.launcher.airplay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.util.Log
import android.view.Surface
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import java.net.NetworkInterface
import java.security.SecureRandom
import kotlin.math.pow

/**
 * Runs in its own process ":airplay" (see manifest). If the native part crashes, the
 * home screen is not affected.
 */
class AirPlayService : Service(), RaopCallbackHandler {

    private val main = Handler(Looper.getMainLooper())
    private val prefs by lazy { getSharedPreferences("airplay", Context.MODE_PRIVATE) }
    private val audioManager by lazy { getSystemService(AUDIO_SERVICE) as AudioManager }

    private var handle = 0L
    private var nsd: NsdServiceManager? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var connections = 0
    private var runningConfig: Triple<Boolean, String, Boolean>? = null

    lateinit var video: VideoRenderer; private set
    private val audio = AudioRenderer()
    /** Playback of AirPlay video, controlled by the iPhone and the remote. */
    private lateinit var cast: VideoCast

    override fun onCreate() {
        super.onCreate()
        instance = this
        video = VideoRenderer(this)
        cast = VideoCast(this, onInfo = { i ->
            if (handle != 0L) NativeBridge.nativeUpdatePlaybackInfo(handle, i.position, i.duration, i.rate, i.ready, i.ended)
        })
        createChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let { i ->
            if (i.hasExtra(AirPlay.EXTRA_NAME)) {
                prefs.edit()
                    .putString("name", i.getStringExtra(AirPlay.EXTRA_NAME) ?: AirPlay.DEFAULT_NAME)
                    .putBoolean("pin", i.getBooleanExtra(AirPlay.EXTRA_PIN, false))
                    .apply()
            }
        }
        val name = prefs.getString("name", null)?.ifBlank { null } ?: AirPlay.DEFAULT_NAME
        val pin = prefs.getBoolean("pin", false)
        promoteToForeground(name)
        val cfg = Triple(true, name, pin)
        if (handle != 0L && cfg != runningConfig) shutdown()
        if (handle == 0L) startServer(name, pin)
        return START_STICKY
    }

    private fun startServer(name: String, requirePin: Boolean) {
        nsd = NsdServiceManager(this).apply { acquireMulticastLock() }

        NativeBridge.nativeSetDefaultStreamValues(
            audioManager.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.toIntOrNull() ?: 0,
            audioManager.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER)?.toIntOrNull() ?: 0,
        )
        val keyFile = filesDir.resolve("airplay.pem").absolutePath
        handle = NativeBridge.nativeInit(this, hwAddr(), name, keyFile, true, requirePin)
        if (handle == 0L) {
            Log.e(TAG, "nativeInit failed")
            shutdown()
            return
        }
        audio.attachEngine(handle)

        val (w, h) = displaySize()
        val h265 = video.selectDecoders(w, h, MAX_FPS, null)
        val (maxW, maxH) = video.maxResolution()
        val sw = w.coerceAtMost(maxW)
        val sh = h.coerceAtMost(maxH)
        NativeBridge.nativeSetH265Enabled(handle, h265)
        // No FFmpeg, no ALAC: iPhone and Mac send AAC instead.
        NativeBridge.nativeSetCodecs(handle, false, true)
        // AirPlay video: apps send the link, the TV plays it itself
        NativeBridge.nativeSetHlsEnabled(handle, true)
        // The iPhone picks the audio track (or the default of the video), otherwise YouTube would often play the AI dub
        NativeBridge.nativeSetLang(handle, "")
        NativeBridge.nativeSetFeature(handle, NativeBridge.FT_MIRROR, true)
        // Photo (1), FairPlay video (2) and slideshow (5) off. Otherwise iPad apps
        // (e.g. ImmoScout) send pictures/content as a separate view instead of mirroring the screen.
        NativeBridge.nativeSetFeature(handle, 1, false)
        NativeBridge.nativeSetFeature(handle, 2, false)
        NativeBridge.nativeSetFeature(handle, 5, false)
        // The audio bit stays set as in the tested original: without it iOS probably ends mirroring after about 60 s.
        // The TV still does not become a music speaker because no _raop._tcp is registered.
        NativeBridge.nativeSetFeature(handle, NativeBridge.FT_AUDIO, true)
        NativeBridge.nativeSetPlist(handle, "maxFPS", MAX_FPS)
        NativeBridge.nativeSetPlist(handle, "overscanned", 0)
        video.setResolution(sw, sh)
        NativeBridge.nativeSetDisplaySize(handle, sw, sh, MAX_FPS)

        val port = NativeBridge.nativeStart(handle, 0)
        if (port < 0) {
            Log.e(TAG, "Server start failed")
            shutdown()
            return
        }
        val airplayTxt = NativeBridge.nativeGetAirplayTxtRecords(handle) ?: emptyMap()
        val serverName = NativeBridge.nativeGetServerName(handle) ?: name
        nsd?.register(listOf(
            MdnsService(serverName, "_airplay._tcp", port, airplayTxt),
        ))
        runningConfig = Triple(true, name, requirePin)
        AirPlayState.running = true
        Log.i(TAG, "AirPlay is running as '$serverName' on port $port (${sw}x$sh, H.265=$h265)")
    }

    private fun shutdown() {
        // If /play is still waiting for playback, this releases the server
        if (handle != 0L) NativeBridge.nativeUpdatePlaybackInfo(handle, 0f, -1f, 0f, false, false)
        cast.stop()
        audio.detachEngine()
        if (handle != 0L) {
            NativeBridge.nativeStop(handle)
            NativeBridge.nativeDestroy(handle)
            handle = 0L
        }
        nsd?.release(); nsd = null
        wakeLock?.let { if (it.isHeld) it.release() }; wakeLock = null
        video.release()
        connections = 0
        runningConfig = null
        main.post { AirPlayState.reset() }
    }

    override fun onDestroy() {
        shutdown()
        instance = null
        super.onDestroy()
    }

    // ---- Surface of the full screen view ----
    fun attachSurface(s: Surface) = video.setSurface(s)
    fun detachSurface(s: Surface) = video.clearSurface(s)

    fun attachCastSurface(s: Surface) = cast.attach(s)
    fun detachCastSurface(s: Surface) = cast.detach(s)
    fun castToggle() { cast.togglePlay() }
    fun castSeek(ms: Long) = cast.seekTo(ms / 1000f)
    fun castStop() { cast.stop(); cast.dismiss() }

    /** End the connection from the TV (Back key in the full screen view). */
    fun disconnect() {
        val cfg = runningConfig ?: return
        shutdown()
        startServer(cfg.second, cfg.third)
    }

    // ---- Callbacks from the native part (foreign threads) ----

    // Must return void: the native side looks up onLog(String)V
    fun onLog(msg: String) { Log.d(TAG, msg) }

    override fun onVideoData(data: ByteArray, ntpTimeNs: Long, isH265: Boolean) =
        video.feedFrame(data, ntpTimeNs, isH265)

    override fun onAudioFormat(ct: Int, spf: Int, usingScreen: Boolean) {
        main.post { AirPlayState.pin = null }
        audio.start()
        audio.setFormat(ct, spf)
    }

    override fun onVideoSize(srcW: Float, srcH: Float, w: Float, h: Float) {
        if (w > 0 && h > 0) {
            video.setResolution(w.toInt(), h.toInt())
            main.post {
                AirPlayState.pin = null
                AirPlayState.aspect = w / h
                AirPlayState.mirroring = true
                openScreen()
            }
        }
    }

    override fun onClientVolume(db: Float) {
        val gain = if (db <= -144f) 0f else 10f.pow(db.coerceIn(-30f, 0f) / 20f)
        audio.setClientGain(gain)
        cast.setGain(gain)
    }

    override fun onClientVolumeQuery(): Float = 0f

    override fun onAudioTeardown() = Unit

    override fun onConnectionInit() {
        connections++
        // Keep awake only during a connection, otherwise it interferes with the TV's standby.
        if (wakeLock == null) wakeLock = (getSystemService(POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "jellydroid:airplay").apply { setReferenceCounted(false); acquire(4 * 60 * 60 * 1000L) }
        main.post { AirPlayState.connected = true }
    }

    override fun onConnectionDestroy() {
        connections = (connections - 1).coerceAtLeast(0)
        if (connections == 0) {
            audio.stop()
            cast.stop()
            wakeLock?.let { if (it.isHeld) it.release() }; wakeLock = null
            main.post { AirPlayState.reset(); AirPlayState.running = handle != 0L }
        }
    }

    override fun onConnectionReset(reason: Int) { Log.w(TAG, "Connection reset, reason $reason") }

    override fun onDisplayPin(pin: String) {
        main.post { AirPlayState.pin = pin; openScreen() }
    }

    override fun onMetadata(data: ByteArray) = Unit
    override fun onCoverArt(data: ByteArray) = Unit
    override fun onProgress(start: Long, curr: Long, end: Long) = Unit
    override fun onDacpId(dacpId: String, activeRemote: String) = Unit

    override fun onMirrorRunning(running: Boolean) {
        if (running) video.startSession() else video.stopSession()
        main.post { AirPlayState.mirroring = running }
    }

    override fun onVideoPlay(location: String, startPositionSeconds: Float) {
        // Origin for logcat, not the address itself
        Log.i(TAG, "AirPlay video starts (${location.substringBefore("://", "?")}) at ${startPositionSeconds.toInt()} s")
        cast.play(location, startPositionSeconds)
        main.post { AirPlayState.pin = null }
        // Wait briefly: the Jellydroid app aborts right away if it hands over the title itself
        main.removeCallbacks(openCast)
        main.postDelayed(openCast, 500)
    }

    override fun onVideoScrub(positionSeconds: Float) { cast.seekTo(positionSeconds) }
    override fun onVideoRate(rate: Float) { cast.setRate(rate) }
    override fun onVideoStop() { cast.stop() }
    override fun onVideoSessionPoll() = Unit

    // ---- Helpers ----

    private fun openScreen() {
        if (AirPlayState.screenVisible) return
        runCatching {
            startActivity(Intent(this, AirPlayActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION))
        }.onFailure { Log.w(TAG, "Could not open the full screen view", it) }
    }

    private val openCast = Runnable {
        if (AirPlayState.cast == null || AirPlayState.castVisible) return@Runnable
        runCatching {
            startActivity(Intent().setClassName(packageName, VIDEO_SCREEN)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION))
        }.onFailure { Log.w(TAG, "Could not open the video view", it) }
    }

    @Suppress("DEPRECATION")
    private fun displaySize(): Pair<Int, Int> {
        val m = android.util.DisplayMetrics()
        (getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(m)
        val w = maxOf(m.widthPixels, m.heightPixels)
        val h = minOf(m.widthPixels, m.heightPixels)
        // More than 1080p gains nothing when mirroring and costs bandwidth.
        return if (h > 1080) 1920 to 1080 else w to h
    }

    private fun hwAddr(): ByteArray {
        runCatching {
            for (iface in NetworkInterface.getNetworkInterfaces()) {
                if (iface.name.startsWith("wlan") || iface.name.startsWith("eth")) {
                    val mac = iface.hardwareAddress
                    if (usable(mac)) return mac!!
                }
            }
        }
        // Android usually gives apps no real MAC: fixed random address per installation.
        prefs.getString("mac", null)?.split(":")?.mapNotNull { it.toIntOrNull(16)?.toByte() }
            ?.toByteArray()?.takeIf { usable(it) }?.let { return it }
        val mac = ByteArray(6).also { SecureRandom().nextBytes(it) }
        mac[0] = ((mac[0].toInt() and 0xF0) or 0x0A).toByte()
        prefs.edit().putString("mac", mac.joinToString(":") { "%02x".format(it) }).apply()
        return mac
    }

    private fun usable(mac: ByteArray?) = mac != null && mac.size == 6 && mac.any { it != 0.toByte() } &&
        !(mac[0] == 0x02.toByte() && mac.drop(1).all { it == 0.toByte() })

    private fun createChannel() {
        val ch = NotificationChannel(CHANNEL, "AirPlay", NotificationManager.IMPORTANCE_MIN)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
    }

    private fun promoteToForeground(name: String) {
        val n: Notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_share)
            .setContentTitle("AirPlay")
            .setContentText(name)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
        val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE else 0
        ServiceCompat.startForeground(this, 41, n, type)
    }

    companion object {
        private const val TAG = "JellydroidAirPlay"
        private const val CHANNEL = "airplay"
        private const val MAX_FPS = 60
        /** Lives in the app module so it can use the player's components. Still runs in the ":airplay" process. */
        private const val VIDEO_SCREEN = "de.jellydroid.launcher.player.AirPlayVideoActivity"

        @Volatile var instance: AirPlayService? = null; private set
    }
}
