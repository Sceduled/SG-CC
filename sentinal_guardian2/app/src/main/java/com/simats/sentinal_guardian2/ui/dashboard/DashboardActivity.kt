package com.simats.sentinal_guardian2.ui.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.simats.sentinal_guardian2.databinding.ActivityDashboardBinding
import com.simats.sentinal_guardian2.ui.auth.LoginActivity
import com.simats.sentinal_guardian2.utils.SessionManager

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        binding.cardMonitor.setOnClickListener {
            startActivity(Intent(this, com.simats.sentinal_guardian2.ui.monitoring.MonitoringActivity::class.java))
        }

        binding.cardContacts.setOnClickListener {
            startActivity(Intent(this, com.simats.sentinal_guardian2.ui.contacts.ContactsActivity::class.java))
        }

        binding.cardHistory.setOnClickListener {
            startActivity(Intent(this, com.simats.sentinal_guardian2.ui.history.HistoryActivity::class.java))
        }

        binding.cardProfile.setOnClickListener {
            startActivity(Intent(this, com.simats.sentinal_guardian2.ui.profile.ProfileActivity::class.java))
        }

        binding.cardLogout.setOnClickListener {
            sessionManager.clearSession()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
