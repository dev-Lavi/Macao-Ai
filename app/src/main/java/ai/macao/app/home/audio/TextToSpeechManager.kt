package ai.macao.app.home.audio

import ai.macao.app.data.LanguageRegistry
import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume

interface TextToSpeechManager {
    fun speak(text: String, languageCode: String, slowMode: Boolean = false)
    suspend fun speakAndAwait(text: String, languageCode: String, slowMode: Boolean = false)
    fun stop()
    fun shutdown()
}

class TextToSpeechManagerImpl(private val context: Context) : TextToSpeechManager, TextToSpeech.OnInitListener {

    companion object {
        private const val TAG = "TextToSpeechManager"
    }

    private var tts: TextToSpeech? = null
    @Volatile
    private var isInitialized = false
    private val initDeferred = CompletableDeferred<Boolean>()
    private var pendingSpeech: Pair<String, String>? = null // text, langCode
    private var pendingSlowMode = false

    private val utteranceCounter = AtomicLong(0L)
    private val activeUtterances = ConcurrentHashMap<String, CancellableContinuation<Unit>>()

    init {
        Log.i(TAG, "Initializing TextToSpeech engine...")
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            Log.i(TAG, "TTS Engine successfully initialized.")
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}

                override fun onDone(utteranceId: String?) {
                    completeUtterance(utteranceId)
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    completeUtterance(utteranceId)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    Log.w(TAG, "TTS error ($errorCode) for utterance: $utteranceId")
                    completeUtterance(utteranceId)
                }

                override fun onStop(utteranceId: String?, interrupted: Boolean) {
                    completeUtterance(utteranceId)
                }
            })

            isInitialized = true
            initDeferred.complete(true)

            // Speak any pending speech queued during initialization
            pendingSpeech?.let { (text, langCode) ->
                speak(text, langCode, pendingSlowMode)
                pendingSpeech = null
            }
        } else {
            Log.e(TAG, "TTS Initialization failed with status: $status")
            initDeferred.complete(false)
        }
    }

    override fun speak(text: String, languageCode: String, slowMode: Boolean) {
        val cleanText = text.substringBefore("(").trim()
        if (cleanText.isBlank()) return

        if (!isInitialized) {
            Log.w(TAG, "TTS engine not initialized yet. Queueing speech: \"$cleanText\"")
            pendingSpeech = Pair(cleanText, languageCode)
            pendingSlowMode = slowMode
            return
        }

        val utteranceId = "MACAOAI_TTS_${utteranceCounter.incrementAndGet()}"
        speakInternal(cleanText, languageCode, slowMode, utteranceId)
    }

    override suspend fun speakAndAwait(text: String, languageCode: String, slowMode: Boolean) {
        val cleanText = text.substringBefore("(").trim()
        if (cleanText.isBlank()) return

        if (!isInitialized) {
            val ready = withTimeoutOrNull(4000L) { initDeferred.await() } ?: false
            if (!ready) {
                Log.w(TAG, "TTS engine not initialized in time; skipping await for: \"$cleanText\"")
                return
            }
        }

        val utteranceId = "MACAOAI_TTS_${utteranceCounter.incrementAndGet()}"
        val safetyTimeoutMs = (cleanText.length * (if (slowMode) 350L else 250L) + 4500L)
            .coerceIn(6000L, 30_000L)

        withTimeoutOrNull(safetyTimeoutMs) {
            suspendCancellableCoroutine<Unit> { cont ->
                activeUtterances[utteranceId] = cont
                cont.invokeOnCancellation {
                    activeUtterances.remove(utteranceId)
                }

                val started = speakInternal(cleanText, languageCode, slowMode, utteranceId)
                if (!started) {
                    completeUtterance(utteranceId)
                }
            }
        }
    }

    private fun speakInternal(
        cleanText: String,
        languageCode: String,
        slowMode: Boolean,
        utteranceId: String
    ): Boolean {
        val engine = tts ?: return false
        val locale = LanguageRegistry.getTtsLocale(languageCode)

        return try {
            val availability = engine.isLanguageAvailable(locale)
            if (availability == TextToSpeech.LANG_NOT_SUPPORTED || availability == TextToSpeech.LANG_MISSING_DATA) {
                Log.w(TAG, "Language $locale is not supported or missing voice data. Falling back to default.")
                engine.language = Locale.getDefault()
            } else {
                engine.language = locale
            }

            // Control speech rate
            val speechRate = if (slowMode) 0.75f else 1.0f
            engine.setSpeechRate(speechRate)

            Log.i(TAG, "Speaking: \"$cleanText\" [Language: $locale, SlowMode: $slowMode]")
            val result = engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            result == TextToSpeech.SUCCESS
        } catch (e: Exception) {
            Log.e(TAG, "Failed to speak text: ${e.message}")
            false
        }
    }

    private fun completeUtterance(utteranceId: String?) {
        if (utteranceId == null) return
        activeUtterances.remove(utteranceId)?.let { cont ->
            if (cont.isActive) {
                cont.resume(Unit)
            }
        }
    }

    private fun cancelAllPendingUtterances() {
        activeUtterances.keys.toList().forEach { id ->
            completeUtterance(id)
        }
    }

    override fun stop() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.e(TAG, "Error calling TTS stop: ${e.message}")
        }
        cancelAllPendingUtterances()
    }

    override fun shutdown() {
        isInitialized = false
        pendingSpeech = null
        initDeferred.complete(false)
        cancelAllPendingUtterances()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.e(TAG, "Error shutting down TTS: ${e.message}")
        }
        tts = null
    }
}
