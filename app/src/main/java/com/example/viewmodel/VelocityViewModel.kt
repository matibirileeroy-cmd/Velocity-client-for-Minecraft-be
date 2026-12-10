package com.example.viewmodel

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.BlockbenchCube
import com.example.data.CrosshairBehavior
import com.example.data.CrosshairOutline
import com.example.data.CrosshairShape
import com.example.data.CrosshairTargetType
import com.example.data.HudPreset
import com.example.data.ModPlatformRepository
import com.example.data.PlatformModResult
import com.example.data.ModPlatformSource
import com.example.data.PlaceholderAiRepository
import com.example.data.ReplayCameraMode
import com.example.data.ReplayClip
import com.example.data.ReplayKeyframe
import com.example.data.ShaderPresetItem
import com.example.data.SmpBackupItem
import com.example.data.VelocityCatalogData
import com.example.data.VelocityConfig
import com.example.data.VelocityRepository
import com.example.data.VoiceMode
import com.example.data.local.ClientProfileEntity
import com.example.data.local.InstalledPackEntity
import com.example.data.local.SavedServerEntity
import com.example.data.local.SkinCapeSetupEntity
import com.example.data.local.SmpServerEntity
import com.example.data.local.VelocityDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

class VelocityViewModel(application: Application) : AndroidViewModel(application) {
    private val db = VelocityDatabase.getInstance(application)
    private val repository = VelocityRepository(application, db)
    private val modPlatformRepository = ModPlatformRepository()
    private val aiRepository: AiRepository = PlaceholderAiRepository()

    private val _uiState = MutableStateFlow(VelocityUiState())
    val uiState: StateFlow<VelocityUiState> = _uiState.asStateFlow()

    private val tapTimestamps = ArrayDeque<Long>()
    private var micJob: Job? = null
    private var searchJob: Job? = null

    init {
        refreshMicPermission()
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        observeDatabase()
        startTelemetryLoop()
        refreshPlatformMods()
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            repository.profiles.collect { list ->
                _uiState.update { state ->
                    val currentActive = state.activeProfileId
                    val resolvedActive = if (currentActive != null && list.any { it.id == currentActive }) {
                        currentActive
                    } else {
                        list.firstOrNull()?.id
                    }
                    val activeEntity = list.firstOrNull { it.id == resolvedActive }
                    val parsedConfig = activeEntity?.let {
                        VelocityConfig.fromJsonString(it.configJson).getOrNull()
                    } ?: state.config
                    state.copy(
                        profiles = list,
                        activeProfileId = resolvedActive,
                        config = if (state.activeProfileId == null && activeEntity != null) parsedConfig else state.config
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.activeProfileId.collect { savedId ->
                if (savedId != null) {
                    val match = _uiState.value.profiles.firstOrNull { it.id == savedId }
                    if (match != null) {
                        val cfg = VelocityConfig.fromJsonString(match.configJson).getOrNull()
                        _uiState.update {
                            it.copy(
                                activeProfileId = savedId,
                                config = cfg ?: it.config
                            )
                        }
                    } else {
                        _uiState.update { it.copy(activeProfileId = savedId) }
                    }
                }
            }
        }
        viewModelScope.launch {
            repository.servers.collect { servers ->
                _uiState.update { it.copy(servers = servers) }
            }
        }
        viewModelScope.launch {
            repository.smpServers.collect { smps ->
                _uiState.update { state ->
                    val selected = state.selectedSmpId?.takeIf { id -> smps.any { it.id == id } }
                        ?: smps.firstOrNull()?.id
                    state.copy(smpServers = smps, selectedSmpId = selected)
                }
            }
        }
        viewModelScope.launch {
            repository.installedPacks.collect { packs ->
                val health = ModConverterEngine.analyzeHealth(
                    packs,
                    _uiState.value.config.pvpVisuals.targetMcVersion
                )
                _uiState.update { it.copy(installedPacks = packs, packHealthSummary = health) }
            }
        }
        viewModelScope.launch {
            repository.skinCapeSetups.collect { setups ->
                _uiState.update { it.copy(savedSkinSetups = setups) }
            }
        }
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            var tick = 0
            while (isActive) {
                delay(450L)
                tick++
                val now = System.currentTimeMillis()
                while (tapTimestamps.isNotEmpty() && now - tapTimestamps.first() > 1000L) {
                    tapTimestamps.removeFirst()
                }
                val currentCps = tapTimestamps.size

                _uiState.update { state ->
                    val shaderPenalty = when (state.config.shaders.activeShaderId) {
                        "shader_potato_boost" -> 16
                        "shader_nether_vol" -> -14
                        "shader_ember_pbr" -> -6
                        else -> 0
                    }
                    val baseFps = if (state.config.shaders.shadersEnabled) 124 + shaderPenalty else 132
                    val fpsJitter = Random.nextInt(-3, 4)
                    val pingJitter = Random.nextInt(-2, 4)
                    val speakers = state.telemetry.voiceParticipants.mapIndexed { idx, p ->
                        if (tick % 3 == idx) p.copy(isSpeaking = !p.isSpeaking) else p
                    }
                    val updatedPotions = if (tick % 2 == 0) {
                        state.telemetry.potionEffects.map { eff ->
                            val nextSec = if (eff.remainingSeconds > 1) eff.remainingSeconds - 1 else 120
                            eff.copy(remainingSeconds = nextSec)
                        }
                    } else state.telemetry.potionEffects

                    val nextReplay = if (state.replayState.isPlaying) {
                        val step = 0.015f * state.replayState.playbackSpeed
                        val nextFrac = state.replayState.playbackFraction + step
                        if (nextFrac >= 1.0f) {
                            state.replayState.copy(playbackFraction = 0f, isPlaying = false)
                        } else {
                            state.replayState.copy(playbackFraction = nextFrac)
                        }
                    } else state.replayState

                    state.copy(
                        telemetry = state.telemetry.copy(
                            fps = (baseFps + fpsJitter).coerceIn(75, 240),
                            pingMs = (22 + pingJitter).coerceIn(14, 65),
                            cps = currentCps,
                            potionEffects = updatedPotions,
                            voiceParticipants = speakers
                        ),
                        replayState = nextReplay,
                        roastTickerIndex = if (tick % 12 == 0) {
                            (state.roastTickerIndex + 1) % VelocityCatalogData.roastFeed.size
                        } else state.roastTickerIndex
                    )
                }
            }
        }
    }

    fun selectTab(tab: VelocityTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun clearToast() {
        _uiState.update { it.copy(statusToast = null) }
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(statusToast = msg) }
    }

    // --- HUD & Profiles ---

    fun applyPreset(preset: HudPreset) {
        val next = VelocityConfig.forPreset(preset)
        _uiState.update {
            it.copy(
                config = next,
                statusToast = "Switched to ${preset.label}. ${preset.roastTagline}"
            )
        }
    }

    fun selectProfile(profile: ClientProfileEntity) {
        val parsed = VelocityConfig.fromJsonString(profile.configJson).getOrNull() ?: return
        viewModelScope.launch { repository.setActiveProfileId(profile.id) }
        _uiState.update {
            it.copy(
                activeProfileId = profile.id,
                config = parsed,
                statusToast = "Loaded profile '${profile.name}'."
            )
        }
    }

    fun saveCurrentAsProfile(name: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            showToast("Enter a profile name first.")
            return
        }
        viewModelScope.launch {
            val cfg = _uiState.value.config.copy(preset = HudPreset.CUSTOM)
            val id = repository.saveProfile(
                ClientProfileEntity(
                    name = cleanName,
                    presetName = cfg.preset.name,
                    configJson = cfg.toJsonString(),
                    isBuiltIn = false,
                    updatedAt = System.currentTimeMillis()
                )
            )
            repository.setActiveProfileId(id)
            _uiState.update {
                it.copy(
                    activeProfileId = id,
                    config = cfg,
                    statusToast = "Saved profile '$cleanName' to vault."
                )
            }
        }
    }

    fun overwriteActiveProfile() {
        val activeId = _uiState.value.activeProfileId ?: return
        val active = _uiState.value.profiles.firstOrNull { it.id == activeId } ?: return
        viewModelScope.launch {
            repository.saveProfile(
                active.copy(
                    configJson = _uiState.value.config.toJsonString(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            showToast("Updated '${active.name}'.")
        }
    }

    fun deleteCustomProfile(profile: ClientProfileEntity) {
        if (profile.isBuiltIn) {
            showToast("Built-in presets stay locked as fallbacks.")
            return
        }
        viewModelScope.launch {
            repository.deleteCustomProfile(profile.id)
            showToast("Deleted '${profile.name}'.")
        }
    }

    fun importConfigJson(rawJson: String, sourceLabel: String) {
        val parsed = VelocityConfig.fromJsonString(rawJson)
        parsed.onSuccess { cfg ->
            viewModelScope.launch {
                val id = repository.saveProfile(
                    ClientProfileEntity(
                        name = sourceLabel.removeSuffix(".json").take(24).ifBlank { "Imported Setup" },
                        presetName = cfg.preset.name,
                        configJson = cfg.toJsonString(),
                        isBuiltIn = false
                    )
                )
                repository.setActiveProfileId(id)
                _uiState.update {
                    it.copy(
                        activeProfileId = id,
                        config = cfg,
                        statusToast = "Imported '$sourceLabel'."
                    )
                }
            }
        }.onFailure {
            showToast("Invalid Velocity JSON configuration.")
        }
    }

    fun exportConfigJson(): String = _uiState.value.config.toJsonString()

    fun triggerClientLaunch(onTryOpenMinecraft: () -> Boolean) {
        if (_uiState.value.isLaunching) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLaunching = true, launchProgressText = "Arming PvP HUD, shaders & replay hooks...") }
            delay(450L)
            _uiState.update { it.copy(launchProgressText = "Mounting ${_uiState.value.installedPacks.count { p -> p.isEnabled }} active packs...") }
            delay(450L)
            val openedExternal = onTryOpenMinecraft()
            val msg = if (openedExternal) {
                "Velocity Overlay armed. Launching Minecraft Bedrock!"
            } else {
                "Bedrock APK not installed on this device—Velocity HUD Sandbox, Blockbench & SMP Hosting remain active."
            }
            _uiState.update {
                it.copy(
                    isLaunching = false,
                    launchProgressText = null,
                    launchBanner = msg,
                    statusToast = msg
                )
            }
        }
    }

    fun setSandboxTarget(target: CrosshairTargetType) {
        _uiState.update { it.copy(sandboxTarget = target) }
    }

    fun recordCpsTap() {
        val now = System.currentTimeMillis()
        tapTimestamps.addLast(now)
        while (tapTimestamps.isNotEmpty() && now - tapTimestamps.first() > 1000L) {
            tapTimestamps.removeFirst()
        }
        val cps = tapTimestamps.size
        _uiState.update {
            it.copy(telemetry = it.telemetry.copy(cps = cps))
        }
    }

    fun triggerHurtFlashTest() {
        _uiState.update {
            it.copy(
                hurtFlashPulseId = it.hurtFlashPulseId + 1,
                statusToast = if (it.config.pvpVisuals.hurtColorEnabled) {
                    "Hurt color flash preview triggered."
                } else {
                    "Hurt Color module is currently OFF."
                }
            )
        }
    }

    fun toggleZoomPreview() {
        _uiState.update {
            val next = !it.zoomPreviewActive
            it.copy(zoomPreviewActive = next)
        }
    }

    // --- Modules & Filtering ---

    fun setModuleSearch(query: String) {
        _uiState.update { it.copy(moduleSearchQuery = query) }
    }

    fun setModuleCategory(category: ModuleCategory) {
        _uiState.update { it.copy(moduleCategory = category) }
    }

    fun updateConfig(transform: (VelocityConfig) -> VelocityConfig) {
        _uiState.update { state ->
            val updated = transform(state.config).copy(preset = HudPreset.CUSTOM)
            state.copy(config = updated)
        }
    }

    fun toggleCrosshair(enabled: Boolean) = updateConfig {
        it.copy(crosshair = it.crosshair.copy(enabled = enabled))
    }

    fun setCrosshairShape(shape: CrosshairShape) = updateConfig {
        it.copy(crosshair = it.crosshair.copy(shape = shape))
    }

    fun setCrosshairSize(size: Float) = updateConfig {
        it.copy(crosshair = it.crosshair.copy(sizeDp = size))
    }

    fun setCrosshairThickness(thickness: Float) = updateConfig {
        it.copy(crosshair = it.crosshair.copy(thicknessDp = thickness))
    }

    fun setCrosshairGap(gap: Float) = updateConfig {
        it.copy(crosshair = it.crosshair.copy(gapDp = gap))
    }

    fun setCrosshairColor(colorHex: Long) = updateConfig {
        it.copy(crosshair = it.crosshair.copy(colorHex = colorHex))
    }

    fun setCrosshairOutline(outline: CrosshairOutline) = updateConfig {
        it.copy(crosshair = it.crosshair.copy(outline = outline))
    }

    fun setCrosshairBehavior(behavior: CrosshairBehavior) = updateConfig {
        it.copy(crosshair = it.crosshair.copy(behavior = behavior))
    }

    fun toggleVoiceEnabled(enabled: Boolean) = updateConfig {
        it.copy(voice = it.voice.copy(enabled = enabled))
    }

    fun toggleVoiceMute() = updateConfig {
        it.copy(voice = it.voice.copy(muted = !it.voice.muted))
    }

    fun toggleVoiceDeafen() = updateConfig {
        val nextDeaf = !it.voice.deafened
        it.copy(voice = it.voice.copy(deafened = nextDeaf, muted = if (nextDeaf) true else it.voice.muted))
    }

    fun setVoiceMode(mode: VoiceMode) = updateConfig {
        it.copy(voice = it.voice.copy(mode = mode))
    }

    fun setMicSensitivity(value: Float) = updateConfig {
        it.copy(voice = it.voice.copy(micSensitivity = value))
    }

    fun setVoiceRadius(blocks: Int) = updateConfig {
        it.copy(voice = it.voice.copy(proximityRadiusBlocks = blocks))
    }

    fun toggleVoiceOverlay(enabled: Boolean) = updateConfig {
        it.copy(voice = it.voice.copy(overlayEnabled = enabled))
    }

    fun refreshMicPermission() {
        val granted = ContextCompat.checkSelfPermission(
            getApplication(),
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        _uiState.update { it.copy(hasMicPermission = granted) }
    }

    fun toggleMicTest(granted: Boolean) {
        refreshMicPermission()
        if (!granted) {
            _uiState.update { it.copy(micTestActive = false, micInputLevel = 0f) }
            showToast("Microphone permission is required to test Proximity Voice input.")
            return
        }
        if (_uiState.value.micTestActive) {
            stopMicTest()
        } else {
            startMicTest()
        }
    }

    private fun startMicTest() {
        micJob?.cancel()
        _uiState.update { it.copy(micTestActive = true) }
        micJob = viewModelScope.launch(Dispatchers.IO) {
            var recorder: AudioRecord? = null
            try {
                val sampleRate = 16000
                val minBuf = AudioRecord.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(1024)
                if (ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    recorder = AudioRecord(
                        MediaRecorder.AudioSource.MIC,
                        sampleRate,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        minBuf
                    )
                    if (recorder.state == AudioRecord.STATE_INITIALIZED) {
                        recorder.startRecording()
                        val buffer = ShortArray(minBuf / 2)
                        while (isActive && _uiState.value.micTestActive) {
                            val read = recorder.read(buffer, 0, buffer.size)
                            if (read > 0) {
                                var peak = 0
                                for (i in 0 until read) {
                                    val v = abs(buffer[i].toInt())
                                    if (v > peak) peak = v
                                }
                                val norm = (peak / 12000f).coerceIn(0f, 1f)
                                _uiState.update { it.copy(micInputLevel = norm) }
                            }
                            delay(80L)
                        }
                    }
                }
            } catch (_: Exception) {
                while (isActive && _uiState.value.micTestActive) {
                    _uiState.update { it.copy(micInputLevel = Random.nextFloat() * 0.45f) }
                    delay(120L)
                }
            } finally {
                runCatching { recorder?.stop() }
                runCatching { recorder?.release() }
            }
        }
    }

    fun stopMicTest() {
        micJob?.cancel()
        _uiState.update { it.copy(micTestActive = false, micInputLevel = 0f) }
    }

    // --- Modrinth, CurseForge, Universal Converter & Pack Manager ---

    fun setModsSubTab(tab: ModsSubTab) {
        _uiState.update { it.copy(modsSubTab = tab) }
    }

    fun setModSearchQuery(query: String) {
        _uiState.update { it.copy(modSearchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(320L)
            refreshPlatformMods()
        }
    }

    fun setSelectedPlatformSource(source: ModPlatformSource) {
        _uiState.update { it.copy(selectedPlatformSource = source) }
        refreshPlatformMods()
    }

    fun setSelectedModCategory(category: String) {
        _uiState.update { it.copy(selectedModCategory = category) }
        refreshPlatformMods()
    }

    fun refreshPlatformMods() {
        viewModelScope.launch {
            val s = _uiState.value
            _uiState.update { it.copy(isSearchingPlatform = true) }
            val resp = modPlatformRepository.searchMods(
                query = s.modSearchQuery,
                source = s.selectedPlatformSource,
                categoryFilter = s.selectedModCategory
            )
            _uiState.update {
                it.copy(
                    platformResults = resp.items,
                    isSearchingPlatform = false,
                    platformStatusNote = resp.statusNote,
                    curseForgeKeyMissing = resp.curseForgeKeyMissing
                )
            }
        }
    }

    fun loadPlatformModIntoConverter(item: PlatformModResult) {
        _uiState.update {
            it.copy(
                modsSubTab = ModsSubTab.CONVERTER,
                converterSourceName = item.name,
                converterSourceVersion = item.sourceVersion,
                converterSourceFormat = item.format,
                converterTargetVersion = it.config.pvpVisuals.targetMcVersion,
                conversionReport = null,
                statusToast = "Loaded '${item.name}' (${item.platform.label}) into Java→Bedrock Converter."
            )
        }
    }

    fun installPlatformModDirect(item: PlatformModResult) {
        viewModelScope.launch {
            val isJava = item.format.contains("Java", ignoreCase = true) || item.format.contains(".jar") || item.format.contains(".zip")
            val packType = when {
                item.category.contains("Shader") -> "SHADER"
                item.category.contains("Behavior") -> "BEHAVIOR"
                isJava -> "JAVA_MOD"
                else -> "RESOURCE"
            }
            val health = if (isJava) "BROKEN" else "HEALTHY"
            val note = if (isJava) {
                "Source is ${item.format} (${item.platform.label}). Run Java→Bedrock Converter before launching."
            } else {
                "Imported from ${item.platform.label} for Bedrock ${item.sourceVersion}."
            }
            repository.insertPack(
                InstalledPackEntity(
                    name = item.name,
                    packType = packType,
                    format = item.format,
                    version = "1.0.0",
                    targetMcVersion = item.sourceVersion,
                    uuid = UUID.randomUUID().toString(),
                    sizeMb = 3.5,
                    isEnabled = !isJava,
                    priorityOrder = _uiState.value.installedPacks.size,
                    healthStatus = health,
                    healthNote = note
                )
            )
            showToast(
                if (isJava) "Added '${item.name}'—needs Java→Bedrock conversion!"
                else "Installed '${item.name}' to Pack Manager."
            )
        }
    }

    fun loadExternalArchiveIntoConverter(fileName: String) {
        val ext = when {
            fileName.endsWith(".jar", ignoreCase = true) -> "Java Fabric .jar"
            fileName.endsWith(".mcaddon", ignoreCase = true) -> "Bedrock .mcaddon"
            fileName.endsWith(".mcpack", ignoreCase = true) -> "Bedrock .mcpack"
            else -> "Java Resource .zip"
        }
        _uiState.update {
            it.copy(
                modsSubTab = ModsSubTab.CONVERTER,
                converterSourceName = fileName,
                converterSourceFormat = ext,
                converterSourceVersion = if (ext.startsWith("Java")) "1.21.30" else "1.19.83",
                conversionReport = null,
                statusToast = "Loaded '$fileName' into Universal Converter."
            )
        }
    }

    fun setConverterConfig(
        sourceName: String? = null,
        sourceVersion: String? = null,
        sourceFormat: String? = null,
        targetVersion: String? = null,
        targetFormat: String? = null
    ) {
        _uiState.update {
            it.copy(
                converterSourceName = sourceName ?: it.converterSourceName,
                converterSourceVersion = sourceVersion ?: it.converterSourceVersion,
                converterSourceFormat = sourceFormat ?: it.converterSourceFormat,
                converterTargetVersion = targetVersion ?: it.converterTargetVersion,
                converterTargetFormat = targetFormat ?: it.converterTargetFormat
            )
        }
    }

    fun runModConversion(autoInstall: Boolean = true) {
        if (_uiState.value.isConverting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isConverting = true) }
            delay(650L)
            val s = _uiState.value
            val (report, pack) = ModConverterEngine.convert(
                sourceName = s.converterSourceName,
                sourceVersion = s.converterSourceVersion,
                sourceFormat = s.converterSourceFormat,
                targetVersion = s.converterTargetVersion,
                targetFormat = s.converterTargetFormat
            )
            if (autoInstall) {
                repository.insertPack(pack.copy(priorityOrder = s.installedPacks.size))
            }
            _uiState.update {
                it.copy(
                    isConverting = false,
                    conversionReport = report,
                    statusToast = "Converted '${pack.name}' (${report.compatibilityScore}% compat)."
                )
            }
        }
    }

    fun togglePackEnabled(pack: InstalledPackEntity) {
        viewModelScope.launch {
            repository.updatePack(pack.copy(isEnabled = !pack.isEnabled))
        }
    }

    fun movePackOrder(pack: InstalledPackEntity, moveUp: Boolean) {
        val list = _uiState.value.installedPacks.toMutableList()
        val index = list.indexOfFirst { it.id == pack.id }
        if (index == -1) return
        val swapIndex = if (moveUp) index - 1 else index + 1
        if (swapIndex !in list.indices) return
        val item = list.removeAt(index)
        list.add(swapIndex, item)
        val reindexed = list.mapIndexed { idx, p -> p.copy(priorityOrder = idx) }
        viewModelScope.launch { repository.updatePacks(reindexed) }
    }

    fun autoRepairPack(pack: InstalledPackEntity) {
        viewModelScope.launch {
            val target = _uiState.value.config.pvpVisuals.targetMcVersion
            repository.updatePack(
                pack.copy(
                    format = if (pack.format.contains("jar")) ".mcaddon" else if (pack.format.contains("zip")) ".mcpack" else pack.format,
                    packType = if (pack.packType == "ARCHIVE" || pack.packType == "JAVA_MOD") "RESOURCE" else pack.packType,
                    targetMcVersion = target,
                    isEnabled = true,
                    healthStatus = "HEALTHY",
                    healthNote = "Auto-converted & manifest repaired for Bedrock $target."
                )
            )
            showToast("Repaired '${pack.name}' for $target.")
        }
    }

    fun deletePack(pack: InstalledPackEntity) {
        viewModelScope.launch {
            repository.deletePack(pack.id)
            showToast("Deleted '${pack.name}'.")
        }
    }

    fun runPackHealthCheck() {
        val summary = ModConverterEngine.analyzeHealth(
            _uiState.value.installedPacks,
            _uiState.value.config.pvpVisuals.targetMcVersion
        )
        _uiState.update {
            it.copy(
                packHealthSummary = summary,
                statusToast = summary.roastVerdict
            )
        }
    }

    // --- Blockbench 3D Modeling Workspace ---

    fun selectBlockbenchTemplate(templateId: String) {
        val tpl = VelocityCatalogData.blockbenchTemplates.firstOrNull { it.id == templateId } ?: return
        _uiState.update {
            it.copy(
                blockbench = it.blockbench.copy(
                    activeTemplateId = tpl.id,
                    modelIdentifier = tpl.identifier,
                    cubes = tpl.cubes,
                    selectedCubeId = tpl.cubes.firstOrNull()?.id,
                    lastExportedGeoJson = null
                ),
                statusToast = "Loaded Blockbench model '${tpl.name}'."
            )
        }
    }

    fun rotateBlockbenchViewport(deltaYaw: Float, deltaPitch: Float) {
        _uiState.update {
            val bb = it.blockbench
            it.copy(
                blockbench = bb.copy(
                    orbitYawDeg = (bb.orbitYawDeg + deltaYaw) % 360f,
                    orbitPitchDeg = (bb.orbitPitchDeg + deltaPitch).coerceIn(-75f, 75f)
                )
            )
        }
    }

    fun setBlockbenchZoom(zoom: Float) {
        _uiState.update {
            it.copy(blockbench = it.blockbench.copy(viewportZoom = zoom.coerceIn(0.6f, 1.8f)))
        }
    }

    fun toggleBlockbenchWireframe() {
        _uiState.update {
            it.copy(blockbench = it.blockbench.copy(showWireframe = !it.blockbench.showWireframe))
        }
    }

    fun toggleBlockbenchGrid() {
        _uiState.update {
            it.copy(blockbench = it.blockbench.copy(showGrid = !it.blockbench.showGrid))
        }
    }

    fun selectBlockbenchCube(cubeId: String) {
        _uiState.update {
            it.copy(blockbench = it.blockbench.copy(selectedCubeId = cubeId))
        }
    }

    fun addBlockbenchCube() {
        _uiState.update { state ->
            val count = state.blockbench.cubes.size + 1
            val newCube = BlockbenchCube(
                id = "cube_${UUID.randomUUID().toString().take(6)}",
                name = "voxel_$count",
                originX = -2f,
                originY = (count % 4) * 2f,
                originZ = -2f,
                sizeX = 4f,
                sizeY = 4f,
                sizeZ = 4f,
                colorHex = 0xFFFF6B1A
            )
            state.copy(
                blockbench = state.blockbench.copy(
                    cubes = state.blockbench.cubes + newCube,
                    selectedCubeId = newCube.id
                ),
                statusToast = "Added cube '${newCube.name}' to geometry."
            )
        }
    }

    fun duplicateSelectedCube() {
        _uiState.update { state ->
            val sel = state.blockbench.cubes.firstOrNull { it.id == state.blockbench.selectedCubeId }
                ?: return@update state
            val dup = sel.copy(
                id = "cube_${UUID.randomUUID().toString().take(6)}",
                name = "${sel.name}_copy",
                originX = sel.originX + 1.5f,
                originY = sel.originY + 1.5f
            )
            state.copy(
                blockbench = state.blockbench.copy(
                    cubes = state.blockbench.cubes + dup,
                    selectedCubeId = dup.id
                )
            )
        }
    }

    fun deleteSelectedCube() {
        _uiState.update { state ->
            val selId = state.blockbench.selectedCubeId ?: return@update state
            if (state.blockbench.cubes.size <= 1) {
                return@update state.copy(statusToast = "Keep at least one cube in the Blockbench scene.")
            }
            val nextList = state.blockbench.cubes.filterNot { it.id == selId }
            state.copy(
                blockbench = state.blockbench.copy(
                    cubes = nextList,
                    selectedCubeId = nextList.firstOrNull()?.id
                )
            )
        }
    }

    fun updateSelectedCube(transform: (BlockbenchCube) -> BlockbenchCube) {
        _uiState.update { state ->
            val selId = state.blockbench.selectedCubeId ?: return@update state
            val updated = state.blockbench.cubes.map { c ->
                if (c.id == selId) transform(c) else c
            }
            state.copy(blockbench = state.blockbench.copy(cubes = updated))
        }
    }

    fun exportBlockbenchGeoJson(): String {
        val bb = _uiState.value.blockbench
        val cubesArr = JSONArray().apply {
            bb.cubes.filter { it.visible }.forEach { put(it.toGeoJsonObject()) }
        }
        val bonesArr = JSONArray().apply {
            put(JSONObject().apply {
                put("name", "root")
                put("pivot", JSONArray(listOf(0, 0, 0)))
                put("cubes", cubesArr)
            })
        }
        val geo = JSONObject().apply {
            put("format_version", "1.16.0")
            put("minecraft:geometry", JSONArray().apply {
                put(JSONObject().apply {
                    put("description", JSONObject().apply {
                        put("identifier", bb.modelIdentifier)
                        put("texture_width", 64)
                        put("texture_height", 64)
                    })
                    put("bones", bonesArr)
                })
            })
        }.toString(2)
        _uiState.update {
            it.copy(
                blockbench = it.blockbench.copy(lastExportedGeoJson = geo),
                statusToast = "Generated Bedrock .geo.json (${bb.cubes.size} cubes)."
            )
        }
        return geo
    }

    // --- Real-Time Shader Manager & Replay System ---

    fun setUtilitiesSubTab(tab: UtilitiesSubTab) {
        _uiState.update { it.copy(utilitiesSubTab = tab) }
    }

    fun selectShaderPreset(preset: ShaderPresetItem) {
        updateConfig { cfg ->
            cfg.copy(
                shaders = cfg.shaders.copy(
                    shadersEnabled = true,
                    activeShaderId = preset.id,
                    bloomIntensity = preset.defaultBloom,
                    shadowSharpness = preset.defaultShadow,
                    volumetricFog = preset.defaultFog
                )
            )
        }
        showToast("Activated shader '${preset.name}' (${preset.fpsImpact}).")
    }

    fun toggleReplayAutoRecord(enabled: Boolean) {
        _uiState.update {
            it.copy(replayState = it.replayState.copy(autoRecordEnabled = enabled))
        }
    }

    fun selectReplayClip(clipId: String) {
        _uiState.update {
            it.copy(
                replayState = it.replayState.copy(
                    activeClipId = clipId,
                    playbackFraction = 0f,
                    isPlaying = true
                )
            )
        }
    }

    fun toggleReplayPlayPause() {
        _uiState.update {
            it.copy(replayState = it.replayState.copy(isPlaying = !it.replayState.isPlaying))
        }
    }

    fun scrubReplay(fraction: Float) {
        _uiState.update {
            it.copy(replayState = it.replayState.copy(playbackFraction = fraction.coerceIn(0f, 1f)))
        }
    }

    fun setReplaySpeed(speed: Float) {
        _uiState.update {
            it.copy(replayState = it.replayState.copy(playbackSpeed = speed))
        }
    }

    fun setReplayCameraMode(mode: ReplayCameraMode) {
        _uiState.update {
            it.copy(replayState = it.replayState.copy(cameraMode = mode))
        }
    }

    fun captureInstantReplayClip() {
        _uiState.update { state ->
            val time = SimpleDateFormat("HH:mm", Locale.US).format(Date())
            val newClip = ReplayClip(
                id = "rep_${UUID.randomUUID().toString().take(6)}",
                title = "Live Highlight (${state.telemetry.cps.coerceAtLeast(11)} CPS)",
                mode = "Velocity Sandbox",
                mapName = "X:${state.telemetry.coordX} Z:${state.telemetry.coordZ}",
                durationSec = 95,
                kills = 2,
                peakCps = state.telemetry.cps.coerceAtLeast(12),
                sizeMb = 8.9,
                createdAt = "Today $time",
                keyframes = listOf(
                    ReplayKeyframe(0.22f, "Engage", 0xFFFF6B1A),
                    ReplayKeyframe(0.65f, "Clutch", 0xFF22D3EE),
                    ReplayKeyframe(0.88f, "Finish", 0xFF10E88A)
                )
            )
            state.copy(
                replayClips = listOf(newClip) + state.replayClips,
                replayState = state.replayState.copy(activeClipId = newClip.id, playbackFraction = 0.22f, isPlaying = false),
                statusToast = "Saved instant replay clip '${newClip.title}'."
            )
        }
    }

    // --- Servers & SMP Control Panel ---

    fun setServerSubTab(tab: ServerSubTab) {
        _uiState.update { it.copy(serverSubTab = tab) }
    }

    fun addOrUpdateSavedServer(name: String, ip: String, port: Int, motd: String) {
        if (name.isBlank() || ip.isBlank()) {
            showToast("Enter a server name and IP.")
            return
        }
        viewModelScope.launch {
            repository.saveServer(
                SavedServerEntity(
                    name = name.trim(),
                    ip = ip.trim(),
                    port = port.coerceIn(1, 65535),
                    pingMs = Random.nextInt(18, 65),
                    playersOnline = Random.nextInt(12, 320),
                    maxPlayers = 500,
                    motd = motd.ifBlank { "Custom Quick-Join Node" },
                    isFavorite = false
                )
            )
            showToast("Saved '$name' to Quick List.")
        }
    }

    fun toggleServerFavorite(server: SavedServerEntity) {
        viewModelScope.launch {
            repository.saveServer(server.copy(isFavorite = !server.isFavorite))
        }
    }

    fun deleteSavedServer(server: SavedServerEntity) {
        viewModelScope.launch {
            repository.deleteServer(server.id)
            showToast("Removed '${server.name}' from Quick List.")
        }
    }

    fun selectSmpServer(id: Int) {
        _uiState.update { it.copy(selectedSmpId = id) }
    }

    fun createSmpServer(name: String, version: String, maxPlayers: Int, motd: String) {
        if (name.isBlank()) {
            showToast("Give your SMP a name first.")
            return
        }
        viewModelScope.launch {
            val port = Random.nextInt(19140, 19200)
            val slug = name.lowercase().replace(Regex("[^a-z0-9]"), "").take(10).ifEmpty { "custom" }
            val logs = JSONArray().apply {
                put("[INIT] Provisioned VelocityBDS container ($version) on port $port")
                put("[INIT] Ready to boot.")
            }.toString()
            val id = repository.saveSmpServer(
                SmpServerEntity(
                    name = name.trim(),
                    ip = "$slug.velocity.gg",
                    port = port,
                    version = version,
                    status = "OFFLINE",
                    maxPlayers = maxPlayers.coerceIn(2, 100),
                    onlinePlayers = 0,
                    tps = 0.0,
                    ramUsedMb = 0,
                    ramMaxMb = 4096,
                    whitelistEnabled = true,
                    whitelistedPlayersCsv = "KairoSweats",
                    operatorsCsv = "KairoSweats",
                    activePluginsCsv = "ProximityVoice,AntiCheatX",
                    backupsJson = "[]",
                    consoleLogsJson = logs,
                    motd = motd.ifBlank { "Fresh Velocity SMP" }
                )
            )
            _uiState.update { it.copy(selectedSmpId = id, statusToast = "Provisioned SMP '$name'.") }
        }
    }

    fun controlSmpPower(server: SmpServerEntity, action: String) {
        viewModelScope.launch {
            val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
            when (action) {
                "START" -> {
                    val starting = appendSmpLog(server, "[$time INFO] Booting BDS v${server.version} on ${server.ip}:${server.port}...")
                        .copy(status = "STARTING")
                    repository.saveSmpServer(starting)
                    delay(850L)
                    val online = appendSmpLog(starting, "[$time INFO] World loaded. Tick loop locked at 20.0 TPS.")
                        .copy(
                            status = "ONLINE",
                            tps = 20.0,
                            onlinePlayers = 1,
                            ramUsedMb = 1640
                        )
                    repository.saveSmpServer(online)
                    showToast("${server.name} is ONLINE. 20.0 TPS locked.")
                }
                "STOP" -> {
                    val stopped = appendSmpLog(server, "[$time WARN] Graceful shutdown triggered. Saving chunks...")
                        .copy(
                            status = "OFFLINE",
                            tps = 0.0,
                            onlinePlayers = 0,
                            ramUsedMb = 0
                        )
                    repository.saveSmpServer(stopped)
                    showToast("${server.name} shut down cleanly.")
                }
                "RESTART" -> {
                    val restarting = appendSmpLog(server, "[$time WARN] Restarting SMP instance...")
                        .copy(status = "RESTARTING", tps = 0.0)
                    repository.saveSmpServer(restarting)
                    delay(950L)
                    val online = appendSmpLog(restarting, "[$time INFO] Restart complete.")
                        .copy(
                            status = "ONLINE",
                            tps = 20.0,
                            onlinePlayers = server.onlinePlayers.coerceAtLeast(1),
                            ramUsedMb = 1790
                        )
                    repository.saveSmpServer(online)
                    showToast("${server.name} restarted.")
                }
            }
        }
    }

    fun sendSmpConsoleCommand(server: SmpServerEntity, rawCmd: String) {
        val cmd = rawCmd.trim()
        if (cmd.isEmpty()) return
        viewModelScope.launch {
            val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
            var updated = appendSmpLog(server, "> $cmd")
            val lower = cmd.lowercase()
            val response = when {
                lower.startsWith("/tps") -> "[$time PERF] Current TPS: ${updated.tps} | RAM: ${updated.ramUsedMb}/${updated.ramMaxMb} MB"
                lower.startsWith("/op ") -> {
                    val player = cmd.substringAfter(" ").trim()
                    val ops = parseCsv(updated.operatorsCsv).toMutableSet().apply { if (player.isNotEmpty()) add(player) }
                    updated = updated.copy(operatorsCsv = ops.joinToString(","))
                    "[$time AUTH] Granted OP permissions to '$player'."
                }
                lower.startsWith("/whitelist add ") -> {
                    val player = cmd.substringAfter("add ").trim()
                    val wl = parseCsv(updated.whitelistedPlayersCsv).toMutableSet().apply { if (player.isNotEmpty()) add(player) }
                    updated = updated.copy(whitelistedPlayersCsv = wl.joinToString(","))
                    "[$time WL] Added '$player' to whitelist."
                }
                lower.startsWith("/backup") -> {
                    createSmpBackup(updated, "Console Snapshot")
                    return@launch
                }
                lower.startsWith("/say ") -> "[$time SERVER] ${cmd.substringAfter(" ")}"
                lower.startsWith("/help") -> "[$time HELP] Commands: /tps, /op <name>, /whitelist add <name>, /say <msg>, /backup"
                else -> "[$time EXEC] Executed '$cmd' on ${updated.name}."
            }
            updated = appendSmpLog(updated, response)
            repository.saveSmpServer(updated)
        }
    }

    fun updateSmpMaxPlayers(server: SmpServerEntity, maxPlayers: Int) {
        viewModelScope.launch {
            repository.saveSmpServer(server.copy(maxPlayers = maxPlayers.coerceIn(2, 100)))
        }
    }

    fun toggleSmpWhitelist(server: SmpServerEntity) {
        viewModelScope.launch {
            val next = !server.whitelistEnabled
            val updated = appendSmpLog(server, "[WL] Whitelist ${if (next) "ENABLED" else "DISABLED"}")
                .copy(whitelistEnabled = next)
            repository.saveSmpServer(updated)
        }
    }

    fun addSmpWhitelistPlayer(server: SmpServerEntity, gamertag: String) {
        val clean = gamertag.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val list = parseCsv(server.whitelistedPlayersCsv).toMutableSet().apply { add(clean) }
            val updated = appendSmpLog(server, "[WL] Whitelisted '$clean'")
                .copy(whitelistedPlayersCsv = list.joinToString(","))
            repository.saveSmpServer(updated)
        }
    }

    fun removeSmpWhitelistPlayer(server: SmpServerEntity, gamertag: String) {
        viewModelScope.launch {
            val list = parseCsv(server.whitelistedPlayersCsv).filterNot { it == gamertag }
            repository.saveSmpServer(server.copy(whitelistedPlayersCsv = list.joinToString(",")))
        }
    }

    fun toggleSmpOperator(server: SmpServerEntity, gamertag: String, add: Boolean) {
        val clean = gamertag.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val list = parseCsv(server.operatorsCsv).toMutableSet()
            if (add) list.add(clean) else list.remove(clean)
            val updated = appendSmpLog(server, "[OP] ${if (add) "Promoted" else "Demoted"} '$clean'")
                .copy(operatorsCsv = list.joinToString(","))
            repository.saveSmpServer(updated)
        }
    }

    fun toggleSmpPlugin(server: SmpServerEntity, pluginName: String) {
        viewModelScope.launch {
            val set = parseCsv(server.activePluginsCsv).toMutableSet()
            val added = if (set.contains(pluginName)) {
                set.remove(pluginName)
                false
            } else {
                set.add(pluginName)
                true
            }
            val updated = appendSmpLog(
                server,
                "[PLUGIN] ${if (added) "Mounted" else "Unmounted"} $pluginName"
            ).copy(activePluginsCsv = set.joinToString(","))
            repository.saveSmpServer(updated)
        }
    }

    fun createSmpBackup(server: SmpServerEntity, label: String = "Manual Snapshot") {
        viewModelScope.launch {
            val list = parseBackups(server.backupsJson).toMutableList()
            val time = SimpleDateFormat("HH:mm", Locale.US).format(Date())
            list.add(
                0,
                SmpBackupItem(
                    id = UUID.randomUUID().toString().take(8),
                    label = label.ifBlank { "Manual Snapshot" },
                    createdAt = "Today $time",
                    sizeMb = Random.nextInt(180, 490)
                )
            )
            val updated = appendSmpLog(server, "[BACKUP] Snapshot '$label' saved (${list.first().sizeMb} MB).")
                .copy(backupsJson = encodeBackups(list))
            repository.saveSmpServer(updated)
            showToast("World backup saved.")
        }
    }

    fun restoreSmpBackup(server: SmpServerEntity, backup: SmpBackupItem) {
        viewModelScope.launch {
            val updated = appendSmpLog(server, "[BACKUP] Restored world snapshot '${backup.label}' (${backup.createdAt}).")
            repository.saveSmpServer(updated)
            showToast("Restored '${backup.label}'.")
        }
    }

    fun deleteSmpBackup(server: SmpServerEntity, backupId: String) {
        viewModelScope.launch {
            val list = parseBackups(server.backupsJson).filterNot { it.id == backupId }
            repository.saveSmpServer(server.copy(backupsJson = encodeBackups(list)))
        }
    }

    // --- Skin & Cape Studio + Config/Idea Generator ---

    fun selectSkin(skinId: String) {
        _uiState.update { it.copy(selectedSkinId = skinId, customSkinUri = null) }
    }

    fun setCustomSkinUri(uri: String) {
        _uiState.update {
            it.copy(
                customSkinUri = uri,
                statusToast = "Custom skin texture loaded."
            )
        }
    }

    fun selectCape(capeId: String) {
        val cape = VelocityCatalogData.capeDesigns.firstOrNull { it.id == capeId }
        _uiState.update {
            it.copy(
                selectedCapeId = capeId,
                capeTintHex = cape?.accentColorHex ?: it.capeTintHex
            )
        }
    }

    fun setCapeTint(colorHex: Long) {
        _uiState.update { it.copy(capeTintHex = colorHex) }
    }

    fun toggleCapeFlutter() {
        _uiState.update { it.copy(capeFlutterEnabled = !it.capeFlutterEnabled) }
    }

    fun toggleCharacterBackView() {
        _uiState.update { it.copy(showCapeBackView = !it.showCapeBackView) }
    }

    fun saveSkinCapeSetup(name: String) {
        val clean = name.trim().ifEmpty { "Velocity Drip" }
        val s = _uiState.value
        viewModelScope.launch {
            repository.saveSkinCapeSetup(
                SkinCapeSetupEntity(
                    setupName = clean,
                    skinId = s.selectedSkinId,
                    customSkinUri = s.customSkinUri,
                    capeId = s.selectedCapeId,
                    capeTintHex = s.capeTintHex,
                    flutterEnabled = s.capeFlutterEnabled
                )
            )
            showToast("Saved Skin & Cape setup '$clean'.")
        }
    }

    fun loadSkinCapeSetup(setup: SkinCapeSetupEntity) {
        _uiState.update {
            it.copy(
                selectedSkinId = setup.skinId,
                customSkinUri = setup.customSkinUri,
                selectedCapeId = setup.capeId,
                capeTintHex = setup.capeTintHex,
                capeFlutterEnabled = setup.flutterEnabled,
                statusToast = "Equipped '${setup.setupName}'."
            )
        }
    }

    fun deleteSkinCapeSetup(setup: SkinCapeSetupEntity) {
        viewModelScope.launch {
            repository.deleteSkinCapeSetup(setup.id)
        }
    }

    fun exportSkinCapeJson(): String {
        val s = _uiState.value
        return JSONObject().apply {
            put("client", "Velocity Client")
            put("skinId", s.selectedSkinId)
            put("customSkinUri", s.customSkinUri ?: JSONObject.NULL)
            put("capeId", s.selectedCapeId)
            put("capeTintHex", "0x" + s.capeTintHex.toString(16).uppercase())
            put("flutterEnabled", s.capeFlutterEnabled)
        }.toString(2)
    }

    fun setIdeaPromptInput(text: String) {
        _uiState.update { it.copy(ideaPromptInput = text) }
    }

    fun generateModuleAndAddonIdea() {
        val prompt = _uiState.value.ideaPromptInput.trim().ifEmpty {
            "Bedwars speedbridge HUD with orange crosshair and custom add-on"
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingIdea = true) }
            delay(450L)
            val result = aiRepository.generateSetupAndIdea(prompt, _uiState.value.config)
            _uiState.update {
                it.copy(
                    isGeneratingIdea = false,
                    generatedIdea = result
                )
            }
        }
    }

    fun applyGeneratedConfig() {
        val idea = _uiState.value.generatedIdea ?: return
        _uiState.update {
            it.copy(
                config = idea.recommendedConfig,
                statusToast = "Applied setup '${idea.title}'!"
            )
        }
    }

    // --- Helpers ---

    private fun appendSmpLog(server: SmpServerEntity, line: String): SmpServerEntity {
        val arr = runCatching { JSONArray(server.consoleLogsJson) }.getOrDefault(JSONArray())
        arr.put(line)
        val trimmed = JSONArray()
        val start = (arr.length() - 35).coerceAtLeast(0)
        for (i in start until arr.length()) trimmed.put(arr.getString(i))
        return server.copy(consoleLogsJson = trimmed.toString())
    }

    fun parseLogs(json: String): List<String> = runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).map { arr.getString(it) }
    }.getOrDefault(emptyList())

    fun parseCsv(csv: String): List<String> = csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun parseBackups(json: String): List<SmpBackupItem> = runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).map { idx ->
            val o = arr.getJSONObject(idx)
            SmpBackupItem(
                id = o.optString("id"),
                label = o.optString("label"),
                createdAt = o.optString("createdAt"),
                sizeMb = o.optInt("sizeMb", 200)
            )
        }
    }.getOrDefault(emptyList())

    private fun encodeBackups(list: List<SmpBackupItem>): String {
        val arr = JSONArray()
        list.forEach { b ->
            arr.put(JSONObject().apply {
                put("id", b.id)
                put("label", b.label)
                put("createdAt", b.createdAt)
                put("sizeMb", b.sizeMb)
            })
        }
        return arr.toString()
    }

    override fun onCleared() {
        super.onCleared()
        micJob?.cancel()
        searchJob?.cancel()
    }
}
