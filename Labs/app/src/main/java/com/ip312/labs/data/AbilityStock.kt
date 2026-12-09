package com.ip312.labs.data

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "ability_stock",
    primaryKeys = ["userId", "abilityId"],
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class AbilityStock(
    val userId: Long,
    val abilityId: String,
    val charges: Int
)
