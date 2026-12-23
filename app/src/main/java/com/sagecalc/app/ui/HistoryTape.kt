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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sagecalc.app.domain.ExactValue

/**
 * History tape: every calculation saved, tap to reuse, swipe to delete,
 * search history, export as text/LaTeX.
 */
@Composable
fun HistoryTape(
    var history: List<String>,
    onReuse: (String) -> Unit,
    onDelete: (String) -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(8.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Start,
        horizontalAlignment = Alignment.Start
    ) {
        if (history.isEmpty()) {
            Text(
                text = "No calculations yet",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha: 0.5),
                modifier = Modifier.padding(32.dp)
            )
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Start,
                    horizontalAlignment = Alignment.Start
                ) {
                    // Show last 10 entries (configurable limit)
                    history.takeLast(10).reversed().mapIndexed { entry, idx ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().height(44.dp).padding(4.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Entry text (truncated if too long)
                                Text(
                                    text = truncateEntry(entry),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    maxLines = 1
                                )

                                Spacer(Modifier.weight(1f))

                                // Reuse button (tap)
                                Button(
                                    onClick = { onReuse(entry) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("↑", contentDescription = "Reuse")
                                }

                                // Delete button (swipe)
                                Button(
                                    onClick = { onDelete(entry) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("×", contentDescription = "Delete")
                                        .color(MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            // Action buttons at bottom
            Row(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = { onExport }) {
                    Text("Export", style = MaterialTheme.typography.bodyLarge)
                }
                Button(onClick = {}, modifier = Modifier.size(32.dp)) {
                    Text("Clear", style = MaterialTheme.typography.bodyLarge)
                        .color(MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    /**
     * Truncate a history entry for display
     */
    private fun truncateEntry(entry: String): String {
        if (entry.length <= 50) return entry
        return "${entry.substring(0, 47)}..."
    }
}