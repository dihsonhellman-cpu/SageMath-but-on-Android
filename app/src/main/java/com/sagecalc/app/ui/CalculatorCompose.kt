package com.sagecalc.app

import androidx.compose.foundation.Button
import androidx.compose.foundation.layout.Arrangement.AlignTop
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberClickable
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.layoutPadding
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.requestFocus
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawable.IconFilter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.Keyboards
import androidx.compose.ui.input.key.keyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.layout.size
import androidx.compose.runtime.livingCoroutineOf
import androidx.compose.runtime.runningSum
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.px
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalRetainedEffectOptions
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.visible
import com.sagecalc.app.domain.ExactValue
import com.sagecalc.app.domain.calculationHistory
import com.sagecalc.app.engine.OfflineSympyEngine
import com.sagecalc.app.engine.CasEngine
import com.sagecalc.app.ui.theme.DarkColorScheme
import com.sagecalc.app.ui.theme.Theme
import kotlin.math.abs
import kotlin.math.max

@Composable
fun SageCalcApp() {
    val context = LocalContext.current
    val colorScheme = if (context.resources.configuration.isNightMode()) DarkColorScheme else MaterialTheme.colorScheme
    val theme = Theme(colorScheme)

    // Calculator state
    var displayString by remember { mutableStateOf("0") }
    var waitingForOperand by remember { mutableStateOf(false) }
    var lastOperator by remember { mutableStateOf<Option<String>>(none) }
    var history by remember { mutableStateOf<List<String>>([]) }
    var precision by remember { mutableStateOf(50) } // digits after decimal

    // Engine
    val engine: CasEngine = remember { OfflineSympyEngine() }

    // Number buttons
    val numButtons = listOf("7", "8", "9", "4", "5", "6", "1", "2", "3", "0", ".", "Del")

    // Operator buttons
    val opButtons = listOf("+", "-", "×", "÷", "^", "√", "sin", "cos", "tan", "log", "ln", "π", "e", "(", ")", "Ans")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background),
        verticalArrangement = AlignTop,
        horizontalAlignment = Alignment.Start
    ) {
        // Toolbar / Mode toggle
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(8.dp),
            color = colorScheme.surface,
            elevation = 2.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SageCalc",
                    style = MaterialTheme.typography.h6,
                    color = colorScheme.onSurface
                )

                // Mode toggle button
                Button(
                    onClick = { /* toggle mode */ },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material3.icons.filled.Outline,
                        contentDescription = "Toggle mode"
                    )
                }
            }
        }

        // Display area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .padding(8.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            // Display with history preview
            var display by remember { mutableStateOf(displayString) }
            Text(
                text = if (display.length > 50) "${display.substring(0, 47)}..." else display,
                modifier = Modifier.size(width = max(MinWidth.Unspecated, 350.dp)),
                font = if (display.contains("i") || display.contains("π") || display.contains("e")) context.resources.font
                    else androidx.compose.ui.text.font.Font(
                        family = "sans-serif-medium",
                        weight = androidx.compose.ui.text.FontWeight.Normal
                    ),
                color = colorScheme.onSurface,
                style = MaterialTheme.typography.h4,
                overflow = TextOverflow.Ellipsis
            )
        }

        // History preview - small scrollable area
        if (history.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth().height(80.dp).padding(8.dp),
                color = colorScheme.surface,
                elevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Start,
                    horizontalAlignment = Alignment.Start
                ) {
                    // Show last 3 history entries
                    history.takeLast(3).reversed().mapIndexed { entry, idx ->
                        Text(
                            text = entry,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp)
                                .clickable { /* reuse entry */ },
                            style = MaterialTheme.typography.body2,
                            color = colorScheme.onSurface.copy(alpha = 0.7)
                        )
                    }
                }
            }
        }

        // Buttons - Standard + Scientific grid
        // Number and operator grid
        val allButtons = numButtons + opButtons

        val buttonWidth = (minOf(maxOf(allButtons.map { it.length }) * 24.dp, (minOf(context.resources.displayWidth, 400.dp) - 48.dp) / 4))
        val buttonHeight = 56.dp

        val standardGrid = intArrayOf(
            0 to 6 to "7", 0 to 7 to "8", 0 to 8 to "9",
            1 to 4 to "4", 1 to 5 to "5", 1 to 6 to "6",
            2 to 1 to "1", 2 to 2 to "2", 2 to 3 to "3",
            3 to 0 to "0", 3 to "." to ".", 3 to "Del" to "Del"
        )

        val scientificGrid = intArrayOf(
            0 to 0 to "sin", 0 to 1 to "cos", 0 to 2 to "tan", 0 to 3 to "^",
            1 to 0 to "log", 1 to 1 to "ln", 1 to 2 to "π", 1 to 3 to "e",
            2 to 0 to "(", 2 to 1 to ")", 2 to 2 to "Ans", 2 to 3 to "Del"
        )

        // Standard mode row
        val standardRows = 4
        val standardCols = 4

        // We'll create a single grid that shows standard buttons
        var currentMode by remember { mutableStateOf("standard") }

        // Button row builder
        fun ButtonGrid(
            items: IntArray,
            mode: String,
            onPress: (String) -> Unit
        ) {
            val rows = if (mode == "scientific") 4 else 4
            val cols = if (mode == "standard") 4 else 5

            GridCellRow(
                rows = rows,
                cols = cols,
                buttonWidth = buttonWidth,
                buttonHeight = buttonHeight,
                items = items,
                onPress = onPress,
                theme = theme,
                colorScheme = colorScheme
            )
        }

        // Standard button layout (4 rows x 4 cols, last row has 0 . Del)
        // Row 0: 7 8 9 +
        // Row 1: 4 5 6 -
        // Row 2: 1 2 3 *
        // Row 3: 0 . = (but we use × and ÷)

        // Actually let me use a simpler approach - let me just write the full grid

        // Standard grid: 7 rows, each with varying columns
        // Row 0: 7, 8, 9, +
        // Row 1: 4, 5, 6, -
        // Row 2: 1, 2, 3, ×
        // Row 3: 0, ., =, ÷
        // Row 4: (scientific functions)

        // For now, standard grid only
        ButtonGrid(
            items = standardGrid,
            mode = "standard",
            onPress = { label ->
                when {
                    label == "Del" -> {
                        displayString = if (displayString.length > 1) displayString.dropLast() else "0"
                    }
                    label == "=" -> {
                        // Evaluate expression
                        try {
                            val result = engine.evaluate(displayString)
                            displayString = when {
                                result.isExactFraction -> result.fraction.toString()
                                result.isBigInt -> result.bigInt.toString()
                                else -> result.decimal.toString()
                            }
                            history = history + [s"$displayString = ${displayString}"]
                        } catch (e: Exception) {
                            displayString = "Error"
                        }
                    }
                    else -> {
                        if (displayString == "0" || displayString == "Error") {
                            displayString = label
                        } else {
                            displayString += label
                        }
                    }
                }
            }
        )

        // Scientific grid (toggle)
        ButtonGrid(
            items = scientificGrid,
            mode = "scientific",
            onPress = { label ->
                // Scientific functions
                when (label) {
                    "Del" -> {
                        displayString = if (displayString.length > 1) displayString.dropLast() else "0"
                    }
                    "=" -> {
                        try {
                            val result = engine.evaluate(displayString)
                            displayString = when {
                                result.isExactFraction -> result.fraction.toString()
                                result.isBigInt -> result.bigInt.toString()
                                else -> result.decimal.toString()
                            }
                            history = history + [s"$displayString = ${displayString}"]
                        } catch (e: Exception) {
                            displayString = "Error"
                        }
                    }
                    else -> {
                        displayString += "(" + label + ")"
                    }
                }
            }
        )
    }
}