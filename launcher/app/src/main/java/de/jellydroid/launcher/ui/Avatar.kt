package de.jellydroid.launcher.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import de.jellydroid.launcher.jellyfin.ProfileImage
import kotlinx.coroutines.delay

/**
 * Profilbild aus Jellyfin (Leiste und Sidebar). Solange es sichtbar ist, wird jede Minute geprüft, ob es sich
 * dort geändert hat, dazu bei jedem Zurückkehren und nach dem Anmelden.
 */
@Composable
fun rememberAvatar(context: Context): ImageBitmap? {
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) { ProfileImage.sync(context); delay(60_000) }
        }
    }
    return ProfileImage.image
}
