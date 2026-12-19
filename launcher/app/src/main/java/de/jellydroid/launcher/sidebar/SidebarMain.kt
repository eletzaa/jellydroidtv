package de.jellydroid.launcher.sidebar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import androidx.compose.ui.zIndex
import androidx.tv.material3.Text
import de.jellydroid.launcher.data.BtAudio
import de.jellydroid.launcher.data.NetInfo
import de.jellydroid.launcher.data.SidebarTiles
import de.jellydroid.launcher.data.readNet
import de.jellydroid.launcher.home.HaPrefs
import de.jellydroid.launcher.home.HaStatus
import de.jellydroid.launcher.home.HomeAssistant
import de.jellydroid.launcher.ui.AirPlayIcon
import de.jellydroid.launcher.ui.BluetoothIcon
import de.jellydroid.launcher.ui.CheckIcon
import de.jellydroid.launcher.ui.CloseIcon
import de.jellydroid.launcher.ui.GearIcon
import de.jellydroid.launcher.ui.HouseIcon
import de.jellydroid.launcher.ui.PenIcon
import de.jellydroid.launcher.ui.PlusIcon
import de.jellydroid.launcher.ui.SourceIcon
import de.jellydroid.launcher.ui.SpeakerIcon
import de.jellydroid.launcher.ui.TvIcon
import de.jellydroid.launcher.ui.WifiIcon
import de.jellydroid.launcher.ui.okKey
import de.jellydroid.launcher.ui.rememberAvatar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.view.KeyEvent as AKey

/**
 * Zustand des Bearbeiten-Modus (wie das iOS-Kontrollzentrum). Lebt in [Sidebar], damit Zurück
 * ihn beenden kann. [sub] gilt für die fokussierte Kachel: 0 = Kachel, 1 = X, 2 = Größen-Griff.
 */
class EditState {
    var on by mutableStateOf(false)
    var moving by mutableStateOf<String?>(null)
    var addOpen by mutableStateOf(false)
    var sub by mutableIntStateOf(0)
    /** Halt, mit dem die nächste Kachel startet, die den Fokus bekommt (beim Weiterspringen). */
    internal var subNext = 0

    /** Zurück: erst Verschieben ablegen, dann Liste schließen, dann den Modus beenden. */
    fun back(): Boolean = when {
        moving != null -> { moving = null; true }
        addOpen -> { addOpen = false; true }
        on -> { on = false; sub = 0; true }
        else -> false
    }
}

private const val ROW = 36
private const val GAP = 8

/** Kachel-Inhalt, wie ihn die Hauptansicht kennt. */
private class TileInfo(val name: String, val sub: String, val icon: @Composable (Color, Int) -> Unit, val bg: Color, val onClick: () -> Unit)

@Composable
internal fun MainView(actions: SidebarActions, edit: EditState, lastFocus: String, onFocusKey: (String) -> Unit, go: (SideView) -> Unit) {
    val context = LocalContext.current
    var tiles by remember { mutableStateOf(SidebarTiles.load(context)) }
    fun update(t: SidebarTiles) { tiles = t; SidebarTiles.save(context, t) }

    val gear = remember { FocusRequester() }
    val editBtn = remember { FocusRequester() }
    val done = remember { FocusRequester() }
    val addBtn = remember { FocusRequester() }
    val tileFr = remember { SidebarTiles.IDS.associateWith { FocusRequester() } }
    val addFr = remember { SidebarTiles.IDS.associateWith { FocusRequester() } }
    // Fokus nach einer Änderung setzen, sobald das Element zusammengesetzt ist
    var focusTo by remember { mutableStateOf<String?>(null) }
    fun requester(k: String): FocusRequester? = when {
        k == "gear" -> gear
        k == "edit" -> editBtn
        k == "done" -> done
        k == "add" -> addBtn
        k.startsWith("q_") -> tileFr[k.removePrefix("q_")]
        k.startsWith("a_") -> addFr[k.removePrefix("a_")]
        else -> null
    }
    LaunchedEffect(focusTo) {
        val k = focusTo ?: return@LaunchedEffect
        repeat(4) { withFrameNanos { }; runCatching { requester(k)?.requestFocus() } }
        focusTo = null
    }
    LaunchedEffect(Unit) {
        val start = if (lastFocus.startsWith("q_") && tiles.size[lastFocus.removePrefix("q_")] == SidebarTiles.OFF) "gear" else lastFocus
        focusTo = start
    }

    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) { while (true) { now = Date(); delay(60_000L - System.currentTimeMillis() % 60_000L) } }
    var net by remember { mutableStateOf(readNet(context)) }
    LaunchedEffect(Unit) { while (true) { delay(5_000); net = readNet(context) } }
    var bt by remember { mutableStateOf<BtAudio.Device?>(null) }
    LaunchedEffect(Unit) {
        BtAudio.init(context) { bt = BtAudio.current(context) }
        while (true) { bt = BtAudio.current(context); delay(3_000) }
    }
    var airOn by remember { mutableStateOf(actions.airplayEnabled()) }

    val ha = HomeAssistant
    val haSub = when {
        !HaPrefs(context).configured -> "Verbinden"
        ha.status == HaStatus.Ready && ha.roomName.isNotBlank() -> {
            val n = ha.roomIds.count { it.startsWith("light.") && ha.states[it]?.on == true }
            "${ha.roomName} · $n an"
        }
        ha.status == HaStatus.Ready -> "Raum wählen"
        ha.status == HaStatus.AuthFailed -> "Neu anmelden"
        else -> "Verbindet …"
    }
    val wifiLevel = if (net.kind == NetInfo.Kind.Wifi) net.level else 4
    val info = mapOf(
        "ha" to TileInfo("Home Assistant", haSub, { c, z -> HouseIcon(c, Modifier.size(z.dp)) }, S.QTile) { go(SideView.Ha) },
        "src" to TileInfo("Quelle", "Eingang wählen", { c, z -> SourceIcon(c, Modifier.size(z.dp)) }, S.QTile) { actions.openSources() },
        "net" to TileInfo(
            if (net.kind == NetInfo.Kind.Ethernet) "Netzwerk" else "WLAN",
            when (net.kind) { NetInfo.Kind.Ethernet -> "Kabel"; NetInfo.Kind.None -> "Nicht verbunden"; NetInfo.Kind.Wifi -> net.ssid ?: "Verbunden" },
            { c, z -> WifiIcon(c, Modifier.size(z.dp), level = wifiLevel) }, S.QTile,
        ) { go(SideView.Wifi) },
        "audio" to TileInfo("Audioausgang", bt?.name ?: "TV",
            { c, z -> if (bt != null) BluetoothIcon(c, Modifier.size(z.dp)) else SpeakerIcon(c, Modifier.size(z.dp)) }, S.QTile) { go(SideView.Audio) },
        "air" to TileInfo("AirPlay", if (airOn) "An" else "Aus", { c, z -> AirPlayIcon(c, Modifier.size(z.dp)) }, if (airOn) S.QTileOn else S.Tile) {
            airOn = !airOn; actions.setAirplay(airOn)
        },
    )

    val focusManager = LocalFocusManager.current
    var focusedTile by remember { mutableStateOf<String?>(null) }
    // Alle Kacheln pochen gleichzeitig; der Takt läuft bei Änderungen weiter (nur im Bearbeiten-Modus,
    // gelesen erst beim Zeichnen, damit nicht jedes Bild neu zusammengesetzt wird)
    val pulse = if (edit.on) {
        rememberInfiniteTransition(label = "poch")
            .animateFloat(1f, .985f, infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pochS")
    } else null
    // Nicht-Kacheln verwerfen den Start-Halt, falls der Fokus dort statt auf einer Kachel landet
    val clearSub = { edit.subNext = 0 }

    // Knöpfe unten am Rand; wird es zu hoch (viele große Kacheln), scrollt die Ansicht
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
    val viewport = maxHeight
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = viewport).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(SimpleDateFormat("EE, d. MMM", Locale.GERMANY).format(now), style = disp(13f, FontWeight.Medium), color = S.Dim)
                Text(SimpleDateFormat("HH:mm", Locale.GERMANY).format(now), style = disp(25f, FontWeight.Bold).copy(letterSpacing = (-0.03).em), color = S.Text)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    SideIconButton({ go(SideView.Settings) }, Modifier.size(40.dp).focusRequester(gear), onFocus = { clearSub(); onFocusKey("gear") }) {
                        GearIcon(sideInk, Modifier.align(Alignment.Center).size(20.dp))
                    }
                    Text("Einstellungen", style = txt(10.5f), color = S.Dim)
                }
                val avatar = rememberAvatar(context)
                Box(Modifier.padding(top = 4.dp).size(33.dp).clip(CircleShape).background(Color(0xFF7A5AF5)), contentAlignment = Alignment.Center) {
                    if (avatar != null) Image(avatar, null, contentScale = ContentScale.Crop, modifier = Modifier.size(33.dp))
                }
            }
        }

        val visible = tiles.visible
        TileGrid(visible.map { it to tiles.size.getValue(it) }) { id, z ->
            val t = info.getValue(id)
            val focusedHere = focusedTile == id
            SideTile(
                id = id, z = z, info = t, editing = edit.on, moving = edit.moving == id,
                sub = if (edit.on && focusedHere) edit.sub else 0,
                pulseScale = { if (edit.moving != id) pulse?.value ?: 1f else 1f },
                modifier = Modifier.focusRequester(tileFr.getValue(id)).onFocusChanged {
                    if (it.isFocused) {
                        focusedTile = id; onFocusKey("q_$id")
                        edit.sub = edit.subNext; edit.subNext = 0
                    } else if (focusedTile == id) focusedTile = null
                },
                onOk = {
                    when {
                        !edit.on -> t.onClick()
                        edit.moving != null -> edit.moving = null
                        edit.sub == 1 -> {
                            val i = visible.indexOf(id)
                            val next = visible.getOrNull(i + 1) ?: visible.getOrNull(i - 1)
                            update(tiles.withSize(id, SidebarTiles.OFF))
                            edit.sub = 0
                            focusTo = next?.let { "q_$it" } ?: "done"
                        }
                        edit.sub == 2 -> update(tiles.nextSize(id))
                    }
                },
                onLong = { if (edit.on) { edit.moving = id; edit.sub = 0 } },
                onArrow = arrow@{ code ->
                    if (!edit.on) return@arrow false
                    val back = code == AKey.KEYCODE_DPAD_UP || code == AKey.KEYCODE_DPAD_LEFT
                    if (edit.moving == id) { update(tiles.move(id, if (back) -1 else 1)); return@arrow true }
                    when {
                        edit.sub == 0 -> edit.sub = if (back) 1 else 2
                        (edit.sub == 1) != back -> edit.sub = 0
                        else -> {
                            val dir = when (code) {
                                AKey.KEYCODE_DPAD_UP -> FocusDirection.Up
                                AKey.KEYCODE_DPAD_DOWN -> FocusDirection.Down
                                AKey.KEYCODE_DPAD_LEFT -> FocusDirection.Left
                                else -> FocusDirection.Right
                            }
                            // Landet der Fokus auf einer Kachel, startet sie beim gegenüberliegenden Halt
                            edit.subNext = if (back) 2 else 1
                            if (!focusManager.moveFocus(dir)) edit.subNext = 0
                        }
                    }
                    true
                },
            )
        }

        Spacer(Modifier.weight(1f))
        if (edit.on) {
            val hidden = tiles.hidden
            if (edit.addOpen && hidden.isNotEmpty()) {
                Column(
                    Modifier.fillMaxWidth().background(S.Tile, RoundedCornerShape(24.dp)).border(1.dp, S.Edge, RoundedCornerShape(24.dp)).padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    hidden.forEach { id ->
                        val t = info.getValue(id)
                        Pressable(RoundedCornerShape(16.dp), Color.Transparent, {
                            update(tiles.withSize(id, SidebarTiles.DEFAULT_SIZE.getValue(id)))
                            edit.addOpen = false
                            focusTo = "q_$id"
                        }, Modifier.fillMaxWidth().focusRequester(addFr.getValue(id)), onFocus = clearSub, fill = true) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                t.icon(sideInk, 17)
                                Text(t.name, style = disp(13f, FontWeight.Medium), color = sideInk, maxLines = 1, modifier = Modifier.weight(1f))
                                PlusIcon(sideDim, Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }
            Text(
                if (edit.moving != null) "Mit den Pfeilen verschieben, OK legt ab" else "OK lang drücken: Kachel verschieben",
                style = txt(10.5f), color = S.Dim, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                if (hidden.isNotEmpty()) SidePill("Kachel", { PlusIcon(it, Modifier.size(15.dp)) }, Modifier.focusRequester(addBtn), onFocus = clearSub) {
                    edit.addOpen = !edit.addOpen
                    focusTo = if (edit.addOpen) "a_${hidden.first()}" else "add"
                }
                SidePill("Fertig", { CheckIcon(it, Modifier.size(15.dp)) }, Modifier.focusRequester(done), primary = true, onFocus = clearSub) {
                    edit.on = false; edit.addOpen = false; edit.moving = null; edit.sub = 0
                    focusTo = "edit"
                }
            }
        } else {
            // Runder Stift-Knopf 40 unten rechts im Eck (Seite des Profilbilds) startet den Bearbeiten-Modus
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.End) {
                SideIconButton({
                    edit.on = true; edit.sub = 0
                    focusTo = visible.firstOrNull()?.let { "q_$it" } ?: "done"
                }, Modifier.size(40.dp).focusRequester(editBtn), onFocus = { clearSub(); onFocusKey("edit") }) {
                    PenIcon(sideInk, Modifier.align(Alignment.Center).size(18.dp))
                }
            }
        }
    }}
}

/**
 * Raster mit 4 Spalten, Reihe 36, Abstand 8, dichtes Auffüllen (wie CSS `grid-auto-flow: row dense`):
 * jede Kachel kommt an die erste freie Stelle von oben, auf die sie passt.
 */
@Composable
private fun TileGrid(items: List<Pair<String, String>>, tile: @Composable (String, String) -> Unit) {
    Layout(
        content = { items.forEach { (id, z) -> key(id) { Box { tile(id, z) } } } },
        modifier = Modifier.fillMaxWidth(),
    ) { measurables, constraints ->
        val gap = GAP.dp.roundToPx()
        val row = ROW.dp.roundToPx()
        val width = constraints.maxWidth
        val col = (width - 3 * gap) / 4f
        val used = mutableListOf<BooleanArray>()
        fun free(r: Int, c: Int, h: Int, w: Int): Boolean {
            for (y in r until r + h) for (x in c until c + w) if (used.getOrNull(y)?.get(x) == true) return false
            return true
        }
        val spots = items.map { (_, z) ->
            val h = z.substringBefore('x').toInt()
            val w = z.substringAfter('x').toInt()
            var r = 0
            var c: Int
            while (true) {
                c = (0..4 - w).firstOrNull { free(r, it, h, w) } ?: -1
                if (c >= 0) break
                r++
            }
            while (used.size < r + h) used += BooleanArray(4)
            for (y in r until r + h) for (x in c until c + w) used[y][x] = true
            intArrayOf(r, c, h, w)
        }
        val placeables = measurables.mapIndexed { i, m ->
            val (_, _, h, w) = spots[i].toList()
            val pw = (w * col + (w - 1) * gap).toInt()
            val ph = h * row + (h - 1) * gap
            m.measure(Constraints.fixed(pw, ph))
        }
        val rows = used.size
        val height = if (rows == 0) 0 else rows * row + (rows - 1) * gap
        layout(width, height) {
            placeables.forEachIndexed { i, p ->
                val (r, c) = spots[i].toList()
                p.place((c * (col + gap)).toInt(), r * (row + gap))
            }
        }
    }
}

/**
 * Schnellkachel. 1×2 halb hoch (Radius 12, Symbol 17 neben dem Text), 2×2 und 2×4 normal (Radius 16).
 * Im Bearbeiten-Modus: X oben links, Größen-Griff als Bogen konzentrisch zur Ecke unten rechts.
 */
@Composable
private fun SideTile(
    id: String, z: String, info: TileInfo, editing: Boolean, moving: Boolean, sub: Int, pulseScale: () -> Float,
    modifier: Modifier, onOk: () -> Unit, onLong: () -> Unit, onArrow: (Int) -> Boolean,
) {
    val half = z == "1x2"
    val radius = if (half) 12 else 16
    val shape = RoundedCornerShape(radius.dp)
    val bg by animateColorAsState(info.bg, tween(420), label = "qt$id")
    val bounce = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val interaction = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    val ring = focused && sub == 0
    val veil = if (de.jellydroid.launcher.ui.Pal.light) Color(0x8CFFFFFF) else Color(0x38FFFFFF)
    val click = {
        if (!editing) scope.launch {
            bounce.animateTo(.93f, tween(90))
            bounce.animateTo(1f, spring(dampingRatio = .42f, stiffness = 380f))
        }
        onOk()
    }

    Box(Modifier.fillMaxSize().zIndex(if (focused || moving) 1f else 0f)) {
        Box(
            modifier
                .fillMaxSize()
                .onFocusChanged { focused = it.isFocused }
                .graphicsLayer { val k = bounce.value * pulseScale(); scaleX = k; scaleY = k }
                .clip(shape)
                .background(bg)
                .drawWithContent {
                    drawContent()
                    if (ring) drawRect(veil, blendMode = BlendMode.Softlight)
                }
                .border(
                    when { moving -> 2.5.dp; ring -> 2.5.dp; else -> 0.dp },
                    when { moving -> S.Accent; ring -> S.Focus; else -> Color.Transparent },
                    shape,
                )
                .onPreviewKeyEvent { e ->
                    if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (val code = e.nativeKeyEvent.keyCode) {
                        AKey.KEYCODE_DPAD_UP, AKey.KEYCODE_DPAD_DOWN, AKey.KEYCODE_DPAD_LEFT, AKey.KEYCODE_DPAD_RIGHT -> onArrow(code)
                        else -> false
                    }
                }
                .okKey(click, onLong)
                .clickable(interactionSource = interaction, indication = null, onClick = click),
        ) {
          // Am Fernseher keine Schriftskalierung in den Kacheln, sonst werden Texte oben/unten abgeschnitten
          val dens = androidx.compose.ui.platform.LocalDensity.current
          androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(dens.density, 1f)) {
            if (half) {
                Row(
                    Modifier.fillMaxSize().padding(start = 10.dp, end = if (editing) 28.dp else 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    info.icon(S.Text, 17)
                    Column(Modifier.weight(1f)) {
                        Text(info.name, style = disp(12.5f).copy(lineHeight = 15.sp), color = S.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(info.sub, style = txt(10f).copy(lineHeight = 12.sp), color = S.Dim, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            } else {
                // Wie in der Werkstatt: 13 Innenabstand oben und seitlich; der Text darf in den unteren Rand ragen
                Column(Modifier.fillMaxSize().padding(start = 13.dp, top = 13.dp, end = 13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    info.icon(S.Text, 21)
                    Column {
                        Text(info.name, style = disp(13.5f).copy(lineHeight = 16.sp), color = S.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(info.sub, style = txt(10.5f).copy(lineHeight = 13.sp), color = S.Dim, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = if (editing) 16.dp else 0.dp))
                    }
                }
            }
          }
            if (editing) ResizeHandle(half, selected = focused && sub == 2, Modifier.align(Alignment.BottomEnd).padding(end = 2.dp, bottom = 2.dp))
        }
        if (editing) {
            // X oben links (22, grau); gewählt hell mit Ring
            val xSel = focused && sub == 1
            Box(
                Modifier
                    .offset((-7).dp, (-7).dp)
                    .size(22.dp)
                    .background(if (xSel) S.Selected else Color(0xFF8E8E93), CircleShape)
                    .then(if (xSel) Modifier.border(2.dp, S.OnSelected, CircleShape) else Modifier),
                contentAlignment = Alignment.Center,
            ) { CloseIcon(if (xSel) S.OnSelected else Color.White, Modifier.size(11.dp)) }
        }
    }
}

/** Größen-Griff: Bogen 6 vom Rand, konzentrisch zur Kachelecke (Strich 2,4, 55 %; gewählt voll, 3, im hellen Kreis). */
@Composable
private fun ResizeHandle(half: Boolean, selected: Boolean, modifier: Modifier) {
    val color = if (selected) S.OnSelected else S.Text.copy(alpha = .55f)
    val circle = S.Selected
    Canvas(modifier.size(20.dp)) {
        val k = size.minDimension / 20f
        if (selected) drawCircle(circle, 11f * k, Offset(10.5f * k, 10.5f * k))
        val p = Path().apply {
            if (half) {
                moveTo(16f * k, 6f * k); lineTo(16f * k, 10f * k)
                arcTo(Rect(Offset(10f * k, 10f * k), 6f * k), 0f, 90f, false)
                lineTo(6f * k, 16f * k)
            } else {
                moveTo(16f * k, 2f * k); lineTo(16f * k, 6f * k)
                arcTo(Rect(Offset(6f * k, 6f * k), 10f * k), 0f, 90f, false)
                lineTo(2f * k, 16f * k)
            }
        }
        drawPath(p, color, style = Stroke((if (selected) 3f else 2.4f) * k, cap = StrokeCap.Round))
    }
}

/**
 * Textknopf der Sidebar: 40 hoch, rund, Symbol im eigenen Kreis 30 (Innen 5 auf der Symbolseite),
 * Display Medium 13,5. Fokus voll, Schrift invertiert. [primary] = Füllung Ink 22 %.
 */
@Composable
internal fun SidePill(text: String, icon: @Composable (Color) -> Unit, modifier: Modifier = Modifier, primary: Boolean = false, onFocus: (() -> Unit)? = null, onClick: () -> Unit) {
    Pressable(CircleShape, if (primary) S.Text.copy(alpha = .22f) else S.Tile, onClick, modifier.height(40.dp), onFocus = onFocus, fill = true, outline = S.Edge) {
        Row(Modifier.align(Alignment.Center).padding(start = 5.dp, end = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            val focused = LocalSideFocused.current
            Box(
                Modifier.size(30.dp).clip(CircleShape).background(if (focused) S.OnSelected.copy(alpha = .16f) else S.Tile),
                contentAlignment = Alignment.Center,
            ) { icon(sideInk) }
            Text(text, style = disp(13.5f, FontWeight.Medium), color = sideInk, maxLines = 1)
        }
    }
}

// ---------- Audioausgang ----------

@Composable
internal fun AudioView(actions: SidebarActions, onBack: () -> Unit) {
    val context = LocalContext.current
    var current by remember { mutableStateOf<BtAudio.Device?>(null) }
    var devices by remember { mutableStateOf(emptyList<BtAudio.Device>()) }
    var btMode by remember { mutableStateOf<Boolean?>(null) }
    var pending by remember { mutableStateOf<String?>(null) }
    var hint by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    fun refresh() {
        current = BtAudio.current(context)
        devices = BtAudio.recent(context)
        if (btMode == null) btMode = current != null
        if (current != null && pending == current?.address) pending = null
    }
    LaunchedEffect(Unit) {
        BtAudio.init(context) { refresh() }
        while (true) { refresh(); delay(1_500) }
    }
    val tvFr = remember { FocusRequester() }
    val btFr = remember { FocusRequester() }
    var focusedOnce by remember { mutableStateOf(false) }
    LaunchedEffect(btMode) {
        if (btMode == null || focusedOnce) return@LaunchedEffect
        repeat(3) { withFrameNanos { } }
        runCatching { (if (btMode == true) btFr else tvFr).requestFocus() }
        focusedOnce = true
    }

    fun connect(d: BtAudio.Device) {
        hint = null
        pending = d.address
        scope.launch {
            if (!BtAudio.enabled(context)) {
                BtAudio.connect(context, d.address) // schaltet Bluetooth ein
                delay(2_500)
            }
            if (!BtAudio.connect(context, d.address)) {
                pending = null
                hint = "Android lässt das Verbinden hier nicht zu"
                actions.openBluetoothPairing()
            } else {
                delay(8_000)
                if (pending == d.address) { pending = null; hint = "${d.name} antwortet nicht" }
            }
        }
    }

    ViewColumn(scroll = true) {
        BackHeader("Audioausgang", onBack = onBack)
        SideList {
            ChoiceRow("TV-Lautsprecher", btMode == false, Modifier.focusRequester(tvFr), icon = { TvIcon(it, Modifier.size(17.dp)) }) {
                btMode = false; pending = null; hint = null
                if (!BtAudio.useTv()) { hint = "Android lässt das Trennen hier nicht zu"; actions.openBluetoothPairing() }
            }
            ChoiceRow("Bluetooth", btMode == true, Modifier.focusRequester(btFr), icon = { BluetoothIcon(it, Modifier.size(17.dp)) }) {
                btMode = true
                if (current == null) devices.firstOrNull()?.let { connect(it) }
            }
        }
        if (btMode == true) {
            if (devices.isNotEmpty()) {
                Text("ZULETZT VERBUNDEN", style = disp(10.5f).copy(letterSpacing = .07.em), color = S.Dim, modifier = Modifier.padding(start = 2.dp, top = 4.dp))
                SideList {
                    devices.forEach { d ->
                        val meta = when {
                            d.connected -> "verbunden"
                            pending == d.address -> "verbindet …"
                            else -> BtAudio.whenText(d.lastSeen)
                        }
                        ChoiceRow(d.name, d.connected, meta = meta) { if (!d.connected) connect(d) }
                    }
                }
            }
            hint?.let { Text(it, style = txt(11f), color = S.Dim, modifier = Modifier.padding(start = 2.dp)) }
            Row(Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.Center) {
                SidePill("Gerät verbinden", { PlusIcon(it, Modifier.size(15.dp)) }) { actions.openBluetoothPairing() }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

/** Kasten wie die Raumliste: außen 24 = Zeilen 16 + Abstand 8. */
@Composable
private fun SideList(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(S.Tile, RoundedCornerShape(24.dp)).border(1.dp, S.Edge, RoundedCornerShape(24.dp)).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) { content() }
}

/** Zeile einer Auswahlliste; die Auswahl ist mit QTileOn hinterlegt. */
@Composable
private fun ChoiceRow(label: String, selected: Boolean, modifier: Modifier = Modifier, meta: String? = null, icon: (@Composable (Color) -> Unit)? = null, onClick: () -> Unit) {
    // Gewählt grün (Schrift #0D1220), gewählt + Fokus grün mit 2-dp-Ring, Fokus allein voll
    Pressable(RoundedCornerShape(16.dp), if (selected) de.jellydroid.launcher.ui.ChoiceGreen else Color.Transparent, onClick, modifier.fillMaxWidth(), fill = true, focusBorder = selected) {
        val fg = if (selected) Color(0xFF0D1220) else sideInk
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            icon?.invoke(fg)
            Text(label, style = disp(13f, if (selected) FontWeight.SemiBold else FontWeight.Medium), color = fg,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (!meta.isNullOrEmpty()) Text(meta, style = txt(11f), color = if (selected) fg.copy(alpha = .7f) else sideDim, maxLines = 1)
        }
    }
}
