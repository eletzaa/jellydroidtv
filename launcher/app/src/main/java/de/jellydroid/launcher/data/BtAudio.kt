package de.jellydroid.launcher.data

import android.annotation.SuppressLint
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Audio output of the sidebar (V1.20): TV speakers or a Bluetooth device (A2DP).
 *
 * Android 11 lets normal apps connect via the hidden A2DP call `connect`
 * (reflection, permission BLUETOOTH_ADMIN). From Android 12 on the call needs system rights,
 * then only Android's Bluetooth page is left ([connect] returns false).
 * The launcher itself remembers when a device was last connected ([SeenReceiver]).
 */
@SuppressLint("MissingPermission")
object BtAudio {
    data class Device(val address: String, val name: String, val lastSeen: Long, val connected: Boolean)

    private var a2dp: BluetoothA2dp? = null

    private fun adapter(context: Context): BluetoothAdapter? =
        runCatching { context.getSystemService(BluetoothManager::class.java)?.adapter }.getOrNull()

    /** Gets the A2DP proxy (asynchronously); [onReady] runs as soon as it is available. */
    fun init(context: Context, onReady: () -> Unit = {}) {
        if (a2dp != null) { onReady(); return }
        val ad = adapter(context) ?: return
        runCatching {
            ad.getProfileProxy(context.applicationContext, object : BluetoothProfile.ServiceListener {
                override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) { a2dp = proxy as BluetoothA2dp; onReady() }
                override fun onServiceDisconnected(profile: Int) { a2dp = null }
            }, BluetoothProfile.A2DP)
        }
    }

    fun enabled(context: Context) = runCatching { adapter(context)?.isEnabled == true }.getOrDefault(false)

    private fun connectedRaw(): List<BluetoothDevice> = runCatching { a2dp?.connectedDevices.orEmpty() }.getOrDefault(emptyList())

    /** The currently connected Bluetooth audio device or null (= TV speakers). */
    fun current(context: Context): Device? = connectedRaw().firstOrNull()?.let { d ->
        markSeen(context, d.address)
        Device(d.address, nameOf(d), System.currentTimeMillis(), true)
    }

    /** Paired audio devices, most recently connected first. */
    fun recent(context: Context, limit: Int = 3): List<Device> {
        val ad = adapter(context) ?: return emptyList()
        val connected = connectedRaw().map { it.address }.toSet()
        val seen = seenPrefs(context)
        val bonded = runCatching { ad.bondedDevices.orEmpty() }.getOrDefault(emptySet())
        return bonded.filter { isAudio(it) || it.address in connected }
            .map { Device(it.address, nameOf(it), if (it.address in connected) System.currentTimeMillis() else seen.getLong(it.address, 0L), it.address in connected) }
            .sortedWith(compareByDescending<Device> { it.connected }.thenByDescending { it.lastSeen })
            .take(limit)
    }

    /** Connects [address] and disconnects other audio devices. false = Android does not allow it. */
    fun connect(context: Context, address: String): Boolean {
        val p = a2dp ?: return false
        val ad = adapter(context) ?: return false
        if (!ad.isEnabled) { runCatching { @Suppress("DEPRECATION") ad.enable() }; return false }
        val dev = runCatching { ad.getRemoteDevice(address) }.getOrNull() ?: return false
        connectedRaw().filter { it.address != address }.forEach { call(p, "disconnect", it) }
        return call(p, "connect", dev).also { if (it) markSeen(context, address) }
    }

    /** Back to the TV speakers: disconnect all Bluetooth audio devices. */
    fun useTv(): Boolean {
        val p = a2dp ?: return true
        return connectedRaw().all { call(p, "disconnect", it) }
    }

    private fun call(p: BluetoothA2dp, name: String, d: BluetoothDevice): Boolean = runCatching {
        BluetoothA2dp::class.java.getMethod(name, BluetoothDevice::class.java).invoke(p, d) as? Boolean ?: false
    }.getOrDefault(false)

    private fun nameOf(d: BluetoothDevice) = runCatching { if (android.os.Build.VERSION.SDK_INT >= 30) d.alias ?: d.name else d.name }.getOrNull()?.takeIf { it.isNotBlank() } ?: d.address

    private fun isAudio(d: BluetoothDevice) = runCatching {
        d.bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.AUDIO_VIDEO
    }.getOrDefault(false)

    private fun seenPrefs(context: Context) = context.getSharedPreferences("bt_seen", Context.MODE_PRIVATE)
    fun markSeen(context: Context, address: String) {
        seenPrefs(context).edit().putLong(address, System.currentTimeMillis()).apply()
    }

    /** "heute", "gestern", "vor n Tagen", or empty if unknown. */
    fun whenText(t: Long): String {
        if (t <= 0L) return ""
        val d = ((System.currentTimeMillis() - t) / 86_400_000L).toInt()
        return when { d < 1 -> "heute"; d == 1 -> "gestern"; else -> "vor $d Tagen" }
    }

    /** Remembers every Bluetooth connection (for "Zuletzt verbunden"). */
    class SeenReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != BluetoothDevice.ACTION_ACL_CONNECTED) return
            @Suppress("DEPRECATION")
            val d = intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE) ?: return
            if (isAudio(d)) markSeen(context, d.address)
        }
    }
}
