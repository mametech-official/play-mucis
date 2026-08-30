package com.example.modernmusic

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.preference.PreferenceManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import android.content.Intent
import com.example.modernmusic.theme.*
import com.example.modernmusic.ui.screens.AmbientScreen
import com.example.modernmusic.ui.screens.HomeScreen
import com.example.modernmusic.ui.screens.NowPlayingScreen
import com.example.modernmusic.viewmodel.MusicViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MusicViewModel by viewModels()

    private lateinit var shakeDetector: com.example.modernmusic.sensors.ShakeDetector

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Shake to Skip
        shakeDetector = com.example.modernmusic.sensors.ShakeDetector(this) {
            viewModel.skipToNext()
        }
        shakeDetector.start()

        // Load saved theme
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        ThemeManager.loadTheme(prefs)

        setContent {
            val appTheme by ThemeManager.currentTheme.collectAsState()
            val tc = ThemeManager.getColors(appTheme)
            ModernMusicTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color    = tc.background
                ) {
                    AppContent(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        when (intent?.action) {
            "com.example.modernmusic.TOGGLE_PLAY" -> viewModel.togglePlayPause()
            "com.example.modernmusic.NEXT" -> viewModel.skipToNext()
            "com.example.modernmusic.PREV" -> viewModel.skipToPrevious()
        }
    }

    override fun onDestroy() {
        if (::shakeDetector.isInitialized) {
            shakeDetector.stop()
        }
        super.onDestroy()
    }
}

@Composable
fun AppContent(viewModel: MusicViewModel) {
    val context = LocalContext.current
    val permissions = mutableListOf<String>()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        permissions.add(Manifest.permission.READ_MEDIA_AUDIO)
    } else {
        permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
    permissions.add(Manifest.permission.RECORD_AUDIO)

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, permissions[0]) == PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[permissions[0]] == true
        hasPermission = granted
        if (granted) viewModel.loadMusic()
    }
    LaunchedEffect(Unit) { if (!hasPermission) launcher.launch(permissions.toTypedArray()) }

    // ── License gate ──────────────────────────────────────────────────────────
    var isLicensed by remember {
        mutableStateOf(com.example.modernmusic.ui.screens.LicenseManager.isActivated(context))
    }

    LaunchedEffect(isLicensed) {
        while (isLicensed) {
            kotlinx.coroutines.delay(2000)
            if (!com.example.modernmusic.ui.screens.LicenseManager.isActivated(context)) {
                isLicensed = false
                viewModel.pauseMusic()
            }
        }
    }

    if (!isLicensed) {
        com.example.modernmusic.ui.screens.LicenseScreen(onActivated = { isLicensed = true })
        return
    }

    val isExpanded  by viewModel.isNowPlayingExpanded.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()
    val isPlaying   by viewModel.isPlaying.collectAsState()
    val position    by viewModel.currentPosition.collectAsState()
    val duration    by viewModel.duration.collectAsState()
    val isShuffle   by viewModel.isShuffle.collectAsState()
    val repeatMode  by viewModel.repeatMode.collectAsState()

    LaunchedEffect(currentSong, isPlaying) {
        val intent = Intent(context, com.example.modernmusic.widget.MusicWidgetProvider::class.java).apply {
            action = com.example.modernmusic.widget.MusicWidgetProvider.ACTION_UPDATE_WIDGET
            putExtra(com.example.modernmusic.widget.MusicWidgetProvider.EXTRA_TITLE, currentSong?.title ?: "Müzik Yok")
            putExtra(com.example.modernmusic.widget.MusicWidgetProvider.EXTRA_ARTIST, currentSong?.artist ?: "")
            putExtra(com.example.modernmusic.widget.MusicWidgetProvider.EXTRA_IS_PLAYING, isPlaying)
            putExtra(com.example.modernmusic.widget.MusicWidgetProvider.EXTRA_ALBUM_URI, currentSong?.albumArtUri?.toString())
        }
        context.sendBroadcast(intent)
    }

    var showAmbient by remember { mutableStateOf(false) }
    var backPressTime by remember { mutableStateOf(0L) }

    val showStats by viewModel.showStats.collectAsState()
    val showCarMode by viewModel.showCarMode.collectAsState()
    val showEqualizer by viewModel.showEqualizer.collectAsState()
    val tagEditorSong by viewModel.showTagEditor.collectAsState()
    val ringtoneSong by viewModel.showRingtoneCutter.collectAsState()
    val showSleepTimer by viewModel.showSleepTimer.collectAsState()
    var showPlayerStyles by remember { mutableStateOf(false) }

    val drawerState = androidx.compose.material3.rememberDrawerState(initialValue = androidx.compose.material3.DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    androidx.activity.compose.BackHandler(enabled = true) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else if (showPlayerStyles) {
            showPlayerStyles = false
        } else if (showStats) {
            viewModel.setShowStats(false)
        } else if (showCarMode) {
            viewModel.setShowCarMode(false)
        } else if (showEqualizer) {
            viewModel.setShowEqualizer(false)
        } else if (tagEditorSong != null) {
            viewModel.setShowTagEditor(null)
        } else if (ringtoneSong != null) {
            viewModel.setShowRingtoneCutter(null)
        } else if (isExpanded) {
            viewModel.setNowPlayingExpanded(false)
        } else {
            val currentTime = System.currentTimeMillis()
            if (currentTime - backPressTime < 2000) {
                (context as? android.app.Activity)?.finish()
            } else {
                android.widget.Toast.makeText(context, "Çıkmak için tekrar basın", android.widget.Toast.LENGTH_SHORT).show()
                backPressTime = currentTime
            }
        }
    }


    androidx.compose.material3.ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            com.example.modernmusic.ui.components.SideMenu(
                onClose = { scope.launch { drawerState.close() } },
                onSettingsClick = { viewModel.setShowStats(true); scope.launch { drawerState.close() } },
                onPlayerStylesClick = { showPlayerStyles = true; scope.launch { drawerState.close() } }
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (hasPermission) {
                HomeScreen(viewModel = viewModel, onOpenDrawer = { scope.launch { drawerState.open() } })
            } else {
                PermissionRequestScreen(onGrantClick = { launcher.launch(permissions.toTypedArray()) })
            }

            AnimatedVisibility(visible = showPlayerStyles, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                com.example.modernmusic.ui.screens.PlayerStylesScreen(onBack = { showPlayerStyles = false })
            }

        // Full-screen Now Playing
        AnimatedVisibility(
            visible = isExpanded && currentSong != null,
            enter   = slideInVertically { it } + fadeIn(),
            exit    = slideOutVertically { it } + fadeOut()
        ) {
            NowPlayingScreen(
                song            = currentSong,
                isPlaying       = isPlaying,
                currentPosition = position,
                duration        = duration,
                isShuffle       = isShuffle,
                repeatMode      = repeatMode,
                onCollapseClick = { viewModel.setNowPlayingExpanded(false) },
                onPlayPauseClick = { viewModel.togglePlayPause() },
                onPreviousClick = { viewModel.skipToPrevious() },
                onNextClick     = { viewModel.skipToNext() },
                onSeek          = { viewModel.seekTo(it) },
                onToggleShuffle = { viewModel.toggleShuffle() },
                onToggleRepeat  = { viewModel.toggleRepeat() },
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onOpenCarMode   = { viewModel.setShowCarMode(true) },
                onOpenSleepTimer = { viewModel.setShowSleepTimer(true) },
                onOpenEqualizer = { viewModel.setShowEqualizer(true) },
                onOpenTagEditor = { viewModel.setShowTagEditor(it) },
                onOpenPlayerStyles = { showPlayerStyles = true },
                onOpenRingtoneCutter = { viewModel.setShowRingtoneCutter(it) }
            )
        }

        AnimatedVisibility(
            visible = showCarMode,
            enter   = fadeIn(),
            exit    = fadeOut()
        ) {
            com.example.modernmusic.ui.screens.CarModeScreen(
                currentSong      = currentSong,
                isPlaying        = isPlaying,
                onPlayPauseClick = { viewModel.togglePlayPause() },
                onNextClick      = { viewModel.skipToNext() },
                onPreviousClick  = { viewModel.skipToPrevious() },
                onShuffleClick   = { viewModel.toggleShuffle() },
                onExitCarMode    = { viewModel.setShowCarMode(false) }
            )
        }

        AnimatedVisibility(
            visible = showEqualizer,
            enter   = fadeIn(),
            exit    = fadeOut()
        ) {
            com.example.modernmusic.ui.screens.EqualizerScreen(
                eqManager = viewModel.equalizerManager,
                onClose   = { viewModel.setShowEqualizer(false) }
            )
        }

        if (showSleepTimer) {
            com.example.modernmusic.ui.components.SleepTimerSheet(
                onDismiss = { viewModel.setShowSleepTimer(false) },
                onSetTimer = { ms ->
                    viewModel.setShowSleepTimer(false)
                    if (ms == -1L) {
                        // Wait for song to end (todo)
                    } else if (ms < -1L) {
                        viewModel.startSmartSleep(Math.abs(ms))
                    } else {
                        viewModel.startSleepTimer(ms)
                    }
                }
            )
        }

        // Ambient / Night Stand Mode
        AnimatedVisibility(
            visible = showAmbient,
            enter   = fadeIn(animationSpec = androidx.compose.animation.core.tween(800)),
            exit    = fadeOut(animationSpec = androidx.compose.animation.core.tween(500))
        ) {
            AmbientScreen(
                currentSong     = currentSong,
                isPlaying       = isPlaying,
                currentPosition = position,
                duration        = duration,
                onPlayPauseClick = { viewModel.togglePlayPause() },
                onNextClick     = { viewModel.skipToNext() },
                onPreviousClick = { viewModel.skipToPrevious() },
                onExitAmbient   = { showAmbient = false }
            )
        }

        AnimatedVisibility(visible = showStats, enter = fadeIn(), exit = fadeOut()) {
            com.example.modernmusic.ui.screens.StatsScreen(viewModel = viewModel, onClose = { viewModel.setShowStats(false) })
        }

        AnimatedVisibility(visible = tagEditorSong != null, enter = fadeIn(), exit = fadeOut()) {
            tagEditorSong?.let { song ->
                com.example.modernmusic.ui.screens.TagEditorScreen(
                    song = song,
                    onClose = { viewModel.setShowTagEditor(null) },
                    onSave = { updatedSong ->
                        // In Phase 3, this would update MediaStore or local DB.
                        viewModel.setShowTagEditor(null)
                    }
                )
            }
        }

        AnimatedVisibility(visible = ringtoneSong != null, enter = fadeIn(), exit = fadeOut()) {
            ringtoneSong?.let { song ->
                com.example.modernmusic.ui.screens.RingtoneCutterScreen(
                    song = song,
                    onClose = { viewModel.setShowRingtoneCutter(null) },
                    onSaveRingtone = { s, start, end ->
                        // In Phase 3, this would cut the audio file.
                        viewModel.setShowRingtoneCutter(null)
                    }
                )
            }
        }

    }
    }
}
@Composable
fun PermissionRequestScreen(onGrantClick: () -> Unit) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tc.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🎵", fontSize = 72.sp)
            Spacer(Modifier.height(24.dp))
            Text("Müzik İzni Gerekiyor",
                color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Telefonunuzdaki şarkıları listelemek için müzik erişim iznine ihtiyacımız var.",
                color = TextSecondary, fontSize = 14.sp,
                textAlign = TextAlign.Center, lineHeight = 20.sp
            )
            Spacer(Modifier.height(28.dp))
            Button(
                onClick  = onGrantClick,
                colors   = ButtonDefaults.buttonColors(containerColor = tc.primary),
                shape    = RoundedCornerShape(14.dp),
                modifier = Modifier.height(50.dp)
            ) {
                Text("İzin Ver ve Başla",
                    color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
