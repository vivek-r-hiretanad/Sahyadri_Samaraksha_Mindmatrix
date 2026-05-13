package com.example.sahyadrisamrakshane.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sahyadrisamrakshane.model.IncidentReport
import com.example.sahyadrisamrakshane.model.OfficerNote
import com.example.sahyadrisamrakshane.model.ReportStatus
import com.example.sahyadrisamrakshane.ui.components.*
import com.example.sahyadrisamrakshane.ui.theme.*
import com.example.sahyadrisamrakshane.util.format4
import com.example.sahyadrisamrakshane.util.timeAgo
import java.text.SimpleDateFormat
import java.util.*

/**
 * OfficerDetailScreen — the full officer action panel for a single incident.
 *
 * Officer workflow after a citizen submits a report:
 *
 * 1. REPORTED   → Officer reviews photo evidence + location → tap "Verify Incident"
 * 2. VERIFIED   → Officer fills team name + ETA → tap "Dispatch Ranger Team"
 * 3. DISPATCHED → Officer confirms team has handled it → tap "Mark as Resolved"
 * 4. RESOLVED   → Read-only. Closed.
 *
 * Additional actions: add field notes, call reporter, contact ranger control.
 *
 * KEY FIX: the screen now reads its working state from [report] which is
 * driven by the parent's mutableStateList, so every [onStatusUpdate] call
 * causes an immediate, live recomposition of the action panel.
 */
@Composable
fun OfficerDetailScreen(
    report: IncidentReport,
    padding: PaddingValues,
    onStatusUpdate: (IncidentReport) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var noteText     by remember { mutableStateOf("") }
    var teamName     by remember(report.id) { mutableStateOf(report.assignedTeam) }
    var etaText      by remember(report.id) { mutableStateOf(report.eta) }
    var showDispatch by remember(report.id) { mutableStateOf(false) }
    var showConfirmDialog by remember(report.id) { mutableStateOf<String?>(null) }

    // Derive current status live from the report that the parent keeps up-to-date
    val currentStatus = ReportStatus.entries
        .firstOrNull { it.name.lowercase() == report.status }
        ?: ReportStatus.Reported

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // ── Header ────────────────────────────────────────────────────────
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CodeTile(code = report.type.take(2).uppercase())
            Column(modifier = Modifier.weight(1f)) {
                Text(report.title, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text(report.id, color = MediumGrey, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
            }
            OfficerStatusChip(report.status)
        }

        // ── Status workflow stepper ────────────────────────────────────────
        SectionTitle("Incident Lifecycle")
        LifecycleStepper(currentStatus)

        // ── Primary action panel ───────────────────────────────────────────
        when (currentStatus) {

            ReportStatus.Pending -> {
                ForestCard {
                    Text("⏳ Awaiting Sync", fontWeight = FontWeight.Bold, color = EarthBrown, fontSize = 16.sp)
                    Text(
                        "This report is queued locally on the citizen's device and has not yet reached the server. No action is available until it syncs.",
                        color = MediumGrey, fontSize = 13.sp
                    )
                }
            }

            ReportStatus.Reported -> {
                PrimaryButton(
                    text    = "✓ Verify Incident",
                    onClick = { showConfirmDialog = "verified" }
                )
                Text(
                    "Tap to confirm you have reviewed the evidence and this is a real incident.",
                    color = MediumGrey, fontSize = 12.sp
                )
            }

            ReportStatus.Verified -> {
                PrimaryButton(
                    text    = "🚁 Dispatch Ranger Team",
                    onClick = { showDispatch = true }
                )
                Text(
                    "Assign a ranger team and set an estimated arrival time.",
                    color = MediumGrey, fontSize = 12.sp
                )
            }

            ReportStatus.Dispatched -> {
                PrimaryButton(
                    text    = "✓ Mark as Resolved",
                    onClick = { showConfirmDialog = "resolved" }
                )
                Text(
                    "Team has handled the incident. Mark it resolved to close the report.",
                    color = MediumGrey, fontSize = 12.sp
                )
            }

            ReportStatus.Resolved -> {
                ForestCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            Modifier.size(36.dp).background(SuccessGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Text("✓", color = Color.White, fontWeight = FontWeight.Bold) }
                        Column {
                            Text("Incident Resolved", fontWeight = FontWeight.Bold, color = SuccessGreen)
                            Text("No further action required.", color = MediumGrey, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // ── Dispatch input panel ───────────────────────────────────────────
        AnimatedVisibility(visible = showDispatch) {
            ForestCard {
                Text("Assign Ranger Team", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                ForestTextField(
                    label   = "Team Name / Unit ID",
                    value   = teamName,
                    onValue = { teamName = it }
                )
                Spacer(Modifier.height(8.dp))
                ForestTextField(
                    label   = "ETA (e.g. 25 min, 2 hours)",
                    value   = etaText,
                    onValue = { etaText = it }
                )
                Spacer(Modifier.height(12.dp))
                PrimaryButton(
                    text    = "Confirm Dispatch",
                    enabled = teamName.isNotBlank() && etaText.isNotBlank(),
                    onClick = {
                        showDispatch = false
                        onStatusUpdate(
                            report.copy(
                                status       = "dispatched",
                                assignedTeam = teamName,
                                eta          = etaText
                            )
                        )
                    }
                )
                Spacer(Modifier.height(8.dp))
                SecondaryButton("Cancel", onClick = { showDispatch = false })
            }
        }

        // ── Dispatched team info card ──────────────────────────────────────
        if (currentStatus == ReportStatus.Dispatched && report.assignedTeam.isNotBlank()) {
            ForestCard {
                Text("Dispatched Team", fontWeight = FontWeight.Bold, color = MediumGreen)
                Text(report.assignedTeam, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                if (report.eta.isNotBlank())
                    Text("ETA: ${report.eta}", color = MediumGrey)
            }
        }

        // ── Evidence & location ────────────────────────────────────────────
        SectionTitle("Evidence & Location")
        ForestCard {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Photo Evidence", color = MediumGrey, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (report.description.isNotBlank()) "Attached" else "No photo",
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Reported", color = MediumGrey, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(timeAgo(report.createdAt), fontWeight = FontWeight.Bold)
                }
            }
        }
        MapPreview()
        ForestCard {
            Text("Coordinates", color = MediumGrey, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(
                "${report.latitude.format4()} N, ${report.longitude.format4()} E",
                fontFamily = FontFamily.Monospace
            )
            Text("Accuracy: ±${report.accuracy}m", color = MediumGrey)
            if (report.address.isNotBlank())
                Text("Address: ${report.address}", fontWeight = FontWeight.Bold)
        }

        // ── Citizen description ────────────────────────────────────────────
        if (report.description.isNotBlank()) {
            SectionTitle("Citizen Description")
            ForestCard { Text(report.description) }
        }

        // ── Reporter info ──────────────────────────────────────────────────
        SectionTitle("Reporter Info")
        ForestCard {
            if (report.anonymous) {
                Text("Anonymous report", color = MediumGrey, fontWeight = FontWeight.Bold)
                Text("Reporter identity hidden by request.", color = MediumGrey, fontSize = 12.sp)
            } else {
                Text("Contact available", fontWeight = FontWeight.Bold)
                Text("Reporter contact shared with officers.", color = MediumGrey, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                SecondaryButton("Call Reporter", onClick = {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:")))
                })
            }
        }

        // ── Officer Field Notes ────────────────────────────────────────────
        SectionTitle("Field Notes (${report.officerNotes.size})")
        if (report.officerNotes.isEmpty()) {
            Text("No notes yet. Add your first observation below.", color = MediumGrey, fontSize = 13.sp)
        } else {
            report.officerNotes.forEach { note ->
                ForestCard {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Officer", color = MediumGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                                .format(Date(note.timestamp)),
                            color = MediumGrey,
                            fontSize = 12.sp
                        )
                    }
                    Text(note.message)
                }
            }
        }

        // Add note input
        Spacer(Modifier.height(4.dp))
        ForestTextField(
            label   = "Add a field observation…",
            value   = noteText,
            onValue = { noteText = it },
            minLines = 3
        )
        SecondaryButton(
            text    = "Save Note",
            onClick = {
                if (noteText.isNotBlank()) {
                    onStatusUpdate(
                        report.copy(
                            officerNotes = report.officerNotes +
                                    OfficerNote(message = noteText.trim())
                        )
                    )
                    noteText = ""
                }
            }
        )

        // ── Quick actions ──────────────────────────────────────────────────
        SectionTitle("Quick Actions")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryButton(
                "Call Control (1926)",
                modifier = Modifier.weight(1f),
                onClick  = {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:1926")))
                }
            )
            SecondaryButton(
                "Share Report",
                modifier = Modifier.weight(1f),
                onClick  = {
                    val text = "ForestGuard Report ${report.id}\n${report.title} at ${report.address}\nStatus: ${report.status}"
                    context.startActivity(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    })
                }
            )
        }

        Spacer(Modifier.height(24.dp))
    }

    // ── Confirmation dialog ────────────────────────────────────────────────
    showConfirmDialog?.let { targetStatus ->
        val label = if (targetStatus == "verified") "Verify" else "Resolve"
        AlertDialog(
            onDismissRequest = { showConfirmDialog = null },
            title = { Text("$label Incident?") },
            text = {
                Text(
                    if (targetStatus == "verified")
                        "Confirm you have reviewed the evidence and this is a genuine incident. The citizen reporter will be notified."
                    else
                        "Mark this incident as fully resolved. This closes the report and notifies the citizen."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onStatusUpdate(report.copy(status = targetStatus))
                        showConfirmDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MediumGreen)
                ) { Text("Yes, $label", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = null }) { Text("Cancel") }
            }
        )
    }
}

// ── Helper composables ───────────────────────────────────────────────────────

@Composable
private fun OfficerStatusChip(status: String) {
    val (label, color) = when (status) {
        "verified"   -> "Verified"      to SuccessGreen
        "dispatched" -> "Dispatched"    to MediumGreen
        "resolved"   -> "Resolved"      to SuccessGreen
        "pending"    -> "Pending Sync"  to EarthBrown
        else         -> "Reported"      to EarthBrown
    }
    Box(
        modifier = Modifier
            .background(color, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LifecycleStepper(current: ReportStatus) {
    val steps = listOf(
        ReportStatus.Reported,
        ReportStatus.Verified,
        ReportStatus.Dispatched,
        ReportStatus.Resolved
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, step ->
            val done   = step.ordinal < current.ordinal
            val active = step == current
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            when {
                                done   -> SuccessGreen
                                active -> MediumGreen
                                else   -> PaleGreen
                            },
                            CircleShape
                        )
                        .border(2.dp, if (active) ForestGreen else Color.Transparent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (done) "✓" else "${index + 1}",
                        color      = if (done || active) Color.White else MediumGrey,
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    step.label.replace(" ", "\n"),
                    fontSize   = 9.sp,
                    textAlign  = TextAlign.Center,
                    color      = if (active) ForestGreen else MediumGrey,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    lineHeight = 11.sp
                )
            }
            // connector line (not after last)
            if (index < steps.lastIndex) {
                Box(
                    Modifier
                        .weight(0.3f)
                        .height(2.dp)
                        .background(if (done) SuccessGreen else LightGreen)
                )
            }
        }
    }
}
