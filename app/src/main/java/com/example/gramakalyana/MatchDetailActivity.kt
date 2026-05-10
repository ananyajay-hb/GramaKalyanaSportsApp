package com.example.gramakalyana

import android.app.AlertDialog
import android.graphics.Typeface
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class MatchDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_match_detail)

        val backBtn = findViewById<TextView>(R.id.backBtn)
        backBtn.setOnClickListener { finish() }

        val container = findViewById<LinearLayout>(R.id.detailContainer)
        val matchId = intent.getStringExtra("matchId") ?: return

        val ref = FirebaseDatabase.getInstance().getReference("matches/$matchId")

        ref.addListenerForSingleValueEvent(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                container.removeAllViews()

                val teamA = snapshot.child("teamA").getValue(String::class.java) ?: ""
                val teamB = snapshot.child("teamB").getValue(String::class.java) ?: ""
                val sport = snapshot.child("sport").getValue(String::class.java) ?: ""

                val scoreA = snapshot.child("scoreA").getValue(Int::class.java) ?: 0
                val scoreB = snapshot.child("scoreB").getValue(Int::class.java) ?: 0

                val status = snapshot.child("status").getValue(String::class.java) ?: ""
                val motm = snapshot.child("manOfTheMatch").getValue(String::class.java) ?: "N/A"

                // 🔷 TITLE CARD
                val titleCard = LinearLayout(this@MatchDetailActivity)
                titleCard.orientation = LinearLayout.VERTICAL
                titleCard.setPadding(40, 40, 40, 40)
                titleCard.setBackgroundResource(R.drawable.card_bg)
                titleCard.elevation = 10f

                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 20, 0, 20)
                titleCard.layoutParams = params

                val title = TextView(this@MatchDetailActivity)
                title.text = "$teamA vs $teamB"
                title.textSize = 20f
                title.setTypeface(null, Typeface.BOLD)

                val scoreTv = TextView(this@MatchDetailActivity)
                scoreTv.text = "Score: $scoreA - $scoreB"
                scoreTv.textSize = 16f
                scoreTv.setTypeface(null, Typeface.BOLD)

                titleCard.addView(title)
                titleCard.addView(scoreTv)

                // 🏆 MOTM
                if (status == "finished" && motm != "N/A") {

                    val motmLabel = TextView(this@MatchDetailActivity)
                    motmLabel.text = "Man of the Match"
                    motmLabel.setPadding(0, 20, 0, 5)
                    motmLabel.setTypeface(null, Typeface.BOLD)

                    val motmTv = TextView(this@MatchDetailActivity)
                    motmTv.text = "👑 $motm"
                    motmTv.textSize = 18f
                    motmTv.setTypeface(null, Typeface.BOLD)
                    motmTv.setTextColor(0xFF16A34A.toInt())

                    titleCard.addView(motmLabel)
                    titleCard.addView(motmTv)
                }

                container.addView(titleCard)

                // 🔵 TEAM A
                addSectionTitle(container, "Team A Players")
                val playersA = snapshot.child("teamAPlayers").children

                var indexA = 1
                for (p in playersA) {
                    addPlayerCard(container, p, indexA, sport)
                    indexA++
                }

                // 🔴 TEAM B
                addSectionTitle(container, "Team B Players")
                val playersB = snapshot.child("teamBPlayers").children

                var indexB = 1
                for (p in playersB) {
                    addPlayerCard(container, p, indexB, sport)
                    indexB++
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun addSectionTitle(container: LinearLayout, text: String) {
        val tv = TextView(this)
        tv.text = text
        tv.textSize = 18f
        tv.setTypeface(null, Typeface.BOLD)
        tv.setPadding(0, 20, 0, 10)
        container.addView(tv)
    }

    private fun addPlayerCard(
        container: LinearLayout,
        p: DataSnapshot,
        playerNumber: Int,
        sport: String
    ) {

        val name = p.child("name").getValue(String::class.java) ?: ""
        val age = p.child("age").getValue(String::class.java) ?: "N/A"
        val role = p.child("role").getValue(String::class.java) ?: "N/A"
        val score = p.child("score").getValue(Int::class.java) ?: 0

        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setBackgroundResource(R.drawable.card_bg)
        card.setPadding(30, 30, 30, 30)
        card.elevation = 8f

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 16, 0, 16)
        card.layoutParams = params

        val title = TextView(this)
        title.text = "Player $playerNumber"

        val nameTv = TextView(this)
        nameTv.text = name
        nameTv.textSize = 16f
        nameTv.setTypeface(null, Typeface.BOLD)

        val ageTv = TextView(this)
        ageTv.text = "Age: $age"

        val roleTv = TextView(this)
        roleTv.text = "Role: $role"

        val scoreTv = TextView(this)
        scoreTv.text = getScoreLabel(sport, score)
        scoreTv.setTypeface(null, Typeface.BOLD)

        card.addView(title)
        card.addView(nameTv)
        card.addView(ageTv)
        card.addView(roleTv)
        card.addView(scoreTv)

        card.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(name)
                .setMessage("Age: $age\nRole: $role\n${getScoreLabel(sport, score)}")
                .setPositiveButton("OK", null)
                .show()
        }

        container.addView(card)
    }

    private fun getScoreLabel(sport: String, score: Int): String {
        return when (sport) {
            "Cricket" -> "Runs: $score"
            "Football" -> "Goals: $score"
            "Shuttle" -> "Points: $score"
            "Volleyball" -> "Points: $score"
            "Kabaddi" -> "Points: $score"
            else -> "Score: $score"
        }
    }
}