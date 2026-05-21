package com.android.eventeaseproject.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.android.eventeaseproject.ui.components.categoryColor
import com.android.eventeaseproject.viewmodel.EventViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(navController: NavController, vm: EventViewModel, eventId: String) {
    val event = vm.getEventById(eventId)

    if (event == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Event not found")
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Event Detail") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(categoryColor(event.category).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(event.category.emoji, style = MaterialTheme.typography.displayLarge)
            }

            Text(event.title, style = MaterialTheme.typography.headlineMedium)

            if (event.description.isNotEmpty()) {
                Text(event.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            HorizontalDivider()

            // Details
            DetailRow(Icons.Default.CalendarMonth, "Date", event.date)
            DetailRow(Icons.Default.Schedule, "Time", event.time)
            if (event.location.isNotEmpty()) DetailRow(Icons.Default.LocationOn, "Location", event.location)
            DetailRow(Icons.Default.Category, "Category", "${event.category.emoji} ${event.category.label}")
            if (event.reminderEnabled) DetailRow(Icons.Default.Notifications, "Reminder", "Enabled")

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { vm.toggleBookmark(event.id) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (event.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (event.isBookmarked) "Bookmarked" else "Bookmark")
                }
                Button(
                    onClick = { navController.navigate("edit/${event.id}") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Edit, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Edit")
                }
            }
        }
    }
}

@Composable
private fun DetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
