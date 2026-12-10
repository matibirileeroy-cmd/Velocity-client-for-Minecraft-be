package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CapeDesign
import com.example.data.ReplayCameraMode
import com.example.data.ShaderManagerSettings
import com.example.data.SkinArchetype
import com.example.data.VelocityCatalogData
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.StatusPill
import com.example.ui.components.VelocityPanelCard
import com.example.ui.components.VelocityRoastBanner
import com.example.ui.theme.LocalVelocityColors
import com.example.viewmodel.UtilitiesSubTab
import com.example.viewmodel.VelocityUiState
import com.example.viewmodel.VelocityViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ShadersReplayStudioScreen(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier
) {
    val vc = LocalVelocityColors.current
    val context = LocalContext.current
    var showSaveSkinDialog by remember { mutableStateOf(false) }
    var setupNameInput by remember { mutableStateOf("") }

    val skinPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.setCustomSkinUri(uri.toString())
        }
    }

    val exportSkinLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.exportSkinCapeJson().toByteArray())
                }
            }.onSuccess {
                viewModel.showToast("Exported Skin & Cape setup JSON.")
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = vc.panelSurface, modifier = Modifier.fillMaxWidth()) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                UtilitiesSubTab.entries.forEachIndexed { idx, tab ->
                    SegmentedButton(
                        selected = state.utilitiesSubTab == tab,
                        onClick = { viewModel.setUtilitiesSubTab(tab) },
                        shape = SegmentedButtonDefaults.itemShape(idx, UtilitiesSubTab.entries.size),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("utilities_subtab_${tab.name.lowercase()}")
                    ) {
                        Text(tab.label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        when (state.utilitiesSubTab) {
            UtilitiesSubTab.SHADERS -> RealTimeShaderManagerTab(state = state, viewModel = viewModel)
            UtilitiesSubTab.REPLAY -> ReplaySystemTab(state = state, viewModel = viewModel)
            UtilitiesSubTab.SKIN_STUDIO -> SkinAndAddonStudioTab(
                state = state,
                viewModel = viewModel,
                isWideScreen = isWideScreen,
                onPickSkin = {
                    skinPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onOpenSave = { showSaveSkinDialog = true },
                onExport = { exportSkinLauncher.launch("velocity_skin_cape.json") }
            )
        }
    }

    if (showSaveSkinDialog) {
        AlertDialog(
            onDismissRequest = { showSaveSkinDialog = false },
            containerColor = vc.cardElevated,
            title = { Text("Save Skin & Cape Setup") },
            text = {
                OutlinedTextField(
                    value = setupNameInput,
                    onValueChange = { setupNameInput = it },
                    label = { Text("Setup Name") },
                    placeholder = { Text("e.g. Ranked Ember Drip") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveSkinCapeSetup(setupNameInput)
                    setupNameInput = ""
                    showSaveSkinDialog = false
                }) {
                    Text("Save Setup")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveSkinDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun RealTimeShaderManagerTab(
    state: VelocityUiState,
    viewModel: VelocityViewModel
) {
    val vc = LocalVelocityColors.current
    val sh = state.config.shaders
    val activePreset = VelocityCatalogData.shaderPresets.firstOrNull { it.id == sh.activeShaderId }
        ?: VelocityCatalogData.shaderPresets.first()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VelocityPanelCard(accentColor = if (sh.shadersEnabled) Color(activePreset.accentHex) else null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.WbSunny, contentDescription = null, tint = vc.accentOrange)
                        Column {
                            Text("REAL-TIME SHADER MANAGER", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${activePreset.name} • ${activePreset.pipeline}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(activePreset.accentHex)
                            )
                        }
                    }
                    Switch(
                        checked = sh.shadersEnabled,
                        onCheckedChange = { c -> viewModel.updateConfig { it.copy(shaders = it.shaders.copy(shadersEnabled = c)) } },
                        colors = SwitchDefaults.colors(checkedTrackColor = vc.accentOrange),
                        modifier = Modifier.testTag("shader_master_switch")
                    )
                }

                Spacer(Modifier.height(10.dp))
                ShaderLivePreviewCanvas(settings = sh, accentHex = activePreset.accentHex)
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusPill("EST. ${state.telemetry.fps} FPS", vc.neonEmerald)
                    StatusPill(activePreset.fpsImpact, Color(activePreset.accentHex))
                    StatusPill(sh.toneMapping, vc.textMuted)
                }
            }
        }

        item {
            VelocityPanelCard {
                Text("SHADER PACKS", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VelocityCatalogData.shaderPresets.forEach { preset ->
                        val selected = sh.activeShaderId == preset.id
                        val accent = Color(preset.accentHex)
                        Surface(
                            color = if (selected) accent.copy(alpha = 0.14f) else vc.panelSurface,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, if (selected) accent else vc.borderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectShaderPreset(preset) }
                                .testTag("shader_preset_${preset.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(preset.name, style = MaterialTheme.typography.titleSmall, color = if (selected) accent else vc.textPrimary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(preset.tier, accent)
                                        StatusPill(preset.fpsImpact, vc.neonEmerald)
                                    }
                                }
                                Text(preset.description, style = MaterialTheme.typography.bodySmall, color = vc.textMuted)
                            }
                        }
                    }
                }

                if (sh.shadersEnabled) {
                    Spacer(Modifier.height(12.dp))
                    Text("REAL-TIME UNIFORM TUNING", style = MaterialTheme.typography.titleSmall, color = vc.accentOrange)
                    Spacer(Modifier.height(6.dp))

                    Text("Ember Bloom: ${(sh.bloomIntensity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = sh.bloomIntensity,
                        onValueChange = { v -> viewModel.updateConfig { it.copy(shaders = it.shaders.copy(bloomIntensity = v)) } },
                        colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
                    )
                    Text("Shadow Sharpness: ${(sh.shadowSharpness * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = sh.shadowSharpness,
                        onValueChange = { v -> viewModel.updateConfig { it.copy(shaders = it.shaders.copy(shadowSharpness = v)) } }
                    )
                    Text("Volumetric Fog Density: ${(sh.volumetricFog * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = sh.volumetricFog,
                        onValueChange = { v -> viewModel.updateConfig { it.copy(shaders = it.shaders.copy(volumetricFog = v)) } }
                    )
                    Text("Sun Angle: ${sh.sunAngleDeg.roundToInt()}°", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = sh.sunAngleDeg,
                        onValueChange = { v -> viewModel.updateConfig { it.copy(shaders = it.shaders.copy(sunAngleDeg = v)) } },
                        valueRange = 5f..175f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Water Specular Reflections", style = MaterialTheme.typography.titleSmall)
                        Switch(
                            checked = sh.waterReflections,
                            onCheckedChange = { c -> viewModel.updateConfig { it.copy(shaders = it.shaders.copy(waterReflections = c)) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShaderLivePreviewCanvas(
    settings: ShaderManagerSettings,
    accentHex: Long
) {
    val vc = LocalVelocityColors.current
    val accent = Color(accentHex)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(155.dp)
            .clip(MaterialTheme.shapes.small)
            .border(1.dp, vc.borderSubtle, MaterialTheme.shapes.small)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val skyTop = if (settings.shadersEnabled) Color(0xFF151A24) else Color(0xFF0E1117)
            val skyHorizon = if (settings.shadersEnabled) accent.copy(alpha = 0.25f + settings.volumetricFog * 0.35f) else Color(0xFF181C24)
            drawRect(Brush.verticalGradient(listOf(skyTop, skyHorizon)))

            // Sun position
            val sunRad = (settings.sunAngleDeg * PI / 180.0).toFloat()
            val sunX = size.width * (0.15f + 0.7f * (1f - (sunRad / PI.toFloat())))
            val sunY = size.height * (0.55f - 0.38f * sin(sunRad))
            if (settings.shadersEnabled) {
                drawCircle(
                    color = accent.copy(alpha = 0.28f * settings.bloomIntensity),
                    radius = 48f * (0.6f + settings.bloomIntensity),
                    center = Offset(sunX, sunY)
                )
            }
            drawCircle(color = Color(0xFFFFD180), radius = 14f, center = Offset(sunX, sunY))

            // Ground & water reflection plane
            val horizonY = size.height * 0.62f
            drawRect(
                color = Color(0xFF1B2029),
                topLeft = Offset(0f, horizonY),
                size = Size(size.width, size.height - horizonY)
            )
            if (settings.shadersEnabled && settings.waterReflections) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.24f), Color(0xFF0E131B)),
                        startY = horizonY,
                        endY = size.height
                    ),
                    topLeft = Offset(0f, horizonY + 14f),
                    size = Size(size.width, size.height - horizonY - 14f)
                )
            }

            // Voxel Pillar + Dynamic Shadow
            val px = size.width * 0.45f
            val py = horizonY - 42f
            if (settings.shadersEnabled && settings.shadowSharpness > 0.1f) {
                val shadowDx = (px - sunX) * 0.35f
                drawPath(
                    path = Path().apply {
                        moveTo(px, horizonY)
                        lineTo(px + 34f, horizonY)
                        lineTo(px + 34f + shadowDx, horizonY + 26f)
                        lineTo(px + shadowDx, horizonY + 26f)
                        close()
                    },
                    color = Color.Black.copy(alpha = 0.35f + settings.shadowSharpness * 0.35f)
                )
            }
            drawRect(Color(0xFF2B313E), Offset(px, py), Size(34f, 42f))
            drawRect(accent.copy(alpha = if (settings.shadersEnabled) 0.7f else 0.2f), Offset(px, py), Size(34f, 42f), style = Stroke(2f))
        }
    }
}

@Composable
private fun ReplaySystemTab(
    state: VelocityUiState,
    viewModel: VelocityViewModel
) {
    val context = LocalContext.current
    val vc = LocalVelocityColors.current
    val rs = state.replayState
    val activeClip = state.replayClips.firstOrNull { it.id == rs.activeClipId } ?: state.replayClips.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VelocityPanelCard(accentColor = vc.accentOrange) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Videocam, contentDescription = null, tint = vc.accentOrange)
                        Column {
                            Text("REPLAY SYSTEM THEATER", style = MaterialTheme.typography.titleMedium)
                            Text("Packet-level match recorder & free-cam scrubber", style = MaterialTheme.typography.bodySmall, color = vc.textMuted)
                        }
                    }
                    Switch(
                        checked = rs.autoRecordEnabled,
                        onCheckedChange = viewModel::toggleReplayAutoRecord,
                        colors = SwitchDefaults.colors(checkedTrackColor = vc.roastCrimson),
                        modifier = Modifier.testTag("replay_autorecord_switch")
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            Icons.Filled.FiberManualRecord,
                            contentDescription = null,
                            tint = if (rs.autoRecordEnabled) vc.roastCrimson else vc.textDim,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            if (rs.autoRecordEnabled) "Auto-Recording Duels & SMP (${rs.bufferMinutes}m buffer)" else "Auto-Record Paused",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Button(
                        onClick = viewModel::captureInstantReplayClip,
                        colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("capture_instant_replay_button")
                    ) {
                        Text("Save Clip")
                    }
                }
            }
        }

        if (activeClip != null) {
            item {
                val currentSec = (activeClip.durationSec * rs.playbackFraction).roundToInt()
                VelocityPanelCard(accentColor = vc.neonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(activeClip.title, style = MaterialTheme.typography.titleMedium)
                            Text("${activeClip.mode} • ${activeClip.mapName} • Peak ${activeClip.peakCps} CPS", style = MaterialTheme.typography.labelSmall, color = vc.textMuted)
                        }
                        StatusPill(rs.cameraMode.label.uppercase(), vc.neonCyan)
                    }

                    Spacer(Modifier.height(10.dp))
                    // Simulated Replay Playback Viewport
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(vc.voidBg)
                            .border(1.dp, vc.borderSubtle, MaterialTheme.shapes.small)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val t = rs.playbackFraction
                            val p1x = size.width * (0.2f + 0.55f * t)
                            val p1y = size.height * (0.55f - 0.12f * sin(t * 10f))
                            val p2x = size.width * (0.78f - 0.35f * t)
                            val p2y = size.height * (0.48f + 0.10f * cos(t * 8f))

                            // Arena ring
                            drawCircle(vc.borderSubtle, radius = size.minDimension * 0.42f, center = Offset(size.width / 2f, size.height / 2f), style = Stroke(2f))
                            // Player 1 & Player 2 trajectory arcs
                            drawLine(vc.accentOrange.copy(alpha = 0.5f), Offset(size.width * 0.2f, size.height * 0.55f), Offset(p1x, p1y), strokeWidth = 3f)
                            drawCircle(vc.accentOrange, radius = 12f, center = Offset(p1x, p1y))
                            drawCircle(vc.neonCyan, radius = 12f, center = Offset(p2x, p2y))
                        }
                        Text(
                            text = "%d:%02d / %d:%02d • %.2fx".format(
                                currentSec / 60, currentSec % 60,
                                activeClip.durationSec / 60, activeClip.durationSec % 60,
                                rs.playbackSpeed
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = vc.textPrimary,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Slider(
                        value = rs.playbackFraction,
                        onValueChange = viewModel::scrubReplay,
                        colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
                    )

                    // Keyframe markers
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(activeClip.keyframes) { kf ->
                            FilterChip(
                                selected = kotlin.math.abs(rs.playbackFraction - kf.fraction) < 0.06f,
                                onClick = { viewModel.scrubReplay(kf.fraction) },
                                label = { Text(kf.label, color = Color(kf.colorHex)) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = viewModel::toggleReplayPlayPause,
                            colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("replay_play_pause_button")
                        ) {
                            Icon(if (rs.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (rs.isPlaying) "Pause" else "Play")
                        }
                        listOf(0.5f, 1.0f, 2.0f).forEach { spd ->
                            FilterChip(
                                selected = rs.playbackSpeed == spd,
                                onClick = { viewModel.setReplaySpeed(spd) },
                                label = { Text("${spd}x") },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReplayCameraMode.entries.forEach { cam ->
                            FilterChip(
                                selected = rs.cameraMode == cam,
                                onClick = { viewModel.setReplayCameraMode(cam) },
                                label = { Text(cam.label) },
                                leadingIcon = { Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("SAVED MATCH REPLAYS (${state.replayClips.size})", style = MaterialTheme.typography.titleSmall, color = vc.textMuted)
        }

        items(state.replayClips, key = { it.id }) { clip ->
            val selected = clip.id == rs.activeClipId
            VelocityPanelCard(accentColor = if (selected) vc.accentOrange else null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(clip.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${clip.createdAt} • ${clip.kills} Kills • ${clip.sizeMb} MB",
                            style = MaterialTheme.typography.labelSmall,
                            color = vc.textMuted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { viewModel.selectReplayClip(clip.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Load")
                        }
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Replay", "VelocityReplay://${clip.id}?mode=${clip.mode}&cps=${clip.peakCps}"))
                                viewModel.showToast("Copied replay metadata.")
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Share replay", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinAndAddonStudioTab(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    isWideScreen: Boolean,
    onPickSkin: () -> Unit,
    onOpenSave: () -> Unit,
    onExport: () -> Unit
) {
    val vc = LocalVelocityColors.current
    val context = LocalContext.current
    val selectedSkin = VelocityCatalogData.skinArchetypes.firstOrNull { it.id == state.selectedSkinId }
        ?: VelocityCatalogData.skinArchetypes.first()
    val selectedCape = VelocityCatalogData.capeDesigns.firstOrNull { it.id == state.selectedCapeId }
        ?: VelocityCatalogData.capeDesigns.first()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            VelocityPanelCard(accentColor = Color(state.capeTintHex)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("SKIN & CAPE STUDIO", style = MaterialTheme.typography.titleLarge)
                        Text(
                            if (state.customSkinUri != null) "Custom skin texture armed." else selectedSkin.roastLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = vc.textMuted
                        )
                    }
                    OutlinedButton(
                        onClick = viewModel::toggleCharacterBackView,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.FlipCameraAndroid, contentDescription = "Rotate character view", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (state.showCapeBackView) "Back" else "Front")
                    }
                }

                Spacer(Modifier.height(10.dp))
                CharacterCapePreviewStage(
                    skin = selectedSkin,
                    cape = selectedCape,
                    tintHex = state.capeTintHex,
                    flutterEnabled = state.capeFlutterEnabled,
                    showBack = state.showCapeBackView,
                    hasCustomSkin = state.customSkinUri != null
                )

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Skin Archetypes", style = MaterialTheme.typography.labelLarge)
                    OutlinedButton(onClick = onPickSkin, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = "Pick skin image", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Custom Skin")
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VelocityCatalogData.skinArchetypes) { arch ->
                        FilterChip(
                            selected = state.selectedSkinId == arch.id && state.customSkinUri == null,
                            onClick = { viewModel.selectSkin(arch.id) },
                            label = { Text(arch.name) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text("Cape Designs (${selectedCape.rarity})", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VelocityCatalogData.capeDesigns) { cape ->
                        FilterChip(
                            selected = state.selectedCapeId == cape.id,
                            onClick = { viewModel.selectCape(cape.id) },
                            label = { Text(cape.name) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text("Cape Aura Accent", style = MaterialTheme.typography.labelLarge)
                ColorSwatchRow(selectedHex = state.capeTintHex, onSelect = viewModel::setCapeTint)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dynamic Cape Physics Flutter", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = state.capeFlutterEnabled, onCheckedChange = { viewModel.toggleCapeFlutter() })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onOpenSave,
                        colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save Setup")
                    }
                    OutlinedButton(onClick = onExport, modifier = Modifier.weight(1f).height(48.dp)) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Export")
                    }
                }
            }
        }

        item {
            VelocityPanelCard(accentColor = vc.pulseViolet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = vc.pulseViolet)
                        Text("CONFIG & ADD-ON GENERATOR", style = MaterialTheme.typography.titleMedium)
                    }
                    StatusPill("SAMPLE MODE", vc.warningAmber)
                }
                Spacer(Modifier.height(8.dp))
                VelocityRoastBanner(
                    text = "Sample Mode: preset config & add-on generator running locally.",
                    isWarning = false
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.ideaPromptInput,
                    onValueChange = viewModel::setIdeaPromptInput,
                    label = { Text("Describe your playstyle or add-on idea") },
                    placeholder = { Text("e.g. Bedwars speedbridge HUD + scaffold add-on") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("ai_prompt_input")
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = viewModel::generateModuleAndAddonIdea,
                    enabled = !state.isGeneratingIdea,
                    colors = ButtonDefaults.buttonColors(containerColor = vc.pulseViolet, contentColor = vc.textPrimary),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("generate_idea_button")
                ) {
                    if (state.isGeneratingIdea) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = vc.textPrimary, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("GENERATING SAMPLE...")
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("GENERATE SETUP & ADD-ON IDEA")
                    }
                }
                state.generatedIdea?.let { idea ->
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = vc.panelSurface,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, vc.pulseViolet.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(idea.title, style = MaterialTheme.typography.titleSmall, color = vc.accentOrange)
                            Text(idea.promptSummary, style = MaterialTheme.typography.bodySmall)
                            Text(idea.addonConcept, style = MaterialTheme.typography.bodySmall, color = vc.neonEmerald)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = viewModel::applyGeneratedConfig,
                                    colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Apply Setup")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Add-on Prompt", idea.generatedPrompt))
                                        viewModel.showToast("Copied sample add-on prompt.")
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy prompt", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterCapePreviewStage(
    skin: SkinArchetype,
    cape: CapeDesign,
    tintHex: Long,
    flutterEnabled: Boolean,
    showBack: Boolean,
    hasCustomSkin: Boolean
) {
    val vc = LocalVelocityColors.current
    val infinite = rememberInfiniteTransition(label = "cape_flutter")
    val flutterAngle by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "flutter"
    )
    val effectiveTilt = if (flutterEnabled) flutterAngle else 0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(tintHex).copy(alpha = 0.24f), vc.voidBg)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (showBack && cape.drawableResId != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 104.dp, height = 148.dp)
                        .graphicsLayer { rotationX = effectiveTilt }
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    Image(
                        painter = painterResource(id = cape.drawableResId),
                        contentDescription = "${cape.name} cape texture",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusPill(cape.rarity, Color(tintHex))
                    Text(cape.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (hasCustomSkin) "Custom PNG Skin" else skin.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = vc.textMuted
                    )
                }
            }
        } else {
            Canvas(modifier = Modifier.size(150.dp)) {
                val cx = size.width / 2f
                val headSize = 40f
                val torsoW = 48f
                val torsoH = 60f
                val primary = Color(skin.primaryHex)
                val secondary = Color(skin.secondaryHex)
                val visor = Color(skin.visorHex)
                val capeColor = Color(tintHex)

                if (showBack) {
                    drawRect(
                        color = capeColor.copy(alpha = 0.85f),
                        topLeft = Offset(cx - 28f, 52f + effectiveTilt),
                        size = Size(56f, 84f)
                    )
                }
                drawRect(primary, Offset(cx - headSize / 2f, 10f), Size(headSize, headSize))
                if (!showBack) {
                    drawRect(visor, Offset(cx - 12f, 24f), Size(24f, 7f))
                }
                if (!showBack) {
                    drawRect(primary, Offset(cx - torsoW / 2f, 52f), Size(torsoW, torsoH))
                    drawRect(secondary, Offset(cx - 12f, 62f), Size(24f, 32f))
                }
                drawRect(secondary.copy(alpha = 0.85f), Offset(cx - torsoW / 2f - 16f, 52f), Size(14f, 56f))
                drawRect(secondary.copy(alpha = 0.85f), Offset(cx + torsoW / 2f + 2f, 52f), Size(14f, 56f))
                drawRect(primary, Offset(cx - 22f, 114f), Size(20f, 48f))
                drawRect(primary, Offset(cx + 2f, 114f), Size(20f, 48f))
            }
        }
    }
}
