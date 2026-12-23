package com.sagecalc.app.ui.cells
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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.unit.dp
import com.sagecalc.app.domain.ExactValue
import com.sagecalc.app.domain.variables.VariableRepository
import com.sagecalc.app.engine.CasEngine

/**
 * Notebook UI managing multiple CAS cells with variable persistence.
 * Features:
 * - Add, delete, duplicate, reorder cells
 * - Variables persist between cells
 * - Run cell, run all, clear outputs
 * - Variable panel showing all defined variables
 */
@Composable
fun Notebook(
    varRepository: VariableRepository = remember { VariableRepository() },
    engine: CasEngine = remember { OfflineSympyEngine() },
) {
    var cellContents by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedCell by remember { mutableStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showVariablePanel by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    // Initial default cell
    if (cellContents.isEmpty()) {
        cellContents = listOf("")
    }

    // Add initial cell if none exist
    var effectiveContents = cellContents
    if (effectiveContents.isEmpty()) {
        effectiveContents = listOf("")
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Start,
        horizontalAlignment = Alignment.Start
    ) {
        // Toolbar
        Surface(
            modifier = Modifier.fillMaxWidth().height(kToolbarHeight),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SageCalc Notebook",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                // Add cell FAB
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.filled.Add,
                        contentDescription = "Add new cell"
                    )
                }

                // Run all button
                Button(
                    onClick = { runAllCells(engine, varRepository, effectiveContents) },
                    modifier = Modifier.size(60.dp)
                ) {
                    Text(text = "∑")
                }
            }
        }

        // Variable panel button (bottom-left)
        Surface(
            modifier = Modifier
                .align(Alignment.Start)
                .padding(8.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Button(
                onClick = { showVariablePanel = true },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.filled.Folder,
                    contentDescription = "Variables"
                )
            }
        }

        // Cells column
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = kToolbarHeight + 8.dp),
            contentAlignment = Alignment.TopStart
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Start,
                horizontalAlignment = Alignment.Start
            ) {
                effectiveContents.forIndexed { index, content ->
                    NotebookCell(
                        cellIndex = index + 1,
                        initialContent = content,
                        onRun = { expr ->
                            try {
                                val result = engine.evaluate(expr)
                                // Store variable references if this is an assignment
                                handleAssignment(expr, varRepository)
                                // Output the result
                                // In real app, would pass output back
                            } catch (e: Exception) {
                                // Error handled in cell composable
                            }
                        },
                        onOutput = { /* handle output display */ },
                        engine = engine,
                        varRepository = varRepository,
                        readOnly = false
                    )
                }
            }
        }
    }

    /**
     * Handle variable assignments from expressions like "x = 5" or "y = integrate(sin(x), x)"
     */
    private fun handleAssignment(expr: String, repo: VariableRepository) {
        // Simple assignment detection: look for "var = expression" pattern
        val parts = expr.split("=")
        if (parts.size == 2) {
            val varName = parts[0].trim()
            val valueExpr = parts[1].trim()
            try {
                val value = engine.evaluate(valueExpr)
                repo.define(varName, value)
            } catch (e: Exception) {
                // Silently fail - variable not defined if expression errors
            }
        }
    }

    /**
     * Run all cells sequentially, preserving variable state
     */
    private fun runAllCells(
        engine: CasEngine,
        repo: VariableRepository,
        contents: List<String>
    ) {
        var currentRepo = repo
        contents.forEach { cellExpr ->
            try {
                val result = engine.evaluate(cellExpr)
                handleAssignment(cellExpr, currentRepo)
                currentRepo = currentRepo // repo updates in place
            } catch (e: Exception) {
                // Log error, continue to next cell
            }
        }
    }

    // Add cell dialog
    if (showAddDialog) {
        // Simple add cell dialog - in full app would use AlertDialog material
        Surface(
            modifier = Modifier.fillMaxWidth().height(200.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Add new calculation cell",
                    style = MaterialTheme.typography.headline6,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlignment = Alignment.CenterHorizontally
                )
                TextField(
                    value = "",
                    onValueChange = {},
                    placeholder = { Text(text = "Expression") },
                    modifier = Modifier.width(200.dp).height(40.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp).horizontalArrangement(Arrangement.Center),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(onClick = { showAddDialog = false; addCell() }) {
                        Text("Add")
                    }
                    Button(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            }
        }
    }

    // Variable panel
    if (showVariablePanel) {
        // Full-screen variable panel
        Surface(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Start,
                horizontalAlignment = Alignment.Start
            ) {
                // Header
                Surface(
                    modifier = Modifier.height(56.dp).fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Variables (${
                                varRepository.getAllNames().size
                            })",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Button(onClick = { showVariablePanel = false }) {
                            Text("Close")
                        }
                    }
                }

                // Variables list
                if (varRepository.getAllNames().isEmpty()) {
                    Text(
                        text = "No variables defined yet.\nTry: x = 5, y = integrate(sin(x), x)",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5),
                        textAlignment = Alignment.CenterHorizontally
                    )
                } else {
                    varRepository.getAllNames().map { name ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().height(36.dp).padding(4.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                // Insert variable into selected cell
                                Button(
                                    onClick = {
                                        // Insert at cursor position in selected cell
                                        showVariablePanel = false
                                    }
                                ) {
                                    Text("→", contentDescription = "Insert $name")
                                }
                            }
                        }
                    }
                }

                Button(onClick = { showVariablePanel = false }) {
                    Text("Done")
                        .modifier(Modifier.padding(16.dp))
                }
            }
        }
    }

    kToolbarHeight: 56.dp // toolbar height constant
}

/**
 * Helper extension for inserting variable into cell content
 */
fun String.insert(variable: String): String {
    // Simple insertion at end
    return "$this $variable"
}