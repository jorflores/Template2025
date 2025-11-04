package com.example.template2025.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_login_auth.service.AuthApi
import com.example.android_login_auth.service.LoginRequest
import com.example.android_login_auth.service.UserDto
import com.example.template2025.dataStore.AppDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


data class AuthState(
    val user: UserDto? = null,
    val isLoading: Boolean = true,
    val isLoggedIn: Boolean = false,
    val error: String? = null
)


class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val dataStore = AppDataStore(app)
    private val api: AuthApi = AuthApi.instance

    private val _auth = MutableStateFlow(AuthState())
    val auth: StateFlow<AuthState> = _auth.asStateFlow()

    init { loadProfile() }



    fun exchangeToken(firebaseIdToken: String) {
        viewModelScope.launch {
            try {

                val resp = api.login(LoginRequest(firebaseIdToken))
                dataStore.saveJwt(resp.token)
                // On successful login, update the state with the new user data.
                _auth.value = AuthState(user = resp.user, isLoggedIn = true, isLoading = false)
                login()

            } catch (t: Throwable) {
                // On failure, update the state with an error message.
                _auth.value = AuthState(error = t.message)
            }
        }
    }

    private fun loadProfile() {

        viewModelScope.launch {
            val loggedIn = dataStore.isLoggedIn()
            _auth.value = AuthState(isLoading = false, isLoggedIn = loggedIn)
            // val jwt = dataStore.loadJwt() ?: return Result.failure(IllegalStateException("No JWT"))
            // Set the state to loading.
            _auth.value = AuthState(isLoading = true)
            val jwt = dataStore.loadJwt()
            if (jwt == null) {
                // If there's no token, stop loading and ensure user is null.
                _auth.value = AuthState(isLoading = false, user = null)
                return@launch
            }
            try {
                val me = api.me("Bearer $jwt")
                // On success, update the state with the user's data and stop loading.
                _auth.value = AuthState(isLoading = false, user = me, isLoggedIn = true)
            } catch (t: Throwable) {
                // In case of an error (e.g., expired token), stop loading and clear user data.
                _auth.value = AuthState(isLoading = false, user = null, error = "Session expired. Please log in")
            }
        }
    }




    fun login()  { viewModelScope.launch { dataStore.setLoggedIn(true) } }

    fun logout() { viewModelScope.launch {
        dataStore.setLoggedIn(false)
        dataStore.clearJwt()
    }
    }
}