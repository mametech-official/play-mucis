package com.example.modernmusic.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.theme.*
import com.example.modernmusic.ui.components.MiniPlayer
import com.example.modernmusic.ui.components.SongItem
import com.example.modernmusic.viewmodel.MusicViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MusicViewModel,
    modifier: Modifier = Modifier,
    onOpenDrawer: () -> Unit = {}
) {
    val songs          by viewModel.filteredSongs.collectAsState()
    val currentSong    by viewModel.currentSong.collectAsState()
    val isPlaying      by viewModel.isPlaying.collectAsState()
    val currentPosition by viewModel.currentPosition.collectAsState()
    val duration       by viewModel.duration.collectAsState()
    val searchQuery    by viewModel.searchQuery.collectAsState()
    val appTheme       by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)
    val focusManager   = LocalFocusManager.current
    val recentSongs    by viewModel.recentSongs.collectAsState()

    var selectedTab by remember { mutableStateOf("Şarkılar") }
    var isGridMode by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var selectedMenuSong by remember { mutableStateOf<com.example.modernmusic.data.model.Song?>(null) }
    var showThemeDialog by remember { mutableStateOf(false) }

    val displaySongs = remember(songs, selectedTab, recentSongs) {
        when (selectedTab) {
            "Favorilerim"    -> songs.filter { it.isFavorite }
            "En son"         -> recentSongs
            "Sanatçılar"     -> songs.sortedBy { it.artist }
            "Albümler"       -> songs.sortedBy { it.album }
            else             -> songs
        }
    }

    val favCount    = songs.count { it.isFavorite }
    val recentCount = recentSongs.size

    com.example.modernmusic.ui.components.ThemedBackground(
        tc = tc,
        modifier = modifier
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp) // Space for MiniPlayer
        ) {
            
            // ── TOP BAR (Search & Drawer & Mic) ──
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Drawer Icon
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Tune, contentDescription = "Menu", tint = com.example.modernmusic.theme.TextPrimary)
                    }

                    // Search Bar
                    TextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Müzik ara...", color = com.example.modernmusic.theme.TextSecondary) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = tc.primary,
                            focusedTextColor = com.example.modernmusic.theme.TextPrimary,
                            unfocusedTextColor = com.example.modernmusic.theme.TextPrimary
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(tc.card.copy(alpha = 0.5f)),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
                    )

                    // Theme Picker Icon
                    IconButton(onClick = { showThemeDialog = true }) {
                        Icon(Icons.Default.Palette, contentDescription = "Tema", tint = com.example.modernmusic.theme.TextPrimary)
                    }
                }
            }

            // ── STATS ROW (Play Count / Duration) ──
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Kütüphanen",
                            color = com.example.modernmusic.theme.TextPrimary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${songs.size} Şarkı • $favCount Favori",
                            color = com.example.modernmusic.theme.TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // ── QUICK ACCESS CARDS ──
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessCard(
                        title = "En son",
                        subtitle = "$recentCount parça",
                        icon = Icons.Default.History,
                        gradient = listOf(Color(0xFF2B3A4F), Color(0xFF1E293B)),
                        modifier = Modifier.weight(1f)
                    ) { selectedTab = "En son" }

                    QuickAccessCard(
                        title = "Favoriler",
                        subtitle = "$favCount parça",
                        icon = Icons.Default.Favorite,
                        gradient = listOf(Color(0xFF4A2B2B), Color(0xFF331E1E)),
                        modifier = Modifier.weight(1f)
                    ) { selectedTab = "Favorilerim" }
                    
                    QuickAccessCard(
                        title = "Albümler",
                        icon = Icons.Default.Album,
                        gradient = listOf(tc.primary.copy(alpha = 0.3f), tc.primary.copy(alpha = 0.1f)),
                        modifier = Modifier.weight(1f)
                    ) { selectedTab = "Albümler" }
                }
            }

            // ── TABS (All, Artists, Albums) ──
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    val tabs = listOf("Şarkılar", "Sanatçılar")
                    items(tabs) { tab ->
                        LibraryTab(
                            text = tab,
                            isSelected = selectedTab == tab,
                            onClick = { selectedTab = tab }
                        )
                    }
                }
            }

            // ── SHUFFLE & SORT ROW ──
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircleFilled,
                        contentDescription = "Shuffle",
                        tint = tc.primary,
                        modifier = Modifier.size(40.dp).clickable { viewModel.toggleShuffle(); viewModel.skipToNext() }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Karışık çal",
                        color = tc.primary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    val sortOrder = viewModel.sortOrder.collectAsState().value
                    
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showSortMenu = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = sortOrder.label,
                                color = tc.primary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                Icons.Default.SwapVert, 
                                contentDescription = "Sort", 
                                tint = tc.primary, 
                                modifier = Modifier.size(20.dp).padding(start = 2.dp)
                            )
                        }
                        
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                            modifier = Modifier.background(tc.card)
                        ) {
                            com.example.modernmusic.viewmodel.MusicViewModel.SortOrder.values().forEach { order ->
                                DropdownMenuItem(
                                    text = { Text(order.label, color = com.example.modernmusic.theme.TextPrimary) },
                                    onClick = { 
                                        viewModel.setSortOrder(order)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = if (isGridMode) Icons.Default.GridView else Icons.Default.FormatListBulleted,
                        contentDescription = "View Mode", 
                        tint = tc.primary, 
                        modifier = Modifier.size(26.dp).clickable { isGridMode = !isGridMode }
                    )
                }
            }

            // ── PLAYLIST / SONGS ──
            if (displaySongs.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("Şarkı bulunamadı", color = Color.White.copy(alpha = 0.5f))
                    }
                }
            } else {
                if (isGridMode) {
                    items(displaySongs.chunked(2), key = { it.joinToString { s -> s.id.toString() } }) { rowSongs ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            for (song in rowSongs) {
                                com.example.modernmusic.ui.components.SongGridItem(
                                    song = song,
                                    isCurrentSong = (song.id == currentSong?.id),
                                    isPlaying = (song.id == currentSong?.id && isPlaying),
                                    onSongClick = { focusManager.clearFocus(); viewModel.playSong(song) },
                                    onMenuClick = { selectedMenuSong = song },
                                    onToggleFavorite = { viewModel.toggleFavorite(song) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowSongs.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(displaySongs, key = { it.id }) { song ->
                        com.example.modernmusic.ui.components.SongItem(
                            song = song,
                            isCurrentSong = (song.id == currentSong?.id),
                            isPlaying = (song.id == currentSong?.id && isPlaying),
                            onSongClick = {
                                focusManager.clearFocus()
                                viewModel.playSong(song)
                            },
                            onMenuClick = { selectedMenuSong = song },
                            onToggleFavorite = { viewModel.toggleFavorite(song) }
                        )
                    }
                }
            }
        }

        selectedMenuSong?.let { song ->
            com.example.modernmusic.ui.components.SongOptionsMenu(
                song = song,
                tc = tc,
                onDismiss = { selectedMenuSong = null },
                onAddToPlaylist = { selectedMenuSong = null },
                onSleepTimer = { selectedMenuSong = null; viewModel.setShowSleepTimer(true) },
                onPlaybackSpeed = { selectedMenuSong = null },
                onEditSongInfo = { selectedMenuSong = null; viewModel.setShowTagEditor(song) },
                onShare = { selectedMenuSong = null },
                onRemoveFromQueue = { selectedMenuSong = null },
                onToggleFavorite = { selectedMenuSong = null; viewModel.toggleFavorite(song) }
            )
        }

        // Floating MiniPlayer overlay at bottom
        AnimatedVisibility(
            visible = currentSong != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            currentSong?.let { song ->
                val progress = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f
                val isShuffle by viewModel.isShuffle.collectAsState()
                val repeatMode by viewModel.repeatMode.collectAsState()
                MiniPlayer(
                    song = song,
                    isPlaying = isPlaying,
                    progress = progress,
                    isShuffle = isShuffle,
                    repeatMode = repeatMode,
                    onPlayPauseClick = { viewModel.togglePlayPause() },
                    onNextClick = { viewModel.skipToNext() },
                    onPreviousClick = { viewModel.skipToPrevious() },
                    onToggleShuffle = { viewModel.toggleShuffle() },
                    onToggleRepeat = { viewModel.toggleRepeat() },
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .clickable { viewModel.setNowPlayingExpanded(true) }
                )
            }
        }

        // Theme Dialog
        if (showThemeDialog) {
            AlertDialog(
                onDismissRequest = { showThemeDialog = false },
                containerColor = tc.card,
                title = { Text("Tema Seçin", color = TextPrimary) },
                text = {
                    val context = LocalContext.current
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppTheme.values().forEach { themeOpt ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val prefs = android.preference.PreferenceManager.getDefaultSharedPreferences(context)
                                        ThemeManager.setTheme(themeOpt)
                                        ThemeManager.saveTheme(prefs, themeOpt)
                                        showThemeDialog = false
                                    }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val optColors = ThemeManager.getColors(themeOpt)
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(optColors.primary)
                                )
                                Spacer(Modifier.width(16.dp))
                                Text(themeOpt.displayName, color = TextPrimary, fontSize = 16.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showThemeDialog = false }) {
                        Text("Kapat", color = tc.primary)
                    }
                }
            )
        }
    }
}

@Composable
fun DiscoverCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(color.copy(alpha = 0.8f), color.copy(alpha = 0.3f))
                )
            )
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color)
            }
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun LibraryTab(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val tc = ThemeManager.getColors(ThemeManager.currentTheme.collectAsState().value)
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Text(
            text = text,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
        if (isSelected) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.width(20.dp).height(2.dp).clip(CircleShape).background(tc.primary))
        }
    }
}

@Composable
fun QuickAccessCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    onClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .aspectRatio(0.85f)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(gradient))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                if (subtitle.isNotEmpty()) {
                    Text(subtitle, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                }
            }
        }
    }
}
