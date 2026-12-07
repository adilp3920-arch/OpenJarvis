package com.adil.jarvis

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvResponse: TextView
    private lateinit var tts: TextToSpeech
    private val REQ_SPEECH = 100
    private val REQ_MIC = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        tvResponse = findViewById(R.id.tvResponse)
        val btnMic = findViewById<Button>(R.id.btnMic)

        // JARVIS ki awaaz
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts.language = Locale.US
                speak("Good day, Sir. JARVIS is online and at your service.")
            }
        }

        btnMic.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), REQ_MIC)
            } else {
                startListening()
            }
        }
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Listening, Sir...")
        }
        try {
            startActivityForResult(intent, REQ_SPEECH)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Voice recognition not supported on this device", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_SPEECH && resultCode == RESULT_OK && data != null) {
            val command = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)?.lowercase() ?: ""
            tvStatus.text = "You: $command"
            respondTo(command)
        }
    }

    private fun respondTo(command: String) {
        val reply = when {
            command.contains("hello") || command.contains("hi") ->
                "At your service, Sir. How may I assist you?"
            command.contains("time") -> {
                val time = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
                "The current time is $time, Sir."
            }
            command.contains("date") || command.contains("today") -> {
                val date = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.US).format(Date())
                "Today is $date, Sir."
            }
            command.contains("who are you") ->
                "I am JARVIS, Just A Rather Very Intelligent System, created to assist you, Sir."
            command.contains("open youtube") -> { openApp("com.google.android.youtube"); "Opening YouTube, Sir." }
            command.contains("open whatsapp") -> { openApp("com.whatsapp"); "Opening WhatsApp, Sir." }
            command.contains("open camera") -> { openApp("com.android.camera"); "Opening camera, Sir." }
            command.contains("search") -> {
                val query = command.replace("search", "").trim()
                if (query.isNotEmpty()) openSearch(query)
                "Searching the web for $query, Sir."
            }
            command.contains("thank you") -> "Always a pleasure, Sir."
            command.contains("joke") -> "Why did the AI cross the road? To optimize the other side, Sir."
            else -> "I'm afraid I'm still learning that command, Sir. Phase 2 will make me smarter."
        }
        tvResponse.text = "JARVIS: $reply"
        speak(reply)
    }

    private fun openApp(packageName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) startActivity(launchIntent)
        else Toast.makeText(this, "App not found, Sir", Toast.LENGTH_SHORT).show()
    }

    private fun openSearch(query: String) {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/search?q=$encoded"))
        startActivity(intent)
    }

    private fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis")
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}
