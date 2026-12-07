package com.aether.tracker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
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
        val prefs = getSharedPreferences("AetherPrefs", Context.MODE_PRIVATE)
        val hasAccepted = prefs.getBoolean("terms_accepted", false)
        val startDest = if (hasAccepted) "dashboard" else "terms"

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(background = DarkBackground),
                typography = Typography
            ) {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = startDest
                ) {
                    composable("terms") {
                        TermsScreen {
                            prefs.edit()
                                .putBoolean("terms_accepted", true)
                                .apply()
                            navController.navigate("permissions")
                        }
                    }

                    composable("permissions") {
                        PermissionsScreen {
                            navController.navigate("dashboard")
                        }
                    }

                    composable("dashboard") {
                        DashboardScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun TermsScreen(onAccept: () -> Unit) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "AETHER",
            style = Typography.titleLarge,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "By entering, you agree to track your time. Your data is stored locally and privately.",
            style = Typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        GlassButton(
            icon = Icons.Default.Check,
            contentDescription = "Accept",
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onAccept()
            },
            size = 70
        )
    }
}

@Composable
fun PermissionsScreen(onGranted: () -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "USAGE ACCESS",
            style = Typography.titleLarge,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Aether requires usage access permissions to read app data.",
            style = Typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        GlassButton(
            icon = Icons.Default.Check,
            contentDescription = "Grant",
            onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                )
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onGranted) {
            Text(
                text = "I have granted access -> Continue",
                color = TextPrimary,
                style = Typography.bodyMedium
            )
        }
    }
}

@Composable
fun AnimatedCounter(targetTime: Long) {
    val animatedTime by animateLongAsState(
        initialValue = 0L,
        targetValue = targetTime,
        animationSpec = tween(
            durationMillis = 2000,
            easing = FastOutSlowInEasing
        )
    )

    Text(
        text = formatTime(animatedTime),
        style = Typography.titleLarge.copy(fontSize = 56.sp),
        color = TextPrimary
    )
}

@Composable
fun animateLongAsState(
    initialValue: Long,
    targetValue: Long,
    animationSpec: AnimationSpec<Float>
): State<Long> {
    val anim = remember { Animatable(initialValue.toFloat()) }

    LaunchedEffect(targetValue) {
        anim.animateTo(targetValue.toFloat(), animationSpec)
    }

    return remember {
        derivedStateOf {
            anim.value.toLong()
        }
    }
}

@Composable
fun RadialDial(
    progress: Float,
    totalTime: Long,
    goalMillis: Long
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(
            durationMillis = 1500,
            easing = FastOutSlowInEasing
        ),
        label = "dial"
    )

    val isOverGoal = totalTime > goalMillis

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(280.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.width / 2 - 20f
            val tickCount = 60

            for (i in 0 until tickCount) {
                val angle = (i * 360f / tickCount) - 90f
                val angleRad = Math.toRadians(angle.toDouble())
                val isMajor = i % 5 == 0
                val tickLength = if (isMajor) 25f else 10f
                val tickWidth = if (isMajor) 4f else 2f

                val startX =
                    center.x + (radius - tickLength) * cos(angleRad).toFloat()
                val startY =
                    center.y + (radius - tickLength) * sin(angleRad).toFloat()
                val endX = center.x + radius * cos(angleRad).toFloat()
                val endY = center.y + radius * sin(angleRad).toFloat()

                drawLine(
                    color = if (
                        angle <= -90f + (animatedProgress * 360f)
                    ) {
                        if (isOverGoal) Color.Red else AetherPurple
                    } else {
                        Color.DarkGray
                    },
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = tickWidth
                )
            }

            drawArc(
                brush = Brush.sweepGradient(
                    listOf(
                        if (isOverGoal) Color.Red else AetherPurple,
                        if (isOverGoal) {
                            Color(0xFFFF5252)
                        } else {
                            AetherPurpleGlow
                        }
                    )
                ),
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                topLeft = Offset(
                    center.x - radius + 40f,
                    center.y - radius + 40f
                ),
                size = Size(
                    (radius - 40f) * 2,
                    (radius - 40f) * 2
                ),
                style = Stroke(width = 8f)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isOverGoal) "OVER GOAL" else "TODAY",
                style = Typography.bodyMedium,
                color = if (isOverGoal) Color.Red else Color.Gray
            )

            AnimatedCounter(totalTime)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences(
        "AetherPrefs",
        Context.MODE_PRIVATE
    )

    var totalTime by remember { mutableStateOf(0L) }
    var appList by remember { mutableStateOf<List<AppUsage>>(emptyList()) }
    var showSettings by remember { mutableStateOf(false) }
    var goalHours by remember {
        mutableStateOf(prefs.getInt("goal_hours", 8))
    }

    val haptic = LocalHapticFeedback.current
    val goalMillis = goalHours * 60 * 60 * 1000L

    fun refreshData() {
        val (time, list) = getTodayUsageStats(context)
        totalTime = time
        appList = list

        if (totalTime > goalMillis) {
            sendGoalNotification(context, formatTime(totalTime))
        }
    }

    LaunchedEffect(Unit) {
        refreshData()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        FluidBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AETHER",
                    style = Typography.bodyMedium,
                    color = TextPrimary
                )

                Text(
                    text = "OPUS",
                    style = Typography.bodyMedium,
                    color = TextPrimary
                )

                IconButton(onClick = { showSettings = true }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            RadialDial(
                progress = (
                    totalTime.toFloat() / goalMillis
                ).coerceIn(0f, 1f),
                totalTime = totalTime,
                goalMillis = goalMillis
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(appList) { app ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = GlassSurface
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            brush = SolidColor(
                                Color.White.copy(alpha = 0.2f)
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(16.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (app.icon != null) {
                                Image(
                                    bitmap = app.icon.asImageBitmap(),
                                    contentDescription = app.appName,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.DarkGray)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Text(
                                text = app.appName,
                                style = Typography.bodyMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text = formatTime(app.timeInForeground),
                                style = Typography.titleLarge.copy(
                                    fontSize = 14.sp
                                ),
                                color = AetherPurpleGlow
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(
                                        HapticFeedbackType.LongPress
                                    )

                                    val intent = Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                                    ).apply {
                                        data = android.net.Uri.parse(
                                            "package:${app.packageName}"
                                        )
                                    }

                                    context.startActivity(intent)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ExitToApp,
                                    contentDescription = "Kill App",
                                    tint = Color.Red.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            GlassButton(
                icon = Icons.Default.Refresh,
                contentDescription = "Refresh",
                onClick = {
                    haptic.performHapticFeedback(
                        HapticFeedbackType.LongPress
                    )
                    refreshData()
                },
                size = 70
            )
        }

        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                containerColor = GlassSurface,
                title = {
                    Text(
                        text = "Settings",
                        color = TextPrimary
                    )
                },
                text = {
                    Column {
                        Text(
                            text = "Daily Screen Time Goal",
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Slider(
                            value = goalHours.toFloat(),
                            onValueChange = {
                                goalHours = it.toInt()
                            },
                            valueRange = 1f..16f,
                            steps = 15,
                            colors = SliderDefaults.colors(
                                thumbColor = AetherPurple,
                                activeTrackColor = AetherPurple
                            )
                        )

                        Text(
                            text = "$goalHours Hours",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                prefs.edit()
                                    .putInt("goal_hours", goalHours)
                                    .apply()

                                showSettings = false
                                refreshData()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AetherPurple
                            )
                        ) {
                            Text("Save Goal")
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { showSettings = false }
                    ) {
                        Text(
                            text = "Close",
                            color = TextPrimary
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun FluidBackground() {
    val infiniteTransition = rememberInfiniteTransition(
        label = "fluid"
    )

    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 15000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        )
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val path = Path().apply {
            moveTo(0f, size.height * 0.8f)

            quadraticBezierTo(
                size.width * 0.5f,
                size.height * 0.8f + offset,
                size.width,
                size.height * 0.8f
            )

            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }

        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(
                    AetherPurple.copy(alpha = 0.15f),
                    Color.Transparent
                )
            )
        )
    }
}
