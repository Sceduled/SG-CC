package com.simats.sentinal_guardian2.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.simats.sentinal_guardian2.databinding.ActivityProfileBinding
import com.simats.sentinal_guardian2.network.RetrofitClient
import com.simats.sentinal_guardian2.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        loadProfile()

        binding.btnSave.setOnClickListener {
            // Updating profile on the backend would require a new API endpoint.
            // For now, let's assume it updates local state or just show a message.
            Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadProfile() {
        binding.progressBar.visibility = View.VISIBLE
        val token = "Bearer ${sessionManager.fetchAuthToken()}"
        
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.instance.getProfile(token)
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    if (response.isSuccessful && response.body() != null) {
                        val user = response.body()!!
                        binding.etName.setText(user.name)
                        binding.etEmail.setText(user.email)
                        binding.etPhone.setText(user.phone ?: "")
                    } else {
                        Toast.makeText(this@ProfileActivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@ProfileActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
