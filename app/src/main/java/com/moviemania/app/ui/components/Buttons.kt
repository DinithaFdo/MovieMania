package com.moviemania.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.moviemania.app.ui.theme.FocusedBorder
import com.moviemania.app.ui.theme.NetflixMediumGray
import com.moviemania.app.ui.theme.NetflixRed

@Composable
fun FocusableButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = true,
    enabled: Boolean = true
) {
    var isFocused by remember { mutableStateOf(false) }
    
    Box(
        modifier = modifier
            .height(56.dp)
            .scale(if (isFocused) 1.1f else 1f)
            .background(
                color = if (isPrimary) NetflixRed else NetflixMediumGray,
                shape = RoundedCornerShape(4.dp)
            )
            .then(
                if (isFocused) Modifier.border(4.dp, FocusedBorder, RoundedCornerShape(4.dp))
                else Modifier.border(2.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(enabled)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled) Color.White else Color.Gray
        )
    }
}

@Composable
fun CategoryChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    
    Box(
        modifier = modifier
            .height(40.dp)
            .scale(if (isFocused) 1.05f else 1f)
            .background(
                color = if (isSelected) NetflixRed else NetflixMediumGray,
                shape = RoundedCornerShape(20.dp)
            )
            .then(
                if (isFocused) Modifier.border(2.dp, FocusedBorder, RoundedCornerShape(20.dp))
                else Modifier
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White
        )
    }
}
