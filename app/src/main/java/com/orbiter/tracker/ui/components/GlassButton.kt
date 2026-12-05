package com.aether.tracker.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.aether.tracker.ui.theme.GlassBorder
import com.aether.tracker.ui.theme.GlassSurface

@Composable
fun GlassButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    size: Int = 60
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .shadow(elevation = 10.dp, shape = CircleShape, ambientColor = Color.White, spotColor = Color.White)
            .clip(CircleShape)
            .background(GlassSurface)
            .border(width = 1.dp, color = GlassBorder, shape = CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size((size * 0.4).dp)
        )
    }
}