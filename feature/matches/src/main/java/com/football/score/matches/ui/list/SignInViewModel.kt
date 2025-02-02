package com.football.score.matches.ui.list

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.PasswordCredential
import androidx.credentials.PublicKeyCredential
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch

@HiltViewModel
class GoogleSignInViewModel @Inject constructor(@ApplicationContext private val context: Context) : ViewModel() {

    private val credentialManager = CredentialManager.create(context)
    private val webClientId = "402301761027-n2g59mddmcq6narclmf320ecgjbd2f4i.apps.googleusercontent.com"

    val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(webClientId)
        .setAutoSelectEnabled(true)
        .build()
    val request: GetCredentialRequest = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()


    fun signInWithGoogle(context: Context,onSuccess: (String, String?) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {

                val result = credentialManager.getCredential(
                    request = request,
                    context = context,
                )
                if (result.credential is GoogleIdTokenCredential) {
                    val email = (result.credential as GoogleIdTokenCredential).id
                    val displayName = (result.credential as GoogleIdTokenCredential).displayName
                    Log.d("GoogleSignIn", "User Signed In: $displayName ($email)")
                    onSuccess(email, displayName)
                } else {
                    onError("Invalid Google Credential")
                }
                handleSignIn(result)

            } catch (e: Exception) {
                Log.e("GoogleSignIn", "Error: ${e.message}")
                onError(e.message ?: "Google Sign-In failed")
            }
        }
    }
    fun handleSignIn(result: GetCredentialResponse) {
        val TAG="handleSignIn"
        // Handle the successfully returned credential.
        val credential = result.credential

        when (credential) {

            // Passkey credential
            is PublicKeyCredential -> {
                // Share responseJson such as a GetCredentialResponse on your server to
                // validate and authenticate
                val item = credential.authenticationResponseJson
            }

            // Password credential
            is PasswordCredential -> {
                // Send ID and password to your server to validate and authenticate.
                val username = credential.id
                val password = credential.password
            }

            // GoogleIdToken credential
            is CustomCredential -> {
                if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    try {
                        // Use googleIdTokenCredential and extract the ID to validate and
                        // authenticate on your server.
                        val googleIdTokenCredential = GoogleIdTokenCredential
                            .createFrom(credential.data)
                    } catch (e: GoogleIdTokenParsingException) {
                        Log.e(TAG, "Received an invalid google id token response", e)
                    }
                } else {
                    // Catch any unrecognized custom credential type here.
                    Log.e(TAG, "Unexpected type of credential")
                }
            }

            else -> {
                // Catch any unrecognized credential type here.
                Log.e(TAG, "Unexpected type of credential")
            }
        }
    }
    fun signOut(onSuccess: () -> Unit) {
        /*request.signOut().addOnCompleteListener {
            Log.d("GoogleSignIn", "User Signed Out")
            onSuccess()
        }*/
    }
}
