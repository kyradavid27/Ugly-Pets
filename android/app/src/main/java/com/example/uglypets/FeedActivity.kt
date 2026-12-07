package com.example.uglypets

import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.squareup.picasso.Picasso
import org.json.JSONObject

class FeedActivity : AppCompatActivity() {

    private lateinit var session: SessionManager
    private lateinit var container: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feed)

        session = SessionManager(this)
        container = findViewById(R.id.petContainer)
        findViewById<Button>(R.id.leaderboardButton)
            .setOnClickListener {
                startActivity(
                    Intent(this, LeaderboardActivity::class.java)
                )
            }
        findViewById<Button>(R.id.addPetButton)
            .setOnClickListener {
                startActivity(
                    Intent(this, AddPetActivity::class.java)
                )
            }

        findViewById<TextView>(R.id.welcomeText).text =
            "Welcome, ${session.getUsername()}!"

        findViewById<Button>(R.id.refreshButton)
            .setOnClickListener {
                loadPets()
            }

        findViewById<Button>(R.id.logoutButton)
            .setOnClickListener {
                session.logout()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        loadPets()
    }
    override fun onResume() {
        super.onResume()
        loadPets()
    }
    private fun loadPets() {

        val request = object : JsonObjectRequest(
            Request.Method.GET,
            "${ApiClient.BASE_URL}/api/pets",
            null,
            { response ->
                container.removeAllViews()

                val pets = response.getJSONArray("items")

                if (pets.length() == 0) {
                    val empty = TextView(this)
                    empty.text = "No pets yet. Add one!"
                    container.addView(empty)
                }

                for (i in 0 until pets.length()) {
                    displayPet(pets.getJSONObject(i))
                }
            },
            {
                Toast.makeText(
                    this,
                    "Unable to load pets.",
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

        ApiClient.getQueue(this).add(request)
    }

    private fun displayPet(pet: JSONObject) {

        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(20, 20, 20, 20)
        card.setBackgroundColor(Color.WHITE)

        val photo = ImageView(this)
        photo.layoutParams = LinearLayout.LayoutParams(
            -1, (200 * resources.displayMetrics.density).toInt()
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
        votes.setTextColor(Color.parseColor("#312E81"))

        card.addView(photo)
        card.addView(name)
        card.addView(owner)
        card.addView(votes)

        val voteButton = Button(this)
        voteButton.text = "Vote"
        voteButton.setBackgroundColor(Color.parseColor("#9333EA"))
        voteButton.setTextColor(Color.WHITE)

        voteButton.setOnClickListener {
            voteForPet(pet.getInt("id"))
        }

        card.addView(voteButton)

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, 10, 0, 10)

        container.addView(card, params)
    }
    private fun voteForPet(petId: Int) {

        val request = object : JsonObjectRequest(
            Request.Method.PUT,
            "${ApiClient.BASE_URL}/api/pets/$petId/vote",
            null,
            {
                Toast.makeText(
                    this,
                    "Vote submitted!",
                    Toast.LENGTH_SHORT
                ).show()

                loadPets()
            },
            { error ->
                val message = try {
                    JSONObject(
                        String(error.networkResponse.data)
                    ).getString("error")
                } catch (e: Exception) {
                    "Unable to submit vote."
                }

                Toast.makeText(
                    this,
                    message,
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
}