package com.example.sahyadrisamrakshane.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sahyadrisamrakshane.model.IncidentReport
import com.example.sahyadrisamrakshane.model.ReportDraft
import com.example.sahyadrisamrakshane.ui.components.*
import com.example.sahyadrisamrakshane.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * StatusScreen — citizen's live view of their submitted report.
 *
 * Shows:
 *  • Status timeline stepper
 *  • Assigned ranger team + ETA (when dispatched/resolved)
 *  • Officer field notes (visible to citizen as "Department Updates")
 *  • Location map & coordinates
 *  • Contact forest dept button
 */
@Composable
fun StatusScreen(report: IncidentReport, padding: PaddingValues) {
    val context = LocalContext.current

    val stage = when (report.status) {
        "verified"   -> 1
        "dispatched" -> 2
        "resolved"   -> 3
        else         -> 0      // reported / pending
    }
    val steps = listOf(
        "Reported"         to "Received by forest department",
        "Verified"         to "Incident confirmed by officer",
        "Team Dispatched"  to "Forest rangers en route",
        "Resolved"         to "Response completed"
    )

    ScreenColumn(padding) {
        Text("Report Status", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("ID: ${report.id}", color = MediumGrey)
        Spacer(Modifier.height(8.dp))

        ReportCard(report, onOpen = {})

        // ── Status timeline ───────────────────────────────────────────────
        SectionTitle("Status Timeline")
        steps.forEachIndexed { index, item ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                val done    = index < stage
                val current = index == stage
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            color = when {
                                done    -> SuccessGreen
                                current -> EarthBrown
                                else    -> Color.White
                            },
                            shape = CircleShape
                        )
                        .border(3.dp, if (done || current) Color.Transparent else LightGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (done) "✓" else if (current) "•" else "",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text(item.first, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        if (index <= stage) item.second else "Waiting for update",
                        color = MediumGrey
                    )
                    // Show team info under "Team Dispatched" step
                    if (index == 2 && stage >= 2 && report.assignedTeam.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Team: ${report.assignedTeam}", color = ForestGreen, fontWeight = FontWeight.Bold)
                        if (report.eta.isNotBlank())
                            Text("ETA: ${report.eta}", color = MediumGrey, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // ── Department updates (officer notes visible to citizen) ─────────
        if (report.officerNotes.isNotEmpty()) {
            SectionTitle("Department Updates")
            report.officerNotes.forEach { note ->
                ForestCard {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Forest Officer",
                            color = MediumGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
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
        } else {
            SectionTitle("Latest Update")
            ForestCard {
                Text(
                    if (report.synced)
                        "Response desk is reviewing the incident details."
                    else
                        "Saved locally. It will sync automatically when connectivity returns."
                )
                Text("Check back soon for updates.", color = MediumGrey)
            }
        }

        // ── Incident location ─────────────────────────────────────────────
        SectionTitle("Incident Location")
        MapPreview()
        Spacer(Modifier.height(12.dp))
        CoordinateCard(
            ReportDraft(
                latitude  = report.latitude,
                longitude = report.longitude,
                accuracy  = report.accuracy
            )
        )
        Spacer(Modifier.height(12.dp))

        SecondaryButton(
            text    = "Contact Forest Dept (1926)",
            onClick = {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:1926")))
            }
        )
    }
}
