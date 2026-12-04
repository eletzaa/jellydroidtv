@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package de.jellydroid.launcher.ui

import android.view.KeyEvent as AKey
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Text
import de.jellydroid.launcher.jellyfin.MediaItem
import de.jellydroid.launcher.jellyfin.SeerrState
import kotlinx.coroutines.delay

/** Suche über die Lupe links in der Leiste: Seerr nach Filmen und Serien durchsuchen. */
class SearchState {
    var open by mutableStateOf(false)
    var query by mutableStateOf("")
    var results by mutableStateOf<List<MediaItem>>(emptyList())
    /** Suchbegriff, zu dem [results] gehören (sonst läuft die Suche noch). */
    var resultsFor by mutableStateOf("")
    var error by mutableStateOf<String?>(null)
    var popup by mutableStateOf(false)
    var filter by mutableIntStateOf(0) // 0 alle, 1 Filme, 2 Serien
    var details by mutableStateOf<MediaItem?>(null)
    val field = FocusRequester()
    val firstHit = FocusRequester()
    val more = FocusRequester()
    val lupe = FocusRequester()

    fun close() {
        open = false; popup = false; query = ""; results = emptyList(); resultsFor = ""; error = null; filter = 0
    }

    val filtered: List<MediaItem>
        get() = when (filter) {
            1 -> results.filter { it.type != "Series" }
            2 -> results.filter { it.type == "Series" }
            else -> results
        }
}

/** Sucht kurz nach der letzten Eingabe. */
@Composable
fun SearchEffects(state: SearchState, seerr: SeerrState) {
    LaunchedEffect(state.query) {
        val q = state.query.trim()
        if (q.isEmpty()) { state.results = emptyList(); state.resultsFor = ""; state.error = null; return@LaunchedEffect }
        delay(350)
        val r = runCatching { seerr.search(q) }
        state.results = r.getOrDefault(emptyList())
        state.error = r.exceptionOrNull()?.let { if (!seerr.isLoggedInNow) "Seerr ist nicht verbunden" else "Seerr nicht erreichbar" }
        state.resultsFor = q
    }
}

private enum class HitStatus(val label: String) { Available("Vorhanden"), Requested("Angefragt"), Missing("＋  Anfragen") }

/** Gleiche Logik wie primaryAction: mit Jellyfin-Kopie wird abgespielt, sonst angefragt. */
private fun statusOf(item: MediaItem) = when {
    !item.isSeerr || item.jellyfinId != null -> HitStatus.Available
    (item.seerrMediaStatus ?: 1) > 1 -> HitStatus.Requested
    else -> HitStatus.Missing
}

@Composable
private fun StatusChip(status: HitStatus, onFocusedRow: Boolean, small: Boolean = false) {
    val light = Pal.light
    val (bg, fg) = when (status) {
        HitStatus.Available -> if (onFocusedRow) Color(0xFF1E7A3A) to Color.White
            else LauncherColors.Ok.copy(alpha = .2f) to (if (light) Color(0xFF1E6B35) else Color(0xFF9BE8AC))
        HitStatus.Requested -> if (onFocusedRow) Color(0xFF9A5B00) to Color.White
            else Color(0xFFFFC86E).copy(alpha = .2f) to (if (light) Color(0xFF7A4700) else Color(0xFFFFD08A))
        HitStatus.Missing -> if (onFocusedRow) InkInverse to Ink else Ink.copy(alpha = .12f) to Ink
    }
    Box(Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = if (small) 9.dp else 11.dp, vertical = if (small) 3.dp else 4.dp)) {
        Text(status.label, style = LauncherType.Tile.copy(fontSize = if (small) 11.sp else 12.sp), color = fg)
    }
}

private fun MediaItem.kindLine() = listOfNotNull(if (type == "Series") "Serie" else "Film", year?.toString()).joinToString(" · ")

/** Die drei besten Treffer unter dem Suchfeld, darunter „Mehr anzeigen“. */
@Composable
fun SearchDropdown(state: SearchState, modifier: Modifier = Modifier) {
    val visible = state.open && state.query.isNotBlank() && !state.popup
    // Nach dem Popup wieder auf „Mehr anzeigen“
    var wasPopup by remember { mutableStateOf(false) }
    LaunchedEffect(state.popup) {
        if (state.popup) wasPopup = true
        else if (wasPopup && state.open) { wasPopup = false; delay(120); runCatching { state.more.requestFocus() } }
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(200)) + scaleIn(tween(260), initialScale = .97f, transformOrigin = TransformOrigin(0f, 0f)),
        exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = .98f, transformOrigin = TransformOrigin(0f, 0f)),
    ) {
        // Konzentrisch: außen 24 = innen 16 + Abstand 8
        val shape = RoundedCornerShape(24.dp)
        val q = state.query.trim()
        val top = state.results.take(3)
        Column(
            Modifier
                .width(560.dp)
                .shadow(24.dp, shape, ambientColor = ShadowColor, spotColor = ShadowColor)
                .clip(shape)
                .background(Surface)
                .border(1.dp, Ink.copy(alpha = .16f), shape)
                .padding(8.dp)
                // links/rechts bleiben im Dropdown, nach unten geht es nicht weiter
                .onPreviewKeyEvent { e ->
                    e.type == KeyEventType.KeyDown && e.nativeKeyEvent.keyCode in setOf(AKey.KEYCODE_DPAD_LEFT, AKey.KEYCODE_DPAD_RIGHT)
                },
        ) {
            when {
                state.error != null && state.resultsFor == q -> Info(state.error!!)
                state.resultsFor != q && top.isEmpty() -> Info("Suche …")
                top.isEmpty() -> Info("Nichts gefunden für „$q“")
                else -> {
                    top.forEachIndexed { i, item ->
                        HitRow(
                            item, q,
                            onClick = { state.details = item },
                            modifier = Modifier
                                .then(if (i == 0) Modifier.focusRequester(state.firstHit) else Modifier)
                                .then(if (i == 0) Modifier.focusProperties { up = state.field } else Modifier)
                                .then(if (i == top.lastIndex && state.results.size <= 3) Modifier.focusProperties { down = FocusRequester.Cancel } else Modifier),
                        )
                    }
                    if (state.results.size > 3) {
                        Spacer(Modifier.height(8.dp))
                        MoreButton(
                            "Mehr anzeigen   ${state.results.size}",
                            onClick = { state.filter = 0; state.popup = true },
                            modifier = Modifier.focusRequester(state.more).focusProperties { down = FocusRequester.Cancel },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (focused) Ink else Ink.copy(alpha = .12f))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = LauncherType.Tab.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold), color = if (focused) InkInverse else Ink)
    }
}

@Composable
private fun Info(text: String) {
    Text(text, style = LauncherType.Tab, color = Ink.copy(alpha = .65f), modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp))
}

@Composable
private fun HitRow(item: MediaItem, query: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (focused) Ink else Color.Transparent)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val tShape = RoundedCornerShape(8.dp)
        Box(Modifier.width(96.dp).height(54.dp).clip(tShape).background(TilePlaceholder).border(1.dp, Ink.copy(alpha = .12f), tShape)) {
            de.jellydroid.launcher.jellyfin.RemoteImage(item.landscapeImage, Modifier.fillMaxSize())
        }
        Column(Modifier.weight(1f)) {
            val c = if (focused) InkInverse else Ink
            Text(highlight(item.title, query), style = LauncherType.Tab.copy(fontWeight = FontWeight.SemiBold), color = c, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.kindLine(), style = LauncherType.Body.copy(fontSize = 12.sp, lineHeight = 16.sp), color = c.copy(alpha = .6f))
        }
        StatusChip(statusOf(item), onFocusedRow = focused)
    }
}

/** Unterstreicht den gesuchten Teil im Titel. */
private fun highlight(title: String, q: String): androidx.compose.ui.text.AnnotatedString {
    val i = title.indexOf(q, ignoreCase = true)
    return androidx.compose.ui.text.buildAnnotatedString {
        append(title)
        if (q.isNotEmpty() && i >= 0) addStyle(
            androidx.compose.ui.text.SpanStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline), i, i + q.length,
        )
    }
}

/** Eingabefeld in der Leiste (erscheint, wenn die Tabs ausgeblendet sind). */
@Composable
fun SearchField(state: SearchState, onFocused: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val keyboard = LocalSoftwareKeyboardController.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    LaunchedEffect(focused) { onFocused(focused) }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).padding(horizontal = 4.dp), contentAlignment = Alignment.CenterStart) {
            if (state.query.isEmpty()) Text("Filme und Serien", style = LauncherType.Tab.copy(fontSize = 16.sp), color = Ink.copy(alpha = .5f))
            BasicTextField(
                value = state.query,
                onValueChange = { state.query = it },
                singleLine = true,
                interactionSource = interaction,
                textStyle = LauncherType.Tab.copy(fontSize = 16.sp, color = Ink),
                cursorBrush = SolidColor(Ink),
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    keyboard?.hide()
                    if (state.results.isNotEmpty()) runCatching { state.firstHit.requestFocus() }
                }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(state.field)
                    .focusProperties { down = if (state.results.isNotEmpty() && state.resultsFor == state.query.trim()) state.firstHit else FocusRequester.Cancel },
            )
        }
        if (state.query.isNotEmpty()) {
            val ci = remember { MutableInteractionSource() }
            val cf by ci.collectIsFocusedAsState()
            Box(
                Modifier
                    .padding(end = 2.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (cf) Ink else Ink.copy(alpha = .16f))
                    .clickable(interactionSource = ci, indication = null) { state.query = ""; runCatching { state.field.requestFocus() } },
                contentAlignment = Alignment.Center,
            ) { CloseIcon(if (cf) InkInverse else Ink, Modifier.size(11.dp)) }
        }
    }
}

/** Alle Treffer mit Suchfeld und Filter (Alle, Filme, Serien). */
@Composable
fun SearchPopup(state: SearchState) {
    Dialog(onDismissRequest = { state.popup = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val firstTile = remember { FocusRequester() }
        LaunchedEffect(Unit) { delay(120); runCatching { firstTile.requestFocus() } }
        Box(Modifier.fillMaxSize().background(Color(0x99000000)), contentAlignment = Alignment.Center) {
            // Bei 24 dp Abstand wirken die Inhalte nicht mehr verschachtelt: kein konzentrischer Radius
            val shape = RoundedCornerShape(26.dp)
            Box(
                Modifier
                    .width(860.dp)
                    .height(476.dp)
                    .clip(shape)
                    .background(Surface)
                    .border(1.dp, Ink.copy(alpha = .18f), shape),
            ) {
                Column(Modifier.fillMaxSize().padding(top = 24.dp)) {
                    PopupField(state, Modifier.padding(start = 24.dp, end = 24.dp + 52.dp))
                    Spacer(Modifier.height(14.dp))
                    val n = listOf(state.results.size, state.results.count { it.type != "Series" }, state.results.count { it.type == "Series" })
                    Row(Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Alle", "Filme", "Serien").forEachIndexed { i, label ->
                            FilterChip("$label  ${n[i]}", selected = state.filter == i, onClick = { state.filter = i })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val items = state.filtered
                    if (items.isEmpty()) {
                        Box(Modifier.padding(horizontal = 24.dp)) { Info(if (state.resultsFor != state.query.trim()) "Suche …" else "Nichts gefunden") }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            // Der Ausschnitt reicht bis 6 dp an den Rand, die Kacheln stehen bei 24 dp.
                            // So passt die vergrößerte Kachel ganz hinein.
                            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 48.dp),
                            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp).fadeBottomEdge(),
                        ) {
                            itemsIndexed(items, key = { _, it -> it.id }) { i, item ->
                                GridTile(item, onClick = { state.details = item }, modifier = if (i == 0) Modifier.focusRequester(firstTile) else Modifier)
                            }
                        }
                    }
                }
                CloseButton({ state.popup = false }, Modifier.align(Alignment.TopEnd).padding(top = 24.dp, end = 24.dp))
            }
        }
    }
}

@Composable
private fun PopupField(state: SearchState, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val keyboard = LocalSoftwareKeyboardController.current
    val shape = RoundedCornerShape(50)
    Row(
        modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(shape)
            .background(Ink.copy(alpha = if (focused) .13f else .08f))
            .border(if (focused) 2.dp else 1.dp, Ink.copy(alpha = if (focused) .9f else .2f), shape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SearchIcon(Ink.copy(alpha = .7f), Modifier.size(17.dp))
        BasicTextField(
            value = state.query,
            onValueChange = { state.query = it },
            singleLine = true,
            interactionSource = interaction,
            textStyle = LauncherType.Tab.copy(fontSize = 17.sp, color = Ink),
            cursorBrush = SolidColor(Ink),
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val bg = when { focused -> Ink; selected -> Ink.copy(alpha = .24f); else -> Ink.copy(alpha = .08f) }
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(text, style = LauncherType.Tile.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium), color = if (focused) InkInverse else Ink)
    }
}

@Composable
private fun GridTile(item: MediaItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) 1.07f else 1f, appleSpring(), label = "grid")
    val shape = RoundedCornerShape(16.dp)
    // Beim Fokus die ganze Kachel samt Titel (und der Ausblendung darunter) ins Bild holen,
    // sonst bleibt in der untersten Reihe der Titel abgeschnitten.
    val bring = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val density = androidx.compose.ui.platform.LocalDensity.current
    var h by remember { mutableIntStateOf(0) }
    var w by remember { mutableIntStateOf(0) }
    LaunchedEffect(focused) {
        if (focused) {
            delay(30)
            val extra = with(density) { 44.dp.toPx() }
            bring.bringIntoView(androidx.compose.ui.geometry.Rect(0f, 0f, w.toFloat(), h + extra))
        }
    }
    Column(
        modifier
            .onSizeChanged { w = it.width; h = it.height }
            .then(Modifier.bringIntoViewRequester(bring)),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .shadow(if (focused) 18.dp else 0.dp, shape, ambientColor = ShadowColor, spotColor = ShadowColor)
                .clip(shape)
                .background(TilePlaceholder)
                .border(if (focused) 2.dp else 1.dp, Ink.copy(alpha = if (focused) .95f else .12f), shape)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        ) {
            de.jellydroid.launcher.jellyfin.RemoteImage(item.landscapeImage, Modifier.fillMaxSize())
            val st = statusOf(item)
            if (st != HitStatus.Missing) Box(Modifier.align(Alignment.BottomStart).padding(8.dp)) { StatusChip(st, onFocusedRow = true, small = true) }
        }
        Spacer(Modifier.height(7.dp))
        Text(item.title, style = LauncherType.Tile.copy(fontSize = 12.5.sp), color = Ink.copy(alpha = if (focused) 1f else .85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(item.kindLine(), style = LauncherType.Body.copy(fontSize = 11.sp, lineHeight = 14.sp), color = Ink.copy(alpha = .55f), maxLines = 1)
    }
}

/** Unten weich ausblenden (Raster im Popup). */
private fun Modifier.fadeBottomEdge(): Modifier = this
    .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .then(Modifier.drawWithFade())

private fun Modifier.drawWithFade(): Modifier = this.drawWithContent {
    drawContent()
    val h = 40.dp.toPx()
    drawRect(
        brush = androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Black, Color.Transparent), startY = size.height - h, endY = size.height),
        topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - h),
        size = androidx.compose.ui.geometry.Size(size.width, h),
        blendMode = androidx.compose.ui.graphics.BlendMode.DstIn,
    )
}
