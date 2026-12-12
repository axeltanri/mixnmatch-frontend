package com.example.fe_mtsproject.data.auth

import android.util.Base64
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialOption
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.fe_mtsproject.R
import com.example.fe_mtsproject.ui.Auth.LoginActivity
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import java.security.SecureRandom

data class GoogleUser(
    val email: String,
    val displayName: String,
    val photoUrl: String?,
    val idToken: String?,
)

sealed interface GoogleSignInResult{
    data class Success(val user: GoogleUser): GoogleSignInResult
    data object Cancelled: GoogleSignInResult
    data object NoAccount: GoogleSignInResult
    data class Error(val cause: Throwable): GoogleSignInResult
}

class GoogleAuthClient (private val activity: LoginActivity){
    private val credentialManager = CredentialManager.create(activity)
    private val webClientId = activity.getString(R.string.google_web_client_id)

    private suspend fun request(option: CredentialOption): GoogleSignInResult {
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()
        return try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val google = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleSignInResult.Success(
                    GoogleUser(
                        google.id,
                        google.displayName.toString(),
                        google.profilePictureUri?.toString(),
                        google.idToken
                    )
                )
            } else {
                GoogleSignInResult
                    .Error(IllegalStateException("Unexpected credential type: ${credential.type}"))
            }
        } catch (e: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (e: NoCredentialException) {
            GoogleSignInResult.NoAccount
        } catch (e: GetCredentialException) {
            GoogleSignInResult.Error(e)
        } catch (e: GoogleIdTokenParsingException) {
            GoogleSignInResult.Error(e)
        }
    }

    suspend fun signInWithGoogle(): GoogleSignInResult{
        val option = GetSignInWithGoogleOption
            .Builder(serverClientId = webClientId)
            .setNonce(newNonce())
            .build()
        return request(option)
    }

    suspend fun signInReturningUser(): GoogleSignInResult {
        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setAutoSelectEnabled(true)
            .setServerClientId(webClientId)
            .setNonce(newNonce())
            .build()
        return request(option)
    }

    suspend fun signOut(){
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }

    private fun newNonce(): String{
        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        return Base64.encodeToString(bytes, Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)
    }

}