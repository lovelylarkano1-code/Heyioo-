package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "group_members")
data class GroupMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: String,
    val userId: String,
    val isAdmin: Boolean = false,
    val joinedTimestamp: Long = System.currentTimeMillis()
)
