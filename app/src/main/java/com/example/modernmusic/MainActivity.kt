package com.example.modernmusic

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.modernmusic.ui.components.MotionControls
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.modernmusic.sensors.ShakeDetector
import com.example.modernmusic.theme.*
import com.example.modernmusic.ui.components.SideMenu
import com.example.modernmusic.ui.components.SleepTimerSheet
import com.example.modernmusic.ui.components.blockTouches
import com.example.modernmusic.ui.screens.*
import com.example.modernmusic.viewmodel.MusicViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MusicViewModel by viewModels()
    private lateinit var shakeDetector: ShakeDetector
    private var shakeEnabled by mutableStateOf(false)
    private var started = false

    private val prefs by lazy { getSharedPreferences("app_settings", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Lang.init(this)
        enableEdgeToEdge()
        shakeDetector = ShakeDetector(this) { viewModel.skipToNext() }
        shakeEnabled = prefs.getBoolean("shake", false)
        @Suppress("DEPRECATION")
        ThemeManager.loadTheme(android.preference.PreferenceManager.getDefaultSharedPreferences(this))

        setContent {
            val appTheme by ThemeManager.currentTheme.collectAsState()
            val tc = ThemeManager.getColors(appTheme)
            val direction = if (Lang.code == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
            ModernMusicTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = tc.background) {
                    AppContent(viewModel, shakeEnabled) { setShake(it) }
                }
            }
            }
        }
    }

    private fun setShake(enabled: Boolean) {
        shakeEnabled = enabled
        prefs.edit().putBoolean("shake", enabled).apply()
        shakeDetector.stop()
        if (enabled && started) shakeDetector.start()
    }

    // Sallama algılama yalnızca uygulama ekrandayken çalışır
    override fun onStart() {
        super.onStart()
        started = true
        if (shakeEnabled) shakeDetector.start()
    }

    override fun onStop() {
        started = false
        shakeDetector.stop()
        super.onStop()
    }
}

@Composable
fun AppContent(viewModel: MusicViewModel, shakeEnabled: Boolean, onShakeChange: (Boolean) -> Unit) {
    val context = LocalContext.current

    var isLicensed by remember { mutableStateOf(LicenseManager.isActivated(context)) }
    LaunchedEffect(isLicensed) {
        while (isLicensed) {
            delay(2000)
            if (!LicenseManager.isActivated(context)) {
                isLicensed = false
                viewModel.pauseMusic()
            }
        }
    }
    if (!isLicensed) {
        LicenseScreen(onActivated = { isLicensed = true })
        return
    }

    val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    fun granted() = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    var hasPermission by remember { mutableStateOf(granted()) }
    var denied by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        hasPermission = ok
        denied = !ok
        if (ok) viewModel.loadMusic()
    }
    val settingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        hasPermission = granted()
        if (hasPermission) viewModel.loadMusic()
    }
    LaunchedEffect(Unit) { if (!hasPermission) launcher.launch(permission) }

    val isExpanded by viewModel.isNowPlayingExpanded.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val position by viewModel.currentPosition.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val isShuffle by viewModel.isShuffle.collectAsState()
    val repeatMode by viewModel.repeatMode.collectAsState()
    val showStats by viewModel.showStats.collectAsState()
    val showCarMode by viewModel.showCarMode.collectAsState()
    val showAmbient by viewModel.showAmbient.collectAsState()
    val showEqualizer by viewModel.showEqualizer.collectAsState()
    val showSleepTimer by viewModel.showSleepTimer.collectAsState()
    var showPlayerStyles by remember { mutableStateOf(false) }
    var backPressTime by remember { mutableLongStateOf(0L) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    fun closeDrawerThen(action: () -> Unit) {
        scope.launch { drawerState.close() }
        action()
    }
    val overlayOpen = isExpanded || showStats || showCarMode || showAmbient || showEqualizer || showPlayerStyles

    BackHandler {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            showAmbient -> viewModel.setShowAmbient(false)
            showCarMode -> viewModel.setShowCarMode(false)
            showEqualizer -> viewModel.setShowEqualizer(false)
            showPlayerStyles -> showPlayerStyles = false
            showStats -> viewModel.setShowStats(false)
            isExpanded -> viewModel.setNowPlayingExpanded(false)
            System.currentTimeMillis() - backPressTime < 2000 -> (context as? Activity)?.finish()
            else -> {
                Toast.makeText(context, tr("Çıkmak için tekrar basın"), Toast.LENGTH_SHORT).show()
                backPressTime = System.currentTimeMillis()
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !overlayOpen || drawerState.isOpen,
        drawerContent = {
            SideMenu(
                shakeEnabled = shakeEnabled,
                onShakeChange = onShakeChange,
                onStats = { closeDrawerThen { viewModel.setShowStats(true) } },
                onAmbient = { closeDrawerThen { viewModel.setShowAmbient(true) } },
                onCarMode = { closeDrawerThen { viewModel.setShowCarMode(true) } },
                onEqualizer = { closeDrawerThen { viewModel.setShowEqualizer(true) } },
                onSleepTimer = { closeDrawerThen { viewModel.setShowSleepTimer(true) } },
                onPlayerStyles = { closeDrawerThen { showPlayerStyles = true } }
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (hasPermission) {
                HomeScreen(viewModel = viewModel, onOpenDrawer = { scope.launch { drawerState.open() } })
            } else {
                PermissionRequestScreen {
                    if (denied) {
                        settingsLauncher.launch(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    } else {
                        launcher.launch(permission)
                    }
                }
            }

            Overlay(isExpanded && currentSong != null) {
                NowPlayingScreen(
                    song = currentSong,
                    isPlaying = isPlaying,
                    currentPosition = position,
                    duration = duration,
                    isShuffle = isShuffle,
                    repeatMode = repeatMode,
                    onCollapseClick = { viewModel.setNowPlayingExpanded(false) },
                    onPlayPauseClick = { viewModel.togglePlayPause() },
                    onPreviousClick = { viewModel.skipToPrevious() },
                    onNextClick = { viewModel.skipToNext() },
                    onSeek = { viewModel.seekTo(it) },
                    onToggleShuffle = { viewModel.toggleShuffle() },
                    onToggleRepeat = { viewModel.toggleRepeat() },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onOpenCarMode = { viewModel.setShowCarMode(true) },
                    onOpenSleepTimer = { viewModel.setShowSleepTimer(true) },
                    onOpenEqualizer = { viewModel.setShowEqualizer(true) },
                    onOpenAmbient = { viewModel.setShowAmbient(true) },
                    onOpenPlayerStyles = { showPlayerStyles = true }
                )
            }
            Overlay(showPlayerStyles) { PlayerStylesScreen(onBack = { showPlayerStyles = false }) }
            Overlay(showStats) { StatsScreen(viewModel = viewModel, onClose = { viewModel.setShowStats(false) }) }
            Overlay(showEqualizer) { EqualizerScreen(onClose = { viewModel.setShowEqualizer(false) }) }
            Overlay(showCarMode) {
                CarModeScreen(
                    currentSong = currentSong,
                    isPlaying = isPlaying,
                    isShuffle = isShuffle,
                    onPlayPauseClick = { viewModel.togglePlayPause() },
                    onNextClick = { viewModel.skipToNext() },
                    onPreviousClick = { viewModel.skipToPrevious() },
                    onShuffleClick = { viewModel.toggleShuffle() },
                    onExitCarMode = { viewModel.setShowCarMode(false) }
                )
            }
            Overlay(showAmbient) {
                AmbientScreen(
                    currentSong = currentSong,
                    isPlaying = isPlaying,
                    currentPosition = position,
                    duration = duration,
                    onPlayPauseClick = { viewModel.togglePlayPause() },
                    onNextClick = { viewModel.skipToNext() },
                    onPreviousClick = { viewModel.skipToPrevious() },
                    onExitAmbient = { viewModel.setShowAmbient(false) }
                )
            }

            MotionControls(viewModel, shakeEnabled, onShakeChange)

            if (showSleepTimer) {
                SleepTimerSheet(
                    onDismiss = { viewModel.setShowSleepTimer(false) },
                    onTimer = { viewModel.startSleepTimer(it) },
                    onAfterSong = { viewModel.sleepAfterSong() },
                    onSmartSleep = { viewModel.startSmartSleep(it) },
                    onCancelTimer = { viewModel.cancelSleep() }
                )
            }
        }
    }
}

@Composable
private fun Overlay(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut()
    ) {
        Box(Modifier.fillMaxSize().blockTouches()) { content() }
    }
}

@Composable
private fun PermissionRequestScreen(onGrantClick: () -> Unit) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    Box(
        modifier = Modifier.fillMaxSize().background(tc.background).padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🎵", fontSize = 72.sp)
            Spacer(Modifier.height(24.dp))
            Text(tr("Müzik İzni Gerekiyor"), color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                tr("Telefonunuzdaki şarkıları listelemek için müzik erişim iznine ihtiyacımız var."),
                color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            Button(onClick = onGrantClick) { Text(tr("İzin Ver ve Başla"), fontSize = 16.sp) }
        }
    }
}
