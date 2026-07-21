package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ChatEntity::class,
        MessageEntity::class,
        GroupMemberEntity::class,
        LinkedDeviceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CipherDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun linkedDeviceDao(): LinkedDeviceDao

    companion object {
        @Volatile
        private var INSTANCE: CipherDatabase? = null

        fun getInstance(context: Context): CipherDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CipherDatabase::class.java,
                    "cipher_chat.db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
