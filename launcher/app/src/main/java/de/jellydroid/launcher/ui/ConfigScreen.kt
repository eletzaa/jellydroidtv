package de.jellydroid.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Text
import de.jellydroid.launcher.data.Genres
import de.jellydroid.launcher.data.JellyfinApps
import de.jellydroid.launcher.data.LauncherConfig
import de.jellydroid.launcher.data.Places
import de.jellydroid.launcher.data.Services
import de.jellydroid.launcher.data.Sun
import de.jellydroid.launcher.data.ThemeMode
import de.jellydroid.launcher.jellyfin.JellyfinState
import de.jellydroid.launcher.jellyfin.JellyfinStatus
import de.jellydroid.launcher.jellyfin.SeerrState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import android.view.KeyEvent as AKey

/** Zentrale Konfiguration: Design, Filter für Beliebt und Genres, sichtbare Reihen. */
@Composable
fun ConfigDialog(cfg: LauncherConfig, jf: JellyfinState, seerr: SeerrState, start: String = "main", installed: String? = null, onDismiss: () -> Unit) {
    var page by remember { mutableStateOf(start) } // main, jellyfin, seerr, …
    // Von welcher Seite eine Unterseite geöffnet wurde (Einrichten › Home Assistant)
    var parent by remember { mutableStateOf("main") }
    val setupKeys = remember { mutableStateOf<List<String>?>(null) }
    fun back() { if (page == "main" || page == start) onDismiss() else { page = parent; parent = if (page == "einrichten" && start != "einrichten") "updates" else "main" } }
    fun open(p: String) { parent = page; page = p }
    var seerrLogin by remember { mutableStateOf(false) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { Dropdowns.open = null } }
    LaunchedEffect(page) { Dropdowns.open = null }
    Dialog(onDismissRequest = { if (Dropdowns.open != null) Dropdowns.open = null else back() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val fr = remember(page) { FocusRequester() }
        LaunchedEffect(page) { runCatching { fr.requestFocus() } }
        val context = LocalContext.current
        Box(Modifier.fillMaxSize().background(Color(0x99000000)), contentAlignment = Alignment.Center) {
            // außen 48 = Zeilen 24 + Abstand 24
            val shape = RoundedCornerShape(48.dp)
            Column(
                Modifier
                    .padding(vertical = 28.dp)
                    .width(860.dp)
                    .clip(shape)
                    .background(Surface)
                    .border(1.dp, Ink.copy(alpha = .18f), shape)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
            ) {
              when (page) {
                "jellyfin" -> JellyfinPage(cfg, jf, fr, onBack = ::back)
                "seerr" -> SeerrPage(cfg, seerr, fr, onLogin = { seerrLogin = true }, onBack = ::back)
                "name" -> NamePage(cfg, fr, onBack = ::back)
                "airplay" -> AirPlayPage(cfg, fr, onBack = ::back)
                "ha" -> HomeAssistantPage(fr, onBack = ::back)
                "handy" -> PhonePage(fr, onBack = ::back)
                "updates" -> UpdatePage(fr, onBack = ::back, onSetup = { setupKeys.value = null; open("einrichten") })
                "einrichten" -> SetupPage(
                    remember { setupKeys.value ?: de.jellydroid.launcher.update.Features.open(context).map { it.key }.also { setupKeys.value = it } },
                    installed, fr, onBack = ::back, onPage = ::open)
                else -> {
                Text("Launcher Konfiguration", style = LauncherType.Headline.copy(fontSize = 28.sp), color = Ink)

                Section("Design")
                ChoiceBox(Modifier.revealAbove(120.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEachIndexed { i, t ->
                            Choice(t.label, cfg.theme == t, if (i == 0) Modifier.focusRequester(fr) else Modifier) { cfg.updateTheme(t) }
                        }
                    }
                }
                DropdownRow("place", "Standort für „Dynamisch“", Places.all.map { it.first }, cfg.place.coerceIn(0, Places.all.lastIndex)) { i -> cfg.updatePlace(i) }

                Section("Fernseher")
                NavRow("Name", cfg.tvName) { open("name") }
                NavRow("Updates", de.jellydroid.launcher.update.Updates.release?.let { "V${it.version} verfügbar" }
                    ?: ("V" + de.jellydroid.launcher.phone.PhoneCommands.version(context))) { open("updates") }

                Section("Konten")
                NavRow("Jellyfin-Mediathek", cfg.jellyfinUrl.removePrefix("https://")) { open("jellyfin") }
                NavRow("Seerr", if (seerr.loggedIn) "angemeldet" else "nicht angemeldet") { open("seerr") }
                val haPrefs = remember { de.jellydroid.launcher.home.HaPrefs(context) }
                NavRow("Home Assistant", when {
                    !haPrefs.configured -> "nicht verbunden"
                    de.jellydroid.launcher.home.HomeAssistant.roomName.isNotBlank() -> de.jellydroid.launcher.home.HomeAssistant.roomName
                    else -> "verbunden"
                }) { open("ha") }

                Section("Handy")
                val phone = de.jellydroid.launcher.phone.PhoneRemote
                NavRow("Handy verbinden", when {
                    !phone.enabled -> "aus"
                    phone.phones.isEmpty() -> "nicht verbunden"
                    phone.phones.size == 1 -> phone.phones.first().name
                    else -> "${phone.phones.size} Handys"
                }) { open("handy") }

                Section("Sidebar")
                MenuKeyRow()

                Section("AirPlay")
                NavRow("Bildschirm und Videos", if (cfg.airplayEnabled) "an" else "aus") { open("airplay") }

                Section("Wiedergabe")
                val apps = remember { JellyfinApps.installed(context) }
                DropdownRow("app", "Abspielen mit", apps.map { it.name }, apps.indexOfFirst { it.pkg == cfg.jellyfinApp }.coerceAtLeast(0)) { i ->
                    cfg.updateJellyfinApp(apps[i].pkg)
                }

                Section("Streamingdienste")
                val services = remember { Services.installed(context) }
                services.forEach { s ->
                    RowFrame(focused = false) {
                        Text(s.name, style = LauncherType.Body.copy(fontSize = 15.sp), color = Ink, modifier = Modifier.weight(1f))
                        Choice("Nutze ich", s.key in cfg.servicesUsed) { cfg.toggleServiceUsed(s.key) }
                        Spacer(Modifier.width(8.dp))
                        Choice("Reihe in Entdecken", s.key in cfg.servicesRows) { cfg.toggleServiceRow(s.key) }
                    }
                }

                Section("Beliebt und Genres auf Entdecken")
                val ratings = remember { (10..18).map { it * 0.5f } }
                DropdownRow("rating", "Mindestbewertung (TMDB)", ratings.map { String.format("%.1f", it) }, ratings.indexOfFirst { it >= cfg.minRating - 0.01f }.coerceAtLeast(0)) { i ->
                    cfg.updateMinRating(ratings[i])
                }
                val votes = LauncherConfig.VOTE_STEPS
                DropdownRow("votes", "Mindestanzahl Bewertungen", votes.map { "$it" }, votes.indexOf(cfg.minVotes).takeIf { it >= 0 } ?: 3) { i -> cfg.updateMinVotes(votes[i]) }
                val years = LauncherConfig.YEAR_STEPS
                DropdownRow("years", "Zeitraum", years.map { if (it == 0) "beliebig" else if (it == 1) "letztes Jahr" else "letzte $it Jahre" },
                    years.indexOf(cfg.yearsBack).takeIf { it >= 0 } ?: 2) { i -> cfg.updateYearsBack(years[i]) }
                ToggleRow("Nur Filme, die schon fürs Heimkino erschienen sind (Blu-ray/digital)", cfg.homeReleaseOnly) { cfg.updateHomeReleaseOnly(it) }
                ToggleRow("Bereits Gesehenes ausblenden", cfg.hideWatched) { cfg.updateHideWatched(it) }
                jf.marks?.let { m ->
                    val n = m.hiddenSeries.size + m.notInterested.size
                    if (n > 0) ConfigButton("Ausgeblendete Titel zurückholen") { m.reset(); jf.refresh() }
                }

                Section("Reihen")
                ToggleRow("Deine Anfragen", cfg.showRequests) { cfg.updateShowRequests(it) }

                Section("Genres (je eine Reihe auf Entdecken)")
                ChoiceBox {
                    Genres.all.chunked(6).forEach { line ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            line.forEach { (id, name) -> Choice(name, id in cfg.genres) { cfg.toggleGenre(id) } }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                ConfigButton("Fertig", primary = true, onClick = onDismiss)
                }
              }
              // Platz, damit eine offene Liste ganz unten nicht abgeschnitten wird
              if (Dropdowns.open != null) Spacer(Modifier.height(240.dp))
            }
        }
    }
    if (seerrLogin) SeerrLoginDialog(seerr, onDismiss = { seerrLogin = false })
}

/** Untermenü Jellyfin: Adresse ändern, neu per Quick Connect verbinden. */
@Composable
private fun JellyfinPage(cfg: LauncherConfig, jf: JellyfinState, fr: FocusRequester, onBack: () -> Unit) {
    var url by remember { mutableStateOf(cfg.jellyfinUrl) }
    PageHeader("Jellyfin-Mediathek", onBack, ok = jf.status == JellyfinStatus.Ready)
    (jf.status as? JellyfinStatus.Error)?.let { Text(it.message, style = LauncherType.Body, color = InkDim, modifier = Modifier.padding(start = 64.dp, top = 4.dp)) }
    Section("Adresse")
    TextInput("Server-Adresse", url, { url = it }, modifier = Modifier.focusRequester(fr))
    ConfigButton("Adresse übernehmen") { cfg.updateJellyfinUrl(url); jf.setUrl(cfg.jellyfinUrl) }
    Section("Anmeldung")
    (jf.status as? JellyfinStatus.WaitingForCode)?.let {
        Text("Code in Jellyfin unter Profil › Quick Connect eingeben:", style = LauncherType.Body, color = InkDim)
        Text(it.code, style = LauncherType.Headline.copy(fontSize = 44.sp, letterSpacing = 6.sp), color = Ink)
        Spacer(Modifier.height(10.dp))
    }
    ConfigButton("Neu verbinden (Quick Connect)", primary = true) { jf.reconnect() }
}

/** Untermenü Seerr: Adresse ändern, an- und abmelden. */
@Composable
private fun SeerrPage(cfg: LauncherConfig, seerr: SeerrState, fr: FocusRequester, onLogin: () -> Unit, onBack: () -> Unit) {
    var url by remember { mutableStateOf(cfg.seerrUrl) }
    PageHeader("Seerr", onBack, ok = seerr.loggedIn)
    Section("Adresse")
    TextInput("Seerr-Adresse", url, { url = it }, modifier = Modifier.focusRequester(fr))
    ConfigButton("Adresse übernehmen") { cfg.updateSeerrUrl(url); seerr.setUrl(cfg.seerrUrl) }
    Section("Anmeldung")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ConfigButton(if (seerr.loggedIn) "Neu anmelden" else "Anmelden", primary = true, onClick = onLogin)
        if (seerr.loggedIn) ConfigButton("Abmelden") { seerr.logout() }
    }
}

/** Untermenü Fernseher: ein Name für AirPlay und die Jellydroid App. */
@Composable
private fun NamePage(cfg: LauncherConfig, fr: FocusRequester, onBack: () -> Unit) {
    var name by remember { mutableStateOf(cfg.tvName) }
    PageHeader("Name des Fernsehers", onBack, ok = null)
    Section("Name")
    TextInput("Name für AirPlay und Jellydroid App", name, { name = it }, modifier = Modifier.focusRequester(fr), keyboard = androidx.compose.ui.text.input.KeyboardType.Text)
    ConfigButton("Name übernehmen") { cfg.updateTvName(name); name = cfg.tvName }
}

/** Untermenü AirPlay: Empfänger an/aus, Code beim Verbinden. */
@Composable
private fun AirPlayPage(cfg: LauncherConfig, fr: FocusRequester, onBack: () -> Unit) {
    PageHeader("AirPlay", onBack, ok = null)
    Section("Empfänger")
    Box(Modifier.focusRequester(fr)) { ToggleRow("AirPlay-Empfänger", cfg.airplayEnabled) { cfg.updateAirplayEnabled(it) } }
    ToggleRow("Code beim Verbinden verlangen", cfg.airplayPin) { cfg.updateAirplayPin(it) }
}

/** Untermenü Handy: QR-Code und Code für die Jellydroid App, verbundene Handys. */
@Composable
private fun PhonePage(fr: FocusRequester, onBack: () -> Unit) {
    val phone = de.jellydroid.launcher.phone.PhoneRemote
    PageHeader("Handy verbinden", onBack, ok = null)
    Section("Jellydroid App")
    Box(Modifier.focusRequester(fr)) { ToggleRow("Verbindung mit Handys", phone.enabled) { phone.updateEnabled(it) } }
    if (phone.enabled) {
        // Codes gelten nur, solange diese Seite offen ist
        androidx.compose.runtime.DisposableEffect(Unit) { phone.openPage(); onDispose { phone.closePage() } }
        phone.page?.let { p ->
            val link = remember(p, phone.name) { phone.link(p) }
            if (link == null) Text("Kein Netzwerk", style = LauncherType.Body, color = InkDim, modifier = Modifier.padding(start = 20.dp, top = 8.dp))
            else Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                val bmp = remember(link) { de.jellydroid.launcher.home.qrBitmap(link, 480).asImageBitmap() }
                androidx.compose.foundation.Image(bmp, "QR-Code", Modifier.size(200.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(8.dp))
                Column {
                    Text("Mit der Jellydroid App scannen", style = LauncherType.Body.copy(fontSize = 15.sp), color = Ink)
                    Spacer(Modifier.height(14.dp))
                    Text("Oder Code eingeben", style = LauncherType.Body, color = InkDim)
                    Text(p.code, style = LauncherType.Headline.copy(fontSize = 44.sp, letterSpacing = 6.sp), color = Ink)
                }
            }
        }
        if (phone.phones.isNotEmpty()) {
            Section("Verbundene Handys")
            phone.phones.forEach { h ->
                androidx.compose.runtime.key(h.id) {
                    RowFrame(focused = false) {
                        Text(h.name, style = RowLabel, color = Ink, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Choice("Entfernen", false) { runCatching { fr.requestFocus() }; phone.remove(h) }
                    }
                }
            }
        }
    }
}

/** Menü-Taste der Fernbedienung anlernen: OK drücken, dann die gewünschte Taste. */
@Composable
internal fun MenuKeyRow(onLearned: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("config", android.content.Context.MODE_PRIVATE) }
    fun current(): String {
        val k = prefs.getInt("sidebar_key", -1)
        return when {
            k > 0 -> AKey.keyCodeToString(k).removePrefix("KEYCODE_")
            prefs.getString("sidebar_window", null) != null -> "Schnelleinstellungen"
            else -> "Menu (Standard)"
        }
    }
    var label by remember { mutableStateOf(current()) }
    var waiting by remember { mutableStateOf(false) }
    var hint by remember { mutableStateOf<String?>(null) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { de.jellydroid.launcher.HomeButtonService.learnKey = null } }
    LaunchedEffect(waiting) {
        if (!waiting) return@LaunchedEffect
        kotlinx.coroutines.delay(15_000)
        if (waiting) { de.jellydroid.launcher.HomeButtonService.learnKey = null; waiting = false; hint = "Keine Taste erkannt" }
    }
    NavRow("Menü-Taste anlernen", if (waiting) "jetzt Taste drücken …" else label) {
        if (!de.jellydroid.launcher.HomeButtonService.running) { hint = "Die Bedienungshilfe des Launchers ist aus"; return@NavRow }
        hint = null
        waiting = true
        de.jellydroid.launcher.HomeButtonService.learnKey = { l -> label = l; waiting = false; hint = "Gespeichert"; onLearned() }
    }
    if (waiting) Text("Drück jetzt die Taste, die die Sidebar öffnen soll.", style = LauncherType.Body.copy(fontSize = 15.sp), color = Ink, modifier = Modifier.padding(start = 18.dp, bottom = 8.dp))
    hint?.let { Text(it, style = LauncherType.Body, color = InkDim, modifier = Modifier.padding(start = 18.dp, bottom = 8.dp)) }
    if (!waiting && (prefs.getInt("sidebar_key", -1) > 0 || prefs.getString("sidebar_window", null) != null)) {
        ConfigButton("Standard wiederherstellen") {
            prefs.edit().remove("sidebar_key").remove("sidebar_window").apply(); label = current(); hint = null
        }
    }
}

/** Untermenü Home Assistant: Anmeldung, Raum (über den Fernseher), Türklingel. */
@Composable
private fun HomeAssistantPage(fr: FocusRequester, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { de.jellydroid.launcher.home.HaPrefs(context) }
    val ha = de.jellydroid.launcher.home.HomeAssistant
    var tick by remember { mutableStateOf(0) } // nach Änderungen neu lesen
    var qr by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { ha.start(context) }
    @Suppress("UNUSED_EXPRESSION") tick
    val configured = prefs.configured
    PageHeader("Home Assistant", onBack, ok = configured && ha.status == de.jellydroid.launcher.home.HaStatus.Ready)

    Section("Anmeldung")
    if (qr) {
        val server = remember { de.jellydroid.launcher.home.HaSetupServer(context) { qr = false; tick++ } }
        var addr by remember { mutableStateOf<String?>(null) }
        androidx.compose.runtime.DisposableEffect(Unit) { addr = server.start(); onDispose { server.stop() } }
        addr?.let { a ->
            val bmp = remember(a) { de.jellydroid.launcher.home.qrBitmap(a).asImageBitmap() }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                androidx.compose.foundation.Image(bmp, "QR-Code", Modifier.width(170.dp).height(170.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(8.dp))
                Column {
                    Text("Mit dem Handy scannen", style = LauncherType.Body.copy(fontSize = 15.sp), color = Ink)
                    Text(a.removePrefix("http://").trimEnd('/'), style = LauncherType.Body, color = InkDim)
                }
            }
        } ?: Text("Kein Netzwerk", style = LauncherType.Body, color = InkDim)
        Spacer(Modifier.height(10.dp))
        ConfigButton("Abbrechen", modifier = Modifier.focusRequester(fr)) { qr = false }
        LaunchedEffect(Unit) { runCatching { fr.requestFocus() } }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ConfigButton(if (configured) "Neu verbinden" else "Mit dem Handy verbinden", primary = true, modifier = Modifier.focusRequester(fr)) { qr = true }
            if (configured) ConfigButton("Abmelden") { prefs.logout(); ha.stop(); tick++ }
        }
    }

    if (configured && !qr) {
        Section("Raum")
        // Auswahl als Aufklappliste: Einträge (id, Name), optional mit „keine“ vorne
        @Composable
        fun dd(key: String, title: String, list: List<Pair<String, String>>, current: String, none: String?, onSet: (String) -> Unit) {
            val entries = (if (none != null) listOf("" to none) else emptyList()) + list
            val idx = entries.indexOfFirst { it.first == current }
            val shown = if (idx < 0 && current.isNotBlank()) entries + (current to current) else entries
            DropdownRow(key, title, shown.map { it.second }, if (idx >= 0) idx else if (current.isNotBlank()) shown.lastIndex else 0) { i -> onSet(shown[i].first); tick++ }
        }
        dd("haMp", "Fernseher in Home Assistant", ha.mediaPlayers, prefs.mediaPlayer, if (prefs.mediaPlayer.isBlank()) "nicht gewählt" else null) {
            prefs.set("media_player", it); ha.restart(context)
        }
        dd("haDr", "Standardraum in der Sidebar", ha.rooms, prefs.defaultRoom, "zuletzt gewählter") { prefs.set("default_room", it) }
        Section("Türklingel")
        ToggleRow("Hinweis, wenn es klingelt", prefs.doorbellPopup) { prefs.setPopup(it); tick++ }
        if (prefs.doorbellPopup) {
            dd("haEv", "Klingel (Ereignis)", ha.doorbellEvents, prefs.doorbellEvent, "keine") { prefs.set("doorbell_event", it) }
            dd("haOp", "Türöffner", ha.doorOpeners, prefs.doorButton, "keiner") { prefs.set("door_button", it) }
        }
        Section("Receiver")
        ToggleRow("Musikplayer in Jellydroid", prefs.maUse) { prefs.setBool("ma_use", it); tick++ }
        ToggleRow("Receiver automatisch ein/aus", prefs.receiverAuto) { prefs.setBool("receiver_auto", it); tick++ }
        if (prefs.maUse || prefs.receiverAuto) {
            val tv = prefs.mediaPlayer
            dd("haRc", "Receiver", ha.mediaPlayers.filter { it.first != tv }, prefs.receiver, if (prefs.receiver.isBlank()) "nicht gewählt" else null) { prefs.setPlayer("receiver", it) }
            if (prefs.receiverAuto && prefs.receiver.isNotBlank()) {
                // Ein/Aus-Player findet die Zuordnung; nur ohne eindeutigen Treffer wird gewählt
                if (ha.matchedPower(prefs.receiver) == null) {
                    dd("haRcPw", "Ein/Aus über", ha.powerPlayers().filter { it.first != tv }, prefs.receiverPower, if (prefs.receiverPower.isBlank()) "nicht gewählt" else null) { prefs.setPlayer("receiver_power", it) }
                }
                ha.powerPlayer(prefs)?.let { pw ->
                    dd("haRcIn", "Eingang des Fernsehers", ha.sourcesOf(pw).map { it to it }, prefs.receiverSource, if (prefs.receiverSource.isBlank()) "nicht gewählt" else null) { prefs.set("receiver_source", it) }
                }
            }
        }
    }
}

// ---------- Bausteine nach der Radius-Regel (außen = innen + Abstand) ----------
// Fenster 48 · Zeilen 24 (48 hoch) · Knöpfe in Zeilen 16 (32 hoch, 8 vom Rand). Nichts vergrößert sich beim Fokus.

internal val RowShape = RoundedCornerShape(24.dp)
internal val CtlShape = RoundedCornerShape(16.dp)
internal val OnText = Color(0xFF0D1220)

/** Zeilenrahmen: 48 hoch, rund, Text 20 vom Rand, Knöpfe rechts 8 vom Rand. Fokus voll Ink. */
@Composable
internal fun RowFrame(focused: Boolean, modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .height(48.dp)
            .clip(RowShape)
            .background(if (focused) Ink else Ink.copy(alpha = .04f))
            .border(1.dp, Ink.copy(alpha = if (focused) 0f else .1f), RowShape)
            .padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

internal val RowLabel get() = LauncherType.Body.copy(fontSize = 15.sp)

@Composable
internal fun rowInk(focused: Boolean) = if (focused) InkInverse else Ink

/** Wertpille in einer Zeile (32 hoch, rund, Display Medium 14). Auf fokussierter Zeile Inv 16 %. */
@Composable
internal fun RowValue(text: String, on: Boolean = false, rowFocused: Boolean = false, minWidth: androidx.compose.ui.unit.Dp = 0.dp) {
    val bg = when {
        on && rowFocused -> ToggleOnFocused
        on -> LauncherColors.Ok
        rowFocused -> OnFocusCircle
        else -> Ink.copy(alpha = .10f)
    }
    val fg = when {
        on && rowFocused -> Color.White
        on -> OnText
        else -> rowInk(rowFocused)
    }
    Box(
        Modifier
            .height(32.dp)
            .widthIn(min = minWidth)
            .clip(CtlShape)
            .background(bg)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = ChipText, color = fg, maxLines = 1)
    }
}

/** Zeile, die ein Untermenü öffnet: Wert und Pfeil im Kreis. */
@Composable
internal fun NavRow(label: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val fg = rowInk(focused)
    RowFrame(focused, modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)) {
        Text(label, style = RowLabel, color = fg, modifier = Modifier.weight(1f))
        Text(value, style = RowLabel, color = if (focused) fg.copy(alpha = .62f) else InkDim, maxLines = 1, modifier = Modifier.padding(end = 10.dp))
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(if (focused) OnFocusCircle else Ink.copy(alpha = .12f)),
            contentAlignment = Alignment.Center,
        ) { ChevronRightIcon(fg, Modifier.size(15.dp)) }
    }
}

/** Zeile mit Wert, der mit ‹ › verändert wird. */
@Composable
internal fun StepperRow(label: String, value: String, modifier: Modifier = Modifier, onStep: (Int) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    RowFrame(
        focused,
        modifier
            .onPreviewKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (e.nativeKeyEvent.keyCode) {
                    AKey.KEYCODE_DPAD_LEFT -> { onStep(-1); true }
                    AKey.KEYCODE_DPAD_RIGHT -> { onStep(1); true }
                    else -> false
                }
            }
            .focusable(interactionSource = interaction),
    ) {
        Text(label, style = RowLabel, color = rowInk(focused), modifier = Modifier.weight(1f))
        StepperValue(value, rowFocused = focused, minWidth = 140.dp)
    }
}

/** Zeile mit An/Aus, umschalten mit OK. */
@Composable
internal fun ToggleRow(label: String, on: Boolean, modifier: Modifier = Modifier, onChange: (Boolean) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    RowFrame(focused, modifier.clickable(interactionSource = interaction, indication = null) { onChange(!on) }) {
        Text(label, style = RowLabel, color = rowInk(focused), modifier = Modifier.weight(1f))
        RowValue(if (on) "An" else "Aus", on = on, rowFocused = focused, minWidth = 56.dp)
    }
}

/** Auswahl-Chip (siehe [SelectChip]). */
@Composable
private fun Choice(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) =
    SelectChip(text, selected, onClick, modifier)

/** Kasten für Auswahlknöpfe: Rundung 24, Abstand 8. */
@Composable
private fun ChoiceBox(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RowShape)
            .background(Ink.copy(alpha = .04f))
            .border(1.dp, Ink.copy(alpha = .1f), RowShape)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}

/** Knopf für Aktionen: Textknopf (40 hoch, rund). */
@Composable
internal fun ConfigButton(text: String, primary: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    PillButton(text, primary, onClick, modifier.padding(bottom = 8.dp))
}

/** Kopf der Untermenüs: runder Zurück-Knopf (Symbolknopf 48), Titel, rechts der Verbindungsstatus. */
@Composable
internal fun PageHeader(title: String, onBack: () -> Unit, ok: Boolean?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onBack, size = 48.dp) { BackIcon(it, Modifier.size(20.dp)) }
        Spacer(Modifier.width(16.dp))
        Text(title, style = LauncherType.Headline.copy(fontSize = 28.sp), color = Ink, modifier = Modifier.weight(1f))
        if (ok != null) StatusPill(ok)
    }
}

/** Leuchtende Statuspille, der Punkt pingt alle 3,5 s einmal. */
@Composable
private fun StatusPill(ok: Boolean) {
    val c = if (ok) LauncherColors.Ok else Color(0xFFFF6E64)
    val fg = if (Pal.light) (if (ok) Color(0xFF1E6B35) else Color(0xFFB3261E)) else (if (ok) Color(0xFF9BE8AC) else Color(0xFFFFB4A8))
    val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "ping")
    val f by t.animateFloat(
        0f, 1f,
        androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.keyframes {
            durationMillis = 3500
            0f at 0
            1f at 1575 using androidx.compose.animation.core.CubicBezierEasing(0f, .4f, .4f, 1f)
            1f at 3500
        }),
        label = "pingF",
    )
    Row(
        Modifier
            .height(48.dp)
            .clip(RowShape)
            .background(c.copy(alpha = .16f))
            .border(1.dp, c.copy(alpha = .45f), RowShape)
            .padding(start = 16.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(10.dp)
                    .graphicsLayer { val k = 1f + 2.4f * f; scaleX = k; scaleY = k; alpha = .7f * (1f - f) }
                    .background(c, CircleShape),
            )
            Box(Modifier.size(10.dp).background(c, CircleShape))
        }
        Spacer(Modifier.width(10.dp))
        Text(if (ok) "Verbunden" else "Getrennt", style = LauncherType.Body.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold), color = fg)
    }
}

@Composable
internal fun TextInput(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier,
                      keyboard: androidx.compose.ui.text.input.KeyboardType = androidx.compose.ui.text.input.KeyboardType.Uri) {
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Text(label, style = LauncherType.Body.copy(fontSize = 12.sp), color = InkDim, modifier = Modifier.padding(start = 20.dp))
    Spacer(Modifier.height(6.dp))
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        interactionSource = interaction,
        textStyle = InputText.copy(color = Ink),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(Ink),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = keyboard,
            autoCorrectEnabled = false,
            imeAction = androidx.compose.ui.text.input.ImeAction.Done,
        ),
        modifier = modifier
            .padding(bottom = 8.dp)
            .fillMaxWidth()
            // Hoch und runter verlassen das Feld immer, auch bei Tasten vom Handy: die leitet das Textfeld selbst nicht weiter
            .onPreviewKeyEvent { e ->
                val dir = when (e.nativeKeyEvent.keyCode) {
                    AKey.KEYCODE_DPAD_UP -> androidx.compose.ui.focus.FocusDirection.Up
                    AKey.KEYCODE_DPAD_DOWN -> androidx.compose.ui.focus.FocusDirection.Down
                    else -> null
                }
                if (dir == null) false else { if (e.nativeKeyEvent.action == AKey.ACTION_DOWN) focus.moveFocus(dir); true }
            }
            .inputFrame(focused),
        decorationBox = { inner -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) { inner() } },
    )
}

@Composable
internal fun Section(title: String) {
    Spacer(Modifier.height(20.dp))
    Text(title.uppercase(), style = LauncherType.Eyebrow, color = InkDim)
    Spacer(Modifier.height(10.dp))
}
