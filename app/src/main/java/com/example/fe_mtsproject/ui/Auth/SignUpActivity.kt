package com.example.fe_mtsproject.ui.Auth

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.fe_mtsproject.R
import com.example.fe_mtsproject.data.auth.Session
import com.example.fe_mtsproject.data.model.CreateUserRequest
import com.example.fe_mtsproject.data.remote.ApiClient
import com.example.fe_mtsproject.data.ui.Groups.MainActivity
import com.example.fe_mtsproject.databinding.ActivitySignUpBinding
import kotlinx.coroutines.launch
import retrofit2.HttpException

class SignUpActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignUpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.buttonGoLogin.setOnClickListener { finish() }


        binding.inputName.doOnTextChanged { _, _, _, _ -> binding.layoutName.error = null }
        binding.inputEmail.doOnTextChanged { _, _, _, _ -> binding.layoutEmail.error = null }


        binding.inputPassword.doOnTextChanged { text, _, _, _ ->
            binding.layoutPassword.error = null
            updateStrength(text?.toString().orEmpty())
        }

        binding.buttonCreateAccount.setOnClickListener { createAccount() }
    }

    private fun createAccount() {
        val name = binding.inputName.text.toString().trim()
        val email = binding.inputEmail.text.toString().trim()
        val password = binding.inputPassword.text.toString()

        if (!validate(name, email, password)) return

        lifecycleScope.launch {
            setLoading(true)
            try {
                val response = ApiClient.auth.signup(CreateUserRequest(name, email, password))
                Session.save(this@SignUpActivity, response.user.id)
                Session.saveToken(this@SignUpActivity, response.token)

                // Go to Home and remove Log in / Sign up from the back stack
                val intent = Intent(this@SignUpActivity, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
            } catch (e: HttpException) {
                // The server answered, but with an error code
                Log.e("SignUpActivity", "Sign up rejected: ${e.code()}", e)
                if (e.code() == 409) {
                    binding.layoutEmail.error = "This email is already registered"
                } else {
                    toast("Couldn't create your account. Please try again.")
                }
            } catch (e: Exception) {
                // No answer at all: server off, no internet, bad JSON...
                Log.e("SignUpActivity", "Sign up failed", e)
                toast("Couldn't reach the server.")
            } finally {
                setLoading(false)
            }
        }
    }

    private fun validate(name: String, email: String, password: String): Boolean {
        binding.layoutName.error =
            if (name.isEmpty()) "Enter your name" else null
        binding.layoutEmail.error =
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) "Enter a valid email" else null
        binding.layoutPassword.error =
            if (password.length < 8) "At least 8 characters" else null

        return binding.layoutName.error == null &&
            binding.layoutEmail.error == null &&
            binding.layoutPassword.error == null
    }

    private fun passwordScore(p: String): Int {
        if (p.isEmpty()) return 0
        if (p.length < 8) return 1
        var score = 1
        if (p.any { it.isLowerCase() } && p.any { it.isUpperCase() }) score++
        if (p.any { it.isDigit() }) score++
        if (p.any { !it.isLetterOrDigit() }) score++
        return score
    }

    private fun updateStrength(password: String) {
        val score = passwordScore(password)
        val color = getColor(
            when (score) {
                1 -> R.color.mm_danger
                2 -> R.color.mm_orange
                else -> R.color.mm_green
            }
        )

        val bars = listOf(binding.strength1, binding.strength2, binding.strength3, binding.strength4)
        bars.forEachIndexed { index, bar ->
            val barColor = if (index < score) color else getColor(R.color.mm_heat_0)
            bar.backgroundTintList = ColorStateList.valueOf(barColor)
        }

        val label = binding.textPasswordStrength
        label.isVisible = password.isNotEmpty()
        label.setTextColor(color)
        label.text = when {
            password.length < 8 -> "Too short · at least 8 characters"
            score == 1 -> "Weak password"
            score == 2 -> "Okay password"
            score == 3 -> "Good password"
            else -> "Strong password"
        }

        label.setCompoundDrawablesRelativeWithIntrinsicBounds(
            if (password.length >= 8) R.drawable.ic_check_small else 0, 0, 0, 0
        )
    }

    // Step 5: helpers
    private fun setLoading(loading: Boolean) {
        binding.buttonCreateAccount.isEnabled = !loading
        binding.buttonCreateAccount.text = if (loading) "Creating account…" else "Create account"
    }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
