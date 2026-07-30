package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey val channelId: String,
    val title: String,
    val handle: String,
    val avatarUrl: String,
    val description: String,
    val subscriberCount: String,
    val videoCount: Int,
    val isSubscribed: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
