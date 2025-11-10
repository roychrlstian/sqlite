package com.example.sqlite

// Represents the data structure for a user
data class User(val id: Long, val username: String, val email: String, val password_hash: String)