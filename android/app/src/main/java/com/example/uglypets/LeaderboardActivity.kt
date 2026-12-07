package com.example.uglypets

import android.os.Bundle
import android.graphics.Color
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.squareup.picasso.Picasso
import org.json.JSONObject

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var session: SessionManager
    private lateinit var container: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        session = SessionManager(this)
        container = findViewById(R.id.leaderboardContainer)

        findViewById<Button>(R.id.refreshLeaderboardButton)
            .setOnClickListener {
                loadLeaderboard()
            }

        findViewById<Button>(R.id.backButton)
            .setOnClickListener {
                finish()
            }

        loadLeaderboard()
    }

    private fun loadLeaderboard() {

        val request = object : JsonObjectRequest(
            Request.Method.GET,
            "${ApiClient.BASE_URL}/api/leaderboard",
            null,
            { response ->
                container.removeAllViews()

                val pets = response.getJSONArray("items")

                if (pets.length() == 0) {
                    val empty = TextView(this)
                    empty.text = "No pets ranked yet."
                    container.addView(empty)
                }

                for (i in 0 until minOf(pets.length(), 10)) {
                    displayPet(i + 1, pets.getJSONObject(i))
                }
            },
            {
                Toast.makeText(
                    this,
                    "Unable to load leaderboard.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        ) {
            override fun getHeaders(): Map<String, String> {
                return mapOf(
                    "Authorization" to "Bearer ${session.getToken()}"
                )
            }
        }

        request.setShouldCache(false)
        ApiClient.getQueue(this).add(request)
    }

    private fun displayPet(rank: Int, pet: JSONObject) {

        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(20, 20, 20, 20)
        card.setBackgroundColor(Color.WHITE)

        val position = TextView(this)
        position.text = "#$rank"
        position.textSize = 28f
        position.setTextColor(Color.parseColor("#9333EA"))

        val photo = ImageView(this)
        photo.layoutParams = LinearLayout.LayoutParams(
            -1, (150 * resources.displayMetrics.density).toInt()
        )
        photo.scaleType = ImageView.ScaleType.CENTER_CROP

        Picasso.get()
            .load(ApiClient.BASE_URL + pet.getString("imageUrl"))
            .into(photo)

        val name = TextView(this)
        name.text = pet.getString("name")
        name.textSize = 24f
        name.setTextColor(Color.parseColor("#312E81"))

        val owner = TextView(this)
        owner.text = "Posted by: " +
                pet.getJSONObject("owner").getString("username")
        owner.setTextColor(Color.DKGRAY)

        val votes = TextView(this)
        votes.text = "Votes: ${pet.getInt("voteCount")}"
        votes.textSize = 18f
        votes.setTextColor(Color.parseColor("#312E81"))

        card.addView(position)
        card.addView(photo)
        card.addView(name)
        card.addView(owner)
        card.addView(votes)

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, 10, 0, 10)

        container.addView(card, params)
    }
}