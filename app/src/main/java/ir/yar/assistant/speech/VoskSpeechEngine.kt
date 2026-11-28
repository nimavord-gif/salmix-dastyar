package ir.yar.assistant.speech

import android.content.Context
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import org.vosk.android.StorageService
import java.io.IOException

/**
 * Offline Persian speech recognition powered by Vosk.
 * Expects the unpacked Vosk Persian model in `app/src/main/assets/model-fa`.
 */
class VoskSpeechEngine(private val context: Context) {

    private var model: Model? = null
    private var speechService: SpeechService? = null

    val isReady: Boolean
        get() = model != null

    fun init(onReady: () -> Unit, onError: (String) -> Unit) {
        if (model != null) {
            onReady()
            return
        }
        StorageService.unpack(
            context,
            "model-fa",
            "model",
            { loadedModel ->
                model = loadedModel
                onReady()
            },
            { exception ->
                onError("مدل صوتی فارسی یافت نشد: ${exception.message}")
            }
        )
    }

    fun startListening(
        onPartial: (String) -> Unit,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val loadedModel = model ?: run {
            onError("مدل صوتی هنوز آماده نیست")
            return
        }
        stopListening()

        try {
            val recognizer = Recognizer(loadedModel, 16000.0f)
            speechService = SpeechService(recognizer, 16000.0f).apply {
                startListening(object : RecognitionListener {
                    override fun onPartialResult(hypothesis: String?) {
                        val text = extractField(hypothesis, "partial")
                        if (text.isNotBlank()) onPartial(text)
                    }

                    override fun onResult(hypothesis: String?) {
                        val text = extractField(hypothesis, "text")
                        if (text.isNotBlank()) {
                            stopListening()
                            onResult(text)
                        }
                    }

                    override fun onFinalResult(hypothesis: String?) {
                        val text = extractField(hypothesis, "text")
                        if (text.isNotBlank()) onResult(text)
                    }

                    override fun onError(exception: Exception?) {
                        onError(exception?.message ?: "خطا در تشخیص صدا")
                    }

                    override fun onTimeout() {
                        stopListening()
                        onError("صدایی شنیده نشد، دوباره تلاش کنید")
                    }
                })
            }
        } catch (e: IOException) {
            onError("خطا در راه‌اندازی میکروفون: ${e.message}")
        }
    }

    fun stopListening() {
        speechService?.stop()
        speechService?.shutdown()
        speechService = null
    }

    fun release() {
        stopListening()
        model?.close()
        model = null
    }

    private fun extractField(json: String?, key: String): String {
        if (json.isNullOrBlank()) return ""
        return runCatching { JSONObject(json).optString(key, "").trim() }.getOrDefault("")
    }
}
