package de.jellydroid.launcher.ui

import android.content.Context
import android.util.Log
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import de.jellydroid.launcher.R
import java.io.File
import java.io.RandomAccessFile

/**
 * Fonts of the launcher.
 *
 * Default: Inter (res/font/inter_*, SIL Open Font License, license text in assets/licenses/).
 * Custom font: the installer pushes one or more TTF/OTF files of a font family to the TV,
 * SetupImport copies them to filesDir/schrift/. The weight of each file is in its OS/2 table;
 * italic styles are skipped. If a weight is missing, Compose takes the closest one.
 */
object AppFonts {
    private const val TAG = "AppFonts"
    private val EXT = setOf("ttf", "otf")

    private val interDisplay = FontFamily(
        Font(R.font.inter_display_regular, FontWeight.Normal),
        Font(R.font.inter_display_medium, FontWeight.Medium),
        Font(R.font.inter_display_semibold, FontWeight.SemiBold),
        Font(R.font.inter_display_bold, FontWeight.Bold),
    )
    private val interText = FontFamily(
        Font(R.font.inter_text_regular, FontWeight.Normal),
        Font(R.font.inter_text_medium, FontWeight.Medium),
        Font(R.font.inter_text_semibold, FontWeight.SemiBold),
        Font(R.font.inter_text_bold, FontWeight.Bold),
    )

    @Volatile var display: FontFamily = interDisplay; private set
    @Volatile var text: FontFamily = interText; private set
    /** true if a custom font from the installer is active. */
    @Volatile var custom: Boolean = false; private set

    fun dir(context: Context) = File(context.filesDir, "schrift")

    fun isFontFile(f: File) = f.isFile && f.extension.lowercase() in EXT

    fun load(context: Context) {
        val family = runCatching { customFamily(dir(context)) }
            .onFailure { Log.w(TAG, "Custom font not readable", it) }.getOrNull()
        if (family != null) { display = family; text = family; custom = true }
        else { display = interDisplay; text = interText; custom = false }
    }

    private fun customFamily(dir: File): FontFamily? {
        val files = dir.listFiles()?.filter { isFontFile(it) }?.sortedBy { it.name }.orEmpty()
        if (files.isEmpty()) return null
        // One file per weight, upright styles preferred
        val byWeight = LinkedHashMap<Int, File>()
        val infos = files.filter { android.graphics.Typeface.Builder(it).build() != null }
            .mapNotNull { f -> readInfo(f)?.let { f to it } }
        val upright = infos.filter { !it.second.italic }.ifEmpty { infos }
        for ((f, i) in upright) byWeight.putIfAbsent(i.weight, f)
        if (byWeight.isEmpty()) return null
        return FontFamily(byWeight.map { (w, f) -> Font(f, FontWeight(w.coerceIn(1, 1000))) })
    }

    private class Info(val weight: Int, val italic: Boolean)

    /** Reads usWeightClass and fsSelection (italic) from the OS/2 table. Without OS/2: normal, upright. */
    private fun readInfo(f: File): Info? = RandomAccessFile(f, "r").use { r ->
        val tag = r.readInt()
        // 0x00010000 = TrueType, 'OTTO' = CFF, 'true' = old Apple TrueType
        if (tag != 0x00010000 && tag != 0x4F54544F && tag != 0x74727565) return null
        val n = r.readUnsignedShort()
        r.skipBytes(6)
        repeat(n) {
            val t = r.readInt(); r.readInt()
            val off = r.readInt().toLong() and 0xFFFFFFFFL; r.readInt()
            if (t == 0x4F532F32) { // 'OS/2'
                r.seek(off + 4); val weight = r.readUnsignedShort()
                r.seek(off + 62); val sel = r.readUnsignedShort()
                return Info(if (weight in 1..1000) weight else 400, sel and 0x1 != 0)
            }
        }
        Info(400, f.name.contains("italic", ignoreCase = true))
    }
}
