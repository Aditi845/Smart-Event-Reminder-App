package com.android.eventeaseproject.data.model

import java.util.UUID

data class Event(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val date: String,
    val time: String,
    val location: String = "",
    val category: EventCategory = EventCategory.OTHER,
    val reminderEnabled: Boolean = false,
    val isBookmarked: Boolean = false
)

enum class EventCategory(val label: String, val emoji: String) {
    CONFERENCE("Conference", "🎤"),
    WORKSHOP("Workshop", "🛠️"),
    PARTY("Party", "🎉"),
    MEETING("Meeting", "🤝"),
    CONCERT("Concert", "🎵"),
    SPORTS("Sports", "⚽"),
    BIRTHDAY("Birthday", "🎂"),
    OTHER("Other", "📌")
}
