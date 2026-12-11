package com.example.chessteacher

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (panel == null) showPanel()
        return START_NOT_STICKY
    }

    private fun showPanel() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(Color.rgb(32, 39, 48))
        }
        val head = TextView(this).apply {
            text = "♟ Chess Teacher   ⋮"
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(4, 4, 4, 12)
        }
        val fen = EditText(this).apply {
            setText("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
            textSize = 11f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setHint("Вставь FEN позиции")
            setSingleLine(false)
            setBackgroundColor(Color.rgb(48, 57, 68))
        }
        val board = TextView(this).apply {
            text = "8  ♜ ♞ ♝ ♛ ♚ ♝ ♞ ♜\n7  ♟ ♟ ♟ ♟ ♟ ♟ ♟ ♟\n6  · · · · · · · ·\n5  · · · · · · · ·\n4  · · · · · · · ·\n3  · · · · · · · ·\n2  ♙ ♙ ♙ ♙ ♙ ♙ ♙ ♙\n1  ♖ ♘ ♗ ♕ ♔ ♗ ♘ ♖\n   a b c d e f g h"
            textSize = 19f
            setTextColor(Color.WHITE)
            setPadding(6, 12, 6, 12)
            setBackgroundColor(Color.rgb(66, 83, 61))
        }
        val result = TextView(this).apply {
            text = "Учебный режим: вставь FEN и используй позицию для самостоятельного разбора. Модуль Stockfish ещё не подключён."
            textSize = 13f
            setTextColor(Color.rgb(246, 211, 101))
            setPadding(4, 12, 4, 8)
        }
        val close = Button(this).apply {
            text = "Закрыть окно"
            setOnClickListener { stopSelf() }
        }
        head.setOnTouchListener(DragTouchListener())
        root.addView(head); root.addView(fen); root.addView(board); root.addView(result); root.addView(close)
        val params = WindowManager.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.88f).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL; y = 90 }
        panel = root
        wm.addView(root, params)
    }

    private inner class DragTouchListener : View.OnTouchListener {
        private var sx = 0f; private var sy = 0f; private var ox = 0; private var oy = 0
        override fun onTouch(v: View, e: MotionEvent): Boolean {
            val p = panel?.layoutParams as? WindowManager.LayoutParams ?: return false
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx=e.rawX; sy=e.rawY; ox=p.x; oy=p.y; return true }
                MotionEvent.ACTION_MOVE -> { p.x=ox+(e.rawX-sx).toInt(); p.y=oy+(e.rawY-sy).toInt(); wm.updateViewLayout(panel, p); return true }
            }
            return true
        }
    }

    override fun onDestroy() {
        panel?.let { if (::wm.isInitialized) wm.removeView(it) }
        panel = null
        super.onDestroy()
    }
}
