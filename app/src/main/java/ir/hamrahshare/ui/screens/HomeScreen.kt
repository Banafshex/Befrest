package ir.hamrahshare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamrahshare.ui.components.ActionCard
import ir.hamrahshare.ui.components.BefrestCard
import ir.hamrahshare.ui.components.PulsingDot
import ir.hamrahshare.ui.theme.BefrestColors

@Composable
fun HomeScreen(
    ip: String,
    port: Int,
    message: String,
    onSend: () -> Unit,
    onReceive: () -> Unit,
    onFiles: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        BefrestCard {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PulsingDot()
                    Text("آماده به کار", color = BefrestColors.Primary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Text(
                    "آدرس شبکه: $ip:$port",
                    color = BefrestColors.TextMain,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    "برای انتقال فایل، هر دو دستگاه باید به یک شبکه Wi-Fi متصل باشند.",
                    color = BefrestColors.TextDim,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            ActionCard("ارسال فایل", "انتخاب فایل و ارسال به دستگاه مقصد", Icons.Default.Upload, Modifier.weight(1f), onSend)
            ActionCard("دریافت فایل", "آماده دریافت روی شبکه Wi-Fi", Icons.Default.Download, Modifier.weight(1f), onReceive)
            ActionCard("فایل‌های من", "مدیریت فایل‌های دریافتی", Icons.Default.Folder, Modifier.weight(1f), onFiles)
        }
        if (message.isNotBlank()) {
            Text(message, color = BefrestColors.Accent, fontSize = 13.sp)
        }
    }
}
