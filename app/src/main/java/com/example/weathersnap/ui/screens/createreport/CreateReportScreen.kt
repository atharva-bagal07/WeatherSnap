package com.example.weathersnap.ui.screens.createreport

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import com.example.weathersnap.utils.toFileProviderUri
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.weathersnap.ui.theme.*
import com.example.weathersnap.utils.toFileProviderUri

@Composable
fun CreateReportScreen(
    onNavigateToCamera: () -> Unit,
    onReportSaved: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: CreateReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onReportSaved()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
    ) {
        // ── Gradient header ───────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 0.dp, bottomEnd = 0.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFD4E88A), Color(0xFF4A5E2A))
                    )
                )
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Create Report",
                        style = MaterialTheme.typography.headlineLarge,
                        color = DarkBackground,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Capture, compress, annotate",
                        style = MaterialTheme.typography.bodySmall,
                        color = DarkBackground.copy(alpha = 0.7f),
                        fontSize = 10.sp
                    )
                }
                Button(
                    onClick = onNavigateBack,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C3A18)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Back", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Weather snapshot card ─────────────────────────────────────────
            uiState.weather?.let { weather ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = weather.cityName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = weather.condition,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = "${weather.temperature.toInt()}${weather.temperatureUnit}",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatChip(
                                "Humidity",
                                "${weather.humidity}%",
                                HumidityColor,
                                Modifier.weight(1f)
                            )
                            StatChip(
                                "Wind",
                                "${weather.windSpeed} ${weather.windSpeedUnit}",
                                WindColor,
                                Modifier.weight(1f)
                            )
                            StatChip(
                                "Pressure",
                                "${weather.pressure.toInt()}",
                                PressureColor,
                                Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // ── Photo section ─────────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Preview area
                    val imageVisible = uiState.capturedImage != null
                    val imageAlpha by animateFloatAsState(
                        targetValue = if (imageVisible) 1f else 0f,
                        animationSpec = tween(durationMillis = 600),
                        label = "image_fade"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkCard),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.capturedImage != null) {
                            val context = LocalContext.current
                            AsyncImage(
                                model = uiState.capturedImage!!.compressedPath.toFileProviderUri(
                                    context
                                ),
                                contentDescription = "Captured photo",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = imageAlpha },
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = "Photo preview",
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    // Size info (shown after capture)
                    uiState.capturedImage?.let { image ->
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Original",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    formatSize(image.originalSize),
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Compressed",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    formatSize(image.compressedSize),
                                    color = LimeAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            val saving =
                                ((1f - image.compressedSize.toFloat() / image.originalSize) * 100).toInt()
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Saved",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text("$saving%", color = LimeAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Capture / Retake button
                    Button(
                        onClick = onNavigateToCamera,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LimeAccent)
                    ) {
                        Text(
                            text = if (uiState.capturedImage == null) "Capture Photo" else "Retake Photo",
                            color = DarkBackground,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // ── Field Notes ───────────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Field Notes",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uiState.notes,
                        onValueChange = viewModel::onNotesChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        placeholder = {
                            Text("Notes", color = TextSecondary)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LimeAccent,
                            unfocusedBorderColor = DarkCard,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = DarkBackground,
                            unfocusedContainerColor = DarkBackground
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            uiState.error?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // ── Save Report button ────────────────────────────────────────────
            Button(
                onClick = viewModel::saveReport,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(24.dp),
                enabled = uiState.capturedImage != null && uiState.weather != null && !uiState.isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimeAccent,
                    disabledContainerColor = LimeAccent.copy(alpha = 0.3f)
                )
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        color = DarkBackground,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Save Report",
                        color = DarkBackground,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, color = color, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                color = color,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun formatSize(bytes: Long): String {
    return if (bytes < 1024) "$bytes B" else "${bytes / 1024} KB"
}