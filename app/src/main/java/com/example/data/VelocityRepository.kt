package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.ClientProfileEntity
import com.example.data.local.DatabaseSeeder
import com.example.data.local.InstalledPackEntity
import com.example.data.local.SavedServerEntity
import com.example.data.local.SkinCapeSetupEntity
import com.example.data.local.SmpServerEntity
import com.example.data.local.VelocityDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.velocityPrefs by preferencesDataStore(name = "velocity_client_prefs")

class VelocityRepository(
    private val context: Context,
    private val db: VelocityDatabase
) {
    private val activeProfileIdKey = intPreferencesKey("active_profile_id")

    val profiles: Flow<List<ClientProfileEntity>> = db.clientProfileDao().getAllProfiles()
    val servers: Flow<List<SavedServerEntity>> = db.savedServerDao().getAllServers()
    val smpServers: Flow<List<SmpServerEntity>> = db.smpServerDao().getAllSmpServers()
    val installedPacks: Flow<List<InstalledPackEntity>> = db.installedPackDao().getAllPacks()
    val skinCapeSetups: Flow<List<SkinCapeSetupEntity>> = db.skinCapeSetupDao().getAllSetups()

    val activeProfileId: Flow<Int?> = context.velocityPrefs.data.map { prefs ->
        prefs[activeProfileIdKey]
    }

    suspend fun ensureSeeded() {
        DatabaseSeeder.seedIfEmpty(db)
    }

    suspend fun setActiveProfileId(id: Int) {
        context.velocityPrefs.edit { prefs ->
            prefs[activeProfileIdKey] = id
        }
    }

    suspend fun saveProfile(profile: ClientProfileEntity): Int {
        return if (profile.id == 0) {
            db.clientProfileDao().insertProfile(profile).toInt()
        } else {
            db.clientProfileDao().updateProfile(profile)
            profile.id
        }
    }

    suspend fun deleteCustomProfile(id: Int) = db.clientProfileDao().deleteCustomProfile(id)

    suspend fun saveServer(server: SavedServerEntity) {
        if (server.id == 0) db.savedServerDao().insertServer(server)
        else db.savedServerDao().updateServer(server)
    }

    suspend fun deleteServer(id: Int) = db.savedServerDao().deleteServer(id)

    suspend fun saveSmpServer(server: SmpServerEntity): Int {
        return if (server.id == 0) db.smpServerDao().insertSmpServer(server).toInt()
        else {
            db.smpServerDao().updateSmpServer(server)
            server.id
        }
    }

    suspend fun deleteSmpServer(id: Int) = db.smpServerDao().deleteSmpServer(id)

    suspend fun insertPack(pack: InstalledPackEntity) = db.installedPackDao().insertPack(pack)
    suspend fun updatePack(pack: InstalledPackEntity) = db.installedPackDao().updatePack(pack)
    suspend fun updatePacks(packs: List<InstalledPackEntity>) = db.installedPackDao().updatePacks(packs)
    suspend fun deletePack(id: Int) = db.installedPackDao().deletePack(id)

    suspend fun saveSkinCapeSetup(setup: SkinCapeSetupEntity) = db.skinCapeSetupDao().insertSetup(setup)
    suspend fun deleteSkinCapeSetup(id: Int) = db.skinCapeSetupDao().deleteSetup(id)
}
