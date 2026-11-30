package ir.hamrahshare

import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fi.iki.elonen.NanoHTTPD
import ir.hamrahshare.discovery.BefrestDevice
import ir.hamrahshare.discovery.NsdHelper
import ir.hamrahshare.net.ReceiveServer
import ir.hamrahshare.net.localIp
import ir.hamrahshare.ui.screens.FilesScreen
import ir.hamrahshare.ui.screens.HomeScreen
import ir.hamrahshare.ui.screens.ReceiveScreen
import ir.hamrahshare.ui.screens.SendScreen
import ir.hamrahshare.ui.theme.BefrestColors
import ir.hamrahshare.ui.theme.BefrestTheme
import java.io.File

class MainActivity : ComponentActivity() {

    private var server: ReceiveServer? = null
    private var nsd: NsdHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val folder = File(getExternalFilesDir(null), "Received").apply { mkdirs() }
        val receiveServer = ReceiveServer(folder)
        server = receiveServer
        try {
            receiveServer.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false)
        } catch (_: Exception) {
        }

        val modelName = Build.MODEL.replace(Regex("[^A-Za-z0-9]+"), "-").trim('-').ifEmpty { "Device" }
        val helper = NsdHelper(this)
        nsd = helper
        helper.register(receiveServer.listeningPort, "Befrest-$modelName")

        val message = mutableStateOf("")
        val mainHandler = Handler(Looper.getMainLooper())
        receiveServer.onFileReceived = { name ->
            mainHandler.post { message.value = "فایل «$name» دریافت شد" }
        }

        setContent {
            BefrestTheme {
                BefrestApp(folder, receiveServer.listeningPort, helper, message)
            }
        }
    }

    override fun onDestroy() {
        nsd?.unregister()
        server?.stop()
        super.onDestroy()
    }
}

@Composable
fun BefrestApp(folder: File, port: Int, nsd: NsdHelper?, message: MutableState<String>) {
    val context = LocalContext.current
    val tv = (context.resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) ==
        Configuration.UI_MODE_TYPE_TELEVISION
    var page by remember { mutableStateOf("home") }
    val ip = remember { localIp() }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(BefrestColors.Background, BefrestColors.BackgroundMid, BefrestColors.Background)
                )
            )
            .padding(if (tv) 34.dp else 18.dp)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("بفرست", color = BefrestColors.Primary, fontSize = if (tv) 32.sp else 26.sp, fontWeight = FontWeight.Bold)
                    Text("انتقال سریع فایل بین گوشی و تلویزیون", color = BefrestColors.TextDim, fontSize = 13.sp)
                }
                Surface(color = BefrestColors.SurfaceHigh, shape = RoundedCornerShape(50)) {
                    Text(
                        if (tv) "حالت تلویزیون" else "حالت گوشی",
                        color = BefrestColors.TextMain,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
            Crossfade(targetState = page, label = "page") { current ->
                when (current) {
                    "send" -> SendScreen(ip, port, nsd) { page = "home" }
                    "receive" -> ReceiveScreen(ip, port) { page = "home" }
                    "files" -> FilesScreen(folder) { page = "home" }
                    else -> HomeScreen(
                        ip = ip,
                        port = port,
                        message = message.value,
                        onSend = { page = "send" },
                        onReceive = { page = "receive" },
                        onFiles = { page = "files" }
                    )
                }
            }
        }
    }
}
