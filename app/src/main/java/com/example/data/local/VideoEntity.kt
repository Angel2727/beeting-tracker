package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val videoId: String,
    val channelId: String,
    val channelTitle: String,
    val channelAvatarUrl: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val duration: String,
    val publishedAt: String,
    val videoUrl: String,
    val shortDigestPointsJson: String, // JSON array string or pipe-separated bullet points
    val fullDigestMarkdown: String,
    val transcriptSnippet: String,
    val isAiSummarized: Boolean = true,
    val timestampMs: Long = System.currentTimeMillis()
)
