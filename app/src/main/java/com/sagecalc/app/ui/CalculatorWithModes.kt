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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Icon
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
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Calculator mode
            NavigationBarItem(selected=selectedMode == "calculator", onClick={ selectedMode = "calculator" }, icon={ Icon(androidx.compose.material.icons.filled.Calculate, contentDescription="Calculator") })
            // CAS Notebook mode
            NavigationBarItem(selected=selectedMode == "notebook", onClick={ selectedMode = "notebook" }, icon={ Icon(androidx.compose.material.icons.filled.Folder, contentDescription="CAS Notebook") })
            // Graphing mode (spacer/wider)
            NavigationBarItem(selected=selectedMode == "graphing", onClick={ selectedMode = "graphing" }, icon={ Icon(androidx.compose.material.icons.filled.ShowChart, contentDescription="Graphing") })
            // Matrix mode
            NavigationBarItem(selected=selectedMode == "matrix", onClick={ selectedMode = "matrix" }, icon={ Icon(androidx.compose.material.icons.filled.GridOn, contentDescription="Matrix") })
            // Statistics mode
            NavigationBarItem(selected=selectedMode == "statistics", onClick={ selectedMode = "statistics" }, icon={ Icon(androidx.compose.material.icons.filled.BarChart, contentDescription="Statistics") })
            // Units mode
            NavigationBarItem(selected=selectedMode == "units", onClick={ selectedMode = "units" }, icon={ Icon(androidx.compose.material.icons.filled.SwapHoriz, contentDescription="Units") })
            // Solver mode
            NavigationBarItem(selected=selectedMode == "solver", onClick={ selectedMode = "solver" }, icon={ Icon(androidx.compose.material.icons.filled.SwapHoriz, contentDescription="Solver") })
        }
    }
}