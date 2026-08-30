package com.example.modernmusic.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.data.model.Song
import com.example.modernmusic.theme.*

@Composable
fun TagEditorScreen(
    song: Song,
    onClose: () -> Unit,
    onSave: (Song) -> Unit
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    var title  by remember { mutableStateOf(song.title) }
    var artist by remember { mutableStateOf(song.artist) }
    var album  by remember { mutableStateOf(song.album) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tc.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.ArrowBack, null, tint = TextPrimary)
            }
            Text("🏷️ Etiket Düzenle", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = { onSave(song.copy(title = title, artist = artist, album = album)); onClose() }) {
                Text("Kaydet", color = tc.primary, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TagField("🎵 Şarkı Adı", title, tc) { title = it }
            TagField("🎤 Sanatçı", artist, tc) { artist = it }
            TagField("💿 Albüm", album, tc) { album = it }

            Spacer(Modifier.height(8.dp))

            // Album art placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(tc.card)
                    .border(1.dp, tc.border, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🖼️", fontSize = 40.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Albüm kapağı değiştir", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { /* open image picker */ },
                        colors  = ButtonDefaults.buttonColors(containerColor = tc.primary),
                        shape   = RoundedCornerShape(12.dp)
                    ) { Text("Galeri", color = Color.White) }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TagField(label: String, value: String, tc: ThemeColors, onValueChange: (String) -> Unit) {
    Column {
        Text(label, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = tc.primary,
                unfocusedBorderColor = tc.border,
                focusedTextColor     = TextPrimary,
                unfocusedTextColor   = TextPrimary,
                cursorColor          = tc.primary,
                focusedContainerColor   = tc.card,
                unfocusedContainerColor = tc.card
            ),
            shape    = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
