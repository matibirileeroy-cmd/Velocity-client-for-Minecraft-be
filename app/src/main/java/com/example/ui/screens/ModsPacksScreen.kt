package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ModPlatformSource
import com.example.data.VelocityCatalogData
import com.example.data.local.InstalledPackEntity
import com.example.ui.components.StatusPill
import com.example.ui.components.VelocityPanelCard
import com.example.ui.components.VelocityRoastBanner
import com.example.ui.theme.LocalVelocityColors
import com.example.viewmodel.ModsSubTab
import com.example.viewmodel.VelocityUiState
import com.example.viewmodel.VelocityViewModel

@Composable
fun ModsPacksScreen(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    modifier: Modifier = Modifier
) {
    val vc = LocalVelocityColors.current
    var inspectedPack by remember { mutableStateOf<InstalledPackEntity?>(null) }

    val archivePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "custom_mod.jar"
            viewModel.loadExternalArchiveIntoConverter(fileName)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = vc.panelSurface, modifier = Modifier.fillMaxWidth()) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                ModsSubTab.entries.forEachIndexed { idx, tab ->
                    SegmentedButton(
                        selected = state.modsSubTab == tab,
                        onClick = { viewModel.setModsSubTab(tab) },
                        shape = SegmentedButtonDefaults.itemShape(idx, ModsSubTab.entries.size),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("mods_subtab_${tab.name.lowercase()}")
                    ) {
                        val label = when (tab) {
                            ModsSubTab.BROWSER -> "Modrinth & CF"
                            ModsSubTab.CONVERTER -> "Java→Bedrock"
                            ModsSubTab.PACK_MANAGER -> "Packs (${state.installedPacks.size})"
                        }
                        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        when (state.modsSubTab) {
            ModsSubTab.BROWSER -> ModrinthCurseForgeBrowserTab(state = state, viewModel = viewModel)
            ModsSubTab.CONVERTER -> UniversalModConverterTab(
                state = state,
                viewModel = viewModel,
                onPickArchive = {
                    archivePickerLauncher.launch(arrayOf("application/java-archive", "application/zip", "application/octet-stream", "*/*"))
                }
            )
            ModsSubTab.PACK_MANAGER -> PackManagerTab(
                state = state,
                viewModel = viewModel,
                onInspect = { inspectedPack = it }
            )
        }
    }

    inspectedPack?.let { pack ->
        AlertDialog(
            onDismissRequest = { inspectedPack = null },
            containerColor = vc.cardElevated,
            title = { Text(pack.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Type: ${pack.packType} (${pack.format})", style = MaterialTheme.typography.bodyMedium)
                    Text("Target MC Version: ${pack.targetMcVersion}", style = MaterialTheme.typography.bodyMedium)
                    Text("Pack Version: ${pack.version} • Size: ${pack.sizeMb} MB", style = MaterialTheme.typography.bodyMedium)
                    Text("UUID: ${pack.uuid}", style = MaterialTheme.typography.labelSmall, color = vc.accentOrange)
                    Text("Health: ${pack.healthStatus} — ${pack.healthNote}", style = MaterialTheme.typography.bodySmall, color = vc.warningAmber)
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectedPack = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ModrinthCurseForgeBrowserTab(
    state: VelocityUiState,
    viewModel: VelocityViewModel
) {
    val vc = LocalVelocityColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.modSearchQuery,
                    onValueChange = viewModel::setModSearchQuery,
                    placeholder = { Text("Search Modrinth & CurseForge (Sodium, Iris, JEI...)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search mods") },
                    trailingIcon = {
                        if (state.modSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setModSearchQuery("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mod_browser_search")
                )
                IconButton(
                    onClick = viewModel::refreshPlatformMods,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh Modrinth & CurseForge", tint = vc.accentOrange)
                }
            }

            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ModPlatformSource.entries) { source ->
                    val selected = state.selectedPlatformSource == source
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setSelectedPlatformSource(source) },
                        label = { Text(source.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = vc.accentOrange.copy(alpha = 0.22f),
                            selectedLabelColor = vc.accentOrange
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            val cats = listOf("All", "Java Mod", "Shader/Render", "Resource Pack", "PvP Client", "Utility Mod")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(cats) { cat ->
                    FilterChip(
                        selected = state.selectedModCategory == cat,
                        onClick = { viewModel.setSelectedModCategory(cat) },
                        label = { Text(cat) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            if (state.isSearchingPlatform) {
                LinearProgressIndicator(
                    color = vc.accentOrange,
                    trackColor = vc.panelSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                VelocityRoastBanner(
                    text = state.platformStatusNote,
                    isWarning = state.curseForgeKeyMissing && state.selectedPlatformSource == ModPlatformSource.CURSEFORGE
                )
            }
        }

        if (!state.isSearchingPlatform && state.platformResults.isEmpty()) {
            item {
                VelocityRoastBanner(
                    text = "No projects found on Modrinth or CurseForge for '${state.modSearchQuery}'.",
                    isWarning = true
                )
            }
        }

        items(state.platformResults, key = { it.id }) { mod ->
            val badgeColor = when (mod.platform) {
                ModPlatformSource.MODRINTH -> vc.neonEmerald
                ModPlatformSource.CURSEFORGE -> vc.accentOrange
                else -> vc.neonCyan
            }
            VelocityPanelCard(accentColor = badgeColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (mod.iconUrl != null) {
                        AsyncImage(
                            model = mod.iconUrl,
                            contentDescription = "${mod.name} icon",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(badgeColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Extension, contentDescription = null, tint = badgeColor)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(mod.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${mod.author} • ${mod.format} • ${mod.downloads} DLs",
                            style = MaterialTheme.typography.labelSmall,
                            color = vc.textMuted
                        )
                    }

                    StatusPill(
                        text = if (mod.isLiveApiResult) "${mod.platform.label.uppercase()} LIVE" else mod.platform.label.uppercase(),
                        color = badgeColor
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(mod.summary, style = MaterialTheme.typography.bodySmall, color = vc.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(mod.loaders) { loader ->
                        StatusPill(loader, vc.textMuted)
                    }
                    item {
                        StatusPill("MC ${mod.sourceVersion}", vc.neonCyan)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.installPlatformModDirect(mod) },
                        colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("install_mod_${mod.id}")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Install")
                    }
                    OutlinedButton(
                        onClick = { viewModel.loadPlatformModIntoConverter(mod) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("convert_mod_${mod.id}")
                    ) {
                        Icon(Icons.Filled.Transform, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Java→Bedrock")
                    }
                }
            }
        }
    }
}

@Composable
private fun UniversalModConverterTab(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    onPickArchive: () -> Unit
) {
    val context = LocalContext.current
    val vc = LocalVelocityColors.current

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text("UNIVERSAL JAVA-TO-BEDROCK CONVERTER", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Transpile Java Fabric/Forge .jar mods, .zip packs & legacy addons into Bedrock .mcpack/.mcaddon.",
                            style = MaterialTheme.typography.bodySmall,
                            color = vc.textMuted
                        )
                    }
                    OutlinedButton(
                        onClick = onPickArchive,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = "Pick local archive", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pick File")
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.converterSourceName,
                    onValueChange = { viewModel.setConverterConfig(sourceName = it) },
                    label = { Text("Source Mod / Pack Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))
                Text("Source Format: ${state.converterSourceFormat}", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VelocityCatalogData.sourceFormats) { fmt ->
                        FilterChip(
                            selected = state.converterSourceFormat == fmt,
                            onClick = { viewModel.setConverterConfig(sourceFormat = fmt) },
                            label = { Text(fmt) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text("Source MC Version: ${state.converterSourceVersion}", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VelocityCatalogData.bedrockVersions) { ver ->
                        FilterChip(
                            selected = state.converterSourceVersion == ver,
                            onClick = { viewModel.setConverterConfig(sourceVersion = ver) },
                            label = { Text(ver) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text("Target Bedrock Version: ${state.converterTargetVersion}", style = MaterialTheme.typography.labelLarge, color = vc.neonEmerald)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VelocityCatalogData.bedrockVersions) { ver ->
                        FilterChip(
                            selected = state.converterTargetVersion == ver,
                            onClick = { viewModel.setConverterConfig(targetVersion = ver) },
                            label = { Text(ver) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text("Output Package Format", style = MaterialTheme.typography.labelLarge, color = vc.accentOrange)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VelocityCatalogData.conversionFormats) { fmt ->
                        FilterChip(
                            selected = state.converterTargetFormat == fmt,
                            onClick = { viewModel.setConverterConfig(targetFormat = fmt) },
                            label = { Text(fmt) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { viewModel.runModConversion(autoInstall = true) },
                    enabled = !state.isConverting,
                    colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("run_conversion_button")
                ) {
                    if (state.isConverting) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = vc.voidBg, strokeWidth = 2.5.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("TRANSPILING JAVA AST & MANIFEST...")
                    } else {
                        Icon(Icons.Filled.Transform, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("CONVERT & MOUNT TO PACK MANAGER")
                    }
                }
            }
        }

        state.conversionReport?.let { report ->
            item {
                VelocityPanelCard(accentColor = vc.neonEmerald) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("CONVERSION REPORT", style = MaterialTheme.typography.titleMedium)
                        StatusPill("${report.compatibilityScore}% COMPAT", vc.neonEmerald)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("New UUID: ${report.newUuid}", style = MaterialTheme.typography.labelSmall, color = vc.accentOrange)
                    Spacer(Modifier.height(8.dp))
                    report.stepsCompleted.forEach { step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = vc.neonEmerald, modifier = Modifier.size(15.dp))
                            Text(step, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(report.warningNote, style = MaterialTheme.typography.labelSmall, color = vc.warningAmber)

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Generated Bedrock manifest.json", style = MaterialTheme.typography.labelLarge)
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Bedrock manifest.json", report.generatedManifestJson))
                                viewModel.showToast("Copied Bedrock manifest.json.")
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy manifest", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy")
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .background(vc.voidBg)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = report.generatedManifestJson,
                            style = MaterialTheme.typography.labelSmall,
                            color = vc.neonEmerald
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PackManagerTab(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    onInspect: (InstalledPackEntity) -> Unit
) {
    val vc = LocalVelocityColors.current
    val health = state.packHealthSummary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VelocityPanelCard(
                accentColor = when {
                    (health?.brokenCount ?: 0) > 0 -> vc.roastCrimson
                    (health?.warningCount ?: 0) > 0 -> vc.warningAmber
                    else -> vc.neonEmerald
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("PACK SETUP HEALTH", style = MaterialTheme.typography.titleMedium)
                        Text(
                            health?.roastVerdict ?: "Run diagnostics to verify pack manifests.",
                            style = MaterialTheme.typography.bodySmall,
                            color = vc.textMuted
                        )
                    }
                    Button(
                        onClick = viewModel::runPackHealthCheck,
                        colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("pack_health_check_button")
                    ) {
                        Icon(Icons.Filled.HealthAndSafety, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Scan")
                    }
                }
                if (health != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill("${health.healthyCount} HEALTHY", vc.neonEmerald)
                        StatusPill("${health.warningCount} WARN", vc.warningAmber)
                        StatusPill("${health.brokenCount} BROKEN", vc.roastCrimson)
                    }
                }
            }
        }

        items(state.installedPacks, key = { it.id }) { pack ->
            val tone = when (pack.healthStatus) {
                "BROKEN" -> vc.roastCrimson
                "WARNING" -> vc.warningAmber
                else -> vc.neonEmerald
            }
            VelocityPanelCard(accentColor = if (pack.isEnabled) tone else null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pack.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${pack.packType} • ${pack.format} • MC ${pack.targetMcVersion} • ${pack.sizeMb} MB",
                            style = MaterialTheme.typography.labelSmall,
                            color = vc.textMuted
                        )
                    }
                    Switch(
                        checked = pack.isEnabled,
                        onCheckedChange = { viewModel.togglePackEnabled(pack) }
                    )
                }

                Spacer(Modifier.height(4.dp))
                Text(pack.healthNote, style = MaterialTheme.typography.labelSmall, color = tone)

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row {
                        IconButton(
                            onClick = { viewModel.movePackOrder(pack, moveUp = true) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.ArrowUpward, contentDescription = "Move pack up")
                        }
                        IconButton(
                            onClick = { viewModel.movePackOrder(pack, moveUp = false) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.ArrowDownward, contentDescription = "Move pack down")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (pack.healthStatus != "HEALTHY") {
                            Button(
                                onClick = { viewModel.autoRepairPack(pack) },
                                colors = ButtonDefaults.buttonColors(containerColor = vc.warningAmber, contentColor = vc.voidBg),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Repair")
                            }
                        }
                        OutlinedButton(
                            onClick = { onInspect(pack) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Details")
                        }
                        IconButton(
                            onClick = { viewModel.deletePack(pack) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete pack", tint = vc.roastCrimson)
                        }
                    }
                }
            }
        }
    }
}
