package com.fatih.pomodoroapp1.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fatih.pomodoroapp1.domain.model.Settings
import com.fatih.pomodoroapp1.presentation.model.SettingsUiState

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onSettingsChange: (Settings) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Başlık
        Text(
            text = "ODAK AKIŞI",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 32.dp)
        )

        Text(
            text = "Pomodoro Ayaları",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Loading durumu
        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(32.dp))
        } else {
            // Pomodoro Süresi
            SettingSlider(
                title = "Pomodoro Süresi",
                value = settings.pomodoroMinutes,
                valueRange = 1f..60f,
                unit = "dakika",
                onValueChange = {
                    onSettingsChange(settings.copy(pomodoroMinutes = it.toInt()))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Kısa ve Uzun Mola
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingSlider(
                    title = "Kısa Mola",
                    value = settings.shortBreakMinutes,
                    valueRange = 1f..30f,
                    unit = "dakika",
                    onValueChange = {
                        onSettingsChange(settings.copy(shortBreakMinutes = it.toInt()))
                    },
                    modifier = Modifier.weight(1f)
                )

                SettingSlider(
                    title = "Uzun Mola",
                    value = settings.longBreakMinutes,
                    valueRange = 5f..60f,
                    unit = "dakika",
                    onValueChange = {
                        onSettingsChange(settings.copy(longBreakMinutes = it.toInt()))
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Döngü Sayısı
            SettingSlider(
                title = "Döngü Sayısı",
                value = settings.pomodoroCount,
                valueRange = 1f..10f,
                unit = "Pomodoro",
                onValueChange = {
                    onSettingsChange(settings.copy(pomodoroCount = it.toInt()))
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Bildirim Ayarı
            NotificationSetting(
                enabled = settings.notificationsEnabled,
                onToggle = {
                    onSettingsChange(settings.copy(notificationsEnabled = it))
                }
            )
        }

        // Error durumu
        uiState.error?.let { error ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Success mesajı
        if (uiState.saveSuccess) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Ayarlar kaydedildi!",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Başla butonu
        Button(
            onClick = onSaveClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !uiState.isSaving,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(
                    text = "BAŞLA",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun NotificationSetting(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null
                )
                Text(
                    text = "Bildirim Sesleri",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Switch(
                checked = enabled,
                onCheckedChange = onToggle
            )
        }
    }
}

@Composable
private fun SettingSlider(
    title: String,
    value: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    unit: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "$value",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Text(
                text = unit,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        if (value > valueRange.start.toInt()) {
                            onValueChange((value - 1).toFloat())
                        }
                    }
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Azalt")
                }

                Slider(
                    value = value.toFloat(),
                    onValueChange = onValueChange,
                    valueRange = valueRange,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        if (value < valueRange.endInclusive.toInt()) {
                            onValueChange((value + 1).toFloat())
                        }
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Arttır")
                }
            }
        }
    }
}