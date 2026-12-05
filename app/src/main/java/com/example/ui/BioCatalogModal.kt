package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Park
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameSnapshot
import com.example.game.InsectSpecies
import com.example.game.NaturePropType
import com.example.ui.theme.CardSlateSurface
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldInk
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.IceTextPrimary
import com.example.ui.theme.IceTextSecondary
import com.example.ui.theme.SpaceAbyss

@Composable
fun BioCatalogModal(
    snapshot: GameSnapshot,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalInsects = InsectSpecies.entries.size
    val discoveredCount = snapshot.discoveredSpecies.size

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceAbyss.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            shape = RoundedCornerShape(22.dp),
            color = CardSlateSurface,
            border = BorderStroke(1.2.dp, EmeraldSafe.copy(alpha = 0.45f)),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CATÁLOGO BIO-SHIMA",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldSafe
                        )
                        Text(
                            text = "$discoveredCount / $totalInsects insectos escaneados • ${NaturePropType.entries.size} elementos naturales",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = IceTextSecondary
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_bio_catalog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar catálogo Bio-Shima",
                            tint = IceTextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        SectionHeader(
                            icon = Icons.Filled.BugReport,
                            title = "INSECTOS Y CRIATURAS (${InsectSpecies.entries.size})",
                            tint = CyanPulse
                        )
                    }
                    items(InsectSpecies.entries, key = { it.name }) { species ->
                        val isDiscovered = species in snapshot.discoveredSpecies
                        val swatch = Color(
                            red = species.primaryColor.first,
                            green = species.primaryColor.second,
                            blue = species.primaryColor.third
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDiscovered) EmeraldSafe.copy(alpha = 0.12f) else SpaceAbyss.copy(alpha = 0.6f),
                            border = BorderStroke(
                                1.dp,
                                if (isDiscovered) EmeraldSafe.copy(alpha = 0.55f) else CyanPulse.copy(alpha = 0.2f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = species.displayName,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        color = IceTextPrimary
                                    )
                                    Text(
                                        text = "${species.sizeCm} • ${species.tris} tris • ${species.assetId}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = IceTextSecondary
                                    )
                                }
                                if (isDiscovered) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Descubierto",
                                        tint = EmeraldSafe,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        SectionHeader(
                            icon = Icons.Filled.Park,
                            title = "FLORA Y ESTRUCTURAS SHIMA (${NaturePropType.entries.size})",
                            tint = EmeraldSafe
                        )
                    }
                    items(NaturePropType.entries, key = { it.name }) { propType ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SpaceAbyss.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = propType.displayName,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        color = IceTextPrimary
                                    )
                                    Text(
                                        text = "${propType.tris} tris",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = EmeraldSafe
                                    )
                                }
                                Text(
                                    text = propType.behaviorNote,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                    color = CyanPulse
                                )
                                val lodSummary = propType.lodSpec?.let { spec ->
                                    if (spec.lod1 != null && spec.lod2 != null) {
                                        "LOD0: ${spec.lod0} • LOD1: ${spec.lod1} • LOD2: ${spec.lod2} tris"
                                    } else {
                                        "LOD0: ${spec.lod0} tris (${spec.note ?: "sin LOD"})"
                                    }
                                } ?: "${propType.tris} tris"
                                Text(
                                    text = "${propType.sizeCm} • $lodSummary",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = IceTextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onClose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("bio_catalog_done_button")
                        .semantics { contentDescription = "Volver a la misión" },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSafe,
                        contentColor = EmeraldInk
                    )
                ) {
                    Text(
                        text = "VOLVER A LA MISIÓN",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: Color
) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = tint
        )
    }
}
