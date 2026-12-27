package com.sagecalc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Python.isStarted()) Python.start(AndroidPlatform(this))
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                SageCalcApp()
            }
        }
    }
}

@Composable
fun SageCalcApp() {
    var expression by remember { mutableStateOf("factor(x^2 - 1)") }
    var variable by remember { mutableStateOf("x") }
    var result by remember { mutableStateOf("Ready. Enter an expression and choose an operation.") }
    var history by remember { mutableStateOf(emptyList<String>()) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun runOperation(operation: String) {
        val input = expression.trim()
        if (input.isEmpty() || busy) return
        val symbol = variable.trim().ifEmpty { "x" }
        scope.launch {
            busy = true
            val output = withContext(Dispatchers.IO) {
                try {
                    Python.getInstance().getModule("sagecalc")
                        .callAttr(operation, input, symbol).toString()
                } catch (error: Throwable) {
                    "Error: ${error.message ?: error.javaClass.simpleName}"
                }
            }
            result = output
            history = (listOf("$input  →  $output") + history).take(20)
            busy = false
        }
    }

    val actions = listOf(
        "Evaluate" to "evaluate",
        "Simplify" to "simplify",
        "Factor" to "factor",
        "Expand" to "expand",
        "Differentiate" to "differentiate",
        "Integrate" to "integrate",
        "Solve" to "solve",
        "Determinant" to "matrix_det",
        "Matrix inverse" to "matrix_inverse",
        "Integer factorization" to "factorint",
        "Prime test" to "is_prime"
    )

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("SageCalc", fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("Android computer algebra", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Engine: embedded Python + SymPy · works offline", fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary)

            OutlinedTextField(
                value = expression,
                onValueChange = { expression = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Expression") },
                minLines = 2,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
            )
            OutlinedTextField(
                value = variable,
                onValueChange = { variable = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Variable (for calculus and solving)") },
                singleLine = true
            )

            actions.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { (label, operation) ->
                        Button(
                            onClick = { runOperation(operation) },
                            enabled = !busy,
                            modifier = Modifier.weight(1f)
                        ) { Text(label) }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            if (busy) Text("Calculating…", color = MaterialTheme.colorScheme.primary)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Result", fontWeight = FontWeight.SemiBold)
                    Text(result, fontSize = 18.sp)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { expression = ""; result = "" }, modifier = Modifier.weight(1f)) {
                    Text("Clear")
                }
                OutlinedButton(onClick = { history = emptyList() }, modifier = Modifier.weight(1f)) {
                    Text("Clear history")
                }
            }
            if (history.isNotEmpty()) {
                Text("Recent calculations", fontWeight = FontWeight.SemiBold)
                history.forEach { entry ->
                    Text(entry, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("SymPy provides offline symbolic algebra. This is not a full SageMath runtime; online SageCell integration remains a separate step.",
                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
