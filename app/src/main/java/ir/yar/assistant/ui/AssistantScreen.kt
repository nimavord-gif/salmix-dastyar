package ir.yar.assistant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.yar.assistant.apps.LaunchableApp
import ir.yar.assistant.matcher.AppMatch

@Composable
fun AssistantScreen(
    isModelReady: Boolean,
    isListening: Boolean,
    statusText: String,
    recognizedText: String,
    candidates: List<AppMatch>,
    installedApps: List<LaunchableApp>,
    showAliasManager: Boolean,
    onMicClick: () -> Unit,
    onAppSelected: (LaunchableApp) -> Unit,
    onOpenDefaultAssistantSettings: () -> Unit,
    onToggleAliasManager: () -> Unit,
    onSaveCustomAliases: (String, List<String>) -> Unit,
    getCustomAliases: (String) -> List<String>
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF0F172A) // High-contrast dark slate
        ) {
            if (showAliasManager) {
                AliasManagerScreen(
                    apps = installedApps,
                    getCustomAliases = getCustomAliases,
                    onSave = onSaveCustomAliases,
                    onClose = onToggleAliasManager
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top bar for family setup
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = onOpenDefaultAssistantSettings) {
                            Text("تنظیم دستیار پیش‌فرض", color = Color(0xFF93C5FD), fontSize = 15.sp)
                        }
                        TextButton(onClick = onToggleAliasManager) {
                            Text("نام‌های سفارشی", color = Color(0xFF93C5FD), fontSize = 15.sp)
                        }
                    }

                    // Center status & recognized text
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusText,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 34.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (recognizedText.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF1E293B), RoundedCornerShape(16.dp))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "«$recognizedText»",
                                    color = Color(0xFFFDE047),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Large disambiguation buttons when multiple apps match
                        if (candidates.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(20.dp))
                            candidates.forEach { match ->
                                Button(
                                    onClick = { onAppSelected(match.app) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .height(64.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                                ) {
                                    Text(
                                        text = match.app.label,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Giant high-contrast Microphone button
                    Button(
                        onClick = onMicClick,
                        enabled = isModelReady,
                        modifier = Modifier.size(160.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isListening) Color(0xFFEF4444) else Color(0xFF22C55E),
                            disabledContainerColor = Color(0xFF475569)
                        )
                    ) {
                        Text(
                            text = if (isListening) "توقف" else "بگو",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun AliasManagerScreen(
    apps: List<LaunchableApp>,
    getCustomAliases: (String) -> List<String>,
    onSave: (String, List<String>) -> Unit,
    onClose: () -> Unit
) {
    var editingApp by remember { mutableStateOf<LaunchableApp?>(null) }
    var aliasInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "تنظیم نام فارسی برنامه‌ها",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Button(onClick = onClose) {
                Text("بازگشت")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(apps, key = { it.packageName }) { app ->
                val custom = getCustomAliases(app.packageName)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.label, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            if (custom.isNotEmpty()) {
                                Text(
                                    text = "نام‌های شما: ${custom.joinToString("، ")}",
                                    color = Color(0xFF93C5FD),
                                    fontSize = 14.sp
                                )
                            }
                        }
                        TextButton(onClick = {
                            editingApp = app
                            aliasInput = custom.joinToString("، ")
                        }) {
                            Text("ویرایش", color = Color(0xFFFDE047))
                        }
                    }
                }
            }
        }
    }

    editingApp?.let { target ->
        AlertDialog(
            onDismissRequest = { editingApp = null },
            title = { Text("نام‌های جایگزین برای ${target.label}") },
            text = {
                Column {
                    Text("نام‌ها را با ویرگول جدا کنید (مثلاً: برنامه نوه، عکس):", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = aliasInput,
                        onValueChange = { aliasInput = it },
                        singleLine = false
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val list = aliasInput.split(",", "،").map { it.trim() }.filter { it.isNotEmpty() }
                    onSave(target.packageName, list)
                    editingApp = null
                }) {
                    Text("ذخیره")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingApp = null }) {
                    Text("لغو")
                }
            }
        )
    }
}
