package com.fabian.homefitpointsandroid

import android.content.Context
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import kotlinx.coroutines.tasks.await

object AuthManager {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val isUserLoggedIn: Boolean
        get() = auth.currentUser != null

    val currentUserEmail: String?
        get() = auth.currentUser?.email

    suspend fun login(email: String, pass: String): Result<Unit> {
        return try {
            auth.signInWithEmailAndPassword(email, pass).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signup(email: String, pass: String): Result<Unit> {
        return try {
            auth.createUserWithEmailAndPassword(email, pass).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }
    fun getAuthErrorMessage(context: Context, e: Throwable?): String {
        return when (e) {
            is FirebaseAuthInvalidCredentialsException -> context.getString(R.string.error_wrong_password)
            is FirebaseAuthInvalidUserException -> context.getString(R.string.error_user_not_found)
            is FirebaseAuthUserCollisionException -> context.getString(R.string.error_email_already_in_use)
            is FirebaseNetworkException -> context.getString(R.string.error_network)
            else -> context.getString(R.string.error_generic)
        }
    }
}