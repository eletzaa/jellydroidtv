package de.jellydroid.launcher.glass

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.max

/** Heller Standard-Hintergrund: helles Grau mit warmem Licht links und kühlem Ton rechts. */
fun paintGlowLight(width: Int, height: Int): Bitmap {
    val w = max(width, 2)
    val h = max(height, 2)
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val wf = w.toFloat()
    val hf = h.toFloat()
    p.shader = LinearGradient(0f, 0f, wf, 0f,
        // etwas gedämpfter als reines Weiß, damit der Bildschirm nicht blendet
        intArrayOf(0xFFDCD6CC.toInt(), 0xFFCFD3D7.toInt(), 0xFFC2CAD1.toInt(), 0xFFB4BEC8.toInt()),
        floatArrayOf(0f, .35f, .65f, 1f), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, wf, hf, p)
    p.shader = RadialGradient(wf * .04f, hf * .6f, wf * .45f,
        intArrayOf(0x88F6F0E6.toInt(), 0x33F2E6D4, 0x00FFFFFF), floatArrayOf(0f, .5f, 1f), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, wf, hf, p)
    return bmp
}

/** Dunkler Standard-Hintergrund ohne Bilddaten (Apps-Tab und solange nichts geladen ist). */
fun paintGlow(width: Int, height: Int): Bitmap {
    val w = max(width, 2)
    val h = max(height, 2)
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val wf = w.toFloat()
    val hf = h.toFloat()
    // Vorlage von Elias: warmer Lichtschein links, über Petrol-Grau ins Nachtblau rechts, feine Körnung
    p.shader = LinearGradient(0f, 0f, wf, 0f,
        intArrayOf(0xFF3A464C.toInt(), 0xFF2A3C46.toInt(), 0xFF1A2A35.toInt(), 0xFF0D151D.toInt()),
        floatArrayOf(0f, .35f, .65f, 1f), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, wf, hf, p)
    p.shader = RadialGradient(wf * .04f, hf * .6f, wf * .42f,
        intArrayOf(0xB3D2C8B8.toInt(), 0x66788C92, 0x1A4A6470, 0x00000000),
        floatArrayOf(0f, .4f, .75f, 1f), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, wf, hf, p)
    // leicht abdunkeln, damit weiße Schrift überall gut lesbar bleibt
    p.shader = null
    p.color = 0x40000000
    c.drawRect(0f, 0f, wf, hf, p)
    // Körnung
    val rnd = java.util.Random(7)
    val px = IntArray(w)
    for (y in 0 until h) {
        bmp.getPixels(px, 0, w, 0, y, w, 1)
        for (x in 0 until w) {
            val n = rnd.nextInt(13) - 6
            val col = px[x]
            val r = ((col shr 16 and 0xFF) + n).coerceIn(0, 255)
            val g = ((col shr 8 and 0xFF) + n).coerceIn(0, 255)
            val b = ((col and 0xFF) + n).coerceIn(0, 255)
            px[x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
        bmp.setPixels(px, 0, w, 0, y, w, 1)
    }
    return bmp
}
