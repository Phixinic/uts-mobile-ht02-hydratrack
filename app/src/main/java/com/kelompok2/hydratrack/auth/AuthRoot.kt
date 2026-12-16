package com.kelompok2.hydratrack.auth

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok2.hydratrack.ui.navigation.HydraNavGraph
import com.kelompok2.hydratrack.ui.screens.AuthScreens
import com.kelompok2.hydratrack.viewmodel.HydrationViewModel

@Composable
fun AuthRoot(darkTheme: Boolean, onThemeChange: (Boolean) -> Unit) {
    val auth: AuthViewModel = viewModel()
    val state by auth.state.collectAsStateWithLifecycle()
    val session = state.session
    if (session == null) {
        AuthScreens(auth, state)
    } else if (state.busy) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else {
        // Key terpisah: navigasi, form dan cache ViewModel tidak dibawa ke akun lain.
        key(session.uid ?: "guest") {
            val app = LocalContext.current.applicationContext as Application
            val owner = remember { object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() } }
            DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
            val factory = remember(app, session.uid) {
                object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        require(modelClass == HydrationViewModel::class.java)
                        return HydrationViewModel(app, session.uid) as T
                    }
                }
            }
            val vm: HydrationViewModel = viewModel(viewModelStoreOwner = owner, factory = factory)
            HydraNavGraph(darkTheme = darkTheme, onThemeChange = onThemeChange,
                vm = vm, accountLabel = session.label, onLogout = auth::logout)
        }
    }
}
