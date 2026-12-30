package de.jellydroid.launcher.update

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import de.jellydroid.launcher.HomeButtonService
import de.jellydroid.launcher.home.HaPrefs
import de.jellydroid.launcher.phone.PhoneCommands
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.security.MessageDigest

/** Neue Version im Repo: Name, Datei und die Funktionen, die gegenüber der installierten dazukommen. */
class Release(val version: String, val url: String, val sha: String, val size: Long, val news: List<News>)

/** Zeile aus installer/daten/funktionen.tsv. [page] = Installer-Seite, "-" = braucht keine Einrichtung. */
class News(val key: String, val since: String, val name: String, val page: String)

/** Lesen und Vergleichen, ohne Android (Test: UpdatesTest). */
object Releases {
    private val APK = Regex("""Jellydroid-V(\d+(?:\.\d+)+)\.apk""")

    /** Zahl für Zahl: 1.9 < 1.10. */
    fun compare(a: String, b: String): Int {
        val x = a.split('.').map { it.toIntOrNull() ?: 0 }; val y = b.split('.').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(x.size, y.size)) (x.getOrElse(i) { 0 }).compareTo(y.getOrElse(i) { 0 }).let { if (it != 0) return it }
        return 0
    }

    /** Höchste APK aus der Ordnerliste von GitHub, null = nichts Neueres als [installed]. */
    fun newest(listing: JSONArray, installed: String): Release? = (0 until listing.length()).map { listing.getJSONObject(it) }
        .mapNotNull { o -> APK.matchEntire(o.optString("name"))?.let { it.groupValues[1] to o } }
        .maxWithOrNull { a, b -> compare(a.first, b.first) }
        ?.takeIf { compare(it.first, installed) > 0 }
        ?.let { (v, o) -> Release(v, o.getString("download_url"), o.getString("sha"), o.getLong("size"), emptyList()) }

    fun news(tsv: String, installed: String, version: String): List<News> = tsv.lines()
        .filter { it.isNotBlank() && !it.startsWith("#") }.map { it.split('\t') }.filter { it.size >= 4 }
        .map { News(it[0].trim(), it[1].trim(), it[2].trim(), it[3].trim()) }
        .filter { compare(it.since, installed) > 0 && compare(it.since, version) <= 0 }

    /** Prüfsumme wie bei Git: SHA-1 über "blob <Größe>\0" und den Inhalt. */
    fun gitSha(f: File): String {
        val d = MessageDigest.getInstance("SHA-1").apply { update("blob ${f.length()}\u0000".toByteArray()) }
        f.inputStream().use { i -> val b = ByteArray(1 shl 16); while (true) { val n = i.read(b); if (n < 0) break; d.update(b, 0, n) } }
        return d.digest().joinToString("") { "%02x".format(it) }
    }
}

enum class Phase { IDLE, CHECKING, LOADING, CONFIRM, INSTALLING }

/**
 * Updates des Launchers aus dem öffentlichen Repo (launcher/ausgabe).
 * Gesucht wird einmal je Start des Launchers, sonst nur auf Knopfdruck (Konfiguration oder Jellydroid App).
 * Installiert Android nur, wenn die neue APK mit demselben Schlüssel signiert ist.
 */
object Updates {
    private const val TAG = "JellydroidUpdate"
    private const val API = "https://api.github.com/repos/eletzaa/jellydroidtv/contents"
    /** Nach dem Hochfahren steht das WLAN oft noch nicht: ein paar Versuche, dann ist bis zum nächsten Start Ruhe. */
    private val START_TRIES = longArrayOf(4_000, 10_000, 20_000, 40_000)

    private val main = Handler(Looper.getMainLooper())
    private var started = false
    @Volatile private var worker: Thread? = null
    @Volatile private var session = -1

    // Zustand für die Oberfläche (nur im Hauptthread geändert)
    var release by mutableStateOf<Release?>(null); private set
    var phase by mutableStateOf(Phase.IDLE); private set
    var percent by mutableStateOf(0); private set
    var error by mutableStateOf<String?>(null); private set
    /** Zuletzt erfolgreich gesucht, nichts Neues gefunden. */
    var upToDate by mutableStateOf(false); private set
    /** Beim Start gefunden und noch nicht gefragt. */
    var ask by mutableStateOf(false); private set

    private fun prefs(c: Context): SharedPreferences = c.getSharedPreferences("update", Context.MODE_PRIVATE)

    /** Aus MainActivity.onCreate: einmal je Prozess. */
    fun onLauncherStart(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        run(Phase.IDLE) {
            var found: Release? = null
            for ((i, wait) in START_TRIES.withIndex()) {
                Thread.sleep(wait)
                try { found = fetch(app); break } catch (e: IOException) {
                    // Inzwischen hat jemand auf „Suchen“ oder „Aktualisieren“ gedrückt
                    if (worker !== Thread.currentThread()) return@run
                    Log.i(TAG, "Suche beim Start: ${e.message}"); if (i == START_TRIES.lastIndex) return@run
                }
            }
            main.post { found(found); ask = found != null && prefs(app).getString("asked", "") != found.version }
        }
    }

    fun asked(context: Context) { ask = false; release?.let { prefs(context).edit().putString("asked", it.version).apply() } }

    /** Suche auf Knopfdruck. */
    fun check(context: Context) {
        val app = context.applicationContext
        if (phase != Phase.IDLE) return
        run(Phase.CHECKING) { val r = fetch(app); main.post { found(r); phase = Phase.IDLE } }
    }

    private fun found(r: Release?) { release = r; upToDate = r == null; error = null }

    /** Laden und installieren. */
    fun install(context: Context) {
        val app = context.applicationContext
        if (phase == Phase.LOADING || phase == Phase.CHECKING || phase == Phase.INSTALLING) return
        if (!app.packageManager.canRequestPackageInstalls()) {
            error = "Erlaube Jellydroid am Fernseher unter „Unbekannte Apps“ die Installation und starte das Update noch einmal"
            open(app, Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + app.packageName)))
            return
        }
        percent = 0
        run(Phase.LOADING) {
            val r = fetch(app) // frisch, seit dem Start kann eine neuere Version dazugekommen sein
            main.post { found(r); if (r == null) phase = Phase.IDLE }
            if (r == null) return@run
            val apk = download(app, r)
            val info = app.packageManager.getPackageArchiveInfo(apk.path, 0)
            val own = app.packageManager.getPackageInfo(app.packageName, 0)
            if (info?.packageName != app.packageName || info.longVersionCode <= own.longVersionCode) { apk.delete(); throw IOException("Falsche Datei") }
            // Nach dem Neustart weiß der Launcher daran, dass er sich selbst aktualisiert hat
            prefs(app).edit().putString("asked", r.version).putString("pending", r.version)
                .putString("pending_keys", r.news.filter { it.page == "-" }.joinToString(" ") { it.key }).commit()
            commit(app, apk)
        }
    }

    private fun run(start: Phase, work: () -> Unit) {
        if (start != Phase.IDLE) { phase = start; error = null; upToDate = false }
        // Eine Suche beim Start wartet vielleicht noch aufs Netz, der Knopfdruck geht vor
        worker?.interrupt()
        worker = Thread {
            val me = Thread.currentThread()
            try { work() } catch (_: InterruptedException) { } catch (e: Exception) {
                Log.w(TAG, "Update", e)
                if (start != Phase.IDLE) main.post { if (worker === me) { phase = Phase.IDLE; error = if (e is IOException && e.message == "Falsche Datei") "Die Datei ist beschädigt" else "GitHub ist nicht erreichbar" } }
            }
        }.also { it.start() }
    }

    private fun get(url: String): okhttp3.Response {
        val r = HaPrefs.http.newCall(Request.Builder().url(url).header("User-Agent", "Jellydroid")
            .apply { if (url.startsWith(API)) header("Accept", if (url.endsWith(".tsv")) "application/vnd.github.raw" else "application/vnd.github+json") }.build()).execute()
        if (!r.isSuccessful) { r.close(); throw IOException("HTTP ${r.code}") }
        return r
    }

    private fun fetch(app: Context): Release? {
        val own = PhoneCommands.version(app)
        val r = try { Releases.newest(JSONArray(get("$API/launcher/ausgabe").use { it.body!!.string() }), own) }
            catch (e: org.json.JSONException) { throw IOException(e) } ?: return null
        // Ohne die Liste der Neuerungen geht das Update trotzdem
        val news = runCatching { Releases.news(get("$API/installer/daten/funktionen.tsv").use { it.body!!.string() }, own, r.version) }.getOrDefault(emptyList())
        return Release(r.version, r.url, r.sha, r.size, news)
    }

    private fun download(app: Context, r: Release): File {
        val dir = File(app.cacheDir, "update")
        val f = File(dir, "Jellydroid-V${r.version}.apk")
        if (f.length() == r.size && Releases.gitSha(f) == r.sha) return f
        dir.deleteRecursively(); dir.mkdirs()
        get(r.url).use { res ->
            f.outputStream().use { out ->
                val b = ByteArray(1 shl 16); var done = 0L; val i = res.body!!.byteStream()
                while (true) {
                    val n = i.read(b); if (n < 0) break
                    out.write(b, 0, n); done += n
                    val p = (done * 100 / r.size).toInt().coerceIn(0, 100)
                    if (p != percent) main.post { percent = p }
                }
            }
        }
        if (Releases.gitSha(f) != r.sha) { f.delete(); throw IOException("Falsche Datei") }
        return f
    }

    private fun commit(app: Context, apk: File) {
        val pi = app.packageManager.packageInstaller
        pi.mySessions.forEach { runCatching { pi.abandonSession(it.sessionId) } }
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(app.packageName); setSize(apk.length())
            // Ab Android 12 ohne Nachfrage, davor fragt Android jedes Mal
            if (Build.VERSION.SDK_INT >= 31) setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
        }
        val id = pi.createSession(params)
        session = id
        pi.openSession(id).use { s ->
            s.openWrite("jellydroid", 0, apk.length()).use { out -> apk.inputStream().use { it.copyTo(out) }; s.fsync(out) }
            val i = PendingIntent.getBroadcast(app, id, Intent(app, InstallReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
            main.post { phase = Phase.INSTALLING }
            s.commit(i.intentSender)
        }
    }

    private fun open(app: Context, i: Intent) {
        HomeButtonService.instance?.closeOverlays()
        runCatching { (HomeButtonService.instance ?: app).startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { Log.w(TAG, "Start fehlgeschlagen", it) }
    }

    /** Rückmeldung von Android zur Installation. Klappt sie, wird der Prozess beendet und neu gestartet. */
    @Suppress("DEPRECATION")
    fun onStatus(context: Context, i: Intent) {
        // Ein früherer, durch einen neuen Versuch ersetzter Vorgang (-1 = Prozess neu gestartet)
        if (session != -1 && i.getIntExtra(PackageInstaller.EXTRA_SESSION_ID, -1) != session) return
        when (val st = i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                phase = Phase.CONFIRM
                i.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)?.let { open(context.applicationContext, it) }
            }
            PackageInstaller.STATUS_SUCCESS -> phase = Phase.IDLE
            else -> {
                Log.w(TAG, "Installation: $st ${i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)}")
                phase = Phase.IDLE
                prefs(context).edit().remove("pending").remove("pending_keys").apply()
                error = when (st) {
                    PackageInstaller.STATUS_FAILURE_ABORTED -> null
                    PackageInstaller.STATUS_FAILURE_STORAGE -> "Am Fernseher ist zu wenig Speicher frei"
                    PackageInstaller.STATUS_FAILURE_CONFLICT -> "Die neue Version ist anders signiert und lässt sich nur über den Installer einrichten"
                    else -> "Android hat die Installation abgelehnt"
                }
            }
        }
    }

    /** Hat sich der Launcher gerade selbst aktualisiert? Liefert die Version genau einmal. */
    fun takeInstalled(context: Context): String? {
        val p = prefs(context)
        val v = p.getString("pending", null) ?: return null
        if (Releases.compare(PhoneCommands.version(context), v) < 0) return null
        Features.markDone(context, p.getString("pending_keys", "").orEmpty().split(' ').filter { it.isNotBlank() })
        p.edit().remove("pending").remove("pending_keys").apply()
        File(context.cacheDir, "update").deleteRecursively()
        return v
    }

    fun selfUpdated(context: Context) = prefs(context).getString("pending", null)?.let { Releases.compare(PhoneCommands.version(context), it) >= 0 } == true

    /** Für die Jellydroid App (docs/HANDY-SCHNITTSTELLE.md). */
    fun json(): JSONObject = JSONObject().put("ver", release?.version ?: JSONObject.NULL)
        .put("phase", phase.name.lowercase()).put("pct", percent).put("error", error ?: JSONObject.NULL)
}

class InstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = Updates.onStatus(context, intent)
}
