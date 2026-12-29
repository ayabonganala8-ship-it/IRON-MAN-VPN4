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
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var account: TextView
    private lateinit var powerBtn: Button
    private var connected = false
    private var network = "MTN"

    private val navy = Color.parseColor("#041A33")
    private val card = Color.parseColor("#0A2440")
    private val gold = Color.parseColor("#D4AF37")
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(navy)
            setPadding(45, 55, 45, 55)
        }

        fun rounded(fill: Int, stroke: Int): GradientDrawable {
            return GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 45f
                setColor(fill)
                setStroke(3, stroke)
            }
        }

        fun label(text: String, size: Float, color: Int, bold: Boolean = false): TextView {
            return TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(color)
                if (bold) typeface = Typeface.DEFAULT_BOLD
            }
        }

        fun box(): LinearLayout {
            return LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded(card, gold)
                setPadding(45, 40, 45, 40)
            }
        }

        fun space(height: Int): TextView {
            return TextView(this).apply {
                text = ""
                textSize = 1f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, height
                )
            }
        }

        val title = label("🛡  SALVATION MAHUMANE VPN", 20f, white, true)
        title.gravity = Gravity.CENTER
        layout.addView(title)

        val subtitle = label("PRIVATE VPN", 14f, gold, true)
        subtitle.gravity = Gravity.CENTER
        layout.addView(subtitle)
        layout.addView(space(45))

        val serverBox = box()
        serverBox.addView(label("🇿🇦  South Africa", 22f, white, true))
        serverBox.addView(label("Tap to view assigned server details", 14f, Color.LTGRAY))
        layout.addView(serverBox)
        layout.addView(space(35))

        val networks = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        listOf("MTN", "Cell C", "Telkom").forEach { name ->
            val btn = Button(this).apply {
                text = name
                textSize = 16f
                setTextColor(Color.BLACK)
                background = rounded(gold, gold)
                setOnClickListener {
                    network = name
                    account.text = "Account: $network"
                    Toast.makeText(this@MainActivity, name, Toast.LENGTH_SHORT).show()
                }
            }
            networks.addView(
                btn,
                LinearLayout.LayoutParams(0, 150, 1f).apply {
                    setMargins(6, 0, 6, 0)
                }
            )
        }
        layout.addView(networks)
        layout.addView(space(35))

        val statsBox = box()
        statsBox.addView(label("UPLOADED       DOWNLOADED       LATENCY", 13f, Color.LTGRAY, true))
        statsBox.addView(label("0 KB                  0 KB                  -- ms", 20f, white, true))
        layout.addView(statsBox)
        layout.addView(space(35))

        val trialBox = box()
        trialBox.addView(label("Free Trial", 28f, white, true))
        status = label("NOT ACTIVE", 17f, gold, true)
        trialBox.addView(status)
        trialBox.addView(space(25))
        account = label("Account: MTN", 17f, white)
        trialBox.addView(account)
        layout.addView(trialBox)
        layout.addView(space(35))

        val codeInput = EditText(this).apply {
            hint = "Enter activation code"
            setHintTextColor(Color.GRAY)
            setTextColor(white)
            background = rounded(card, gold)
            setPadding(40, 35, 40, 35)
        }
        layout.addView(codeInput)
        layout.addView(space(25))

        val activateBtn = Button(this).apply {
            text = "ACTIVATE"
            textSize = 18f
            setTextColor(Color.BLACK)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(gold, gold)
            setOnClickListener {
                if (codeInput.text.toString().trim().length >= 6) {
                    status.text = "ACTIVE"
                    status.setTextColor(Color.parseColor("#4CAF50"))
                    Toast.makeText(this@MainActivity, "Activated", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, "Enter a valid code", Toast.LENGTH_SHORT).show()
                }
            }
        }
        layout.addView(activateBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 160
        ))
        layout.addView(space(45))

        powerBtn = Button(this).apply {
            text = "CONNECT"
            textSize = 22f
            setTextColor(Color.BLACK)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(gold, gold)
            setOnClickListener {
                if (connected) disconnect() else startVpn()
            }
        }
        layout.addView(powerBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 190
        ))

        val scroll = ScrollView(this).apply {
            setBackgroundColor(navy)
            addView(layout)
        }
        setContentView(scroll)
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
        powerBtn.text = "CONNECT"
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) {
            startService(Intent(this, IronVpnService::class.java))
            connected = true
            powerBtn.text = "DISCONNECT"
        }
    }
}
