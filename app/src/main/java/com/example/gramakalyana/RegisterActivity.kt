package com.example.gramakalyana

import android.os.Bundle
import android.view.MotionEvent
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val username = findViewById<EditText>(R.id.newUsername)
        val password = findViewById<EditText>(R.id.newPassword)
        val confirmPassword = findViewById<EditText>(R.id.confirmPassword)
        val registerBtn = findViewById<Button>(R.id.registerBtn)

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

        // 🔥 PASSWORD FIELD EYE CLICK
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

        // 🔥 CONFIRM PASSWORD EYE CLICK
        confirmPassword.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val drawableEnd = confirmPassword.compoundDrawables[2]
                if (drawableEnd != null &&
                    event.rawX >= (confirmPassword.right - drawableEnd.bounds.width())
                ) {
                    togglePassword(confirmPassword)
                    return@setOnTouchListener true
                }
            }
            false
        }

        // 🔥 REGISTER LOGIC
        registerBtn.setOnClickListener {

            val user = username.text.toString().trim()
            val pass = password.text.toString().trim()
            val confirm = confirmPassword.text.toString().trim()

            if (user.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass != confirm) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass.length < 8 || !pass.any { it.isDigit() } || !pass.any { it.isLetter() }) {
                Toast.makeText(this, "Password must be 8+ chars with letters & numbers", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            ref.child(user).get().addOnSuccessListener {
                if (it.exists()) {
                    Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show()
                } else {
                    ref.child(user).child("password").setValue(pass)
                    Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}