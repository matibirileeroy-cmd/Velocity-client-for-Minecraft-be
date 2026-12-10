package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Dns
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HudPreset
import com.example.data.VelocityCatalogData
import com.example.ui.components.LiveHudSandboxOverlay
import com.example.ui.components.StatusPill
import com.example.ui.components.VelocityPanelCard
import com.example.ui.components.VelocityRoastBanner
import com.example.ui.theme.LocalVelocityColors
import com.example.viewmodel.UtilitiesSubTab
import com.example.viewmodel.VelocityTab
import com.example.viewmodel.VelocityUiState
import com.example.viewmodel.VelocityViewModel

@Composable
fun LaunchHudScreen(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    isWideScreen: Boolean,
    onLaunchClient: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vc = LocalVelocityColors.current
    var showSaveDialog by remember { mutableStateOf(false) }
    var profileNameInput by remember { mutableStateOf("") }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.onSuccess { text ->
                if (!text.isNullOrBlank()) {
                    val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Imported Profile"
                    viewModel.importConfigJson(text, fileName)
                } else {
                    viewModel.showToast("Selected JSON file is empty.")
                }
            }.onFailure {
                viewModel.showToast("Failed to read config JSON.")
            }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.exportConfigJson().toByteArray())
                }
            }.onSuccess {
                viewModel.showToast("Exported Velocity profile JSON.")
            }.onFailure {
                viewModel.showToast("Could not write export JSON.")
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            VelocityRoastBanner(
                text = VelocityCatalogData.roastFeed[state.roastTickerIndex],
                isWarning = !state.config.crosshair.enabled
            )
        }

        if (isWideScreen) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ClientLaunchCard(
                            state = state,
                            onLaunchClick = onLaunchClient,
                            onGoServers = { viewModel.selectTab(VelocityTab.SERVERS) },
                            onGoBlockbench = { viewModel.selectTab(VelocityTab.BLOCKBENCH) },
                            onGoMods = { viewModel.selectTab(VelocityTab.MODS) },
                            onGoReplay = {
                                viewModel.selectTab(VelocityTab.UTILITIES)
                                viewModel.setUtilitiesSubTab(UtilitiesSubTab.REPLAY)
                            }
                        )
                        ProfileVaultCard(
                            state = state,
                            viewModel = viewModel,
                            onOpenSaveDialog = { showSaveDialog = true },
                            onImport = { importJsonLauncher.launch(arrayOf("application/json", "text/plain")) },
                            onExport = { exportJsonLauncher.launch("velocity_profile_${System.currentTimeMillis()}.json") }
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1.2f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SandboxAndPresetsCard(state = state, viewModel = viewModel)
                    }
                }
            }
        } else {
            item {
                SandboxAndPresetsCard(state = state, viewModel = viewModel)
            }
            item {
                ClientLaunchCard(
                    state = state,
                    onLaunchClick = onLaunchClient,
                    onGoServers = { viewModel.selectTab(VelocityTab.SERVERS) },
                    onGoBlockbench = { viewModel.selectTab(VelocityTab.BLOCKBENCH) },
                    onGoMods = { viewModel.selectTab(VelocityTab.MODS) },
                    onGoReplay = {
                        viewModel.selectTab(VelocityTab.UTILITIES)
                        viewModel.setUtilitiesSubTab(UtilitiesSubTab.REPLAY)
                    }
                )
            }
            item {
                ProfileVaultCard(
                    state = state,
                    viewModel = viewModel,
                    onOpenSaveDialog = { showSaveDialog = true },
                    onImport = { importJsonLauncher.launch(arrayOf("application/json", "text/plain")) },
                    onExport = { exportJsonLauncher.launch("velocity_profile_${System.currentTimeMillis()}.json") }
                )
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = vc.cardElevated,
            title = { Text("Save Custom Profile", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Save your HUD layout, crosshair, shaders, voice, and combat settings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = vc.textMuted
                    )
                    OutlinedTextField(
                        value = profileNameInput,
                        onValueChange = { profileNameInput = it },
                        label = { Text("Profile Name") },
                        placeholder = { Text("e.g. Ranked Nodebuff") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_profile_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCurrentAsProfile(profileNameInput)
                        profileNameInput = ""
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_profile_button")
                ) {
                    Text("Save Vault")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ClientLaunchCard(
    state: VelocityUiState,
    onLaunchClick: () -> Unit,
    onGoServers: () -> Unit,
    onGoBlockbench: () -> Unit,
    onGoMods: () -> Unit,
    onGoReplay: () -> Unit
) {
    val vc = LocalVelocityColors.current
    val activeProfileName = state.profiles.firstOrNull { it.id == state.activeProfileId }?.name
        ?: state.config.preset.label
    val enabledPackCount = state.installedPacks.count { it.isEnabled }

    VelocityPanelCard(accentColor = vc.accentOrange) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("VELOCITY CLIENT ENGINE", style = MaterialTheme.typography.titleMedium, color = vc.textPrimary)
                Text(
                    "Bedrock ${state.config.pvpVisuals.targetMcVersion} • Profile: $activeProfileName",
                    style = MaterialTheme.typography.labelSmall,
                    color = vc.accentOrange
                )
            }
            StatusPill("$enabledPackCount PACKS", vc.neonEmerald)
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onLaunchClick,
                enabled = !state.isLaunching,
                colors = ButtonDefaults.buttonColors(
                    containerColor = vc.accentOrange,
                    contentColor = vc.voidBg
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .weight(1.3f)
                    .height(50.dp)
                    .testTag("launch_bedrock_button")
            ) {
                if (state.isLaunching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = vc.voidBg,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("ARMING...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("LAUNCH BEDROCK", style = MaterialTheme.typography.labelLarge)
                }
            }

            OutlinedButton(
                onClick = onGoServers,
                border = BorderStroke(1.dp, vc.borderSubtle),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("quick_servers_button")
            ) {
                Icon(Icons.Outlined.Dns, contentDescription = null, tint = vc.neonEmerald, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(4.dp))
                Text("SERVERS", color = vc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                OutlinedButton(onClick = onGoMods, modifier = Modifier.height(48.dp)) {
                    Text("Modrinth & CF", style = MaterialTheme.typography.labelMedium)
                }
            }
            item {
                OutlinedButton(onClick = onGoBlockbench, modifier = Modifier.height(48.dp)) {
                    Text("Blockbench 3D", style = MaterialTheme.typography.labelMedium)
                }
            }
            item {
                OutlinedButton(onClick = onGoReplay, modifier = Modifier.height(48.dp)) {
                    Text("Replays (${state.replayClips.size})", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        state.launchProgressText?.let { progress ->
            Spacer(Modifier.height(6.dp))
            Text(progress, style = MaterialTheme.typography.labelMedium, color = vc.neonEmerald)
        }
        state.launchBanner?.let { banner ->
            Spacer(Modifier.height(4.dp))
            Text(banner, style = MaterialTheme.typography.bodySmall, color = vc.warningAmber)
        }
    }
}

@Composable
private fun SandboxAndPresetsCard(
    state: VelocityUiState,
    viewModel: VelocityViewModel
) {
    val vc = LocalVelocityColors.current
    VelocityPanelCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("LIVE HUD & COMBAT SANDBOX", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Armor, Potions, 3D Block Overlay, Crosshair, Blur & CPS",
                    style = MaterialTheme.typography.bodySmall,
                    color = vc.textMuted
                )
            }
            StatusPill(
                text = state.config.preset.label.uppercase(),
                color = vc.accentOrange
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LiveHudSandboxOverlay(
            config = state.config,
            telemetry = state.telemetry,
            sandboxTarget = state.sandboxTarget,
            hurtFlashPulseId = state.hurtFlashPulseId,
            zoomPreviewActive = state.zoomPreviewActive,
            onSelectTarget = viewModel::setSandboxTarget,
            onTapArena = viewModel::recordCpsTap
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = viewModel::triggerHurtFlashTest,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("test_hurt_flash_button")
            ) {
                Icon(Icons.Filled.FlashOn, contentDescription = null, tint = vc.roastCrimson, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Test Hurt Tint", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = viewModel::toggleZoomPreview,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("toggle_zoom_preview_button")
            ) {
                Icon(Icons.Filled.ZoomIn, contentDescription = null, tint = vc.accentOrange, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (state.zoomPreviewActive) "Unzoom" else "Zoom ${state.config.pvpVisuals.zoomFov}°", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("HUD PRESETS", style = MaterialTheme.typography.titleSmall, color = vc.textMuted)
        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf(HudPreset.PVP_MINIMAL, HudPreset.CLEAN_GLASS, HudPreset.FULL_INFO)) { preset ->
                val selected = state.config.preset == preset
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.applyPreset(preset) },
                    label = { Text(preset.label) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Outlined.Bolt, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = vc.accentOrange.copy(alpha = 0.2f),
                        selectedLabelColor = vc.accentOrange,
                        selectedLeadingIconColor = vc.accentOrange
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("preset_${preset.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun ProfileVaultCard(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    onOpenSaveDialog: () -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit
) {
    val vc = LocalVelocityColors.current
    VelocityPanelCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("PROFILES & JSON VAULT", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onImport,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("import_profile_button")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = "Import profile JSON", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Import", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onExport,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("export_profile_button")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = "Export profile JSON", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Export", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.profiles.forEach { profile ->
                val active = profile.id == state.activeProfileId
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (active) vc.accentOrange.copy(alpha = 0.14f) else vc.panelSurface,
                    border = BorderStroke(1.dp, if (active) vc.accentOrange else vc.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectProfile(profile) }
                        .testTag("profile_row_${profile.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (active) vc.accentOrange else vc.textPrimary
                            )
                            Text(
                                text = if (profile.isBuiltIn) "Built-in Preset" else "Custom Profile",
                                style = MaterialTheme.typography.labelSmall,
                                color = vc.textMuted
                            )
                        }
                        if (active) {
                            StatusPill("ACTIVE", vc.neonEmerald)
                        }
                        if (!profile.isBuiltIn) {
                            IconButton(
                                onClick = { viewModel.deleteCustomProfile(profile) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete profile ${profile.name}",
                                    tint = vc.roastCrimson
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenSaveDialog,
                colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_save_profile_button")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save As New", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = viewModel::overwriteActiveProfile,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("update_active_profile_button")
            ) {
                Text("Update Active", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
