package com.example.sahyadrisamrakshane.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sahyadrisamrakshane.data.incidentType
import com.example.sahyadrisamrakshane.model.IncidentReport
import com.example.sahyadrisamrakshane.model.UserRole
import com.example.sahyadrisamrakshane.ui.components.*
import com.example.sahyadrisamrakshane.ui.theme.*

// ──────────────────────────────────────────────────────────────────────────────
// Citizen / Officer shared dashboard
// ──────────────────────────────────────────────────────────────────────────────

/**
 * Bug 4 Fix: Dashboard stats are now role-aware.
 * Officers see Pending / Active / Resolved.
 * Citizens see Active / Verified / Dispatched (their reporting context).
 */
@Composable
fun DashboardScreen(
    userName: String,
    userRole: UserRole,
    reports: List<IncidentReport>,
    padding: PaddingValues,
    onOpen: (String) -> Unit
) {
    ScreenColumn(padding) {
        Text("Welcome, $userName!", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            if (userRole == UserRole.Officer) "Forest Officer · Western Ghats"
            else "Western Ghats Region",
            color = MediumGrey
        )
        Spacer(Modifier.height(16.dp))

        // Role-sensitive stat boxes
        ForestCard {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (userRole == UserRole.Officer) {
                    val pending  = reports.count { it.status in listOf("reported", "pending") }
                    val active   = reports.count { it.status in listOf("verified", "dispatched") }
                    val resolved = reports.count { it.status == "resolved" }
                    StatBox("Pending",  pending,  Modifier.weight(1f))
                    StatBox("Active",   active,   Modifier.weight(1f))
                    StatBox("Resolved", resolved, Modifier.weight(1f))
                } else {
                    val active     = reports.count { it.status != "resolved" }
                    val verified   = reports.count { it.status == "verified" }
                    val dispatched = reports.count { it.status == "dispatched" }
                    StatBox("Active",     active,     Modifier.weight(1f))
                    StatBox("Verified",   verified,   Modifier.weight(1f))
                    StatBox("Dispatched", dispatched, Modifier.weight(1f))
                }
            }
        }

        SectionTitle("Recent Activity")
        reports.sortedByDescending { it.createdAt }.take(4).forEach {
            ReportCard(it, onOpen)
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// Citizen reports list
// ──────────────────────────────────────────────────────────────────────────────

@Composable
fun ReportsScreen(
    reports: List<IncidentReport>,
    padding: PaddingValues,
    onOpen: (String) -> Unit
) {
    ScreenColumn(padding) {
        Text("My Reports", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Track status updates and locally queued submissions.", color = MediumGrey)
        Spacer(Modifier.height(16.dp))
        if (reports.isEmpty()) {
            Text("No reports yet. Tap + to submit an incident.", color = MediumGrey)
        } else {
            reports.forEach { ReportCard(it, onOpen) }
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// Safety tips
// ──────────────────────────────────────────────────────────────────────────────

@Composable
fun TipsScreen(padding: PaddingValues) {
    val tips = listOf(
        Triple("FI", "Fire Safety",         "Move cross-wind, stay on clear paths, avoid smoke valleys, and report flame direction."),
        Triple("WL", "Wildlife Encounters", "Keep distance, do not feed animals, avoid flash, and leave a clear escape route."),
        Triple("LS", "Landslide Readiness", "Watch cracks, fresh mud, tilted trees, blocked drains, and stream changes."),
        Triple("CT", "Illegal Cutting",     "Note vehicle direction, number of people, and avoid direct confrontation.")
    )
    ScreenColumn(padding) {
        Text("Eco Safety Tips", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Quick field guidance for safer reporting.", color = MediumGrey)
        Spacer(Modifier.height(16.dp))
        tips.forEach { tip ->
            ForestCard {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CodeTile(tip.first)
                    Column {
                        Text(tip.second, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(tip.third, color = DarkText)
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// Officer dashboard
// ──────────────────────────────────────────────────────────────────────────────

/**
 * Bug 5 Fix: OfficerScreen now receives [userRole].
 * Citizens who navigate here see reports in read-only mode — the action
 * buttons are hidden and replaced with a "View" link only.
 */
@Composable
fun OfficerScreen(
    reports: List<IncidentReport>,
    padding: PaddingValues,
    userRole: UserRole,
    onOpen: (String) -> Unit,
    onOfficerAction: (String) -> Unit
) {
    val pending  = reports.count { it.status in listOf("reported", "pending") }
    val active   = reports.count { it.status in listOf("verified", "dispatched") }
    val resolved = reports.count { it.status == "resolved" }

    ScreenColumn(padding) {
        Text("Officer Dashboard", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            if (userRole == UserRole.Officer) "Incident map, evidence, and response controls."
            else "Read-only view. Log in as an officer to take actions.",
            color = MediumGrey
        )
        Spacer(Modifier.height(8.dp))

        // Role gate banner for citizens
        if (userRole != UserRole.Officer) {
            ForestCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .background(EarthBrown, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("🔒", fontSize = 18.sp)
                    }
                    Column {
                        Text("Officer Access Required", fontWeight = FontWeight.Bold, color = EarthBrown)
                        Text(
                            "Action buttons are only available to forest officers. You can view report status but cannot verify, dispatch, or resolve.",
                            color = MediumGrey,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Stats bar
        ForestCard {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatBox("Pending",  pending,  Modifier.weight(1f))
                StatBox("Active",   active,   Modifier.weight(1f))
                StatBox("Resolved", resolved, Modifier.weight(1f))
            }
        }

        // Map with active incident markers
        MapPreview(
            modifier = Modifier.height(300.dp),
            markers  = reports.filter { it.status != "resolved" }.map { incidentType(it.type).code }
        )

        SectionTitle("Action Queue (${reports.size})")

        // Priority sort: new/unactioned first
        val sorted = reports.sortedWith(
            compareBy {
                when (it.status) {
                    "reported"   -> 0
                    "pending"    -> 1
                    "verified"   -> 2
                    "dispatched" -> 3
                    else         -> 4
                }
            }
        )

        sorted.forEach { report ->
            OfficerReportCard(
                report    = report,
                isOfficer = userRole == UserRole.Officer,
                onView    = { onOpen(report.id) },
                onAction  = { onOfficerAction(report.id) }
            )
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// Officer report card
// ──────────────────────────────────────────────────────────────────────────────

/**
 * Bug 5 Fix: action buttons are gated by [isOfficer].
 * Citizens see only the View link; officers see the full action button.
 */
@Composable
fun OfficerReportCard(
    report: IncidentReport,
    isOfficer: Boolean,
    onView: () -> Unit,
    onAction: () -> Unit
) {
    val actionLabel = when (report.status) {
        "reported"   -> "⚡ Verify"
        "verified"   -> "⚡ Dispatch"
        "dispatched" -> "⚡ Resolve"
        else         -> null
    }
    val actionColor = when (report.status) {
        "reported"   -> EarthBrown
        "verified"   -> MediumGreen
        "dispatched" -> SuccessGreen
        else         -> Color.Transparent
    }

    ForestCard {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CodeTile(incidentType(report.type).code)
            Column(modifier = Modifier.weight(1f)) {
                Text(report.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("ID: ${report.id}", color = MediumGrey)
                StatusBadge(report)
                if (report.address.isNotBlank()) Text(report.address, color = MediumGrey)
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Always available: read-only status view
                    Text(
                        text       = "View",
                        color      = ForestGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 14.sp,
                        modifier   = Modifier.clickable(onClick = onView)
                    )

                    if (isOfficer) {
                        // Officer: show action button or resolved badge
                        if (actionLabel != null) {
                            Box(
                                modifier = Modifier
                                    .background(actionColor, RoundedCornerShape(6.dp))
                                    .clickable(onClick = onAction)
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    actionLabel,
                                    color      = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize   = 13.sp
                                )
                            }
                        } else if (report.status == "resolved") {
                            Text(
                                "✓ Resolved",
                                color      = SuccessGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize   = 13.sp
                            )
                        }
                    } else {
                        // Citizen: show a lock hint instead of action button
                        if (actionLabel != null) {
                            Text(
                                "🔒 Officer only",
                                color    = MediumGrey,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
