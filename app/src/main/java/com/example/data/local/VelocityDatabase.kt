package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.HudPreset
import com.example.data.VelocityConfig
import org.json.JSONArray
import org.json.JSONObject

@Database(
    entities = [
        ClientProfileEntity::class,
        SavedServerEntity::class,
        SmpServerEntity::class,
        InstalledPackEntity::class,
        SkinCapeSetupEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VelocityDatabase : RoomDatabase() {
    abstract fun clientProfileDao(): ClientProfileDao
    abstract fun savedServerDao(): SavedServerDao
    abstract fun smpServerDao(): SmpServerDao
    abstract fun installedPackDao(): InstalledPackDao
    abstract fun skinCapeSetupDao(): SkinCapeSetupDao

    companion object {
        @Volatile
        private var INSTANCE: VelocityDatabase? = null

        fun getInstance(context: Context): VelocityDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VelocityDatabase::class.java,
                    "velocity_client_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object DatabaseSeeder {
    suspend fun seedIfEmpty(db: VelocityDatabase) {
        val profileDao = db.clientProfileDao()
        if (profileDao.getCount() == 0) {
            profileDao.insertProfile(
                ClientProfileEntity(
                    name = "PvP Minimal",
                    presetName = HudPreset.PVP_MINIMAL.name,
                    configJson = VelocityConfig.forPreset(HudPreset.PVP_MINIMAL).toJsonString(),
                    isBuiltIn = true
                )
            )
            profileDao.insertProfile(
                ClientProfileEntity(
                    name = "Clean Glass",
                    presetName = HudPreset.CLEAN_GLASS.name,
                    configJson = VelocityConfig.forPreset(HudPreset.CLEAN_GLASS).toJsonString(),
                    isBuiltIn = true
                )
            )
            profileDao.insertProfile(
                ClientProfileEntity(
                    name = "Full Info",
                    presetName = HudPreset.FULL_INFO.name,
                    configJson = VelocityConfig.forPreset(HudPreset.FULL_INFO).toJsonString(),
                    isBuiltIn = true
                )
            )
        }

        val serverDao = db.savedServerDao()
        if (serverDao.getCount() == 0) {
            listOf(
                SavedServerEntity(
                    name = "Zeqa Practice Network",
                    ip = "play.zeqa.net",
                    port = 19132,
                    pingMs = 24,
                    playersOnline = 842,
                    maxPlayers = 1500,
                    motd = "Ranked Nodebuff • Sumo • Boxing",
                    isFavorite = true
                ),
                SavedServerEntity(
                    name = "VeloBedwars EU",
                    ip = "eu.velobw.gg",
                    port = 19132,
                    pingMs = 31,
                    playersOnline = 419,
                    maxPlayers = 800,
                    motd = "Fast Gen 4v4 • Solo Sweats Only",
                    isFavorite = true
                ),
                SavedServerEntity(
                    name = "Hive Bedrock",
                    ip = "geo.hivebedrock.network",
                    port = 19132,
                    pingMs = 46,
                    playersOnline = 14210,
                    maxPlayers = 30000,
                    motd = "Treasure Wars • SkyWars • Bridge",
                    isFavorite = false
                ),
                SavedServerEntity(
                    name = "CubeCraft Bedrock",
                    ip = "mco.cubecraft.net",
                    port = 19132,
                    pingMs = 58,
                    playersOnline = 6820,
                    maxPlayers = 15000,
                    motd = "EggWars • Duels • Lucky Islands",
                    isFavorite = false
                )
            ).forEach { serverDao.insertServer(it) }
        }

        val smpDao = db.smpServerDao()
        if (smpDao.getCount() == 0) {
            val logs1 = JSONArray().apply {
                put("[06:30:11 INFO] VelocityBDS v1.21.50 engine booted in 1.42s")
                put("[06:30:12 INFO] Loaded addon: ProximityVoiceBridge_v2.4.mcaddon")
                put("[06:30:14 INFO] World 'Anarchy_S4' tick loop locked at 20.0 TPS")
                put("[06:31:04 JOIN] KairoSweats connected via UDP 19132 (24ms)")
                put("[06:31:22 WARN] DefaultNoob99 tried joining without whitelist — kicked.")
            }.toString()

            val backups1 = JSONArray().apply {
                put(JSONObject().apply {
                    put("id", "bkp_1")
                    put("label", "Pre-End-Raid Snapshot")
                    put("createdAt", "Today 05:15")
                    put("sizeMb", 428)
                })
                put(JSONObject().apply {
                    put("id", "bkp_2")
                    put("label", "Daily Auto-Backup")
                    put("createdAt", "Yesterday 23:00")
                    put("sizeMb", 412)
                })
            }.toString()

            smpDao.insertSmpServer(
                SmpServerEntity(
                    name = "Velocity Sweat SMP",
                    ip = "smp1.velocity.gg",
                    port = 19134,
                    version = "1.21.50",
                    status = "ONLINE",
                    maxPlayers = 20,
                    onlinePlayers = 7,
                    tps = 20.0,
                    ramUsedMb = 2480,
                    ramMaxMb = 4096,
                    whitelistEnabled = true,
                    whitelistedPlayersCsv = "KairoSweats,VeloMain,VoidBreaker,NightOps",
                    operatorsCsv = "KairoSweats,VeloMain",
                    activePluginsCsv = "ProximityVoice,AntiCheatX,OnePlayerSleep,CombatLogger",
                    backupsJson = backups1,
                    consoleLogsJson = logs1,
                    motd = "Crystal PvP Allowed • No Lag Tolerated"
                )
            )

            val logs2 = JSONArray().apply {
                put("[02:14:00 INFO] Practice Arena saved and shut down cleanly.")
                put("[02:14:01 INFO] Ready for instant cold start.")
            }.toString()

            val backups2 = JSONArray().apply {
                put(JSONObject().apply {
                    put("id", "bkp_3")
                    put("label", "Clean Duel Map v3")
                    put("createdAt", "2 days ago")
                    put("sizeMb", 164)
                })
            }.toString()

            smpDao.insertSmpServer(
                SmpServerEntity(
                    name = "1v1 Clutch Lab",
                    ip = "duels.velocity.gg",
                    port = 19138,
                    version = "1.21.30",
                    status = "OFFLINE",
                    maxPlayers = 10,
                    onlinePlayers = 0,
                    tps = 0.0,
                    ramUsedMb = 0,
                    ramMaxMb = 2048,
                    whitelistEnabled = false,
                    whitelistedPlayersCsv = "KairoSweats",
                    operatorsCsv = "KairoSweats",
                    activePluginsCsv = "KnockbackTuner,ArenaReset",
                    backupsJson = backups2,
                    consoleLogsJson = logs2,
                    motd = "Bot & Clan Warmup Lab"
                )
            )
        }

        val packDao = db.installedPackDao()
        if (packDao.getCount() == 0) {
            listOf(
                InstalledPackEntity(
                    name = "ZeroDelay PvP 16x",
                    packType = "RESOURCE",
                    format = ".mcpack",
                    version = "2.4.1",
                    targetMcVersion = "1.21.50",
                    uuid = "a4f9c210-81b2-4e11-90a2-001122334455",
                    sizeMb = 4.2,
                    isEnabled = true,
                    priorityOrder = 0,
                    healthStatus = "HEALTHY",
                    healthNote = "Manifest v2 valid • RenderDragon materials verified."
                ),
                InstalledPackEntity(
                    name = "Java Cursor & SlotSnap Bridge",
                    packType = "BEHAVIOR",
                    format = ".mcaddon",
                    version = "1.8.0",
                    targetMcVersion = "1.21.50",
                    uuid = "b71d4e80-2201-4a9c-8b33-998877665544",
                    sizeMb = 1.8,
                    isEnabled = true,
                    priorityOrder = 1,
                    healthStatus = "HEALTHY",
                    healthNote = "Script API v1.15.0 active • Zero conflicts."
                ),
                InstalledPackEntity(
                    name = "Legacy Crystal Hitbox Overlay",
                    packType = "BEHAVIOR",
                    format = ".mcpack",
                    version = "0.9.4",
                    targetMcVersion = "1.19.83",
                    uuid = "c3309911-77ab-44cd-88ef-1234567890ab",
                    sizeMb = 2.4,
                    isEnabled = false,
                    priorityOrder = 2,
                    healthStatus = "WARNING",
                    healthNote = "min_engine_version 1.19.83 outdated for 1.21.50. Convert before enabling."
                ),
                InstalledPackEntity(
                    name = "Java 1.8 Sweat Pack Archive",
                    packType = "ARCHIVE",
                    format = ".zip",
                    version = "1.0.0",
                    targetMcVersion = "1.18.30",
                    uuid = "d9912345-1122-4344-99aa-bcdef0123456",
                    sizeMb = 11.4,
                    isEnabled = false,
                    priorityOrder = 3,
                    healthStatus = "BROKEN",
                    healthNote = "Unconverted Java pack.json archive. Run Mod Converter to build Bedrock manifest."
                )
            ).forEach { packDao.insertPack(it) }
        }

        val skinDao = db.skinCapeSetupDao()
        if (skinDao.getCount() == 0) {
            skinDao.insertSetup(
                SkinCapeSetupEntity(
                    setupName = "Ranked Nebula Sweat",
                    skinId = "skin_obsidian",
                    customSkinUri = null,
                    capeId = "cape_nebula",
                    capeTintHex = 0xFF00E5FF,
                    flutterEnabled = true
                )
            )
            skinDao.insertSetup(
                SkinCapeSetupEntity(
                    setupName = "Anarchy Crimson Glitch",
                    skinId = "skin_crimson",
                    customSkinUri = null,
                    capeId = "cape_crimson",
                    capeTintHex = 0xFFFF3B5C,
                    flutterEnabled = true
                )
            )
        }
    }
}
