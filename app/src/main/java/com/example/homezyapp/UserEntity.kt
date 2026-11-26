package com.example.homezyapp

data class UserEntity(
    val email: String,
    val fullName: String,
    val password: String,
    val role: String // "BUYER" or "OWNER" (seller)
)