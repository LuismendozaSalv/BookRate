package com.mendoza.bookrate.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.mendoza.bookrate.model.UserModel
import com.mendoza.bookrate.utils.Result
import kotlinx.coroutines.tasks.await

class UserDataSource {
    private val auth: FirebaseAuth by lazy { Firebase.auth }

    fun checkUser(): UserModel? {
        val user = auth.currentUser
        return UserModel(
            email = user?.email ?: "",
            password = ""
        )
    }

    suspend fun login(email: String, password: String): Result<UserModel> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val user = authResult.user
            val userModel = UserModel (
                id = user?.uid,
                name = user?.displayName ?: "",
                email = user?.email ?: email,
                password = ""
            )
            Result.Success(userModel)
        }catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun register(email: String, password: String, name: String): Result<UserModel> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build()
            user?.updateProfile(profileUpdates)
                ?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userModel = UserModel (
                        id = user.uid,
                        name = user.displayName,
                        email = user.email ?: email,
                        password = ""
                    )
                    Result.Success(userModel)
                } else {
                    Log.d("TAG", task.toString())
                }
            }
            val userModel = UserModel (
                id = user?.uid,
                email = user?.email ?: email,
                password = ""
            )
            Result.Success(userModel)
        }catch (e: Exception) {
            Result.Error(e)
        }
    }
}