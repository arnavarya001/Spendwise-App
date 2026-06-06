package com.example.spendwise.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val profilePictureUrl: String = "",
    val phoneNumber: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
