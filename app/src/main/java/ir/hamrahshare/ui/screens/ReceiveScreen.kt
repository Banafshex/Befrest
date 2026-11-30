package ir.hamrahshare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamrahshare.ui.components.BefrestCard
import ir.hamrahshare.ui.components.PulsingDot
import ir.hamrahshare.ui.components.SectionHeader
import ir.hamrahshare.ui.theme.BefrestColors

@Composable
fun ReceiveScreen(ip: String, port: Int, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("دریافت فایل", onBack)
        BefrestCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                PulsingDot(size = 16.dp)
                Text(
                    "این دستگاه آماده دریافت فایل است",
                    color = BefrestColors.TextMain,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center
                )
                Surface(color = BefrestColors.SurfaceHigh, shape = RoundedCornerShape(14.dp)) {
                    Text(
                        "http://$ip:$port",
                        color = BefrestColors.Primary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
        BefrestCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("راهنما", color = BefrestColors.TextMain, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("۱. هر دو دستگاه را به یک شبکه Wi-Fi مشترک وصل کن.", color = BefrestColors.TextDim, fontSize = 13.sp, lineHeight = 19.sp)
                Text("۲. در دستگاه فرستنده، وارد بخش «ارسال فایل» شو.", color = BefrestColors.TextDim, fontSize = 13.sp, lineHeight = 19.sp)
                Text("۳. نام این دستگاه را از لیست انتخاب کن و فایل را بفرست.", color = BefrestColors.TextDim, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}
