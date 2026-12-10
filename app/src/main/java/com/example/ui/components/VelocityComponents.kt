package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArmorSlotStatus
import com.example.data.CrosshairBehavior
import com.example.data.CrosshairOutline
import com.example.data.CrosshairSettings
import com.example.data.CrosshairShape
import com.example.data.CrosshairTargetType
import com.example.data.PotionEffectStatus
import com.example.data.VelocityConfig
import com.example.ui.theme.LocalVelocityColors
import com.example.viewmodel.LiveTelemetry
import kotlin.math.roundToInt

@Composable
fun VelocityPanelCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val vc = LocalVelocityColors.current
    Surface(
        modifier = modifier,
        color = vc.cardElevated,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = 1.dp,
            color = accentColor?.copy(alpha = 0.48f) ?: vc.borderSubtle
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun VelocityRoastBanner(
    text: String,
    modifier: Modifier = Modifier,
    isWarning: Boolean = false
) {
    val vc = LocalVelocityColors.current
    val tone = if (isWarning) vc.roastCrimson else vc.accentOrange
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = tone.copy(alpha = 0.10f),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, tone.copy(alpha = 0.42f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = "Velocity client status",
                tint = tone,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                color = vc.textPrimary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ColorSwatchRow(
    selectedHex: Long,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val vc = LocalVelocityColors.current
    val swatches = listOf(
        0xFFFF6B1AL to "Vibrant Orange",
        0xFF22D3EEL to "Cyan",
        0xFF10E88AL to "Emerald",
        0xFFFF455EL to "Crimson",
        0xFFFFB800L to "Amber",
        0xFFA78BFAL to "Violet",
        0xFFFFFFFFL to "Ice White"
    )
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        swatches.forEach { (hex, label) ->
            val selected = hex == selectedHex
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { onSelect(hex) }
                    .semantics { contentDescription = "Select $label color" },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (selected) 28.dp else 22.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) vc.textPrimary else vc.borderSubtle,
                            shape = CircleShape
                        )
                )
            }
        }
    }
}

@Composable
fun CrosshairGlyph(
    settings: CrosshairSettings,
    isLocked: Boolean,
    modifier: Modifier = Modifier
) {
    val sizeDp = settings.sizeDp.dp
    val mainColor = Color(settings.colorHex)
    val scalePulse = if (isLocked && settings.behavior == CrosshairBehavior.DYNAMIC_LOCK) 1.15f else 1.0f

    Canvas(modifier = modifier.size(sizeDp * 1.6f)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val arm = (size.minDimension / 2f) * 0.72f * scalePulse
        val gap = if (isLocked && settings.behavior == CrosshairBehavior.DYNAMIC_LOCK) {
            (settings.gapDp * 0.65f)
        } else {
            settings.gapDp
        }
        val strokeW = settings.thicknessDp.coerceIn(1.2f, 6f)

        if (!settings.enabled) {
            val arrowColor = Color(0xFFB0B8C5)
            drawLine(Color.Black, Offset(cx - 2f, cy - 2f), Offset(cx - 2f, cy + 18f), strokeWidth = 5f)
            drawLine(Color.Black, Offset(cx - 2f, cy - 2f), Offset(cx + 12f, cy + 12f), strokeWidth = 5f)
            drawLine(arrowColor, Offset(cx - 2f, cy - 2f), Offset(cx - 2f, cy + 18f), strokeWidth = 2.5f)
            drawLine(arrowColor, Offset(cx - 2f, cy - 2f), Offset(cx + 12f, cy + 12f), strokeWidth = 2.5f)
            return@Canvas
        }

        fun drawShape(color: Color, w: Float) {
            when (settings.shape) {
                CrosshairShape.PLUS -> {
                    drawLine(color, Offset(cx - arm, cy), Offset(cx - gap, cy), strokeWidth = w)
                    drawLine(color, Offset(cx + gap, cy), Offset(cx + arm, cy), strokeWidth = w)
                    drawLine(color, Offset(cx, cy - arm), Offset(cx, cy - gap), strokeWidth = w)
                    drawLine(color, Offset(cx, cy + gap), Offset(cx, cy + arm), strokeWidth = w)
                }
                CrosshairShape.T_CROSS -> {
                    drawLine(color, Offset(cx - arm, cy), Offset(cx - gap, cy), strokeWidth = w)
                    drawLine(color, Offset(cx + gap, cy), Offset(cx + arm, cy), strokeWidth = w)
                    drawLine(color, Offset(cx, cy + gap), Offset(cx, cy + arm), strokeWidth = w)
                }
                CrosshairShape.CIRCLE_CROSS -> {
                    drawCircle(color, radius = arm * 0.85f, center = Offset(cx, cy), style = Stroke(width = w))
                    drawLine(color, Offset(cx - arm * 0.55f, cy), Offset(cx + arm * 0.55f, cy), strokeWidth = w * 0.8f)
                    drawLine(color, Offset(cx, cy - arm * 0.55f), Offset(cx, cy + arm * 0.55f), strokeWidth = w * 0.8f)
                }
                CrosshairShape.CHEVRON -> {
                    drawLine(color, Offset(cx - arm * 0.75f, cy + arm * 0.45f), Offset(cx, cy - arm * 0.25f), strokeWidth = w)
                    drawLine(color, Offset(cx + arm * 0.75f, cy + arm * 0.45f), Offset(cx, cy - arm * 0.25f), strokeWidth = w)
                }
                CrosshairShape.DOT -> {
                    drawCircle(color, radius = (w * 1.35f).coerceAtLeast(3.5f), center = Offset(cx, cy))
                }
            }
        }

        when (settings.outline) {
            CrosshairOutline.CRISP_BLACK -> drawShape(Color.Black, strokeW + 3.0f)
            CrosshairOutline.NEON_GLOW -> drawCircle(
                color = mainColor.copy(alpha = 0.28f),
                radius = arm * 1.1f,
                center = Offset(cx, cy)
            )
            CrosshairOutline.DOUBLE_STROKE -> {
                drawShape(Color.Black, strokeW + 3.8f)
                drawCircle(
                    color = mainColor.copy(alpha = 0.55f),
                    radius = arm * 0.92f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.6f)
                )
            }
            CrosshairOutline.NONE -> Unit
        }

        drawShape(mainColor, strokeW)
        if (settings.shape != CrosshairShape.DOT) {
            drawCircle(mainColor, radius = (strokeW * 0.52f).coerceAtLeast(1.8f), center = Offset(cx, cy))
        }
    }
}

@Composable
fun LiveHudSandboxOverlay(
    config: VelocityConfig,
    telemetry: LiveTelemetry,
    sandboxTarget: CrosshairTargetType,
    hurtFlashPulseId: Int,
    zoomPreviewActive: Boolean,
    onSelectTarget: (CrosshairTargetType) -> Unit,
    onTapArena: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vc = LocalVelocityColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "sandbox_chroma")
    val chromaHue by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hue"
    )
    val outlineColor = if (config.pvpVisuals.blockOutlineChroma) {
        Color.hsv(chromaHue, 0.9f, 1.0f)
    } else {
        Color(config.pvpVisuals.blockOutlineColorHex)
    }
    val overlayColor = Color(config.pvpVisuals.blockOverlayColorHex)

    val hurtAlpha = remember { Animatable(0f) }
    LaunchedEffect(hurtFlashPulseId) {
        if (hurtFlashPulseId > 0 && config.pvpVisuals.hurtColorEnabled) {
            hurtAlpha.snapTo(config.pvpVisuals.hurtFlashIntensity)
            hurtAlpha.animateTo(0f, animationSpec = tween(550))
        }
    }

    var cursorNormX by remember { mutableStateOf(0.50f) }
    var cursorNormY by remember { mutableStateOf(0.48f) }
    var prevCursorX by remember { mutableStateOf(0.50f) }
    var prevCursorY by remember { mutableStateOf(0.48f) }

    val targetZones = remember {
        listOf(
            Triple(CrosshairTargetType.CHEST_SLOT, Offset(0.24f, 0.30f), "Chest Slot"),
            Triple(CrosshairTargetType.PLAYER, Offset(0.76f, 0.32f), "Enemy"),
            Triple(CrosshairTargetType.VILLAGER, Offset(0.76f, 0.68f), "Villager")
        )
    }

    val density = LocalDensity.current
    val zoomScale = if (zoomPreviewActive && config.pvpVisuals.zoomEnabled) {
        (70f / config.pvpVisuals.zoomFov.coerceIn(15, 70)).coerceIn(1.1f, 2.0f)
    } else 1.0f

    Column(modifier = modifier) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(276.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(
                    Brush.verticalGradient(
                        colors = if (config.pvpVisuals.fullbrightEnabled) {
                            listOf(Color(0xFF1A1E26), Color(0xFF101318))
                        } else {
                            listOf(Color(0xFF090A0D), Color(0xFF050608))
                        }
                    )
                )
                .border(1.dp, vc.borderSubtle, MaterialTheme.shapes.medium)
                .testTag("hud_live_sandbox")
                .pointerInput(config.crosshair.behavior, config.crosshair.enabled) {
                    detectTapGestures { offset ->
                        onTapArena()
                        prevCursorX = cursorNormX
                        prevCursorY = cursorNormY
                        val nx = (offset.x / size.width).coerceIn(0.08f, 0.92f)
                        val ny = (offset.y / size.height).coerceIn(0.12f, 0.88f)
                        cursorNormX = nx
                        cursorNormY = ny
                        val nearest = targetZones.minByOrNull { (_, pos, _) ->
                            val dx = pos.x - nx
                            val dy = pos.y - ny
                            dx * dx + dy * dy
                        }
                        if (nearest != null) {
                            val distSq = (nearest.second.x - nx) * (nearest.second.x - nx) +
                                (nearest.second.y - ny) * (nearest.second.y - ny)
                            if (distSq < 0.045f) {
                                onSelectTarget(nearest.first)
                                if (config.crosshair.enabled && config.crosshair.behavior == CrosshairBehavior.DYNAMIC_LOCK) {
                                    cursorNormX = nearest.second.x
                                    cursorNormY = nearest.second.y
                                }
                            } else {
                                onSelectTarget(CrosshairTargetType.EMPTY)
                            }
                        }
                    }
                }
                .pointerInput(config.crosshair.behavior, config.crosshair.enabled) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        prevCursorX = cursorNormX
                        prevCursorY = cursorNormY
                        val nx = (change.position.x / size.width).coerceIn(0.06f, 0.94f)
                        val ny = (change.position.y / size.height).coerceIn(0.10f, 0.90f)
                        val nearest = targetZones.minByOrNull { (_, pos, _) ->
                            val dx = pos.x - nx
                            val dy = pos.y - ny
                            dx * dx + dy * dy
                        }
                        if (nearest != null) {
                            val dx = nearest.second.x - nx
                            val dy = nearest.second.y - ny
                            if (dx * dx + dy * dy < 0.025f) {
                                onSelectTarget(nearest.first)
                                if (config.crosshair.enabled && config.crosshair.behavior == CrosshairBehavior.DYNAMIC_LOCK) {
                                    cursorNormX = nearest.second.x
                                    cursorNormY = nearest.second.y
                                } else {
                                    cursorNormX = nx
                                    cursorNormY = ny
                                }
                            } else {
                                onSelectTarget(CrosshairTargetType.EMPTY)
                                cursorNormX = nx
                                cursorNormY = ny
                            }
                        }
                    }
                }
        ) {
            val boxW = maxWidth
            val boxH = maxHeight

            // Arena Grid + Isometric 3D Block (3D Outline + 3D Overlay) + Hitbox Reach + Motion Blur
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 34f
                var x = 0f
                while (x < size.width) {
                    drawLine(
                        color = Color.White.copy(alpha = if (config.pvpVisuals.fullbrightEnabled) 0.05f else 0.02f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = Color.White.copy(alpha = if (config.pvpVisuals.fullbrightEnabled) 0.05f else 0.02f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                    y += step
                }

                // Motion Blur ghost trail
                if (config.pvpVisuals.motionBlurEnabled) {
                    val blurAlpha = (config.pvpVisuals.motionBlurIntensity * 0.35f).coerceIn(0.05f, 0.4f)
                    val curPt = Offset(cursorNormX * size.width, cursorNormY * size.height)
                    val prevPt = Offset(prevCursorX * size.width, prevCursorY * size.height)
                    for (stepIdx in 1..4) {
                        val t = stepIdx / 5f
                        val gx = prevPt.x + (curPt.x - prevPt.x) * t
                        val gy = prevPt.y + (curPt.y - prevPt.y) * t
                        drawCircle(
                            color = vc.accentOrange.copy(alpha = blurAlpha * (1f - t)),
                            radius = 12f * zoomScale,
                            center = Offset(gx, gy)
                        )
                    }
                }

                // Center Isometric 3D Block (3D Block Outline & 3D Block Overlay)
                drawIsometricTargetBlock(
                    center = Offset(size.width * 0.50f, size.height * 0.52f),
                    radius = 28f * zoomScale,
                    show3dOverlay = config.pvpVisuals.blockOverlay3dEnabled,
                    overlayColor = overlayColor.copy(alpha = config.pvpVisuals.blockOverlayOpacity),
                    showOutline = config.pvpVisuals.blockOutlineEnabled,
                    show3dOutline = config.pvpVisuals.blockOutline3dEnabled,
                    outlineColor = outlineColor,
                    outlineStroke = config.pvpVisuals.blockOutlineThickness.coerceIn(1.5f, 6f)
                )

                // Target Zones (Hitbox & Reach ring)
                targetZones.forEach { (type, pos, _) ->
                    val cx = pos.x * size.width
                    val cy = pos.y * size.height
                    val isLocked = sandboxTarget == type
                    val boxSize = 44f * zoomScale
                    val topLeft = Offset(cx - boxSize / 2f, cy - boxSize / 2f)

                    if (type == CrosshairTargetType.PLAYER) {
                        if (hurtAlpha.value > 0.02f) {
                            drawRect(
                                color = Color(config.pvpVisuals.hurtColorHex).copy(alpha = hurtAlpha.value),
                                topLeft = topLeft,
                                size = Size(boxSize, boxSize)
                            )
                        }
                        if (config.pvpVisuals.hitboxesReachEnabled) {
                            drawRect(
                                color = if (isLocked) vc.accentOrange else vc.neonEmerald.copy(alpha = 0.65f),
                                topLeft = Offset(topLeft.x - 5f, topLeft.y - 5f),
                                size = Size(boxSize + 10f, boxSize + 10f),
                                style = Stroke(width = if (isLocked) 2.6f else 1.5f)
                            )
                            drawCircle(
                                color = vc.accentOrange.copy(alpha = 0.25f),
                                radius = boxSize * 0.9f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.4f)
                            )
                        }
                    } else {
                        drawRect(
                            color = if (isLocked) vc.accentOrange.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                            topLeft = topLeft,
                            size = Size(boxSize, boxSize),
                            style = Stroke(width = 1.5f)
                        )
                    }
                }
            }

            // Target labels
            targetZones.forEach { (type, pos, label) ->
                val locked = sandboxTarget == type
                val xDp = boxW * pos.x - 26.dp
                val yDp = boxH * pos.y + 18.dp
                Text(
                    text = label,
                    color = if (locked) vc.accentOrange else vc.textMuted,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.offset(x = xDp, y = yDp)
                )
            }

            // Top-left Telemetry Chips (FPS / Ping / CPS / Coords)
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (config.pvpVisuals.fpsCounterEnabled) {
                        HudMiniChip("${telemetry.fps} FPS", vc.neonEmerald)
                    }
                    if (config.pvpVisuals.pingCounterEnabled) {
                        HudMiniChip("${telemetry.pingMs} ms", vc.neonCyan)
                    }
                    if (config.pvpVisuals.cpsCounterEnabled) {
                        HudMiniChip("${telemetry.cps} CPS", vc.accentOrange)
                    }
                }
                if (config.pvpVisuals.coordsCounterEnabled) {
                    val nether = if (config.pvpVisuals.showNetherCoords) {
                        " (N ${telemetry.coordX / 8}, ${telemetry.coordZ / 8})"
                    } else ""
                    HudMiniChip(
                        "${telemetry.coordX}, ${telemetry.coordY}, ${telemetry.coordZ} ${telemetry.facingDir}$nether",
                        vc.textPrimary
                    )
                }
                if (config.pvpVisuals.potionEffectsEnabled) {
                    PotionEffectsHudWidget(effects = telemetry.potionEffects.take(3))
                }
            }

            // Top-right Voice Activity + Zoom + Armor Status
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (config.voice.enabled && config.voice.overlayEnabled) {
                    Surface(
                        color = vc.voidBg.copy(alpha = 0.80f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, vc.borderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    config.voice.deafened -> Icons.Filled.VolumeOff
                                    config.voice.muted -> Icons.Filled.MicOff
                                    else -> Icons.Filled.GraphicEq
                                },
                                contentDescription = "Proximity Voice status",
                                tint = if (config.voice.muted || config.voice.deafened) vc.roastCrimson else vc.neonEmerald,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = when {
                                    config.voice.deafened -> "DEAF"
                                    config.voice.muted -> "MUTED"
                                    else -> "VOIP ${config.voice.proximityRadiusBlocks}m"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = vc.textPrimary
                            )
                        }
                    }
                }
                if (config.pvpVisuals.zoomEnabled) {
                    HudMiniChip(
                        text = if (zoomPreviewActive) "ZOOMING ${config.pvpVisuals.zoomFov}°" else "ZOOM ${config.pvpVisuals.zoomFov}°",
                        accent = if (zoomPreviewActive) vc.accentOrange else vc.pulseViolet
                    )
                }
                if (config.pvpVisuals.armorStatusEnabled) {
                    ArmorStatusHudWidget(slots = telemetry.armorSlots)
                }
            }

            // Keystrokes overlay positioned dynamically
            if (config.keystrokes.enabled) {
                val ksX = (boxW * config.keystrokes.posXFraction).coerceIn(6.dp, boxW - 104.dp)
                val ksY = (boxH * config.keystrokes.posYFraction).coerceIn(36.dp, boxH - 86.dp)
                KeystrokesWidget(
                    cps = telemetry.cps,
                    showCps = config.keystrokes.showCpsInKeys,
                    showSpace = config.keystrokes.showSpaceBar,
                    sprintActive = config.pvpVisuals.toggleSprintEnabled,
                    modifier = Modifier
                        .offset(x = ksX, y = ksY)
                        .scale(config.keystrokes.scale)
                )
            }

            // Bottom-right Movement + Bridger Angle + Motion Blur badge
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (config.pvpVisuals.motionBlurEnabled) {
                    HudMiniChip("BLUR ${(config.pvpVisuals.motionBlurIntensity * 100).roundToInt()}%", vc.emberOrange)
                }
                if (config.pvpVisuals.toggleSprintEnabled) {
                    HudMiniChip("SPRINT", vc.neonEmerald)
                }
                if (config.pvpVisuals.bridgerHelperEnabled) {
                    HudMiniChip("${telemetry.bridgeYawDeg}°/${telemetry.bridgePitchDeg}°", vc.neonCyan)
                }
            }

            // Movable Crosshair Cursor
            val glyphHalfPx = with(density) { (config.crosshair.sizeDp.dp * 0.8f).toPx() }
            Box(
                modifier = Modifier.offset {
                    val px = (boxW.toPx() * cursorNormX - glyphHalfPx).roundToInt()
                    val py = (boxH.toPx() * cursorNormY - glyphHalfPx).roundToInt()
                    IntOffset(px, py)
                }
            ) {
                CrosshairGlyph(
                    settings = config.crosshair,
                    isLocked = sandboxTarget != CrosshairTargetType.EMPTY
                )
            }

            // Zoom Scope Vignette
            if (zoomPreviewActive && config.pvpVisuals.zoomEnabled) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(3.dp, vc.accentOrange.copy(alpha = 0.75f), MaterialTheme.shapes.medium)
                )
            }

            // Hurt Color Screen Flash Vignette
            if (hurtAlpha.value > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(config.pvpVisuals.hurtColorHex).copy(alpha = hurtAlpha.value * 0.42f))
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val lockText = if (!config.crosshair.enabled) {
                "Custom Crosshair OFF — default pointer active."
            } else if (sandboxTarget == CrosshairTargetType.EMPTY) {
                "Tap or drag arena above to test Crosshair, 3D Block Overlay, Blur & CPS."
            } else {
                "LOCKED: ${sandboxTarget.label} • ${config.crosshair.shape.label}"
            }
            Text(
                text = lockText,
                style = MaterialTheme.typography.labelMedium,
                color = if (!config.crosshair.enabled) vc.roastCrimson else vc.accentOrange,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (config.pvpVisuals.hitboxesReachEnabled) {
                Spacer(modifier = Modifier.width(8.dp))
                HudMiniChip("REACH ${telemetry.reachBlocks}b", vc.neonEmerald)
            }
        }
    }
}

private fun DrawScope.drawIsometricTargetBlock(
    center: Offset,
    radius: Float,
    show3dOverlay: Boolean,
    overlayColor: Color,
    showOutline: Boolean,
    show3dOutline: Boolean,
    outlineColor: Color,
    outlineStroke: Float
) {
    val dx = radius * 0.866f
    val dy = radius * 0.5f

    val top = Offset(center.x, center.y - radius)
    val topRight = Offset(center.x + dx, center.y - dy)
    val bottomRight = Offset(center.x + dx, center.y + dy)
    val bottom = Offset(center.x, center.y + radius)
    val bottomLeft = Offset(center.x - dx, center.y + dy)
    val topLeft = Offset(center.x - dx, center.y - dy)

    val topFace = Path().apply {
        moveTo(top.x, top.y)
        lineTo(topRight.x, topRight.y)
        lineTo(center.x, center.y)
        lineTo(topLeft.x, topLeft.y)
        close()
    }
    val leftFace = Path().apply {
        moveTo(topLeft.x, topLeft.y)
        lineTo(center.x, center.y)
        lineTo(bottom.x, bottom.y)
        lineTo(bottomLeft.x, bottomLeft.y)
        close()
    }
    val rightFace = Path().apply {
        moveTo(center.x, center.y)
        lineTo(topRight.x, topRight.y)
        lineTo(bottomRight.x, bottomRight.y)
        lineTo(bottom.x, bottom.y)
        close()
    }

    // Base charcoal voxel block shading
    drawPath(topFace, Color(0xFF3A414F))
    drawPath(leftFace, Color(0xFF282D37))
    drawPath(rightFace, Color(0xFF1E222A))

    if (show3dOverlay) {
        drawPath(topFace, overlayColor.copy(alpha = (overlayColor.alpha * 1.15f).coerceAtMost(0.85f)))
        drawPath(leftFace, overlayColor.copy(alpha = overlayColor.alpha * 0.85f))
        drawPath(rightFace, overlayColor.copy(alpha = overlayColor.alpha * 0.65f))
    }

    if (showOutline) {
        if (show3dOutline) {
            val edges = listOf(
                top to topRight, topRight to bottomRight, bottomRight to bottom,
                bottom to bottomLeft, bottomLeft to topLeft, topLeft to top,
                topLeft to center, topRight to center, center to bottom
            )
            edges.forEach { (a, b) ->
                drawLine(outlineColor, a, b, strokeWidth = outlineStroke)
            }
        } else {
            drawRect(
                color = outlineColor,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = outlineStroke)
            )
        }
    }
}

@Composable
private fun ArmorStatusHudWidget(slots: List<ArmorSlotStatus>) {
    val vc = LocalVelocityColors.current
    Surface(
        color = vc.voidBg.copy(alpha = 0.78f),
        shape = RoundedCornerShape(7.dp),
        border = BorderStroke(1.dp, vc.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            slots.forEach { slot ->
                val pct = ((slot.durability.toFloat() / slot.maxDurability) * 100).roundToInt()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = slot.slotName,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        color = Color(slot.accentHex)
                    )
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        color = vc.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun PotionEffectsHudWidget(effects: List<PotionEffectStatus>) {
    val vc = LocalVelocityColors.current
    Surface(
        color = vc.voidBg.copy(alpha = 0.78f),
        shape = RoundedCornerShape(7.dp),
        border = BorderStroke(1.dp, vc.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            effects.forEach { eff ->
                val mins = eff.remainingSeconds / 60
                val secs = eff.remainingSeconds % 60
                Text(
                    text = "${eff.name} %d:%02d".format(mins, secs),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.sp,
                    color = Color(eff.accentHex)
                )
            }
        }
    }
}

@Composable
private fun HudMiniChip(text: String, accent: Color) {
    val vc = LocalVelocityColors.current
    Surface(
        color = vc.voidBg.copy(alpha = 0.80f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.48f))
    ) {
        Text(
            text = text,
            color = accent,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun KeystrokesWidget(
    cps: Int,
    showCps: Boolean,
    showSpace: Boolean,
    sprintActive: Boolean,
    modifier: Modifier = Modifier
) {
    val vc = LocalVelocityColors.current
    val keyBg = vc.voidBg.copy(alpha = 0.82f)
    val wColor by animateColorAsState(
        targetValue = if (sprintActive) vc.accentOrange.copy(alpha = 0.28f) else keyBg,
        label = "key_w"
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        KeyBox("W", wColor, vc.accentOrange, Modifier.size(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            KeyBox("A", keyBg, vc.textPrimary, Modifier.size(24.dp))
            KeyBox("S", keyBg, vc.textPrimary, Modifier.size(24.dp))
            KeyBox("D", keyBg, vc.textPrimary, Modifier.size(24.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            KeyBox(if (showCps) "LMB $cps" else "LMB", keyBg, vc.accentOrange, Modifier.width(37.dp).height(18.dp))
            KeyBox("RMB", keyBg, vc.textMuted, Modifier.width(37.dp).height(18.dp))
        }
        if (showSpace) {
            KeyBox("SPACE", keyBg, vc.textPrimary, Modifier.width(76.dp).height(14.dp))
        }
    }
}

@Composable
private fun KeyBox(
    label: String,
    bg: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val vc = LocalVelocityColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .border(1.dp, vc.borderSubtle, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
