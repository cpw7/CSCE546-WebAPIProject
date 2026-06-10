package com.cpw.webapiproject

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var statusText: TextView
    private lateinit var resultText: TextView
    private lateinit var timeText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var fetchButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scrollView = ScrollView(this)
        scrollView.isFillViewport = true

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setBackgroundColor(Color.rgb(242, 246, 250))
        }

        val title = TextView(this).apply {
            text = "Web API Project"
            textSize = 28f
            setTextColor(Color.rgb(18, 52, 86))
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(this).apply {
            text = "Calls a web API, downloads JSON, and displays the response."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(16))
        }

        val apiInfo = TextView(this).apply {
            text = "API used: https://catfact.ninja/fact"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(0, 0, 0, dp(12))
        }

        statusText = TextView(this).apply {
            text = "Status: Ready. Press the button to call the web API."
            textSize = 16f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.WHITE)
        }

        resultText = TextView(this).apply {
            text = "Cat fact will appear here after the API request finishes."
            textSize = 18f
            setPadding(dp(12), dp(16), dp(12), dp(16))
            setBackgroundColor(Color.WHITE)
        }

        timeText = TextView(this).apply {
            text = "Last API call: --"
            textSize = 14f
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(Color.WHITE)
        }

        progressBar = ProgressBar(this).apply {
            visibility = View.GONE
        }

        fetchButton = Button(this).apply {
            text = "CALL WEB API"
            setOnClickListener { callWebApi() }
        }

        val note = TextView(this).apply {
            text = "Testing tip: run this on the emulator with internet enabled, then press Call Web API. The displayed fact proves the app received and parsed a web service response."
            textSize = 14f
            setPadding(0, dp(16), 0, 0)
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(apiInfo)
        layout.addView(statusText)
        layout.addView(space(12))
        layout.addView(resultText)
        layout.addView(timeText)
        layout.addView(space(12))
        layout.addView(progressBar)
        layout.addView(fetchButton)
        layout.addView(note)
        scrollView.addView(layout)
        setContentView(scrollView)
    }

    private fun callWebApi() {
        progressBar.visibility = View.VISIBLE
        fetchButton.isEnabled = false
        statusText.text = "Status: Calling web API..."
        resultText.text = "Waiting for response..."

        Thread {
            try {
                val url = URL("https://catfact.ninja/fact")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val body = stream.bufferedReader().use { it.readText() }
                connection.disconnect()

                val json = JSONObject(body)
                val fact = json.optString("fact", "No fact field returned.")
                val length = json.optInt("length", fact.length)
                val time = SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date())

                runOnUiThread {
                    progressBar.visibility = View.GONE
                    fetchButton.isEnabled = true
                    statusText.text = "Status: Web API response received. HTTP $code"
                    resultText.text = "Cat fact:\n\n$fact\n\nLength from JSON: $length characters"
                    timeText.text = "Last API call: $time"
                }
            } catch (e: Exception) {
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    fetchButton.isEnabled = true
                    statusText.text = "Status: API request failed."
                    resultText.text = "Error: ${e.message}\n\nCheck that the emulator has internet access and try again."
                    timeText.text = "Last API call: failed"
                }
            }
        }.start()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun space(height: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(height))
    }
}
