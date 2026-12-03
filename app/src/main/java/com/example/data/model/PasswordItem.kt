package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "passwords")
data class PasswordItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val password: String,
    val length: Int,
    val strengthLabel: String, // "Sangat Lemah", "Sederhana", "Kuat", "Sangat Kuat"
    val score: Int, // 1 to 4
    val createdAt: Long = System.currentTimeMillis()
)
