package com.example.sahyadrisamrakshane.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.sahyadrisamrakshane.data.incidentType
import com.example.sahyadrisamrakshane.data.FirestoreRepository
import com.example.sahyadrisamrakshane.model.IncidentReport
import com.example.sahyadrisamrakshane.model.ReportDraft
import com.example.sahyadrisamrakshane.model.Screen
import com.example.sahyadrisamrakshane.model.UserRole
import com.example.sahyadrisamrakshane.ui.components.ForestFab
import com.example.sahyadrisamrakshane.ui.components.ForestScaffold
import com.example.sahyadrisamrakshane.ui.components.MainScaffold
import com.example.sahyadrisamrakshane.ui.components.ReportStepScaffold
import com.example.sahyadrisamrakshane.ui.screens.*
import com.example.sahyadrisamrakshane.ui.theme.*
import kotlin.random.Random

@Composable
fun ForestGuardApp() {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary       = ForestGreen,
            secondary     = MediumGreen,
            background    = Cream,
            surface       = Cream,
            onPrimary     = Color.White,
            onSecondary   = Color.White,
            onBackground  = DarkText,
            onSurface     = DarkText
        )
    ) {
        var screen           by remember { mutableStateOf(Screen.Login) }
        var activeTab        by remember { mutableStateOf(Screen.Dashboard) }
        var userName         by remember { mutableStateOf("Citizen") }
        var userRole         by remember { mutableStateOf(UserRole.Citizen) }
        var draft            by remember { mutableStateOf(ReportDraft()) }
        var selectedReportId by remember { mutableStateOf("FG-2026-001234") }
        /** Remember which tab opened Status/OfficerDetail so back works correctly. */
        var returnTab        by remember { mutableStateOf(Screen.Dashboard) }
        
        val repository = remember { FirestoreRepository() }
        val reports by repository.getReports().collectAsState(initial = emptyList())

        // ── Helpers ────────────────────────────────────────────────────────
        fun updateReport(updated: IncidentReport) {
            repository.updateReport(updated)
        }

        /** Opens the citizen-facing read-only status view. */
        fun openReport(reportId: String) {
            selectedReportId = reportId
            returnTab        = activeTab
            screen           = Screen.Status
        }

        /** Opens the officer action panel (only reachable when role == Officer). */
        fun openOfficerAction(reportId: String) {
            selectedReportId = reportId
            returnTab        = Screen.Officer
            screen           = Screen.OfficerDetail
        }

        Surface(modifier = Modifier.fillMaxSize(), color = Cream) {
            when (screen) {

                // ── Login ──────────────────────────────────────────────────
                Screen.Login -> LoginScreen(
                    onLogin = { name, role ->
                        userName  = name
                        userRole  = role
                        activeTab = if (role == UserRole.Officer) Screen.Officer else Screen.Dashboard
                        screen    = if (role == UserRole.Officer) Screen.Officer else Screen.Dashboard
                    }
                )

                // ── Main tabs ──────────────────────────────────────────────
                Screen.Dashboard -> {
                    activeTab = Screen.Dashboard
                    MainScaffold(
                        title    = "Forest Guard",
                        selected = Screen.Dashboard,
                        userRole = userRole,
                        onTab    = { screen = it; activeTab = it },
                        fab = {
                            // Only citizens can report new incidents
                            if (userRole == UserRole.Citizen) {
                                ForestFab {
                                    draft  = ReportDraft()
                                    screen = Screen.Type
                                }
                            }
                        }
                    ) { padding ->
                        DashboardScreen(userName, userRole, reports, padding, ::openReport)
                    }
                }

                Screen.Reports -> {
                    activeTab = Screen.Reports
                    MainScaffold(
                        title    = "My Reports",
                        selected = Screen.Reports,
                        userRole = userRole,
                        onTab    = { screen = it; activeTab = it }
                    ) { padding ->
                        ReportsScreen(reports, padding, ::openReport)
                    }
                }

                Screen.Tips -> {
                    activeTab = Screen.Tips
                    MainScaffold(
                        title    = "Safety Tips",
                        selected = Screen.Tips,
                        userRole = userRole,
                        onTab    = { screen = it; activeTab = it }
                    ) { padding ->
                        TipsScreen(padding)
                    }
                }

                Screen.Officer -> {
                    activeTab = Screen.Officer
                    MainScaffold(
                        title    = "Forest Officer",
                        selected = Screen.Officer,
                        userRole = userRole,
                        onTab    = { screen = it; activeTab = it }
                    ) { padding ->
                        OfficerScreen(
                            reports         = reports,
                            padding         = padding,
                            userRole        = userRole,          // Bug 5 Fix: pass role
                            onOpen          = ::openReport,
                            onOfficerAction = ::openOfficerAction
                        )
                    }
                }

                // ── Report creation flow (citizen only) ────────────────────
                Screen.Type -> ReportStepScaffold("Report Incident", 1, {
                    screen    = Screen.Dashboard
                    activeTab = Screen.Dashboard
                }) {
                    TypeScreen(draft, onDraft = { draft = it }, onNext = { screen = Screen.Photo })
                }

                Screen.Photo -> ReportStepScaffold("Take Photo", 2, { screen = Screen.Type }) {
                    PhotoScreen {
                        draft  = draft.copy(photoTaken = true)
                        screen = Screen.ConfirmPhoto
                    }
                }

                Screen.ConfirmPhoto -> ReportStepScaffold("Confirm Photo", 3, { screen = Screen.Photo }) {
                    ConfirmPhotoScreen(
                        draft    = draft,
                        onNext   = { screen = Screen.Location },
                        onRetake = { screen = Screen.Photo }
                    )
                }

                Screen.Location -> ReportStepScaffold("Location", 4, { screen = Screen.ConfirmPhoto }) {
                    LocationScreen(
                        draft   = draft,
                        onDraft = { draft = it },
                        onNext  = { screen = Screen.Details }
                    )
                }

                Screen.Details -> ReportStepScaffold("Details", 5, { screen = Screen.Location }) {
                    DetailsScreen(draft, onDraft = { draft = it }, onReview = { screen = Screen.Review })
                }

                Screen.Review -> ForestScaffold("Review Report", onBack = { screen = Screen.Details }) { padding ->
                    ReviewScreen(
                        draft          = draft,
                        padding        = padding,
                        onEditType     = { screen = Screen.Type },
                        onEditPhoto    = { screen = Screen.Photo },
                        onEditLocation = { screen = Screen.Location },
                        onEditDetails  = { screen = Screen.Details },
                        onSubmit = {
                            val meta = incidentType(draft.type)
                            val id   = "FG-2026-${Random.nextInt(100000, 999999)}"
                            val newReport = IncidentReport(
                                id          = id,
                                type        = draft.type,
                                title       = meta.title,
                                address     = draft.address,
                                description = draft.description,
                                status      = "reported",
                                synced      = true,
                                createdAt   = System.currentTimeMillis(),
                                latitude    = draft.latitude,
                                longitude   = draft.longitude,
                                accuracy    = draft.accuracy,
                                anonymous   = draft.anonymous
                            )
                            repository.addReport(newReport)
                            
                            selectedReportId = id
                            draft            = ReportDraft()
                            screen           = Screen.Confirmation
                        }
                    )
                }

                Screen.Confirmation -> ConfirmationScreen(
                    reportId = selectedReportId,
                    onTrack  = {
                        returnTab = Screen.Reports
                        screen    = Screen.Status
                    },
                    onHome = {
                        activeTab = Screen.Dashboard
                        screen    = Screen.Dashboard
                    }
                )

                // ── Citizen status view ────────────────────────────────────
                Screen.Status -> ForestScaffold("Report Status", onBack = { screen = returnTab }) { padding ->
                    val report = reports.firstOrNull { it.id == selectedReportId } ?: reports.firstOrNull()
                    if (report != null) {
                        StatusScreen(
                            report  = report,
                            padding = padding
                        )
                    } else {
                        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                            Text("Loading report...")
                        }
                    }
                }

                // ── Officer action panel (Officers only) ──────────────────
                Screen.OfficerDetail -> {
                    val report = reports.firstOrNull { it.id == selectedReportId } ?: reports.firstOrNull()
                    if (report != null) {
                        if (userRole == UserRole.Officer) {
                            // Full officer action panel
                            ForestScaffold(
                                title  = "Officer Action Panel",
                                onBack = { screen = Screen.Officer }
                            ) { padding ->
                                OfficerDetailScreen(
                                    report         = report,
                                    padding        = padding,
                                    onStatusUpdate = { updated -> updateReport(updated) },
                                    onBack         = { screen = Screen.Officer }
                                )
                            }
                        } else {
                            // Bug 5 Fix: citizen cannot reach officer controls —
                            // redirect to read-only status view.
                            ForestScaffold(
                                title  = "Report Status",
                                onBack = { screen = returnTab }
                            ) { padding ->
                                StatusScreen(report = report, padding = padding)
                            }
                        }
                    } else {
                        ForestScaffold(title = "Loading...", onBack = { screen = Screen.Officer }) { padding ->
                            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                Text("Loading report...")
                            }
                        }
                    }
                }
            }
        }
    }
}
