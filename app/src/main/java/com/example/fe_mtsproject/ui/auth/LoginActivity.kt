package com.example.fe_mtsproject.ui.auth

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import retrofit2.HttpException
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.fe_mtsproject.data.auth.GoogleAuthClient
import com.example.fe_mtsproject.data.auth.GoogleSignInResult
import com.example.fe_mtsproject.data.auth.GoogleUser
import com.example.fe_mtsproject.data.auth.Session
import com.example.fe_mtsproject.data.model.AuthModel
import com.example.fe_mtsproject.data.remote.ApiClient
import com.example.fe_mtsproject.data.remote.AuthApiService
import com.example.fe_mtsproject.ui.groups.MainActivity
import com.example.fe_mtsproject.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch
import java.util.UUID

class LoginActivity : AppCompatActivity() {
    private lateinit var googleAuthClient: GoogleAuthClient
    private lateinit var binding: ActivityLoginBinding

    private val localNetworkPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(this, "The app needs local network access to reach the server.", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if(Session.userId(this) != null){
           goToHomePage()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        googleAuthClient = GoogleAuthClient(this)
        binding.buttonGoogle.setOnClickListener {
            runSignIn { googleAuthClient.signInWithGoogle() }
        }

        binding.buttonGoSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        if (savedInstanceState == null){
            runSignIn(quiet = true){googleAuthClient.signInReturningUser()}
        }

        binding.inputEmail.doOnTextChanged { _, _, _, _ -> binding.layoutEmail.error = null }
        binding.inputPassword.doOnTextChanged { _, _, _, _ -> binding.layoutEmail.error = null }
        binding.buttonLogin.setOnClickListener {
            login()
        }

        if (checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED) {
            localNetworkPermission.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }

    }

    private fun login(){
        val email = binding.inputEmail.text.toString().trim()
        val password = binding.inputPassword.text.toString()

        if (!validate(email, password)) return

        lifecycleScope.launch {
            setLoading(true)
            try{
                val response = ApiClient.auth.login(AuthModel.LoginRequest(email, password))
                Session.save(this@LoginActivity, response.user.id)
                Session.saveToken(this@LoginActivity, response.token)
                goToHomePage()
            }catch(e: HttpException){
                Log.e("LoginActivity", "Login rejected ${e.code()}", e)
                if(e.code() == 401){
                    binding.layoutEmail.error = "Invalid email or password"
                }else{
                    Toast.makeText(this@LoginActivity, "Couldn't log in. Please try again.", Toast.LENGTH_SHORT).show()
                }
            }catch (e: Exception){
                Log.e("LoginActivity", "Login failed", e)
                Toast.makeText(this@LoginActivity, "Couldn't reach the server.", Toast.LENGTH_SHORT).show()
            }finally {
                setLoading(false)
            }
        }
    }

    private fun validate(email: String, password: String): Boolean {
        binding.layoutEmail.error =
            if(!Patterns.EMAIL_ADDRESS.matcher(email).matches())
                "Enter a valid email"
            else null
        binding.layoutPassword.error =
            if (password.isEmpty())
                "Enter your password"
            else null

        return binding.layoutEmail.error == null && binding.layoutPassword.error == null
    }
    private fun runSignIn(quiet: Boolean = false, block: suspend () -> GoogleSignInResult) {
        lifecycleScope.launch {
            setLoading(true)
            val result = block()
            setLoading(false)
            when (result) {
                is GoogleSignInResult.Success -> onSignedIn(result.user)
                GoogleSignInResult.Cancelled,
                GoogleSignInResult.NoAccount -> Unit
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
                Session.save(this@LoginActivity, response.user.id)
                Session.saveToken(this@LoginActivity, response.token)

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

    private fun goToHomePage(){
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
    }
}
