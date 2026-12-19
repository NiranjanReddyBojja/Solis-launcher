package com.solis.launcher

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.solis.launcher.data.AppRepository
import com.solis.launcher.data.DataStoreManager
import com.solis.launcher.system.IntentResolver
import com.solis.launcher.system.LauncherRoleHelper
import com.solis.launcher.system.LockscreenQuoteWriter
import com.solis.launcher.system.PackageChangeReceiver
import com.solis.launcher.system.UsageAccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SolisApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this).also { it.start() }
    }
}

/**
 * Manual dependency graph. Small enough that a DI framework would cost more than it saves.
 * Everything here lives for the whole process, which for a launcher is effectively forever.
 */
class AppContainer(private val app: Application) {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val dataStore = DataStoreManager(app)
    val appRepository = AppRepository(app)
    val intentResolver = IntentResolver(app)
    val roleHelper = LauncherRoleHelper(app)
    val lockscreenWriter = LockscreenQuoteWriter(app)
    val usageAccess = UsageAccess(app)

    private val packageReceiver = PackageChangeReceiver { action, packageName ->
        appScope.launch {
            appRepository.refresh()
            if (action == Intent.ACTION_PACKAGE_REMOVED && packageName != null) {
                dataStore.forgetPackage(packageName)
            }
        }
    }

    fun start() {
        packageReceiver.register(app)
        appRepository.watch { appScope.launch { appRepository.refresh() } }
        // After a reboot the launcher can start before the user unlocks, when only
        // direct-boot apps are visible. Read the list again once the phone is unlocked.
        ContextCompat.registerReceiver(
            app,
            object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    appScope.launch { appRepository.refresh() }
                }
            },
            IntentFilter(Intent.ACTION_USER_UNLOCKED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        appScope.launch { appRepository.refresh() }
    }
}
