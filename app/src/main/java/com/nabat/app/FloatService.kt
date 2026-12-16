package com.nabat.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView

class FloatService : Service() {
    private var wm: WindowManager? = null
    private var box: LinearLayout? = null
    private var web: WebView? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startFg()
        if (box == null) showWindow()
        return START_STICKY
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun startFg() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("float", "Float", NotificationManager.IMPORTANCE_LOW)
        )
        val n = Notification.Builder(this, "float")
            .setContentTitle("اسم نبات حيوان")
            .setContentText("النافذة العائمة تعمل")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, n)
        }
    }

    private fun showWindow() {
        val manager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        wm = manager
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
        val match = ViewGroup.LayoutParams.MATCH_PARENT

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF0F2A2A.toInt())
        }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(0xFF1F4A47.toInt())
        }
        fun label(t: String) = TextView(this).apply {
            text = t
            setTextColor(-1)
            textSize = 16f
            setPadding(dp(14), dp(10), dp(14), dp(10))
        }
        val title = label("اسم · نبات").apply {
            layoutParams = LinearLayout.LayoutParams(0, wrap, 1f)
        }
        val min = label("—")
        val close = label("✕")
        bar.addView(title)
        bar.addView(min)
        bar.addView(close)

        val webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            addJavascriptInterface(Bridge(), "Android")
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    view?.evaluateJavascript(JS, null)
                }
            }
            layoutParams = LinearLayout.LayoutParams(match, dp(340))
            loadUrl("file:///android_asset/index.html")
        }

        container.addView(bar)
        container.addView(webView)

        val p = WindowManager.LayoutParams(
            dp(300), wrap,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        p.gravity = Gravity.TOP or Gravity.START
        p.x = dp(20)
        p.y = dp(80)

        var sx = 0f
        var sy = 0f
        var px = 0
        var py = 0
        bar.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    sx = e.rawX; sy = e.rawY; px = p.x; py = p.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    p.x = px + (e.rawX - sx).toInt()
                    p.y = py + (e.rawY - sy).toInt()
                    manager.updateViewLayout(container, p)
                    true
                }
                else -> false
            }
        }
        min.setOnClickListener {
            val open = webView.visibility != View.VISIBLE
            webView.visibility = if (open) View.VISIBLE else View.GONE
            min.text = if (open) "—" else "▢"
            manager.updateViewLayout(container, p)
        }
        close.setOnClickListener { stopSelf() }

        manager.addView(container, p)
        box = container
        web = webView
    }

    override fun onDestroy() {
        web?.destroy()
        box?.let { wm?.removeView(it) }
        box = null
        super.onDestroy()
    }

    inner class Bridge {
        @JavascriptInterface
        fun copy(text: String) {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("nabat", text))
        }
    }

    companion object {
        private const val JS = """
            Object.defineProperty(navigator,'clipboard',{configurable:true,value:{
              writeText:function(t){Android.copy(t);return Promise.resolve();}}});
        """
    }
}
