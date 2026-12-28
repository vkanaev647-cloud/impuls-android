package com.impuls.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(20, 30, 20, 20)
        layout.setBackgroundColor(Color.rgb(8, 12, 25))

        val title = TextView(this)
        title.text = "ИМПУЛЬС"
        title.textSize = 30f
        title.gravity = Gravity.CENTER
        title.setTextColor(Color.CYAN)

        val messages = TextView(this)
        messages.text = "ИМПУЛЬС: Привет! Я работаю в бесплатном режиме."
        messages.textSize = 17f
        messages.setTextColor(Color.WHITE)
        messages.setPadding(10, 20, 10, 20)

        val scroll = ScrollView(this)
        scroll.addView(messages)

        val input = EditText(this)
        input.hint = "Напиши сообщение..."
        input.setTextColor(Color.WHITE)
        input.setHintTextColor(Color.GRAY)

        val button = Button(this)
        button.text = "Отправить"

        button.setOnClickListener {
            val message = input.text.toString().trim()

            if (message.isNotEmpty()) {
                messages.append("\n\nТы: $message")
                messages.append("\nИМПУЛЬС: ${answer(message)}")
                input.text.clear()
                scroll.post {
                    scroll.fullScroll(ScrollView.FOCUS_DOWN)
                }
            }
        }

        layout.addView(title)
        layout.addView(scroll,
            LinearLayout.LayoutParams(
                -1, 0, 1f
            ))
        layout.addView(input)
        layout.addView(button)

        setContentView(layout)
    }

    private fun answer(text: String): String {
        val msg = text.lowercase()

        return when {
            msg.contains("привет") ->
                "Привет! Рад общению. Чем помочь?"

            msg.contains("как дела") ->
                "Всё отлично! Готов помогать."

            msg.contains("кто ты") ->
                "Я ИМПУЛЬС — твой локальный помощник."

            msg.contains("помощь") ->
                "Я могу общаться, отвечать на простые вопросы и считать примеры."

            msg.contains("спасибо") ->
                "Всегда пожалуйста!"

            msg.contains("пока") ->
                "До встречи! Буду ждать следующего запуска."

            else -> calculate(msg)
        }
    }

    private fun calculate(msg: String): String {
        val pattern = Regex(
            """^\s*(-?\d+(?:[.,]\d+)?)\s*([+\-*/])\s*(-?\d+(?:[.,]\d+)?)\s*$"""
        )

        val match = pattern.matchEntire(msg)
            ?: return "Пока я работаю без подключения к большому ИИ. Попробуй написать «Помощь»."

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
}
