package com.example.modernmusic.ui.screens

import com.example.modernmusic.tr
import android.preference.PreferenceManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.theme.PlayerStyle
import com.example.modernmusic.theme.ThemeManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerStylesScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)
    val currentStyle by ThemeManager.currentPlayerStyle.collectAsState()
    val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Oynatıcı stilleri"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = tc.background,
                    titleContentColor = tc.primary,
                    navigationIconContentColor = tc.primary
                )
            )
        },
        containerColor = tc.background
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(PlayerStyle.values()) { style ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.6f) // Match the tall rectangle shape of Image 1
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.DarkGray)
                            .border(
                                width = if (currentStyle == style) 2.dp else 0.dp,
                                color = if (currentStyle == style) tc.primary else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                ThemeManager.setPlayerStyle(style)
                                ThemeManager.savePlayerStyle(prefs, style)
                            }
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            when (style) {
                                PlayerStyle.DEFAULT -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.MusicNote, null, tint = Color.White.copy(alpha=0.5f), modifier = Modifier.size(48.dp))
                                    }
                                }
                                PlayerStyle.MODERN_VINYL -> {
                                    Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(Color.Black).border(2.dp, Color.DarkGray, CircleShape), contentAlignment = Alignment.Center) {
                                        Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(Color.Red))
                                    }
                                }
                                PlayerStyle.CLASSIC_VINYL -> {
                                    Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(Color(0xFF111111)).border(4.dp, Color.Black, CircleShape), contentAlignment = Alignment.Center) {
                                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color.White))
                                    }
                                }
                                PlayerStyle.CD -> {
                                    Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(Color.LightGray).border(1.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                                        Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(Color.Transparent).border(1.dp, Color.DarkGray, CircleShape))
                                    }
                                }
                                PlayerStyle.CASSETTE -> {
                                    Box(modifier = Modifier.size(60.dp, 40.dp).clip(RoundedCornerShape(4.dp)).background(Color.DarkGray).border(2.dp, Color.Black, RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color.White))
                                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color.White))
                                        }
                                    }
                                }
                            }
                        }

                        if (currentStyle == style) {
                            Box(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .align(Alignment.TopStart)
                            ) {
                                Text(tr("Uygulanan"), color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr(style.displayName),
                        color = tc.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
