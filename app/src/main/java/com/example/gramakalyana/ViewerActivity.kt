package com.example.gramakalyana

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class ViewerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_viewer)

        val backBtn = findViewById<TextView>(R.id.backBtn)
        backBtn.setOnClickListener { finish() }

        // 🏆 LEADERBOARD BUTTON
        val leaderboardBtn = findViewById<ImageView>(R.id.leaderboardBtn)
        leaderboardBtn.setOnClickListener {
            val intent = Intent(this, LeaderboardActivity::class.java)
            startActivity(intent)
        }

        val liveContainer = findViewById<LinearLayout>(R.id.liveContainer)
        val upcomingContainer = findViewById<LinearLayout>(R.id.upcomingContainer)
        val finishedContainer = findViewById<LinearLayout>(R.id.finishedContainer)

        val ref = FirebaseDatabase.getInstance().getReference("matches")

        ref.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                liveContainer.removeAllViews()
                upcomingContainer.removeAllViews()
                finishedContainer.removeAllViews()

                for (match in snapshot.children) {

                    val matchId = match.key ?: continue
                    val teamA = match.child("teamA").getValue(String::class.java) ?: ""
                    val teamB = match.child("teamB").getValue(String::class.java) ?: ""

                    val scoreA = match.child("scoreA").getValue(Int::class.java) ?: 0
                    val scoreB = match.child("scoreB").getValue(Int::class.java) ?: 0

                    val sport = match.child("sport").getValue(String::class.java) ?: ""
                    val status = match.child("status").getValue(String::class.java) ?: "upcoming"

                    val date = match.child("date").getValue(String::class.java) ?: ""
                    val time = match.child("time").getValue(String::class.java) ?: ""

                    val card = LinearLayout(this@ViewerActivity)
                    card.orientation = LinearLayout.VERTICAL
                    card.setPadding(40, 40, 40, 40)

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 24, 0, 24)
                    card.layoutParams = params

                    card.setBackgroundColor(0xFFFFFFFF.toInt())
                    card.elevation = 8f

                    val title = TextView(this@ViewerActivity)
                    title.text = "$teamA vs $teamB"
                    title.textSize = 18f
                    title.setTextColor(0xFF111827.toInt())
                    title.setTypeface(null, android.graphics.Typeface.BOLD)

                    val sportTv = TextView(this@ViewerActivity)
                    sportTv.text = sport
                    sportTv.textSize = 13f
                    sportTv.setTextColor(0xFF6B7280.toInt())

                    val score = TextView(this@ViewerActivity)
                    score.text = formatScore(sport, scoreA, scoreB)
                    score.textSize = 16f
                    score.setTextColor(0xFF374151.toInt())

                    val dateTime = TextView(this@ViewerActivity)
                    dateTime.text = "$date $time"
                    dateTime.textSize = 14f
                    dateTime.setTextColor(0xFF6B7280.toInt())

                    val shareBtn = Button(this@ViewerActivity)
                    shareBtn.text = "Share"
                    shareBtn.setTextColor(0xFFFFFFFF.toInt())
                    shareBtn.setBackgroundColor(0xFF1E3A8A.toInt())

                    val btnParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    btnParams.gravity = Gravity.END
                    btnParams.setMargins(0, 16, 0, 0)
                    shareBtn.layoutParams = btnParams

                    shareBtn.setOnClickListener {

                        val shareText = when (status) {

                            "live" -> """
🔴 LIVE MATCH

$teamA vs $teamB
Current Score: $scoreA - $scoreB
""".trimIndent()

                            "upcoming" -> """
🟡 UPCOMING MATCH

$teamA vs $teamB
Scheduled at: $date $time
""".trimIndent()

                            "finished" -> {
                                val winner = when {
                                    scoreA > scoreB -> teamA
                                    scoreB > scoreA -> teamB
                                    else -> "Draw"
                                }

                                """
🏆 MATCH RESULT

$teamA vs $teamB
Final Score: $scoreA - $scoreB
Winner: $winner
""".trimIndent()
                            }

                            else -> "Match Details"
                        }

                        val intent = Intent(Intent.ACTION_SEND)
                        intent.type = "text/plain"
                        intent.putExtra(Intent.EXTRA_TEXT, shareText)

                        startActivity(Intent.createChooser(intent, "Share via"))
                    }

                    card.addView(title)
                    card.addView(sportTv)
                    card.addView(score)
                    card.addView(dateTime)

                    if (status == "finished") {

                        val mom = match.child("manOfTheMatch").getValue(String::class.java) ?: "N/A"

                        val momText = TextView(this@ViewerActivity)
                        momText.text = "👑 Man of the Match: $mom"
                        momText.textSize = 14f
                        momText.setTextColor(0xFF1E3A8A.toInt())

                        val momParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        momParams.setMargins(0, 10, 0, 0)
                        momText.layoutParams = momParams

                        card.addView(momText)
                    }

                    card.addView(shareBtn)

                    card.setOnClickListener {
                        val intent = Intent(this@ViewerActivity, MatchDetailActivity::class.java)
                        intent.putExtra("matchId", matchId)
                        startActivity(intent)
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    }

                    when (status) {
                        "live" -> liveContainer.addView(card)
                        "finished" -> finishedContainer.addView(card)
                        else -> upcomingContainer.addView(card)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun formatScore(sport: String, scoreA: Int, scoreB: Int): String {
        return when (sport) {
            "Cricket" -> "Runs: $scoreA/$scoreB"
            else -> "Score: $scoreA - $scoreB"
        }
    }
}