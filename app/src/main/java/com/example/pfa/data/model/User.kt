package com.example.pfa.data.model

data class User(
    val uid: String = "",
    val username: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val bio: String = "",
    val createdAt: Long = 0L
)

