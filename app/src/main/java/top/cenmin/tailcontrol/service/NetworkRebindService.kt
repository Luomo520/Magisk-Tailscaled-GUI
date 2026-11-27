package top.cenmin.tailcontrol.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.os.IBinder
import androidx.core.app.NotificationCompat
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import top.cenmin.tailcontrol.R
import top.cenmin.tailcontrol.core.data.TailscaleRepository
import javax.inject.Inject

@AndroidEntryPoint
class NetworkRebindService : Service() {

    companion object {
        const val CHANNEL_ID = "TAILCONTROL_NETWORK_REBIND"
        const val NOTIFICATION_ID = 3002
        private const val REBIND_DEBOUNCE_MS = 300L
    }

    @Inject lateinit var tailRepo: TailscaleRepository

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val rebindMutex = Mutex()
    private val networkChanges = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private var rebindJob: Job? = null
    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var initialNetworkObserved = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())

        rebindJob = serviceScope.launch {
            networkChanges
                .asSharedFlow()
                .debounce(REBIND_DEBOUNCE_MS)
                .collect {
                    rebindMutex.withLock {
                        tailRepo.debugRebind()
                    }
                }
        }
        registerNetworkCallback()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    private fun registerNetworkCallback() {
        val manager = getSystemService(ConnectivityManager::class.java)
        connectivityManager = manager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (!initialNetworkObserved) {
                    initialNetworkObserved = true
                    return
                }
                networkChanges.tryEmit(Unit)
            }
        }
        networkCallback = callback
        runCatching { manager.registerDefaultNetworkCallback(callback) }
            .onFailure { Timber.w(it, "Unable to monitor the default network") }
    }

    override fun onDestroy() {
        networkCallback?.let { callback ->
            runCatching { connectivityManager?.unregisterNetworkCallback(callback) }
        }
        networkCallback = null
        connectivityManager = null
        rebindJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                getString(R.string.network_rebind_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    private fun buildNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.stat_sys_warning)
        .setContentTitle(getString(R.string.network_rebind_notification_title))
        .setContentText(getString(R.string.network_rebind_notification_text))
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .build()
}
