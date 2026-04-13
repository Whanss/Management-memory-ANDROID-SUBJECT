package com.ikhwan.belajarapi.model

data class UserResponse(
    val status: String,
    val message: String,
    val data: DataResponses? // Field 'data' sekarang bertipe objek, bukan String
)

data class DataResponses(
    val user: User,
    val token: String,
    val token_type: String,
    val expires_at: Int
)