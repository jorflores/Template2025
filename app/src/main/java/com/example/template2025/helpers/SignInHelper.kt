package com.example.android_login_auth.helpers
import android.app.Activity
import android.credentials.GetCredentialException
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.template2025.constants.AuthConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
suspend fun signInWithGoogleAndGetFirebaseIdToken(activity: Activity): String {
    val googleIdOption = GetGoogleIdOption.Builder()
        .setServerClientId(AuthConfig.WEB_CLIENT_ID) // from Firebase Console, Google provider
        .setFilterByAuthorizedAccounts(false)
        .setAutoSelectEnabled(false)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    val credentialManager = CredentialManager.create(activity)

    val credentialResult = try {
        credentialManager.getCredential(activity, request)
    } catch (e: GetCredentialException) {
        Log.e("Auth", "getCredential failed", e)
        throw e
    }

    val googleIdToken = try {
        val cred = GoogleIdTokenCredential.createFrom(credentialResult.credential.data)
        cred.idToken
    } catch (e: Exception) {
        Log.e("Auth", "Failed to parse GoogleIdTokenCredential", e)
        throw IllegalStateException("Could not extract Google ID token")
    }

    // Exchange Google ID token for a Firebase user
    val auth = FirebaseAuth.getInstance()
    val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
    val authResult = auth.signInWithCredential(firebaseCredential).await()
    val user = authResult.user ?: throw IllegalStateException("No Firebase user")

    val firebaseIdToken = user.getIdToken(true).await().token
        ?: throw IllegalStateException("No Firebase ID token")

    return firebaseIdToken
}
