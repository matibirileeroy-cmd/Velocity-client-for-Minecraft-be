package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.VelocityCatalogData
import com.example.ui.components.StatusPill
import com.example.ui.screens.BlockbenchWorkspaceScreen
import com.example.ui.screens.LaunchHudScreen
import com.example.ui.screens.ModsPacksScreen
import com.example.ui.screens.ModulesScreen
import com.example.ui.screens.ServersSmpScreen
import com.example.ui.screens.ShadersReplayStudioScreen
import com.example.ui.theme.LocalVelocityColors
import com.example.viewmodel.UtilitiesSubTab
import com.example.viewmodel.VelocityTab
import com.example.viewmodel.VelocityUiState
import com.example.viewmodel.VelocityViewModel

private data class NavDestinationMeta(
    val tab: VelocityTab,
    val shortLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val railItems = listOf(
    NavDestinationMeta(VelocityTab.HUD, "HUD", Icons.Filled.RocketLaunch, Icons.Outlined.RocketLaunch),
    NavDestinationMeta(VelocityTab.MODULES, "Modules", Icons.Filled.Tune, Icons.Outlined.Tune),
    NavDestinationMeta(VelocityTab.MODS, "Mods", Icons.Filled.Extension, Icons.Outlined.Extension),
    NavDestinationMeta(VelocityTab.BLOCKBENCH, "3D", Icons.Filled.ViewInAr, Icons.Outlined.ViewInAr),
    NavDestinationMeta(VelocityTab.SERVERS, "Servers", Icons.Filled.Dns, Icons.Outlined.Dns),
    NavDestinationMeta(VelocityTab.UTILITIES, "Shaders", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
)

@Composable
fun VelocityApp(
    viewModel: VelocityViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val vc = LocalVelocityColors.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusToast) {
        val msg = state.statusToast
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    if (state.activeTab != VelocityTab.HUD) {
        BackHandler {
            viewModel.selectTab(VelocityTab.HUD)
        }
    }

    val tryOpenMinecraft: () -> Boolean = {
        val pm = context.packageManager
        val launchIntent = pm.getLaunchIntentForPackage("com.mojang.minecraftpe")
        if (launchIntent != null) {
            context.startActivity(launchIntent)
            true
        } else {
            val uriIntent = Intent(Intent.ACTION_VIEW, Uri.parse("minecraft://"))
            val resolved = uriIntent.resolveActivity(pm) != null
            if (resolved) {
                context.startActivity(uriIntent)
                true
            } else {
                false
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(vc.voidBg)
    ) {
        val isWideScreen = maxWidth >= 640.dp

        Scaffold(
            containerColor = vc.voidBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Persistent Left Navigation Rail (Dark Charcoal + Vibrant Orange)
                NavigationRail(
                    containerColor = vc.panelSurface,
                    modifier = Modifier
                        .width(68.dp)
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .border(width = 1.dp, color = vc.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Brand Emblem
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(vc.accentOrange, vc.emberOrange)
                                    )
                                )
                                .clickable { viewModel.selectTab(VelocityTab.HUD) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "V",
                                style = MaterialTheme.typography.titleLarge,
                                color = vc.voidBg,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.height(6.dp))

                        railItems.forEach { item ->
                            val selected = state.activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = vc.accentOrange,
                                    selectedTextColor = vc.accentOrange,
                                    indicatorColor = vc.accentOrange.copy(alpha = 0.18f),
                                    unselectedIconColor = vc.textMuted,
                                    unselectedTextColor = vc.textMuted
                                ),
                                modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }

                // Main Client Content + Top Character Preview Banner
                Column(modifier = Modifier.fillMaxSize()) {
                    TopCharacterPreviewBanner(
                        state = state,
                        onTogglePreview = viewModel::toggleCharacterBackView,
                        onOpenSkinStudio = {
                            viewModel.selectTab(VelocityTab.UTILITIES)
                            viewModel.setUtilitiesSubTab(UtilitiesSubTab.SKIN_STUDIO)
                        },
                        onQuickLaunch = { viewModel.triggerClientLaunch(tryOpenMinecraft) }
                    )

                    Box(modifier = Modifier.fillMaxSize()) {
                        when (state.activeTab) {
                            VelocityTab.HUD -> LaunchHudScreen(
                                state = state,
                                viewModel = viewModel,
                                isWideScreen = isWideScreen,
                                onLaunchClient = { viewModel.triggerClientLaunch(tryOpenMinecraft) }
                            )
                            VelocityTab.MODULES -> ModulesScreen(
                                state = state,
                                viewModel = viewModel,
                                isWideScreen = isWideScreen
                            )
                            VelocityTab.MODS -> ModsPacksScreen(
                                state = state,
                                viewModel = viewModel
                            )
                            VelocityTab.BLOCKBENCH -> BlockbenchWorkspaceScreen(
                                state = state,
                                viewModel = viewModel,
                                isWideScreen = isWideScreen
                            )
                            VelocityTab.SERVERS -> ServersSmpScreen(
                                state = state,
                                viewModel = viewModel,
                                isWideScreen = isWideScreen
                            )
                            VelocityTab.UTILITIES -> ShadersReplayStudioScreen(
                                state = state,
                                viewModel = viewModel,
                                isWideScreen = isWideScreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopCharacterPreviewBanner(
    state: VelocityUiState,
    onTogglePreview: () -> Unit,
    onOpenSkinStudio: () -> Unit,
    onQuickLaunch: () -> Unit
) {
    val vc = LocalVelocityColors.current
    val skin = VelocityCatalogData.skinArchetypes.firstOrNull { it.id == state.selectedSkinId }
        ?: VelocityCatalogData.skinArchetypes.first()
    val cape = VelocityCatalogData.capeDesigns.firstOrNull { it.id == state.selectedCapeId }
        ?: VelocityCatalogData.capeDesigns.first()

    val infinite = rememberInfiniteTransition(label = "banner_char")
    val bob by infinite.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
        label = "bob"
    )

    Surface(
        color = vc.panelSurface,
        border = BorderStroke(1.dp, vc.borderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("top_character_preview_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_charcoal_orange_banner_1796914802738),
                contentDescription = "Dark charcoal and vibrant orange arena banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                vc.voidBg.copy(alpha = 0.90f),
                                vc.panelSurface.copy(alpha = 0.72f),
                                vc.voidBg.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Interactive Character & Cape Mini Avatar Preview
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(vc.voidBg.copy(alpha = 0.85f))
                        .border(1.5.dp, vc.accentOrange.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                        .clickable { onTogglePreview() }
                        .testTag("banner_character_avatar"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(54.dp)) {
                        val cx = size.width / 2f
                        val yOff = bob
                        val primary = Color(skin.primaryHex)
                        val accent = Color(skin.secondaryHex)
                        val visor = Color(skin.visorHex)
                        val capeCol = Color(state.capeTintHex)

                        if (state.showCapeBackView) {
                            drawRect(
                                color = capeCol.copy(alpha = 0.88f),
                                topLeft = Offset(cx - 12f, 20f + yOff),
                                size = Size(24f, 30f)
                            )
                        }
                        // Head
                        drawRect(primary, Offset(cx - 9f, 5f + yOff), Size(18f, 18f))
                        if (!state.showCapeBackView) {
                            drawRect(visor, Offset(cx - 6f, 11f + yOff), Size(12f, 3.5f))
                        }
                        // Torso
                        drawRect(primary, Offset(cx - 10f, 24f + yOff), Size(20f, 22f))
                        drawRect(accent, Offset(cx - 5f, 28f + yOff), Size(10f, 12f))
                        // Arms
                        drawRect(accent.copy(alpha = 0.85f), Offset(cx - 16f, 24f + yOff), Size(5f, 20f))
                        drawRect(accent.copy(alpha = 0.85f), Offset(cx + 11f, 24f + yOff), Size(5f, 20f))
                    }
                }

                // Player & Client Info
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenSkinStudio() },
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "KairoSweats",
                            style = MaterialTheme.typography.titleMedium,
                            color = vc.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        StatusPill(
                            text = "MC ${state.config.pvpVisuals.targetMcVersion}",
                            color = vc.accentOrange
                        )
                    }
                    Text(
                        text = "${skin.name} • ${cape.name} • ${state.activeTab.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = vc.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill("${state.telemetry.fps} FPS", vc.neonEmerald)
                        StatusPill("${state.telemetry.pingMs} ms", vc.neonCyan)
                        if (state.replayState.autoRecordEnabled) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(vc.roastCrimson)
                                )
                                Text("REC", style = MaterialTheme.typography.labelSmall, color = vc.roastCrimson)
                            }
                        }
                    }
                }

                // Quick Play/Arm CTA
                Surface(
                    color = vc.accentOrange,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(enabled = !state.isLaunching) { onQuickLaunch() }
                        .testTag("banner_quick_launch")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Launch Client",
                            tint = vc.voidBg,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (state.isLaunching) "..." else "PLAY",
                            style = MaterialTheme.typography.labelLarge,
                            color = vc.voidBg
                        )
                    }
                }
            }
        }
    }
}
