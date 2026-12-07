package com.example.uglypets

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import org.json.JSONObject
import android.content.Intent

class MainActivity : AppCompatActivity() {

    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        session = SessionManager(this)

        findViewById<Button>(R.id.loginButton)
            .setOnClickListener {
                authenticate("login")
            }

        findViewById<Button>(R.id.registerButton)
            .setOnClickListener {
                authenticate("register")
            }
    }

    private fun authenticate(action: String) {

        val username = findViewById<EditText>(
            R.id.usernameInput
        ).text.toString().trim()

        val password = findViewById<EditText>(
            R.id.passwordInput
        ).text.toString()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                this,
                "Enter your username and password",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val body = JSONObject()
        body.put("username", username)
        body.put("password", password)

        val request = JsonObjectRequest(
            Request.Method.POST,
            "${ApiClient.BASE_URL}/api/auth/$action",
            body,
            { response ->
                val token = response.getString("token")
                val user = response.getJSONObject("user")

                session.saveSession(
                    token,
                    user.getString("username")
                )

                Toast.makeText(
                    this,
                    "Welcome, ${user.getString("username")}!",
                    Toast.LENGTH_SHORT
                ).show()
                startActivity(Intent(this, FeedActivity::class.java))
                finish()
            },
            { error ->
                val message = try {
                    val data = String(error.networkResponse.data)
                    JSONObject(data).getString("error")
                } catch (e: Exception) {
                    "Unable to connect to the server."
                }

                Toast.makeText(
                    this,
                    message,
                    Toast.LENGTH_LONG
                ).show()
            }
        )

        ApiClient.getQueue(this).add(request)
    }
}