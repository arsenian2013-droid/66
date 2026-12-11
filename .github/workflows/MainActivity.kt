package com.example.chessteacher

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(Color.rgb(23, 26, 32))
        }
        val title = TextView(this).apply {
            text = "♟ Chess Teacher"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val info = TextView(this).apply {
            text = "Плавающий шахматный тренажёр. Вводи FEN-позицию вручную и разбирай варианты вне рейтинговой онлайн-партии."
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 24)
        }
        val permission = Button(this).apply {
            text = "Разрешить показ поверх приложений"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                } else startOverlay()
            }
        }
        val launch = Button(this).apply {
            text = "Открыть плавающее окно"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) startOverlay()
                else permission.performClick()
            }
        }
        val note = TextView(this).apply {
            text = "Важно: приложение не считывает экран Chess.com/Lichess и не подсказывает ходы в живых рейтинговых партиях. Это учебный макет плавающего окна."
            textSize = 13f
            setTextColor(Color.rgb(190, 195, 205))
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }
        box.addView(title); box.addView(info); box.addView(permission); box.addView(launch); box.addView(note)
        setContentView(box)
    }

    private fun startOverlay() {
        startService(Intent(this, OverlayService::class.java))
        finish()
    }
}
