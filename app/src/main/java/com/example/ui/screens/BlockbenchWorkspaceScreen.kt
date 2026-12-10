package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.BlockbenchCube
import com.example.data.VelocityCatalogData
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.StatusPill
import com.example.ui.components.VelocityPanelCard
import com.example.ui.theme.LocalVelocityColors
import com.example.viewmodel.VelocityUiState
import com.example.viewmodel.VelocityViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BlockbenchWorkspaceScreen(
    state: VelocityUiState,
    viewModel: VelocityViewModel,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vc = LocalVelocityColors.current
    val bb = state.blockbench
    val selectedCube = bb.cubes.firstOrNull { it.id == bb.selectedCubeId }

    val saveGeoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            val json = viewModel.exportBlockbenchGeoJson()
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray())
                }
            }.onSuccess {
                viewModel.showToast("Saved Bedrock .geo.json model.")
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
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
                        Icon(Icons.Filled.ViewInAr, contentDescription = null, tint = vc.accentOrange)
                        Column {
                            Text("BLOCKBENCH 3D WORKSPACE", style = MaterialTheme.typography.titleMedium)
                            Text(bb.modelIdentifier, style = MaterialTheme.typography.labelSmall, color = vc.accentOrange)
                        }
                    }
                    StatusPill("${bb.cubes.size} CUBES", vc.neonEmerald)
                }

                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VelocityCatalogData.blockbenchTemplates) { tpl ->
                        FilterChip(
                            selected = bb.activeTemplateId == tpl.id,
                            onClick = { viewModel.selectBlockbenchTemplate(tpl.id) },
                            label = { Text(tpl.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = vc.accentOrange.copy(alpha = 0.22f),
                                selectedLabelColor = vc.accentOrange
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Interactive 3D Viewport
                Blockbench3DViewport(
                    cubes = bb.cubes,
                    selectedCubeId = bb.selectedCubeId,
                    yawDeg = bb.orbitYawDeg,
                    pitchDeg = bb.orbitPitchDeg,
                    zoom = bb.viewportZoom,
                    showGrid = bb.showGrid,
                    showWireframe = bb.showWireframe,
                    onOrbit = viewModel::rotateBlockbenchViewport
                )

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Drag viewport to orbit • Yaw ${bb.orbitYawDeg.roundToInt()}° Pitch ${bb.orbitPitchDeg.roundToInt()}°",
                        style = MaterialTheme.typography.labelSmall,
                        color = vc.textMuted,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = viewModel::toggleBlockbenchGrid,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.GridOn, contentDescription = "Toggle grid", modifier = Modifier.size(16.dp))
                        }
                        OutlinedButton(
                            onClick = viewModel::toggleBlockbenchWireframe,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (bb.showWireframe) "Wire ON" else "Wire OFF", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Text("Viewport Zoom: ${"%.2f".format(bb.viewportZoom)}x", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = bb.viewportZoom,
                    onValueChange = viewModel::setBlockbenchZoom,
                    valueRange = 0.6f..1.8f,
                    colors = SliderDefaults.colors(thumbColor = vc.accentOrange, activeTrackColor = vc.accentOrange)
                )
            }
        }

        // Cube Outliner & Transform Inspector
        item {
            VelocityPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("CUBE OUTLINER & UV", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = viewModel::addBlockbenchCube,
                            colors = ButtonDefaults.buttonColors(containerColor = vc.accentOrange, contentColor = vc.voidBg),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("blockbench_add_cube")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Cube")
                        }
                        OutlinedButton(
                            onClick = viewModel::duplicateSelectedCube,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.ContentPaste, contentDescription = "Duplicate cube", modifier = Modifier.size(16.dp))
                        }
                        IconButton(
                            onClick = viewModel::deleteSelectedCube,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete selected cube", tint = vc.roastCrimson)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    bb.cubes.forEach { cube ->
                        val isSel = cube.id == bb.selectedCubeId
                        Surface(
                            color = if (isSel) vc.accentOrange.copy(alpha = 0.14f) else vc.panelSurface,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, if (isSel) vc.accentOrange else vc.borderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectBlockbenchCube(cube.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color(cube.colorHex))
                                    )
                                    Column {
                                        Text(cube.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Pos(${cube.originX.roundToInt()},${cube.originY.roundToInt()},${cube.originZ.roundToInt()}) • Size(${cube.sizeX.roundToInt()}x${cube.sizeY.roundToInt()}x${cube.sizeZ.roundToInt()})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = vc.textMuted
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        viewModel.selectBlockbenchCube(cube.id)
                                        viewModel.updateSelectedCube { it.copy(visible = !it.visible) }
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (cube.visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = "Toggle cube visibility",
                                        tint = if (cube.visible) vc.neonEmerald else vc.textDim
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedCube != null) {
                    Spacer(Modifier.height(10.dp))
                    Text("Edit Selected: ${selectedCube.name}", style = MaterialTheme.typography.titleSmall, color = vc.accentOrange)
                    ColorSwatchRow(
                        selectedHex = selectedCube.colorHex,
                        onSelect = { hex -> viewModel.updateSelectedCube { it.copy(colorHex = hex) } }
                    )
                    Text("Origin X: ${"%.1f".format(selectedCube.originX)} • Y: ${"%.1f".format(selectedCube.originY)} • Z: ${"%.1f".format(selectedCube.originZ)}", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = selectedCube.originX,
                        onValueChange = { v -> viewModel.updateSelectedCube { it.copy(originX = v) } },
                        valueRange = -12f..12f
                    )
                    Slider(
                        value = selectedCube.originY,
                        onValueChange = { v -> viewModel.updateSelectedCube { it.copy(originY = v) } },
                        valueRange = -10f..14f
                    )
                    Text("Size W: ${"%.1f".format(selectedCube.sizeX)} • H: ${"%.1f".format(selectedCube.sizeY)}", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = selectedCube.sizeX,
                        onValueChange = { v -> viewModel.updateSelectedCube { it.copy(sizeX = v) } },
                        valueRange = 1f..14f
                    )
                    Slider(
                        value = selectedCube.sizeY,
                        onValueChange = { v -> viewModel.updateSelectedCube { it.copy(sizeY = v) } },
                        valueRange = 1f..14f
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.exportBlockbenchGeoJson() },
                        colors = ButtonDefaults.buttonColors(containerColor = vc.neonEmerald, contentColor = vc.voidBg),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("blockbench_generate_geo_button")
                    ) {
                        Text("Generate .geo.json")
                    }
                    OutlinedButton(
                        onClick = { saveGeoLauncher.launch("velocity_model.geo.json") },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = "Save .geo.json", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Export")
                    }
                }

                bb.lastExportedGeoJson?.let { geo ->
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bedrock Geometry Output", style = MaterialTheme.typography.labelMedium, color = vc.accentOrange)
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Bedrock geo.json", geo))
                                viewModel.showToast("Copied .geo.json to clipboard.")
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy geo.json", modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy")
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .background(vc.voidBg)
                            .padding(10.dp)
                    ) {
                        Text(geo.take(650), style = MaterialTheme.typography.labelSmall, color = vc.neonEmerald)
                    }
                }
            }
        }
    }
}

private data class Vec3(val x: Float, val y: Float, val z: Float)

private data class ProjectedFace(
    val points: List<Offset>,
    val depth: Float,
    val fillColor: Color,
    val borderColor: Color,
    val strokeWidth: Float
)

@Composable
private fun Blockbench3DViewport(
    cubes: List<BlockbenchCube>,
    selectedCubeId: String?,
    yawDeg: Float,
    pitchDeg: Float,
    zoom: Float,
    showGrid: Boolean,
    showWireframe: Boolean,
    onOrbit: (Float, Float) -> Unit
) {
    val vc = LocalVelocityColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(248.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(vc.voidBg)
            .border(1.dp, vc.borderSubtle, MaterialTheme.shapes.medium)
            .testTag("blockbench_3d_viewport")
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onOrbit(dragAmount.x * 0.65f, dragAmount.y * 0.55f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val yaw = (yawDeg * PI / 180.0).toFloat()
            val pitch = (pitchDeg * PI / 180.0).toFloat()
            val scale = (size.minDimension / 24f) * zoom
            val cx = size.width / 2f
            val cy = size.height / 2f + 16f

            fun transformAndProject(v: Vec3): Pair<Offset, Float> {
                val rx = v.x * cos(yaw) - v.z * sin(yaw)
                val rz1 = v.x * sin(yaw) + v.z * cos(yaw)
                val ry = v.y * cos(pitch) - rz1 * sin(pitch)
                val rz = v.y * sin(pitch) + rz1 * cos(pitch)
                val persp = 45f / (45f + rz * 0.45f).coerceAtLeast(10f)
                return Offset(cx + rx * scale * persp, cy - ry * scale * persp) to rz
            }

            if (showGrid) {
                for (i in -8..8 step 2) {
                    val (a1, _) = transformAndProject(Vec3(i.toFloat(), -6f, -8f))
                    val (a2, _) = transformAndProject(Vec3(i.toFloat(), -6f, 8f))
                    drawLine(Color.White.copy(alpha = 0.08f), a1, a2, strokeWidth = 1f)
                    val (b1, _) = transformAndProject(Vec3(-8f, -6f, i.toFloat()))
                    val (b2, _) = transformAndProject(Vec3(8f, -6f, i.toFloat()))
                    drawLine(Color.White.copy(alpha = 0.08f), b1, b2, strokeWidth = 1f)
                }
                val (o, _) = transformAndProject(Vec3(0f, -6f, 0f))
                val (ax, _) = transformAndProject(Vec3(6f, -6f, 0f))
                val (ay, _) = transformAndProject(Vec3(0f, 0f, 0f))
                val (az, _) = transformAndProject(Vec3(0f, -6f, 6f))
                drawLine(Color(0xFFFF455E), o, ax, strokeWidth = 2f)
                drawLine(Color(0xFF10E88A), o, ay, strokeWidth = 2f)
                drawLine(Color(0xFF22D3EE), o, az, strokeWidth = 2f)
            }

            val allFaces = mutableListOf<ProjectedFace>()

            cubes.filter { it.visible }.forEach { c ->
                val isSel = c.id == selectedCubeId
                val x0 = c.originX
                val y0 = c.originY
                val z0 = c.originZ
                val x1 = x0 + c.sizeX
                val y1 = y0 + c.sizeY
                val z1 = z0 + c.sizeZ

                val verts = listOf(
                    Vec3(x0, y0, z0), Vec3(x1, y0, z0), Vec3(x1, y1, z0), Vec3(x0, y1, z0),
                    Vec3(x0, y0, z1), Vec3(x1, y0, z1), Vec3(x1, y1, z1), Vec3(x0, y1, z1)
                )
                val projected = verts.map { transformAndProject(it) }

                val baseCol = Color(c.colorHex)
                val faceIndices = listOf(
                    listOf(3, 2, 6, 7) to 1.0f,   // Top
                    listOf(0, 1, 5, 4) to 0.50f,  // Bottom
                    listOf(4, 5, 6, 7) to 0.85f,  // Front
                    listOf(0, 1, 2, 3) to 0.65f,  // Back
                    listOf(1, 5, 6, 2) to 0.75f,  // Right
                    listOf(0, 4, 7, 3) to 0.60f   // Left
                )

                faceIndices.forEach { (idxList, shade) ->
                    val pts = idxList.map { projected[it].first }
                    val avgDepth = idxList.map { projected[it].second }.average().toFloat()
                    val shaded = Color(
                        red = (baseCol.red * shade).coerceIn(0f, 1f),
                        green = (baseCol.green * shade).coerceIn(0f, 1f),
                        blue = (baseCol.blue * shade).coerceIn(0f, 1f),
                        alpha = 0.94f
                    )
                    allFaces.add(
                        ProjectedFace(
                            points = pts,
                            depth = avgDepth,
                            fillColor = shaded,
                            borderColor = if (isSel) vc.accentOrange else Color.Black.copy(alpha = 0.55f),
                            strokeWidth = if (isSel) 2.4f else if (showWireframe) 1.2f else 0f
                        )
                    )
                }
            }

            allFaces.sortedByDescending { it.depth }.forEach { face ->
                drawProjectedFace(face, showWireframe)
            }
        }
    }
}

private fun DrawScope.drawProjectedFace(face: ProjectedFace, showWireframe: Boolean) {
    if (face.points.size < 4) return
    val path = Path().apply {
        moveTo(face.points[0].x, face.points[0].y)
        lineTo(face.points[1].x, face.points[1].y)
        lineTo(face.points[2].x, face.points[2].y)
        lineTo(face.points[3].x, face.points[3].y)
        close()
    }
    drawPath(path, face.fillColor)
    if (showWireframe || face.strokeWidth > 1.5f) {
        drawPath(path, face.borderColor, style = Stroke(width = face.strokeWidth.coerceAtLeast(1f)))
    }
}
