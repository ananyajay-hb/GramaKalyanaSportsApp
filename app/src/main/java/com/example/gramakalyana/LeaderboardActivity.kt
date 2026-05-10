package com.example.gramakalyana

import android.graphics.Typeface
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout
    private lateinit var tabContainer: LinearLayout

    private val sports = listOf("Kabaddi", "Volleyball", "Cricket", "Football", "Shuttle")

    private val sportMap = HashMap<String, MutableList<Pair<String, Int>>>()
    private val tabs = mutableListOf<Button>() // 🔥 for highlighting

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        container = findViewById(R.id.leaderboardContainer)
        tabContainer = findViewById(R.id.tabContainer)

        val ref = FirebaseDatabase.getInstance().getReference("matches")

        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                sportMap.clear()

                for (match in snapshot.children) {

                    val sport = match.child("sport").value?.toString() ?: continue

                    val playersA = match.child("teamAPlayers").children
                    val playersB = match.child("teamBPlayers").children

                    for (p in playersA) addPlayer(p, sport)
                    for (p in playersB) addPlayer(p, sport)
                }

                createTabs()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun addPlayer(p: DataSnapshot, sport: String) {
        val name = p.child("name").value?.toString() ?: ""

        val score = when (val v = p.child("score").value) {
            is Long -> v.toInt()
            is Int -> v
            else -> 0
        }

        if (!sportMap.containsKey(sport)) {
            sportMap[sport] = mutableListOf()
        }

        sportMap[sport]?.add(Pair(name, score))
    }

    // 🔥 TABS WITH ACTIVE STATE
    private fun createTabs() {

        tabContainer.removeAllViews()
        tabs.clear()

        for (sport in sports) {

            val tab = Button(this)
            tab.text = sport
            tab.setPadding(40, 16, 40, 16)
            tab.setBackgroundResource(R.drawable.tab_bg)
            tab.setTextColor(0xFF065F46.toInt()) // green text

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(10, 0, 10, 0)
            tab.layoutParams = params

            tab.setOnClickListener {
                highlightTab(tab)
                showSport(sport)
            }

            tabs.add(tab)
            tabContainer.addView(tab)
        }

        // 🔥 default select first tab
        if (tabs.isNotEmpty()) {
            highlightTab(tabs[0])
            showSport(sports[0])
        }
    }

    // 🔥 TAB HIGHLIGHT
    private fun highlightTab(selected: Button) {
        for (tab in tabs) {
            tab.setBackgroundResource(R.drawable.tab_bg)
            tab.setTextColor(0xFF065F46.toInt())
        }

        selected.setBackgroundColor(0xFF065F46.toInt()) // green
        selected.setTextColor(0xFFFFFFFF.toInt()) // white
    }

    // 🔥 SHOW DATA (CARD STYLE)
    private fun showSport(sport: String) {

        container.removeAllViews()

        val players = sportMap[sport]

        val title = TextView(this)
        title.text = "Top Players - $sport"
        title.textSize = 18f
        title.setTypeface(null, Typeface.BOLD)
        title.setPadding(0, 10, 0, 20)

        container.addView(title)

        if (players.isNullOrEmpty()) {

            val empty = TextView(this)
            empty.text = "No Records Available"
            empty.textSize = 16f
            empty.setTextColor(0xFF6B7280.toInt())
            empty.setPadding(0, 30, 0, 30)

            container.addView(empty)
            return
        }

        val sorted = players.sortedByDescending { it.second }.take(5)

        for ((index, player) in sorted.withIndex()) {

            val card = LinearLayout(this)
            card.orientation = LinearLayout.VERTICAL
            card.setBackgroundResource(R.drawable.card_bg)
            card.setPadding(30, 30, 30, 30)
            card.elevation = 6f

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 12, 0, 12)
            card.layoutParams = params

            val medal = when (index) {
                0 -> "🥇"
                1 -> "🥈"
                2 -> "🥉"
                else -> "${index + 1}."
            }

            val text = TextView(this)
            text.text = "$medal ${player.first} - ${player.second}"
            text.textSize = 16f
            text.setTypeface(null, Typeface.BOLD)

            card.addView(text)
            container.addView(card)
        }
    }
}