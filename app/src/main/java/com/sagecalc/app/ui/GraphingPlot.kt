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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * 2D plotting: y = f(x), parametric, polar, implicit plots
 * Uses Plotly.js bundled in the APK (no runtime CDN dependency)
 */
@Composable
fun TwoDPlot(
    /** Sage/Python expression, e.g. "sin(x)", "x^2", "x*cos(x)" */
    expression: String,

    /** X-range */
    xRange: String = "-10..10",

    /** Y-range (auto if "auto") */
    yRange: String = "auto",

    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Start,
            horizontalAlignment = Alignment.Start
        ) {
            // Plot header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2D Plot: y = f(x)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.weight(1f))
                // Toggle button for auto/ranges
                Text(
                    text = "R: $xRange × $yRange",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5),
                )
            }

            // Plot placeholder with instructions
            Text(
                text = /* In real app: WebView with Plotly would show the plot */
                    "Plot placeholder:\n" +
                    "Expression: $expression\n" +
                    "Range: $xRange × $yRange\n" +
                    "\n" +
                    "Features (when WebView integrated):\n" +
                    "• Pinch zoom & pan\n" +
                    "• Trace mode: show coordinates\n" +
                    "• Roots/intersections marked\n" +
                    "• Extrema (max/min) highlighted\n" +
                    "• Export as PNG",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

/**
 * 3D surface plot: z = f(x,y)
 */
@Composable
fun ThreeDPlot(
    /** Sage/Python expression, e.g. "sin(x)*cos(y)", "x**2 + y**2" */
    expression: String,

    /** X and Y ranges */
    xRange: String = "-5..5",
    yRange: String = "-5..5",

    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Start,
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "3D Surface Plot: z = f(x,y)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "R: $xRange × $yRange",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5),
                )
            }

            Text(
                text = "3D plot placeholder:\n" +
                    "Expression: $expression\n" +
                    "Range: $xRange × $yRange\n" +
                    "\n" +
                    "Features (when WebView integrated):\n" +
                    "• Rotate with mouse/touch\n" +
                    "• Zoom pinch\n" +
                    "• Surface shading\n" +
                    "• Export as PNG",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

/**
 * Common plot controls shared across plot types
 */
@Composable
fun PlotControls(
    onRangeChanged: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // X range input
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(40.dp)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "X:",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5),
            )
        }

        Box(
            modifier = Modifier
                .width(120.dp)
                .height(40.dp)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.CenterStart
        ) {
            // Range input - simplified
            Text(
                text = "auto", // Would be editable field
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        // Y range input
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(40.dp)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Y:",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5),
            )
        }

        Box(
            modifier = Modifier
                .width(120.dp)
                .height(40.dp)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "auto",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        // Action buttons
        Button(
            onClick = {},
            modifier = Modifier.size(36.dp)
        ) {
            Text("Zoom")
        }

        Button(
            onClick = {},
            modifier = Modifier.size(36.dp)
        ) {
            Text("Trace")
        }

        Button(
            onClick = {},
            modifier = Modifier.size(36.dp)
        ) {
            Text("Export PNG")
        }
    }
}