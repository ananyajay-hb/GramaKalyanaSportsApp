package com.example.gramakalyana

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val username = findViewById<EditText>(R.id.usernameInput)
        val password = findViewById<EditText>(R.id.passwordInput)

        val viewerBtn = findViewById<Button>(R.id.loginViewer)
        val coordinatorBtn = findViewById<Button>(R.id.loginCoordinator)
        val createAccountBtn = findViewById<Button>(R.id.createAccountBtn)

        val ref = FirebaseDatabase.getInstance().getReference("users")

        // 🔥 PASSWORD TOGGLE FUNCTION
        fun togglePassword(field: EditText) {
            val isVisible =
                field.inputType == (android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)

            if (isVisible) {
                field.inputType =
                    android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            } else {
                field.inputType =
                    android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            }

            field.setSelection(field.text.length)
        }

        // 🔥 EYE ICON CLICK
        password.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val drawableEnd = password.compoundDrawables[2]
                if (drawableEnd != null &&
                    event.rawX >= (password.right - drawableEnd.bounds.width())
                ) {
                    togglePassword(password)
                    return@setOnTouchListener true
                }
            }
            false
        }

        // 👤 VIEWER LOGIN
        viewerBtn.setOnClickListener {

            val user = username.text.toString().trim()
            val pass = password.text.toString().trim()

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter username & password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            ref.child(user).get().addOnSuccessListener {

                if (!it.exists()) {
                    Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val dbPass = it.child("password").value.toString()

                if (dbPass == pass) {
                    val intent = Intent(this, ViewerActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                } else {
                    Toast.makeText(this, "Wrong password", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // 🧑‍💼 COORDINATOR LOGIN
        coordinatorBtn.setOnClickListener {

            val user = username.text.toString().trim()
            val pass = password.text.toString().trim()

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter username & password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (user == "coordinator" && pass == "12345678") {
                val intent = Intent(this, CoordinatorActivity::class.java)
                startActivity(intent)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            } else {
                Toast.makeText(this, "Invalid coordinator credentials", Toast.LENGTH_SHORT).show()
            }
        }

        // 🔥 CREATE ACCOUNT
        createAccountBtn.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}