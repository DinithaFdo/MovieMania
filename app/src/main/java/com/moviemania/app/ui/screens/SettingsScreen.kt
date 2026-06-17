package com.moviemania.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.moviemania.app.data.preferences.UserPreferences
import com.moviemania.app.ui.theme.NetflixBlack
import com.moviemania.app.util.Constants
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    userPreferences: UserPreferences,
    navController: NavController
) {
    val scope = rememberCoroutineScope()
    val currentSubtitleLanguage by userPreferences.subtitleLanguage.collectAsState(initial = Constants.SubtitleLanguage.ENGLISH.code)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NetflixBlack)
    ) {
        // Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.Black.copy(alpha = 0.9f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }
        }
        
        // Settings Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // Subtitle Language Section
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Subtitle Language",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                
                Text(
                    text = "Choose your preferred subtitle language. Subtitles will be automatically loaded when available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )
                
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SubtitleOption(
                        language = Constants.SubtitleLanguage.ENGLISH,
                        isSelected = currentSubtitleLanguage == Constants.SubtitleLanguage.ENGLISH.code,
                        onSelect = {
                            scope.launch {
                                userPreferences.setSubtitleLanguage(Constants.SubtitleLanguage.ENGLISH.code)
                            }
                        }
                    )
                    
                    SubtitleOption(
                        language = Constants.SubtitleLanguage.SINHALA,
                        isSelected = currentSubtitleLanguage == Constants.SubtitleLanguage.SINHALA.code,
                        onSelect = {
                            scope.launch {
                                userPreferences.setSubtitleLanguage(Constants.SubtitleLanguage.SINHALA.code)
                            }
                        }
                    )
                    
                    SubtitleOption(
                        language = Constants.SubtitleLanguage.NONE,
                        isSelected = currentSubtitleLanguage == Constants.SubtitleLanguage.NONE.code,
                        onSelect = {
                            scope.launch {
                                userPreferences.setSubtitleLanguage(Constants.SubtitleLanguage.NONE.code)
                            }
                        }
                    )
                }
            }
            
            Divider(color = Color.White.copy(alpha = 0.2f))
            
            // About Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "About",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                
                Text(
                    text = "MovieMania v1.0",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.7f)
                )
                
                Text(
                    text = "A modern streaming app for Android TV",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
fun SubtitleOption(
    language: Constants.SubtitleLanguage,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        color = if (isSelected) Color.Red.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = language.displayName,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
            
            RadioButton(
                selected = isSelected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(
                    selectedColor = Color.Red,
                    unselectedColor = Color.White.copy(alpha = 0.5f)
                )
            )
        }
    }
}
