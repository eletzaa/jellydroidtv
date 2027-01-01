package de.jellydroid.launcher.phone

import android.accessibilityservice.AccessibilityService
import android.app.Instrumentation
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.tv.TvContract
import android.media.tv.TvInputManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.graphics.drawable.toBitmap
import de.jellydroid.launcher.HomeButtonService
import de.jellydroid.launcher.MainActivity
import de.jellydroid.launcher.data.AppRepository
import de.jellydroid.launcher.data.JellyfinApps
import de.jellydroid.launcher.data.LauncherConfig
import de.jellydroid.launcher.data.SystemActions
import de.jellydroid.launcher.data.ThemeMode
import de.jellydroid.launcher.home.HaPrefs
import de.jellydroid.launcher.home.HaSetupServer
import de.jellydroid.launcher.home.HomeAssistant
import de.jellydroid.launcher.home.ReceiverVolume
import de.jellydroid.launcher.jellyfin.JellyfinClient
import de.jellydroid.launcher.player.PlayerActivity
import de.jellydroid.launcher.player.PlayerController
import de.jellydroid.launcher.sidebar.SideView
import de.jellydroid.launcher.sidebar.SidebarController
import de.jellydroid.launcher.update.Features
import de.jellydroid.launcher.update.Updates
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit

/** Executes the commands of the phone app (docs/PHONE-INTERFACE.md, section 4). */
class PhoneCommands(private val app: Context) {
    private val main = Handler(Looper.getMainLooper())
    private val audio = app.getSystemService(AudioManager::class.java)
    private val power = app.getSystemService(PowerManager::class.java)
    private val service get() = HomeButtonService.instance

    private fun <T> onMain(f: () -> T): T {
        val t = FutureTask(f)
        main.post(t)
        try { return t.get(5, TimeUnit.SECONDS) } catch (e: java.util.concurrent.ExecutionException) { throw e.cause ?: e }
    }

    private fun fail(code: String): Nothing = throw PhoneError(code)
    private fun JSONObject.text(k: String) = optString(k).ifBlank { fail("bad_request") }

    fun handle(m: String, p: JSONObject): JSONObject? {
        when (m) {
            "state" -> return onMain(::state)
            "key" -> key(p.text("k"), p.optBoolean("long"))
            "text" -> text(if (p.has("t")) p.getString("t") else fail("bad_request"), p.optBoolean("done"))
            "vol" -> volume(p)
            "mute" -> onMain {
                val r = ReceiverVolume.current(app)
                val on = if (p.has("on")) p.getBoolean("on") else !(r?.muted ?: audio.isStreamMute(AudioManager.STREAM_MUSIC))
                if (r != null) ReceiverVolume.mute(r, on) else adjust(if (on) AudioManager.ADJUST_MUTE else AudioManager.ADJUST_UNMUTE)
            }
            "power" -> if (p.optBoolean("on", !power.isInteractive)) wake() else onMain {
                if (service?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN) != true) fail("not_possible")
            }
            "play" -> play(p)
            "player" -> onMain { player(p) }
            "take" -> return onMain {
                val c = PlayerController.active ?: fail("not_playing")
                val it = c.item ?: fail("not_playing")
                JSONObject().put("itemId", it.id).put("pos", c.positionMs).put("audio", c.audioIndex).put("sub", c.subIndex).put("playing", c.exo.playWhenReady)
                    .also { c.exit() }
            }
            "apps" -> return apps()
            "appimage" -> return appImage(p.text("pkg"))
            "launch" -> {
                val pm = app.packageManager; val pkg = p.text("pkg")
                val i = pm.getLeanbackLaunchIntentForPackage(pkg) ?: pm.getLaunchIntentForPackage(pkg) ?: fail("not_found")
                wake(); open(i)
            }
            "sources" -> return JSONObject().put("sources", JSONArray(inputs().map { JSONObject().put("id", it.first).put("label", it.second) }))
            "source" -> source(p.text("id"))
            "config" -> return onMain { config(p) }
            "update" -> return update(p.optString("do"))
            "setup" -> return setup(p)
            "accounts" -> return accounts()
            "approve" -> approve(p.text("code"))
            else -> fail("unknown_method")
        }
        return null
    }

    // ---------- State ----------

    /** Only call on the main thread. */
    fun state(): JSONObject {
        val pp = PhonePrefs(app)
        val c = PlayerController.active
        val front = service?.frontPackage
        val o = JSONObject()
            .put("tv", JSONObject().put("id", pp.tvId).put("name", de.jellydroid.launcher.data.TvName.get(app)).put("ver", version(app)).put("api", 1)
                .put("on", power.isInteractive).put("keys", if (Build.VERSION.SDK_INT >= 33 && service != null) "all" else "own"))
            .put("front", if (c != null) "player" else if (front == null || front == app.packageName) "jellydroid" else front)
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val r = ReceiverVolume.current(app)
        o.put("vol", if (r != null) JSONObject().put("level", r.percent).put("mute", r.muted) else if (audio.isVolumeFixed || max <= 0) JSONObject.NULL else JSONObject()
            .put("level", Math.round(audio.getStreamVolume(AudioManager.STREAM_MUSIC) * 100f / max)).put("mute", audio.isStreamMute(AudioManager.STREAM_MUSIC)))
        o.put("player", c?.let(::playerState) ?: JSONObject.NULL)
        o.put("update", Updates.json()).put("todo", Features.open(app).count { it.key != "handyapp" })
        return o
    }

    private fun playerState(c: PlayerController): JSONObject {
        val it = c.item; val s = c.source
        fun tracks(l: List<de.jellydroid.launcher.player.Track>?) = JSONArray(l.orEmpty().map { t -> JSONObject().put("i", t.index).put("label", t.label) })
        return JSONObject()
            .put("itemId", it?.id ?: JSONObject.NULL).put("type", it?.type ?: "").put("title", it?.title ?: "").put("line", it?.line ?: "")
            .put("seriesId", it?.seriesId ?: JSONObject.NULL).put("season", it?.seasonNo ?: -1).put("episode", it?.episodeNo ?: -1)
            .put("pos", c.positionMs).put("dur", c.durationMs).put("playing", c.playing).put("loading", c.loading).put("error", c.error ?: JSONObject.NULL)
            .put("audio", c.audioIndex).put("audios", tracks(s?.audio)).put("sub", c.subIndex).put("subs", tracks(s?.subs))
            .put("quality", c.quality).put("qualities", JSONArray(c.qualities().map { q -> q.label }))
            .put("prev", c.prevEpisode() != null).put("next", c.nextEpisode() != null)
            .put("intro", c.intro?.let { i -> c.positionMs in i.startMs until i.endMs } == true)
    }

    // ---------- Remote control ----------

    private fun key(k: String, long: Boolean) {
        MEDIA[k]?.let { return media(k, it) }
        when (k) {
            "home" -> { wake(); onMain { service?.home("phone app") ?: openLauncher() } }
            "menu" -> { wake(); onMain { service?.toggleSidebar() ?: SidebarController.open(SideView.Main) } }
            "back" -> if (!inject(KeyEvent.KEYCODE_BACK, long) && onMain { service?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK) } != true) fail("not_possible")
            else -> {
                val d = PAD[k] ?: fail("bad_request")
                if (!inject(d.code, long) && !onMain { foreignKey(d, long) }) fail("keys_blocked")
            }
        }
    }

    /** Key to an own window (launcher, player, sidebar). false if another app is in front. */
    private fun inject(code: Int, long: Boolean): Boolean = runCatching {
        val ins = Instrumentation(); val t = SystemClock.uptimeMillis()
        fun send(action: Int, repeat: Int = 0) = ins.sendKeySync(KeyEvent(t, SystemClock.uptimeMillis(), action, code, repeat, 0,
            KeyCharacterMap.VIRTUAL_KEYBOARD, 0, KeyEvent.FLAG_FROM_SYSTEM or (if (repeat > 0) KeyEvent.FLAG_LONG_PRESS else 0), InputDevice.SOURCE_DPAD))
        send(KeyEvent.ACTION_DOWN)
        if (long) { SystemClock.sleep(500); send(KeyEvent.ACTION_DOWN, 1) }
        send(KeyEvent.ACTION_UP)
    }.isSuccess

    /** D-pad in other apps: officially from Android 13 on, before that via the focus of the accessibility service as far as the app cooperates. */
    private fun foreignKey(d: Pad, long: Boolean): Boolean {
        val s = service ?: return false
        if (Build.VERSION.SDK_INT >= 33) return s.performGlobalAction(d.global)
        val node = s.rootInActiveWindow?.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
        if (d.focus == 0) return node.performAction(if (long) AccessibilityNodeInfo.ACTION_LONG_CLICK else AccessibilityNodeInfo.ACTION_CLICK)
        return node.focusSearch(d.focus)?.performAction(AccessibilityNodeInfo.ACTION_FOCUS) == true
    }

    private fun media(k: String, code: Int) = onMain {
        val c = PlayerController.active
        when {
            c == null -> { audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)) }
            else -> player(JSONObject().put("do", if (k == "playpause") "toggle" else k))
        }
    }

    /** Writes into the focused field; without a field the search opens in the launcher. */
    private fun text(t: String, done: Boolean) {
        onMain {
            val node = service?.rootInActiveWindow?.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)?.takeIf { it.isEditable }
            when {
                node != null -> {
                    val a = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, t) }
                    if (!node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, a)) fail("not_possible")
                    if (done && Build.VERSION.SDK_INT >= 30) node.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.id)
                }
                MainActivity.resumed -> (search ?: fail("not_possible"))(t)
                else -> fail("not_possible")
            }
        }
    }

    private fun volume(p: JSONObject) = onMain {
        val d = p.optInt("d")
        when {
            p.has("set") -> {
                val level = p.getInt("set").coerceIn(0, 100)
                ReceiverVolume.current(app)?.let { ReceiverVolume.set(it, level); return@onMain }
                if (audio.isVolumeFixed) fail("not_possible")
                val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(level * max / 100f), AudioManager.FLAG_SHOW_UI)
            }
            d == 0 -> fail("bad_request")
            else -> repeat(kotlin.math.abs(d).coerceAtMost(10)) { adjust(if (d > 0) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER) }
        }
    }

    private fun adjust(how: Int) = audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, how, AudioManager.FLAG_SHOW_UI)

    /** Turn the screen on if the TV is in standby. Some devices only allow that via a window. */
    @Suppress("DEPRECATION")
    private fun wake() {
        if (power.isInteractive) return
        power.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "jellydroid:phone").acquire(5_000)
        if (awake(500)) return
        onMain { runCatching { (service ?: app).startActivity(Intent(app, WakeActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
        if (!awake(4_000)) fail("not_possible")
    }

    private fun awake(ms: Long): Boolean {
        val until = SystemClock.uptimeMillis() + ms
        while (!power.isInteractive && SystemClock.uptimeMillis() < until) SystemClock.sleep(50)
        return power.isInteractive
    }

    // ---------- Playback ----------

    private fun play(p: JSONObject) {
        val id = p.text("itemId")
        if (!ITEM.matches(id)) fail("bad_request")
        if (!jellyfin().isLoggedIn) fail("not_logged_in")
        val opt = PlayerController.Start(
            posMs = if (p.has("pos")) p.getLong("pos").coerceAtLeast(0) else null,
            audio = if (p.has("audio")) p.getInt("audio") else null,
            sub = if (p.has("sub")) p.getInt("sub") else null,
            playing = p.optBoolean("playing", true),
        )
        wake()
        onMain {
            service?.closeOverlays()
            PlayerController.active?.open(id, opt) ?: PlayerActivity.start(app, id, opt)
        }
    }

    private fun player(p: JSONObject) {
        val c = PlayerController.active ?: fail("not_playing")
        val v by lazy { if (p.has("v")) p.getLong("v") else fail("bad_request") }
        when (p.optString("do")) {
            "toggle" -> c.togglePlay()
            "play" -> if (!c.playing) c.togglePlay()
            "pause" -> c.pause()
            "stop" -> c.exit()
            "next" -> if (c.nextEpisode() != null) c.playNext() else fail("not_possible")
            "prev" -> if (c.prevEpisode() != null) c.playPrev() else fail("not_possible")
            "intro" -> if (c.intro != null) c.skipIntro() else fail("not_possible")
            "seek" -> c.seekTo(v)
            "jump" -> c.jump(v)
            "audio" -> if (c.source?.audio?.any { it.index == v.toInt() } == true) c.chooseAudio(v.toInt()) else fail("not_found")
            "sub" -> if (v < 0 || c.source?.subs?.any { it.index == v.toInt() } == true) c.chooseSub(v.toInt().coerceAtLeast(-1)) else fail("not_found")
            "quality" -> if (v.toInt() in c.qualities().indices) c.chooseQuality(v.toInt()) else fail("not_found")
            else -> fail("bad_request")
        }
    }

    // ---------- Apps, sources, settings ----------

    private fun apps(): JSONObject {
        val repo = AppRepository(app)
        val all = repo.loadApps()
        val favs = repo.favorites(all, repo.savedFavorites())
        val a = JSONArray()
        (favs.map { it to true } + all.filter { it !in favs }.map { it to false })
            .forEach { (e, fav) -> a.put(JSONObject().put("pkg", e.packageName).put("label", e.label).put("fav", fav)) }
        return JSONObject().put("apps", a)
    }

    private fun appImage(pkg: String): JSONObject {
        val pm = app.packageManager
        val i = pm.getLeanbackLaunchIntentForPackage(pkg) ?: pm.getLaunchIntentForPackage(pkg) ?: fail("not_found")
        val banner = runCatching { pm.getActivityBanner(i) }.getOrNull() ?: runCatching { pm.getApplicationBanner(pkg) }.getOrNull()
        val bmp = banner?.toBitmap(320, 180) ?: pm.getActivityIcon(i).toBitmap(128, 128)
        val out = ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return JSONObject().put("png", PhoneCrypto.b64(out.toByteArray())).put("banner", banner != null)
    }

    /** HDMI and other inputs of the TV (ID, name). Empty on a streaming stick. */
    private fun inputs(): List<Pair<String, String>> = runCatching {
        app.getSystemService(TvInputManager::class.java)?.tvInputList.orEmpty()
            .filter { it.isPassthroughInput && it.parentId == null && !it.isHidden(app) }
            .map { it.id to (it.loadCustomLabel(app)?.toString()?.ifBlank { null } ?: it.loadLabel(app).toString()) }
    }.getOrDefault(emptyList())

    private fun source(id: String) {
        wake()
        HomeButtonService.suppressWindowUntil = SystemClock.uptimeMillis() + 4_000
        if (id == "menu") return onMain { service?.closeOverlays(); SystemActions(app).openSources() }
        if (inputs().none { it.first == id }) fail("not_found")
        open(Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(id)))
    }

    private fun open(i: Intent) = onMain {
        service?.closeOverlays()
        runCatching { app.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.onFailure { fail("not_possible") }
        Unit
    }

    private fun openLauncher() { app.startActivity(Intent(app, MainActivity::class.java).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }

    private fun config(p: JSONObject): JSONObject {
        val c = LauncherConfig.live ?: LauncherConfig(app)
        val players = JellyfinApps.installed(app)
        // Check everything first, then change
        val theme = p.optString("theme").ifBlank { null }?.let { t -> ThemeMode.entries.firstOrNull { it.name == t } ?: fail("bad_request") }
        val player = p.optString("player").ifBlank { null }?.also { k -> if (players.none { it.pkg == k }) fail("not_found") }
        theme?.let(c::updateTheme)
        player?.let(c::updateJellyfinApp)
        if (p.has("airplay")) c.updateAirplayEnabled(p.getBoolean("airplay"))
        return JSONObject().put("theme", c.theme.name).put("player", c.jellyfinApp).put("airplay", c.airplayEnabled)
            .put("players", JSONArray(players.map { JSONObject().put("id", it.pkg).put("label", it.name) }))
    }

    // ---------- Updates and setup ----------

    /** The source is hard-coded, the phone can only search and start. */
    private fun update(what: String): JSONObject {
        when (what) {
            "", "info" -> Unit
            "check" -> onMain { Updates.check(app) }
            "install" -> { wake(); onMain { Updates.install(app) } }
            else -> fail("bad_request")
        }
        return onMain { Updates.json() }
    }

    private var login: HaSetupServer? = null
    private val loginGone = Runnable { login?.stop(); login = null }

    private fun setup(p: JSONObject): JSONObject {
        when {
            // Home Assistant: the app opens the login page that the TV otherwise shows as a QR code
            p.optString("open") == "homeassistant" && !onMain { HaPrefs(app).configured } -> return onMain {
                loginGone.run()
                val s = HaSetupServer(app) { main.removeCallbacks(loginGone); main.postDelayed(loginGone, 5_000); Features.changed(app, "homeassistant") }
                val url = s.start() ?: fail("failed")
                login = s
                main.removeCallbacks(loginGone); main.postDelayed(loginGone, 10 * 60_000L)
                JSONObject().put("url", url)
            }
            p.has("open") -> { wake(); open(Intent(app, MainActivity::class.java).putExtra(MainActivity.EXTRA_OPEN, MainActivity.OPEN_SETUP)) }
            p.has("key") -> if (!onMain { Features.set(app, p.text("key"), p.text("field"), p.opt("value")) }) fail("bad_request")
        }
        return onMain { HomeAssistant.start(app); JSONObject().put("features", Features.json(app)) }
    }

    // ---------- Accounts ----------

    private fun conf(k: String) = app.getSharedPreferences("config", Context.MODE_PRIVATE).getString(k, "").orEmpty()
    private fun jellyfin() = JellyfinClient(app, conf("jellyfin_url"))

    private fun accounts(): JSONObject {
        val j = jellyfin()
        val s = app.getSharedPreferences("seerr", Context.MODE_PRIVATE)
        val cookie = s.getString("cookie", null); val uid = s.getInt("user_id", -1); val url = conf("seerr_url")
        return JSONObject()
            .put("jellyfin", if (j.isLoggedIn && j.baseUrl.isNotBlank()) JSONObject().put("url", j.baseUrl).put("userId", j.userId) else JSONObject.NULL)
            .put("seerr", if (cookie != null && uid >= 0 && url.isNotBlank()) JSONObject().put("url", url).put("cookie", cookie).put("userId", uid) else JSONObject.NULL)
    }

    private fun approve(code: String) {
        if (!code.matches(Regex("[0-9]{4,10}"))) fail("bad_request")
        val j = jellyfin()
        if (!j.isLoggedIn) fail("not_logged_in")
        val ok = try { j.quickConnectAuthorize(code) } catch (e: JellyfinClient.HttpException) { if (e.code == 404) fail("not_found") else fail("failed") }
        if (!ok) fail("failed")
    }

    private class Pad(val code: Int, val global: Int, val focus: Int)

    companion object {
        /** Open and fill the search in the launcher; set by LauncherApp. */
        var search: ((String) -> Unit)? = null

        fun version(c: Context): String = c.packageManager.getPackageInfo(c.packageName, 0).versionName ?: ""

        private val ITEM = Regex("[0-9a-fA-F-]{32,36}")
        private val PAD = mapOf(
            "up" to Pad(KeyEvent.KEYCODE_DPAD_UP, AccessibilityService.GLOBAL_ACTION_DPAD_UP, View.FOCUS_UP),
            "down" to Pad(KeyEvent.KEYCODE_DPAD_DOWN, AccessibilityService.GLOBAL_ACTION_DPAD_DOWN, View.FOCUS_DOWN),
            "left" to Pad(KeyEvent.KEYCODE_DPAD_LEFT, AccessibilityService.GLOBAL_ACTION_DPAD_LEFT, View.FOCUS_LEFT),
            "right" to Pad(KeyEvent.KEYCODE_DPAD_RIGHT, AccessibilityService.GLOBAL_ACTION_DPAD_RIGHT, View.FOCUS_RIGHT),
            "ok" to Pad(KeyEvent.KEYCODE_DPAD_CENTER, AccessibilityService.GLOBAL_ACTION_DPAD_CENTER, 0),
        )
        private val MEDIA = mapOf(
            "playpause" to KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, "play" to KeyEvent.KEYCODE_MEDIA_PLAY, "pause" to KeyEvent.KEYCODE_MEDIA_PAUSE,
            "stop" to KeyEvent.KEYCODE_MEDIA_STOP, "next" to KeyEvent.KEYCODE_MEDIA_NEXT, "prev" to KeyEvent.KEYCODE_MEDIA_PREVIOUS,
        )
    }
}
