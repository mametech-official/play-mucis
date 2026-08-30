package com.example.modernmusic.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.theme.ThemeManager

@Composable
fun SideMenu(
    onClose: () -> Unit,
    onSettingsClick: () -> Unit,
    onPlayerStylesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    ModalDrawerSheet(
        modifier = modifier.width(300.dp),
        drawerContainerColor = tc.background,
        drawerContentColor = tc.primary
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 32.dp, horizontal = 24.dp)
        ) {
            // Profile Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(tc.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Profile", tint = tc.primary, modifier = Modifier.size(36.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Kullanıcı",
                        color = tc.primary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val daysLeft = com.example.modernmusic.ui.screens.LicenseManager.daysRemaining(context)
                    val licType = com.example.modernmusic.ui.screens.LicenseManager.licenseType(context)
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(tc.accent.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (daysLeft == Long.MAX_VALUE) "Süresiz $licType" else "$licType: $daysLeft gün kaldı",
                            color = tc.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Menu Items
            val context = androidx.compose.ui.platform.LocalContext.current
            SideMenuItem(icon = Icons.Default.Settings, label = "İstatistikler / Profil", onClick = onSettingsClick, tc = tc)
            SideMenuItem(icon = Icons.Default.ChatBubbleOutline, label = "SSS & geri bildirim", onClick = {
                android.widget.Toast.makeText(context, "Destek sayfasına yönlendiriliyor...", android.widget.Toast.LENGTH_SHORT).show()
                onClose()
            }, tc = tc)
            SideMenuItem(icon = Icons.Default.Description, label = "Kullanıcı Sözleşmesi", onClick = {
                android.widget.Toast.makeText(context, "Sözleşme yükleniyor...", android.widget.Toast.LENGTH_SHORT).show()
                onClose()
            }, tc = tc)
            SideMenuItem(icon = Icons.Default.Security, label = "Gizlilik Politikası", onClick = {
                android.widget.Toast.makeText(context, "Gizlilik politikası açılıyor...", android.widget.Toast.LENGTH_SHORT).show()
                onClose()
            }, tc = tc)

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = tc.border)

            SideMenuItem(icon = Icons.Default.Autorenew, label = "Otomatik olarak güncelle", onClick = {
                android.widget.Toast.makeText(context, "Güncellemeler kontrol ediliyor...", android.widget.Toast.LENGTH_SHORT).show()
                onClose()
            }, tc = tc)
            SideMenuItem(icon = Icons.Default.Style, label = "Oynatıcı stilleri", onClick = onPlayerStylesClick, tc = tc)
            SideMenuItem(icon = Icons.Default.Widgets, label = "Ana ekran aracı", onClick = {
                android.widget.Toast.makeText(context, "Widget ayarları açılıyor...", android.widget.Toast.LENGTH_SHORT).show()
                onClose()
            }, tc = tc)
        }
    }
}

@Composable
fun SideMenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tc: com.example.modernmusic.theme.ThemeColors
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = com.example.modernmusic.theme.TextSecondary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(20.dp))
        Text(
            text = label,
            color = com.example.modernmusic.theme.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
