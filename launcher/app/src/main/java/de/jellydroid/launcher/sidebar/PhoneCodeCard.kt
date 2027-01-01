package de.jellydroid.launcher.sidebar

import android.view.KeyEvent as AKey
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import de.jellydroid.launcher.phone.PairGate
import de.jellydroid.launcher.ui.DisplayFont
import de.jellydroid.launcher.ui.TextFont
import de.jellydroid.launcher.ui.bleed

/** Card at the top right with the code when a phone wants to connect. Dimensions like [DoorbellCard]. */
@Composable
fun PhoneCodeCard(hint: PairGate.Hint, onClose: () -> Unit) {
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { first.requestFocus() }
        kotlinx.coroutines.delay((hint.until - System.currentTimeMillis()).coerceAtLeast(0))
        onClose()
    }
    val shape = RoundedCornerShape(32.dp)
    Column(
        Modifier
            .padding(19.dp)
            .width(260.dp)
            .clip(shape)
            .background(Color(0xF2161A26))
            .border(1.dp, Color(0x29FFFFFF), shape)
            .onPreviewKeyEvent { e ->
                val c = e.nativeKeyEvent.keyCode
                if (c == AKey.KEYCODE_BACK || c == AKey.KEYCODE_ESCAPE) { if (e.type == KeyEventType.KeyUp) onClose(); true } else false
            }
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text("Handy verbinden", style = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp), color = Color(0xFFF4F6FB))
            Text(hint.phoneName, style = TextStyle(fontFamily = TextFont, fontSize = 11.sp), color = Color(0x9EFFFFFF), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(hint.code, style = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 38.sp, letterSpacing = 5.sp), color = Color(0xFFF4F6FB), maxLines = 1)
        BellButton("Abbrechen", primary = false, Modifier.fillMaxWidth().bleed(4.dp).focusRequester(first), onClose)
    }
}
