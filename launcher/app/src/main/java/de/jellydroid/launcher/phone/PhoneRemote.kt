package de.jellydroid.launcher.phone

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import de.jellydroid.launcher.data.TvName
import de.jellydroid.launcher.home.HaSetupServer
import org.json.JSONObject
import java.net.URLEncoder

/**
 * Verbindung zur Handy-App: hält Server, Bekanntmachung im Netz (mDNS) und die gekoppelten Handys.
 * Die Befehle selbst stehen in [PhoneCommands], der Ablauf in docs/HANDY-SCHNITTSTELLE.md.
 */
object PhoneRemote {
    const val TAG = "JellydroidHandy"
    private val main = Handler(Looper.getMainLooper())
    private lateinit var app: Context
    private lateinit var prefs: PhonePrefs
    private lateinit var commands: PhoneCommands
    private val gate = PairGate()
    private var server: PhoneServer? = null
    private var nsd: NsdManager.RegistrationListener? = null
    private var network: ConnectivityManager.NetworkCallback? = null

    // Zustand für die Oberfläche (nur im Hauptthread geändert)
    var phones by mutableStateOf<List<PairedPhone>>(emptyList()); private set
    var enabled by mutableStateOf(true); private set
    var name by mutableStateOf(""); private set
    var page by mutableStateOf<PairGate.Page?>(null); private set
    var hint by mutableStateOf<PairGate.Hint?>(null); private set

    /** Setzt die Bedienungshilfe, solange sie läuft: zeigt den Code über allen Apps. */
    var hintHost: ((PairGate.Hint?) -> Unit)? = null

    fun start(context: Context) {
        if (!::app.isInitialized) {
            app = context.applicationContext
            prefs = PhonePrefs(app)
            commands = PhoneCommands(app)
            prefs.tvId // beim ersten Start anlegen, bevor mehrere Threads danach fragen
            phones = prefs.phones(); enabled = prefs.enabled; name = TvName.get(app)
            gate.canShowHint = { hintHost != null }
            gate.onChange = { main.post { page = gate.page; val h = gate.hint; if (h !== hint) { hint = h; hintHost?.invoke(h) } } }
        }
        if (enabled) startServer()
    }

    fun updateEnabled(on: Boolean) { enabled = on; prefs.enabled = on; if (on) startServer() else stopServer() }
    /** Nach [TvName.set]: im Netz und bei verbundenen Handys umbenennen. */
    fun nameChanged() {
        if (!::app.isInitialized) return
        name = TvName.get(app)
        if (server != null) { announce(); pushState() }
    }
    fun remove(phone: PairedPhone) { prefs.remove(phone.id); phones = prefs.phones(); server?.kick(phone.id) }
    fun dismissHint() = gate.dismissHint()

    // ---------- Codes zum Koppeln ----------

    // Sie gelten, solange die Seite am Fernseher offen ist oder der Installer danach fragt
    private var onTv = false
    private var forInstaller = false
    private val installerGone = Runnable { closeForInstaller() }

    fun openPage() { onTv = true; if (gate.page == null) gate.openPage() }
    fun closePage() { onTv = false; if (!forInstaller) gate.closePage() }

    /** Der Installer fragt alle paar Sekunden. Bleibt er 30 Sekunden weg, verfallen die Codes. Nur im Hauptthread. */
    fun openForInstaller(): PairGate.Page? {
        forInstaller = true
        main.removeCallbacks(installerGone); main.postDelayed(installerGone, 30_000)
        startServer() // auch wenn die Verbindung ausgeschaltet ist, dauerhaft an erst mit dem ersten Handy
        if (gate.page == null) gate.openPage()
        return gate.page
    }

    fun closeForInstaller() {
        main.removeCallbacks(installerGone)
        if (!forInstaller) return
        forInstaller = false
        if (!onTv) gate.closePage()
        if (!enabled) stopServer()
    }

    /** Inhalt des QR-Codes, null ohne Netz. */
    fun link(page: PairGate.Page): String? {
        val ip = HaSetupServer.localIp(app) ?: return null
        val port = server?.port?.takeIf { it > 0 } ?: return null
        return "jellydroid://pair?v=1&h=$ip&p=$port&i=${prefs.tvId}&n=${URLEncoder.encode(name, "UTF-8").replace("+", "%20")}&s=${page.secret}"
    }

    private val host = object : PhoneHost {
        override val tvId get() = prefs.tvId
        override val tvName get() = TvName.get(app)
        override fun keyOf(phone: String) = prefs.phones().firstOrNull { it.id == phone }?.key
        override fun paired(phone: String, name: String, key: ByteArray) {
            prefs.add(PairedPhone(phone, name, key))
            Log.i(TAG, "Handy gekoppelt")
            main.post { phones = prefs.phones(); if (!enabled) updateEnabled(true); Toast.makeText(app, "„$name“ ist verbunden", Toast.LENGTH_LONG).show() }
        }
        override fun handle(phone: String, method: String, p: JSONObject): JSONObject? {
            if (method == "unpair") {
                // Erst antworten, dann trennen
                main.postDelayed({ prefs.phones().firstOrNull { it.id == phone }?.let(::remove) }, 300)
                return null
            }
            val r = commands.handle(method, p)
            if (method != "state") main.postDelayed(::pushState, 150)
            return r
        }
    }

    private fun startServer() {
        if (server != null) return
        val s = PhoneServer(host, gate) { Log.i(TAG, it) }
        if (!s.start()) { Log.w(TAG, "Kein Port frei"); return }
        server = s
        Log.i(TAG, "Bereit auf Port ${s.port}")
        main.post(watch)
        // Bei jedem Netzwechsel neu bekannt machen
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(n: Network) { main.post { announce() } }
        }
        runCatching { app.getSystemService(ConnectivityManager::class.java).registerDefaultNetworkCallback(cb); network = cb }
            .onFailure { announce() }
    }

    private fun stopServer() {
        main.removeCallbacks(watch)
        network?.let { runCatching { app.getSystemService(ConnectivityManager::class.java).unregisterNetworkCallback(it) } }; network = null
        nsd?.let { runCatching { app.getSystemService(NsdManager::class.java).unregisterService(it) } }; nsd = null
        server?.stop(); server = null
    }

    private fun announce() {
        val s = server ?: return
        val m = app.getSystemService(NsdManager::class.java) ?: return
        nsd?.let { runCatching { m.unregisterService(it) } }
        val l = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(i: NsdServiceInfo) { Log.i(TAG, "Im Netz sichtbar") }
            override fun onRegistrationFailed(i: NsdServiceInfo, e: Int) { Log.w(TAG, "Bekanntmachen fehlgeschlagen ($e)") }
            override fun onServiceUnregistered(i: NsdServiceInfo) = Unit
            override fun onUnregistrationFailed(i: NsdServiceInfo, e: Int) = Unit
        }
        val info = NsdServiceInfo().apply {
            serviceName = TvName.get(app); serviceType = "_jellydroid._tcp"; port = s.port
            setAttribute("id", prefs.tvId); setAttribute("api", "1"); setAttribute("ver", PhoneCommands.version(app))
        }
        nsd = l
        runCatching { m.registerService(info, NsdManager.PROTOCOL_DNS_SD, l) }.onFailure { nsd = null; Log.w(TAG, "Bekanntmachen fehlgeschlagen", it) }
    }

    // ---------- Zustand an die Handys ----------

    private var last = ""
    private var lastPos = 0L
    private var lastAt = 0L

    private val watch = object : Runnable {
        override fun run() { pushState(); main.postDelayed(this, 1_000) }
    }

    /** Schickt den Zustand, wenn sich etwas geändert hat; die laufende Zeit nur alle 5 Sekunden oder nach einem Sprung. */
    private fun pushState() {
        val s = server?.takeIf { it.connected } ?: run { last = ""; return }
        val o = commands.state()
        val now = android.os.SystemClock.elapsedRealtime()
        val pl = o.optJSONObject("player")
        val pos = pl?.optLong("pos") ?: 0L
        val playing = pl?.optBoolean("playing") == true
        pl?.remove("pos")
        val key = o.toString()
        pl?.put("pos", pos)
        val expected = if (playing) lastPos + (now - lastAt) else lastPos
        if (key == last && kotlin.math.abs(pos - expected) < 1_500 && !(playing && now - lastAt >= 5_000)) return
        last = key; lastPos = pos; lastAt = now
        s.broadcast("state", o)
    }
}
