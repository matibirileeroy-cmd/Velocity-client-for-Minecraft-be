package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.VelocityCatalogData
import com.example.data.local.SavedServerEntity
import com.example.data.local.SmpServerEntity
import com.example.ui.components.StatusPill
import com.example.ui.components.VelocityPanelCard
import com.example.ui.components.VelocityRoastBanner
import com.example.ui.theme.LocalVelocityColors
import com.example.viewmodel.ServerSubTab
import com.example.viewmodel.VelocityUiState
import com.example.viewmodel.VelocityViewModel
import kotlin.math.roundToInt

@Composable
fun ServersSmpScreen(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier
) {
    val vc = LocalVelocityColors.current
    var showAddServerDialog by remember { mutableStateOf(false) }
    var showCreateSmpDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        if (!isWideScreen) {
            Surface(color = vc.panelSurface, modifier = Modifier.fillMaxWidth()) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    ServerSubTab.entries.forEachIndexed { idx, tab ->
                        SegmentedButton(
                            selected = state.serverSubTab == tab,
                            onClick = { viewModel.setServerSubTab(tab) },
                            shape = SegmentedButtonDefaults.itemShape(idx, ServerSubTab.entries.size),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("server_subtab_${tab.name.lowercase()}")
                        ) {
                            Text(tab.label, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(0.9f)) {
                    QuickServerListPane(
                        servers = state.servers,
                        viewModel = viewModel,
                        onOpenAddDialog = { showAddServerDialog = true }
                    )
                }
                Box(modifier = Modifier.weight(1.25f)) {
                    SmpControlPanelPane(
                        state = state,
                        viewModel = viewModel,
                        onOpenCreateSmp = { showCreateSmpDialog = true }
                    )
                }
            }
        } else {
            when (state.serverSubTab) {
                ServerSubTab.QUICK_LIST -> QuickServerListPane(
                    servers = state.servers,
                    viewModel = viewModel,
                    onOpenAddDialog = { showAddServerDialog = true }
                )
                ServerSubTab.SMP_PANEL -> SmpControlPanelPane(
                    state = state,
                    viewModel = viewModel,
                    onOpenCreateSmp = { showCreateSmpDialog = true }
                )
            }
        }
    }

    if (showAddServerDialog) {
        AddQuickServerDialog(
            onDismiss = { showAddServerDialog = false },
            onAdd = { name, ip, port, motd ->
                viewModel.addOrUpdateSavedServer(name, ip, port, motd)
                showAddServerDialog = false
            }
        )
    }

    if (showCreateSmpDialog) {
        CreateSmpDialog(
            onDismiss = { showCreateSmpDialog = false },
            onCreate = { name, version, maxPlayers, motd ->
                viewModel.createSmpServer(name, version, maxPlayers, motd)
                showCreateSmpDialog = false
            }
        )
    }
}

@Composable
private fun QuickServerListPane(
    servers: List<SavedServerEntity>,
    viewModel: VelocityViewModel,
    onOpenAddDialog: () -> Unit
) {
    val context = LocalContext.current
    val vc = LocalVelocityColors.current

    fun copyAddress(ip: String, port: Int) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Bedrock Server", "$ip:$port"))
        viewModel.showToast("Copied $ip:$port to clipboard.")
    }

    fun launchJoin(server: SavedServerEntity) {
        val uri = Uri.parse("minecraft://?addExternalServer=${Uri.encode(server.name)}|${server.ip}:${server.port}")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            copyAddress(server.ip, server.port)
            viewModel.showToast("Minecraft APK missing—copied ${server.ip}:${server.port} instead.")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SERVER QUICK LIST", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "One-tap IP/port vault. Stop playing on dead 400ms servers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = vc.textMuted
                    )
                }
                Button(
                    onClick = onOpenAddDialog,
                    colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_server_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add IP")
                }
            }
        }

        if (servers.isEmpty()) {
            item {
                VelocityRoastBanner(
                    text = "Server list empty. Playing singleplayer creative forever or what?",
                    isWarning = true
                )
            }
        }

        items(servers, key = { it.id }) { server ->
            VelocityPanelCard(accentColor = if (server.isFavorite) vc.neonCyan else null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(server.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${server.ip}:${server.port}",
                            style = MaterialTheme.typography.labelMedium,
                            color = vc.neonCyan
                        )
                    }
                    StatusPill(
                        text = "${server.pingMs} ms",
                        color = if (server.pingMs < 40) vc.neonEmerald else vc.warningAmber
                    )
                    IconButton(
                        onClick = { viewModel.toggleServerFavorite(server) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (server.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = "Toggle favorite ${server.name}",
                            tint = if (server.isFavorite) vc.warningAmber else vc.textMuted
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${server.motd} • ${server.playersOnline}/${server.maxPlayers} online",
                    style = MaterialTheme.typography.bodySmall,
                    color = vc.textMuted
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { launchJoin(server) },
                        colors = ButtonDefaults.buttonColors(containerColor = vc.neonEmerald, contentColor = vc.voidBg),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("join_server_${server.id}")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Quick Join")
                    }
                    OutlinedButton(
                        onClick = { copyAddress(server.ip, server.port) },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy IP", modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = { viewModel.deleteSavedServer(server) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete server", tint = vc.roastCrimson)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmpControlPanelPane(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    onOpenCreateSmp: () -> Unit
) {
    val vc = LocalVelocityColors.current
    val selectedSmp = state.smpServers.firstOrNull { it.id == state.selectedSmpId } ?: state.smpServers.firstOrNull()

    var consoleCmd by remember { mutableStateOf("") }
    var whitelistInput by remember { mutableStateOf("") }
    var opInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SMP HOSTING CONTROL", style = MaterialTheme.typography.titleLarge)
                Button(
                    onClick = onOpenCreateSmp,
                    colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("create_smp_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New SMP")
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.smpServers, key = { it.id }) { smp ->
                    val selected = smp.id == selectedSmp?.id
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectSmpServer(smp.id) },
                        label = { Text(smp.name) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        if (selectedSmp == null) {
            item {
                VelocityRoastBanner(
                    text = "No SMP servers hosted yet. Spin one up instead of begging random owners for OP.",
                    isWarning = true
                )
            }
            return@LazyColumn
        }

        // Power & Telemetry Card
        item {
            val statusColor = when (selectedSmp.status) {
                "ONLINE" -> vc.neonEmerald
                "OFFLINE" -> vc.roastCrimson
                else -> vc.warningAmber
            }
            VelocityPanelCard(accentColor = statusColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(selectedSmp.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${selectedSmp.ip}:${selectedSmp.port} • BDS ${selectedSmp.version}",
                            style = MaterialTheme.typography.labelMedium,
                            color = vc.neonCyan
                        )
                    }
                    StatusPill(selectedSmp.status, statusColor)
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "TPS: ${selectedSmp.tps}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selectedSmp.tps >= 19.5) vc.neonEmerald else vc.textMuted
                    )
                    Text(
                        "Players: ${selectedSmp.onlinePlayers}/${selectedSmp.maxPlayers}",
                        style = MaterialTheme.typography.labelMedium,
                        color = vc.textPrimary
                    )
                    Text(
                        "RAM: ${selectedSmp.ramUsedMb}/${selectedSmp.ramMaxMb} MB",
                        style = MaterialTheme.typography.labelMedium,
                        color = vc.warningAmber
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (selectedSmp.ramUsedMb.toFloat() / selectedSmp.ramMaxMb.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    color = statusColor,
                    trackColor = vc.voidBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.controlSmpPower(selectedSmp, "START") },
                        enabled = selectedSmp.status == "OFFLINE",
                        colors = ButtonDefaults.buttonColors(containerColor = vc.neonEmerald, contentColor = vc.voidBg),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("smp_start_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Start")
                    }
                    Button(
                        onClick = { viewModel.controlSmpPower(selectedSmp, "RESTART") },
                        enabled = selectedSmp.status == "ONLINE",
                        colors = ButtonDefaults.buttonColors(containerColor = vc.warningAmber, contentColor = vc.voidBg),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("smp_restart_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Restart")
                    }
                    Button(
                        onClick = { viewModel.controlSmpPower(selectedSmp, "STOP") },
                        enabled = selectedSmp.status == "ONLINE",
                        colors = ButtonDefaults.buttonColors(containerColor = vc.roastCrimson, contentColor = vc.textPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("smp_stop_button")
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Stop")
                    }
                }
            }
        }

        // Live Console Logs
        item {
            val logs = viewModel.parseLogs(selectedSmp.consoleLogsJson)
            VelocityPanelCard {
                Text("LIVE CONSOLE LOGS", style = MaterialTheme.typography.titleSmall, color = vc.neonCyan)
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(vc.voidBg)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    logs.takeLast(8).forEach { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                "WARN" in line || "kicked" in line -> vc.roastCrimson
                                "BACKUP" in line || "OP" in line -> vc.warningAmber
                                else -> vc.neonEmerald
                            }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = consoleCmd,
                        onValueChange = { consoleCmd = it },
                        placeholder = { Text("/tps, /op Steve, /backup...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("smp_console_input")
                    )
                    Button(
                        onClick = {
                            viewModel.sendSmpConsoleCommand(selectedSmp, consoleCmd)
                            consoleCmd = ""
                        },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("smp_console_send_button")
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = "Run console command")
                    }
                }
            }
        }

        // Player Slots, Whitelist & Operator Permissions
        item {
            val whitelisted = viewModel.parseCsv(selectedSmp.whitelistedPlayersCsv)
            val operators = viewModel.parseCsv(selectedSmp.operatorsCsv)

            VelocityPanelCard {
                Text("SLOTS, WHITELIST & OPERATORS", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("Max Player Slots: ${selectedSmp.maxPlayers}", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = selectedSmp.maxPlayers.toFloat(),
                    onValueChange = { viewModel.updateSmpMaxPlayers(selectedSmp, it.roundToInt()) },
                    valueRange = 2f..100f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enforce Whitelist", style = MaterialTheme.typography.titleSmall)
                        Text("Keep random griefers and uninvited bots out", style = MaterialTheme.typography.bodySmall, color = vc.textMuted)
                    }
                    Switch(
                        checked = selectedSmp.whitelistEnabled,
                        onCheckedChange = { viewModel.toggleSmpWhitelist(selectedSmp) }
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = whitelistInput,
                        onValueChange = { whitelistInput = it },
                        label = { Text("Add Whitelist Gamertag") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            viewModel.addSmpWhitelistPlayer(selectedSmp, whitelistInput)
                            whitelistInput = ""
                        },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Add")
                    }
                }

                Spacer(Modifier.height(6.dp))
                if (whitelisted.isEmpty()) {
                    Text(
                        "Whitelist empty. Either zero friends or zero standards.",
                        style = MaterialTheme.typography.bodySmall,
                        color = vc.warningAmber
                    )
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        whitelisted.forEach { tag ->
                            InputChip(
                                selected = true,
                                onClick = { viewModel.removeSmpWhitelistPlayer(selectedSmp, tag) },
                                label = { Text("$tag ×") }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = opInput,
                        onValueChange = { opInput = it },
                        label = { Text("Grant OP Gamertag") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            viewModel.toggleSmpOperator(selectedSmp, opInput, add = true)
                            opInput = ""
                        },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("OP")
                    }
                }
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    operators.forEach { op ->
                        InputChip(
                            selected = true,
                            onClick = { viewModel.toggleSmpOperator(selectedSmp, op, add = false) },
                            label = { Text("OP: $op ×") }
                        )
                    }
                }
            }
        }

        // Server Plugins & Add-on Toggles + World Backups
        item {
            val activePlugins = viewModel.parseCsv(selectedSmp.activePluginsCsv).toSet()
            val availablePlugins = listOf("ProximityVoice", "AntiCheatX", "OnePlayerSleep", "CombatLogger", "ArenaReset", "KnockbackTuner")
            val backups = viewModel.parseBackups(selectedSmp.backupsJson)

            VelocityPanelCard {
                Text("SERVER PLUGINS & ADD-ONS", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    availablePlugins.forEach { plugin ->
                        val active = plugin in activePlugins
                        FilterChip(
                            selected = active,
                            onClick = { viewModel.toggleSmpPlugin(selectedSmp, plugin) },
                            label = { Text(plugin) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = vc.neonEmerald.copy(alpha = 0.2f),
                                selectedLabelColor = vc.neonEmerald
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("WORLD BACKUPS", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = { viewModel.createSmpBackup(selectedSmp) },
                        colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("smp_backup_button")
                    ) {
                        Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Snapshot")
                    }
                }

                Spacer(Modifier.height(8.dp))
                if (backups.isEmpty()) {
                    Text(
                        "No backups! One bad TNT grief and your whole SMP is gone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = vc.roastCrimson
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        backups.forEach { b ->
                            Surface(
                                color = vc.panelSurface,
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, vc.borderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.label, style = MaterialTheme.typography.titleSmall)
                                        Text("${b.createdAt} • ${b.sizeMb} MB", style = MaterialTheme.typography.labelSmall, color = vc.textMuted)
                                    }
                                    IconButton(
                                        onClick = { viewModel.restoreSmpBackup(selectedSmp, b) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Restore, contentDescription = "Restore backup", tint = vc.neonEmerald)
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteSmpBackup(selectedSmp, b.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete backup", tint = vc.roastCrimson)
                                    }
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
private fun AddQuickServerDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Int, String) -> Unit
) {
    val vc = LocalVelocityColors.current
    var name by remember { mutableStateOf("") }
    var ip by remember { mutableStateOf("") }
    var portStr by remember { mutableStateOf("19132") }
    var motd by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = vc.cardElevated,
        title = { Text("Add Bedrock Server") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Server Name") }, singleLine = true)
                OutlinedTextField(value = ip, onValueChange = { ip = it }, label = { Text("Server IP / Host") }, singleLine = true)
                OutlinedTextField(value = portStr, onValueChange = { portStr = it }, label = { Text("Port (default 19132)") }, singleLine = true)
                OutlinedTextField(value = motd, onValueChange = { motd = it }, label = { Text("Mode / Notes") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onAdd(name, ip, portStr.toIntOrNull() ?: 19132, motd) }) {
                Text("Save IP")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CreateSmpDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, Int, String) -> Unit
) {
    val vc = LocalVelocityColors.current
    var name by remember { mutableStateOf("") }
    var version by remember { mutableStateOf(VelocityCatalogData.bedrockVersions.first()) }
    var maxPlayers by remember { mutableFloatStateOf(20f) }
    var motd by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = vc.cardElevated,
        title = { Text("Deploy Custom Bedrock SMP") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("SMP Name") }, singleLine = true)
                OutlinedTextField(value = motd, onValueChange = { motd = it }, label = { Text("MOTD") }, singleLine = true)
                Text("Bedrock Version: $version", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VelocityCatalogData.bedrockVersions) { v ->
                        FilterChip(selected = version == v, onClick = { version = v }, label = { Text(v) })
                    }
                }
                Text("Slot Limit: ${maxPlayers.roundToInt()} players", style = MaterialTheme.typography.labelLarge)
                Slider(value = maxPlayers, onValueChange = { maxPlayers = it }, valueRange = 2f..100f)
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(name, version, maxPlayers.roundToInt(), motd) }) {
                Text("Deploy SMP")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
