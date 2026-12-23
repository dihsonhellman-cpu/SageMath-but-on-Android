package com.sagecalc.app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
class MainActivity : ComponentActivity() {
 override fun onCreate(b: Bundle?) {
  super.onCreate(b)
  if (!Python.isStarted()) Python.start(AndroidPlatform(this))
  setContent { MaterialTheme { Calc() } }
 }
}
@Composable fun Calc() {
 var input by remember { mutableStateOf("diff(x**2, x)") }
 var out by remember { mutableStateOf("") }
 Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
  Text("YourCalc", style = MaterialTheme.typography.headlineMedium)
  OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth())
  Button(onClick = {
   out = try {
    val py = Python.getInstance()
    val m = py.getModule("sympy")
    val x = m.callAttr("symbols", "x")
    val d = py.getBuiltins().callAttr("dict")
    d.callAttr("__setitem__", "x", x)
    val e = py.getModule("sympy.parsing.sympy_parser").callAttr("parse_expr", input, d)
    e.callAttr("doit").toString()
   } catch (ex: Exception) { "Error: " + ex.message }
  }, Modifier.fillMaxWidth()) { Text("Evaluate") }
  Text(out, style = MaterialTheme.typography.titleLarge)
 }
}
