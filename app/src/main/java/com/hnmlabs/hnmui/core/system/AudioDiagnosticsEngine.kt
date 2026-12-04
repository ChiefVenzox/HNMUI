package com.hnmlabs.hnmui.core.system

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.audiofx.LoudnessEnhancer
import androidx.compose.runtime.Immutable
import com.hnmlabs.hnmui.model.AudioEnhancerPreset
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

enum class SpeakerTestMode(
    val titleTr: String,
    val subtitleTr: String,
    val durationMs: Long
) {
    LEFT_SPEAKER(
        titleTr = "Sol Hoparlör (Üst Kanal)",
        subtitleTr = "Redmi Note 10 üst stereo kanal yalıtımı",
        durationMs = 4_200L
    ),
    RIGHT_SPEAKER(
        titleTr = "Sağ Hoparlör (Alt Kanal)",
        subtitleTr = "Alt ana hoparlör çıkış ve güç kontrolü",
        durationMs = 4_200L
    ),
    STEREO_STAGE(
        titleTr = "Stereo Sahne (Sol ↔ Sağ)",
        subtitleTr = "Çift hoparlör panoramik geçiş ve denge",
        durationMs = 5_800L
    ),
    BASS_125HZ(
        titleTr = "Bas & Diyafram (125 Hz)",
        subtitleTr = "Düşük frekans dolgunluğu ve cızırtı testi",
        durationMs = 4_200L
    ),
    VOCAL_1KHZ(
        titleTr = "Vokal Netliği (1 kHz)",
        subtitleTr = "Konuşma ve orta frekans referans tonu",
        durationMs = 3_800L
    ),
    TREBLE_6KHZ(
        titleTr = "Tiz & Izgara Detayı (6 kHz)",
        subtitleTr = "Toz kaynaklı tiz boğukluğu kontrolü",
        durationMs = 3_800L
    ),
    EARPIECE_CALL(
        titleTr = "İç Ahize (Görüşme)",
        subtitleTr = "Telefon görüşmesi üst iç ahize netliği",
        durationMs = 4_200L
    ),
    SPEAKER_CLEANER(
        titleTr = "165 Hz Hoparlör Temizleyici",
        subtitleTr = "Darbeli akustik dalgayla toz/nem tahliyesi",
        durationMs = 12_000L
    )
}

@Immutable
data class AudioTestState(
    val activeMode: SpeakerTestMode? = null,
    val progressFraction: Float = 0f,
    val currentFrequencyHz: Int = 0,
    val leftChannelLevel: Float = 0f,
    val rightChannelLevel: Float = 0f,
    val statusText: String = "Test için bir kanal veya frekans seçin"
)

@Immutable
data class AudioHardwareReport(
    val outputRouteLabel: String,
    val hasStereoBuiltin: Boolean,
    val mediaPercent: Int,
    val callPercent: Int,
    val ringPercent: Int,
    val alarmPercent: Int,
    val ringerMode: Int,
    val activePreset: AudioEnhancerPreset,
    val hardwareEnhancerSupported: Boolean,
    val advisories: List<String>
)

@Immutable
data class AudioOptimizationResult(
    val appliedPreset: AudioEnhancerPreset,
    val streamsBalanced: Boolean,
    val summaryTr: String
)

/**
 * Harici ses dosyası veya ek izin gerektirmeden saf dijital sinyal işleme (44.1 kHz 16-bit Stereo PCM)
 * ile Sol/Sağ hoparlör, stereo sahne, bas/vokal/tiz, iç ahize ve 165 Hz akustik toz temizleme
 * dalgalarını üreten; aynı zamanda ses akışlarını ve LoudnessEnhancer kazancını optimize eden motor.
 */
object AudioDiagnosticsEngine {

    private const val SAMPLE_RATE = 44_100
    private const val CHUNK_FRAMES = 1_024

    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var activeJob: Job? = null

    @Volatile
    private var globalEnhancer: LoudnessEnhancer? = null

    @Volatile
    private var currentPreset: AudioEnhancerPreset = AudioEnhancerPreset.NATURAL

    private val _testState = MutableStateFlow(AudioTestState())
    val testState: StateFlow<AudioTestState> = _testState.asStateFlow()

    fun stopTest() {
        activeJob?.cancel()
        activeJob = null
        _testState.value = AudioTestState(
            statusText = "Ses testi durduruldu"
        )
    }

    fun startTest(context: Context, mode: SpeakerTestMode) {
        if (_testState.value.activeMode == mode) {
            stopTest()
            return
        }
        activeJob?.cancel()
        val appCtx = context.applicationContext

        // Medya sesi tamamen kapalıysa kullanıcının testi duyabilmesi için nazikçe %45'e kaldır
        runCatching {
            val am = appCtx.getSystemService(AudioManager::class.java)
            if (am != null) {
                val stream = if (mode == SpeakerTestMode.EARPIECE_CALL) {
                    AudioManager.STREAM_VOICE_CALL
                } else {
                    AudioManager.STREAM_MUSIC
                }
                val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
                val cur = am.getStreamVolume(stream)
                val minAudible = if (mode == SpeakerTestMode.SPEAKER_CLEANER) {
                    (max * 0.80f).roundToInt().coerceAtLeast(1)
                } else if (cur == 0) {
                    (max * 0.45f).roundToInt().coerceAtLeast(1)
                } else {
                    cur
                }
                if (minAudible > cur) {
                    am.setStreamVolume(stream, minAudible, 0)
                }
            }
        }

        activeJob = engineScope.launch {
            var track: AudioTrack? = null
            var trackEnhancer: LoudnessEnhancer? = null
            try {
                val isEarpiece = mode == SpeakerTestMode.EARPIECE_CALL
                val attrs = AudioAttributes.Builder()
                    .setUsage(
                        if (isEarpiece) {
                            AudioAttributes.USAGE_VOICE_COMMUNICATION
                        } else {
                            AudioAttributes.USAGE_MEDIA
                        }
                    )
                    .setContentType(
                        if (isEarpiece) {
                            AudioAttributes.CONTENT_TYPE_SPEECH
                        } else {
                            AudioAttributes.CONTENT_TYPE_SONIFICATION
                        }
                    )
                    .build()

                val format = AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()

                val minBufBytes = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(CHUNK_FRAMES * 4)

                track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(minBufBytes * 2)
                    .build()

                if (isEarpiece) {
                    runCatching {
                        val am = appCtx.getSystemService(AudioManager::class.java)
                        val earpiece = am?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
                            ?.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
                        if (earpiece != null) {
                            track.setPreferredDevice(earpiece)
                        }
                    }
                }

                val presetGain = currentPreset.gainMb
                if (presetGain > 0) {
                    trackEnhancer = runCatching {
                        LoudnessEnhancer(track.audioSessionId).apply {
                            setTargetGain(presetGain)
                            enabled = true
                        }
                    }.getOrNull()
                }

                track.play()

                val totalFrames = ((mode.durationMs / 1000.0) * SAMPLE_RATE).toLong().coerceAtLeast(SAMPLE_RATE.toLong())
                val fadeFrames = (SAMPLE_RATE * 0.035).toLong() // 35ms yumuşak zarf (sıfır çıtırtı)
                val pcmBuffer = ShortArray(CHUNK_FRAMES * 2)
                var writtenFrames = 0L
                var phase1 = 0.0
                var phase2 = 0.0
                var phase3 = 0.0

                while (isActive && writtenFrames < totalFrames) {
                    val framesThisChunk = minOf(CHUNK_FRAMES.toLong(), totalFrames - writtenFrames).toInt()
                    var sumLeft = 0f
                    var sumRight = 0f
                    var displayHz = 440

                    for (i in 0 until framesThisChunk) {
                        val frameIdx = writtenFrames + i
                        val progress = (frameIdx.toDouble() / totalFrames.toDouble()).coerceIn(0.0, 1.0)

                        // Başlangıç ve bitişte yumuşak fade-in / fade-out zarfı
                        val env = when {
                            frameIdx < fadeFrames -> frameIdx.toDouble() / fadeFrames.toDouble()
                            totalFrames - frameIdx < fadeFrames -> (totalFrames - frameIdx).toDouble() / fadeFrames.toDouble()
                            else -> 1.0
                        }.coerceIn(0.0, 1.0)

                        val (f1, f2, f3) = resolveModeFrequencies(mode, progress)
                        displayHz = f1.roundToInt()

                        phase1 += (2.0 * PI * f1) / SAMPLE_RATE
                        if (phase1 > 2.0 * PI) phase1 -= 2.0 * PI
                        phase2 += (2.0 * PI * f2) / SAMPLE_RATE
                        if (phase2 > 2.0 * PI) phase2 -= 2.0 * PI
                        phase3 += (2.0 * PI * f3) / SAMPLE_RATE
                        if (phase3 > 2.0 * PI) phase3 -= 2.0 * PI

                        val rawMono = synthesizeWaveSample(mode, progress, phase1, phase2, phase3)
                        val (panL, panR) = resolveChannelGains(mode, progress)

                        val leftFloat = (rawMono * panL * env).coerceIn(-0.92, 0.92)
                        val rightFloat = (rawMono * panR * env).coerceIn(-0.92, 0.92)

                        pcmBuffer[i * 2] = (leftFloat * Short.MAX_VALUE).toInt().toShort()
                        pcmBuffer[i * 2 + 1] = (rightFloat * Short.MAX_VALUE).toInt().toShort()

                        sumLeft += abs(leftFloat).toFloat()
                        sumRight += abs(rightFloat).toFloat()
                    }

                    val writeRes = track.write(pcmBuffer, 0, framesThisChunk * 2)
                    if (writeRes < 0) break

                    writtenFrames += framesThisChunk
                    val pct = (writtenFrames.toFloat() / totalFrames.toFloat()).coerceIn(0f, 1f)
                    val avgL = (sumLeft / framesThisChunk.coerceAtLeast(1) * 1.45f).coerceIn(0f, 1f)
                    val avgR = (sumRight / framesThisChunk.coerceAtLeast(1) * 1.45f).coerceIn(0f, 1f)

                    _testState.value = AudioTestState(
                        activeMode = mode,
                        progressFraction = pct,
                        currentFrequencyHz = displayHz,
                        leftChannelLevel = avgL,
                        rightChannelLevel = avgR,
                        statusText = "${mode.titleTr} • ${displayHz} Hz (%${(pct * 100).roundToInt()})"
                    )
                }

                _testState.value = AudioTestState(
                    activeMode = null,
                    progressFraction = 1f,
                    statusText = "✓ ${mode.titleTr} başarıyla tamamlandı"
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _testState.value = AudioTestState(
                    activeMode = null,
                    statusText = "Ses çıkışı başlatılamadı; lütfen medya sesini kontrol edin"
                )
            } finally {
                runCatching { trackEnhancer?.release() }
                runCatching { track?.pause() }
                runCatching { track?.flush() }
                runCatching { track?.release() }
            }
        }
    }

    internal fun resolveModeFrequencies(
        mode: SpeakerTestMode,
        progress: Double
    ): Triple<Double, Double, Double> = when (mode) {
        SpeakerTestMode.LEFT_SPEAKER -> Triple(440.0, 659.25, 880.0)
        SpeakerTestMode.RIGHT_SPEAKER -> Triple(523.25, 783.99, 1046.50)
        SpeakerTestMode.STEREO_STAGE -> {
            // 180 Hz -> 2400 Hz yumuşak logaritmik stereo sahne taraması
            val sweep = 180.0 * (2400.0 / 180.0).pow(progress)
            Triple(sweep, sweep * 1.5, sweep * 2.0)
        }
        SpeakerTestMode.BASS_125HZ -> Triple(125.0, 250.0, 62.5)
        SpeakerTestMode.VOCAL_1KHZ -> Triple(1000.0, 1500.0, 500.0)
        SpeakerTestMode.TREBLE_6KHZ -> Triple(6000.0, 4500.0, 7200.0)
        SpeakerTestMode.EARPIECE_CALL -> Triple(620.0, 1240.0, 930.0)
        SpeakerTestMode.SPEAKER_CLEANER -> {
            // Xiaomi tarzı 165 Hz <-> 255 Hz rezonans darbe modülasyonu
            val mod = 0.5 * (1.0 - cos(progress * 24.0 * PI))
            val base = 165.0 + 90.0 * mod
            Triple(base, base * 2.0, 165.0)
        }
    }

    internal fun resolveChannelGains(
        mode: SpeakerTestMode,
        progress: Double
    ): Pair<Double, Double> = when (mode) {
        SpeakerTestMode.LEFT_SPEAKER -> 1.0 to 0.0
        SpeakerTestMode.RIGHT_SPEAKER -> 0.0 to 1.0
        SpeakerTestMode.STEREO_STAGE -> {
            // 0..0.35 Sol ağırlıklı, 0.35..0.65 Sağ ağırlıklı, 0.65..1.0 Tam Stereo Merkez
            when {
                progress < 0.36 -> {
                    val t = progress / 0.36
                    (1.0 - 0.15 * t) to (0.12 * t)
                }
                progress < 0.72 -> {
                    val t = (progress - 0.36) / 0.36
                    (0.12 * (1.0 - t)) to (0.85 + 0.15 * t)
                }
                else -> 0.88 to 0.88
            }
        }
        else -> 0.88 to 0.88
    }

    private fun synthesizeWaveSample(
        mode: SpeakerTestMode,
        progress: Double,
        p1: Double,
        p2: Double,
        p3: Double
    ): Double {
        return when (mode) {
            SpeakerTestMode.SPEAKER_CLEANER -> {
                // Izgara toz/nem tahliyesi için güçlü darbeli harmonik dalga
                val pulseGate = if (sin(progress * 36.0 * PI) >= -0.25) 1.0 else 0.22
                val richWave = 0.72 * sin(p1) + 0.20 * sin(p2) + 0.08 * sin(p3)
                richWave * pulseGate * 0.92
            }
            SpeakerTestMode.BASS_125HZ -> {
                (0.75 * sin(p1) + 0.25 * sin(p2)) * 0.86
            }
            SpeakerTestMode.TREBLE_6KHZ -> {
                val gentlePulse = 0.65 + 0.35 * sin(progress * 10.0 * PI)
                (0.78 * sin(p1) + 0.22 * sin(p2)) * gentlePulse * 0.68
            }
            else -> {
                val chimePulse = 0.72 + 0.28 * sin(progress * 8.0 * PI)
                (0.62 * sin(p1) + 0.26 * sin(p2) + 0.12 * sin(p3)) * chimePulse * 0.80
            }
        }
    }

    fun readAudioHardwareReport(
        context: Context,
        preset: AudioEnhancerPreset = currentPreset
    ): AudioHardwareReport {
        val am = runCatching { context.getSystemService(AudioManager::class.java) }.getOrNull()
        val outputs = runCatching {
            am?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)?.toList().orEmpty()
        }.getOrDefault(emptyList())

        val hasBt = outputs.any {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_BLE_SPEAKER
        }
        val hasWired = outputs.any {
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_USB_DEVICE
        }
        val hasEarpiece = outputs.any { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
        val hasSpeaker = outputs.any { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
        val isStereoPhone = (hasSpeaker && hasEarpiece) || DevicePerformanceAdvisor.isRedmiNote10Hardware()

        val routeLabel = when {
            hasBt -> "Bluetooth Ses Cihazı Aktif"
            hasWired -> "3.5mm / USB Kulaklık Aktif"
            isStereoPhone -> "Dahili Çift (Stereo) Hoparlör"
            hasSpeaker -> "Dahili Ana Hoparlör"
            else -> "Standart Ses Çıkışı"
        }

        fun pct(stream: Int, fallback: Int): Int {
            if (am == null) return fallback
            return runCatching {
                val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
                val cur = am.getStreamVolume(stream).coerceIn(0, max)
                ((cur * 100f) / max).roundToInt().coerceIn(0, 100)
            }.getOrDefault(fallback)
        }

        val mediaPct = pct(AudioManager.STREAM_MUSIC, 60)
        val callPct = pct(AudioManager.STREAM_VOICE_CALL, 75)
        val ringPct = pct(AudioManager.STREAM_RING, 65)
        val alarmPct = pct(AudioManager.STREAM_ALARM, 75)
        val ringer = runCatching { am?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL }
            .getOrDefault(AudioManager.RINGER_MODE_NORMAL)

        val advisories = ArrayList<String>(4)
        if (mediaPct < 35) {
            advisories += "Medya hoparlör sesi düşük (%$mediaPct); net duyum için %70+ önerilir."
        }
        if (callPct < 55) {
            advisories += "Telefon görüşme (iç ahize) sesi kısık (%$callPct); %80+ seviyesine yükseltilebilir."
        }
        if (ringer != AudioManager.RINGER_MODE_NORMAL) {
            advisories += "Zil profili şu an Sessiz/Titreşim modunda; çağrı sesleri duyulmayabilir."
        }
        if (preset == AudioEnhancerPreset.NATURAL && !hasWired && !hasBt) {
            advisories += "Hoparlör netliği için 'Stereo Güç' veya 'Net Vokal' akustik profilini açabilirsiniz."
        }
        if (advisories.isEmpty()) {
            advisories += "Tüm ses kanalları ve hoparlör kazanç dengesi optimum durumda."
        }

        return AudioHardwareReport(
            outputRouteLabel = routeLabel,
            hasStereoBuiltin = isStereoPhone,
            mediaPercent = mediaPct,
            callPercent = callPct,
            ringPercent = ringPct,
            alarmPercent = alarmPct,
            ringerMode = ringer,
            activePreset = preset,
            hardwareEnhancerSupported = true,
            advisories = advisories
        )
    }

    fun applyAudioPreset(preset: AudioEnhancerPreset) {
        currentPreset = preset
        engineScope.launch {
            synchronized(AudioDiagnosticsEngine) {
                if (preset == AudioEnhancerPreset.NATURAL || preset.gainMb <= 0) {
                    runCatching {
                        globalEnhancer?.enabled = false
                        globalEnhancer?.release()
                    }
                    globalEnhancer = null
                    return@launch
                }

                runCatching {
                    val enhancer = globalEnhancer ?: LoudnessEnhancer(0).also {
                        globalEnhancer = it
                    }
                    enhancer.setTargetGain(preset.gainMb)
                    enhancer.enabled = true
                }.onFailure {
                    // Bazı OEM HAL sürümleri oturum 0'a doğrudan bağlanmayı kısıtlayabilir; güvenli yoksay
                    runCatching { globalEnhancer?.release() }
                    globalEnhancer = null
                }
            }
        }
    }

    fun optimizeAudioControls(
        context: Context,
        targetPreset: AudioEnhancerPreset
    ): AudioOptimizationResult {
        applyAudioPreset(targetPreset)
        val am = runCatching { context.getSystemService(AudioManager::class.java) }.getOrNull()
        var balanced = false

        if (am != null) {
            runCatching {
                DeviceSystemController.setRingerMode(context, AudioManager.RINGER_MODE_NORMAL)

                fun ensureAtLeast(stream: Int, targetRatio: Float) {
                    val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
                    val cur = am.getStreamVolume(stream)
                    val desired = (max * targetRatio).roundToInt().coerceIn(1, max)
                    if (cur < desired) {
                        am.setStreamVolume(stream, desired, 0)
                    }
                }

                ensureAtLeast(AudioManager.STREAM_MUSIC, 0.72f)
                ensureAtLeast(AudioManager.STREAM_VOICE_CALL, 0.85f)
                ensureAtLeast(AudioManager.STREAM_RING, 0.68f)
                ensureAtLeast(AudioManager.STREAM_ALARM, 0.80f)
                balanced = true
            }
        }

        val summary = buildString {
            append("${targetPreset.titleTr} aktif edildi")
            if (balanced) {
                append(" • Medya, Ahize, Zil ve Alarm kanalları dengelendi")
            }
        }
        return AudioOptimizationResult(
            appliedPreset = targetPreset,
            streamsBalanced = balanced,
            summaryTr = summary
        )
    }
}
