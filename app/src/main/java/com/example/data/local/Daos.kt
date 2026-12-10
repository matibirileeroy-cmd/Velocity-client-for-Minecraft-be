package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientProfileDao {
    @Query("SELECT * FROM client_profiles ORDER BY isBuiltIn DESC, updatedAt DESC")
    fun getAllProfiles(): Flow<List<ClientProfileEntity>>

    @Query("SELECT COUNT(*) FROM client_profiles")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ClientProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: ClientProfileEntity)

    @Query("DELETE FROM client_profiles WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomProfile(id: Int)
}

@Dao
interface SavedServerDao {
    @Query("SELECT * FROM saved_servers ORDER BY isFavorite DESC, lastJoinedAt DESC")
    fun getAllServers(): Flow<List<SavedServerEntity>>

    @Query("SELECT COUNT(*) FROM saved_servers")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServer(server: SavedServerEntity): Long

    @Update
    suspend fun updateServer(server: SavedServerEntity)

    @Query("DELETE FROM saved_servers WHERE id = :id")
    suspend fun deleteServer(id: Int)
}

@Dao
interface SmpServerDao {
    @Query("SELECT * FROM smp_servers ORDER BY id ASC")
    fun getAllSmpServers(): Flow<List<SmpServerEntity>>

    @Query("SELECT COUNT(*) FROM smp_servers")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSmpServer(server: SmpServerEntity): Long

    @Update
    suspend fun updateSmpServer(server: SmpServerEntity)

    @Query("DELETE FROM smp_servers WHERE id = :id")
    suspend fun deleteSmpServer(id: Int)
}

@Dao
interface InstalledPackDao {
    @Query("SELECT * FROM installed_packs ORDER BY priorityOrder ASC, id ASC")
    fun getAllPacks(): Flow<List<InstalledPackEntity>>

    @Query("SELECT COUNT(*) FROM installed_packs")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPack(pack: InstalledPackEntity): Long

    @Update
    suspend fun updatePack(pack: InstalledPackEntity)

    @Update
    suspend fun updatePacks(packs: List<InstalledPackEntity>)

    @Query("DELETE FROM installed_packs WHERE id = :id")
    suspend fun deletePack(id: Int)
}

@Dao
interface SkinCapeSetupDao {
    @Query("SELECT * FROM skin_cape_setups ORDER BY createdAt DESC")
    fun getAllSetups(): Flow<List<SkinCapeSetupEntity>>

    @Query("SELECT COUNT(*) FROM skin_cape_setups")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetup(setup: SkinCapeSetupEntity): Long

    @Query("DELETE FROM skin_cape_setups WHERE id = :id")
    suspend fun deleteSetup(id: Int)
}
