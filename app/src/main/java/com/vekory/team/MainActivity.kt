package com.vekory.team

import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { App() }
        }
    }
}

@Composable
fun App() {
    val prefs = LocalContext.current.getSharedPreferences("vk", 0)
    var theme by remember { mutableStateOf(prefs.getInt("theme", 0)) }
    var opacity by remember { mutableStateOf(prefs.getFloat("opacity", 0.22f)) }
    var tab by remember { mutableStateOf(0) }
    val chat = remember { mutableStateListOf<String>() }
    val haptic = LocalHapticFeedback.current
    val t = themes[theme]
    val glass = Color.White.copy(alpha = if (t.dark) opacity / 2 else opacity)
    fun pick(i: Int) { theme = i; prefs.edit().putInt("theme", i).apply() }

    MaterialTheme(colorScheme = if (t.dark) darkColorScheme() else lightColorScheme()) {
        Surface(color = Color.Transparent, contentColor = if (t.dark) Color.White else Color(0xFF0D1B2A)) {
            Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(t.top, t.bottom))).padding(16.dp)) {
                Text("Vekory Team • Beta", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Column(Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp)) {
                    when (tab) {
                        0 -> Themes(glass, opacity, { opacity = it; prefs.edit().putFloat("opacity", it).apply() }, ::pick)
                        1 -> Chat(chat, glass, ::pick)
                        2 -> Cloud()
                        else -> {
                            Text("الحساب: مجاني")
                            Text("تسجيل الدخول والنسخ الاحتياطي وقفل التطبيق: لم تُنفذ بعد")
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().background(glass, RoundedCornerShape(32.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(32.dp)).padding(6.dp)) {
                    listOf("🎨\nالثيمات", "✨\nفيكوري AI", "☁️\nالسحابة", "⚙️\nالإعدادات").forEachIndexed { i, label ->
                        Box(Modifier.weight(1f)
                            .background(if (tab == i) Color(0x5529B6F6) else Color.Transparent, RoundedCornerShape(26.dp))
                            .clickable { tab = i; haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
                            .padding(8.dp), contentAlignment = Alignment.Center) {
                            Text(label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Themes(glass: Color, opacity: Float, onOpacity: (Float) -> Unit, pick: (Int) -> Unit) {
    themes.forEachIndexed { i, th ->
        Text(th.name, Modifier.fillMaxWidth().padding(vertical = 4.dp)
            .background(glass, RoundedCornerShape(16.dp))
            .clickable(enabled = !th.pro) { pick(i) }.padding(14.dp))
    }
    Text("شفافية الزجاج")
    Slider(value = opacity, onValueChange = onOpacity, valueRange = 0.05f..0.6f)
}

@Composable
fun ColumnScope.Chat(chat: MutableList<String>, glass: Color, pick: (Int) -> Unit) {
    var input by remember { mutableStateOf("") }
    LazyColumn(Modifier.weight(1f)) {
        items(chat) { Text(it, Modifier.fillMaxWidth().padding(4.dp).background(glass, RoundedCornerShape(12.dp)).padding(10.dp)) }
    }
    OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), placeholder = { Text("جرب: ليلي / نهاري / مساحة") })
    Button(onClick = {
        if (input.isBlank()) return@Button
        val reply = when {
            "ليلي" in input -> { pick(1); "تم تفعيل الوضع الليلي" }
            "نهاري" in input -> { pick(0); "تم تفعيل الوضع النهاري" }
            "مساحة" in input -> "حصتك 10GB"
            else -> "نموذج الذكاء الاصطناعي لم يُربط بعد"
        }
        chat.add("أنت: $input"); chat.add("فيكوري: $reply"); input = ""
    }) { Text("إرسال") }
}

@Composable
fun Cloud() {
    val context = LocalContext.current
    var result by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) context.contentResolver.query(uri, null, null, null, null)?.use { c ->
            val col = c.getColumnIndex(OpenableColumns.SIZE)
            if (c.moveToFirst() && col >= 0) result = Storage.check(0, c.getLong(col), false)
        }
    }
    Text("المساحة: 0 من 10GB")
    LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
    Button(onClick = { picker.launch("*/*") }) { Text("افحص ملف") }
    Text(result)
}
