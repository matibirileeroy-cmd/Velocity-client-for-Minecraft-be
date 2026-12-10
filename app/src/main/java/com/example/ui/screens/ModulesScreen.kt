package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CrosshairBehavior
import com.example.data.CrosshairOutline
import com.example.data.CrosshairShape
import com.example.data.VoiceMode
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.CrosshairGlyph
import com.example.ui.components.StatusPill
import com.example.ui.components.VelocityPanelCard
import com.example.ui.components.VelocityRoastBanner
import com.example.ui.theme.LocalVelocityColors
import com.example.viewmodel.ModuleCategory
import com.example.viewmodel.VelocityUiState
import com.example.viewmodel.VelocityViewModel
import kotlin.math.roundToInt

@Composable
fun ModulesScreen(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier
) {
    val vc = LocalVelocityColors.current
    val q = state.moduleSearchQuery.trim().lowercase()
    val cat = state.moduleCategory

    fun matches(moduleCat: ModuleCategory, keywords: String): Boolean {
        val catMatch = cat == ModuleCategory.ALL || cat == moduleCat
        val qMatch = q.isEmpty() || q in keywords.lowercase()
        return catMatch && qMatch
    }

    val showHudElements = matches(ModuleCategory.HUD_ELEMENTS, "keystrokes cps fps ping coordinates armor status potion effects hud")
    val showCrosshair = matches(ModuleCategory.COMBAT, "crosshair custom reticle shape dot circle chevron outline lock")
    val showCombat = matches(ModuleCategory.COMBAT, "reach hitboxes zoom fov motion blur hurt color damage flash cps")
    val show3dVisuals = matches(ModuleCategory.VISUALS_3D, "3d block overlay block outline chroma fullbright night vision")
    val showMovement = matches(ModuleCategory.MOVEMENT, "toggle sprint sneak bridger angle movement")
    val showVoice = matches(ModuleCategory.VOICE, "proximity voice chat mute deafen mic push to talk open mic overlay")
    val anyShown = showHudElements || showCrosshair || showCombat || show3dVisuals || showMovement || showVoice

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.toggleMicTest(granted)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(vc.panelSurface)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.moduleSearchQuery,
                onValueChange = viewModel::setModuleSearch,
                placeholder = { Text("Search modules (armor, potion, reach, blur, hurt, 3D...)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search modules") },
                trailingIcon = {
                    if (state.moduleSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setModuleSearch("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("module_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ModuleCategory.entries) { category ->
                    val selected = state.moduleCategory == category
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setModuleCategory(category) },
                        label = { Text(category.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = vc.accentOrange.copy(alpha = 0.22f),
                            selectedLabelColor = vc.accentOrange
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!anyShown) {
                item {
                    VelocityRoastBanner(
                        text = "No modules match '${state.moduleSearchQuery}'. Clear the filter to see all PvP modules.",
                        isWarning = true
                    )
                }
            }

            if (showHudElements) {
                item { HudElementsCard(state = state, viewModel = viewModel) }
            }

            if (showCrosshair) {
                item { CustomCrosshairCard(state = state, viewModel = viewModel) }
            }

            if (showCombat) {
                item { CombatUtilitiesCard(state = state, viewModel = viewModel) }
            }

            if (show3dVisuals) {
                item { ThreeDBlockVisualsCard(state = state, viewModel = viewModel) }
            }

            if (showMovement) {
                item { MovementUtilitiesCard(state = state, viewModel = viewModel) }
            }

            if (showVoice) {
                item {
                    ProximityVoiceCard(
                        state = state,
                        viewModel = viewModel,
                        onRequestOrToggleMic = {
                            if (state.hasMicPermission) {
                                viewModel.toggleMicTest(true)
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HudElementsCard(
    state: VelocityUiState,
    viewModel: VelocityViewModel
) {
    val vc = LocalVelocityColors.current
    val ks = state.config.keystrokes
    val pv = state.config.pvpVisuals

    VelocityPanelCard(accentColor = vc.accentOrange) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("HUD ELEMENTS SUITE", style = MaterialTheme.typography.titleMedium)
            StatusPill("${state.telemetry.fps} FPS • ${state.telemetry.cps} CPS", vc.accentOrange)
        }
        Spacer(Modifier.height(8.dp))

        ModuleSwitchRow(
            title = "Keystrokes Overlay",
            subtitle = "WASD, LMB/RMB & Spacebar with live click speed",
            checked = ks.enabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(keystrokes = it.keystrokes.copy(enabled = c)) } },
            icon = Icons.Filled.Keyboard
        )
        if (ks.enabled) {
            Text(
                "Position: X ${(ks.posXFraction * 100).roundToInt()}% • Y ${(ks.posYFraction * 100).roundToInt()}% • Scale ${"%.2f".format(ks.scale)}x",
                style = MaterialTheme.typography.labelMedium,
                color = vc.accentOrange
            )
            Slider(
                value = ks.posXFraction,
                onValueChange = { v -> viewModel.updateConfig { it.copy(keystrokes = it.keystrokes.copy(posXFraction = v)) } },
                valueRange = 0.02f..0.75f,
                colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
            )
            Slider(
                value = ks.posYFraction,
                onValueChange = { v -> viewModel.updateConfig { it.copy(keystrokes = it.keystrokes.copy(posYFraction = v)) } },
                valueRange = 0.15f..0.75f,
                colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
            )
            Slider(
                value = ks.scale,
                onValueChange = { v -> viewModel.updateConfig { it.copy(keystrokes = it.keystrokes.copy(scale = v)) } },
                valueRange = 0.7f..1.35f,
                colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
            )
            ModuleSwitchRow(
                title = "Embed Live CPS in LMB + Spacebar",
                subtitle = "Show click speed & jump bar inside Keystrokes",
                checked = ks.showCpsInKeys && ks.showSpaceBar,
                onCheckedChange = { c -> viewModel.updateConfig { it.copy(keystrokes = it.keystrokes.copy(showCpsInKeys = c, showSpaceBar = c)) } }
            )
        }

        ModuleSwitchRow(
            title = "CPS Counter",
            subtitle = "Clicks-per-second telemetry badge",
            checked = pv.cpsCounterEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(cpsCounterEnabled = c)) } }
        )
        ModuleSwitchRow(
            title = "FPS Counter (${state.telemetry.fps} FPS)",
            subtitle = "Real-time frame rate readout",
            checked = pv.fpsCounterEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(fpsCounterEnabled = c)) } }
        )
        ModuleSwitchRow(
            title = "Ping Counter (${state.telemetry.pingMs} ms)",
            subtitle = "Live server round-trip latency",
            checked = pv.pingCounterEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(pingCounterEnabled = c)) } }
        )
        ModuleSwitchRow(
            title = "Coordinates & Nether Ratio",
            subtitle = "X:${state.telemetry.coordX} Y:${state.telemetry.coordY} Z:${state.telemetry.coordZ} (${state.telemetry.facingDir})",
            checked = pv.coordsCounterEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(coordsCounterEnabled = c)) } }
        )
        ModuleSwitchRow(
            title = "Armor Status HUD",
            subtitle = "Display Helmet, Chest, Leggings & Boots durability percentages",
            checked = pv.armorStatusEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(armorStatusEnabled = c)) } },
            icon = Icons.Filled.Shield
        )
        ModuleSwitchRow(
            title = "Potion Effects HUD",
            subtitle = "Live active buffs (Speed II, Strength II, Fire Res) with countdowns",
            checked = pv.potionEffectsEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(potionEffectsEnabled = c)) } }
        )
    }
}

@Composable
private fun CustomCrosshairCard(
    state: VelocityUiState,
    viewModel: VelocityViewModel
) {
    val vc = LocalVelocityColors.current
    val ch = state.config.crosshair

    VelocityPanelCard(accentColor = if (ch.enabled) vc.accentOrange else vc.roastCrimson) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(vc.voidBg),
                    contentAlignment = Alignment.Center
                ) {
                    CrosshairGlyph(settings = ch, isLocked = true)
                }
                Column {
                    Text("Customizable Crosshairs", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (ch.enabled) "${ch.shape.label} • ${ch.outline.label}"
                        else "DISABLED: Default touch pointer active.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (ch.enabled) vc.textMuted else vc.roastCrimson
                    )
                }
            }
            Switch(
                checked = ch.enabled,
                onCheckedChange = viewModel::toggleCrosshair,
                colors = SwitchDefaults.colors(checkedTrackColor = vc.accentOrange),
                modifier = Modifier.testTag("crosshair_master_switch")
            )
        }

        if (ch.enabled) {
            Spacer(Modifier.height(10.dp))
            Text("Crosshair Shape", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CrosshairShape.entries) { shape ->
                    FilterChip(
                        selected = ch.shape == shape,
                        onClick = { viewModel.setCrosshairShape(shape) },
                        label = { Text(shape.label) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Size: ${ch.sizeDp.roundToInt()}dp • Thickness: ${"%.1f".format(ch.thicknessDp)}px • Gap: ${"%.1f".format(ch.gapDp)}", style = MaterialTheme.typography.labelMedium)
            Slider(
                value = ch.sizeDp,
                onValueChange = viewModel::setCrosshairSize,
                valueRange = 10f..34f,
                colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
            )
            Slider(
                value = ch.thicknessDp,
                onValueChange = viewModel::setCrosshairThickness,
                valueRange = 1.4f..5.5f,
                colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
            )
            Slider(
                value = ch.gapDp,
                onValueChange = viewModel::setCrosshairGap,
                valueRange = 1f..10f,
                colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
            )

            Text("Crosshair Color", style = MaterialTheme.typography.labelLarge)
            ColorSwatchRow(selectedHex = ch.colorHex, onSelect = viewModel::setCrosshairColor)

            Spacer(Modifier.height(6.dp))
            Text("Outline Style", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CrosshairOutline.entries) { outline ->
                    FilterChip(
                        selected = ch.outline == outline,
                        onClick = { viewModel.setCrosshairOutline(outline) },
                        label = { Text(outline.label) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text("Target Behavior", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CrosshairBehavior.entries.forEach { behavior ->
                    FilterChip(
                        selected = ch.behavior == behavior,
                        onClick = { viewModel.setCrosshairBehavior(behavior) },
                        label = { Text(behavior.label) },
                        leadingIcon = if (ch.behavior == behavior) {
                            { Icon(Icons.Filled.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CombatUtilitiesCard(
    state: VelocityUiState,
    viewModel: VelocityViewModel
) {
    val vc = LocalVelocityColors.current
    val pv = state.config.pvpVisuals

    VelocityPanelCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("COMBAT UTILITIES", style = MaterialTheme.typography.titleMedium)
            StatusPill("${state.telemetry.cps} CPS", vc.accentOrange)
        }
        Spacer(Modifier.height(8.dp))

        Button(
            onClick = viewModel::recordCpsTap,
            colors = ButtonDefaults.buttonColors(containerColor = vc.panelSurface, contentColor = vc.accentOrange),
            border = BorderStroke(1.dp, vc.accentOrange.copy(alpha = 0.55f)),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("cps_tap_tester_button")
        ) {
            Icon(Icons.Filled.TouchApp, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("TAP TO TEST CPS (${state.telemetry.cps} CPS)", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(8.dp))
        ModuleSwitchRow(
            title = "Reach & Hitboxes Display",
            subtitle = "Render entity bounding boxes & ${"%.1f".format(pv.reachThresholdBlocks)}b reach ring",
            checked = pv.hitboxesReachEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(hitboxesReachEnabled = c)) } }
        )
        if (pv.hitboxesReachEnabled) {
            Text("Reach Indicator Ring: ${"%.1f".format(pv.reachThresholdBlocks)} blocks", style = MaterialTheme.typography.labelMedium)
            Slider(
                value = pv.reachThresholdBlocks,
                onValueChange = { v -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(reachThresholdBlocks = v)) } },
                valueRange = 2.5f..4.5f,
                colors = SliderDefaults.colors(thumbColor = vc.neonEmerald, activeTrackColor = vc.neonEmerald)
            )
        }

        ModuleSwitchRow(
            title = "Tactical Zoom (FOV ${pv.zoomFov}°)",
            subtitle = if (pv.zoomSmooth) "Smooth cinematic zoom curve active" else "Instant snap zoom",
            checked = pv.zoomEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(zoomEnabled = c)) } }
        )
        if (pv.zoomEnabled) {
            Slider(
                value = pv.zoomFov.toFloat(),
                onValueChange = { v -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(zoomFov = v.roundToInt())) } },
                valueRange = 15f..65f,
                colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
            )
        }

        ModuleSwitchRow(
            title = "Motion Blur (${(pv.motionBlurIntensity * 100).roundToInt()}%)",
            subtitle = "Directional velocity trail for smooth 120Hz PvP motion",
            checked = pv.motionBlurEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(motionBlurEnabled = c)) } }
        )
        if (pv.motionBlurEnabled) {
            Slider(
                value = pv.motionBlurIntensity,
                onValueChange = { v -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(motionBlurIntensity = v)) } },
                valueRange = 0.05f..1.0f,
                colors = SliderDefaults.colors(thumbColor = vc.emberOrange, activeTrackColor = vc.emberOrange)
            )
        }

        ModuleSwitchRow(
            title = "Custom Hurt Color",
            subtitle = "Custom damage hit-flash tint on targets & screen vignette",
            checked = pv.hurtColorEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(hurtColorEnabled = c)) } }
        )
        if (pv.hurtColorEnabled) {
            ColorSwatchRow(
                selectedHex = pv.hurtColorHex,
                onSelect = { hex -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(hurtColorHex = hex)) } }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Flash Intensity: ${(pv.hurtFlashIntensity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                OutlinedButton(onClick = viewModel::triggerHurtFlashTest, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.Filled.FlashOn, contentDescription = null, tint = Color(pv.hurtColorHex), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Test Hurt")
                }
            }
            Slider(
                value = pv.hurtFlashIntensity,
                onValueChange = { v -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(hurtFlashIntensity = v)) } },
                valueRange = 0.1f..0.95f
            )
        }
    }
}

@Composable
private fun ThreeDBlockVisualsCard(
    state: VelocityUiState,
    viewModel: VelocityViewModel
) {
    val vc = LocalVelocityColors.current
    val pv = state.config.pvpVisuals
    VelocityPanelCard(accentColor = Color(pv.blockOutlineColorHex)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.ViewInAr, contentDescription = null, tint = vc.accentOrange)
            Text("3D BLOCK OUTLINES & OVERLAYS", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(8.dp))

        ModuleSwitchRow(
            title = "3D Block Overlays",
            subtitle = "Translucent 3D isometric face shading on targeted blocks",
            checked = pv.blockOverlay3dEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(blockOverlay3dEnabled = c)) } }
        )
        if (pv.blockOverlay3dEnabled) {
            ColorSwatchRow(
                selectedHex = pv.blockOverlayColorHex,
                onSelect = { hex -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(blockOverlayColorHex = hex)) } }
            )
            Text("3D Overlay Opacity: ${(pv.blockOverlayOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
            Slider(
                value = pv.blockOverlayOpacity,
                onValueChange = { v -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(blockOverlayOpacity = v)) } },
                valueRange = 0.05f..0.8f,
                colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
            )
        }

        ModuleSwitchRow(
            title = "3D Block Outlines",
            subtitle = "Wireframe 3D edge highlighting on targeted blocks",
            checked = pv.blockOutlineEnabled && pv.blockOutline3dEnabled,
            onCheckedChange = { c ->
                viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(blockOutlineEnabled = c, blockOutline3dEnabled = c)) }
            }
        )
        if (pv.blockOutlineEnabled) {
            ColorSwatchRow(
                selectedHex = pv.blockOutlineColorHex,
                onSelect = { hex -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(blockOutlineColorHex = hex)) } }
            )
            Text("Outline Thickness: ${"%.1f".format(pv.blockOutlineThickness)}px", style = MaterialTheme.typography.labelMedium)
            Slider(
                value = pv.blockOutlineThickness,
                onValueChange = { v -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(blockOutlineThickness = v)) } },
                valueRange = 1f..6f
            )
            ModuleSwitchRow(
                title = "Chroma RGB Outline Cycle",
                subtitle = "Animated RGB edge pulse on blocks",
                checked = pv.blockOutlineChroma,
                onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(blockOutlineChroma = c)) } }
            )
        }

        ModuleSwitchRow(
            title = "Fullbright / Night Vision",
            subtitle = "Maximum cave brightness without gamma distortion",
            checked = pv.fullbrightEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(fullbrightEnabled = c)) } }
        )
    }
}

@Composable
private fun MovementUtilitiesCard(
    state: VelocityUiState,
    viewModel: VelocityViewModel
) {
    val pv = state.config.pvpVisuals
    VelocityPanelCard {
        Text("MOVEMENT & BRIDGING", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        ModuleSwitchRow(
            title = "Toggle Sprint",
            subtitle = "Persistent sprint lock without finger fatigue",
            checked = pv.toggleSprintEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(toggleSprintEnabled = c)) } }
        )
        ModuleSwitchRow(
            title = "Toggle Sneak",
            subtitle = "Sticky crouch toggle for safe chest looting & skybases",
            checked = pv.toggleSneakEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(toggleSneakEnabled = c)) } }
        )
        ModuleSwitchRow(
            title = "Bridger & Angle Helper",
            subtitle = "Displays optimal 45° yaw & 76° pitch alignment",
            checked = pv.bridgerHelperEnabled,
            onCheckedChange = { c -> viewModel.updateConfig { it.copy(pvpVisuals = it.pvpVisuals.copy(bridgerHelperEnabled = c)) } }
        )
    }
}

@Composable
private fun ProximityVoiceCard(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    onRequestOrToggleMic: () -> Unit
) {
    val vc = LocalVelocityColors.current
    val voice = state.config.voice

    VelocityPanelCard(accentColor = if (voice.enabled) vc.neonEmerald else null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = vc.neonEmerald)
                Column {
                    Text("Proximity Voice Chat", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Spatial 3D voice channels for SMPs & team comms.",
                        style = MaterialTheme.typography.bodySmall,
                        color = vc.textMuted
                    )
                }
            }
            Switch(
                checked = voice.enabled,
                onCheckedChange = viewModel::toggleVoiceEnabled,
                colors = SwitchDefaults.colors(checkedTrackColor = vc.neonEmerald),
                modifier = Modifier.testTag("voice_master_switch")
            )
        }

        if (voice.enabled) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = viewModel::toggleVoiceMute,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (voice.muted) vc.roastCrimson else vc.panelSurface,
                        contentColor = vc.textPrimary
                    ),
                    border = BorderStroke(1.dp, if (voice.muted) vc.roastCrimson else vc.borderSubtle),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("voice_mute_button")
                ) {
                    Icon(if (voice.muted) Icons.Filled.MicOff else Icons.Filled.Mic, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (voice.muted) "MUTED" else "MIC LIVE")
                }

                Button(
                    onClick = viewModel::toggleVoiceDeafen,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (voice.deafened) vc.roastCrimson else vc.panelSurface,
                        contentColor = vc.textPrimary
                    ),
                    border = BorderStroke(1.dp, if (voice.deafened) vc.roastCrimson else vc.borderSubtle),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("voice_deafen_button")
                ) {
                    Icon(if (voice.deafened) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (voice.deafened) "DEAFENED" else "AUDIO ON")
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VoiceMode.entries.forEach { mode ->
                    FilterChip(
                        selected = voice.mode == mode,
                        onClick = { viewModel.setVoiceMode(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                "Sensitivity: ${(voice.micSensitivity * 100).roundToInt()}%  •  Radius: ${voice.proximityRadiusBlocks} blocks",
                style = MaterialTheme.typography.labelLarge
            )
            Slider(
                value = voice.micSensitivity,
                onValueChange = viewModel::setMicSensitivity,
                valueRange = 0.1f..1.0f,
                colors = SliderDefaults.colors(thumbColor = vc.neonEmerald, activeTrackColor = vc.neonEmerald)
            )
            Slider(
                value = voice.proximityRadiusBlocks.toFloat(),
                onValueChange = { viewModel.setVoiceRadius(it.roundToInt()) },
                valueRange = 8f..64f,
                colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
            )

            ModuleSwitchRow(
                title = "Floating Voice Activity Overlay",
                subtitle = "Show nearby speakers in the HUD",
                checked = voice.overlayEnabled,
                onCheckedChange = viewModel::toggleVoiceOverlay
            )

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onRequestOrToggleMic,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.micTestActive) vc.roastCrimson else vc.accentOrange,
                        contentColor = vc.voidBg
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("mic_test_button")
                ) {
                    Text(if (state.micTestActive) "Stop Mic Test" else "Test Mic Input")
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(vc.voidBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(state.micInputLevel.coerceIn(0.04f, 1f))
                            .background(
                                if (state.micInputLevel > voice.micSensitivity) vc.neonEmerald else vc.accentOrange
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    val vc = LocalVelocityColors.current
    Surface(
        color = vc.panelSurface,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = vc.accentOrange, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = vc.textMuted)
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedTrackColor = vc.accentOrange)
            )
        }
    }
}
