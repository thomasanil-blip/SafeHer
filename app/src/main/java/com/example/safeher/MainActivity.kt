package com.example.safeher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var btnSos: Button
    private lateinit var status: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var active = false

    private val calculator =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK && !active) toggleSos()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        btnSos = findViewById(R.id.btnSos)
        status = findViewById(R.id.tvStatus)

        btnSos.setOnClickListener { toggleSos() }
        findViewById<Button>(R.id.btnCall).setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
        }
        findViewById<Button>(R.id.btnCalc).setOnClickListener {
            calculator.launch(Intent(this, CalcActivity::class.java))
        }
    }

    // Simulation only: nothing is sent and no location is read
    private fun toggleSos() {
        active = !active
        handler.removeCallbacksAndMessages(null)
        btnSos.text = if (active) "I'M SAFE" else "SOS"
        status.text = if (active) "DEMO: sending alert..." else "DEMO: no active alert"
        if (active) handler.postDelayed({
            status.text = "DEMO: responder 400 m away is on the way"
        }, 3000)
    }
}