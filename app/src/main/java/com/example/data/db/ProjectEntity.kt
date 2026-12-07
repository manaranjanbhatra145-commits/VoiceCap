package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val text: String,
    val voiceId: String,
    val voiceName: String,
    val speed: Float,
    val pitch: Float,
    val toneId: String,
    val durationMs: Long,
    val audioFilePath: String,
    val wordsJson: String,
    val styleJson: String,
    val createdAt: Long = System.currentTimeMillis()
)
