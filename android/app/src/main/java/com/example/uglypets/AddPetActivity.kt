package com.example.uglypets

import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.NetworkResponse
import com.android.volley.toolbox.HttpHeaderParser
import java.io.ByteArrayOutputStream
import java.util.UUID

class AddPetActivity : AppCompatActivity() {

    private lateinit var session: SessionManager
    private var selectedPhoto: Uri? = null

    private val photoPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedPhoto = uri
            findViewById<ImageView>(R.id.photoPreview)
                .setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_pet)

        session = SessionManager(this)

        findViewById<Button>(R.id.choosePhotoButton)
            .setOnClickListener {
                photoPicker.launch("image/*")
            }

        findViewById<Button>(R.id.uploadButton)
            .setOnClickListener {
                uploadPet()
            }

        findViewById<Button>(R.id.backButton)
            .setOnClickListener {
                finish()
            }
    }

    private fun uploadPet() {

        val name = findViewById<EditText>(
            R.id.petNameInput
        ).text.toString().trim()

        val uri = selectedPhoto

        if (name.length !in 1..40) {
            message("Enter a pet name between 1 and 40 characters.")
            return
        }

        if (uri == null) {
            message("Choose a photo first.")
            return
        }

        val mimeType = contentResolver.getType(uri)

        if (mimeType != "image/jpeg" &&
            mimeType != "image/png") {
            message("Only JPEG and PNG photos are allowed.")
            return
        }

        val maxSize = 5 * 1024 * 1024

        val imageBytes = try {
            contentResolver.openInputStream(uri)?.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0

                while (true) {
                    val count = input.read(buffer)
                    if (count == -1) break
                    total += count

                    if (total > maxSize) {
                        message("Photo must not exceed 5 MB.")
                        return
                    }

                    output.write(buffer, 0, count)
                }

                output.toByteArray()
            }
        } catch (e: Exception) {
            null
        }

        if (imageBytes == null || imageBytes.isEmpty()) {
            message("Unable to read photo.")
            return
        }

        val boundary = UUID.randomUUID().toString()
        val extension = if (mimeType == "image/png") "png" else "jpg"

        val body = ByteArrayOutputStream()

        body.write(
            ("--$boundary\r\n" +
                    "Content-Disposition: form-data; name=\"name\"\r\n\r\n" +
                    "$name\r\n").toByteArray()
        )

        body.write(
            ("--$boundary\r\n" +
                    "Content-Disposition: form-data; name=\"photo\"; " +
                    "filename=\"pet.$extension\"\r\n" +
                    "Content-Type: $mimeType\r\n\r\n").toByteArray()
        )

        body.write(imageBytes)
        body.write("\r\n--$boundary--\r\n".toByteArray())

        val uploadButton = findViewById<Button>(R.id.uploadButton)
        uploadButton.isEnabled = false

        val request = object : Request<String>(
            Method.POST,
            "${ApiClient.BASE_URL}/api/pets",
            { error ->
                uploadButton.isEnabled = true

                val errorMessage = try {
                    org.json.JSONObject(
                        String(error.networkResponse.data)
                    ).getString("error")
                } catch (e: Exception) {
                    "Unable to upload pet."
                }

                message(errorMessage)
            }
        ) {

            override fun getHeaders(): Map<String, String> {
                return mapOf(
                    "Authorization" to "Bearer ${session.getToken()}"
                )
            }

            override fun getBodyContentType(): String {
                return "multipart/form-data; boundary=$boundary"
            }

            override fun getBody(): ByteArray {
                return body.toByteArray()
            }

            override fun parseNetworkResponse(
                response: NetworkResponse
            ): Response<String> {
                return Response.success(
                    String(response.data),
                    HttpHeaderParser.parseCacheHeaders(response)
                )
            }

            override fun deliverResponse(response: String) {
                message("Pet uploaded successfully!")
                finish()
            }
        }

        request.setShouldCache(false)
        request.retryPolicy = com.android.volley.DefaultRetryPolicy(
            30000, 0, 1f
        )

        ApiClient.getQueue(this).add(request)
    }

    private fun message(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }
}