package de.jellydroid.launcher

import de.jellydroid.launcher.home.HaEntity
import de.jellydroid.launcher.home.receiverLevel
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReceiverVolumeTest {
    private fun receiver(attrs: String, state: String = "on") = HaEntity("media_player.receiver", state, JSONObject(attrs))

    @Test fun volumeOfTheReceiverOnTheTvInput() {
        assertEquals(52, receiverLevel(receiver("""{"source":"TV","volume_level":0.52,"is_volume_muted":false}"""), "tv")?.percent)
        assertTrue(receiverLevel(receiver("""{"source":"TV","volume_level":0.3,"is_volume_muted":true}"""), "TV")!!.muted)
    }

    @Test fun otherwiseTheTvCounts() {
        assertNull(receiverLevel(null, "TV"))
        assertNull(receiverLevel(receiver("""{"source":"Phono","volume_level":0.5}"""), "TV"))
        assertNull(receiverLevel(receiver("""{"source":"TV","volume_level":0.5}"""), ""))
        assertNull(receiverLevel(receiver("""{"source":"TV","volume_level":0.5}""", "off"), "TV"))
        assertNull(receiverLevel(receiver("""{"source":"TV"}"""), "TV"))
        assertNull(receiverLevel(receiver("""{"source":"TV","volume_level":null}"""), "TV"))
    }
}
