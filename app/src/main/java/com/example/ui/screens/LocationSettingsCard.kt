package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.viewmodel.RestaurantViewModel
import kotlin.math.roundToInt

@Composable
fun LocationSettingsCard(
    userLat: Double,
    userLng: Double,
    radiusKm: Double,
    locationMode: RestaurantViewModel.LocationMode,
    onLocationModeChange: (RestaurantViewModel.LocationMode) -> Unit,
    onRadiusChange: (Double) -> Unit,
    onCoordsChange: (Double, Double) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val isGpsActive = locationMode == RestaurantViewModel.LocationMode.GPS
    val isManualActive = locationMode == RestaurantViewModel.LocationMode.MANUAL

    val titleText = if (isGpsActive) "Vaša lokacija (Pravi GPS)" else "Vaša lokacija (Simulacija)"
    val subtitleText = buildString {
        if (isManualActive) {
            if (userLat == 45.2555 || (userLat > 45.255 && userLat < 45.256)) {
                append("Centar Novog Sada")
            } else if (userLat == 45.2415 || (userLat > 45.241 && userLat < 45.242)) {
                append("Liman")
            } else if (userLat == 45.2645 || (userLat > 45.264 && userLat < 45.265)) {
                append("Detelinara")
            } else {
                append("Simulirana lokacija")
            }
        } else {
            append("Pravi GPS")
        }
        append(" • Radijus: ")
        append(radiusKm.roundToInt())
        append(" km")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.MyLocation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = titleText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitleText,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = "Expand Location Settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 12.dp))

                    Text(
                        text = "Opseg pretrage (Radius): ${radiusKm.roundToInt()} km",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Slider(
                        value = radiusKm.toFloat(),
                        onValueChange = { onRadiusChange(it.toDouble()) },
                        valueRange = 1f..30f,
                        steps = 29,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Izaberi lokaciju za pretragu:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onLocationModeChange(RestaurantViewModel.LocationMode.MANUAL)
                                onCoordsChange(45.2555, 19.8450)
                            }, // Centar Novi Sad
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isManualActive && (userLat > 45.255 && userLat < 45.256)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isManualActive && (userLat > 45.255 && userLat < 45.256)) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Centar", fontSize = 11.sp, maxLines = 1)
                        }
                        Button(
                            onClick = {
                                onLocationModeChange(RestaurantViewModel.LocationMode.MANUAL)
                                onCoordsChange(45.2415, 19.8390)
                            }, // Liman
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isManualActive && (userLat > 45.241 && userLat < 45.242)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isManualActive && (userLat > 45.241 && userLat < 45.242)) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Liman", fontSize = 11.sp, maxLines = 1)
                        }
                        Button(
                            onClick = {
                                onLocationModeChange(RestaurantViewModel.LocationMode.MANUAL)
                                onCoordsChange(45.2645, 19.8140)
                            }, // Detelinara
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isManualActive && (userLat > 45.264 && userLat < 45.265)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isManualActive && (userLat > 45.264 && userLat < 45.265)) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Detelinara", fontSize = 11.sp, maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    GpsLocatorButton(
                        isActive = isGpsActive,
                        onGpsModeSelect = { onLocationModeChange(RestaurantViewModel.LocationMode.GPS) },
                        onCoordsChange = onCoordsChange,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
