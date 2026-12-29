package com.fatih.pomodoroapp1.ui.screens.timer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatih.pomodoroapp1.domain.model.TimerPhase
import com.fatih.pomodoroapp1.presentation.model.TimerUiState

@Composable
fun TimerScreen(
    uiState: TimerUiState,
    onPlayPauseClick: () -> Unit,
    onSkipClick: () -> Unit,
    onRestartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            text = when (uiState.phase) {
                TimerPhase.POMODORO -> "Odaklanma Zamanı"
                TimerPhase.SHORT_BREAK -> "Kısa Mola"
                TimerPhase.LONG_BREAK -> "Uzun Mola"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Loading veya Error durumu
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(280.dp)
                )
            }
            uiState.error != null -> {
                Text(
                    text = uiState.error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
            else -> {
                // Dairesel timer
                CircularTimer(
                    timeRemaining = uiState.timeRemainingSeconds,
                    totalTime = uiState.totalTimeSeconds,
                    modifier = Modifier.size(280.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Pomodoro göstergesi
        Text(
            text = "${uiState.currentPomodoro}/${uiState.totalPomodoros} Pomodoro",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Kontrol butonları
        TimerControls(
            isPaused = uiState.isPaused,
            onPlayPauseClick = onPlayPauseClick,
            onSkipClick = onSkipClick,
            onRestartClick = onRestartClick
        )
    }
}

@Composable
private fun TimerControls(
    isPaused: Boolean,
    onPlayPauseClick: () -> Unit,
    onSkipClick: () -> Unit,
    onRestartClick: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Skip butonu
        FilledTonalButton(
            onClick = onSkipClick,
            modifier = Modifier.size(80.dp),
            shape = MaterialTheme.shapes.extraLarge,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text("Skip")
        }

        // Play/Pause butonu
        FilledIconButton(
            onClick = onPlayPauseClick,
            modifier = Modifier.size(100.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                contentDescription = if (isPaused) "Play" else "Pause",
                modifier = Modifier.size(48.dp)
            )
        }

        // Restart butonu
        FilledTonalIconButton(
            onClick = onRestartClick,
            modifier = Modifier.size(80.dp),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Restart"
            )
        }
    }
}

@Composable
private fun CircularTimer(
    timeRemaining: Int,
    totalTime: Int,
    modifier: Modifier = Modifier
) {
    val minutes = timeRemaining / 60
    val seconds = timeRemaining % 60
    val progress = if (totalTime > 0) {
        timeRemaining.toFloat() / totalTime.toFloat()
    } else 0f

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()

            // Arka plan çemberi
            drawCircle(
                color = Color.LightGray.copy(alpha = 0.3f),
                style = Stroke(width = strokeWidth)
            )

            // İlerleme çemberi
            drawArc(
                color = Color.Black,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Text(
            text = String.format("%02d:%02d", minutes, seconds),
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}