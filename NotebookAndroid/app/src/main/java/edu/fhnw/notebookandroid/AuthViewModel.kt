package edu.fhnw.notebookandroid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class AuthUiState(
    val user: FirebaseUser? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val apiResult: String = "",
)

enum class TokenMode { VALID, NONE, INVALID }

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val _state = MutableStateFlow(AuthUiState(user = auth.currentUser))
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    // 10.0.2.2 is the emulator's alias for the host machine's localhost.
    private val apiBase = "http://10.0.2.2:3000"

    init {
        // Fires with the persisted user on launch and on every login/logout.
        auth.addAuthStateListener { _state.value = _state.value.copy(user = it.currentUser) }
    }

    fun clearError() { _state.value = _state.value.copy(error = null) }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isEmpty()) return fail("Enter your email and password.")
        runAuth { auth.signInWithEmailAndPassword(email.trim(), password).await() }
    }

    fun register(email: String, password: String, confirm: String) {
        if (!Regex("^\\S+@\\S+\\.\\S+$").matches(email.trim())) return fail("Enter a valid email address.")
        if (password.length < 6) return fail("Password must be at least 6 characters.")
        if (password != confirm) return fail("Passwords do not match.")
        runAuth { auth.createUserWithEmailAndPassword(email.trim(), password).await() }
    }

    fun logout() {
        auth.signOut()
        _state.value = _state.value.copy(apiResult = "")
    }

    fun callAuthed(mode: TokenMode) {
        viewModelScope.launch {
            _state.value = _state.value.copy(apiResult = "Calling API…")
            val token = when (mode) {
                TokenMode.VALID -> auth.currentUser?.getIdToken(false)?.await()?.token
                TokenMode.INVALID -> "not-a-real-token"
                TokenMode.NONE -> null
            }
            val result = withContext(Dispatchers.IO) {
                try {
                    val conn = URL("$apiBase/authed").openConnection() as HttpURLConnection
                    conn.connectTimeout = 5000 // fail fast instead of hanging forever
                    conn.readTimeout = 10000
                    token?.let { conn.setRequestProperty("Authorization", "Bearer $it") }
                    val code = conn.responseCode
                    val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                        ?.bufferedReader()?.readText().orEmpty()
                    "$code $body"
                } catch (e: Exception) {
                    "Could not reach $apiBase (${e.javaClass.simpleName}: ${e.message}). Is the API running and reachable from this device?"
                }
            }
            _state.value = _state.value.copy(apiResult = result)
        }
    }

    private fun fail(msg: String) { _state.value = _state.value.copy(error = msg) }

    private fun runAuth(block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                block()
                _state.value = _state.value.copy(isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = message(e))
            }
        }
    }

    private fun message(e: Exception) = when (e) {
        is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException -> "Wrong email or password."
        is FirebaseAuthUserCollisionException -> "An account with this email already exists."
        is FirebaseAuthWeakPasswordException -> "Password must be at least 6 characters."
        is FirebaseNetworkException -> "Network error. Check your connection."
        else -> "Something went wrong. Please try again."
    }
}
