package com.example.gramakalyana

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CoordinatorActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_coordinator)

        // 🔥 ADD THIS (CUSTOM BACK BUTTON)
        val backBtn = findViewById<TextView>(R.id.backBtn)
        backBtn.setOnClickListener {
            finish()
        }

        val registerBtn = findViewById<Button>(R.id.registerMatchBtn)
        val updateBtn = findViewById<Button>(R.id.updateScoreBtn)

        registerBtn.setOnClickListener {
            val intent = Intent(this, CreateMatchActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        updateBtn.setOnClickListener {
            val intent = Intent(this, UpdateScoreListActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }
}