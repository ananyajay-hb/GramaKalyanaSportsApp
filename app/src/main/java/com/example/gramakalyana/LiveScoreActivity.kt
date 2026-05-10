package com.example.gramakalyana

import android.os.Bundle
import android.graphics.Typeface
import android.view.animation.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class LiveScoreActivity : AppCompatActivity() {

    private var scoreA = 0
    private var scoreB = 0
    private var sport = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_live_score)

        val backBtn = findViewById<TextView>(R.id.backBtn)
        backBtn.setOnClickListener { finish() }

        val scoreText = findViewById<TextView>(R.id.scoreText)
        val containerA = findViewById<LinearLayout>(R.id.teamAPlayersContainer)
        val containerB = findViewById<LinearLayout>(R.id.teamBPlayersContainer)
        val finishBtn = findViewById<Button>(R.id.finishMatchBtn)

        val matchId = intent.getStringExtra("matchId") ?: return

        val ref = FirebaseDatabase.getInstance()
            .getReference("matches/$matchId")

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                containerA.removeAllViews()
                containerB.removeAllViews()

                val teamA = snapshot.child("teamA").getValue(String::class.java) ?: ""
                val teamB = snapshot.child("teamB").getValue(String::class.java) ?: ""

                sport = snapshot.child("sport").getValue(String::class.java) ?: ""

                scoreA = snapshot.child("scoreA").getValue(Int::class.java) ?: 0
                scoreB = snapshot.child("scoreB").getValue(Int::class.java) ?: 0

                scoreText.text = formatMatchScore(teamA, teamB)

                // 🔥 SCORE PULSE ANIMATION
                val pulse = ScaleAnimation(
                    1f, 1.15f, 1f, 1.15f,
                    Animation.RELATIVE_TO_SELF, 0.5f,
                    Animation.RELATIVE_TO_SELF, 0.5f
                )
                pulse.duration = 150
                pulse.repeatMode = Animation.REVERSE
                pulse.repeatCount = 1
                scoreText.startAnimation(pulse)

                val playersA = snapshot.child("teamAPlayers").children
                val playersB = snapshot.child("teamBPlayers").children

                // 🔵 TEAM A
                for (player in playersA) {

                    val name = player.child("name").getValue(String::class.java) ?: ""
                    var playerScore = getSafeScore(player)

                    val card = createPlayerCard(name, playerScore) {

                        playerScore++
                        scoreA++

                        player.ref.child("score").setValue(playerScore)

                        val update = HashMap<String, Any>()
                        update["scoreA"] = scoreA
                        update["status"] = "live"

                        ref.updateChildren(update)
                    }

                    containerA.addView(card)
                }

                // 🔴 TEAM B
                for (player in playersB) {

                    val name = player.child("name").getValue(String::class.java) ?: ""
                    var playerScore = getSafeScore(player)

                    val card = createPlayerCard(name, playerScore) {

                        playerScore++
                        scoreB++

                        player.ref.child("score").setValue(playerScore)

                        val update = HashMap<String, Any>()
                        update["scoreB"] = scoreB
                        update["status"] = "live"

                        ref.updateChildren(update)
                    }

                    containerB.addView(card)
                }

                // 🏁 FINISH MATCH (MOTM WORKING)
                finishBtn.setOnClickListener {

                    val matchRef = FirebaseDatabase.getInstance()
                        .getReference("matches")
                        .child(matchId)

                    matchRef.get().addOnSuccessListener { freshSnapshot ->

                        var bestPlayer = ""
                        var highestScore = -1

                        fun getScore(p: DataSnapshot): Int {
                            return when (val v = p.child("score").value) {
                                is Long -> v.toInt()
                                is Int -> v
                                is String -> v.toIntOrNull() ?: 0
                                else -> 0
                            }
                        }

                        for (p in freshSnapshot.child("teamAPlayers").children) {
                            val name = p.child("name").value?.toString() ?: ""
                            val score = getScore(p)
                            if (score > highestScore) {
                                highestScore = score
                                bestPlayer = name
                            }
                        }

                        for (p in freshSnapshot.child("teamBPlayers").children) {
                            val name = p.child("name").value?.toString() ?: ""
                            val score = getScore(p)
                            if (score > highestScore) {
                                highestScore = score
                                bestPlayer = name
                            }
                        }

                        if (bestPlayer.isEmpty()) bestPlayer = "No Player"

                        val updates = HashMap<String, Any>()
                        updates["status"] = "finished"
                        updates["manOfTheMatch"] = bestPlayer

                        matchRef.updateChildren(updates)

                        Toast.makeText(this@LiveScoreActivity, "MOTM: $bestPlayer", Toast.LENGTH_LONG).show()
                        finish()
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun getSafeScore(player: DataSnapshot): Int {
        return when (val value = player.child("score").value) {
            is Long -> value.toInt()
            is Int -> value
            is String -> value.toIntOrNull() ?: 0
            else -> 0
        }
    }

    private fun createPlayerCard(name: String, score: Int, onClick: () -> Unit): LinearLayout {

        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(30, 30, 30, 30)
        card.setBackgroundResource(R.drawable.card_bg)
        card.elevation = 10f

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 20, 0, 20)
        card.layoutParams = params

        val nameTv = TextView(this)
        nameTv.text = name
        nameTv.textSize = 16f
        nameTv.setTypeface(null, Typeface.BOLD)

        val scoreTv = TextView(this)
        scoreTv.text = getScoreLabel(score)
        scoreTv.textSize = 18f
        scoreTv.setTypeface(null, Typeface.BOLD)
        scoreTv.setPadding(0, 8, 0, 0)

        // 🔥 HIGHLIGHT TOP PLAYER
        if (score >= 5) {
            card.setBackgroundColor(0xFFE8F5E9.toInt())
        }

        card.addView(nameTv)
        card.addView(scoreTv)

        card.setOnClickListener {

            // 🔥 CARD ANIMATION
            val scale = ScaleAnimation(
                1f, 1.08f, 1f, 1.08f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
            )
            scale.duration = 120
            scale.repeatMode = Animation.REVERSE
            scale.repeatCount = 1

            val flash = AlphaAnimation(0.6f, 1f)
            flash.duration = 120

            card.startAnimation(scale)
            card.startAnimation(flash)

            onClick()
        }

        return card
    }

    private fun getScoreLabel(score: Int): String {
        return when (sport) {
            "Cricket" -> "Runs: $score"
            "Football" -> "Goals: $score"
            "Shuttle" -> "Points: $score"
            "Volleyball" -> "Points: $score"
            "Kabaddi" -> "Points: $score"
            else -> "Score: $score"
        }
    }

    private fun formatMatchScore(teamA: String, teamB: String): String {
        return when (sport) {
            "Cricket" -> "$teamA $scoreA/$scoreB"
            else -> "$teamA $scoreA - $scoreB $teamB"
        }
    }
}