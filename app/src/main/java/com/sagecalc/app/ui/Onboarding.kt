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
import androidx.compose.material3.Button
import androidx.compose.foundation.Image
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sagecalc.app.domain.ExactValue

/**
 * Onboarding screen shown on first launch with 3 pre-loaded examples.
 * Swipe to dismiss or skip. Progresses through factor, integrate, matrix examples.
 */
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember { mutableStateOf(1) }

    val examples = listOf(
        // Step 1: Factor x^2 - 1
        Triple("factor(x^2 - 1)", "Factor a polynomial",
         "This uses Sage-like syntax with SymPy offline.\nResult: (x - 1)(x + 1)"),
        // Step 2: integrate(sin(x), x)
        Triple("integrate(sin(x), x)", "Compute an integral",
         "Uses offline CAS (SymPy) or SageCell online.\nResult: -cos(x)"),
        // Step 3: Matrix eigenvalue example
        Triple("A = matrix([[1,2],[3,4]]); A.eigenvalues()", "Matrix eigenvalues",
         "2x2 matrix eigenvalue computation.\nUses Chaquopy embedded Python + SymPy.")
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Step indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Step ${step} of ${examples.size}", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.weight(1f))
                if (step < examples.size) {
                    Button(onClick = { step++ }) {
                        Text("Next")
                    }
                } else {
                    Button(onClick = { onComplete }) {
                        Text("Get Started")
                    }
                }
                Button(onClick = { onSkip }) {
                    Text("Skip")
                }
            }

            // Example content
            Surface(
                modifier = Modifier.fillMaxWidth().height(400.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${step}. ${examples[step - 1].second}",
                        style = MaterialTheme.typography.headline6,
                        textAlignment = Alignment.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    // Code example
                    TextField(
                        value = examples[step - 1].first,
                        onValueChange = {},
                        placeholder = { Text("expression") },
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        readOnly = true
                    )
                    Spacer(Modifier.height(8.dp))
                    // Description
                    Text(
                        text = examples[step - 1].third,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlignment = Alignment.Center,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha: 0.6),
                        maxLines = 3,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }

            // Navigation hints
            if (step < examples.size) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .height(40.dp),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Text(
                        text = "Swipe up for more • Tap to try in calculator",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha: 0.5)
                    )
                }
            }
        }
    }
}