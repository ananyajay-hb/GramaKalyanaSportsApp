package com.example.gramakalyana

import android.app.*
import android.graphics.Typeface
import android.os.Bundle
import android.view.animation.AlphaAnimation
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import java.util.*

class CreateMatchActivity : AppCompatActivity() {

    private var selectedDate = ""
    private var selectedTime = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_match)

        val backBtn = findViewById<TextView>(R.id.backBtn)
        backBtn.setOnClickListener { finish() }

        val teamAInput = findViewById<EditText>(R.id.teamAInput)
        val teamBInput = findViewById<EditText>(R.id.teamBInput)

        val teamAContainer = findViewById<LinearLayout>(R.id.teamAContainer)
        val teamBContainer = findViewById<LinearLayout>(R.id.teamBContainer)

        val addPlayerA = findViewById<Button>(R.id.addPlayerA)
        val addPlayerB = findViewById<Button>(R.id.addPlayerB)

        val dateBtn = findViewById<Button>(R.id.dateBtn)
        val timeBtn = findViewById<Button>(R.id.timeBtn)
        val startBtn = findViewById<Button>(R.id.startMatchBtn)

        val spinner = findViewById<Spinner>(R.id.sportSpinner)
        val sports = arrayOf("Kabaddi", "Volleyball", "Cricket", "Football", "Shuttle")
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, sports)

        addPlayerA.setOnClickListener {
            showPlayerDialog { name, age, role ->
                val card = createPlayerCard(name, age, role, teamAContainer)
                teamAContainer.addView(card)
                animateCard(card)
            }
        }

        addPlayerB.setOnClickListener {
            showPlayerDialog { name, age, role ->
                val card = createPlayerCard(name, age, role, teamBContainer)
                teamBContainer.addView(card)
                animateCard(card)
            }
        }

        dateBtn.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                selectedDate = "$d/${m + 1}/$y"
                dateBtn.text = selectedDate
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        timeBtn.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, h, min ->
                selectedTime = String.format("%02d:%02d", h, min)
                timeBtn.text = selectedTime
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        startBtn.setOnClickListener {

            val teamA = teamAInput.text.toString()
            val teamB = teamBInput.text.toString()
            val sport = spinner.selectedItem.toString()

            if (teamA.isEmpty() || teamB.isEmpty()) {
                Toast.makeText(this, "Enter team names", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val ref = FirebaseDatabase.getInstance().getReference("matches")
            val matchId = ref.push().key!!

            val teamAPlayers = mutableListOf<Map<String, Any>>()
            val teamBPlayers = mutableListOf<Map<String, Any>>()

            // 🔵 TEAM A FIXED
            for (i in 0 until teamAContainer.childCount) {

                val card = teamAContainer.getChildAt(i) as LinearLayout

                var name = ""
                var age = ""
                var role = ""

                for (j in 0 until card.childCount) {

                    val view = card.getChildAt(j)

                    if (view is TextView) {

                        val text = view.text.toString()

                        if (
                            !text.startsWith("Age:") &&
                            !text.startsWith("Role:") &&
                            text != "Edit" &&
                            text != "Remove"
                        ) {
                            name = text
                        } else if (text.startsWith("Age:")) {
                            age = text.replace("Age:", "").trim()
                        } else if (text.startsWith("Role:")) {
                            role = text.replace("Role:", "").trim()
                        }
                    }
                }

                if (name.isNotEmpty()) {
                    teamAPlayers.add(
                        mapOf(
                            "name" to name,
                            "age" to age,
                            "role" to role,
                            "score" to 0
                        )
                    )
                }
            }

            // 🔴 TEAM B FIXED
            for (i in 0 until teamBContainer.childCount) {

                val card = teamBContainer.getChildAt(i) as LinearLayout

                var name = ""
                var age = ""
                var role = ""

                for (j in 0 until card.childCount) {

                    val view = card.getChildAt(j)

                    if (view is TextView) {

                        val text = view.text.toString()

                        if (
                            !text.startsWith("Age:") &&
                            !text.startsWith("Role:") &&
                            text != "Edit" &&
                            text != "Remove"
                        ) {
                            name = text
                        } else if (text.startsWith("Age:")) {
                            age = text.replace("Age:", "").trim()
                        } else if (text.startsWith("Role:")) {
                            role = text.replace("Role:", "").trim()
                        }
                    }
                }

                if (name.isNotEmpty()) {
                    teamBPlayers.add(
                        mapOf(
                            "name" to name,
                            "age" to age,
                            "role" to role,
                            "score" to 0
                        )
                    )
                }
            }

            val matchData = mapOf(
                "teamA" to teamA,
                "teamB" to teamB,
                "sport" to sport,
                "date" to selectedDate,
                "time" to selectedTime,
                "status" to "upcoming",
                "scoreA" to 0,
                "scoreB" to 0,
                "teamAPlayers" to teamAPlayers,
                "teamBPlayers" to teamBPlayers
            )

            ref.child(matchId).setValue(matchData)

            Toast.makeText(this, "Match Created Successfully", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun showPlayerDialog(onConfirm: (String, String, String) -> Unit) {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(40, 20, 40, 10)

        val name = EditText(this)
        name.hint = "Player Name"

        val age = EditText(this)
        age.hint = "Age"
        age.inputType = android.text.InputType.TYPE_CLASS_NUMBER   // 🔥 FIX

        val role = EditText(this)
        role.hint = "Role"

        layout.addView(name)
        layout.addView(age)
        layout.addView(role)

        AlertDialog.Builder(this)
            .setTitle("Add Player")
            .setView(layout)
            .setPositiveButton("Confirm") { _, _ ->

                val nameText = name.text.toString().trim()
                val ageText = age.text.toString().trim()
                val roleText = role.text.toString().trim()

                // 🔥 VALIDATION
                if (nameText.isEmpty()) {
                    Toast.makeText(this, "Enter player name", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (ageText.isEmpty()) {
                    Toast.makeText(this, "Enter age", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val ageValue = ageText.toIntOrNull()
                if (ageValue == null || ageValue < 5 || ageValue > 60) {
                    Toast.makeText(this, "Enter valid age (5–60)", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (roleText.isEmpty()) {
                    Toast.makeText(this, "Enter role", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                onConfirm(nameText, ageText, roleText)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun createPlayerCard(name: String, age: String, role: String, parent: LinearLayout): LinearLayout {

        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setBackgroundResource(R.drawable.card_bg)
        card.setPadding(30, 30, 30, 30)
        card.elevation = 8f

        val nameTv = TextView(this)
        nameTv.text = name
        nameTv.setTypeface(null, Typeface.BOLD)

        val ageTv = TextView(this)
        ageTv.text = "Age: $age"

        val roleTv = TextView(this)
        roleTv.text = "Role: $role"

        val editBtn = Button(this)
        editBtn.text = "Edit"

        val deleteBtn = Button(this)
        deleteBtn.text = "Remove"

        deleteBtn.setOnClickListener { parent.removeView(card) }

        editBtn.setOnClickListener {
            showPlayerDialog { newName, newAge, newRole ->
                nameTv.text = newName
                ageTv.text = "Age: $newAge"
                roleTv.text = "Role: $newRole"
            }
        }

        card.addView(nameTv)
        card.addView(ageTv)
        card.addView(roleTv)
        card.addView(editBtn)
        card.addView(deleteBtn)

        return card
    }

    private fun animateCard(view: LinearLayout) {
        val anim = AlphaAnimation(0f, 1f)
        anim.duration = 300
        view.startAnimation(anim)
    }
}