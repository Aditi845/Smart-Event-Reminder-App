package com.android.eventeaseproject.ui.components

// CO1: Custom Rating Bar composable (as per Unit I syllabus)
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CustomRatingBar(
    rating: Int,
    maxStars: Int = 5,
    starSize: Dp = 28.dp,
    activeColor: Color = Color(0xFFF59E0B),
    inactiveColor: Color = Color(0xFFD1D5DB),
    onRatingChange: (Int) -> Unit = {}
) {
    Row {
        for (i in 1..maxStars) {
            Icon(
                imageVector = if (i <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = "Star $i",
                tint = if (i <= rating) activeColor else inactiveColor,
                modifier = Modifier
                    .size(starSize)
                    .clickable { onRatingChange(i) }
            )
        }
    }
}
