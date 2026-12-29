package com.ironman.vpn

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.VpnService
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var powerBtn: Button
    private var connected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val gold = Color.parseColor("#FFC107")
        val red = Color.parseColor("#D32F2F")

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0A0A0A"))
            setPadding(60, 60, 60, 60)
        }

        val title = TextView(this).apply {
            text = "IRON MAN"
            textSize = 42f
            setTextColor(red)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "V P N"
            textSize = 24f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 80)
        }

        powerBtn = Button(this).apply {
            text = "⏻"
            textSize = 70f
            setTextColor(Color.WHITE)
            background = circle(Color.parseColor("#212121"), red)
            setOnClickListener {
                if (connected) disconnect() else startVpn()
            }
        }

        status = TextView(this).apply {
            text = "DISCONNECTED"
            textSize = 18f
            setTextColor(Color.GRAY)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 80, 0, 20)
        }

        val hint = TextView(this).apply {
            text = "Tap the arc reactor to connect"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(powerBtn, LinearLayout.LayoutParams(420, 420))
        layout.addView(status)
        layout.addView(hint)
        setContentView(layout)
    }

    private fun circle(fill: Int, stroke: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(fill)
            setStroke(14, stroke)
        }
    }

    private fun startVpn() {
        val intent = VpnService.prepare(this)
        if (intent != null) {
            startActivityForResult(intent, 1)
        } else {
            onActivityResult(1, RESULT_OK, null)
        }
    }

    private fun disconnect() {
        stopService(Intent(this, IronVpnService::class.java))
        connected = false
        status.text = "DISCONNECTED"
        status.setTextColor(Color.GRAY)
        powerBtn.background = circle(
            Color.parseColor("#212121"),
            Color.parseColor("#D32F2F")
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) {
            startService(Intent(this, IronVpnService::class.java))
            connected = true
            status.text = "CONNECTED"
            status.setTextColor(Color.parseColor("#00E5FF"))
            powerBtn.background = circle(
                Color.parseColor("#00333A"),
                Color.parseColor("#00E5FF")
            )
            powerBtn.setTextColor(Color.parseColor("#00E5FF"))
        }
    }
}
