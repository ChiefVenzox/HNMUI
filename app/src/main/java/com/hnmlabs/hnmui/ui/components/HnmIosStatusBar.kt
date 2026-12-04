package com.hnmlabs.hnmui.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SignalCellular4Bar
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.hnmlabs.hnmui.core.system.DeviceSystemController
import com.hnmlabs.hnmui.ui.theme.HnmPalette
import com.hnmlabs.hnmui.ui.theme.LocalMinimal60HzMode
import com.hnmlabs.hnmui.ui.theme.MinimalWallpaperLabelShadow
import com.hnmlabs.hnmui.ui.theme.WallpaperLabelShadow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Sistem durum çubuğu gizlendiğinde HNMUI iOS durum çubuğunun ayrıldığı güvenli üst yükseklik.
 */
val LocalHnmTopBarHeight = compositionLocalOf { 0.dp }

/**
 * Hem sistem durum çubuğu açıkken hem de HNMUI iOS durum çubuğu (kamera deliği / cutout dahil)
 * aktifken tüm sayfa ve katmanlara güvenli üst boşluk uygular.
 */
fun Modifier.hnmSafeTopPadding(): Modifier = composed {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val cutoutTop = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
    val customBarTop = LocalHnmTopBarHeight.current
    val effectiveTop = max(max(statusTop, cutoutTop), customBarTop)
    this.padding(top = effectiveTop)
}

/**
 * Ana ekranın en üstünde yer alan minimalist, merkez kamera deliği (Redmi Note 10 punch-hole)
 * korumalı iOS Durum Çubuğu.
 *
 * Pil durumu doğrudan kök [LauncherScreen]'den paylaşılarak mükerrer BroadcastReceiver tahsisi
 * ortadan kaldırılmıştır.
 */
@Composable
fun HnmIosStatusBar(
    visible: Boolean,
    batteryPercent: Int,
    isCharging: Boolean,
    onTapLeftNotifications: () -> Unit,
    onTapRightControlCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val minimal60Hz = LocalMinimal60HzMode.current
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    var timeText by remember { mutableStateOf(LocalTime.now().format(timeFormatter)) }
    var isWifi by remember { mutableStateOf(true) }

    suspend fun refreshConnectivityAndClock() {
        val formattedTime = LocalTime.now().format(timeFormatter)
        val wifiState = withContext(Dispatchers.IO) {
            DeviceSystemController.readConnectivitySnapshot(context).isWifiConnected
        }
        timeText = formattedTime
        isWifi = wifiState
    }

    LaunchedEffect(context) {
        refreshConnectivityAndClock()
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                timeText = LocalTime.now().format(timeFormatter)
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        val registered = runCatching {
            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            true
        }.getOrDefault(false)

        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
        val networkCallback = object : android.net.ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                scope.launch { refreshConnectivityAndClock() }
            }

            override fun onLost(network: android.net.Network) {
                scope.launch { refreshConnectivityAndClock() }
            }
        }
        val networkRegistered = if (connectivityManager != null) {
            runCatching {
                connectivityManager.registerDefaultNetworkCallback(networkCallback)
                true
            }.getOrDefault(false)
        } else {
            false
        }

        onDispose {
            if (registered) {
                runCatching { context.unregisterReceiver(receiver) }
            }
            if (networkRegistered && connectivityManager != null) {
                runCatching { connectivityManager.unregisterNetworkCallback(networkCallback) }
            }
        }
    }

    val cutoutPadding = WindowInsets.displayCutout.asPaddingValues()
    val barHeight: Dp = max(cutoutPadding.calculateTopPadding(), 40.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sol bölge: Bildirim Merkezi dokunma & çekme alanı
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onTapLeftNotifications
                )
                .padding(start = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = timeText,
                style = TextStyle(
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    shadow = if (minimal60Hz) MinimalWallpaperLabelShadow else WallpaperLabelShadow
                )
            )
        }

        // Merkez kamera deliği (Redmi Note 10 M2101K7AG punch-hole) güvenlik boşluğu
        Spacer(modifier = Modifier.width(84.dp))

        // Sağ bölge: Denetim Merkezi dokunma & çekme alanı
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onTapRightControlCenter
                )
                .padding(end = 4.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SignalCellular4Bar,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
                if (isWifi) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
                IosBatteryPill(
                    percent = batteryPercent,
                    isCharging = isCharging
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(2.2.dp)
                    .clip(CircleShape)
                    .background(Color(0x88FFFFFF))
            )
        }
    }
}

@Composable
private fun IosBatteryPill(
    percent: Int,
    isCharging: Boolean
) {
    val pillBg = when {
        isCharging -> HnmPalette.SuccessGreen
        percent <= 18 -> HnmPalette.BadgeRed
        else -> Color(0xEBFFFFFF)
    }
    val textColor = if (isCharging || percent <= 18) Color.White else Color(0xFF0B1220)

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .height(15.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(pillBg)
                .padding(horizontal = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$percent",
                color = textColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 10.sp
            )
        }
        Spacer(modifier = Modifier.width(1.5.dp))
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                .background(Color(0x99FFFFFF))
        )
    }
}
