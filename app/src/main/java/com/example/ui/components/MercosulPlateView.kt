package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MercosulBg
import com.example.ui.theme.MercosulBlue
import com.example.ui.theme.MercosulText

@Composable
fun MercosulPlateView(
    plate: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val height = if (compact) 32.dp else 40.dp
    val width = if (compact) 100.dp else 125.dp
    val headerHeight = if (compact) 10.dp else 13.dp
    val fontSize = if (compact) 13.sp else 16.sp

    Column(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, Color(0xFF64748B), RoundedCornerShape(4.dp))
            .background(MercosulBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Blue Mercosul strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .background(MercosulBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "BRASIL",
                color = Color.White,
                fontSize = if (compact) 7.sp else 8.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
        }

        // Plate Letters / Numbers
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = plate.uppercase(),
                color = MercosulText,
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp
            )
        }
    }
}
