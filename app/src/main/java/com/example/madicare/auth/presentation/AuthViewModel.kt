package com.example.madicare.auth.presentation

import android.app.Activity
import android.content.Context
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madicare.Data.StartupPreferencesHelper
import com.example.madicare.auth.domain.AuthRepository
import com.example.madicare.auth.domain.AuthResult
import com.example.madicare.auth.domain.UiEvent
import com.example.madicare.auth.domain.UserDomainModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.madicare.DATABASE.MedicareRepository
import com.example.madicare.DATABASE.ProfileEntity
import com.example.madicare.data.remote.model.toLocalEntity
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

//This annotation tells Hilt (Dependency Injection framework)
// that this ViewModel should be created and managed through Hilt.
@HiltViewModel
class AuthViewModel
@Inject constructor(
    //to perform authentication operations.
    private val authRepository: AuthRepository,
    // to access saved preferences.
    private val prefs: StartupPreferencesHelper,
    private val repository: MedicareRepository
) : ViewModel() {

    private val _isProfileChecked = MutableStateFlow(prefs.isProfileSetupDone)
    val isProfileChecked: StateFlow<Boolean> = _isProfileChecked.asStateFlow()

    private val _profileError = MutableStateFlow<String?>(null)
    val profileError: StateFlow<String?> = _profileError.asStateFlow()

    init {
        viewModelScope.launch {
            val user = authRepository.currentUser
            if (user != null && !user.isAnonymous) {
                checkAndSyncUserProfile(user.uid)
            }
            _isProfileChecked.value = true
        }
    }

    fun retryProfileCheck() {
        viewModelScope.launch {
            _profileError.value = null
            _isProfileChecked.value = false
            val user = authRepository.currentUser
            if (user != null && !user.isAnonymous) {
                checkAndSyncUserProfile(user.uid)
            }
            _isProfileChecked.value = true
        }
    }

    suspend fun checkAndSyncUserProfile(uid: String): Boolean {
        try {
            _profileError.value = null
            // 1. Check local Room database first
            val localProfile = repository.userProfile.firstOrNull()
            if (localProfile != null && localProfile.person_Frist_nameval.isNotBlank() &&
                localProfile.person_Frist_nameval != "user frist name" &&
                localProfile.person_Frist_nameval != "User"
            ) {
                prefs.isProfileSetupDone = true
                return true
            }

            // 2. Check Firestore profile collection
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            val profileSnapshot = firestore.collection("users").document(uid).collection("profile").get().await()
            if (!profileSnapshot.isEmpty) {
                val remoteProfile = profileSnapshot.documents.firstOrNull()?.toObject(com.example.madicare.data.remote.model.ProfileFirestoreModel::class.java)
                if (remoteProfile != null) {
                    repository.insertProfile(remoteProfile.toLocalEntity())
                    prefs.isProfileSetupDone = true
                    return true
                }
            }

            // 3. Fallback: Check root user document in Firestore users/{uid}
            val doc = firestore.collection("users").document(uid).get().await()
            if (doc.exists()) {
                val name = doc.getString("name") ?: ""
                val email = doc.getString("email") ?: ""
                if (name.isNotBlank() && name != "User") {
                    val nameParts = name.trim().split(" ", limit = 2)
                    val firstName = nameParts.firstOrNull() ?: name
                    val lastName = nameParts.getOrNull(1) ?: ""

                    repository.insertProfile(
                        ProfileEntity(
                            id = 1L,
                            person_Frist_nameval = firstName,
                            person_Last_name = lastName,
                            emailaddress = email,
                            phoneNumber = doc.getString("phone") ?: ""
                        )
                    )
                    prefs.isProfileSetupDone = true
                    return true
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Do NOT treat network/Firestore errors as "no profile". Set error state so Retry UI is presented.
            _profileError.value = e.localizedMessage ?: "Network error. Please check your internet connection."
        }

        return false
    }

    /*
    * sateFlow<UserdomainModel?> -> this mean the current user store in this dataformat or nullable
    * this used when the user login the app
    *
    *
    *
    * stateIn() converts a regular Flow into a StateFlow.
    * */
    val currentUser: StateFlow<UserDomainModel?> = authRepository.authState.stateIn(
        /*
->         Scope means the lifetime or boundary within which a coroutine is allowed to run.
         It means the coroutine works as long as the AuthViewModel is alive.
         When the ViewModel is destroyed, its coroutines are automatically cancelled.
         */
        scope = viewModelScope,
//It means StateFlow listens to the repository while the UI is observing it and stops listening after 5 seconds when no one is observing.
        started = SharingStarted.WhileSubscribed(5000),

        initialValue = authRepository.currentUser
    )

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    // Temporary storage for multi-step signup
    var pendingSignupName by mutableStateOf("")
    var pendingSignupEmail by mutableStateOf("")
    var pendingSignupPhone by mutableStateOf("")

    // Guest Restriction Dialog State
    var showGuestDialog by mutableStateOf(false)
        private set
    var restrictedFeatureName by mutableStateOf("")
        private set

    fun validateInput(email: String, password: String? = null): String? {
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            return "Please enter a valid email address."
        }
        if (password != null && password.length < 6) {
            return "Password must be at least 6 characters long."
        }
        return null
    }

    fun signUpWithEmail(email: String, password: String, displayName: String = "") {
        val validationError = validateInput(email, password)
        if (validationError != null) {
            _uiState.value = AuthUiState.Error(validationError)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signUpWithEmail(email.trim(), password, displayName.trim())) {
                is AuthResult.Success -> {
                    authRepository.saveUserProfileToFirestore(displayName, email, "")
                    checkAndSyncUserProfile(result.user.uid)
                    _uiState.value = AuthUiState.Success(result.user)
                }
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                is AuthResult.AccountAlreadyExists -> _uiState.value = AuthUiState.AccountCollision(result.credential, result.email ?: "")
                else -> {}
            }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        val validationError = validateInput(email, password)
        if (validationError != null) {
            _uiState.value = AuthUiState.Error(validationError)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signInWithEmail(email.trim(), password)) {
                is AuthResult.Success -> {
                    checkAndSyncUserProfile(result.user.uid)
                    _uiState.value = AuthUiState.Success(result.user)
                }
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                is AuthResult.AccountAlreadyExists -> _uiState.value = AuthUiState.AccountCollision(result.credential, result.email ?: "")
                else -> {}
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signInWithGoogle(idToken)) {
                is AuthResult.Success -> {
                    val user = result.user
                    authRepository.saveUserProfileToFirestore(user.displayName ?: "", user.email ?: "", "")
                    checkAndSyncUserProfile(user.uid)
                    _uiState.value = AuthUiState.Success(user)
                }
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                is AuthResult.AccountAlreadyExists -> _uiState.value = AuthUiState.AccountCollision(result.credential, result.email ?: "")
                else -> {}
            }
        }
    }

    fun signInWithFacebook(accessToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signInWithFacebook(accessToken)) {
                is AuthResult.Success -> {
                    checkAndSyncUserProfile(result.user.uid)
                    _uiState.value = AuthUiState.Success(result.user)
                }
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                is AuthResult.AccountAlreadyExists -> _uiState.value = AuthUiState.AccountCollision(result.credential, result.email ?: "")
                else -> {}
            }
        }
    }

    fun signInAnonymously() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signInAnonymously()) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                else -> _uiState.value = AuthUiState.Error("Guest login failed.")
            }
        }
    }

    fun sendSignInLink(email: String) {
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.value = AuthUiState.Error("Please enter a valid email address.")
            return
        }

        prefs.pendingEmail = email.trim()

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.sendSignInLinkToEmail(email.trim())) {
                is AuthResult.EmailLinkSent -> _uiState.value = AuthUiState.EmailLinkSent(result.email)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                else -> _uiState.value = AuthUiState.Error("Failed to send sign-in link.")
            }
        }
    }

    fun signInWithEmailLink(email: String, emailLink: String) {
        if (email.isBlank() || emailLink.isBlank()) {
            _uiState.value = AuthUiState.Error("Invalid email or sign-in link.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signInWithEmailLink(email.trim(), emailLink)) {
                is AuthResult.Success -> {
                    val user = result.user
                    authRepository.saveUserProfileToFirestore(user.displayName ?: pendingSignupName, email, pendingSignupPhone)
                    _uiState.value = AuthUiState.Success(user)
                }
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                else -> _uiState.value = AuthUiState.Error("Sign-in with email link failed.")
            }
        }
    }

    fun initiateSignup(activity: Activity, name: String, email: String, phone: String) {
        if (name.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your full name.")
            return
        }
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.value = AuthUiState.Error("Please enter a valid email address.")
            return
        }
        if (phone.isBlank() || phone.length < 10) {
            _uiState.value = AuthUiState.Error("Please enter a valid phone number with country code.")
            return
        }

        pendingSignupName = name.trim()
        pendingSignupEmail = email.trim()
        pendingSignupPhone = phone.trim()

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val (isEmailReg, isPhoneReg) = authRepository.checkEmailOrPhoneRegistered(email, phone)
            if (isEmailReg || isPhoneReg) {
                _uiState.value = AuthUiState.Error("This email or phone number is already registered. Please sign in.")
                return@launch
            }

            authRepository.sendPhoneOtp(
                activity = activity,
                phoneNumber = phone.trim(),
                onCodeSent = { verificationId ->
                    _uiState.value = AuthUiState.PhoneCodeSent(verificationId, phone.trim())
                },
                onError = { error ->
                    _uiState.value = AuthUiState.Error(error)
                }
            )
        }
    }

    fun verifyPhoneOtp(verificationId: String, code: String) {
        if (code.length < 6) {
            _uiState.value = AuthUiState.Error("Please enter the 6-digit phone verification code.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.verifyPhoneOtp(verificationId, code)) {
                is AuthResult.Success -> {
                    authRepository.sendSignInLinkToEmail(pendingSignupEmail)
                    _uiState.value = AuthUiState.EmailLinkSent(pendingSignupEmail)
                }
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                else -> _uiState.value = AuthUiState.Error("Phone OTP verification failed.")
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.value = AuthUiState.Error("Please enter a valid email address.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.sendPasswordReset(email.trim())) {
                is AuthResult.Success -> _uiState.value = AuthUiState.PasswordResetSent
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                else -> _uiState.value = AuthUiState.Error("Password reset failed.")
            }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            authRepository.signOut(context)
            repository.clearAllAppData(context)
            prefs.resetAll()
            _isProfileChecked.value = true
            _profileError.value = null
            _uiState.value = AuthUiState.Idle
        }
    }

    fun resetUiState() {
        _uiState.value = AuthUiState.Idle
    }

    fun checkGuestAction(featureName: String, onAllowed: () -> Unit) {
        val user = currentUser.value
        if (user != null && user.isAnonymous) {
            restrictedFeatureName = featureName
            showGuestDialog = true
        } else {
            onAllowed()
        }
    }

    fun dismissGuestDialog() {
        showGuestDialog = false
    }
}
