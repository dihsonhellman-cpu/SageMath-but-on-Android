package com.sagecalc.app.ui

import androidx.compose.foundation.layout.Arrangement.AlignTop
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarBadge
import androidx.compose.material3.NavigationBarIcon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sagecalc.app.engine.CasEngine
import com.sagecalc.app.domain.variables.VariableRepository

@Composable
fun CalculatorWithModes(
    engine: CasEngine = remember { OfflineSympyEngine() },
    varRepository: VariableRepository = remember { VariableRepository() },
    modifier: Modifier = Modifier,
) {
    // Bottom navigation for modes
    val selectedMode by remember { mutableStateOf<String>("calculator") }

    // Mode content based on selection
    when (selectedMode) {
        "calculator" -> {
            CalculatorCompose(engine = engine)
        }
        "notebook" -> {
            Notebook(engine = engine, varRepository = varRepository)
        }
        "graphing" -> {
            // Placeholder - would need plot data
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = "Graphing mode\n\nSelect function and plot type\nto visualize mathematical expressions.",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6)
                )
            }
        }
        "matrix" -> {
            // Placeholder
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = "Matrix mode\n\nUse the Matrix Editor for\nmatrix operations (det, inv, eig, rref).",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6)
                )
            }
        }
        "statistics" -> {
            // Placeholder
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = "Statistics mode\n\nEnter data list to compute mean, median,\nstdev, regression, and histogram.",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6)
                )
            }
        }
        "units" -> {
            UnitConverterScreen()
        }
        "solver" -> {
            EquationSolverScreen()
        }
        else -> {
            CalculatorCompose(engine = engine)
        }
    }

    // Bottom navigation bar
    NavigationBar {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            // Calculator mode
            NavigationBarIcon(
                selected = selectedMode == "calculator",
                onClick = { selectedMode = "calculator" },
                imageVector = androidx.compose.material3.icons.filled.Calculator,
                contentDescription = "Calculator"
            )
            // CAS Notebook mode
            NavigationBarIcon(
                selected = selectedMode == "notebook",
                onClick = { selectedMode = "notebook" },
                imageVector = androidx.compose.material3.icons.folder,
                contentDescription = "CAS Notebook"
            )
            // Graphing mode (spacer/wider)
            NavigationBarIcon(
                selected = selectedMode == "graphing",
                onClick = { selectedMode = "graphing" },
                imageVector = androidx.compose.material3.icons.filled.TrendingUp,
                contentDescription = "Graphing"
            )
            // Matrix mode
            NavigationBarIcon(
                selected = selectedMode == "matrix",
                onClick = { selectedMode = "matrix" },
                imageVector = androidx.compose.material3.icons.filled.GridOn,
                contentDescription = "Matrix"
            )
            // Statistics mode
            NavigationBarIcon(
                selected = selectedMode == "statistics",
                onClick = { selectedMode = "statistics" },
                imageVector = androidx.compose.material3.icons.filled.Clipboard,
                contentDescription = "Statistics"
            )
            // Units mode
            NavigationBarIcon(
                selected = selectedMode == "units",
                onClick = { selectedMode = "units" },
                imageVector = androidx.compose.material3.icons.funed.ToggleOff, // using generic
                contentDescription = "Units"
            )
            // Solver mode
            NavigationBarIcon(
                selected = selectedMode == "solver",
                onClick = { selectedMode = "solver" },
                imageVector = androidx.compose.material3.icons.filled.Function,
                contentDescription = "Solver"
            )
        }
    }
}