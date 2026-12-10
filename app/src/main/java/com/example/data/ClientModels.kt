package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import org.json.JSONArray
import org.json.JSONObject

enum class HudPreset(val label: String, val roastTagline: String) {
    PVP_MINIMAL("PvP Minimal", "Zero clutter. Maximum focus. No excuses left."),
    CLEAN_GLASS("Clean Glass", "Translucent charcoal HUD telemetry without blocking your crosshair."),
    FULL_INFO("Full Info", "Every HUD counter, armor bar, and potion timer armed."),
    CUSTOM("Custom", "Hand-tuned PvP setup built to out-trade default mobile clients.")
}

enum class CrosshairOutline(val label: String) {
    CRISP_BLACK("Crisp Black"),
    NEON_GLOW("Orange/Neon Glow"),
    DOUBLE_STROKE("Double Stroke"),
    NONE("None")
}

enum class CrosshairShape(val label: String) {
    PLUS("Classic +"),
    DOT("Precision Dot"),
    CIRCLE_CROSS("Circle +"),
    T_CROSS("T-Cross"),
    CHEVRON("Chevron")
}

enum class CrosshairBehavior(val label: String) {
    STATIC("Static"),
    DYNAMIC_LOCK("Dynamic Lock-On")
}

enum class VoiceMode(val label: String) {
    PUSH_TO_TALK("Push-to-Talk"),
    OPEN_MIC("Open-Mic")
}

enum class CrosshairTargetType(val label: String) {
    PLAYER("Player"),
    CHEST_SLOT("Chest Slot"),
    INVENTORY_SLOT("Inventory Slot"),
    HORSE("Horse"),
    VILLAGER("Villager"),
    HOSTILE_MOB("Mob Target"),
    EMPTY("Air / Free")
}

enum class ReplayCameraMode(val label: String) {
    FIRST_PERSON("First Person"),
    FREE_CAM("Free Cam"),
    ORBIT("360° Orbit")
}

data class CrosshairSettings(
    val enabled: Boolean = true,
    val shape: CrosshairShape = CrosshairShape.PLUS,
    val sizeDp: Float = 18f,
    val thicknessDp: Float = 2.6f,
    val gapDp: Float = 4f,
    val colorHex: Long = 0xFFFF6B1A,
    val outline: CrosshairOutline = CrosshairOutline.CRISP_BLACK,
    val behavior: CrosshairBehavior = CrosshairBehavior.DYNAMIC_LOCK,
    val showTargetLockBadge: Boolean = true
)

data class VoiceChatSettings(
    val enabled: Boolean = true,
    val muted: Boolean = false,
    val deafened: Boolean = false,
    val mode: VoiceMode = VoiceMode.PUSH_TO_TALK,
    val micSensitivity: Float = 0.65f,
    val proximityRadiusBlocks: Int = 24,
    val overlayEnabled: Boolean = true
)

data class KeystrokesSettings(
    val enabled: Boolean = true,
    val posXFraction: Float = 0.04f,
    val posYFraction: Float = 0.54f,
    val scale: Float = 0.95f,
    val showCpsInKeys: Boolean = true,
    val showSpaceBar: Boolean = true
)

data class PvpVisualSettings(
    val cpsCounterEnabled: Boolean = true,
    val toggleSprintEnabled: Boolean = true,
    val toggleSneakEnabled: Boolean = false,
    val bridgerHelperEnabled: Boolean = true,
    val blockOutlineEnabled: Boolean = true,
    val blockOutline3dEnabled: Boolean = true,
    val blockOutlineColorHex: Long = 0xFFFF6B1A,
    val blockOutlineThickness: Float = 2.5f,
    val blockOutlineChroma: Boolean = false,
    val blockOverlay3dEnabled: Boolean = true,
    val blockOverlayColorHex: Long = 0xFFFF6B1A,
    val blockOverlayOpacity: Float = 0.28f,
    val fullbrightEnabled: Boolean = true,
    val zoomEnabled: Boolean = true,
    val zoomFov: Int = 34,
    val zoomSmooth: Boolean = true,
    val motionBlurEnabled: Boolean = true,
    val motionBlurIntensity: Float = 0.45f,
    val hurtColorEnabled: Boolean = true,
    val hurtColorHex: Long = 0xFFFF455E,
    val hurtFlashIntensity: Float = 0.55f,
    val hitboxesReachEnabled: Boolean = true,
    val reachThresholdBlocks: Float = 3.0f,
    val fpsCounterEnabled: Boolean = true,
    val pingCounterEnabled: Boolean = true,
    val coordsCounterEnabled: Boolean = true,
    val showNetherCoords: Boolean = true,
    val armorStatusEnabled: Boolean = true,
    val potionEffectsEnabled: Boolean = true,
    val targetMcVersion: String = "1.21.50"
)

data class ShaderManagerSettings(
    val shadersEnabled: Boolean = true,
    val activeShaderId: String = "shader_ember_pbr",
    val bloomIntensity: Float = 0.62f,
    val shadowSharpness: Float = 0.78f,
    val waterReflections: Boolean = true,
    val volumetricFog: Float = 0.35f,
    val sunAngleDeg: Float = 42f,
    val toneMapping: String = "ACES Filmic"
)

data class ShaderPresetItem(
    val id: String,
    val name: String,
    val tier: String,
    val pipeline: String,
    val fpsImpact: String,
    val accentHex: Long,
    val description: String,
    val defaultBloom: Float,
    val defaultShadow: Float,
    val defaultFog: Float
)

data class ReplayKeyframe(
    val fraction: Float,
    val label: String,
    val colorHex: Long
)

data class ReplayClip(
    val id: String,
    val title: String,
    val mode: String,
    val mapName: String,
    val durationSec: Int,
    val kills: Int,
    val peakCps: Int,
    val sizeMb: Double,
    val createdAt: String,
    val keyframes: List<ReplayKeyframe>
)

data class ReplaySystemState(
    val autoRecordEnabled: Boolean = true,
    val recordVoiceComms: Boolean = true,
    val bufferMinutes: Int = 5,
    val activeClipId: String = "rep_1",
    val isPlaying: Boolean = false,
    val playbackFraction: Float = 0.28f,
    val playbackSpeed: Float = 1.0f,
    val cameraMode: ReplayCameraMode = ReplayCameraMode.ORBIT
)

data class BlockbenchCube(
    val id: String,
    val name: String,
    val originX: Float,
    val originY: Float,
    val originZ: Float,
    val sizeX: Float,
    val sizeY: Float,
    val sizeZ: Float,
    val rotX: Float = 0f,
    val rotY: Float = 0f,
    val rotZ: Float = 0f,
    val colorHex: Long = 0xFFFF6B1A,
    val visible: Boolean = true
) {
    fun toGeoJsonObject(): JSONObject = JSONObject().apply {
        put("name", name)
        put("origin", JSONArray(listOf(originX.toDouble(), originY.toDouble(), originZ.toDouble())))
        put("size", JSONArray(listOf(sizeX.toDouble(), sizeY.toDouble(), sizeZ.toDouble())))
        if (rotX != 0f || rotY != 0f || rotZ != 0f) {
            put("rotation", JSONArray(listOf(rotX.toDouble(), rotY.toDouble(), rotZ.toDouble())))
        }
        put("uv", JSONArray(listOf(0, 0)))
    }
}

data class BlockbenchTemplate(
    val id: String,
    val name: String,
    val identifier: String,
    val textureWidth: Int,
    val textureHeight: Int,
    val cubes: List<BlockbenchCube>
)

data class ArmorSlotStatus(
    val slotName: String,
    val itemName: String,
    val durability: Int,
    val maxDurability: Int,
    val accentHex: Long
)

data class PotionEffectStatus(
    val name: String,
    val amplifier: String,
    val remainingSeconds: Int,
    val accentHex: Long
)

data class VelocityConfig(
    val preset: HudPreset = HudPreset.PVP_MINIMAL,
    val crosshair: CrosshairSettings = CrosshairSettings(),
    val voice: VoiceChatSettings = VoiceChatSettings(),
    val keystrokes: KeystrokesSettings = KeystrokesSettings(),
    val pvpVisuals: PvpVisualSettings = PvpVisualSettings(),
    val shaders: ShaderManagerSettings = ShaderManagerSettings()
) {
    fun toJsonString(): String {
        val root = JSONObject()
        root.put("preset", preset.name)

        val ch = JSONObject().apply {
            put("enabled", crosshair.enabled)
            put("shape", crosshair.shape.name)
            put("sizeDp", crosshair.sizeDp.toDouble())
            put("thicknessDp", crosshair.thicknessDp.toDouble())
            put("gapDp", crosshair.gapDp.toDouble())
            put("colorHex", crosshair.colorHex)
            put("outline", crosshair.outline.name)
            put("behavior", crosshair.behavior.name)
            put("showTargetLockBadge", crosshair.showTargetLockBadge)
        }
        root.put("crosshair", ch)

        val vc = JSONObject().apply {
            put("enabled", voice.enabled)
            put("muted", voice.muted)
            put("deafened", voice.deafened)
            put("mode", voice.mode.name)
            put("micSensitivity", voice.micSensitivity.toDouble())
            put("proximityRadiusBlocks", voice.proximityRadiusBlocks)
            put("overlayEnabled", voice.overlayEnabled)
        }
        root.put("voice", vc)

        val ks = JSONObject().apply {
            put("enabled", keystrokes.enabled)
            put("posXFraction", keystrokes.posXFraction.toDouble())
            put("posYFraction", keystrokes.posYFraction.toDouble())
            put("scale", keystrokes.scale.toDouble())
            put("showCpsInKeys", keystrokes.showCpsInKeys)
            put("showSpaceBar", keystrokes.showSpaceBar)
        }
        root.put("keystrokes", ks)

        val pv = JSONObject().apply {
            put("cpsCounterEnabled", pvpVisuals.cpsCounterEnabled)
            put("toggleSprintEnabled", pvpVisuals.toggleSprintEnabled)
            put("toggleSneakEnabled", pvpVisuals.toggleSneakEnabled)
            put("bridgerHelperEnabled", pvpVisuals.bridgerHelperEnabled)
            put("blockOutlineEnabled", pvpVisuals.blockOutlineEnabled)
            put("blockOutline3dEnabled", pvpVisuals.blockOutline3dEnabled)
            put("blockOutlineColorHex", pvpVisuals.blockOutlineColorHex)
            put("blockOutlineThickness", pvpVisuals.blockOutlineThickness.toDouble())
            put("blockOutlineChroma", pvpVisuals.blockOutlineChroma)
            put("blockOverlay3dEnabled", pvpVisuals.blockOverlay3dEnabled)
            put("blockOverlayColorHex", pvpVisuals.blockOverlayColorHex)
            put("blockOverlayOpacity", pvpVisuals.blockOverlayOpacity.toDouble())
            put("fullbrightEnabled", pvpVisuals.fullbrightEnabled)
            put("zoomEnabled", pvpVisuals.zoomEnabled)
            put("zoomFov", pvpVisuals.zoomFov)
            put("zoomSmooth", pvpVisuals.zoomSmooth)
            put("motionBlurEnabled", pvpVisuals.motionBlurEnabled)
            put("motionBlurIntensity", pvpVisuals.motionBlurIntensity.toDouble())
            put("hurtColorEnabled", pvpVisuals.hurtColorEnabled)
            put("hurtColorHex", pvpVisuals.hurtColorHex)
            put("hurtFlashIntensity", pvpVisuals.hurtFlashIntensity.toDouble())
            put("hitboxesReachEnabled", pvpVisuals.hitboxesReachEnabled)
            put("reachThresholdBlocks", pvpVisuals.reachThresholdBlocks.toDouble())
            put("fpsCounterEnabled", pvpVisuals.fpsCounterEnabled)
            put("pingCounterEnabled", pvpVisuals.pingCounterEnabled)
            put("coordsCounterEnabled", pvpVisuals.coordsCounterEnabled)
            put("showNetherCoords", pvpVisuals.showNetherCoords)
            put("armorStatusEnabled", pvpVisuals.armorStatusEnabled)
            put("potionEffectsEnabled", pvpVisuals.potionEffectsEnabled)
            put("targetMcVersion", pvpVisuals.targetMcVersion)
        }
        root.put("pvpVisuals", pv)

        val sh = JSONObject().apply {
            put("shadersEnabled", shaders.shadersEnabled)
            put("activeShaderId", shaders.activeShaderId)
            put("bloomIntensity", shaders.bloomIntensity.toDouble())
            put("shadowSharpness", shaders.shadowSharpness.toDouble())
            put("waterReflections", shaders.waterReflections)
            put("volumetricFog", shaders.volumetricFog.toDouble())
            put("sunAngleDeg", shaders.sunAngleDeg.toDouble())
            put("toneMapping", shaders.toneMapping)
        }
        root.put("shaders", sh)
        return root.toString(2)
    }

    companion object {
        fun forPreset(preset: HudPreset): VelocityConfig = when (preset) {
            HudPreset.PVP_MINIMAL -> VelocityConfig(
                preset = HudPreset.PVP_MINIMAL,
                crosshair = CrosshairSettings(
                    enabled = true,
                    shape = CrosshairShape.PLUS,
                    sizeDp = 16f,
                    colorHex = 0xFFFF6B1A,
                    outline = CrosshairOutline.CRISP_BLACK,
                    behavior = CrosshairBehavior.DYNAMIC_LOCK
                ),
                voice = VoiceChatSettings(enabled = true, overlayEnabled = true, mode = VoiceMode.PUSH_TO_TALK),
                keystrokes = KeystrokesSettings(enabled = true, scale = 0.88f, showSpaceBar = false),
                pvpVisuals = PvpVisualSettings(
                    cpsCounterEnabled = true,
                    toggleSprintEnabled = true,
                    toggleSneakEnabled = false,
                    bridgerHelperEnabled = false,
                    blockOutlineEnabled = true,
                    blockOutline3dEnabled = true,
                    blockOverlay3dEnabled = false,
                    motionBlurEnabled = false,
                    hurtColorEnabled = true,
                    fullbrightEnabled = true,
                    zoomEnabled = true,
                    hitboxesReachEnabled = true,
                    fpsCounterEnabled = true,
                    pingCounterEnabled = true,
                    coordsCounterEnabled = false,
                    armorStatusEnabled = true,
                    potionEffectsEnabled = false
                )
            )
            HudPreset.CLEAN_GLASS -> VelocityConfig(
                preset = HudPreset.CLEAN_GLASS,
                crosshair = CrosshairSettings(
                    enabled = true,
                    shape = CrosshairShape.CIRCLE_CROSS,
                    sizeDp = 18f,
                    colorHex = 0xFFFFFFFF,
                    outline = CrosshairOutline.NEON_GLOW,
                    behavior = CrosshairBehavior.STATIC
                ),
                voice = VoiceChatSettings(enabled = true, overlayEnabled = true, mode = VoiceMode.OPEN_MIC),
                keystrokes = KeystrokesSettings(enabled = true, posXFraction = 0.04f, posYFraction = 0.56f, scale = 0.95f),
                pvpVisuals = PvpVisualSettings(
                    cpsCounterEnabled = true,
                    toggleSprintEnabled = true,
                    toggleSneakEnabled = true,
                    bridgerHelperEnabled = true,
                    blockOutlineEnabled = true,
                    blockOutline3dEnabled = true,
                    blockOutlineColorHex = 0xFF22D3EE,
                    blockOverlay3dEnabled = true,
                    blockOverlayColorHex = 0xFF22D3EE,
                    motionBlurEnabled = true,
                    motionBlurIntensity = 0.35f,
                    hurtColorEnabled = true,
                    fullbrightEnabled = true,
                    zoomEnabled = true,
                    hitboxesReachEnabled = false,
                    fpsCounterEnabled = true,
                    pingCounterEnabled = true,
                    coordsCounterEnabled = true,
                    armorStatusEnabled = true,
                    potionEffectsEnabled = true
                )
            )
            HudPreset.FULL_INFO -> VelocityConfig(
                preset = HudPreset.FULL_INFO,
                crosshair = CrosshairSettings(
                    enabled = true,
                    shape = CrosshairShape.PLUS,
                    sizeDp = 20f,
                    colorHex = 0xFFFF6B1A,
                    outline = CrosshairOutline.DOUBLE_STROKE,
                    behavior = CrosshairBehavior.DYNAMIC_LOCK
                ),
                voice = VoiceChatSettings(enabled = true, overlayEnabled = true, mode = VoiceMode.OPEN_MIC, proximityRadiusBlocks = 32),
                keystrokes = KeystrokesSettings(enabled = true, posXFraction = 0.04f, posYFraction = 0.50f, scale = 1.0f, showCpsInKeys = true),
                pvpVisuals = PvpVisualSettings(
                    cpsCounterEnabled = true,
                    toggleSprintEnabled = true,
                    toggleSneakEnabled = true,
                    bridgerHelperEnabled = true,
                    blockOutlineEnabled = true,
                    blockOutline3dEnabled = true,
                    blockOutlineChroma = true,
                    blockOverlay3dEnabled = true,
                    motionBlurEnabled = true,
                    motionBlurIntensity = 0.55f,
                    hurtColorEnabled = true,
                    fullbrightEnabled = true,
                    zoomEnabled = true,
                    zoomFov = 30,
                    hitboxesReachEnabled = true,
                    fpsCounterEnabled = true,
                    pingCounterEnabled = true,
                    coordsCounterEnabled = true,
                    showNetherCoords = true,
                    armorStatusEnabled = true,
                    potionEffectsEnabled = true
                )
            )
            HudPreset.CUSTOM -> VelocityConfig(preset = HudPreset.CUSTOM)
        }

        fun fromJsonString(raw: String): Result<VelocityConfig> = runCatching {
            val root = JSONObject(raw)
            val preset = runCatching { HudPreset.valueOf(root.optString("preset", "CUSTOM")) }
                .getOrDefault(HudPreset.CUSTOM)

            val ch = root.optJSONObject("crosshair") ?: JSONObject()
            val crosshair = CrosshairSettings(
                enabled = ch.optBoolean("enabled", true),
                shape = runCatching { CrosshairShape.valueOf(ch.optString("shape", "PLUS")) }
                    .getOrDefault(CrosshairShape.PLUS),
                sizeDp = ch.optDouble("sizeDp", 18.0).toFloat().coerceIn(8f, 36f),
                thicknessDp = ch.optDouble("thicknessDp", 2.6).toFloat().coerceIn(1.2f, 6f),
                gapDp = ch.optDouble("gapDp", 4.0).toFloat().coerceIn(1f, 12f),
                colorHex = ch.optLong("colorHex", 0xFFFF6B1A),
                outline = runCatching { CrosshairOutline.valueOf(ch.optString("outline", "CRISP_BLACK")) }
                    .getOrDefault(CrosshairOutline.CRISP_BLACK),
                behavior = runCatching { CrosshairBehavior.valueOf(ch.optString("behavior", "DYNAMIC_LOCK")) }
                    .getOrDefault(CrosshairBehavior.DYNAMIC_LOCK),
                showTargetLockBadge = ch.optBoolean("showTargetLockBadge", true)
            )

            val vc = root.optJSONObject("voice") ?: JSONObject()
            val voice = VoiceChatSettings(
                enabled = vc.optBoolean("enabled", true),
                muted = vc.optBoolean("muted", false),
                deafened = vc.optBoolean("deafened", false),
                mode = runCatching { VoiceMode.valueOf(vc.optString("mode", "PUSH_TO_TALK")) }
                    .getOrDefault(VoiceMode.PUSH_TO_TALK),
                micSensitivity = vc.optDouble("micSensitivity", 0.65).toFloat().coerceIn(0.1f, 1.0f),
                proximityRadiusBlocks = vc.optInt("proximityRadiusBlocks", 24).coerceIn(8, 64),
                overlayEnabled = vc.optBoolean("overlayEnabled", true)
            )

            val ks = root.optJSONObject("keystrokes") ?: JSONObject()
            val keystrokes = KeystrokesSettings(
                enabled = ks.optBoolean("enabled", true),
                posXFraction = ks.optDouble("posXFraction", 0.04).toFloat().coerceIn(0f, 0.85f),
                posYFraction = ks.optDouble("posYFraction", 0.54).toFloat().coerceIn(0f, 0.85f),
                scale = ks.optDouble("scale", 0.95).toFloat().coerceIn(0.6f, 1.5f),
                showCpsInKeys = ks.optBoolean("showCpsInKeys", true),
                showSpaceBar = ks.optBoolean("showSpaceBar", true)
            )

            val pv = root.optJSONObject("pvpVisuals") ?: JSONObject()
            val pvpVisuals = PvpVisualSettings(
                cpsCounterEnabled = pv.optBoolean("cpsCounterEnabled", true),
                toggleSprintEnabled = pv.optBoolean("toggleSprintEnabled", true),
                toggleSneakEnabled = pv.optBoolean("toggleSneakEnabled", false),
                bridgerHelperEnabled = pv.optBoolean("bridgerHelperEnabled", true),
                blockOutlineEnabled = pv.optBoolean("blockOutlineEnabled", true),
                blockOutline3dEnabled = pv.optBoolean("blockOutline3dEnabled", true),
                blockOutlineColorHex = pv.optLong("blockOutlineColorHex", 0xFFFF6B1A),
                blockOutlineThickness = pv.optDouble("blockOutlineThickness", 2.5).toFloat().coerceIn(1f, 6f),
                blockOutlineChroma = pv.optBoolean("blockOutlineChroma", false),
                blockOverlay3dEnabled = pv.optBoolean("blockOverlay3dEnabled", true),
                blockOverlayColorHex = pv.optLong("blockOverlayColorHex", 0xFFFF6B1A),
                blockOverlayOpacity = pv.optDouble("blockOverlayOpacity", 0.28).toFloat().coerceIn(0.05f, 0.8f),
                fullbrightEnabled = pv.optBoolean("fullbrightEnabled", true),
                zoomEnabled = pv.optBoolean("zoomEnabled", true),
                zoomFov = pv.optInt("zoomFov", 34).coerceIn(15, 70),
                zoomSmooth = pv.optBoolean("zoomSmooth", true),
                motionBlurEnabled = pv.optBoolean("motionBlurEnabled", true),
                motionBlurIntensity = pv.optDouble("motionBlurIntensity", 0.45).toFloat().coerceIn(0f, 1f),
                hurtColorEnabled = pv.optBoolean("hurtColorEnabled", true),
                hurtColorHex = pv.optLong("hurtColorHex", 0xFFFF455E),
                hurtFlashIntensity = pv.optDouble("hurtFlashIntensity", 0.55).toFloat().coerceIn(0.1f, 0.95f),
                hitboxesReachEnabled = pv.optBoolean("hitboxesReachEnabled", true),
                reachThresholdBlocks = pv.optDouble("reachThresholdBlocks", 3.0).toFloat().coerceIn(2.5f, 4.5f),
                fpsCounterEnabled = pv.optBoolean("fpsCounterEnabled", true),
                pingCounterEnabled = pv.optBoolean("pingCounterEnabled", true),
                coordsCounterEnabled = pv.optBoolean("coordsCounterEnabled", true),
                showNetherCoords = pv.optBoolean("showNetherCoords", true),
                armorStatusEnabled = pv.optBoolean("armorStatusEnabled", true),
                potionEffectsEnabled = pv.optBoolean("potionEffectsEnabled", true),
                targetMcVersion = pv.optString("targetMcVersion", "1.21.50")
            )

            val sh = root.optJSONObject("shaders") ?: JSONObject()
            val shaders = ShaderManagerSettings(
                shadersEnabled = sh.optBoolean("shadersEnabled", true),
                activeShaderId = sh.optString("activeShaderId", "shader_ember_pbr"),
                bloomIntensity = sh.optDouble("bloomIntensity", 0.62).toFloat().coerceIn(0f, 1f),
                shadowSharpness = sh.optDouble("shadowSharpness", 0.78).toFloat().coerceIn(0f, 1f),
                waterReflections = sh.optBoolean("waterReflections", true),
                volumetricFog = sh.optDouble("volumetricFog", 0.35).toFloat().coerceIn(0f, 1f),
                sunAngleDeg = sh.optDouble("sunAngleDeg", 42.0).toFloat().coerceIn(5f, 175f),
                toneMapping = sh.optString("toneMapping", "ACES Filmic")
            )

            VelocityConfig(preset, crosshair, voice, keystrokes, pvpVisuals, shaders)
        }
    }
}

data class CatalogModItem(
    val id: String,
    val name: String,
    val author: String,
    val category: String,
    val sourceVersion: String,
    val supportedVersions: List<String>,
    val format: String,
    val sizeMb: Double,
    val downloads: String,
    val summary: String,
    val roastNote: String
)

data class ConversionReport(
    val sourceName: String,
    val sourceFormat: String,
    val targetVersion: String,
    val targetFormat: String,
    val newUuid: String,
    val stepsCompleted: List<String>,
    val compatibilityScore: Int,
    val warningNote: String,
    val generatedManifestJson: String
)

data class CapeDesign(
    val id: String,
    val name: String,
    val rarity: String,
    val accentColorHex: Long,
    @DrawableRes val drawableResId: Int?,
    val description: String
)

data class SkinArchetype(
    val id: String,
    val name: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val visorHex: Long,
    val roastLine: String
)

data class VoiceParticipant(
    val gamertag: String,
    val distanceBlocks: Int,
    val isSpeaking: Boolean,
    val isMuted: Boolean,
    val teamTag: String
)

data class SmpBackupItem(
    val id: String,
    val label: String,
    val createdAt: String,
    val sizeMb: Int
)

data class GeneratedIdeaResult(
    val isSampleMode: Boolean,
    val title: String,
    val promptSummary: String,
    val addonConcept: String,
    val generatedPrompt: String,
    val recommendedConfig: VelocityConfig,
    val roastComment: String
)

object VelocityCatalogData {
    val bedrockVersions = listOf("1.21.50", "1.21.30", "1.20.80", "1.19.83", "1.18.30")

    val sourceFormats = listOf(
        "Java Fabric .jar",
        "Java Forge .jar",
        "Java Resource .zip",
        "Bedrock .mcpack",
        "Bedrock .mcaddon"
    )

    val conversionFormats = listOf(
        "Bedrock .mcpack",
        "Bedrock .mcaddon",
        "RenderDragon Material Pack",
        "Behavior Script API v2"
    )

    val shaderPresets = listOf(
        ShaderPresetItem(
            id = "shader_ember_pbr",
            name = "Velocity Ember PBR",
            tier = "DEFERRED",
            pipeline = "RenderDragon Deferred",
            fpsImpact = "-8% FPS",
            accentHex = 0xFFFF6B1A,
            description = "Warm orange rim-lighting, crisp block shadows, and zero visual glare in PvP duels.",
            defaultBloom = 0.62f,
            defaultShadow = 0.78f,
            defaultFog = 0.32f
        ),
        ShaderPresetItem(
            id = "shader_flarial_glass",
            name = "Flarial Clean Reflections",
            tier = "BALANCED",
            pipeline = "Forward+ PBR",
            fpsImpact = "-4% FPS",
            accentHex = 0xFF22D3EE,
            description = "Crystal-clear water reflections and soft directional shadows tuned for 120 FPS.",
            defaultBloom = 0.38f,
            defaultShadow = 0.55f,
            defaultFog = 0.20f
        ),
        ShaderPresetItem(
            id = "shader_potato_boost",
            name = "Potato 240FPS Boost",
            tier = "ESPORTS",
            pipeline = "Lite Unlit+",
            fpsImpact = "+18% FPS",
            accentHex = 0xFF10E88A,
            description = "Strips expensive fog and mip-blur while sharpening ore and enemy silhouette edges.",
            defaultBloom = 0.08f,
            defaultShadow = 0.15f,
            defaultFog = 0.05f
        ),
        ShaderPresetItem(
            id = "shader_nether_vol",
            name = "Crimson Volumetric",
            tier = "ULTRA",
            pipeline = "Volumetric Ray-Stub",
            fpsImpact = "-16% FPS",
            accentHex = 0xFFFF455E,
            description = "Deep atmospheric godrays, reflective obsidian floors, and cinematic replay lighting.",
            defaultBloom = 0.85f,
            defaultShadow = 0.92f,
            defaultFog = 0.65f
        )
    )

    val sampleReplays = listOf(
        ReplayClip(
            id = "rep_1",
            title = "Nodebuff Ranked 1v1 vs VoidRushed",
            mode = "Ranked Duels",
            mapName = "Obsidian Ember Arena",
            durationSec = 142,
            kills = 1,
            peakCps = 16,
            sizeMb = 12.4,
            createdAt = "Today 06:42",
            keyframes = listOf(
                ReplayKeyframe(0.12f, "First Combo", 0xFFFF6B1A),
                ReplayKeyframe(0.45f, "Pearl Clutch", 0xFF22D3EE),
                ReplayKeyframe(0.78f, "Pot Refill", 0xFFA78BFA),
                ReplayKeyframe(0.94f, "Final Kill", 0xFF10E88A)
            )
        ),
        ReplayClip(
            id = "rep_2",
            title = "Bedwars 4v4 Bridge Clutch",
            mode = "Bedwars Squads",
            mapName = "Solstice Spire",
            durationSec = 318,
            kills = 9,
            peakCps = 18,
            sizeMb = 26.8,
            createdAt = "Yesterday 22:15",
            keyframes = listOf(
                ReplayKeyframe(0.18f, "Bed Break", 0xFFFFB800),
                ReplayKeyframe(0.52f, "3-Block Clutch", 0xFFFF6B1A),
                ReplayKeyframe(0.86f, "Team Wipe", 0xFF10E88A)
            )
        ),
        ReplayClip(
            id = "rep_3",
            title = "SMP End Crystal Ambush",
            mode = "Anarchy SMP",
            mapName = "Overworld (-394, 72)",
            durationSec = 205,
            kills = 3,
            peakCps = 14,
            sizeMb = 18.1,
            createdAt = "2 days ago",
            keyframes = listOf(
                ReplayKeyframe(0.24f, "Totem Pop", 0xFFFF455E),
                ReplayKeyframe(0.61f, "Crystal Chain", 0xFFFF6B1A),
                ReplayKeyframe(0.90f, "Loot Secured", 0xFF10E88A)
            )
        )
    )

    val blockbenchTemplates = listOf(
        BlockbenchTemplate(
            id = "bb_katana",
            name = "Ember Short Sword",
            identifier = "geometry.velocity.ember_sword",
            textureWidth = 32,
            textureHeight = 32,
            cubes = listOf(
                BlockbenchCube("c1", "pommel", -1.5f, -6f, -1.5f, 3f, 2f, 3f, colorHex = 0xFFFF6B1A),
                BlockbenchCube("c2", "grip", -1f, -4f, -1f, 2f, 5f, 2f, colorHex = 0xFF2D3340),
                BlockbenchCube("c3", "crossguard", -4f, 1f, -1.5f, 8f, 1.8f, 3f, colorHex = 0xFFFFB800),
                BlockbenchCube("c4", "blade_core", -1.2f, 2.8f, -0.7f, 2.4f, 11f, 1.4f, colorHex = 0xFFF3F5F8),
                BlockbenchCube("c5", "ember_edge", -0.6f, 3.5f, -0.9f, 1.2f, 9.5f, 1.8f, colorHex = 0xFFFF6B1A)
            )
        ),
        BlockbenchTemplate(
            id = "bb_helmet",
            name = "Tactical Visor Helm",
            identifier = "geometry.velocity.tactical_helm",
            textureWidth = 64,
            textureHeight = 64,
            cubes = listOf(
                BlockbenchCube("h1", "crown_shell", -5f, 0f, -5f, 10f, 8f, 10f, colorHex = 0xFF232832),
                BlockbenchCube("h2", "visor_strip", -4.5f, 2.5f, -5.4f, 9f, 2.2f, 1f, colorHex = 0xFFFF6B1A),
                BlockbenchCube("h3", "ear_pod_l", -5.8f, 1.5f, -2f, 1.2f, 4f, 4f, colorHex = 0xFF10E88A),
                BlockbenchCube("h4", "ear_pod_r", 4.6f, 1.5f, -2f, 1.2f, 4f, 4f, colorHex = 0xFF10E88A),
                BlockbenchCube("h5", "crest_fin", -1f, 8f, -3.5f, 2f, 2f, 7f, colorHex = 0xFFFF8C3B)
            )
        ),
        BlockbenchTemplate(
            id = "bb_totem",
            name = "Crystal Anchor Cube",
            identifier = "geometry.velocity.crystal_anchor",
            textureWidth = 64,
            textureHeight = 64,
            cubes = listOf(
                BlockbenchCube("t1", "base_pedestal", -5f, -5f, -5f, 10f, 3f, 10f, colorHex = 0xFF1E222A),
                BlockbenchCube("t2", "core_crystal", -3f, -1f, -3f, 6f, 6f, 6f, rotY = 22f, colorHex = 0xFFFF6B1A),
                BlockbenchCube("t3", "outer_ring_a", -4.5f, 0.5f, -4.5f, 9f, 1.5f, 9f, rotX = 14f, colorHex = 0xFF22D3EE)
            )
        ),
        BlockbenchTemplate(
            id = "bb_elytra",
            name = "Velocity Wing Rig",
            identifier = "geometry.velocity.elytra_wing",
            textureWidth = 64,
            textureHeight = 32,
            cubes = listOf(
                BlockbenchCube("e1", "spine_mount", -2f, -3f, -1f, 4f, 8f, 2f, colorHex = 0xFF2D3340),
                BlockbenchCube("e2", "left_wing", -10f, -4f, 0f, 8f, 11f, 1f, rotZ = -12f, colorHex = 0xFFFF6B1A),
                BlockbenchCube("e3", "right_wing", 2f, -4f, 0f, 8f, 11f, 1f, rotZ = 12f, colorHex = 0xFFFF6B1A),
                BlockbenchCube("e4", "thruster_core", -1.5f, 1f, 1f, 3f, 3f, 1.5f, colorHex = 0xFF22D3EE)
            )
        )
    )

    val defaultArmorStatus = listOf(
        ArmorSlotStatus("HELM", "Netherite Helm", 392, 407, 0xFFFF6B1A),
        ArmorSlotStatus("CHEST", "Netherite Chest", 548, 592, 0xFF10E88A),
        ArmorSlotStatus("LEGS", "Netherite Legs", 488, 555, 0xFF22D3EE),
        ArmorSlotStatus("BOOTS", "Netherite Boots", 310, 481, 0xFFFFB800)
    )

    val defaultPotionEffects = listOf(
        PotionEffectStatus("Speed II", "II", 114, 0xFF22D3EE),
        PotionEffectStatus("Strength II", "II", 78, 0xFFFF6B1A),
        PotionEffectStatus("Fire Res", "I", 285, 0xFFFFB800),
        PotionEffectStatus("Regen", "II", 29, 0xFFFF455E)
    )

    val catalogMods = listOf(
        CatalogModItem(
            id = "mod_1",
            name = "ZeroDelay PvP 16x",
            author = "KairoSweats",
            category = "Resource Pack",
            sourceVersion = "1.21.50",
            supportedVersions = listOf("1.21.50", "1.21.30", "1.20.80"),
            format = ".mcpack",
            sizeMb = 4.2,
            downloads = "482K",
            summary = "Low-fire, short swords, clear UI, and sharp orange-trimmed ore outlines built for ranked duels.",
            roastNote = "Crisp visibility with zero frame drops."
        ),
        CatalogModItem(
            id = "mod_2",
            name = "Sodium + Iris Fabric Bridge",
            author = "VeloPort",
            category = "PvP Client",
            sourceVersion = "1.21.30",
            supportedVersions = listOf("1.21.50"),
            format = "Java Fabric .jar",
            sizeMb = 3.6,
            downloads = "540K",
            summary = "Java Fabric chunk culling & shader uniform bridge ready for Universal Java-to-Bedrock conversion.",
            roastNote = "Converts Fabric mixins into RenderDragon material stubs."
        ),
        CatalogModItem(
            id = "mod_3",
            name = "ForgeReplay & MotionBlur Mod",
            author = "VoidBreaker",
            category = "Utility Mod",
            sourceVersion = "1.20.80",
            supportedVersions = listOf("1.20.80", "1.19.83"),
            format = "Java Forge .jar",
            sizeMb = 5.1,
            downloads = "284K",
            summary = "Java Forge packet replay recorder + camera motion blur shader hooks.",
            roastNote = "Run through Universal Converter to emit Bedrock Script API + RP."
        ),
        CatalogModItem(
            id = "mod_4",
            name = "Velocity Ember PBR Shader",
            author = "SpectreFX",
            category = "Shader/Render",
            sourceVersion = "1.21.30",
            supportedVersions = listOf("1.21.30", "1.21.50"),
            format = ".mcpack",
            sizeMb = 6.7,
            downloads = "610K",
            summary = "Deferred RenderDragon PBR lighting with warm orange rim highlights and zero dark-cave blindness.",
            roastNote = "Balanced for 120 FPS mobile GPUs."
        ),
        CatalogModItem(
            id = "mod_5",
            name = "Java 1.8 Sweat Pack (Ported)",
            author = "HypixPort",
            category = "Resource Pack",
            sourceVersion = "1.18.30",
            supportedVersions = listOf("1.18.30"),
            format = "Java Resource .zip",
            sizeMb = 11.4,
            downloads = "127K",
            summary = "Classic Java 1.8 Wool & Bedwars pack packaged as a Java .zip ready for Bedrock conversion.",
            roastNote = "Convert pack.mcmeta & textures via Universal Converter."
        ),
        CatalogModItem(
            id = "mod_6",
            name = "SMP Proximity Radio & Ping",
            author = "NetPulse",
            category = "Behavior Pack",
            sourceVersion = "1.21.50",
            supportedVersions = listOf("1.21.50", "1.21.30"),
            format = ".mcaddon",
            sizeMb = 3.1,
            downloads = "245K",
            summary = "Adds squad waypoint pings and directional voice proximity metadata for custom SMPs.",
            roastNote = "Built for built-in SMP servers."
        )
    )

    val capeDesigns = listOf(
        CapeDesign(
            id = "cape_crimson",
            name = "Ember Glitch",
            rarity = "MYTHIC",
            accentColorHex = 0xFFFF6B1A,
            drawableResId = R.drawable.img_cape_crimson_1796913399370,
            description = "Carbon-plated ember chevron elytra built for high-APM PvP mains."
        ),
        CapeDesign(
            id = "cape_nebula",
            name = "Nebula Void",
            rarity = "ELITE",
            accentColorHex = 0xFF22D3EE,
            drawableResId = R.drawable.img_cape_nebula_1796913398547,
            description = "Cosmic cyan & obsidian shard cape."
        ),
        CapeDesign(
            id = "cape_emerald",
            name = "Emerald Circuit",
            rarity = "RARE",
            accentColorHex = 0xFF10E88A,
            drawableResId = R.drawable.img_cape_emerald_1796913412319,
            description = "Circuit velocity wing for 16+ CPS players."
        ),
        CapeDesign(
            id = "cape_ghost",
            name = "Charcoal Stealth",
            rarity = "MINIMAL",
            accentColorHex = 0xFFF3F5F8,
            drawableResId = null,
            description = "Procedural monochrome stealth cloak with vibrant orange trim."
        )
    )

    val skinArchetypes = listOf(
        SkinArchetype(
            id = "skin_ember",
            name = "Ember Striker",
            primaryHex = 0xFF1E222A,
            secondaryHex = 0xFFFF6B1A,
            visorHex = 0xFFFFB800,
            roastLine = "Charcoal carbon plating with vibrant orange tactical visor."
        ),
        SkinArchetype(
            id = "skin_obsidian",
            name = "Obsidian Ghost",
            primaryHex = 0xFF16191F,
            secondaryHex = 0xFF22D3EE,
            visorHex = 0xFF10E88A,
            roastLine = "Sleek obsidian stealth armor."
        ),
        SkinArchetype(
            id = "skin_crimson",
            name = "Netherite Demon",
            primaryHex = 0xFF23141C,
            secondaryHex = 0xFFFF455E,
            visorHex = 0xFFFF6B1A,
            roastLine = "Aggressive PvP silhouette."
        ),
        SkinArchetype(
            id = "skin_clean",
            name = "Minimalist Pro",
            primaryHex = 0xFF2B313D,
            secondaryHex = 0xFFF3F5F8,
            visorHex = 0xFFFF6B1A,
            roastLine = "Clean esports uniform."
        )
    )

    val roastFeed = listOf(
        "PvP Suite Armed: Keystrokes, Armor Status, Potion Timers, Reach & 3D Block Outlines active.",
        "Universal Java-to-Bedrock Converter ready: drop .jar Fabric/Forge or .zip resource packs.",
        "Blockbench 3D Workspace live: orbit, edit voxel cubes, and export Bedrock .geo.json.",
        "Real-Time Shader Manager: Ember PBR & Potato 240FPS profiles calibrated.",
        "Replay System recording match keyframes—scrub kills & clutches in 360° Orbit cam."
    )
}
