package com.example.gramakalyana

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class UpdateScoreListActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_score_list)

        val backBtn = findViewById<TextView>(R.id.backBtn)
        backBtn.setOnClickListener { finish() }

        val container = findViewById<LinearLayout>(R.id.matchListContainer)

        val ref = FirebaseDatabase.getInstance().getReference("matches")

        ref.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                container.removeAllViews()

                if (!snapshot.exists()) {
                    val emptyText = TextView(this@UpdateScoreListActivity)
                    emptyText.text = "No matches available"
                    emptyText.textSize = 16f
                    emptyText.setTextColor(0xFF6B7280.toInt())
                    emptyText.setPadding(0, 40, 0, 0)
                    container.addView(emptyText)
                    return
                }

                for (match in snapshot.children) {

                    val matchId = match.key ?: continue

                    val teamA = match.child("teamA").getValue(String::class.java) ?: ""
                    val teamB = match.child("teamB").getValue(String::class.java) ?: ""

                    val scoreA = match.child("scoreA").getValue(Int::class.java) ?: 0
                    val scoreB = match.child("scoreB").getValue(Int::class.java) ?: 0

                    val sport = match.child("sport").getValue(String::class.java) ?: ""
                    val status = match.child("status").getValue(String::class.java) ?: "upcoming"

                    // ❌ skip finished matches
                    if (status == "finished") continue
                    if (teamA.isEmpty() || teamB.isEmpty()) continue

                    // 🔥 CARD
                    val card = LinearLayout(this@UpdateScoreListActivity)
                    card.orientation = LinearLayout.VERTICAL

                    // ✅ NEW STYLE
                    card.setBackgroundResource(R.drawable.card_bg)
                    card.setPadding(40, 30, 40, 30)
                    card.elevation = 8f

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 20, 0, 20)
                    card.layoutParams = params

                    // 🔥 TITLE
                    val title = TextView(this@UpdateScoreListActivity)
                    title.text = "$teamA vs $teamB"
                    title.textSize = 18f
                    title.setTypeface(null, Typeface.BOLD)
                    title.setTextColor(0xFF111827.toInt())

                    // 🔥 SPORT
                    val sportTv = TextView(this@UpdateScoreListActivity)
                    sportTv.text = sport
                    sportTv.textSize = 13f
                    sportTv.setTextColor(0xFF6B7280.toInt())

                    // 🔥 SCORE (highlighted)
                    val scoreTv = TextView(this@UpdateScoreListActivity)
                    scoreTv.text = formatScore(sport, scoreA, scoreB)
                    scoreTv.textSize = 16f
                    scoreTv.setTypeface(null, Typeface.BOLD)
                    scoreTv.setTextColor(0xFF10B981.toInt())

                    // 🔥 STATUS
                    val statusText = TextView(this@UpdateScoreListActivity)
                    statusText.text = status.uppercase()
                    statusText.textSize = 13f

                    when (status) {
                        "live" -> statusText.setTextColor(0xFFDC2626.toInt())
                        else -> statusText.setTextColor(0xFFF59E0B.toInt())
                    }

                    // ADD VIEWS
                    card.addView(title)
                    card.addView(sportTv)
                    card.addView(scoreTv)
                    card.addView(statusText)

                    // CLICK
                    card.setOnClickListener {
                        val intent = Intent(this@UpdateScoreListActivity, LiveScoreActivity::class.java)
                        intent.putExtra("matchId", matchId)
                        startActivity(intent)
                    }

                    container.addView(card)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // 🔥 SCORE FORMAT
    private fun formatScore(sport: String, scoreA: Int, scoreB: Int): String {
        return when (sport) {
            "Cricket" -> "Runs: $scoreA/$scoreB"
            "Football" -> "Goals: $scoreA - $scoreB"
            "Shuttle" -> "Points: $scoreA - $scoreB"
            "Volleyball" -> "Points: $scoreA - $scoreB"
            "Kabaddi" -> "Points: $scoreA - $scoreB"
            else -> "Score: $scoreA - $scoreB"
        }
    }
}