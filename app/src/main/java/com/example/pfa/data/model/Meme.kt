package com.example.pfa.data.model

data class Meme(
    val id: String = "",
    val userId: String = "",
    val username: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val likes: Int = 0,
    val likedBy: List<String> = emptyList(),
    val createdAt: Long = 0L,
    val title: String = "",
    val category: String = ""
)
