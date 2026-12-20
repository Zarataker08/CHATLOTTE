package com.chatlotte.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.util.TypedValue
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private val bg = Color.rgb(19, 18, 25)
    private val panel = Color.rgb(35, 30, 49)
    private val accent = Color.rgb(152, 120, 201)
    private val cream = Color.rgb(245, 233, 217)
    private val muted = Color.rgb(174, 166, 185)

    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var speakButton: Button
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        tts = TextToSpeech(this, this)
        buildInterface()
    }

    private fun buildInterface() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(bg)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(24))
        }

        val brand = TextView(this).apply {
            text = "CHATLOTTE"
            setTextColor(cream)
            textSize = 25f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.16f
        }
        root.addView(brand)

        val tagline = TextView(this).apply {
            text = "A LITTLE FRIEND IN YOUR DIGITAL WORLD."
            setTextColor(muted)
            textSize = 10f
            letterSpacing = 0.12f
            setPadding(0, dp(5), 0, dp(24))
        }
        root.addView(tagline)

        val pet = TextView(this).apply {
            text = " /\\_/\\\\\n(  •ᴗ• )\n  /   \\"
            gravity = Gravity.CENTER
            textSize = 27f
            typeface = Typeface.MONOSPACE
            setTextColor(cream)
            setPadding(0, dp(22), 0, dp(22))
            setBackgroundColor(panel)
        }
        root.addView(pet, LinearLayout.LayoutParams(-1, dp(150)))

        status = TextView(this).apply {
            text = "Charlotte está aquí."
            textSize = 16f
            setTextColor(cream)
            setPadding(0, dp(22), 0, dp(12))
        }
        root.addView(status)

        transcript = TextView(this).apply {
            text = "Esta es la primera versión nativa. Pulsa el micrófono y habla con Charlotte."
            textSize = 14f
            setTextColor(muted)
            setPadding(dp(14), dp(16), dp(14), dp(16))
            setBackgroundColor(panel)
        }
        root.addView(transcript, LinearLayout.LayoutParams(-1, -2))

        speakButton = Button(this).apply {
            text = "HABLAR CON CHARLOTTE"
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent))
            setOnClickListener { startListening() }
        }
        val buttonParams = LinearLayout.LayoutParams(-1, dp(54))
        buttonParams.topMargin = dp(22)
        root.addView(speakButton, buttonParams)

        val note = TextView(this).apply {
            text = "MICRÓFONO · La primera vez, Android solicitará permiso.\n\nIA · La conexión con el modelo se incorporará mediante un servidor seguro en la siguiente etapa. Esta versión todavía no contiene un modelo de IA."
            textSize = 12f
            setTextColor(muted)
            setPadding(0, dp(22), 0, 0)
        }
        root.addView(note)

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "El reconocimiento de voz no está disponible en este dispositivo."
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 41)
            return
        }
        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).also { recognizer ->
                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) { status.text = "Te escucho…" }
                    override fun onBeginningOfSpeech() { status.text = "Adelante…" }
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() { status.text = "Procesando…" }
                    override fun onError(error: Int) {
                        status.text = "No pude reconocer tu voz. Intenta de nuevo."
                    }
                    override fun onResults(results: Bundle?) {
                        val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val phrase = words?.firstOrNull().orEmpty()
                        transcript.text = if (phrase.isBlank()) "No alcancé a escucharte." else "Tú: $phrase\n\nCharlotte: Ya recibí tu mensaje. Mi conexión de IA se configurará en la siguiente etapa."
                        status.text = "Mensaje recibido."
                        if (phrase.isNotBlank()) say("Ya recibí tu mensaje. Pronto podremos conversar con mi inteligencia artificial.")
                    }
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla con Charlotte")
                }
                recognizer.startListening(intent)
            }
        } catch (e: Exception) {
            status.text = "No se pudo iniciar el micrófono: ${e.localizedMessage ?: "error"}"
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 41) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startListening()
            } else {
                status.text = "Necesito permiso de micrófono para escucharte."
            }
        }
    }

    override fun onInit(statusCode: Int) {
        ttsReady = statusCode == TextToSpeech.SUCCESS
        if (ttsReady) tts?.language = Locale("es", "MX")
    }

    private fun say(message: String) {
        if (ttsReady) tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "chatlotte_reply")
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }
}
