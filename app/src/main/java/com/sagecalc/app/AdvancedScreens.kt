package com.sagecalc.app

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import java.security.KeyStore

private const val DEFAULT_SAGE_ENDPOINT = "https://sagecell.sagemath.org"

data class SageCalcSettings(
    val endpoint: String = DEFAULT_SAGE_ENDPOINT,
    val apiKey: String = "",
    val model: String = "fx-991DE CW",
    val angleUnit: String = "DEG"
)

object SageSettingsStore {
    private const val PREFS = "sagecalc_preferences"
    private const val KEY_ALIAS = "sagecalc_sagecell_token_v1"

    fun load(context: Context): SageCalcSettings {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return SageCalcSettings(
            endpoint = p.getString("endpoint", DEFAULT_SAGE_ENDPOINT) ?: DEFAULT_SAGE_ENDPOINT,
            apiKey = decrypt(p.getString("encrypted_api_key", null)),
            model = p.getString("model", "fx-991DE CW") ?: "fx-991DE CW",
            angleUnit = p.getString("angle_unit", "DEG") ?: "DEG"
        )
    }

    fun save(context: Context, settings: SageCalcSettings) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val e = p.edit().putString("endpoint", settings.endpoint.trim().trimEnd('/'))
            .putString("model", settings.model).putString("angle_unit", settings.angleUnit)
        if (settings.apiKey.isBlank()) e.remove("encrypted_api_key")
        else e.putString("encrypted_api_key", encrypt(settings.apiKey.trim()))
        e.apply()
    }

    private fun secretKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = store.getKey(KEY_ALIAS, null)
        if (existing is SecretKey) return existing
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
        return generator.generateKey()
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
    }

    private fun decrypt(value: String?): String {
        if (value.isNullOrBlank()) return ""
        return try {
            val bytes = Base64.decode(value, Base64.NO_WRAP)
            val iv = bytes.copyOfRange(0, 12)
            val payload = bytes.copyOfRange(12, bytes.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(payload), Charsets.UTF_8)
        } catch (_: Exception) { "" }
    }
}

private val calculatorModels = listOf("fx-991DE CW", "fx-991CW", "fx-991EX", "fx-570CW", "fx-570EX", "fx-82CW")

@Composable
fun SettingsScreen(modifier: Modifier = Modifier, settings: SageCalcSettings, onSave: (SageCalcSettings) -> Unit) {
    var endpoint by remember(settings.endpoint) { mutableStateOf(settings.endpoint) }
    var apiKey by remember(settings.apiKey) { mutableStateOf(settings.apiKey) }
    var model by remember(settings.model) { mutableStateOf(settings.model) }
    var angle by remember(settings.angleUnit) { mutableStateOf(settings.angleUnit) }
    var expanded by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("SageMath connection", fontWeight = FontWeight.SemiBold)
        OutlinedTextField(endpoint, { endpoint = it; saved = false }, Modifier.fillMaxWidth(), label = { Text("SageCell server URL") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri))
        OutlinedTextField(apiKey, { apiKey = it; saved = false }, Modifier.fillMaxWidth(), label = { Text("Optional private-server API key") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
        Text("The public SageCell server does not require an API key. The token is sent as a Bearer credential only to a custom server URL and is encrypted with Android Keystore on this device.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Calculator model profile", fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(model + "  ▾") }
            DropdownMenu(expanded, { expanded = false }) {
                calculatorModels.forEach { name -> DropdownMenuItem(text = { Text(name) }, onClick = { model = name; expanded = false; saved = false }) }
            }
        }
        Text("Angle unit", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("DEG", "RAD", "GRAD").forEach { unit ->
                if (angle == unit) Button(onClick = { angle = unit; saved = false }) { Text(unit) }
                else OutlinedButton(onClick = { angle = unit; saved = false }) { Text(unit) }
            }
        }
        Button(onClick = {
            val normalized = endpoint.trim().trimEnd('/')
            if (normalized.startsWith("https://")) {
                onSave(SageCalcSettings(normalized, apiKey, model, angle)); saved = true
            }
        }, enabled = endpoint.startsWith("https://")) { Text("Save settings") }
        if (saved) Text("Settings saved on this device.", color = MaterialTheme.colorScheme.primary)
        Divider()
        Text("Emulation note", fontWeight = FontWeight.SemiBold)
        Text("The calculator modes are original, compatible scientific-calculator workflows inspired by the selected model family. They do not contain Casio firmware or reproduce a licensed Casio emulator.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ScientificScreen(modifier: Modifier = Modifier, model: String, angleUnit: String, onSettings: (String, String) -> Unit) {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    var busy by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf("Calculate") }
    var modeMenu by remember { mutableStateOf(false) }
    var aux1 by remember { mutableStateOf("1, 2, 3, 4, 5") }
    var aux2 by remember { mutableStateOf("0") }
    var aux3 by remember { mutableStateOf("1") }
    var aux4 by remember { mutableStateOf("5") }
    val scope = rememberCoroutineScope()
    val keys = listOf(
        "sin(" to "sin(", "cos(" to "cos(", "tan(" to "tan(", "√" to "sqrt(",
        "asin(" to "asin(", "acos(" to "acos(", "atan(" to "atan(", "x²" to "^2",
        "log(" to "log(", "ln(" to "ln(", "eˣ" to "exp(", "xʸ" to "^",
        "π" to "pi", "e" to "E", "(" to "(", ")" to ")",
        "7" to "7", "8" to "8", "9" to "9", "÷" to "/",
        "4" to "4", "5" to "5", "6" to "6", "×" to "*",
        "1" to "1", "2" to "2", "3" to "3", "−" to "-",
        "0" to "0", "." to ".", "Ans" to "Ans", "+" to "+"
    )
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(model + " · Scientific", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Original ClassWiz-inspired mode", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = { onSettings(model, when (angleUnit) { "DEG" -> "RAD"; "RAD" -> "GRAD"; else -> "DEG" }) }) { Text(angleUnit) }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(expression.ifBlank { "0" }, fontSize = 20.sp)
                Text(result, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
        }
        Box {
            OutlinedButton(onClick = { modeMenu = true }) { Text("Mode: $mode  ▾") }
            DropdownMenu(modeMenu, { modeMenu = false }) {
                listOf("Calculate", "Statistics", "Base-N", "Table", "Equation", "Matrix", "Vector", "Distribution", "Binomial").forEach { item ->
                    DropdownMenuItem(text = { Text(item) }, onClick = { mode = item; modeMenu = false })
                }
            }
        }
        when (mode) {
            "Statistics" -> {
                OutlinedTextField(aux1, { aux1 = it }, Modifier.fillMaxWidth(), label = { Text("Data values, comma-separated") })
                Button(onClick = { if (!busy) scope.launch { busy = true; result = withContext(Dispatchers.IO) { callPython("statistics_summary", aux1) }; busy = false } }, enabled = !busy) { Text("Calculate statistics") }
                OutlinedTextField(aux2, { aux2 = it }, Modifier.fillMaxWidth(), label = { Text("Y values for linear regression") })
                Button(onClick = { if (!busy) scope.launch { busy = true; result = withContext(Dispatchers.IO) { callPython("linear_regression", aux1, aux2) }; busy = false } }, enabled = !busy) { Text("Linear regression (X vs Y)") }
            }
            "Base-N" -> {
                OutlinedTextField(aux1, { aux1 = it }, Modifier.fillMaxWidth(), label = { Text("Number") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(aux2, { aux2 = it }, Modifier.weight(1f), label = { Text("From base") })
                    OutlinedTextField(aux3, { aux3 = it }, Modifier.weight(1f), label = { Text("To base") })
                }
                Button(onClick = { if (!busy) scope.launch { busy = true; result = withContext(Dispatchers.IO) { callPython("base_convert", aux1, aux2, aux3) }; busy = false } }, enabled = !busy) { Text("Convert base") }
            }
            "Table" -> {
                OutlinedTextField(aux1, { aux1 = it }, Modifier.fillMaxWidth(), label = { Text("f(x)") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(aux2, { aux2 = it }, Modifier.weight(1f), label = { Text("Start") })
                    OutlinedTextField(aux3, { aux3 = it }, Modifier.weight(1f), label = { Text("End") })
                    OutlinedTextField(aux4, { aux4 = it }, Modifier.weight(1f), label = { Text("Step") })
                }
                Button(onClick = { if (!busy) scope.launch { busy = true; result = withContext(Dispatchers.IO) { callPython("table_values", aux1, "x", aux2, aux3, aux4) }; busy = false } }, enabled = !busy) { Text("Generate table") }
            }
            "Equation" -> {
                OutlinedTextField(expression, { expression = it }, Modifier.fillMaxWidth(), label = { Text("Equation, e.g. x^2 - 4 = 0") })
                Button(onClick = { if (!busy) scope.launch { busy = true; result = withContext(Dispatchers.IO) { callPython("solve", expression, "x") }; busy = false } }, enabled = !busy) { Text("Solve equation") }
            }
            "Matrix" -> {
                OutlinedTextField(aux1, { aux1 = it }, Modifier.fillMaxWidth(), label = { Text("Matrix, e.g. Matrix([[1,2],[3,4]])") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("det" to "matrix_det", "inverse" to "matrix_inverse", "transpose" to "matrix_transpose").forEach { (label, op) ->
                        OutlinedButton(onClick = { if (!busy) scope.launch { busy = true; result = withContext(Dispatchers.IO) { callPython(op, aux1) }; busy = false } }, enabled = !busy) { Text(label) }
                    }
                }
            }
            "Vector" -> {
                OutlinedTextField(aux1, { aux1 = it }, Modifier.fillMaxWidth(), label = { Text("Vector A, e.g. [1,2,3]") })
                OutlinedTextField(aux2, { aux2 = it }, Modifier.fillMaxWidth(), label = { Text("Vector B, e.g. [4,5,6]") })
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("dot", "cross", "add", "subtract", "norm").forEach { op ->
                        OutlinedButton(onClick = { if (!busy) scope.launch { busy = true; result = withContext(Dispatchers.IO) { callPython("vector_operation", aux1, aux2, op) }; busy = false } }, enabled = !busy, contentPadding = PaddingValues(horizontal = 4.dp)) { Text(op, fontSize = 10.sp) }
                    }
                }
            }
            "Distribution" -> {
                OutlinedTextField(aux1, { aux1 = it }, Modifier.fillMaxWidth(), label = { Text("x value") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(aux2, { aux2 = it }, Modifier.weight(1f), label = { Text("Mean") })
                    OutlinedTextField(aux3, { aux3 = it }, Modifier.weight(1f), label = { Text("Std. dev.") })
                }
                Button(onClick = { if (!busy) scope.launch { busy = true; result = withContext(Dispatchers.IO) { callPython("normal_cdf", aux1, aux2, aux3) }; busy = false } }, enabled = !busy) { Text("Normal CDF") }
            }
            "Binomial" -> {
                OutlinedTextField(aux1, { aux1 = it }, Modifier.fillMaxWidth(), label = { Text("Number of trials (n)") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(aux2, { aux2 = it }, Modifier.weight(1f), label = { Text("Successes (k)") })
                    OutlinedTextField(aux3, { aux3 = it }, Modifier.weight(1f), label = { Text("Probability p") })
                }
                Button(onClick = { if (!busy) scope.launch { busy = true; result = withContext(Dispatchers.IO) { callPython("binomial_probability", aux1, aux2, aux3) }; busy = false } }, enabled = !busy) { Text("Binomial probability") }
            }
        }
        if (mode == "Calculate") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { expression = ""; result = "0" }, modifier = Modifier.weight(1f)) { Text("AC") }
            OutlinedButton(onClick = { expression = expression.dropLast(1) }, modifier = Modifier.weight(1f)) { Text("DEL") }
            Button(onClick = {
                if (!busy && expression.isNotBlank()) scope.launch {
                    busy = true
                    result = withContext(Dispatchers.IO) { callPython("scientific_eval", expression, angleUnit, model) }
                    busy = false
                }
            }, enabled = !busy, modifier = Modifier.weight(1f)) { Text("=") }
        }
        keys.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { (label, token) ->
                    OutlinedButton(onClick = {
                        expression += if (token == "Ans") result else token
                    }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 10.dp)) { Text(label, fontSize = 12.sp) }
                }
            }
        }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        Text("Available modes include scientific calculations, statistics, base conversion, function tables, equations, matrices, vectors, normal distributions and binomial probabilities. Complex values are supported by the symbolic engine using I.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun FunctionCatalogScreen(modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    var entries by remember { mutableStateOf(emptyList<String>()) }
    var total by remember { mutableStateOf("Loading catalog…") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun search() {
        if (busy) return
        scope.launch {
            busy = true
            val count = withContext(Dispatchers.IO) { callPython("function_catalog_count") }
            total = "$count callable entries across SymPy namespaces"
            val raw = withContext(Dispatchers.IO) { callPython("function_catalog", query, "100") }
            entries = try {
                val a = JSONArray(raw)
                (0 until a.length()).map { i -> a.getJSONObject(i).optString("name") }
            } catch (_: Exception) { listOf(raw) }
            busy = false
        }
    }
    LaunchedEffect(Unit) { search() }
    Column(modifier.fillMaxSize().padding(12.dp)) {
        Text("Function catalog", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(total, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Search functions, modules or topics") }, singleLine = true)
        Button(onClick = { search() }, enabled = !busy) { Text(if (busy) "Searching…" else "Search catalog") }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(entries) { name ->
                Text(name, Modifier.fillMaxWidth().padding(vertical = 7.dp, horizontal = 4.dp), fontSize = 13.sp)
                Divider()
            }
        }
    }
}
