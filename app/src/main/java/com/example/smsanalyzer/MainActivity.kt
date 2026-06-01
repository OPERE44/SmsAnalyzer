package com.example.smsanalyzer

import android.Manifest
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smsanalyzer.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: SmsAdapter

    companion object {
        private const val PERMISSION_REQUEST_SMS = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up RecyclerView
        adapter = SmsAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        // Load button
        binding.btnLoad.setOnClickListener {
            checkPermissionAndLoad()
        }

        // Stats button
        binding.btnStats.setOnClickListener {
            showStats()
        }
    }

    // ── Permission ──────────────────────────────────────────────────────────
    private fun checkPermissionAndLoad() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            loadSms()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_SMS),
                PERMISSION_REQUEST_SMS
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_SMS &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            loadSms()
        } else {
            Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    // ── Read SMS ─────────────────────────────────────────────────────────────
    private fun loadSms() {
        val smsList = mutableListOf<SmsMessage>()
        val uri: Uri = Uri.parse("content://sms/inbox")

        val cursor: Cursor? = contentResolver.query(
            uri,
            arrayOf("address", "body", "date"),
            null, null,
            "date DESC"          // newest first
        )

        cursor?.use {
            val colAddress = it.getColumnIndex("address")
            val colBody    = it.getColumnIndex("body")
            val colDate    = it.getColumnIndex("date")

            // Read up to 100 messages
            var count = 0
            while (it.moveToNext() && count < 100) {
                val sender = it.getString(colAddress) ?: "Unknown"
                val body   = it.getString(colBody)    ?: ""
                val date   = it.getLong(colDate)
                smsList.add(SmsMessage(sender, body, date))
                count++
            }
        }

        adapter.submitList(smsList)
        binding.tvSummary.text = "Loaded ${smsList.size} messages"
    }

    // ── Basic Stats ───────────────────────────────────────────────────────────
    private fun showStats() {
        val messages = adapter.currentList
        if (messages.isEmpty()) {
            Toast.makeText(this, "Load messages first!", Toast.LENGTH_SHORT).show()
            return
        }

        // Count unique senders
        val senderCount = messages.groupBy { it.sender }
        val topSender   = senderCount.maxByOrNull { it.value.size }

        // Keyword counts
        val promoKeywords = listOf("offer", "deal", "win", "free", "discount", "promo", "sale")
        val promoCount = messages.count { msg ->
            promoKeywords.any { kw -> msg.body.lowercase().contains(kw) }
        }

        val otpCount = messages.count { msg ->
            msg.body.lowercase().contains("otp") ||
            msg.body.lowercase().contains("verification code") ||
            msg.body.lowercase().contains("your code is")
        }

        val stats = """
            📊 SMS Analysis
            ─────────────────────
            Total messages : ${messages.size}
            Unique senders : ${senderCount.size}
            
            Top sender     : ${topSender?.key} (${topSender?.value?.size} msgs)
            
            🏷️ Promotional : $promoCount
            🔐 OTP / Auth  : $otpCount
            💬 Other       : ${messages.size - promoCount - otpCount}
        """.trimIndent()

        binding.tvSummary.text = stats
    }
}
