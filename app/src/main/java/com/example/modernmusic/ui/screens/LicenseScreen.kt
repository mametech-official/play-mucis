package com.example.modernmusic.ui.screens

import com.example.modernmusic.tr
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import android.content.Context
import android.content.SharedPreferences
import android.provider.Settings
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.theme.*
import java.util.concurrent.TimeUnit

// ── License types ────────────────────────────────────────────────────────────
enum class LicenseType(val label: String, val daysValid: Long) {
    TEST("Test (1 Dakika)", 0),
    MONTHLY("Aylık Lisans", 30),
    YEARLY("Yıllık Lisans", 365),
    LIFETIME("Ömür Boyu Lisans", Long.MAX_VALUE / (24 * 60 * 60 * 1000))
}

object LicenseManager {
    private const val PREFS = "license_prefs"
    private const val KEY_TYPE = "license_type"
    private const val KEY_EXPIRY = "license_expiry"
    private const val KEY_ACTIVATED = "license_activated"
    private const val KEY_HARDWARE_ID = "license_hw_id"
    private const val KEY_USED_KEYS = "license_used_keys"
    private const val KEY_LAST_CHECK_TIME = "license_last_check_time"

    fun generateDeviceKey(androidId: String, typeCode: String): String {
        val input = androidId + "MODERN_MUSIC_2026_SECURE" + typeCode
        val md = java.security.MessageDigest.getInstance("SHA-256")
        val hashBytes = md.digest(input.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
            .take(12).uppercase(java.util.Locale.ROOT)
            .chunked(4).joinToString("-") // Format: XXXX-YYYY-ZZZZ
    }

    private fun getHardwareId(context: Context): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "UNKNOWN"
    }

    fun isActivated(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ACTIVATED, false)) return false

        val hwId = getHardwareId(context)
        val savedHwId = prefs.getString(KEY_HARDWARE_ID, "")
        if (savedHwId != hwId) {
            deactivate(context)
            return false // Hardware mismatch
        }

        val currentTime = System.currentTimeMillis()
        val lastCheck = prefs.getLong(KEY_LAST_CHECK_TIME, 0L)
        if (currentTime < lastCheck - 60000) { // Allowed 1 minute tolerance
            // Time cheat detected (clock rolled back)
            deactivate(context)
            return false
        }
        
        // Update last check time
        prefs.edit().putLong(KEY_LAST_CHECK_TIME, currentTime).apply()

        val expiry = prefs.getLong(KEY_EXPIRY, 0L)
        if (expiry != Long.MAX_VALUE && currentTime > expiry) {
            deactivate(context)
            return false // Expired
        }
        return true
    }

    fun daysRemaining(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val expiry = prefs.getLong(KEY_EXPIRY, 0L)
        if (expiry == Long.MAX_VALUE) return Long.MAX_VALUE
        val ms = expiry - System.currentTimeMillis()
        return if (ms > 0) TimeUnit.MILLISECONDS.toDays(ms) else 0L
    }

    fun licenseType(context: Context): String {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_TYPE, "") ?: ""
    }

    fun activate(context: Context, key: String): Pair<Boolean, String> {
        val trimmedKey = key.trim().uppercase()
        val androidId = getHardwareId(context)

        val expectedTEST = generateDeviceKey(androidId, "TEST")
        val expected1M = generateDeviceKey(androidId, "1M")
        val expected1Y = generateDeviceKey(androidId, "1Y")
        val expectedLT = generateDeviceKey(androidId, "LT")

        val licType = when (trimmedKey) {
            expectedTEST -> LicenseType.TEST
            expected1M -> LicenseType.MONTHLY
            expected1Y -> LicenseType.YEARLY
            expectedLT -> LicenseType.LIFETIME
            else -> return Pair(false, tr("Geçersiz Lisans Anahtarı. (Sadece bu cihaza özel üretilmiş anahtarlar kabul edilir)"))
        }
        
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val usedKeys = prefs.getStringSet(KEY_USED_KEYS, mutableSetOf()) ?: mutableSetOf()
        
        if (usedKeys.contains(trimmedKey)) {
            return Pair(false, tr("Bu ürün anahtarı daha önce kullanılmış."))
        }
        
        val currentTime = System.currentTimeMillis()
        val expiry = if (licType.daysValid == Long.MAX_VALUE / (24 * 60 * 60 * 1000))
            Long.MAX_VALUE
        else if (licType == LicenseType.TEST)
            currentTime + 60_000L // 60 seconds
        else
            currentTime + TimeUnit.DAYS.toMillis(licType.daysValid)

        val newUsedKeys = usedKeys.toMutableSet().apply { add(trimmedKey) }

        prefs.edit()
            .putBoolean(KEY_ACTIVATED, true)
            .putLong(KEY_EXPIRY, expiry)
            .putString(KEY_TYPE, licType.label)
            .putString(KEY_HARDWARE_ID, getHardwareId(context))
            .putLong(KEY_LAST_CHECK_TIME, currentTime)
            .putStringSet(KEY_USED_KEYS, newUsedKeys)
            .apply()
        return Pair(true, tr("Başarıyla Aktive Edildi!"))
    }

    fun deactivate(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val usedKeys = prefs.getStringSet(KEY_USED_KEYS, mutableSetOf()) ?: mutableSetOf()
        // Clear activation but keep used keys to prevent reuse
        prefs.edit()
            .putBoolean(KEY_ACTIVATED, false)
            .putLong(KEY_EXPIRY, 0L)
            .putString(KEY_TYPE, "")
            .putString(KEY_HARDWARE_ID, "")
            .putStringSet(KEY_USED_KEYS, usedKeys) // Keep locked keys
            .apply()
    }
}

fun copyDeviceId(context: Context, id: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(tr("Cihaz ID"), id))
    Toast.makeText(context, tr("Cihaz ID kopyalandı"), Toast.LENGTH_SHORT).show()
}

private fun shareDeviceId(context: Context, id: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, id)
    context.startActivity(Intent.createChooser(send, tr("Cihaz ID gönder")))
}

// ── License Screen UI ─────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicenseScreen(onActivated: () -> Unit) {
    val context = LocalContext.current
    val androidId = Settings.Secure.getString(
        context.contentResolver, Settings.Secure.ANDROID_ID
    ) ?: "BİLİNMİYOR"

    var keyInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.95f, targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "iconPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0D0221), Color(0xFF141419), Color(0xFF0A0F1A))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Animated icon
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .scale(pulse)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF6B48FF).copy(alpha = 0.8f), Color(0xFF488DFF).copy(alpha = 0.3f))
                        )
                    )
                    .border(2.dp, Color(0xFF6B48FF).copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(40.dp))
            }

            Text("Modern Music Premium", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text(tr("Bu uygulamayı kullanmak için\nbir aktivasyon kodu gereklidir."),
                color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp, textAlign = TextAlign.Center)

            // Device ID card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(tr("📱 Cihaz ID (Lisans Almak İçin)"), color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                SelectionContainer {
                    Text(androidId, color = Color(0xFF9D85FF), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { copyDeviceId(context, androidId) }) {
                        Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Kopyala"))
                    }
                    OutlinedButton(onClick = { shareDeviceId(context, androidId) }) {
                        Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Gönder"))
                    }
                }
            }

            // Key input
            TextField(
                value = keyInput,
                onValueChange = { keyInput = it.uppercase(); errorMsg = "" },
                trailingIcon = {
                    IconButton(onClick = {
                        val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clip.primaryClip?.getItemAt(0)?.text?.let {
                            keyInput = it.toString().trim().uppercase()
                            errorMsg = ""
                        }
                    }) { Icon(Icons.Default.ContentPaste, tr("Yapıştır"), tint = Color.White) }
                },
                placeholder = { Text(tr("Aktivasyon Kodunu Girin..."), color = Color.White.copy(alpha = 0.4f)) },
                leadingIcon = { Icon(Icons.Default.VpnKey, null, tint = Color(0xFF6B48FF)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.08f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                    focusedIndicatorColor = Color(0xFF6B48FF),
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color(0xFF6B48FF)
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                isError = errorMsg.isNotEmpty()
            )

            if (errorMsg.isNotEmpty()) {
                Text(errorMsg, color = Color(0xFFFF4874), fontSize = 13.sp, textAlign = TextAlign.Center)
            }

            // Activate button
            Button(
                onClick = {
                    isLoading = true
                    val (ok, msg) = LicenseManager.activate(context, keyInput)
                    isLoading = false
                    if (ok) onActivated()
                    else errorMsg = msg
                },
                enabled = keyInput.length >= 6 && !isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B48FF))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                } else {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Etkinleştir"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

        }
    }
}
