package de.jellydroid.launcher

import de.jellydroid.launcher.home.mutedByTvOff
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReceiverPowerTest {
    @Test fun stummKurzVorOderNachDemAusschalten() {
        assertTrue(mutedByTvOff(100_000, 101_600))
        assertTrue(mutedByTvOff(102_000, 101_600))
    }

    @Test fun selbstStummGeschaltetBleibt() {
        assertFalse(mutedByTvOff(100_000, 160_000))
        assertFalse(mutedByTvOff(0, 101_600))
        assertFalse(mutedByTvOff(100_000, 0))
    }
}
