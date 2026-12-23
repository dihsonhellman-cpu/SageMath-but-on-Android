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
import com.sagecalc.app.domain.Option

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sagecalc.app.domain.ExactValue

/**
 * Matrix editor grid with resize, and operations (determinant, inverse,
 * eigenvalues, eigenvectors, rank, rref).
 */
@Composable
fun MatrixEditorScreen(
    modifier: Modifier = Modifier,
) {
    // Matrix dimensions
    var rows by remember { mutableStateOf(3) }
    var cols by remember { mutableStateOf(3) }
    var matrixInput by remember { mutableStateOf<List<List<ExactValue>>>(emptyList()) }
    var showOperations by remember { mutableStateOf(false) }
    var operation by remember { mutableStateOf<Option<String>>(none) }

    // Initialize empty matrix
    initMatrix()

    fun initMatrix() {
        val m = mutableListOf<List<ExactValue>>()
        repeat(rows) { i ->
            val row = mutableListOf<ExactValue>()
            repeat(cols) { j ->
                row.add(ExactValue.Zero)
            }
            m.add(row)
        }
        matrixInput = m
    }

    // Simple grid of text fields for matrix entry
    val cellWidth = 56.dp
    val cellHeight = 40.dp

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
                    text = "Matrix Editor ${rows}×${cols}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Button(onClick = { rows = max(1, rows - 1) }) {
                    Text("−")
                }
                Button(onClick = { rows += 1 }) {
                    Text("+")
                }
                Button(onClick = { cols = max(1, cols - 1) }) {
                    Text("−")
                }
                Button(onClick = { cols += 1 }) {
                    Text("+")
                }
                Button(onClick = { showOperations = true }) {
                    Text("Ops", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        // Matrix grid
        if (matrixInput.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Start,
                    horizontalAlignment = Alignment.Start
                ) {
                    // Row headers (numbers)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(4.dp, 4.dp, 4.dp, 0.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("      ", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        repeat(cols) { j ->
                            Text("${j + 1}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5))
                        }
                    }

                    // Matrix cells
                    repeat(rows) { i ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Column header
                            Text("${i + 1}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5))

                            repeat(cols) { j ->
                                TextField(
                                    value = matrixInput[i][j].toString(),
                                    onValueChange = {
                                        val row = matrixInput[i]
                                        row[j] = ExactValue.fromString(it)
                                        matrixInput = mutableListOf(matrixInput.indices) { r ->
                                            mutableListOf(matrixInput[r])
                                        }
                                        matrixInput[i] = row
                                    },
                                    modifier = Modifier
                                        .width(cellWidth)
                                        .height(cellHeight),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Operations panel
        if (showOperations) {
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
                    Text("Select operation:", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(onClick = { operation = some("/det") }) { Text("det") }
                        Button(onClick = { operation = some("/inv") }) { Text("inv") }
                        Button(onClick = { operation = some("/eig") }) { Text(" eig") }
                        Button(onClick = { operation = some("/rref") }) { Text("rref") }
                        Button(onClick = { operation = some("/rank") }) { Text("rank") }
                    }
                    Button(onClick = { /* compute operation */ }) {
                        Text("Compute", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(onClick = { showOperations = false }) {
                        Text("Cancel", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}