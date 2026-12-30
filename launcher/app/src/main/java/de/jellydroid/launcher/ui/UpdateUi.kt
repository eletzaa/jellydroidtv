package de.jellydroid.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Text
import de.jellydroid.launcher.phone.PhoneCommands
import de.jellydroid.launcher.update.Feature
import de.jellydroid.launcher.update.Features
import de.jellydroid.launcher.update.Field
import de.jellydroid.launcher.update.Phase
import de.jellydroid.launcher.update.Updates

private fun installLabel() = when (Updates.phase) {
    Phase.LOADING -> "Wird geladen · ${Updates.percent} %"
    Phase.INSTALLING -> "Wird installiert"
    Phase.CHECKING -> "Suche …"
    else -> "Jetzt aktualisieren"
}

@Composable
private fun News() = Updates.release?.news.orEmpty().forEach {
    Text(it.name, style = LauncherType.Body.copy(fontSize = 15.sp, lineHeight = 22.sp), color = Ink, modifier = Modifier.padding(vertical = 3.dp))
}

@Composable
private fun UpdateError(modifier: Modifier = Modifier) = Updates.error?.let {
    Text(it, style = LauncherType.Body, color = InkDim, modifier = modifier.padding(top = 4.dp, bottom = 8.dp))
}

/** Hinweis beim Start des Launchers, einmal je Version. */
@Composable
fun UpdateDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val version = remember { Updates.release?.version } ?: return
    val fr = remember { FocusRequester() }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        LaunchedEffect(Unit) { repeat(4) { withFrameNanos { }; runCatching { fr.requestFocus() } } }
        Box(Modifier.fillMaxSize().background(Color(0x99000000)), contentAlignment = Alignment.Center) {
            val shape = RoundedCornerShape(32.dp)
            Column(Modifier.width(560.dp).clip(shape).background(Surface).border(1.dp, Ink.copy(alpha = .18f), shape).padding(24.dp)) {
                Text("Jellydroid V$version ist da", style = LauncherType.Headline.copy(fontSize = 22.sp, lineHeight = 28.sp), color = Ink)
                Spacer(Modifier.height(10.dp))
                News()
                UpdateError()
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillButton(installLabel(), true, { Updates.install(context) }, Modifier.focusRequester(fr))
                    if (Updates.phase == Phase.IDLE || Updates.phase == Phase.CONFIRM) PillButton("Später", false, onDismiss)
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) = RowFrame(focused = false) {
    Text(label, style = RowLabel, color = Ink, modifier = Modifier.weight(1f))
    Text(value, style = RowLabel, color = InkDim, modifier = Modifier.padding(end = 12.dp))
}

/** Untermenü Updates: Version, Neuerungen, Installation und was noch einzurichten ist. */
@Composable
internal fun UpdatePage(fr: FocusRequester, onBack: () -> Unit, onSetup: () -> Unit) {
    val context = LocalContext.current
    val open = remember { Features.open(context).size }
    val r = Updates.release
    PageHeader("Updates", onBack, ok = null)
    Section("Version")
    InfoRow("Installiert", "V" + PhoneCommands.version(context) + if (Updates.upToDate) " · aktuell" else "")
    if (r != null) {
        InfoRow("Verfügbar", "V" + r.version)
        if (r.news.isNotEmpty()) { Section("Neu in V${r.version}"); News(); Spacer(Modifier.height(14.dp)) }
    }
    UpdateError(Modifier.padding(start = 20.dp))
    // Ein Knopf für Suchen und Installieren, damit der Fokus beim Wechsel bleibt
    ConfigButton(
        when { r != null || Updates.phase != Phase.IDLE -> installLabel(); else -> "Nach Updates suchen" },
        primary = r != null, modifier = Modifier.focusRequester(fr),
    ) { if (r != null) Updates.install(context) else Updates.check(context) }
    if (open > 0) {
        Section("Einrichtung")
        NavRow("Noch nicht eingerichtet", if (open == 1) "1 Funktion" else "$open Funktionen", onClick = onSetup)
    }
}

/**
 * Funktionen einrichten. [keys] bleibt fest, solange die Konfiguration offen ist: fertig Eingerichtetes verschwindet
 * nicht unter dem Fokus. [installed] = Version, wenn der Launcher sich gerade selbst aktualisiert hat.
 */
@Composable
internal fun SetupPage(keys: List<String>, installed: String?, fr: FocusRequester, onBack: () -> Unit, onPage: (String) -> Unit) {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { de.jellydroid.launcher.home.HomeAssistant.start(context) }
    @Suppress("UNUSED_EXPRESSION") tick
    if (installed != null) Text("V$installed ist installiert", style = LauncherType.Headline.copy(fontSize = 28.sp), color = Ink)
    else PageHeader("Funktionen einrichten", onBack, ok = null)
    val shown = Features.all(context).filter { it.key in keys }
    shown.forEachIndexed { i, f -> key(f.key) { FeatureRows(f, if (i == 0) fr else null, { tick++ }, onPage) } }
    Spacer(Modifier.height(16.dp))
    ConfigButton("Fertig", primary = true, modifier = if (shown.isEmpty()) Modifier.focusRequester(fr) else Modifier, onClick = onBack)
}

@Composable
private fun FeatureRows(f: Feature, first: FocusRequester?, onChange: () -> Unit, onPage: (String) -> Unit) {
    val context = LocalContext.current
    fun changed() { Features.changed(context, f.key); onChange() }
    Section(f.name)
    f.fields.forEachIndexed { i, x ->
        val m = if (i == 0 && first != null) Modifier.focusRequester(first) else Modifier
        key(x.id) {
            when (x) {
                is Field.Toggle -> ToggleRow(x.label, x.on, m) { x.set(it); changed() }
                is Field.Choice -> DropdownRow("fn_${f.key}_${x.id}", x.label, x.options.map { it.second }, x.options.indexOfFirst { it.first == x.current }, m) { n -> x.set(x.options[n].first); changed() }
                is Field.Text -> {
                    var v by remember { mutableStateOf(x.value) }
                    TextInput(x.label, v, { v = it }, modifier = m, keyboard = KeyboardType.Text)
                    ConfigButton("Übernehmen") { x.set(v); changed() }
                }
                is Field.Login -> NavRow(x.label, "", m) { onPage("ha") }
                is Field.OnTv -> if (x.page.isEmpty()) Box(m) { Column { MenuKeyRow { Features.changed(context, f.key) } } } else NavRow(x.label, "", m) { onPage(x.page) }
            }
        }
    }
}
