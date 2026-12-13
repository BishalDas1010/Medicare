package com.example.madicare

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.madicare.Data.StartupPreferencesHelper
import com.example.madicare.Navigation.MainAppScreen
import com.example.madicare.ui.theme.MadicareTheme
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var firebaseAuth: FirebaseAuth

    @Inject
    lateinit var prefs: StartupPreferencesHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleEmailLinkIntent(intent)

        setContent {
            MadicareTheme {
                MainAppScreen()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleEmailLinkIntent(intent)
    }

    private fun handleEmailLinkIntent(intent: Intent?) {
        val intentUri = intent?.data?.toString() ?: return
        if (firebaseAuth.isSignInWithEmailLink(intentUri)) {
            val email = prefs.pendingEmail
            if (email.isNotBlank()) {
                firebaseAuth.signInWithEmailLink(email, intentUri)
                    .addOnSuccessListener {
                        prefs.isLoggedIn = true
                        prefs.pendingEmail = ""
                        Toast.makeText(this, "Successfully signed in via Email Link!", Toast.LENGTH_SHORT).show()
                        recreate()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Sign in failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
            } else {
                Toast.makeText(this, "Please enter your email to complete sign-in.", Toast.LENGTH_LONG).show()
            }
        }
    }
}
