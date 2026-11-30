package ir.hamrahshare.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.core.content.FileProvider
import ir.hamrahshare.net.formatSize
import ir.hamrahshare.ui.components.BefrestCard
import ir.hamrahshare.ui.components.SectionHeader
import ir.hamrahshare.ui.theme.BefrestColors
import java.io.File

@Composable
fun FilesScreen(folder: File, onBack: () -> Unit) {
    val context = LocalContext.current
    var files by remember {
        mutableStateOf(folder.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList())
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("فایل‌های دریافتی", onBack)
        if (files.isEmpty()) {
            BefrestCard {
                Text("هنوز فایلی دریافت نشده است.", color = BefrestColors.TextDim, fontSize = 14.sp)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                files.forEach { file ->
                    BefrestCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = BefrestColors.Primary)
                            Column(Modifier.weight(1f)) {
                                Text(file.name, color = BefrestColors.TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(formatSize(file.length()), color = BefrestColors.TextDim, fontSize = 12.sp)
                            }
                            TextButton(onClick = { openFile(context, file) }) {
                                Text("باز کردن", color = BefrestColors.Primary)
                            }
                            TextButton(onClick = {
                                file.delete()
                                files = folder.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
                            }) {
                                Text("حذف", color = BefrestColors.Danger)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun openFile(context: Context, file: File) {
    try {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".provider", file)
        val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "*/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(intent, "باز کردن فایل"))
    } catch (_: Exception) {
        Toast.makeText(context, "برنامه‌ای برای باز کردن این فایل پیدا نشد", Toast.LENGTH_SHORT).show()
    }
}
