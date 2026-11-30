package ir.hamrahshare.ui.screens

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamrahshare.discovery.BefrestDevice
import ir.hamrahshare.discovery.NsdHelper
import ir.hamrahshare.ui.components.BefrestCard
import ir.hamrahshare.ui.components.PulsingDot
import ir.hamrahshare.ui.components.SectionHeader
import ir.hamrahshare.ui.theme.BefrestColors

@Composable
fun SendScreen(ip: String, port: Int, nsd: NsdHelper?, onBack: () -> Unit) {
    val context = LocalContext.current
    val handler = remember { Handler(Looper.getMainLooper()) }
    var devices by remember { mutableStateOf(listOf<BefrestDevice>()) }
    var selected by remember { mutableStateOf<BefrestDevice?>(null) }
    var fileUri by remember { mutableStateOf<Uri?>(null) }
    var fileName by remember { mutableStateOf<String?>(null) }
    var manual by remember { mutableStateOf(false) }
    var manualTarget by remember { mutableStateOf("http://$ip:$port") }
    var sending by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        nsd?.startDiscovery { devices = it }
        onDispose { nsd?.stopDiscovery() }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        fileUri = uri
        fileName = uri?.let { queryName(context, it) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("ارسال فایل", onBack)
        Text("دستگاه‌های گیرنده روی همان Wi-Fi:", color = BefrestColors.TextDim, fontSize = 13.sp)

        if (devices.isEmpty()) {
            BefrestCard {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PulsingDot()
                        Text("در حال جست‌وجوی دستگاه‌ها…", color = BefrestColors.TextMain, fontSize = 15.sp)
                    }
                    Text(
                        "مطمئن شو برنامه «بفرست» روی دستگاه گیرنده باز است.",
                        color = BefrestColors.TextDim,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                devices.forEach { device ->
                    BefrestCard(onClick = {
                        selected = device
                        manual = false
                    }) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                if (selected?.name == device.name) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (selected?.name == device.name) BefrestColors.Primary else BefrestColors.TextDim
                            )
                            Column {
                                Text(device.name, color = BefrestColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("${device.host}:${device.port}", color = BefrestColors.TextDim, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        if (manual) {
            OutlinedTextField(
                value = manualTarget,
                onValueChange = { manualTarget = it },
                label = { Text("آدرس دستگاه مقصد (مثلاً http://192.168.1.5:8765)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            TextButton(onClick = { manual = true }) { Text("ورود دستی آدرس دستگاه") }
        }

        HorizontalDivider(color = BefrestColors.Stroke)

        BefrestCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { picker.launch("*/*") }, enabled = !sending) {
                    Text("انتخاب فایل")
                }
                fileName?.let { Text(it, color = BefrestColors.TextMain, fontSize = 13.sp) }
                Button(
                    onClick = {
                        val uri = fileUri
                        val name = fileName ?: return@Button
                        val target = selected?.let { "http://${it.host}:${it.port}" } ?: manualTarget
                        if (uri == null || target.isBlank()) return@Button
                        sending = true
                        status = null
                        sendFile(context, handler, uri, name, target) { result ->
                            sending = false
                            status = result
                        }
                    },
                    enabled = !sending && fileUri != null && (selected != null || (manual && manualTarget.isNotBlank()))
                ) {
                    Text(if (sending) "در حال ارسال…" else "ارسال فایل")
                }
                if (sending) LinearProgressIndicator(Modifier.fillMaxWidth())
                status?.let { Text(it, color = BefrestColors.Accent, fontSize = 13.sp) }
            }
        }
    }
}

private fun sendFile(
    context: Context,
    handler: Handler,
    uri: Uri,
    name: String,
    target: String,
    onResult: (String) -> Unit
) {
    Thread {
        var ok = false
        var error: String? = null
        try {
            val url = java.net.URL(target.trimEnd('/') + "/upload?name=" + java.net.URLEncoder.encode(name, "UTF-8"))
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/octet-stream")
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    conn.outputStream.use { output -> input.copyTo(output) }
                }
                ok = conn.responseCode in 200..299
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            error = e.message
        }
        val result = if (ok) "ارسال «$name» با موفقیت انجام شد" else "ارسال ناموفق بود" + (error?.let { ": $it" } ?: "")
        handler.post { onResult(result) }
    }.start()
}

private fun queryName(context: Context, uri: Uri): String {
    var name = uri.lastPathSegment ?: "file_${System.currentTimeMillis()}"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (index >= 0 && cursor.moveToFirst()) name = cursor.getString(index) ?: name
    }
    return name.replace(Regex("[^\\p{L}\\p{N}._ -]"), "_")
}
