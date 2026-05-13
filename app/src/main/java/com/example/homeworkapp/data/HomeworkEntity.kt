package com.example.homeworkapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "homework")
data class HomeworkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val subject: String = "",
    val deadline: Long? = null, // epoch millis, nullable when not set
    val createdAt: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
    val imagePaths: String = "" // JSON array of file paths
)
