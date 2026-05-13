package com.example.sahyadrisamrakshane.model

import com.google.firebase.firestore.DocumentId

enum class Screen {
    Login, Dashboard, Reports, Tips, Officer,
    Type, Photo, ConfirmPhoto, Location, Details, Review, Confirmation,
    Status, OfficerDetail
}

/** Whether the logged-in user is a forest officer or a citizen reporter. */
enum class UserRole { Citizen, Officer }

/** Possible lifecycle stages for a report. */
enum class ReportStatus(val label: String, val next: String?) {
    Pending   ("Pending Sync",    "reported"),
    Reported  ("Reported",        "verified"),
    Verified  ("Verified",        "dispatched"),
    Dispatched("Team Dispatched", "resolved"),
    Resolved  ("Resolved",        null)
}

data class IncidentType(
    val id: String,
    val code: String,
    val title: String,
    val detail: String
)

data class ReportDraft(
    val type: String      = "fire",
    val photoTaken: Boolean = false,
    val latitude: Double  = 13.1234,
    val longitude: Double = 75.5678,
    val accuracy: Int     = 15,
    val address: String   = "",
    val description: String = "",
    val anonymous: Boolean  = false
)

data class OfficerNote(
    val timestamp: Long = System.currentTimeMillis(),
    val message: String = ""
)

data class IncidentReport(
    @DocumentId
    val id: String = "",
    val type: String = "",
    val title: String = "",
    val address: String = "",
    val description: String = "",
    val status: String = "reported",             // matches ReportStatus.name.lowercase()
    val synced: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracy: Int = 0,
    val anonymous: Boolean = false,
    val officerNotes: List<OfficerNote> = emptyList(),
    val assignedTeam: String = "",
    val eta: String = ""
)
