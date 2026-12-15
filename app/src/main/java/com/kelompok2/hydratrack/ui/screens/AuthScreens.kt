package com.kelompok2.hydratrack.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.kelompok2.hydratrack.auth.AuthState
import com.kelompok2.hydratrack.auth.AuthViewModel
import com.kelompok2.hydratrack.ui.theme.GradientStart
import com.kelompok2.hydratrack.ui.theme.GradientMiddle
import com.kelompok2.hydratrack.ui.theme.DeepBlue

@Composable
fun AuthScreens(vm: AuthViewModel, state: AuthState) {
    var page by rememberSaveable { mutableStateOf("welcome") }
    var email by rememberSaveable { mutableStateOf("") }
    // Password tidak dimasukkan ke saved instance state atau preferences.
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val context = LocalContext.current
    fun go(to: String) {
        if (state.busy) return
        password = ""; confirmation = ""; showPassword = false
        vm.clearMessage(); page = to
    }
    BackHandler(page != "welcome" || state.busy) { if (!state.busy) go(if (page == "reset") "login" else "welcome") }
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(DeepBlue, GradientStart, GradientMiddle)), RoundedCornerShape(28.dp)).padding(24.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("HydraTrack", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text("Pantau hidrasi harianmu", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                    Text("Catat minuman, lihat progres, dan bangun kebiasaan harian.", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            if (page != "welcome") {
                TextButton(onClick = { go(if (page == "reset") "login" else "welcome") }, enabled = !state.busy, modifier = Modifier.align(Alignment.Start)) { Text("‹ Kembali") }
            }
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(when (page) { "login" -> "Masuk"; "register" -> "Buat akun"; "reset" -> "Lupa kata sandi"; else -> "Selamat datang" }, style = MaterialTheme.typography.headlineSmall)
                    Text(when (page) { "login" -> "Masuk untuk membuka catatan akun di perangkat ini."; "register" -> "Daftar dengan email untuk memulai."; "reset" -> "Masukkan email untuk meminta tautan reset."; else -> "Gunakan akun atau lanjutkan tanpa internet sebagai tamu." }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (page != "welcome") {
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), enabled = !state.busy, modifier = Modifier.fillMaxWidth())
                        if (page != "reset") {
                            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Kata sandi") }, singleLine = true,
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = { TextButton(onClick = { showPassword = !showPassword }, enabled = !state.busy) { Text(if (showPassword) "Sembunyi" else "Lihat") } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), enabled = !state.busy, modifier = Modifier.fillMaxWidth())
                        }
                        if (page == "register") {
                            OutlinedTextField(value = confirmation, onValueChange = { confirmation = it }, label = { Text("Ulangi kata sandi") }, singleLine = true,
                                visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), enabled = !state.busy, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    state.notice?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
                    if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    Button(onClick = { when (page) { "login" -> vm.login(email, password); "register" -> vm.register(email, password, confirmation); "reset" -> vm.reset(email); else -> go("login") } }, enabled = !state.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                        Text(when (page) { "register" -> "Daftar"; "reset" -> "Kirim tautan reset"; else -> "Masuk" })
                    }
                    if (page == "welcome" || page == "login") {
                        OutlinedButton(onClick = { go("register") }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Buat akun") }
                    }
                    if (page == "register") TextButton(onClick = { go("login") }, enabled = !state.busy) { Text("Sudah punya akun? Masuk") }
                    if (page == "login") TextButton(onClick = { go("reset") }, enabled = !state.busy) { Text("Lupa kata sandi?") }
                    if (page != "reset") {
                        HorizontalDivider()
                        OutlinedButton(onClick = { vm.google(context) }, enabled = !state.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Masuk dengan Google") }
                        TextButton(onClick = vm::guest, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Lanjutkan sebagai tamu") }
                    }
                }
            }
            Text("Catatan disimpan lokal di perangkat ini. Login awal membutuhkan internet. Gunakan data simulasi untuk UAS.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
