package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Authentic Blue "PAID" rubber stamp with rotation and double border.
 */
@Composable
fun BluePaidStamp(
    date: String = "",
    modifier: Modifier = Modifier,
    isLarge: Boolean = false
) {
    val stampColor = Color(0xFF0284C7) // Classic Blue Stamp Color

    Box(
        modifier = modifier
            .rotate(-14f)
            .border(
                width = if (isLarge) 3.5.dp else 2.5.dp,
                color = stampColor,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(if (isLarge) 4.dp else 3.dp)
            .border(
                width = 1.dp,
                color = stampColor.copy(alpha = 0.8f),
                shape = RoundedCornerShape(5.dp)
            )
            .padding(horizontal = if (isLarge) 16.dp else 10.dp, vertical = if (isLarge) 6.dp else 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "PAID",
                color = stampColor,
                fontSize = if (isLarge) 24.sp else 18.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 2.sp
            )
            if (date.isNotBlank()) {
                Text(
                    text = "TARIKH: $date",
                    color = stampColor,
                    fontSize = if (isLarge) 9.sp else 7.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}
