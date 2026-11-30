package ir.hamrahshare.net

import java.net.InetAddress
import java.net.NetworkInterface
import java.util.Collections

fun localIp(): String {
    try {
        val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
        for (ni in interfaces) {
            val addresses = Collections.list(ni.inetAddresses)
            for (a in addresses) {
                val host = a.hostAddress ?: continue
                if (!a.isLoopbackAddress && !host.contains(':')) return host
            }
        }
    } catch (_: Exception) {
    }
    return "0.0.0.0"
}

fun formatSize(bytes: Long): String = when {
    bytes >= 1024 * 1024 -> "%.1f MB".format(bytes / 1024.0 / 1024.0)
    bytes >= 1024 -> "%d KB".format(bytes / 1024)
    else -> "$bytes B"
}
