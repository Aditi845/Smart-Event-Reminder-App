package com.android.eventeaseproject.ui.screens

// CO2: DatePickerDialog, TimePickerDialog (Unit III)
// CO3: Notifications on save (Unit III)
// CO4: Custom TextField, Button, Modifier usage (Unit IV)
// CO5: Runtime permissions (Unit V)

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.android.eventeaseproject.data.model.Event
import com.android.eventeaseproject.data.model.EventCategory
import com.android.eventeaseproject.ui.components.CustomRatingBar
import com.android.eventeaseproject.ui.components.categoryColor
import com.android.eventeaseproject.utils.showEventSavedNotification
import com.android.eventeaseproject.utils.scheduleWorkManagerReminder
import com.android.eventeaseproject.viewmodel.EventViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventScreen(navController: NavController, vm: EventViewModel, eventId: String?) {
    val context = LocalContext.current
    val existingEvent = eventId?.let { vm.getEventById(it) }
    val isEditing = existingEvent != null

    var title by remember { mutableStateOf(existingEvent?.title ?: "") }
    var description by remember { mutableStateOf(existingEvent?.description ?: "") }
    var date by remember { mutableStateOf(existingEvent?.date ?: "") }
    var time by remember { mutableStateOf(existingEvent?.time ?: "") }
    var location by remember { mutableStateOf(existingEvent?.location ?: "") }
    var reminderEnabled by remember { mutableStateOf(existingEvent?.reminderEnabled ?: false) }
    var selectedCategory by remember { mutableStateOf(existingEvent?.category ?: EventCategory.OTHER) }
    var rating by remember { mutableStateOf(0) }
    var titleError by remember { mutableStateOf(false) }

    // CO2: Date Picker Dialog
    fun pickDate() {
        val c = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, y, m, d -> date = "$d/${m + 1}/$y" },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // CO3: Time Picker Dialog (Unit III)
    fun pickTime() {
        val c = Calendar.getInstance()
        TimePickerDialog(
            context,
            { _, h, min -> time = String.format("%02d:%02d", h, min) },
            c.get(Calendar.HOUR_OF_DAY),
            c.get(Calendar.MINUTE),
            true
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Event ✏️" else "New Event 📝") },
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
            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; titleError = false },
                label = { Text("Event Title *") },
                leadingIcon = { Icon(Icons.Default.Title, null) },
                isError = titleError,
                supportingText = { if (titleError) Text("Title is required") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                leadingIcon = { Icon(Icons.Default.Description, null) },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3
            )

            // CO4: Category selector using custom chips
            Text("Category", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EventCategory.values().forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text("${cat.emoji} ${cat.label}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = categoryColor(cat).copy(alpha = 0.2f)
                        )
                    )
                }
            }

            // Location
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Date & Time pickers (CO2: DatePickerDialog, TimePickerDialog)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { pickDate() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CalendarMonth, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (date.isEmpty()) "Pick Date" else date)
                }
                OutlinedButton(
                    onClick = { pickTime() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Schedule, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (time.isEmpty()) "Pick Time" else time)
                }
            }

            // CO1: Custom Rating Bar (Unit I)
            Text("Event Priority", style = MaterialTheme.typography.titleMedium)
            CustomRatingBar(rating = rating, onRatingChange = { rating = it })

            // Reminder toggle (CO2: Notification + AlarmManager)
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Notifications, null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Enable Reminder", style = MaterialTheme.typography.titleMedium)
                            Text("Get notified before the event", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
            }

            // Save button
            Button(
                onClick = {
                    titleError = title.isBlank()
                    if (!titleError) {
                        val event = Event(
                            id = existingEvent?.id ?: java.util.UUID.randomUUID().toString(),
                            title = title,
                            description = description,
                            date = date.ifEmpty { "TBD" },
                            time = time.ifEmpty { "TBD" },
                            location = location,
                            category = selectedCategory,
                            reminderEnabled = reminderEnabled
                        )
                        if (isEditing) vm.updateEvent(event.id, event) else vm.addEvent(event)

                        // CO3: Notification on save (Unit III)
                        showEventSavedNotification(context, title)

                        // CO2: WorkManager reminder
                        if (reminderEnabled) scheduleWorkManagerReminder(context, title)

                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Save, null)
                Spacer(Modifier.width(8.dp))
                Text(if (isEditing) "Update Event" else "Save Event", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
