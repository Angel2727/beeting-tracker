package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_prompts")
data class CustomPromptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val promptTemplate: String,
    val iconName: String = "AutoAwesome",
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
