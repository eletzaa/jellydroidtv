package de.jellydroid.launcher.phone

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Base64
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import de.jellydroid.launcher.data.TvName
import org.json.JSONArray
import org.json.JSONObject

/**
 * Kopplung im Installer: er fragt per adb nach QR-Inhalt und Code (installer/launcher-schnittstelle/SCHNITTSTELLE.md).
 * Aufrufen darf nur, wer die Berechtigung DUMP hat, also adb. Antwort: Base64 von JSON als Ergebnis des Broadcasts.
 */
class PairReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val o = JSONObject()
        when (intent.getStringExtra("do")) {
            "open" -> {
                val page = PhoneRemote.openForInstaller()
                val link = page?.let(PhoneRemote::link)
                if (page == null || link == null) o.put("error", "network") else o.put("link", link).put("code", page.code).put("qr", qr(link))
            }
            "close" -> PhoneRemote.closeForInstaller()
            "info" -> Unit
            else -> return
        }
        o.put("name", TvName.get(context))
        o.put("phones", JSONArray(PhoneRemote.phones.map { JSONObject().put("id", it.id).put("name", it.name) }))
        if (isOrderedBroadcast) setResult(1, Base64.encodeToString(o.toString().toByteArray(), Base64.NO_WRAP), null)
    }

    /** QR-Code als Zeilen aus 0 und 1, der Installer zeichnet sie nur noch. */
    private fun qr(text: String): JSONArray {
        val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, mapOf(EncodeHintType.MARGIN to 0))
        return JSONArray((0 until m.height).map { y -> (0 until m.width).joinToString("") { x -> if (m.get(x, y)) "1" else "0" } })
    }
}
