package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "client_profiles")
data class ClientProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val presetName: String,
    val configJson: String,
    val isBuiltIn: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_servers")
data class SavedServerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val ip: String,
    val port: Int,
    val pingMs: Int,
    val playersOnline: Int,
    val maxPlayers: Int,
    val motd: String,
    val isFavorite: Boolean = false,
    val lastJoinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "smp_servers")
data class SmpServerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val ip: String,
    val port: Int,
    val version: String,
    val status: String,
    val maxPlayers: Int,
    val onlinePlayers: Int,
    val tps: Double,
    val ramUsedMb: Int,
    val ramMaxMb: Int,
    val whitelistEnabled: Boolean,
    val whitelistedPlayersCsv: String,
    val operatorsCsv: String,
    val activePluginsCsv: String,
    val backupsJson: String,
    val consoleLogsJson: String,
    val motd: String
)

@Entity(tableName = "installed_packs")
data class InstalledPackEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val packType: String,
    val format: String,
    val version: String,
    val targetMcVersion: String,
    val uuid: String,
    val sizeMb: Double,
    val isEnabled: Boolean,
    val priorityOrder: Int,
    val healthStatus: String,
    val healthNote: String
)

@Entity(tableName = "skin_cape_setups")
data class SkinCapeSetupEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val setupName: String,
    val skinId: String,
    val customSkinUri: String?,
    val capeId: String,
    val capeTintHex: Long,
    val flutterEnabled: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)
