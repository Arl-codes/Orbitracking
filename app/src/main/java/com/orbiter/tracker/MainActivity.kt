package com.aether.tracker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aether.tracker.ui.components.GlassButton
import com.aether.tracker.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check if user already accepted terms
        val prefs = getSharedPreferences("AetherPrefs", Context.MODE_PRIVATE)
        val hasAccepted = prefs.getBoolean("terms_accepted", false)
        val startDest = if (hasAccepted) "dashboard" else "terms"

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(background = DarkBackground),
                typography = Typography
            ) {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = startDest) {
                    composable("terms") { 
                        TermsScreen { 
                            prefs.edit().putBoolean("terms_accepted", true).apply()
                            navController.navigate("permissions") 
                        } 
                    }
                    composable("permissions") { 
                        PermissionsScreen { navController.navigate("dashboard") } 
                    }
                    composable("dashboard") { DashboardScreen() }
                }
            }
        }
    }
}

@Composable
fun TermsScreen(onAccept: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier.fillMaxSize().background(DarkBackground).padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("AETHER", style = Typography.titleLarge, color = TextPrimary)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "By entering, you agree to track your time. Your data is stored locally and privately.",
            style = Typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(48.dp))
        GlassButton(icon = Icons.Default.Check, contentDescription = "Accept", onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onAccept()
        }, size = 70)
    }
}

@Composable
fun PermissionsScreen(onGranted: () -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize().background(DarkBackground).padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("USAGE ACCESS", style = Typography.titleLarge, color = TextPrimary)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "To track your focus, Aether requires usage access permissions.",
            style = Typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(48.dp))
        GlassButton(icon = Icons.Default.Check, contentDescription = "Grant", onClick = {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            context.startActivity(intent)
        })
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onGranted) {
            Text("I have granted access -> Continue", color = TextPrimary, style = Typography.bodyMedium)
        }
    }
}

@Composable
fun RadialDial(progress: Float, totalTime: String) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1500, easing = FastOutSlowInEasing),
        label = "dial"
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(280.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.width / 2 - 20f
            val tickCount = 60

            // Draw Tick Marks
            for (i in 0 until tickCount) {
                val angle = (i * 360f / tickCount) - 90f
                val angleRad = Math.toRadians(angle.toDouble())
                val isMajor = i % 5 == 0
                val tickLength = if (isMajor) 25f else 10f
                val tickWidth = if (isMajor) 4f else 2f

                val startX = center.x + (radius - tickLength) * cos(angleRad).toFloat()
                val startY = center.y + (radius - tickLength) * sin(angleRad).toFloat()
                val endX = center.x + radius * cos(angleRad).toFloat()
                val endY = center.y + radius * sin(angleRad).toFloat()

                drawLine(
                    color = if (angle <= -90f + (animatedProgress * 360f)) AetherPurple else Color.DarkGray,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = tickWidth
                )
            }

            // Draw Progress Arc
            drawArc(
                brush = Brush.sweepGradient(listOf(AetherPurple, AetherPurpleGlow, AetherPurple)),
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                topLeft = Offset(center.x - radius + 40f, center.y - radius + 40f),
                size = Size((radius - 40f) * 2, (radius - 40f) * 2),
                style = Stroke(width = 8f)
            )
        }
        
        // Center Text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("TODAY", style = Typography.bodyMedium, color = Color.Gray)
            Text(totalTime, style = Typography.titleLarge.copy(fontSize = 40.sp), color = TextPrimary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    var totalTime by remember { mutableStateOf(0L) }
    var appList by remember { mutableStateOf<List<AppUsage>>(emptyList()) }
    val haptic = LocalHapticFeedback.current

    // 8 hour goal for the dial
    val goalMillis = 8 * 60 * 60 * 1000L 

    fun refreshData() {
        val (time, list) = getTodayUsageStats(context)
        totalTime = time
        appList = list
    }

    LaunchedEffect(Unit) {
        refreshData()
    }

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        FluidBackground()

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("AETHER", style = Typography.bodyMedium, color = TextPrimary)
                Text("FOCUS", style = Typography.bodyMedium, color = TextPrimary)
                Text("OPUS", style = Typography.bodyMedium, color = TextPrimary)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // The New Radial Dial
            RadialDial(
                progress = (totalTime.toFloat() / goalMillis).coerceIn(0f, 1f),
                totalTime = formatTime(totalTime)
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            // App Usage List with Icons
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(appList) { app ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = GlassSurface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // App Icon
                            if (app.icon != null) {
                                Image(
                                    bitmap = app.icon.asImageBitmap(),
                                    contentDescription = app.appName,
                                    modifier = Modifier.size(36.dp).clip(CircleShape)
                                )
                            } else {
                                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.DarkGray))
                            }
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            Text(app.appName, style = Typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                            
                            Text(formatTime(app.timeInForeground), style = Typography.titleLarge.copy(fontSize = 14.sp), color = AetherPurpleGlow)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            GlassButton(
                icon = Icons.Default.Refresh,
                contentDescription = "Refresh",
                onClick = { 
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    refreshData() 
                },
                size = 70
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun FluidBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "fluid")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "offset"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val path = Path().apply {
            moveTo(0f, size.height * 0.8f)
            quadraticBezierTo(
                size.width * 0.5f, size.height * 0.8f + offset,
                size.width, size.height * 0.8f
            )
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(AetherPurple.copy(alpha = 0.15f), Color.Transparent)
            )
        )
    }
}
