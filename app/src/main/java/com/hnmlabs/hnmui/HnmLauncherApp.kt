package com.hnmlabs.hnmui

import android.app.Application
import android.content.ComponentCallbacks2
import com.hnmlabs.hnmui.core.formfactor.LauncherFeatureFlags
import com.hnmlabs.hnmui.data.HomeLayoutRepository
import com.hnmlabs.hnmui.data.InstalledAppsRepository
import com.hnmlabs.hnmui.ui.components.SquircleShape
import com.hnmlabs.hnmui.widget.LauncherWidgetHostManager

/**
 * HNMUI uygulama sınıfı, hafif manuel bağımlılık konteyneri (DI) ve 4GB RAM
 * sistem bellek baskısı (onTrimMemory / onLowMemory) dinleyicisi.
 */
class HnmLauncherApp : Application() {

    val featureFlags = LauncherFeatureFlags(
        enableTabletLayout = true
    )

    var hasAutoPromptedDefaultRole: Boolean = false

    lateinit var installedAppsRepository: InstalledAppsRepository
        private set

    lateinit var homeLayoutRepository: HomeLayoutRepository
        private set

    lateinit var widgetHostManager: LauncherWidgetHostManager
        private set

    override fun onCreate() {
        super.onCreate()
        installedAppsRepository = InstalledAppsRepository(this)
        homeLayoutRepository = HomeLayoutRepository(this)
        widgetHostManager = LauncherWidgetHostManager(this)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (::installedAppsRepository.isInitialized) {
            installedAppsRepository.onSystemTrimMemory(level)
        }
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            SquircleShape.clearAllCaches()
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        if (::installedAppsRepository.isInitialized) {
            installedAppsRepository.trimToActiveKeys()
        }
        SquircleShape.clearAllCaches()
    }
}
