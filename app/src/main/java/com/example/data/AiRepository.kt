package com.example.data

interface AiRepository {
    suspend fun generateSetupAndIdea(
        userPrompt: String,
        currentConfig: VelocityConfig
    ): GeneratedIdeaResult
}

/**
 * Fallback sample implementation used when Firebase AI Logic is not enabled.
 * Clearly labels every output as sample mode so the UI displays a Firebase notice.
 */
class PlaceholderAiRepository : AiRepository {
    override suspend fun generateSetupAndIdea(
        userPrompt: String,
        currentConfig: VelocityConfig
    ): GeneratedIdeaResult {
        val q = userPrompt.lowercase()
        return when {
            "bridge" in q || "bedwars" in q || "clutch" in q -> GeneratedIdeaResult(
                isSampleMode = true,
                title = "Sample: Godbridge & Bedwars Sweat Setup",
                promptSummary = "Sample configuration tuned for high-speed bridging, crisp block outlines, and dynamic chest/shop crosshair snapping.",
                addonConcept = "Sample Add-on Idea: 'BridgeGhost Trajectory' — renders a 3-block ghost scaffold preview under your feet when crouch-peeking at 45° and plays a low-latency click chime at 14+ CPS.",
                generatedPrompt = "Build a Minecraft Bedrock 1.21.50 behavior + resource pack that highlights scaffold edge blocks in cyan when pitch > 72°, forces dynamic crosshair slot-snap inside villager item shops, and tracks bridge clutch CPS.",
                recommendedConfig = currentConfig.copy(
                    preset = HudPreset.CUSTOM,
                    crosshair = currentConfig.crosshair.copy(
                        enabled = true,
                        sizeDp = 17f,
                        colorHex = 0xFF00E5FF,
                        outline = CrosshairOutline.CRISP_BLACK,
                        behavior = CrosshairBehavior.DYNAMIC_LOCK
                    ),
                    pvpVisuals = currentConfig.pvpVisuals.copy(
                        bridgerHelperEnabled = true,
                        blockOutlineEnabled = true,
                        blockOutlineColorHex = 0xFF00E5FF,
                        blockOutlineThickness = 3.5f,
                        cpsCounterEnabled = true,
                        toggleSprintEnabled = true
                    )
                ),
                roastComment = "Sample Mode: At least now if you fall off your bridge, you can't blame your crosshair."
            )
            "smp" in q || "voice" in q || "clan" in q || "raid" in q -> GeneratedIdeaResult(
                isSampleMode = true,
                title = "Sample: SMP Raid & Comms Setup",
                promptSummary = "Sample telemetry HUD with Fullbright, Coords, Open-Mic Proximity Voice, and glowing entity hitboxes for cave raids.",
                addonConcept = "Sample Add-on Idea: 'Squad Comms Beacon' — drops temporary 3D hologram ping markers at your crosshair raycast and syncs proximity voice falloff zones inside Nether portals.",
                generatedPrompt = "Create a Bedrock 1.21.50 Script API add-on adding raycast team ping beacons, 32-block proximity voice metadata packets, and cave fullbright lightmap overrides without hurting FPS.",
                recommendedConfig = currentConfig.copy(
                    preset = HudPreset.CUSTOM,
                    voice = currentConfig.voice.copy(
                        enabled = true,
                        muted = false,
                        deafened = false,
                        mode = VoiceMode.OPEN_MIC,
                        proximityRadiusBlocks = 32,
                        overlayEnabled = true
                    ),
                    pvpVisuals = currentConfig.pvpVisuals.copy(
                        fullbrightEnabled = true,
                        coordsCounterEnabled = true,
                        pingCounterEnabled = true,
                        hitboxesReachEnabled = true
                    )
                ),
                roastComment = "Sample Mode: Zero excuse for getting lost at Y=11 with coords AND fullbright on."
            )
            else -> GeneratedIdeaResult(
                isSampleMode = true,
                title = "Sample: Hyper-Minimal Ranked Duels Setup",
                promptSummary = "Sample stripped-back PvP preset keeping only Java Crosshair Lock, CPS, FPS, Ping, and Reach Ring active.",
                addonConcept = "Sample Add-on Idea: 'Velocity Hit-Reg Profiler' — logs client swing angle vs server knockback tick delta into an on-screen mini graph so bad players finally see they just missed.",
                generatedPrompt = "Generate a Velocity Client JSON profile and Bedrock 1.21.50 low-fire resource pack with 16px short swords, neon emerald hitboxes, 35-FOV tactical zoom, and zero HUD bloat.",
                recommendedConfig = VelocityConfig.forPreset(HudPreset.PVP_MINIMAL).copy(
                    preset = HudPreset.CUSTOM,
                    crosshair = CrosshairSettings(
                        enabled = true,
                        sizeDp = 16f,
                        colorHex = 0xFF00FF9D,
                        outline = CrosshairOutline.DOUBLE_STROKE,
                        behavior = CrosshairBehavior.DYNAMIC_LOCK
                    ),
                    pvpVisuals = VelocityConfig.forPreset(HudPreset.PVP_MINIMAL).pvpVisuals.copy(
                        zoomFov = 35,
                        hitboxesReachEnabled = true,
                        fullbrightEnabled = true
                    )
                ),
                roastComment = "Sample Mode: Strip the clutter, lock the crosshair, and stop blaming your ping."
            )
        }
    }
}
