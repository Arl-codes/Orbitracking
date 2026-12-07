package com.aether.tracker

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aether.tracker.ui.components.GlassButton
import com.aether.tracker.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(background = DarkBackground),
                typography = Typography
            ) {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "terms") {
                    composable("terms") { TermsScreen { navController.navigate("permissions") } }
                    composable("permissions") { PermissionsScreen { navController.navigate("dashboard") } }
                    composable("dashboard") { DashboardScreen() }
                }
            }
        }
    }
}

@Composable
fun TermsScreen(onAccept: () -> Unit) {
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
        GlassButton(icon = Icons.Default.Check, contentDescription = "Accept", onClick = onAccept, size = 70)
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
                colors = listOf(Color(0x22FFFFFF), Color(0x05FFFFFF))
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    var totalTime by remember { mutableStateOf(0L) }
    var appList by remember { mutableStateOf<List<AppUsage>>(emptyList()) }

    // Fetch data function
    fun refreshData() {
        val (time, list) = getTodayUsageStats(context)
        totalTime = time
        appList = list
    }

    LaunchedEffect(Unit) {
        refreshData()
    }

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        // Reactive Glass Background Wave
        FluidBackground()

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("AETHER", style = Typography.bodyMedium, color = TextPrimary)
                Text("FOCUS", style = Typography.bodyMedium, color = TextPrimary)
                Text("OPUS", style = Typography.bodyMedium, color = TextPrimary)
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Main Time Display
            Text("TODAY'S SCREEN TIME", style = Typography.bodyMedium, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Text(formatTime(totalTime), style = Typography.titleLarge.copy(fontSize = 56.sp), color = AccentRed)
            
            Spacer(modifier = Modifier.height(32.dp))

            // App Usage List
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(appList) { app ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = GlassSurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.appName, style = Typography.bodyMedium, color = TextPrimary)
                            Text(formatTime(app.timeInForeground), style = Typography.titleLarge.copy(fontSize = 16.sp), color = Color.LightGray)
                        }
                    }
                }
            }

            // Refresh Button
            Spacer(modifier = Modifier.height(16.dp))
            GlassButton(
                icon = Icons.Default.Refresh,
                contentDescription = "Refresh",
                onClick = { refreshData() },
                size = 70
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
