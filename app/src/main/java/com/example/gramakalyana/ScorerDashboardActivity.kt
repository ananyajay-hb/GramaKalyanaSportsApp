package com.example.gramakalyana

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ScorerDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scorer_dashboard)

        val backBtn = findViewById<TextView>(R.id.backBtn)
        val startButton = findViewById<Button>(R.id.startLiveButton)

        // 🔙 BACK
        backBtn.setOnClickListener {
            finish()
        }

        // ▶️ START LIVE SCORING
        startButton.setOnClickListener {

            val intent = Intent(this, CreateMatchActivity::class.java)

            // 🔥 Optional: pass role (future use)
            intent.putExtra("role", "scorer")

            startActivity(intent)

            overridePendingTransition(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
        }
    }
}