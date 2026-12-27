package com.sagecalc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Python.isStarted()) Python.start(AndroidPlatform(this))
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { SageCalcApp() } }
    }
}

private val tabs = listOf("Calculator", "991 Mode", "Notebook", "Graph", "Catalog", "SageCell", "Settings")

@Composable
fun SageCalcApp() {
    var tab by remember { mutableStateOf("Calculator") }
    val context = LocalContext.current
    var settings by remember { mutableStateOf(SageSettingsStore.load(context)) }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("SageCalc", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Offline symbolic algebra · optional online SageMath", fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                tabs.forEach { name ->
                    if (tab == name) Button(onClick = { tab = name }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text(name, fontSize = 11.sp) }
                    else OutlinedButton(onClick = { tab = name }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text(name, fontSize = 11.sp) }
                }
            }
            when (tab) {
                "Calculator" -> CalculatorScreen(Modifier.weight(1f))
                "991 Mode" -> ScientificScreen(Modifier.weight(1f), settings.model, settings.angleUnit) { model, angle ->
                    settings = settings.copy(model = model, angleUnit = angle)
                    SageSettingsStore.save(context, settings)
                }
                "Notebook" -> NotebookScreen(Modifier.weight(1f))
                "Graph" -> GraphScreen(Modifier.weight(1f))
                "Catalog" -> FunctionCatalogScreen(Modifier.weight(1f))
                "Settings" -> SettingsScreen(Modifier.weight(1f), settings) { updated ->
                    SageSettingsStore.save(context, updated)
                    settings = updated
                }
                else -> SageCellScreen(Modifier.weight(1f), settings.endpoint, settings.apiKey)
            }
        }
    }
}

private val operations = listOf(
    "Evaluate" to "evaluate", "Simplify" to "simplify", "Factor" to "factor", "Expand" to "expand",
    "Differentiate" to "differentiate", "Integrate" to "integrate", "Solve" to "solve",
    "Determinant" to "matrix_det", "Matrix inverse" to "matrix_inverse",
    "Integer factorization" to "factorint", "Prime test" to "is_prime"
)

@Composable
private fun CalculatorScreen(modifier: Modifier = Modifier) {
    var expression by remember { mutableStateOf("factor(x^2 - 1)") }
    var variable by remember { mutableStateOf("x") }
    var result by remember { mutableStateOf("Ready. Enter an expression and choose an operation.") }
    var history by remember { mutableStateOf(emptyList<String>()) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun runOperation(operation: String) {
        val input = expression.trim(); if (input.isEmpty() || busy) return
        val symbol = variable.trim().ifEmpty { "x" }
        scope.launch {
            busy = true
            result = withContext(Dispatchers.IO) { callPython(operation, input, symbol) }
            history = (listOf("$input  →  $result") + history).take(30)
            busy = false
        }
    }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(expression, { expression = it }, Modifier.fillMaxWidth(), label = { Text("Expression") }, minLines = 2,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii))
        OutlinedTextField(variable, { variable = it }, Modifier.fillMaxWidth(), label = { Text("Variable") }, singleLine = true)
        operations.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { (label, op) -> Button(onClick = { runOperation(op) }, enabled = !busy, modifier = Modifier.weight(1f)) { Text(label) } }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        ResultCard(result)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { expression = ""; result = "" }) { Text("Clear") }
            OutlinedButton(onClick = { history = emptyList() }) { Text("Clear history") }
        }
        if (history.isNotEmpty()) {
            Text("Recent calculations", fontWeight = FontWeight.SemiBold)
            history.forEach { Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun ResultCard(value: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Result", fontWeight = FontWeight.SemiBold)
            Text(value, fontSize = 17.sp)
        }
    }
}

private data class NotebookCellState(val id: Int, val code: String, val output: String = "Not run")

@Composable
private fun NotebookScreen(modifier: Modifier = Modifier) {
    var cells by remember { mutableStateOf(listOf(NotebookCellState(1, "factor(x^2 - 1)"))) }
    var nextId by remember { mutableIntStateOf(2) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun runCell(index: Int) {
        if (busy || index !in cells.indices) return
        val cell = cells[index]
        scope.launch {
            busy = true
            val output = withContext(Dispatchers.IO) { callPython("notebook_cell", cell.code, "x") }
            cells = cells.toMutableList().also { it[index] = cell.copy(output = output) }
            busy = false
        }
    }
    Column(modifier.fillMaxSize().padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Notebook", fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = { cells = cells + NotebookCellState(nextId++, "") }, enabled = !busy) { Text("+ Cell") }
            Button(onClick = {
                if (!busy) scope.launch {
                    busy = true
                    for (i in cells.indices) {
                        val c = cells[i]
                        val out = withContext(Dispatchers.IO) { callPython("notebook_cell", c.code, "x") }
                        cells = cells.toMutableList().also { it[i] = c.copy(output = out) }
                    }
                    busy = false
                }
            }, enabled = !busy) { Text("Run all") }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 6.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            itemsIndexed(cells, key = { _, c -> c.id }) { index, cell ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("In [${index + 1}]", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { runCell(index) }, enabled = !busy) { Text("Run") }
                            TextButton(onClick = { cells = cells.filterNot { it.id == cell.id } }, enabled = cells.size > 1 && !busy) { Text("Delete") }
                        }
                        OutlinedTextField(cell.code, { value -> cells = cells.toMutableList().also { it[index] = cell.copy(code = value) } }, Modifier.fillMaxWidth(), minLines = 2, label = { Text("Python/SymPy expression or assignment") })
                        Text("Out: ${cell.output}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun GraphScreen(modifier: Modifier = Modifier) {
    var expression by remember { mutableStateOf("sin(x)") }
    var minX by remember { mutableStateOf("-10") }
    var maxX by remember { mutableStateOf("10") }
    var points by remember { mutableStateOf<List<Pair<Double, Double?>>>(emptyList()) }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("2D Function Plotter", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        OutlinedTextField(expression, { expression = it }, Modifier.fillMaxWidth(), label = { Text("f(x)") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(minX, { minX = it }, Modifier.weight(1f), label = { Text("X minimum") }, singleLine = true)
            OutlinedTextField(maxX, { maxX = it }, Modifier.weight(1f), label = { Text("X maximum") }, singleLine = true)
        }
        Button(onClick = {
            if (!busy) scope.launch {
                busy = true; error = ""
                val answer = withContext(Dispatchers.IO) { callPython("plot2d", expression, "x", minX, maxX, "401") }
                try {
                    val json = JSONArray(answer)
                    points = (0 until json.length()).map { i ->
                        val row = json.getJSONArray(i)
                        row.getDouble(0) to if (row.isNull(1)) null else row.getDouble(1)
                    }
                } catch (_: Exception) { error = answer; points = emptyList() }
                busy = false
            }
        }, enabled = !busy) { Text(if (busy) "Plotting…" else "Plot function") }
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        if (points.isNotEmpty()) {
            FunctionPlot(points, Modifier.fillMaxWidth().height(300.dp))
            Text("${points.size} samples · touch-friendly static plot", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else Text("Enter an expression such as sin(x), x^2, or exp(-x^2).", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FunctionPlot(points: List<Pair<Double, Double?>>, modifier: Modifier = Modifier) {
    val valid = points.mapNotNull { (x, y) -> y?.takeIf { it.isFinite() }?.let { x to it } }
    if (valid.isEmpty()) return
    val xMin = points.first().first; val xMax = points.last().first
    val rawMin = valid.minOf { it.second }; val rawMax = valid.maxOf { it.second }
    val pad = ((rawMax - rawMin) * 0.08).takeIf { it > 1e-9 } ?: 1.0
    val yMin = rawMin - pad; val yMax = rawMax + pad
    Canvas(modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f))) {
        val left = 42f; val right = size.width - 12f; val top = 12f; val bottom = size.height - 28f
        fun sx(x: Double) = left + ((x - xMin) / (xMax - xMin)).toFloat() * (right - left)
        fun sy(y: Double) = bottom - ((y - yMin) / (yMax - yMin)).toFloat() * (bottom - top)
        for (i in 0..5) {
            val gx = left + (right-left) * i / 5f
            val gy = top + (bottom-top) * i / 5f
            drawLine(Color.Gray.copy(alpha=.28f), Offset(gx,top), Offset(gx,bottom), 1f)
            drawLine(Color.Gray.copy(alpha=.28f), Offset(left,gy), Offset(right,gy), 1f)
        }
        if (xMin <= 0 && xMax >= 0) drawLine(Color.Gray, Offset(sx(0.0),top), Offset(sx(0.0),bottom), 1.5f)
        if (yMin <= 0 && yMax >= 0) drawLine(Color.Gray, Offset(left,sy(0.0)), Offset(right,sy(0.0)), 1.5f)
        var path = Path(); var started = false
        points.forEach { (x,y) ->
            if (y == null || !y.isFinite() || y < yMin - (yMax-yMin)*3 || y > yMax + (yMax-yMin)*3) { started = false }
            else {
                val p = Offset(sx(x), sy(y))
                if (!started) { path.moveTo(p.x,p.y); started = true } else path.lineTo(p.x,p.y)
            }
        }
        drawPath(path, Color(0xFF42A5F5), style = Stroke(width=3f))
    }
}

@Composable
private fun SageCellScreen(modifier: Modifier = Modifier, endpoint: String, apiKey: String) {
    var code by remember { mutableStateOf("var('x')\nexpand((x + 1)^5)\nintegral(sin(x), x)") }
    var output by remember { mutableStateOf("SageCell runs code on the SageMath.org server. Internet connection required.") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Online SageMath", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Server: $endpoint\nPublic SageCell needs no API key. Private-server tokens are configured in Settings.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(code, { code = it }, Modifier.fillMaxWidth().heightIn(min = 180.dp), label = { Text("SageMath code") }, minLines = 7)
        Button(onClick = {
            if (!busy && code.isNotBlank()) scope.launch {
                busy = true
                output = withContext(Dispatchers.IO) { runSageCell(code, endpoint, apiKey) }
                busy = false
            }
        }, enabled = !busy && code.isNotBlank()) { Text(if (busy) "Running on SageCell…" else "Run on SageMath") }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        ResultCard(output)
    }
}

private fun runSageCell(code: String, endpoint: String, apiKey: String): String {
    var connection: HttpURLConnection? = null
    return try {
        val serviceUrl = endpoint.trim().trimEnd('/') + "/service"
        connection = (URL(serviceUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; connectTimeout = 15000; readTimeout = 60000; doOutput = true
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
            // Public SageCell does not use API keys. Only send a bearer token to a custom endpoint.
            if (apiKey.isNotBlank() && endpoint.startsWith("https://") && !endpoint.contains("sagecell.sagemath.org", ignoreCase = true)) {
                setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
            }
        }
        val body = "code=" + URLEncoder.encode(code, "UTF-8")
        connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val raw = stream.bufferedReader().use { it.readText() }
        if (status !in 200..299) return "SageCell HTTP $status: $raw"
        val json = JSONObject(raw)
        if (!json.optBoolean("success", true)) return json.optString("error", json.optString("stderr", raw))
        val chunks = mutableListOf<String>()
        listOf("stdout", "stderr").forEach { key ->
            val value = json.optString(key, "")
            if (value.isNotBlank() && value != "null") chunks.add(value)
        }
        val data = json.optJSONArray("data")
        if (data != null) {
            for (i in 0 until data.length()) {
                val item = data.optJSONObject(i) ?: continue
                listOf("stdout", "stderr", "text", "html").forEach { key ->
                    val value = item.optString(key, "")
                    if (value.isNotBlank() && value != "null") chunks.add(value)
                }
            }
        }
        chunks.joinToString("\n").ifBlank { raw }
    } catch (e: Exception) {
        "Could not reach SageCell: ${e.message ?: e.javaClass.simpleName}"
    } finally { connection?.disconnect() }
}

fun callPython(operation: String, vararg args: String): String = try {
    Python.getInstance().getModule("sagecalc").callAttr(operation, *args).toString()
} catch (e: Throwable) { "Error: ${e.message ?: e.javaClass.simpleName}" }
