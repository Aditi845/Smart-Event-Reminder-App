package com.android.eventeaseproject.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.android.eventeaseproject.data.datastore.UserPreferencesRepository
import com.android.eventeaseproject.data.model.Event
import com.android.eventeaseproject.data.model.EventCategory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EventViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = UserPreferencesRepository(application)

    // Events list
    private val _events = mutableStateListOf<Event>()
    val events: List<Event> = _events

    // DataStore flows (CO5)
    val userName = prefs.userName.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "Guest")
    val userEmail = prefs.userEmail.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "")
    val darkMode = prefs.darkMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), false)
    val notificationsEnabled = prefs.notificationsEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), true)
    val isLoggedIn = prefs.isLoggedIn.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), false)

    // Search & filter state
    var searchQuery by mutableStateOf("")
    var selectedCategory by mutableStateOf<EventCategory?>(null)

    val filteredEvents: List<Event>
        get() = _events.filter { event ->
            val matchesSearch = event.title.contains(searchQuery, ignoreCase = true) ||
                    event.description.contains(searchQuery, ignoreCase = true) ||
                    event.location.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == null || event.category == selectedCategory
            matchesSearch && matchesCategory
        }

    val bookmarkedEvents: List<Event>
        get() = _events.filter { it.isBookmarked }

    // CRUD operations
    fun addEvent(event: Event) {
        _events.add(0, event) // newest first
    }

    fun updateEvent(id: String, updated: Event) {
        val index = _events.indexOfFirst { it.id == id }
        if (index >= 0) _events[index] = updated
    }

    fun deleteEvent(id: String) {
        _events.removeAll { it.id == id }
    }

    fun toggleBookmark(id: String) {
        val index = _events.indexOfFirst { it.id == id }
        if (index >= 0) {
            _events[index] = _events[index].copy(isBookmarked = !_events[index].isBookmarked)
        }
    }

    fun getEventById(id: String): Event? = _events.find { it.id == id }

    // DataStore updates (CO5)
    fun saveProfile(name: String, email: String) = viewModelScope.launch {
        prefs.saveUserName(name)
        prefs.saveUserEmail(email)
    }

    fun toggleDarkMode() = viewModelScope.launch {
        prefs.setDarkMode(!darkMode.value)
    }

    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.setNotificationsEnabled(enabled)
    }

    fun login(name: String, email: String) = viewModelScope.launch {
        prefs.saveUserName(name)
        prefs.saveUserEmail(email)
        prefs.setLoggedIn(true)
    }

    fun logout() = viewModelScope.launch {
        prefs.setLoggedIn(false)
    }

    init {
        // Seed sample events
        _events.addAll(listOf(
            Event(title = "Tech Conference 2025", description = "Annual technology summit covering AI, Cloud & DevOps.", date = "15/06/2025", time = "09:00", location = "Mumbai Convention Center", category = EventCategory.CONFERENCE, isBookmarked = true),
            Event(title = "Jetpack Compose Workshop", description = "Hands-on workshop for modern Android UI development.", date = "20/06/2025", time = "10:30", location = "Bangalore Tech Hub", category = EventCategory.WORKSHOP),
            Event(title = "Team Birthday Bash", description = "Celebrating our awesome team members!", date = "25/06/2025", time = "18:00", location = "Office Terrace", category = EventCategory.BIRTHDAY),
            Event(title = "Product Sprint Meeting", description = "Q3 planning and feature roadmap discussion.", date = "01/07/2025", time = "11:00", location = "Conference Room B", category = EventCategory.MEETING),
            Event(title = "Indie Music Night", description = "Local indie bands perform live.", date = "05/07/2025", time = "20:00", location = "The Blue Stage", category = EventCategory.CONCERT),
        ))
    }
}
