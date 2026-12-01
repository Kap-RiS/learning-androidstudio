package com.example.learn_androidstudio.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_details")
data class AppEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String,
    val iconUrl: String,
    val developer: String,
    val ageRating: String,
    val size: String,
    val rating: Float?,
    val isInWishlist: Boolean = false
)