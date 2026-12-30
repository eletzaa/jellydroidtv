package de.jellydroid.launcher.airplay

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Laufendes AirPlay-Video. Wird nur vom Hauptthread geändert. */
class CastState internal constructor() {
    var title by mutableStateOf(""); internal set
    var positionMs by mutableLongStateOf(0L); internal set
    /** 0 = unbekannt oder live. */
    var durationMs by mutableLongStateOf(0L); internal set
    var playing by mutableStateOf(true); internal set
    var loading by mutableStateOf(true); internal set
    var failed by mutableStateOf(false); internal set
    var aspect by mutableFloatStateOf(16f / 9f); internal set
}

/** Zustand für die Vollbild-Ansicht (nur im Prozess ":airplay", nur vom Hauptthread ändern). */
object AirPlayState {
    var running by mutableStateOf(false)
    var connected by mutableStateOf(false)
    var mirroring by mutableStateOf(false)
    var pin by mutableStateOf<String?>(null)
    var aspect by mutableStateOf(16f / 9f)
    @Volatile var screenVisible = false
    /** Video, das der Fernseher selbst abspielt (null = keins). */
    var cast by mutableStateOf<CastState?>(null)
    @Volatile var castVisible = false

    fun reset() {
        connected = false; mirroring = false; pin = null
    }
}
