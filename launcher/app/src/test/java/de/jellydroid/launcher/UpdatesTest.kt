package de.jellydroid.launcher

import de.jellydroid.launcher.update.Releases
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class UpdatesTest {
    private val list = JSONArray("""[
        {"name":"Jellydroid-V1.9.apk","sha":"a","size":1,"download_url":"u9"},
        {"name":"Jellydroid-V1.32.apk","sha":"b","size":2,"download_url":"u32"},
        {"name":"Jellydroid-V1.33.apk.txt","sha":"c","size":3,"download_url":"x"},
        {"name":"archiv","sha":"d","size":0,"download_url":null}]""")

    @Test fun versions() {
        assertTrue(Releases.compare("1.9", "1.10") < 0); assertEquals(0, Releases.compare("1.31", "1.31")); assertTrue(Releases.compare("2.0", "1.99") > 0)
        assertEquals("1.32", Releases.newest(list, "1.31")!!.version); assertEquals("u32", Releases.newest(list, "1.31")!!.url)
        assertNull(Releases.newest(list, "1.32"))
    }

    @Test fun newFeatures() {
        val tsv = File("../../installer/data/features.tsv").readText()
        assertEquals(listOf("tvname", "profilbild", "airplayvideo"), Releases.news(tsv, "1.28", "1.30").map { it.key })
        assertEquals("launcher", Releases.news(tsv, "1.28", "1.30")[0].page)
    }

    /** Installed versions read the old path, so both files have to match. */
    @Test fun featureListCopy() {
        assertEquals(File("../../installer/data/features.tsv").readText(), File("../../installer/daten/funktionen.tsv").readText())
    }

    /** Like `git hash-object`. */
    @Test fun checksum() {
        val f = File.createTempFile("sha", null).apply { writeText("hello\n"); deleteOnExit() }
        val git = ProcessBuilder("git", "hash-object", f.path).start().inputStream.bufferedReader().readText().trim()
        assertEquals(git, Releases.gitSha(f))
    }
}
