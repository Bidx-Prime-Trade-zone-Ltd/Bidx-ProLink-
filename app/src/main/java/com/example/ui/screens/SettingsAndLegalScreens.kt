package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalogs.LegalSection
import com.example.data.catalogs.LegalTexts
import com.example.data.local.UserAccountEntity
import com.example.ui.AppDestination
import com.example.ui.ProLinkViewModel
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.PasswordOutlinedField
import com.example.ui.components.StatusPill
import com.example.ui.theme.ProLinkActionBlue
import com.example.ui.theme.ProLinkDangerBg
import com.example.ui.theme.ProLinkDangerRed
import com.example.ui.theme.ProLinkMutedText
import com.example.ui.theme.ProLinkNavy
import com.example.ui.theme.ProLinkSoftBorder
import com.example.ui.theme.ProLinkSoftSurface
import com.example.ui.theme.ProLinkSuccessGreen
import com.example.ui.theme.ProLinkWhite

@Composable
fun AccountSecurityScreen(
    mode: AppDestination,
    account: UserAccountEntity,
    viewModel: ProLinkViewModel,
    onOpenSupport: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ProLinkSoftSurface),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (mode) {
            AppDestination.PasswordSecurity -> {
                item {
                    Text("ACCOUNT & SECURITY", style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
                    Text("Password & Security", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
                }
                item {
                    var currentPw by remember { mutableStateOf("") }
                    var newPw by remember { mutableStateOf("") }
                    var confirmPw by remember { mutableStateOf("") }
                    var showCurrent by remember { mutableStateOf(false) }
                    var showNew by remember { mutableStateOf(false) }
                    var statusMsg by remember { mutableStateOf("") }
                    var statusIsError by remember { mutableStateOf(false) }

                    val needsCreatePassword = account.authProvider == "google" && account.passwordHash.isBlank()

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ProLinkSoftBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                if (needsCreatePassword) "Create a password for Google Sign-In" else "Change your password",
                                style = MaterialTheme.typography.titleMedium,
                                color = ProLinkNavy
                            )
                            Text("Account: ${account.email}", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)

                            if (!needsCreatePassword) {
                                PasswordOutlinedField(
                                    value = currentPw,
                                    onValueChange = { currentPw = it },
                                    label = "Current password",
                                    placeholder = "Enter current password",
                                    visible = showCurrent,
                                    onToggleVisibility = { showCurrent = !showCurrent },
                                    testTag = "sec_current_password"
                                )
                            }
                            PasswordOutlinedField(
                                value = newPw,
                                onValueChange = { newPw = it },
                                label = "New password",
                                placeholder = "At least 6 characters",
                                visible = showNew,
                                onToggleVisibility = { showNew = !showNew },
                                testTag = "sec_new_password"
                            )
                            PasswordOutlinedField(
                                value = confirmPw,
                                onValueChange = { confirmPw = it },
                                label = "Confirm new password",
                                placeholder = "Repeat new password",
                                visible = showNew,
                                onToggleVisibility = { showNew = !showNew },
                                testTag = "sec_confirm_password"
                            )

                            if (statusMsg.isNotBlank()) {
                                FeedbackBanner(message = statusMsg, isError = statusIsError)
                            }

                            Button(
                                onClick = {
                                    statusMsg = ""
                                    if (newPw.length < 6) {
                                        statusIsError = true
                                        statusMsg = "Use at least 6 characters for your new password."
                                    } else if (newPw != confirmPw) {
                                        statusIsError = true
                                        statusMsg = "New password and confirmation do not match."
                                    } else if (needsCreatePassword) {
                                        viewModel.createPasswordForGoogleAccount(newPw) { res ->
                                            res.onSuccess {
                                                statusIsError = false
                                                statusMsg = "Password created! You can now sign in with email & password as well as Google."
                                                newPw = ""; confirmPw = ""
                                            }.onFailure {
                                                statusIsError = true
                                                statusMsg = it.message ?: "Failed."
                                            }
                                        }
                                    } else {
                                        viewModel.changePassword(currentPw, newPw) { res ->
                                            res.onSuccess { msg ->
                                                statusIsError = false
                                                statusMsg = msg
                                                currentPw = ""; newPw = ""; confirmPw = ""
                                            }.onFailure {
                                                statusIsError = true
                                                statusMsg = it.message ?: "Failed."
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sec_save_password_button")
                            ) {
                                Text(if (needsCreatePassword) "Create password" else "Update password")
                            }
                        }
                    }
                }
            }

            AppDestination.PrivacySettings -> {
                item {
                    Text("ACCOUNT & SECURITY", style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
                    Text("Privacy Settings", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ProLinkSoftBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = ProLinkNavy)
                                Text("Verification & document privacy", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                            }
                            Text(
                                "Submitted working IDs and qualification documents are strictly restricted to manual Admin verification and are never displayed on your public directory profile.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ProLinkMutedText
                            )
                            Text(
                                "Registered Home Country: ${account.homeCountryName.ifBlank { account.homeCountryCode }} (permanently locked to protect local directory accuracy).",
                                style = MaterialTheme.typography.bodySmall,
                                color = ProLinkNavy
                            )
                            OutlinedButton(onClick = onOpenSupport, modifier = Modifier.fillMaxWidth().height(46.dp)) {
                                Text("Request data export or country transfer review", color = ProLinkNavy)
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    Text("ACCOUNT & SECURITY", style = MaterialTheme.typography.labelSmall, color = ProLinkDangerRed)
                    Text("Delete My Account", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
                }
                item {
                    var confirmEmail by remember { mutableStateOf("") }
                    var ackChecked by remember { mutableStateOf(false) }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ProLinkDangerRed.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(color = ProLinkDangerBg, shape = RoundedCornerShape(10.dp)) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = ProLinkDangerRed)
                                    Text(
                                        "Deleting your account removes your personal profile, professional listing, portfolio photos, and active work requests on this device.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ProLinkDangerRed
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = confirmEmail,
                                onValueChange = { confirmEmail = it },
                                label = { Text("Type your account email (${account.email}) to confirm") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("delete_confirm_email_input")
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = ackChecked, onCheckedChange = { ackChecked = it })
                                Text(
                                    "I understand that this action permanently deletes my Bidx ProLink account.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ProLinkNavy
                                )
                            }
                            Button(
                                onClick = { viewModel.deleteMyAccount() },
                                enabled = ackChecked && confirmEmail.trim().equals(account.email, ignoreCase = true),
                                colors = ButtonDefaults.buttonColors(containerColor = ProLinkDangerRed),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("delete_account_confirm_button")
                            ) {
                                Text("Delete My Account")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoPagesScreen(
    destination: AppDestination,
    onStartOnboarding: () -> Unit,
    onOpenSupport: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ProLinkSoftSurface),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (destination) {
            AppDestination.HowItWorks -> {
                item {
                    Text("HOW BIDX PROLINK WORKS", style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
                    Text("Simple, direct connections with verified professionals", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
                }
                items(LegalTexts.howItWorksSteps) { (num, title, desc) ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ProLinkSoftBorder)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Surface(color = ProLinkNavy, shape = RoundedCornerShape(8.dp)) {
                                Text(num, style = MaterialTheme.typography.labelLarge, color = ProLinkWhite, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                            Column {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                                Spacer(Modifier.height(4.dp))
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                            }
                        }
                    }
                }
                item {
                    Button(
                        onClick = onStartOnboarding,
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Register as a professional")
                    }
                }
            }

            AppDestination.Help -> {
                item {
                    Text("HELP CENTRE", style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
                    Text("Frequently Asked Questions", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
                }
                val faqs = listOf(
                    "How do I register as a professional?" to "Open Register as a professional, select your exact trade from the directory, submit Step 1 (Personal details & Working ID) and Step 2 (Business & competency documents).",
                    "Why is my home country locked?" to "Each account belongs to one home country so directory searches stay genuinely local. Contact ProLink Admin via Support chat for special transfer reviews.",
                    "How do direct work requests and invoices work?" to "Customers tap Request a service on any verified profile. Both sides can exchange messages, attach files, and issue or accept itemized invoices.",
                    "What does the Annual Membership include?" to "The ProLink Annual Membership is a flat US$5.00/year with zero automatic renewals."
                )
                items(faqs) { (q, a) -> LegalSectionCard(LegalSection(q, a)) }
                item {
                    Button(
                        onClick = onOpenSupport,
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Open Live Support Chat")
                    }
                }
            }

            AppDestination.Contact -> {
                item {
                    Text("CONTACT & SUPPORT", style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
                    Text("Reach BIDX PRIME TRADE ZONE LTD", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ProLinkSoftBorder)
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Official support channels", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                            Text("Customer & verification support: Support@bidxpro.online", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                            Text("General enquiries: Info@bidxpro.online", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:Support@bidxpro.online")))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Icon(Icons.Filled.Email, contentDescription = null, tint = ProLinkNavy, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Email Support@bidxpro.online", color = ProLinkNavy)
                            }
                            Button(
                                onClick = onOpenSupport,
                                colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Chat with ProLink Support")
                            }
                        }
                    }
                }
            }

            AppDestination.Terms -> {
                item { Text("Terms and Conditions", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy) }
                items(LegalTexts.termsSections) { LegalSectionCard(it) }
            }

            AppDestination.PlatformPolicy -> {
                item { Text("ProLink Platform Policy", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy) }
                items(LegalTexts.platformPolicySections) { LegalSectionCard(it) }
            }

            else -> {
                item { Text("Privacy Policy", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy) }
                items(LegalTexts.privacySections) { LegalSectionCard(it) }
            }
        }
    }
}

@Composable
private fun LegalSectionCard(section: LegalSection) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ProLinkSoftBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(section.heading, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ProLinkNavy)
            Text(section.body, style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
        }
    }
}

@Composable
fun AdminReviewScreen(viewModel: ProLinkViewModel) {
    val pending by viewModel.pendingAdminReviews.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ProLinkSoftSurface),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ProLinkNavy)
                Text("ProLink Admin Review Queue", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
            }
            Text(
                "Manually review submitted working IDs and qualification records before publishing professionals to the directory.",
                style = MaterialTheme.typography.bodySmall,
                color = ProLinkMutedText
            )
        }
        if (pending.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ProLinkSoftBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(22.dp)) {
                        Text("Queue is clear", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                        Text("No pending professional onboarding submissions require review right now.", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    }
                }
            }
        } else {
            items(pending, key = { it.id }) { rec ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ProLinkSoftBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(rec.section.replace('_', ' ').uppercase(), style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
                            StatusPill(text = "Pending", tone = "pending")
                        }
                        Text(rec.summary, style = MaterialTheme.typography.bodyMedium, color = ProLinkNavy)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { viewModel.approveReviewForUser(rec.userId) },
                                colors = ButtonDefaults.buttonColors(containerColor = ProLinkSuccessGreen),
                                modifier = Modifier.weight(1f).height(44.dp).testTag("admin_approve_${rec.id}")
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve")
                            }
                            OutlinedButton(
                                onClick = { viewModel.rejectReviewForUser(rec.userId) },
                                modifier = Modifier.weight(1f).height(44.dp).testTag("admin_reject_${rec.id}")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, tint = ProLinkDangerRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reject", color = ProLinkDangerRed)
                            }
                        }
                    }
                }
            }
        }
    }
}
