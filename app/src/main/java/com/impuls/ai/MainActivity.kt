package com.impuls.ai

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var messages: TextView
    private lateinit var input: EditText
    private lateinit var scroll: ScrollView
    private lateinit var tts: TextToSpeech
    private var recognizer: SpeechRecognizer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(20, 30, 20, 20)
        layout.setBackgroundColor(Color.rgb(8, 12, 25))

        val title = TextView(this)
        title.text = "ИМПУЛЬС"
        title.textSize = 30f
        title.gravity = Gravity.CENTER
        title.setTextColor(Color.CYAN)

        messages = TextView(this)
        messages.text = "ИМПУЛЬС: Привет! Я готов общаться голосом."
        messages.textSize = 17f
        messages.setTextColor(Color.WHITE)
        messages.setPadding(10, 20, 10, 20)

        scroll = ScrollView(this)
        scroll.addView(messages)

        input = EditText(this)
        input.hint = "Напиши сообщение..."
        input.setTextColor(Color.WHITE)
        input.setHintTextColor(Color.GRAY)

        val send = Button(this)
        send.text = "Отправить"

        val mic = Button(this)
        mic.text = "🎤 Говорить"

        send.setOnClickListener {
            val text = input.text.toString().trim()
            if (text.isNotEmpty()) {
                respond(text)
                input.text.clear()
            }
        }

        mic.setOnClickListener {
            startListening()
        }

        layout.addView(title)
        layout.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        layout.addView(input)
        layout.addView(send)
        layout.addView(mic)

        setContentView(layout)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale("ru", "RU"))
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Русский голос недоступен", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun respond(text: String) {
        val reply = answer(text)

        messages.append("\n\nТы: $text")
        messages.append("\nИМПУЛЬС: $reply")

        tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "impuls")

        scroll.post {
            scroll.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }

    private fun startListening() {
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(android.Manifest.permission.RECORD_AUDIO), 101
            )
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Распознавание речи недоступно", Toast.LENGTH_LONG).show()
            return
        }

        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)

        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                Toast.makeText(this@MainActivity, "Не удалось распознать речь", Toast.LENGTH_SHORT).show()
            }

            override fun onResults(results: Bundle?) {
                val spoken = results?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )?.firstOrNull()

                if (!spoken.isNullOrBlank()) {
                    respond(spoken)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")

        recognizer?.startListening(intent)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 101 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening()
        }
    }

    private fun answer(text: String): String {
        val msg = text.lowercase()

        return when {
            msg.contains("привет") ->
                "Привет! Я ИМПУЛЬС. Чем могу помочь?"

            msg.contains("как дела") ->
                "Всё отлично! Готов помогать."

            msg.contains("кто ты") ->
                "Я ИМПУЛЬС, твой голосовой помощник."

            msg.contains("помощь") ->
                "Я могу общаться и решать простые математические примеры."

            msg.contains("спасибо") ->
                "Всегда пожалуйста!"

            msg.contains("пока") ->
                "До встречи!"

            else -> calculate(msg)
        }
    }

    private fun calculate(msg: String): String {
        val pattern = Regex(
            """^\s*(-?\d+(?:[.,]\d+)?)\s*([+\-*/])\s*(-?\d+(?:[.,]\d+)?)\s*$"""
        )

        val match = pattern.matchEntire(msg)
            ?: return "Пока я работаю в автономном режиме."

        val a = match.groupValues[1].replace(",", ".").toDouble()
        val op = match.groupValues[2]
        val b = match.groupValues[3].replace(",", ".").toDouble()

        return when (op) {
            "+" -> "Ответ: ${a + b}"
            "-" -> "Ответ: ${a - b}"
            "*" -> "Ответ: ${a * b}"
            "/" -> if (b == 0.0) "На ноль делить нельзя."
                   else "Ответ: ${a / b}"
            else -> "Не удалось решить пример."
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}
