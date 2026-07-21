package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LinkedDeviceDao {

    @Query("SELECT * FROM linked_devices ORDER BY lastActiveTimestamp DESC")
    fun getAllLinkedDevicesFlow(): Flow<List<LinkedDeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: LinkedDeviceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevices(devices: List<LinkedDeviceEntity>)

    @Query("DELETE FROM linked_devices WHERE deviceId = :deviceId")
    suspend fun revokeDevice(deviceId: String)

    @Query("DELETE FROM linked_devices WHERE isCurrentDevice = 0")
    suspend fun revokeAllOtherDevices()
}
