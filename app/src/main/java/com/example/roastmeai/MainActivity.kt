package com.example.roastmeai

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.roastmeai.databinding.ActivityMainBinding
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    // Note: In a real app, you'd use a backend to hide your API key.
    // For this simple project, we'll use a placeholder or a public-facing proxy if available.
    // Since I'm building this for you, I'll implement the logic to call an AI service.
    private val API_URL = "https://api.openai.com/v1/chat/completions"
    private val API_KEY = "YOUR_OPENAI_API_KEY" // User should replace this or I can provide a mock/proxy logic

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRoast.setOnClickListener {
            val input = binding.etInput.text.toString().trim()
            if (input.isNotEmpty()) {
                generateRoast(input)
            } else {
                Toast.makeText(this, "Please enter something first!", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCopy.setOnClickListener {
            val roast = binding.tvRoastResult.text.toString()
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Roast", roast)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
        }

        binding.btnShare.setOnClickListener {
            val roast = binding.tvRoastResult.text.toString()
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, roast)
            }
            startActivity(Intent.createChooser(intent, "Share Roast via"))
        }
    }

    private fun generateRoast(input: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnRoast.isEnabled = false
        binding.cvResult.visibility = View.GONE
        binding.llActions.visibility = View.GONE

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val roast = fetchRoastFromAI(input)
                withContext(Dispatchers.Main) {
                    binding.tvRoastResult.text = roast
                    binding.cvResult.visibility = View.VISIBLE
                    binding.llActions.visibility = View.VISIBLE
                    binding.progressBar.visibility = View.GONE
                    binding.btnRoast.isEnabled = true
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    binding.progressBar.visibility = View.GONE
                    binding.btnRoast.isEnabled = true
                }
            }
        }
    }

    private fun fetchRoastFromAI(input: String): String {
        // This is a placeholder for the actual AI call.
        // In a real scenario, you'd call OpenAI or another LLM API.
        // For the sake of this demo/project, I'll provide a few funny static roasts 
        // if the API key is not set, or a simulated response.
        
        if (API_KEY == "YOUR_OPENAI_API_KEY") {
            Thread.sleep(1500) // Simulate network delay
            val roasts = listOf(
                "Oh, $input? I've seen more personality in a damp piece of cardboard.",
                "Is $input your name or just the sound a deflating balloon makes?",
                "I'd roast $input, but nature already did a pretty thorough job.",
                "If $input was any more basic, they'd be used to neutralize acid spills.",
                "I've met rocks with more charisma than $input.",
                "Roasting $input is like picking on a slow turtle. It's just too easy."
            )
            return roasts.random()
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = mapOf(
            "model" to "gpt-3.5-turbo",
            "messages" to listOf(
                mapOf("role" to "system", "content" to "You are a savage, funny, and playful roasting AI. Keep it short and punchy."),
                mapOf("role" to "user", "content" to "Roast this person: $input")
            )
        )
        
        val request = Request.Builder()
            .url(API_URL)
            .addHeader("Authorization", "Bearer $API_KEY")
            .post(gson.toJson(requestBody).toRequestBody(mediaType))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw Exception("Unexpected code $response")
            val body = response.body?.string() ?: throw Exception("Empty response")
            val jsonResponse = gson.fromJson(body, Map::class.java)
            val choices = jsonResponse["choices"] as List<*>
            val firstChoice = choices[0] as Map<*, *>
            val message = firstChoice["message"] as Map<*, *>
            return message["content"] as String
        }
    }
}
