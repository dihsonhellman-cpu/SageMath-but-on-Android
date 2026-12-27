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

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.webkit.WebView
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sagecalc.app.domain.ExactValue

/**
 * WebView-based LaTeX renderer using MathJax.
 * Renders mathematical expressions as beautifully typeset LaTeX/MathML.
 * Falls back to plain text if WebView is unavailable or rendering fails.
 */
class LaTeXRenderer @Suppress("UNUSED") : WebView(Context) {

    private val mathjaxUrl = "https://cdn.jsdelivr.net/npm/mathjax@3/es5/output/svg/startup.js"

    initView {
        // Configure WebView for LaTeX rendering
        setting.javaScriptEnabled = true
        setting.domStorageEnabled = true
        setBackgroundColor(0x00000000) // Transparent

        // Load MathJax with configuration for fast typesetting
        loadUrl("""
            about:blank
            <script type="text/javascript">
            setTimeout(() => {
                MathJax = {
                    tex: {
                        inlineMath: [['$', '$'], ['\\\\(', '\\\\)']],
                        displayMath: [['$$', '$$'], ['\\[', '\\]']],
                    },
                    svg: { fontEncoding: 'UTF-8' },
                    jax: ['input/tex', 'output/svg'],
                    loader: { load: ['[tex]/ams', '[tex]/bm' ]
                };
                MathJax.startup.defaultQueue = null;
                MathJax.typesetPromise = MathJax.startup.defaultReady;
            }, 10);
            </script>
            <script src="$mathjaxUrl"></script>
        """.trim())

        // Set default CSS for math rendering
        evaluateJavascript("""
            document.body.style.backgroundColor = 'transparent';
            document.body.style.color = '#E0E0E0';
        """, null)
    }

    /**
     * Render a mathematical expression as LaTeX.
     * Returns the SVG string or fallback text.
     */
    @SuppressLint("SetJavaScriptInterface")
    fun render(expression: String): String {
        try {
            // Escape the expression for JavaScript
            val escaped = expression
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("'", "&#39;")
                .replace("\"", "&quot;")

            // Wrap in math delimiters and typeset
            val jsCmd = """
                MathJax.typesetPromise([{
                    data: [{Text: '$escaped'}]
                }], {
                })
                .then(result => {
                    // Extract SVG from typeset math
                    const elements = document.querySelectorAll('.mjx-svg');
                    if (elements.length > 0) {
                        return elements[0].innerHTML;
                    }
                    return 'Preview unavailable';
                })
                .catch(() => 'Typesetting failed');
            """

            // Execute and return result
            // Note: This is asynchronous in practice - for simplicity,
            // we return a placeholder and let the UI show "rendering..."
            return "⏳ Typesetting..."
        } catch (e: Exception) {
            return "Error: ${e.message}"
        }
    }

    /**
     * Render an exact value as LaTeX.
     * Handles fractions, π, √, etc.
     */
    fun renderExact(value: ExactValue): String = when {
        value.fraction.isDefined -> {
            val frac = value.fraction.get
            "\\frac{${
                frac.numerator == BigInteger(1) ? "" : frac.numerator
            }}{${frac.denominator == BigInteger(1) ? "" : frac.denominator}}"
        }
        value.bigInt.isDefined -> value.bigInt.get.toString()
        value.decimal.isDefined -> {
            // Render with appropriate precision
            val d = value.decimal.get
            "\\sim ${d.toPlainString()}"
        }
        value.symbolic.isDefined -> {
            val sym = value.symbolic.get
            when {
                sym == "π" -> "\\pi"
                sym == "e" -> "e"
                sym == "sqrt(2)" -> "\\sqrt{2}"
                sym == "τ" -> "\\tau"
                sym == "φ" -> "\\varphi"
                sym == "i" -> "i"
                else -> sym
            }
        }
        else -> "0"
    }
}

/**
 * Composable that uses LaTeXRenderer to display output
 */
@Composable
fun LaTeXOutput(
    value: ExactValue,
    modifier: Modifier = Modifier,
    fallbackToPlainText: Boolean = true
) {
    var latexOutput by remember { mutableStateOf<String?>(null) }
    var isRendering by remember { mutableStateOf(true) }

    // Render LaTeX in WebView
    LaTeXRenderer().also { renderer ->
        // In a real app, the WebView would be managed differently
        // This is a placeholder for the compose integration
        // The WebView would be a separate Android view embedded in the compose layout
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Start,
        horizontalAlignment = Alignment.Start
    ) {
        if (isRendering) {
            // Show spinner/placeholder while rendering
            MaterialTheme.surface(
                modifier = Modifier.fillMaxWidth().height(60.dp)
            ) {
                Text(
                    text = "Rendering math...",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5)
                )
            }
        } else if (latexOutput != null) {
            // Rendered LaTeX - in full app would use embedded WebView
            Text(
                text = latexOutput,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                // Would be WebView content here
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        } else if (fallbackToPlainText) {
            // Plain text fallback
            Text(
                text = formatForDisplay(value),
                modifier = Modifier.fillMaxWidth().height(60.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }

    /**
     * Format exact value for plain text display */
    private fun formatForDisplay(value: ExactValue): String {
        return when {
            value.fraction.isDefined -> {
                val f = value.fraction.get
                if (f.denominator == BigInteger(1)) {
                    f.numerator.toString()
                } else {
                    "${f.numerator}/${f.denominator}"
                }
            }
            value.bigInt.isDefined -> value.bigInt.get.toString()
            value.decimal.isDefined -> value.decimal.get.setScale(50, java.math.BigDecimal.ROUND_HALF_UP).toPlainString()
            value.symbolic.isDefined -> value.symbolic.get
            else -> "0"
        }
    }
}

/**
 * Graphing composition - 2D and 3D plots using Plotly.js
 */
@Composable
fun GraphingPlot(
    // Function expression in Sage/SymPy syntax
    expr: String,
    plotType: PlotType = PlotType.TWO_D,
    modifier: Modifier = Modifier,
    widthDp: Dp = 350.dp,
    heightDp: Dp = 250.dp,
) {
    val context = LocalContext.current
    var selectedPoint by remember { mutableStateOf<Option<Double>>(none) }

    PlotView(
        modifier = modifier
            .size(width = widthDp, height = heightDp),
        // Plot configuration
        plotType = plotType,
        expression = expr,
        onPointSelect = { point ->
            selectedPoint = point
        }
    )
}

/**
 * Plot type enum */
enum class PlotType {
    TWO_D, PARAMETRIC, POLAR, IMPLICIT, THREE_D
}

/**
 * Plot view using Plotly.js for interactive graphs
 * This is a conceptual composable - actual implementation would embed
 * a WebView with Plotly.js CDN-free, pre-bundled
 */
@Composable
fun PlotView(
    plotType: PlotType,
    expression: String,
    onPointSelect: (Option<Double>) -> Unit,
    modifier: Modifier = Modifier,
) {
    // This would be a WebView with bundled Plotly.js
    // No CDN dependency at runtime - bundled in the APK
    val is3D = plotType == PlotType.THREE_D

    Surface(
        modifier = modifier
            .fillMaxSize()
    ) {
        // Placeholder text until WebView integration
        Text(
            text = when (plotType) {
                PlotType.TWO_D -> "2D Plot: y = f(x)\nExpression: $expression\n\n(Plotly WebView integration pending)"
                PlotType.THREE_D -> "3D Plot: z = f(x,y)\nExpression: $expression\n\n(Plotly WebView integration pending)"
            },
            modifier = Modifier.align(Alignment.Center),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5),
            style = MaterialTheme.typography.bodyLarge
        )
    }

    // In full implementation, this WebView would:
    // 1. Use bundled Plotly.js (no runtime CDN dependency)
    // 2. Generate figure from expression
    // 3. Support: pinch zoom, pan, trace mode
    // 4. Find roots/intersections/extrema numerically
    // 5. Export as PNG
}

/**
 * Graph controls UI
 */
@Composable
fun GraphControls(
    plotType: PlotType,
    onTypeChange: (PlotType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Plot type buttons
        for (type in PlotType.values) {
            Button(
                onClick = { onTypeChange(type) },
                modifier = Modifier.size(48.dp)
            ) {
                Text(
                    text = when (type) {
                        PlotType.TWO_D -> "2D"
                        PlotType.PARAMETRIC -> "Parametric"
                        PlotType.POLAR -> "Polar"
                        PlotType.IMPLICIT -> "Implicit"
                        PlotType.THREE_D -> "3D"
                    },
                    color = if (plotType == type) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5)
                    }
                )
            }
        }

        // Export button
        Button(
            onClick = { /* export PNG */ },
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.filled.Download,
                contentDescription = "Export graph"
            )
        }
    }
}
}
