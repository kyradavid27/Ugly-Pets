package com.example.uglypets

import android.content.Context
import com.android.volley.RequestQueue
import com.android.volley.toolbox.Volley

object ApiClient {

    const val BASE_URL = "http://10.0.2.2:3000"

    private var queue: RequestQueue? = null

    fun getQueue(context: Context): RequestQueue {
        return queue ?: Volley.newRequestQueue(
            context.applicationContext
        ).also {
            queue = it
        }
    }
}