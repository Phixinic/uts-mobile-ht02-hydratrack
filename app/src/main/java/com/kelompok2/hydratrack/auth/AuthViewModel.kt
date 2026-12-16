package com.kelompok2.hydratrack.auth

import android.app.Application
import android.content.Context
import android.util.Patterns
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// null UID hanya untuk Guest; null session berarti belum memilih cara masuk.
data class AuthSession(val uid: String?, val label: String)
data class AuthState(val session: AuthSession? = null, val busy: Boolean = false,
    val error: String? = null, val notice: String? = null)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AuthRepository()
    private val prefs = application.getSharedPreferences("hydratrack_auth", Context.MODE_PRIVATE)
    private fun currentSession(): AuthSession? {
        val user = repo.auth.currentUser
        if (user != null && !user.isAnonymous) return AuthSession(user.uid, user.email ?: user.displayName ?: "Akun Firebase")
        return if (prefs.getBoolean("guest", false)) AuthSession(null, "Tamu") else null
    }
    private val _state = MutableStateFlow(AuthState(session = currentSession()))
    val state = _state.asStateFlow()
    private val listener = FirebaseAuth.AuthStateListener {
        _state.value = _state.value.copy(session = currentSession())
    }
    init { repo.auth.addAuthStateListener(listener) }
    override fun onCleared() { repo.auth.removeAuthStateListener(listener); super.onCleared() }

    fun clearMessage() { _state.value = _state.value.copy(error = null, notice = null) }
    private fun fail(message: String) { _state.value = _state.value.copy(busy = false, error = message, notice = null) }
    private fun start(): Boolean {
        if (_state.value.busy) return false
        _state.value = _state.value.copy(busy = true, error = null, notice = null)
        return true
    }
    private fun validEmail(email: String) = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    private fun describe(e: Exception?): String = when {
        e is FirebaseNetworkException -> "Tidak dapat terhubung. Periksa internet atau gunakan mode tamu."
        e is FirebaseAuthException -> when (e.errorCode) {
            "ERROR_WEAK_PASSWORD" -> "Kata sandi belum memenuhi ketentuan Firebase."
            "ERROR_EMAIL_ALREADY_IN_USE", "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" -> "Akun tidak dapat didaftarkan dengan metode ini. Coba masuk dengan metode sebelumnya."
            "ERROR_TOO_MANY_REQUESTS" -> "Terlalu banyak percobaan. Coba kembali nanti."
            "ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND", "ERROR_INVALID_EMAIL" -> "Email atau kata sandi tidak sesuai."
            else -> "Autentikasi gagal. Periksa konfigurasi akun dan coba kembali."
        }
        else -> "Autentikasi gagal. Periksa koneksi dan coba kembali."
    }
    private fun finishAuth(task: Task<*>) {
        task.addOnCompleteListener { result ->
            if (result.isSuccessful && repo.auth.currentUser != null) {
                prefs.edit().putBoolean("guest", false).apply()
                _state.value = AuthState(session = currentSession())
            } else fail(describe(result.exception))
        }
    }
    fun login(email: String, password: String) {
        if (_state.value.busy) return
        if (!validEmail(email) || password.isEmpty()) { fail("Masukkan email dan kata sandi yang valid."); return }
        if (start()) finishAuth(repo.login(email.trim(), password))
    }
    fun register(email: String, password: String, confirmation: String) {
        if (_state.value.busy) return
        if (!validEmail(email)) { fail("Masukkan email yang valid."); return }
        if (password.length < 6) { fail("Kata sandi minimal 6 karakter."); return }
        if (password != confirmation) { fail("Konfirmasi kata sandi tidak sama."); return }
        if (start()) finishAuth(repo.register(email.trim(), password))
    }
    fun reset(email: String) {
        if (_state.value.busy) return
        if (!validEmail(email)) { fail("Masukkan email yang valid."); return }
        if (!start()) return
        repo.reset(email.trim()).addOnCompleteListener { task ->
            if (task.isSuccessful) _state.value = _state.value.copy(busy = false, notice = "Jika akun terdaftar, periksa email untuk tautan reset.")
            else fail(describe(task.exception))
        }
    }
    fun guest() {
        if (_state.value.busy) return
        prefs.edit().putBoolean("guest", true).apply()
        repo.logout()
        _state.value = AuthState(session = AuthSession(null, "Tamu"))
    }
    // Dipanggil dengan Context layar (Activity), bukan Application untuk dialog Google.
    fun google(context: Context) {
        if (!start()) return
        viewModelScope.launch {
            try {
                val res = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
                if (res == 0) { fail("OAuth Google belum tersedia. Periksa SHA dan google-services.json terbaru."); return@launch }
                val option = GetSignInWithGoogleOption.Builder(context.getString(res)).build()
                val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
                val credential = CredentialManager.create(context).getCredential(context = context, request = request).credential
                if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    fail("Kredensial Google tidak dikenali."); return@launch
                }
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                finishAuth(repo.google(token))
            } catch (e: CancellationException) { _state.value = _state.value.copy(busy = false); throw e }
            catch (e: GetCredentialCancellationException) { fail("Login Google dibatalkan.") }
            catch (e: Exception) { fail("Login Google belum berhasil. Periksa akun Google, internet dan konfigurasi Firebase.") }
        }
    }
    fun logout() {
        if (!start()) return
        prefs.edit().remove("guest").apply()
        repo.logout()
        _state.value = AuthState(busy = true)
        viewModelScope.launch {
            try { CredentialManager.create(getApplication<Application>()).clearCredentialState(ClearCredentialStateRequest()) }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { /* Sesi Firebase sudah diakhiri. */ }
            finally { _state.value = AuthState(session = currentSession()) }
        }
    }
}
