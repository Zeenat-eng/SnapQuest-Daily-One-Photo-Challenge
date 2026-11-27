package com.example.snapquest

data class Post(
    val userId: String = "",
    val username: String = "",
    val imageUrl: String = "",
    var caption: String = "",
    val date: String = "",
    val timestamp: Long = 0L,
    var likesCount: Int = 0,
    var id: String = ""
)