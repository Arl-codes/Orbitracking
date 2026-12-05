package com.aether.tracker

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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
        Button(
            onClick = onAccept,
            colors = ButtonDefaults.buttonColors(containerColor = GlassSurface),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("ACCEPT", style = Typography.bodyMedium, color = TextPrimary)
        }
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
            "To track your focus, Aether requires usage access permissions. Open settings and find Aether to grant access.",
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
        Text("Tap to open settings, then return and press check again.", color = Color.Gray, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onGranted,
            colors = ButtonDefaults.buttonColors(containerColor = GlassSurface),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("CONTINUE", style = Typography.bodyMedium, color = TextPrimary)
        }
    }
}

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    var usageTime by remember { mutableStateOf(0L) }
    
    LaunchedEffect(Unit) {
        usageTime = getTodayUsageTime(context)
    }

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = tween(durationMillis = 150), label = "scale"
    )

    Column(
        modifier = Modifier.fillMaxSize().background(DarkBackground).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("AETHER", style = Typography.bodyMedium, color = TextPrimary)
            Text("N° 31", style = Typography.bodyMedium, color = TextPrimary)
            Text("2026", style = Typography.bodyMedium, color = TextPrimary)
        }

        Spacer(modifier = Modifier.weight(1f))

        Text("TODAY'S FOCUS", style = Typography.titleLarge.copy(fontSize = 32.sp), color = TextPrimary)
        Text("Tracked", style = Typography.displayLarge, color = Color.LightGray)
        Text("Aether", style = Typography.bodyMedium, color = Color.Gray)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(formatTime(usageTime), style = Typography.titleLarge.copy(fontSize = 48.sp), color = AccentRed)

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .scale(scale)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { 
                    isPressed = !isPressed 
                    usageTime = getTodayUsageTime(context)
                },
            contentAlignment = Alignment.Center
        ) {
            GlassButton(
                icon = Icons.Default.PlayArrow,
                contentDescription = "Refresh",
                onClick = { 
                    isPressed = !isPressed
                    usageTime = getTodayUsageTime(context)
                },
                size = 90
            )
        }
        Spacer(modifier = Modifier.height(64.dp))
    }
}