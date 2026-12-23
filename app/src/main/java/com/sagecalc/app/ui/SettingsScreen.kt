package com.sagecalc.app.ui
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import java.math.BigInteger
import java.math.BigDecimal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Settings screen for configuring calculator behavior.
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Settings state
    var precision by remember { mutableStateOf(50) } // digits after decimal
    var angleMode by remember { mutableStateOf<String>("rad") } // rad, deg, grad
    var engineMode by remember { mutableStateOf<String>("offline") } // offline, sagecell, auto
    var hapticFeedback by remember { mutableStateOf(true) }
    var darkTheme by remember { mutableStateOf(true) }
    var historyLimit by remember { mutableStateOf(100) }
    var timeout by remember { mutableStateOf<Int>(30) } // seconds

    Column(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Start,
        horizontalAlignment = Alignment.Start
    ) {
        // Toolbar
        Surface(
            modifier = Modifier.fillMaxWidth().height(56.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Button(onClick = { onBack() }) {
                    Text("Done", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        // Scrollable settings grid
        Surface(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start,
                horizontalAlignment = Alignment.Start
            ) {
                // Engine mode
                settingRow(
                    label = "CAS Engine",
                    subtitle = engineMode,
                    onClick = {},
                    trailing = {
                        androidx.compose.material3.Switch(
                            checked = engineMode == "sagecell",
                            onCheckedChanged = { engineMode = if (it) "sagecell" else "offline" }
                        )
                    }
                )

                // Precision
                settingRow(
                    label = "Precision (digits)",
                    subtitle = "${precision}",
                    onClick = { /* open picker */ },
                    trailing = {
                        Text("${precision}", style = MaterialTheme.typography.bodyLarge)
                    }
                )

                // Angle mode
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Angle mode:", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                    ) {
                        // Radio buttons for angle mode
                        val angleModes = listOf("rad" to "Radians", "deg" to "Degrees", "grad" to "Gradians")
                        angleModes.forEach { (code, label) ->
                            Row {
                                if (angleMode == code) {
                                    RadioButton(checked = true, onClick = { angleMode = code })
                                }
                                RadioButton(checked = false, onClick = { angleMode = code })
                            }.let {
                                Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                // Haptic feedback
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Haptic feedback:", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7))
                    androidx.compose.material3.Switch(
                        checked = hapticFeedback,
                        onCheckedChanged = { hapticFeedback = it }
                    )
                }

                // Dark theme toggle
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark theme:", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7))
                    androidx.compose.material3.Switch(
                        checked = darkTheme,
                        onCheckedChanged = { darkTheme = it }
                    )
                }

                // Timeout
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("CAS timeout (s):", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7))
                    androidx.compose.material3.TextField(
                        value = timeout.toString(),
                        onValueChange = { timeout = it.toInt() },
                        modifier = Modifier.width(80.dp)
                    )
                }

                // History limit
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("History limit:", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7))
                    androidx.compose.material3.TextField(
                        value = historyLimit.toString(),
                        onValueChange = { historyLimit = it.toInt() },
                        modifier = Modifier.width(80.dp)
                    )
                }

                // About section
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.Start,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text("About SageCalc", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text("Version 1.0", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5))
                        Text("Hybrid CAS: Offline SymPy + Online SageCell", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5))
                        Text("No ads, no tracking, no account", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5))
                    }
                    Button(onClick = { onBack() }) {
                        Text("Close")
                            .modifier(Modifier.padding(16.dp))
                    }
                }
            }
        }
    }

    /**
     * Composable for a setting row with label, subtitle, and click area
     */
    @Composable
    fun settingRow(
        label: String,
        subtitle: String,
        onClick: () -> Unit,
        trailing: @Composable () -> Unit
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.87),
                modifier = Modifier.weight(1f)
            )
            trailing
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5),
            )
            Icon(icon = androidx.compose.material.icons.filled.ArrowForward, contentDescription = "More")
                .onClick(onClick)
        }
    }
}