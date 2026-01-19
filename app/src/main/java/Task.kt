package com.example.hehe

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey // Note: autoGenerate is removed
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    var isDone: Boolean = false,
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
)
