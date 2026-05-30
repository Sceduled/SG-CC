package com.simats.sentinal_guardian2.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.simats.sentinal_guardian2.databinding.ActivitySignupBinding
import com.simats.sentinal_guardian2.models.SignupRequest
import com.simats.sentinal_guardian2.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSignup.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            performSignup(name, email, phone, password)
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun performSignup(name: String, email: String, phone: String, pass: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSignup.isEnabled = false

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.instance.signup(SignupRequest(name, email, pass, phone))
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSignup.isEnabled = true
                    if (response.isSuccessful) {
                        Toast.makeText(this@SignupActivity, "Signup Successful, Please Login", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        Toast.makeText(this@SignupActivity, "Signup Failed", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSignup.isEnabled = true
                    Toast.makeText(this@SignupActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
