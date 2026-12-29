package com.ironman.vpn

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(60, 60, 60, 60)
        }

        val title = TextView(this).apply {
            text = "IRON MAN VPN"
            textSize = 32f
            setTextColor(Color.RED)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "Disconnected"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 60, 0, 60)
        }

        val connectBtn = Button(this).apply {
            text = "CONNECT"
            textSize = 20f
            setOnClickListener { startVpn() }
        }

        val disconnectBtn = Button(this).apply {
            text = "DISCONNECT"
            textSize = 20f
            setOnClickListener {
                stopService(Intent(this@MainActivity, IronVpnService::class.java))
                status.text = "Disconnected"
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(connectBtn)
        layout.addView(disconnectBtn)
        setContentView(layout)
    }

    private fun startVpn() {
        val intent = VpnService.prepare(this)
        if (intent != null) {
            startActivityForResult(intent, 1)
        } else {
            onActivityResult(1, RESULT_OK, null)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) {
            startService(Intent(this, IronVpnService::class.java))
            status.text = "Connected"
        }
    }
}
