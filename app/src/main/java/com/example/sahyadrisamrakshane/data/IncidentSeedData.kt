package com.example.sahyadrisamrakshane.data

import com.example.sahyadrisamrakshane.model.IncidentReport
import com.example.sahyadrisamrakshane.model.IncidentType
import com.example.sahyadrisamrakshane.model.OfficerNote

val incidentTypes = listOf(
    IncidentType("fire",      "FI", "Forest Fire",        "Rapid flames, smoke, or burnt vegetation"),
    IncidentType("landslide", "LS", "Landslide",          "Earth, rock, or road collapse"),
    IncidentType("cutting",   "CT", "Illegal Cutting",    "Unauthorized felling or timber transport"),
    IncidentType("wildlife",  "WL", "Wildlife Sighting",  "Injured, displaced, or unsafe animal encounter")
)

fun incidentType(typeId: String): IncidentType =
    incidentTypes.firstOrNull { it.id == typeId } ?: incidentTypes.first()

fun initialReports(): List<IncidentReport> = listOf(

    // 1 — Reported (officer must verify)
    IncidentReport(
        id          = "FG-2026-001234",
        type        = "fire",
        title       = "Forest Fire",
        address     = "Kumara Peak Trail, Sector 4",
        description = "Heavy smoke seen rising from south ridge. Flames visible through binoculars.",
        status      = "reported",
        synced      = true,
        createdAt   = System.currentTimeMillis() - 7_200_000,
        latitude    = 13.1234,
        longitude   = 75.5678,
        accuracy    = 15,
        anonymous   = false
    ),

    // 2 — Verified (officer must dispatch)
    IncidentReport(
        id          = "FG-2026-001235",
        type        = "wildlife",
        title       = "Wildlife Sighting",
        address     = "Pushpagiri Reserve, Block B",
        description = "An injured leopard spotted near the trekking path. Tourists nearby.",
        status      = "verified",
        synced      = true,
        createdAt   = System.currentTimeMillis() - 3_600_000,
        latitude    = 12.8823,
        longitude   = 75.7412,
        accuracy    = 10,
        anonymous   = false,
        officerNotes = listOf(
            OfficerNote(
                timestamp = System.currentTimeMillis() - 2_700_000,
                message   = "Confirmed via camera trap footage. Animal appears to have an injured forepaw."
            )
        )
    ),

    // 3 — Dispatched (officer must resolve)
    IncidentReport(
        id           = "FG-2026-001236",
        type         = "cutting",
        title        = "Illegal Cutting",
        address      = "Bisle Ghat Road, Km 18",
        description  = "Two trucks loading timber after dusk. Chainsaw sounds heard.",
        status       = "dispatched",
        synced       = true,
        createdAt    = System.currentTimeMillis() - 10_800_000,
        latitude     = 12.7157,
        longitude    = 75.6843,
        accuracy     = 20,
        anonymous    = true,
        assignedTeam = "Ranger Unit Delta-3",
        eta          = "30 min",
        officerNotes = listOf(
            OfficerNote(
                timestamp = System.currentTimeMillis() - 9_000_000,
                message   = "Location verified on satellite. Vehicle number partially captured by reporter."
            ),
            OfficerNote(
                timestamp = System.currentTimeMillis() - 7_200_000,
                message   = "Delta-3 dispatched. Coordinating with Forest Range Officer Coorg."
            )
        )
    ),

    // 4 — Resolved (closed)
    IncidentReport(
        id           = "FG-2026-001237",
        type         = "landslide",
        title        = "Landslide",
        address      = "Hill Ghat Road, Km 7",
        description  = "Large boulders blocking road. No casualties reported.",
        status       = "resolved",
        synced       = true,
        createdAt    = System.currentTimeMillis() - 86_400_000,
        latitude     = 12.9876,
        longitude    = 75.4321,
        accuracy     = 22,
        anonymous    = false,
        assignedTeam = "NDRF Team Alpha",
        eta          = "Completed",
        officerNotes = listOf(
            OfficerNote(
                timestamp = System.currentTimeMillis() - 80_000_000,
                message   = "Road cleared. PWD notified for permanent repair."
            )
        )
    ),

    // 5 — Pending sync (offline report)
    IncidentReport(
        id          = "FG-2026-001233",
        type        = "fire",
        title       = "Forest Fire",
        address     = "Nagarahole Buffer Zone",
        description = "Small fire patch near stream. Wind picking up.",
        status      = "pending",
        synced      = false,
        createdAt   = System.currentTimeMillis() - 1_800_000,
        latitude    = 12.0442,
        longitude   = 76.1302,
        accuracy    = 30,
        anonymous   = false
    )
)
