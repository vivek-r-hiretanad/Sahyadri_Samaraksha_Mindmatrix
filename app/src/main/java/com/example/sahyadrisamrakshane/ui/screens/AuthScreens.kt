package com.example.sahyadrisamrakshane.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sahyadrisamrakshane.model.UserRole
import com.example.sahyadrisamrakshane.ui.components.*
import com.example.sahyadrisamrakshane.ui.theme.*

/**
 * LoginScreen — citizen/officer role selector + credentials.
 *
 * Demo credentials:
 *   Citizen  → any email / any password
 *   Officer  → officer@forestguard.local / officer123  (or tick the Officer tile)
 */
@Composable
fun LoginScreen(onLogin: (name: String, role: UserRole) -> Unit) {
    var email    by remember { mutableStateOf("citizen@forestguard.local") }
    var password by remember { mutableStateOf("forest123") }
    var role     by remember { mutableStateOf(UserRole.Citizen) }

    ForestScaffold("Forest Guard") { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ForestMark()
            Text("ForestGuard", fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text("Protecting the Western Ghats", color = MediumGrey)
            Spacer(Modifier.height(28.dp))

            // ── Role selector ──────────────────────────────────────────────
            SectionTitle("I am a…")
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                RoleTile(
                    code    = "CT",
                    label   = "Citizen",
                    desc    = "Report incidents",
                    active  = role == UserRole.Citizen,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        role     = UserRole.Citizen
                        email    = "citizen@forestguard.local"
                        password = "forest123"
                    }
                )
                RoleTile(
                    code    = "OD",
                    label   = "Officer",
                    desc    = "Manage & respond",
                    active  = role == UserRole.Officer,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        role     = UserRole.Officer
                        email    = "officer@forestguard.local"
                        password = "officer123"
                    }
                )
            }

            Spacer(Modifier.height(20.dp))
            ForestTextField("Email address", email, { email = it }, keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(12.dp))
            ForestTextField(
                label    = "Password",
                value    = password,
                onValue  = { password = it },
                password = true
            )
            Spacer(Modifier.height(18.dp))
            PrimaryButton(
                text  = if (role == UserRole.Officer) "Sign In as Officer" else "Sign In",
                onClick = {
                    val name = email.substringBefore("@").ifBlank { "User" }
                        .replaceFirstChar { it.uppercase() }
                    onLogin(name, role)
                }
            )
            Spacer(Modifier.height(14.dp))
            DividerText("OR")
            Spacer(Modifier.height(14.dp))
            SecondaryButton(
                text    = "Sign in with Google",
                onClick = { onLogin("Forest Friend", UserRole.Citizen) }
            )
            TextButton(onClick = { onLogin("Forest Friend", UserRole.Citizen) }) {
                Text("Don't have an account? Sign Up", color = ForestGreen, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
            // Demo hint
            Text(
                "Demo: tap Officer tile, then Sign In",
                color = MediumGrey,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun RoleTile(
    code: String,
    label: String,
    desc: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg     = if (active) ForestGreen else Color.White
    val border = if (active) ForestGreen else LightGreen
    val text   = if (active) Color.White else DarkText
    val sub    = if (active) PaleGreen   else MediumGrey

    Column(
        modifier = modifier
            .border(2.dp, border, RoundedCornerShape(10.dp))
            .background(bg, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(code,  color = text, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text(label, color = text, fontWeight = FontWeight.Bold)
        Text(desc,  color = sub,  fontSize = 12.sp)
    }
}
