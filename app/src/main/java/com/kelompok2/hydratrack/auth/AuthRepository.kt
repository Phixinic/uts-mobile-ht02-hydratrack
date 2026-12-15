package com.kelompok2.hydratrack.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class AuthRepository(val auth: FirebaseAuth = FirebaseAuth.getInstance()) {
    fun login(email: String, password: String) = auth.signInWithEmailAndPassword(email, password)
    fun register(email: String, password: String) = auth.createUserWithEmailAndPassword(email, password)
    fun reset(email: String) = auth.sendPasswordResetEmail(email)
    fun google(idToken: String) = auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
    fun logout() = auth.signOut()
}
