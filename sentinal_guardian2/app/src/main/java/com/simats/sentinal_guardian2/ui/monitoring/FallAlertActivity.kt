package com.simats.sentinal_guardian2.ui.monitoring

import android.os.Bundle
import android.os.CountDownTimer
import android.telephony.SmsManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.simats.sentinal_guardian2.databinding.ActivityFallAlertBinding
import com.simats.sentinal_guardian2.models.LocationRequest
import com.simats.sentinal_guardian2.network.RetrofitClient
import com.simats.sentinal_guardian2.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FallAlertActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFallAlertBinding
    private var countDownTimer: CountDownTimer? = null
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFallAlertBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        startCountdown()

        binding.btnCancel.setOnClickListener {
            cancelAlert()
        }
    }

    private fun startCountdown() {
        countDownTimer = object : CountDownTimer(15000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                binding.tvCountdown.text = (millisUntilFinished / 1000).toString()
            }

            override fun onFinish() {
                binding.tvCountdown.text = "0"
                triggerEmergencyProtocols()
            }
        }.start()
    }

    private fun cancelAlert() {
        countDownTimer?.cancel()
        Toast.makeText(this, "Alert Canceled", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun triggerEmergencyProtocols() {
        binding.tvMessage.text = "Sending Alerts..."
        
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val token = "Bearer ${sessionManager.fetchAuthToken()}"
                // 1. Fetch Contacts
                val contactsResponse = RetrofitClient.instance.getContacts(token)
                if (contactsResponse.isSuccessful && contactsResponse.body() != null) {
                    val contacts = contactsResponse.body()!!
                    val smsManager = SmsManager.getDefault()
                    for (contact in contacts) {
                        try {
                            smsManager.sendTextMessage(contact.phone, null, "EMERGENCY: A fall has been detected for your contact! Please check on them immediately.", null, null)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

                // 2. Log Alert to Backend
                RetrofitClient.instance.sendAlert(token, LocationRequest(37.7749, -122.4194)) // Dummy location for now

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@FallAlertActivity, "Emergency Alerts Sent!", Toast.LENGTH_LONG).show()
                    finish()
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@FallAlertActivity, "Error sending alerts", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
