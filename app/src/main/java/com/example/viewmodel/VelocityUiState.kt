package com.example.viewmodel

import com.example.data.ArmorSlotStatus
import com.example.data.BlockbenchCube
import com.example.data.ConversionReport
import com.example.data.CrosshairTargetType
import com.example.data.GeneratedIdeaResult
import com.example.data.PlatformModResult
import com.example.data.ModPlatformSource
import com.example.data.PotionEffectStatus
import com.example.data.ReplayClip
import com.example.data.ReplaySystemState
import com.example.data.VelocityCatalogData
import com.example.data.VelocityConfig
import com.example.data.VoiceParticipant
import com.example.data.local.ClientProfileEntity
import com.example.data.local.InstalledPackEntity
import com.example.data.local.SavedServerEntity
import com.example.data.local.SkinCapeSetupEntity
import com.example.data.local.SmpServerEntity

enum class VelocityTab(val label: String) {
    HUD("HUD"),
    MODULES("Modules"),
    MODS("Modrinth & CF"),
    BLOCKBENCH("Blockbench 3D"),
    SERVERS("Servers"),
    UTILITIES("Shaders & Replay")
}

enum class ModuleCategory(val label: String) {
    ALL("All"),
    HUD_ELEMENTS("HUD Elements"),
    COMBAT("Combat Utilities"),
    VISUALS_3D("3D & Visuals"),
    MOVEMENT("Movement"),
    VOICE("Proximity Voice")
}

enum class ServerSubTab(val label: String) {
    QUICK_LIST("Quick List"),
    SMP_PANEL("SMP Hosting")
}

enum class ModsSubTab(val label: String) {
    BROWSER("Modrinth & CF"),
    CONVERTER("Java→Bedrock"),
    PACK_MANAGER("Packs")
}

enum class UtilitiesSubTab(val label: String) {
    SHADERS("Shader Manager"),
    REPLAY("Replay System"),
    SKIN_STUDIO("Skin & Add-ons")
}

data class BlockbenchWorkspaceState(
    val activeTemplateId: String = VelocityCatalogData.blockbenchTemplates.first().id,
    val modelIdentifier: String = VelocityCatalogData.blockbenchTemplates.first().identifier,
    val cubes: List<BlockbenchCube> = VelocityCatalogData.blockbenchTemplates.first().cubes,
    val selectedCubeId: String? = VelocityCatalogData.blockbenchTemplates.first().cubes.firstOrNull()?.id,
    val orbitYawDeg: Float = 38f,
    val orbitPitchDeg: Float = 24f,
    val viewportZoom: Float = 1.0f,
    val showGrid: Boolean = true,
    val showWireframe: Boolean = true,
    val lastExportedGeoJson: String? = null
)

data class LiveTelemetry(
    val fps: Int = 120,
    val pingMs: Int = 22,
    val coordX: Int = 148,
    val coordY: Int = 72,
    val coordZ: Int = -394,
    val facingDir: String = "NE",
    val cps: Int = 0,
    val bridgeYawDeg: Float = 45.0f,
    val bridgePitchDeg: Float = 76.4f,
    val reachBlocks: Float = 2.94f,
    val armorSlots: List<ArmorSlotStatus> = VelocityCatalogData.defaultArmorStatus,
    val potionEffects: List<PotionEffectStatus> = VelocityCatalogData.defaultPotionEffects,
    val voiceParticipants: List<VoiceParticipant> = listOf(
        VoiceParticipant("VeloMain", 6, isSpeaking = true, isMuted = false, teamTag = "ALLY"),
        VoiceParticipant("KairoSweats", 14, isSpeaking = false, isMuted = false, teamTag = "ALLY"),
        VoiceParticipant("VoidRushed", 19, isSpeaking = true, isMuted = false, teamTag = "ENEMY")
    )
)

data class VelocityUiState(
    val activeTab: VelocityTab = VelocityTab.HUD,
    val config: VelocityConfig = VelocityConfig(),
    val profiles: List<ClientProfileEntity> = emptyList(),
    val activeProfileId: Int? = null,
    val isLaunching: Boolean = false,
    val launchProgressText: String? = null,
    val launchBanner: String? = null,

    // Modules filtering & sandbox triggers
    val moduleSearchQuery: String = "",
    val moduleCategory: ModuleCategory = ModuleCategory.ALL,
    val hurtFlashPulseId: Int = 0,
    val zoomPreviewActive: Boolean = false,

    // Voice runtime check
    val hasMicPermission: Boolean = false,
    val micTestActive: Boolean = false,
    val micInputLevel: Float = 0.0f,

    // Servers & SMP
    val serverSubTab: ServerSubTab = ServerSubTab.QUICK_LIST,
    val servers: List<SavedServerEntity> = emptyList(),
    val smpServers: List<SmpServerEntity> = emptyList(),
    val selectedSmpId: Int? = null,

    // Modrinth, CurseForge, Universal Converter & Pack Manager
    val modsSubTab: ModsSubTab = ModsSubTab.BROWSER,
    val modSearchQuery: String = "",
    val selectedPlatformSource: ModPlatformSource = ModPlatformSource.ALL,
    val selectedModCategory: String = "All",
    val platformResults: List<PlatformModResult> = emptyList(),
    val isSearchingPlatform: Boolean = false,
    val platformStatusNote: String = "Connecting to Modrinth & CurseForge...",
    val curseForgeKeyMissing: Boolean = true,
    val installedPacks: List<InstalledPackEntity> = emptyList(),
    val converterSourceName: String = "Sodium + Iris Fabric Bridge",
    val converterSourceVersion: String = "1.21.30",
    val converterSourceFormat: String = "Java Fabric .jar",
    val converterTargetVersion: String = "1.21.50",
    val converterTargetFormat: String = "Bedrock .mcaddon",
    val isConverting: Boolean = false,
    val conversionReport: ConversionReport? = null,
    val packHealthSummary: PackHealthSummary? = null,

    // Blockbench 3D Workspace
    val blockbench: BlockbenchWorkspaceState = BlockbenchWorkspaceState(),

    // Shaders, Replay & Skin Studio
    val utilitiesSubTab: UtilitiesSubTab = UtilitiesSubTab.SHADERS,
    val replayClips: List<ReplayClip> = VelocityCatalogData.sampleReplays,
    val replayState: ReplaySystemState = ReplaySystemState(),
    val selectedSkinId: String = VelocityCatalogData.skinArchetypes.first().id,
    val customSkinUri: String? = null,
    val selectedCapeId: String = VelocityCatalogData.capeDesigns.first().id,
    val capeTintHex: Long = 0xFFFF6B1A,
    val capeFlutterEnabled: Boolean = true,
    val showCapeBackView: Boolean = false,
    val savedSkinSetups: List<SkinCapeSetupEntity> = emptyList(),
    val ideaPromptInput: String = "",
    val isGeneratingIdea: Boolean = false,
    val generatedIdea: GeneratedIdeaResult? = null,

    // Live Telemetry & Interactive Sandbox
    val telemetry: LiveTelemetry = LiveTelemetry(),
    val sandboxTarget: CrosshairTargetType = CrosshairTargetType.PLAYER,
    val roastTickerIndex: Int = 0,
    val statusToast: String? = null
)
