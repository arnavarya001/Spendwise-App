package com.example.spendwise

import com.example.spendwise.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun createUserInFirestore(firebaseUser: FirebaseUser) {
        val user = User(
            uid = firebaseUser.uid,
            name = firebaseUser.displayName ?: "",
            email = firebaseUser.email ?: "",
            profilePictureUrl = firebaseUser.photoUrl?.toString() ?: "",
            phoneNumber = firebaseUser.phoneNumber ?: ""
        )
        
        try {
            firestore.collection("users").document(user.uid).set(user).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getCurrentUser(): FirebaseUser? = auth.currentUser
}
