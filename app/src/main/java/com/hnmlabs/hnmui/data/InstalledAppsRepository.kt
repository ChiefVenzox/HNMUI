package com.hnmlabs.hnmui.data

import android.content.ComponentCallbacks2
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.drawable.Drawable
import android.os.Process
import android.os.SystemClock
import android.os.UserHandle
import android.os.UserManager
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.hnmlabs.hnmui.core.system.DevicePerformanceAdvisor
import com.hnmlabs.hnmui.model.AppCategory
import com.hnmlabs.hnmui.model.AppComponentKey
import com.hnmlabs.hnmui.model.AppItem
import com.hnmlabs.hnmui.model.AppShortcutItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.text.Collator
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.cos
import kotlin.math.sin

/**
 * Yüklü tüm başlatılabilir uygulamaları, RAM-duyarlı ikon önbelleğini ve kısayolları yönetir.
 *
 * 4GB RAM & 60Hz Optimizasyonu (Redmi Note 10 M2101K7AG vd.):
 * - Sabit 512 adetlik ~58 MB önbellek yerine donanım RAM'ine göre bayt-sınırlı (4GB RAM'de maks 8 MB)
 *   ve yoğunluk uyumlu (123px -> %46 daha düşük bellek) doku önbelleği kullanır.
 * - Soğuk açılışta 250+ uygulamanın tamamını GPU'ya yükleyip takılma yaratmak yerine yalnızca
 *   aktif Ana Ekran + Dock ikonlarını öncelikli ısıtır; Arşiv ikonlarını talep anında yükler.
 * - Android sistem bellek baskısı sinyallerine (onTrimMemory) ve uygulama içi HNM Optimizer'a yanıt verir.
 */
class InstalledAppsRepository(
    private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshMutex = Mutex()
    private val refreshRequested = AtomicBoolean(false)
    private val lastRefreshCompletedAtMs = AtomicLong(0L)

    val hardwareMemoryProfile: DevicePerformanceAdvisor.HardwareMemoryProfile =
        DevicePerformanceAdvisor.inspectHardwareMemory(context)

    private val targetIconPx: Int = hardwareMemoryProfile.iconBitmapPx

    @Volatile
    private var prewarmJob: Job? = null

    @Volatile
    private var priorityHomeKeys: Set<String> = emptySet()

    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)
    private val packageManager = context.packageManager

    // KB cinsinden bayt-duyarlı önbellek (4GB RAM cihazlarda 8 MB tavanı asla aşmaz)
    private val iconCache = object : LruCache<String, ImageBitmap>(hardwareMemoryProfile.iconCacheMaxKb) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return ((value.width * value.height * 4) / 1024).coerceAtLeast(1)
        }
    }
    private val inFlightIconLoads = ConcurrentHashMap<String, Deferred<ImageBitmap?>>()

    private val _apps = MutableStateFlow<List<AppItem>>(emptyList())
    val apps: StateFlow<List<AppItem>> = _apps.asStateFlow()

    private val appsCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String?, user: UserHandle?) {
            evictIconsForPackage(packageName)
            refreshAppsAsync(force = true)
        }

        override fun onPackageAdded(packageName: String?, user: UserHandle?) {
            refreshAppsAsync(force = true)
        }

        override fun onPackageChanged(packageName: String?, user: UserHandle?) {
            evictIconsForPackage(packageName)
            refreshAppsAsync(force = true)
        }

        override fun onPackagesAvailable(
            packageNames: Array<out String>?,
            user: UserHandle?,
            replacing: Boolean
        ) {
            if (replacing) {
                packageNames?.forEach { evictIconsForPackage(it) }
            }
            refreshAppsAsync(force = true)
        }

        override fun onPackagesUnavailable(
            packageNames: Array<out String>?,
            user: UserHandle?,
            replacing: Boolean
        ) {
            packageNames?.forEach { evictIconsForPackage(it) }
            refreshAppsAsync(force = true)
        }
    }

    init {
        runCatching { launcherApps?.registerCallback(appsCallback) }
        refreshAppsAsync(force = true)
    }

    /**
     * Ana ekran sayfaları ve Dock üzerinde aktif görünen uygulamaların anahtarlarını kaydeder;
     * 4GB RAM modunda bellek budaması yapıldığında bu ikonlar korunarak sıfır yeniden yükleme sağlanır.
     */
    fun updatePriorityHomeKeys(activeKeys: Set<String>) {
        val previous = priorityHomeKeys
        priorityHomeKeys = activeKeys
        if (activeKeys.isNotEmpty() && activeKeys != previous) {
            scope.launch(Dispatchers.Default) {
                activeKeys.forEachIndexed { idx, stableId ->
                    if (iconCache.get(stableId) == null) {
                        val match = _apps.value.firstOrNull { it.key.stableId == stableId }
                        if (match != null) {
                            loadIconIfNeeded(match.key)
                        }
                    }
                    if (idx % 4 == 3) {
                        yield()
                    }
                }
            }
        }
    }

    fun getPriorityHomeKeys(): Set<String> = priorityHomeKeys

    /**
     * (Önbellekteki ikon adedi, kullanılan bellek KB) çiftini döndürür.
     */
    fun getIconCacheStats(): Pair<Int, Int> {
        val count = synchronized(iconCache) { iconCache.snapshot().size }
        val usedKb = synchronized(iconCache) { iconCache.size() }
        return count to usedKb
    }

    /**
     * Ana ekran ve Dock dışındaki (arka planda bekleyen Uygulama Arşivi vb.) ikon dokularını
     * bellekten tahliye eder; (silinen ikon sayısı, kazanılan KB) döndürür.
     */
    fun trimToActiveKeys(keepKeys: Set<String> = priorityHomeKeys): Pair<Int, Int> {
        val effectiveKeep = if (keepKeys.isEmpty()) {
            setOf(HNM_SETTINGS_KEY.stableId, HNM_OPTIMIZER_KEY.stableId)
        } else {
            keepKeys + HNM_SETTINGS_KEY.stableId + HNM_OPTIMIZER_KEY.stableId
        }
        val beforeKb = synchronized(iconCache) { iconCache.size() }
        val keysSnapshot = synchronized(iconCache) { iconCache.snapshot().keys.toList() }
        var evicted = 0
        for (cachedId in keysSnapshot) {
            if (cachedId !in effectiveKeep) {
                if (iconCache.remove(cachedId) != null) {
                    evicted++
                }
            }
        }
        val afterKb = synchronized(iconCache) { iconCache.size() }
        return evicted to (beforeKb - afterKb).coerceAtLeast(0)
    }

    /**
     * Android işletim sisteminin 4GB RAM bellek baskısı sinyallerine anında uyum sağlar.
     */
    @Suppress("DEPRECATION")
    fun onSystemTrimMemory(level: Int) {
        when {
            level >= ComponentCallbacks2.TRIM_MEMORY_MODERATE ||
                level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL -> {
                prewarmJob?.cancel()
                if (priorityHomeKeys.isNotEmpty()) {
                    trimToActiveKeys(priorityHomeKeys)
                } else {
                    iconCache.trimToSize((iconCache.maxSize() / 4).coerceAtLeast(512))
                }
            }
            level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN ||
                level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW -> {
                if (priorityHomeKeys.isNotEmpty()) {
                    trimToActiveKeys(priorityHomeKeys)
                } else {
                    iconCache.trimToSize((iconCache.maxSize() / 2).coerceAtLeast(1024))
                }
            }
        }
    }

    fun refreshAppsAsync(force: Boolean = true) {
        if (!force && _apps.value.isNotEmpty()) {
            val elapsed = SystemClock.elapsedRealtime() - lastRefreshCompletedAtMs.get()
            if (elapsed in 0L..RESUME_SCAN_THROTTLE_MS) {
                return
            }
        }
        refreshRequested.set(true)
        scope.launch {
            if (!refreshMutex.tryLock()) return@launch
            try {
                while (refreshRequested.getAndSet(false)) {
                    scanAndPublishInstalledApps()
                }
            } finally {
                refreshMutex.unlock()
                if (refreshRequested.get() && refreshMutex.tryLock()) {
                    try {
                        while (refreshRequested.getAndSet(false)) {
                            scanAndPublishInstalledApps()
                        }
                    } finally {
                        refreshMutex.unlock()
                    }
                }
            }
        }
    }

    private fun scanAndPublishInstalledApps() {
        val la = launcherApps ?: return
        val um = userManager
        val profiles = um?.userProfiles?.ifEmpty { listOf(Process.myUserHandle()) }
            ?: listOf(Process.myUserHandle())

        val selfPkg = context.packageName
        val collator = Collator.getInstance(Locale("tr", "TR"))
        val loaded = ArrayList<AppItem>(128)
        val pendingWarmTargets = ArrayList<Pair<String, LauncherActivityInfo>>(128)

        for (profile in profiles) {
            val serial = um?.getSerialNumberForUser(profile) ?: 0L
            val activities: List<LauncherActivityInfo> =
                runCatching { la.getActivityList(null, profile) }.getOrDefault(emptyList())

            for (info in activities) {
                val component = info.componentName ?: continue
                if (component.packageName == selfPkg) continue

                val label = info.label?.toString()?.trim().orEmpty().ifEmpty { component.packageName }
                val appInfo = info.applicationInfo
                val isSystem = appInfo != null && (
                    (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                        (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                    )
                val firstInstall = info.firstInstallTime
                val category = AppCategoryClassifier.classify(
                    packageName = component.packageName,
                    label = label,
                    androidCategory = appInfo?.category ?: ApplicationInfo.CATEGORY_UNDEFINED
                )

                val key = AppComponentKey(
                    packageName = component.packageName,
                    className = component.className,
                    userSerial = serial
                )

                if (iconCache.get(key.stableId) == null) {
                    pendingWarmTargets += key.stableId to info
                }

                loaded += AppItem(
                    key = key,
                    label = label,
                    category = category,
                    firstInstallTimeMillis = firstInstall,
                    isSystemApp = isSystem
                )
            }
        }

        // HNMUI dahili "HNM Ayarlar" ve "HNM Optimizer" uygulamalarını listeye ve önbelleğe ekle
        if (iconCache.get(HNM_SETTINGS_KEY.stableId) == null) {
            iconCache.put(HNM_SETTINGS_KEY.stableId, createHnmSettingsIconBitmap(targetIconPx))
        }
        if (iconCache.get(HNM_OPTIMIZER_KEY.stableId) == null) {
            iconCache.put(HNM_OPTIMIZER_KEY.stableId, createHnmOptimizerIconBitmap(targetIconPx))
        }

        loaded += AppItem(
            key = HNM_SETTINGS_KEY,
            label = "HNM Ayarlar",
            category = AppCategory.UTILITIES,
            firstInstallTimeMillis = Long.MAX_VALUE / 2,
            isSystemApp = true
        )
        loaded += AppItem(
            key = HNM_OPTIMIZER_KEY,
            label = "HNM Optimizer",
            category = AppCategory.UTILITIES,
            firstInstallTimeMillis = Long.MAX_VALUE / 2 + 1L,
            isSystemApp = true
        )

        val sorted = loaded.sortedWith { a, b -> collator.compare(a.label, b.label) }
        _apps.value = sorted
        lastRefreshCompletedAtMs.set(SystemClock.elapsedRealtime())

        // 4GB RAM cihazlarda tüm 250+ uygulamayı birden çözüp GC/bellek kasılması yaratmak yerine
        // yalnızca aktif Ana Ekran + Dock ikonlarını (veya ilk 24 ikonu) nazikçe ısıt!
        if (pendingWarmTargets.isNotEmpty()) {
            prewarmJob?.cancel()
            prewarmJob = scope.launch(Dispatchers.Default) {
                val density = context.resources.displayMetrics.densityDpi
                val activePriority = priorityHomeKeys
                val targetsToWarm = if (hardwareMemoryProfile.isFourGbOrLowTier) {
                    if (activePriority.isNotEmpty()) {
                        pendingWarmTargets.filter { it.first in activePriority }.take(36)
                    } else {
                        pendingWarmTargets.take(24)
                    }
                } else {
                    pendingWarmTargets.take(96)
                }

                targetsToWarm.forEachIndexed { idx, (stableId, info) ->
                    if (iconCache.get(stableId) == null) {
                        runCatching {
                            val drawable = info.getIcon(density) ?: info.getBadgedIcon(density)
                            iconCache.put(stableId, drawableToImageBitmap(drawable, targetIconPx))
                        }
                    }
                    if (idx % 4 == 3) {
                        yield()
                        if (hardwareMemoryProfile.isFourGbOrLowTier) {
                            delay(6L)
                        }
                    }
                }
            }
        }
    }

    fun getCachedIcon(key: AppComponentKey): ImageBitmap? {
        if (key.stableId == HNM_SETTINGS_KEY.stableId && iconCache.get(key.stableId) == null) {
            iconCache.put(key.stableId, createHnmSettingsIconBitmap(targetIconPx))
        } else if (key.stableId == HNM_OPTIMIZER_KEY.stableId && iconCache.get(key.stableId) == null) {
            iconCache.put(key.stableId, createHnmOptimizerIconBitmap(targetIconPx))
        }
        return iconCache.get(key.stableId)
    }

    suspend fun loadIconIfNeeded(key: AppComponentKey): ImageBitmap? {
        val stableId = key.stableId
        if (stableId == HNM_SETTINGS_KEY.stableId) {
            return iconCache.get(stableId)
                ?: createHnmSettingsIconBitmap(targetIconPx).also { iconCache.put(stableId, it) }
        }
        if (stableId == HNM_OPTIMIZER_KEY.stableId) {
            return iconCache.get(stableId)
                ?: createHnmOptimizerIconBitmap(targetIconPx).also { iconCache.put(stableId, it) }
        }
        iconCache.get(stableId)?.let { return it }

        val deferred = inFlightIconLoads.computeIfAbsent(stableId) {
            scope.async {
                try {
                    iconCache.get(stableId)?.let { return@async it }
                    val la = launcherApps ?: return@async null
                    val handle = resolveUserHandle(key.userSerial)
                    val activities = runCatching { la.getActivityList(key.packageName, handle) }
                        .getOrDefault(emptyList())
                    val match = activities.firstOrNull { it.componentName.className == key.className }
                        ?: activities.firstOrNull()
                        ?: return@async null

                    runCatching {
                        val density = context.resources.displayMetrics.densityDpi
                        val drawable = match.getIcon(density) ?: match.getBadgedIcon(density)
                        drawableToImageBitmap(drawable, targetIconPx).also { iconCache.put(stableId, it) }
                    }.getOrNull()
                } finally {
                    inFlightIconLoads.remove(stableId)
                }
            }
        }
        return deferred.await()
    }

    /**
     * Uygulamaya uzun basıldığında (Haptic Touch) veya Spotlight aramasında dinamik ve statik
     * kısayolları döndürür. Not: Yalnızca varsayılan Home Launcher olunduğunda sistem izin verir.
     */
    suspend fun queryShortcutsForPackage(
        packageName: String,
        userSerial: Long
    ): List<AppShortcutItem> = withContext(Dispatchers.IO) {
        val la = launcherApps ?: return@withContext emptyList()
        if (!runCatching { la.hasShortcutHostPermission() }.getOrDefault(false)) {
            return@withContext emptyList()
        }

        val query = LauncherApps.ShortcutQuery().apply {
            setPackage(packageName)
            setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
            )
        }
        val handle = resolveUserHandle(userSerial)
        val shortcuts = runCatching { la.getShortcuts(query, handle) }.getOrNull().orEmpty()

        shortcuts
            .filter { it.isEnabled && !it.shortLabel.isNullOrBlank() }
            .sortedBy { it.rank }
            .take(4)
            .map { info ->
                AppShortcutItem(
                    id = info.id,
                    packageName = info.`package`,
                    userSerial = userSerial,
                    shortLabel = info.shortLabel?.toString().orEmpty(),
                    longLabel = info.longLabel?.toString()
                )
            }
    }

    fun launchApp(key: AppComponentKey): Boolean {
        val la = launcherApps ?: return false
        val handle = resolveUserHandle(key.userSerial)
        val component = ComponentName(key.packageName, key.className)
        return runCatching {
            la.startMainActivity(component, handle, null, null)
            true
        }.getOrElse {
            val launchIntent = packageManager.getLaunchIntentForPackage(key.packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (launchIntent != null) {
                runCatching {
                    context.startActivity(launchIntent)
                    true
                }.getOrDefault(false)
            } else {
                false
            }
        }
    }

    fun launchShortcut(shortcut: AppShortcutItem): Boolean {
        val la = launcherApps ?: return false
        val handle = resolveUserHandle(shortcut.userSerial)
        return runCatching {
            la.startShortcut(shortcut.packageName, shortcut.id, null, null, handle)
            true
        }.getOrDefault(false)
    }

    private fun resolveUserHandle(serial: Long): UserHandle {
        return userManager?.getUserForSerialNumber(serial) ?: Process.myUserHandle()
    }

    private fun evictIconsForPackage(packageName: String?) {
        if (packageName.isNullOrBlank()) return
        val snapshot = synchronized(iconCache) { iconCache.snapshot().keys.toList() }
        for (cachedKey in snapshot) {
            if (cachedKey.startsWith("$packageName/")) {
                iconCache.remove(cachedKey)
            }
        }
    }

    private fun drawableToImageBitmap(drawable: Drawable, targetPx: Int = 128): ImageBitmap {
        val safePx = targetPx.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(safePx, safePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (drawable is android.graphics.drawable.AdaptiveIconDrawable) {
            val bleed = (safePx * android.graphics.drawable.AdaptiveIconDrawable.getExtraInsetFraction() * 0.65f).toInt()
            drawable.background?.let { bg ->
                bg.setBounds(-bleed, -bleed, safePx + bleed, safePx + bleed)
                bg.draw(canvas)
            }
            drawable.foreground?.let { fg ->
                fg.setBounds(-bleed, -bleed, safePx + bleed, safePx + bleed)
                fg.draw(canvas)
            }
        } else {
            drawable.setBounds(0, 0, safePx, safePx)
            drawable.draw(canvas)
        }

        bitmap.prepareToDraw()
        return bitmap.asImageBitmap()
    }

    companion object {
        private const val RESUME_SCAN_THROTTLE_MS = 45_000L

        val HNM_SETTINGS_KEY = AppComponentKey(
            packageName = "com.hnmlabs.hnmui",
            className = "com.hnmlabs.hnmui.InternalSettings",
            userSerial = 0L
        )

        val HNM_OPTIMIZER_KEY = AppComponentKey(
            packageName = "com.hnmlabs.hnmui",
            className = "com.hnmlabs.hnmui.InternalOptimizer",
            userSerial = 0L
        )

        fun isInternalHnmTile(key: AppComponentKey): Boolean {
            return key.stableId == HNM_SETTINGS_KEY.stableId ||
                key.stableId == HNM_OPTIMIZER_KEY.stableId
        }

        fun isSystemSettingsApp(key: AppComponentKey): Boolean {
            return key.stableId == HNM_SETTINGS_KEY.stableId ||
                key.packageName == "com.android.settings"
        }

        /**
         * iOS Ayarlar estetiğinde fırçalanmış titanyum zemin ve hassas dişli çarklı
         * HNM Ayarlar ikonunu vektörel hassasiyetle üretir.
         */
        fun createHnmSettingsIconBitmap(sizePx: Int = 144): ImageBitmap {
            val safePx = sizePx.coerceAtLeast(64)
            val bitmap = Bitmap.createBitmap(safePx, safePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val cx = safePx / 2f
            val cy = safePx / 2f

            val bgPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                shader = android.graphics.LinearGradient(
                    0f,
                    0f,
                    0f,
                    safePx.toFloat(),
                    intArrayOf(0xFF475569.toInt(), 0xFF1E293B.toInt()),
                    null,
                    android.graphics.Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, safePx.toFloat(), safePx.toFloat(), bgPaint)

            val dialPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = safePx * 0.025f
                color = 0x44CBD5E1
            }
            canvas.drawCircle(cx, cy, safePx * 0.39f, dialPaint)

            val toothPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                style = android.graphics.Paint.Style.STROKE
                strokeCap = android.graphics.Paint.Cap.ROUND
                strokeWidth = safePx * 0.095f
                color = 0xFFE2E8F0.toInt()
            }
            for (i in 0 until 8) {
                val angle = Math.toRadians((i * 45.0))
                val rInner = safePx * 0.16f
                val rOuter = safePx * 0.31f
                val x1 = cx + (cos(angle) * rInner).toFloat()
                val y1 = cy + (sin(angle) * rInner).toFloat()
                val x2 = cx + (cos(angle) * rOuter).toFloat()
                val y2 = cy + (sin(angle) * rOuter).toFloat()
                canvas.drawLine(x1, y1, x2, y2, toothPaint)
            }

            val ringPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = safePx * 0.105f
                color = 0xFFF8FAFC.toInt()
            }
            canvas.drawCircle(cx, cy, safePx * 0.205f, ringPaint)

            val coreFill = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                style = android.graphics.Paint.Style.FILL
                color = 0xFF0F172A.toInt()
            }
            canvas.drawCircle(cx, cy, safePx * 0.115f, coreFill)

            val accentRing = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = safePx * 0.024f
                color = 0xFF38BDF8.toInt()
            }
            canvas.drawCircle(cx, cy, safePx * 0.085f, accentRing)

            bitmap.prepareToDraw()
            return bitmap.asImageBitmap()
        }

        /**
         * Derin zümrüt-safir zemin üzerinde 60Hz takometre yay halkası ve şimşek çekirdeğinden
         * oluşan dahili "HNM Optimizer" uygulama ikonunu vektörel olarak üretir.
         */
        fun createHnmOptimizerIconBitmap(sizePx: Int = 144): ImageBitmap {
            val safePx = sizePx.coerceAtLeast(64)
            val bitmap = Bitmap.createBitmap(safePx, safePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val cx = safePx / 2f
            val cy = safePx / 2f

            val bgPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                shader = android.graphics.LinearGradient(
                    0f,
                    0f,
                    safePx.toFloat(),
                    safePx.toFloat(),
                    intArrayOf(0xFF064E3B.toInt(), 0xFF0F172A.toInt()),
                    null,
                    android.graphics.Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, safePx.toFloat(), safePx.toFloat(), bgPaint)

            // Performans kadranı dış izi
            val trackRect = android.graphics.RectF(
                safePx * 0.17f,
                safePx * 0.17f,
                safePx * 0.83f,
                safePx * 0.83f
            )
            val trackPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = safePx * 0.068f
                strokeCap = android.graphics.Paint.Cap.ROUND
                color = 0x3394A3B8
            }
            canvas.drawArc(trackRect, 140f, 260f, false, trackPaint)

            // Aktif neon zümrüt-camgöbeği hız halkası
            val activeArcPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = safePx * 0.072f
                strokeCap = android.graphics.Paint.Cap.ROUND
                shader = android.graphics.LinearGradient(
                    safePx * 0.15f,
                    safePx * 0.80f,
                    safePx * 0.85f,
                    safePx * 0.20f,
                    intArrayOf(0xFF34D399.toInt(), 0xFF38BDF8.toInt()),
                    null,
                    android.graphics.Shader.TileMode.CLAMP
                )
            }
            canvas.drawArc(trackRect, 140f, 205f, false, activeArcPaint)

            // Merkez hız/enerji şimşeği
            val boltPath = Path().apply {
                moveTo(cx + safePx * 0.04f, cy - safePx * 0.21f)
                lineTo(cx - safePx * 0.13f, cy + safePx * 0.03f)
                lineTo(cx - safePx * 0.01f, cy + safePx * 0.03f)
                lineTo(cx - safePx * 0.05f, cy + safePx * 0.22f)
                lineTo(cx + safePx * 0.14f, cy - safePx * 0.03f)
                lineTo(cx + safePx * 0.02f, cy - safePx * 0.03f)
                close()
            }
            val boltPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                style = android.graphics.Paint.Style.FILL
                color = 0xFFF8FAFC.toInt()
            }
            canvas.drawPath(boltPath, boltPaint)

            bitmap.prepareToDraw()
            return bitmap.asImageBitmap()
        }
    }
}
