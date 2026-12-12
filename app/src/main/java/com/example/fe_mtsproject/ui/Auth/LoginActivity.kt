package com.example.fe_mtsproject.ui.Auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fe_mtsproject.data.auth.GoogleAuthClient
import com.example.fe_mtsproject.data.auth.GoogleSignInResult
import com.example.fe_mtsproject.data.auth.GoogleUser
import com.example.fe_mtsproject.data.auth.Session
import com.example.fe_mtsproject.data.model.AuthModel
import com.example.fe_mtsproject.data.remote.ApiClient
import com.example.fe_mtsproject.data.remote.AuthApiService
import com.example.fe_mtsproject.data.ui.Groups.MainActivity
import com.example.fe_mtsproject.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch
import java.util.UUID

class LoginActivity : AppCompatActivity() {
    private lateinit var googleAuthClient: GoogleAuthClient
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        googleAuthClient = GoogleAuthClient(this)
        binding.buttonGoogle.setOnClickListener {
            runSignIn { googleAuthClient.signInWithGoogle() }
        }

        if (savedInstanceState == null){
            runSignIn(quiet = true){googleAuthClient.signInReturningUser()}
        }

    }

    private fun runSignIn(quiet: Boolean = false, block: suspend () -> GoogleSignInResult) {
        lifecycleScope.launch {
            setLoading(true)
            val result = block()
            setLoading(false)
            when (result) {
                is GoogleSignInResult.Success -> onSignedIn(result.user)
                GoogleSignInResult.Cancelled,
                GoogleSignInResult.NoAccount -> Unit // stay on this screen
                is GoogleSignInResult.Error -> {
                    Log.e("LoginActivity", "Google sign-in failed", result.cause)
                    if (!quiet) {
                        Toast.makeText(this@LoginActivity, "Couldn't sign in with Google. Please try again.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun onSignedIn(user: GoogleUser) {
        val idToken = user.idToken
        if (idToken == null){
            Toast.makeText(this, "Couldn't sign in with Google. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            setLoading(true)
            try{
                val response = ApiClient.auth.googleLogin(AuthModel.GoogleLoginRequest(idToken))
                Session.save(this@LoginActivity, UUID.fromString(response.userId))

                Toast.makeText(this@LoginActivity, "Signed in as ${user.displayName}", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()
            }catch(e: Exception){
                Log.e("LoginActivity", "Backend login failed", e)
                Toast.makeText(this@LoginActivity, "Couldn't log in. Please try again.", Toast.LENGTH_SHORT).show()
            }finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        binding.buttonGoogle.isEnabled = !loading
    }
}
