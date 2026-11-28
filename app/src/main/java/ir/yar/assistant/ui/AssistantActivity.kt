package ir.yar.assistant.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import ir.yar.assistant.apps.AppRepository
import ir.yar.assistant.apps.LaunchableApp
import ir.yar.assistant.matcher.AppMatch
import ir.yar.assistant.matcher.FuzzyAppMatcher
import ir.yar.assistant.speech.VoskSpeechEngine

class AssistantActivity : ComponentActivity() {

    companion object {
        const val EXTRA_AUTO_LISTEN = "extra_auto_listen"
    }

    private lateinit var appRepository: AppRepository
    private lateinit var speechEngine: VoskSpeechEngine

    private var installedApps by mutableStateOf<List<LaunchableApp>>(emptyList())
    private var isModelReady by mutableStateOf(false)
    private var isListening by mutableStateOf(false)
    private var statusText by mutableStateOf("در حال آماده‌سازی...")
    private var recognizedText by mutableStateOf("")
    private var candidateMatches by mutableStateOf<List<AppMatch>>(emptyList())
    private var showAliasManager by mutableStateOf(false)

    private val micPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                beginListening()
            } else {
                statusText = "برای شنیدن صدا، دسترسی میکروفون لازم است."
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appRepository = AppRepository(this)
        speechEngine = VoskSpeechEngine(this)
        installedApps = appRepository.loadLaunchableApps()

        val autoListen = intent?.getBooleanExtra(EXTRA_AUTO_LISTEN, true) ?: true

        speechEngine.init(
            onReady = {
                runOnUiThread {
                    isModelReady = true
                    statusText = "دکمه را بزنید و اسم برنامه را بگویید"
                    if (autoListen) checkPermissionAndListen()
                }
            },
            onError = { msg ->
                runOnUiThread { statusText = msg }
            }
        )

        setContent {
            AssistantScreen(
                isModelReady = isModelReady,
                isListening = isListening,
                statusText = statusText,
                recognizedText = recognizedText,
                candidates = candidateMatches,
                installedApps = installedApps,
                showAliasManager = showAliasManager,
                onMicClick = {
                    if (isListening) {
                        speechEngine.stopListening()
                        isListening = false
                        statusText = "متوقف شد"
                    } else {
                        checkPermissionAndListen()
                    }
                },
                onAppSelected = { app ->
                    launchAndFinish(app)
                },
                onOpenDefaultAssistantSettings = {
                    startActivity(Intent(Settings.ACTION_VOICE_INPUT_SETTINGS))
                },
                onToggleAliasManager = { showAliasManager = !showAliasManager },
                onSaveCustomAliases = { pkg, aliases ->
                    appRepository.saveCustomAliases(pkg, aliases)
                    installedApps = appRepository.loadLaunchableApps()
                },
                getCustomAliases = { pkg -> appRepository.getCustomAliases(pkg) }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (isModelReady && intent.getBooleanExtra(EXTRA_AUTO_LISTEN, false)) {
            checkPermissionAndListen()
        }
    }

    private fun checkPermissionAndListen() {
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            beginListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun beginListening() {
        if (!isModelReady) return
        vibrateShort()
        candidateMatches = emptyList()
        recognizedText = ""
        isListening = true
        statusText = "گوش می‌کنم... بفرمایید"

        speechEngine.startListening(
            onPartial = { partial ->
                runOnUiThread { recognizedText = partial }
            },
            onResult = { finalText ->
                runOnUiThread {
                    isListening = false
                    recognizedText = finalText
                    handleSpokenCommand(finalText)
                }
            },
            onError = { err ->
                runOnUiThread {
                    isListening = false
                    statusText = err
                }
            }
        )
    }

    private fun handleSpokenCommand(spokenText: String) {
        val matches = FuzzyAppMatcher.findMatches(spokenText, installedApps)
        if (matches.isEmpty()) {
            statusText = "برنامه‌ای پیدا نشد. دوباره بگویید."
            return
        }

        val top = matches.first()
        val second = matches.getOrNull(1)
        val isClearWinner = top.score >= 0.80 && (second == null || (top.score - second.score) >= 0.15)

        if (isClearWinner) {
            launchAndFinish(top.app)
        } else {
            candidateMatches = matches
            statusText = "کدام برنامه را باز کنم؟"
        }
    }

    private fun launchAndFinish(app: LaunchableApp) {
        vibrateShort()
        if (appRepository.launchApp(app.packageName)) {
            finish()
        } else {
            statusText = "امکان باز کردن ${app.label} وجود ندارد"
        }
    }

    private fun vibrateShort() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(45)
        }
    }

    override fun onDestroy() {
        speechEngine.release()
        super.onDestroy()
    }
}
