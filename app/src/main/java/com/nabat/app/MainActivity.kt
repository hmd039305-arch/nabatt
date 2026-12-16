package com.nabat.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            setBackgroundColor(0xFF0F2A2A.toInt())
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        val title = TextView(this).apply {
            text = "اسم · نبات · حيوان"
            textSize = 26f
            setTextColor(-1)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 40)
        }
        val start = Button(this).apply { text = "تشغيل النافذة العائمة" }
        val stop = Button(this).apply { text = "إيقاف النافذة" }

        start.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                )
                Toast.makeText(this, "فعّل «السماح بالظهور فوق التطبيقات» ثم ارجع واضغط تشغيل", Toast.LENGTH_LONG).show()
            } else {
                startForegroundService(Intent(this, FloatService::class.java))
                moveTaskToBack(true)
            }
        }
        stop.setOnClickListener { stopService(Intent(this, FloatService::class.java)) }

        root.addView(title)
        root.addView(start)
        root.addView(stop)
        setContentView(root)
    }
}
