package com.example.modernmusic.ui.components

import com.example.modernmusic.Lang
import com.example.modernmusic.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.theme.TextPrimary
import com.example.modernmusic.theme.TextSecondary
import com.example.modernmusic.theme.ThemeManager
import com.example.modernmusic.ui.screens.LicenseManager

@Composable
fun SideMenu(
    shakeEnabled: Boolean,
    onShakeChange: (Boolean) -> Unit,
    onStats: () -> Unit,
    onAmbient: () -> Unit,
    onCarMode: () -> Unit,
    onEqualizer: () -> Unit,
    onSleepTimer: () -> Unit,
    onPlayerStyles: () -> Unit
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)
    val context = LocalContext.current
    var chooseLanguage by remember { mutableStateOf(false) }

    ModalDrawerSheet(
        modifier = Modifier.width(300.dp),
        drawerContainerColor = tc.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 32.dp, horizontal = 24.dp)
        ) {
            Text("Modern Music", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(8.dp))
            val days = LicenseManager.daysRemaining(context)
            val type = LicenseManager.licenseType(context)
            Text(
                text = if (days == Long.MAX_VALUE) tr("Süresiz %s", tr(type)) else tr("%s: %s gün kaldı", tr(type), days),
                color = tc.accent, fontSize = 12.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(tc.accent.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
            Spacer(Modifier.height(24.dp))

            MenuItem(Icons.Default.NightsStay, tr("Ambiyans ekranı"), onAmbient)
            MenuItem(Icons.Default.DirectionsCar, tr("Araba modu"), onCarMode)
            MenuItem(Icons.Default.Equalizer, tr("Ekolayzır"), onEqualizer)
            MenuItem(Icons.Default.Timer, tr("Uyku zamanlayıcısı"), onSleepTimer)
            MenuItem(Icons.Default.Style, tr("Oynatıcı stilleri"), onPlayerStyles)
            MenuItem(Icons.Default.BarChart, tr("İstatistikler"), onStats)
            MenuItem(Icons.Default.ScreenRotation, tr("Hareket kontrolleri")) { showMotionSettings = true }
            MenuItem(Icons.Default.Language, tr("Dil") + " / Language") { chooseLanguage = true }
            if (chooseLanguage) {
                AlertDialog(
                    onDismissRequest = { chooseLanguage = false },
                    confirmButton = {},
                    title = { Text(tr("Dil")) },
                    text = {
                        Column {
                            listOf("" to tr("Otomatik"), "tr" to "Türkçe", "en" to "English", "ar" to "العربية", "ku" to "Kurdî (Kurmancî)")
                                .forEach { (code, name) ->
                                    TextButton(onClick = {
                                        Lang.set(context, code)
                                        chooseLanguage = false
                                        (context as? android.app.Activity)?.recreate()
                                    }) { Text(name, fontSize = 16.sp) }
                                }
                        }
                    }
                )
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = tc.border)
            Text(
                tr("İletişim: mametech.arge@gmail.com"),
                color = TextSecondary.copy(alpha = 0.6f), fontSize = 11.sp,
                modifier = Modifier.clickable {
                    try {
                        context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_SENDTO,
                                android.net.Uri.parse("mailto:mametech.arge@gmail.com")
                            )
                        )
                    } catch (_: android.content.ActivityNotFoundException) {}
                }.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun MenuItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 14.dp)
    ) {
        Icon(icon, null, tint = TextSecondary, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(20.dp))
        Text(label, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}
