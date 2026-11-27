package com.example.snapquest

data class Notification(
    val userId: String = "",
    val timestamp: Long = 0L,
    var username: String = "",
    var profileImage: String = "",
    var message: String = "",
    var receiverId: String = ""
)
