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
        messages.text = "ИМПУЛЬС: Привет! Я готов к общению."
        messages.textSize = 18f
        messages.setTextColor(Color.WHITE)
        messages.setPadding(10, 30, 10, 30)

        val input = EditText(this)
        input.hint = "Напиши сообщение..."
        input.setTextColor(Color.WHITE)
        input.setHintTextColor(Color.GRAY)

        val button = Button(this)
        button.text = "Отправить"

        button.setOnClickListener {
            val message = input.text.toString()
            if (message.isNotBlank()) {
                messages.append("\n\nТы: $message")
                messages.append("\nИМПУЛЬС: Сообщение получено!")
                input.text.clear()
            }
        }

        layout.addView(title)
        layout.addView(messages)
        layout.addView(input)
        layout.addView(button)

        setContentView(layout)
    }
}
