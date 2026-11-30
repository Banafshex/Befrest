package ir.hamrahshare.discovery

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo

const val BEFREST_SERVICE_TYPE = "_befrest._tcp."

data class BefrestDevice(val name: String, val host: String, val port: Int)

class NsdHelper(context: Context) {

    private val nsd = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private val found = LinkedHashMap<String, BefrestDevice>()

    var selfName: String = ""
        private set

    fun register(port: Int, deviceName: String, onRegistered: (String) -> Unit = {}) {
        selfName = deviceName
        val info = NsdServiceInfo().apply {
            serviceName = deviceName
            serviceType = BEFREST_SERVICE_TYPE
            setPort(port)
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(service: NsdServiceInfo) {
                selfName = service.serviceName
                onRegistered(service.serviceName)
            }

            override fun onRegistrationFailed(service: NsdServiceInfo, error: Int) = onRegistered("")
            override fun onServiceUnregistered(service: NsdServiceInfo) {}
            override fun onUnregistrationFailed(service: NsdServiceInfo, error: Int) {}
        }
        registrationListener = listener
        try {
            nsd.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (_: Exception) {
            onRegistered("")
        }
    }

    fun startDiscovery(onUpdate: (List<BefrestDevice>) -> Unit) {
        stopDiscovery()
        found.clear()
        fun emit() = onUpdate(found.values.toList())

        val resolveListener = object : NsdManager.ResolveListener {
            override fun onResolveFailed(service: NsdServiceInfo, error: Int) {}

            override fun onServiceResolved(service: NsdServiceInfo) {
                val host = service.host?.hostAddress ?: return
                if (isSelf(service.serviceName)) return
                found[service.serviceName] = BefrestDevice(service.serviceName, host, service.port)
                emit()
            }
        }

        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(type: String) {}
            override fun onDiscoveryStopped(type: String) {}
            override fun onStartDiscoveryFailed(type: String, error: Int) {}
            override fun onStopDiscoveryFailed(type: String, error: Int) {}

            override fun onServiceFound(service: NsdServiceInfo) {
                if (isSelf(service.serviceName)) return
                try {
                    nsd.resolveService(service, resolveListener)
                } catch (_: Exception) {
                }
            }

            override fun onServiceLost(service: NsdServiceInfo) {
                found.remove(service.serviceName)
                emit()
            }
        }
        discoveryListener = listener
        try {
            nsd.discoverServices(BEFREST_SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (_: Exception) {
        }
    }

    fun stopDiscovery() {
        val listener = discoveryListener ?: return
        try {
            nsd.stopServiceDiscovery(listener)
        } catch (_: Exception) {
        }
        discoveryListener = null
    }

    fun unregister() {
        val listener = registrationListener ?: return
        try {
            nsd.unregisterService(listener)
        } catch (_: Exception) {
        }
        registrationListener = null
    }

    private fun isSelf(name: String): Boolean =
        selfName.isNotEmpty() && (name == selfName || name.startsWith("$selfName ") || name.startsWith("$selfName-"))
}
