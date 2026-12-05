package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalogs.LegalTexts
import com.example.ui.ProLinkViewModel
import com.example.ui.components.BrandMark
import com.example.ui.components.CountryPickerField
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.PasswordOutlinedField
import com.example.ui.theme.ProLinkInputBorder
import com.example.ui.theme.ProLinkMutedText
import com.example.ui.theme.ProLinkNavy
import com.example.ui.theme.ProLinkSoftSurface
import com.example.ui.theme.ProLinkWhite

@Composable
fun AuthEntryScreen(viewModel: ProLinkViewModel) {
    var mode by remember { mutableStateOf("Sign in") } // "Sign in", "Create account", "Forgot password"
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var countryCode by remember { mutableStateOf("") }
    var acceptedTerms by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var infoMsg by remember { mutableStateOf("") }
    var showGoogleChooser by remember { mutableStateOf(false) }
    var legalDialogTitle by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ProLinkSoftSurface)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                BrandMark()
                Spacer(Modifier.height(20.dp))
                Text(
                    text = when (mode) {
                        "Create account" -> "Create account to Bidx ProLink"
                        "Forgot password" -> "Reset your password"
                        else -> "Sign in to Bidx ProLink"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = ProLinkNavy
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (mode == "Forgot password") {
                        "Enter your registered email address to receive a reset confirmation."
                    } else {
                        "Sign in or create an account to continue."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ProLinkMutedText
                )
                Spacer(Modifier.height(18.dp))

                if (mode == "Create account") {
                    CountryPickerField(
                        selectedCode = countryCode,
                        onSelect = { countryCode = it.code; errorMsg = "" },
                        helperText = "Your country will be permanently attached to this account.",
                        testTag = "auth_country_picker"
                    )
                    Spacer(Modifier.height(14.dp))
                }

                if (mode != "Forgot password") {
                    OutlinedButton(
                        onClick = {
                            errorMsg = ""
                            if (mode == "Create account" && countryCode.isBlank()) {
                                errorMsg = "Select your home country before creating your account."
                            } else {
                                showGoogleChooser = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("google_signin_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ProLinkInputBorder)
                    ) {
                        Text("G", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF4285F4))
                        Spacer(Modifier.width(10.dp))
                        Text("Continue with Google", color = ProLinkNavy, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = ProLinkSoftSurface)
                        Text(
                            text = "  or continue with email  ",
                            style = MaterialTheme.typography.bodySmall,
                            color = ProLinkMutedText
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = ProLinkSoftSurface)
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMsg = "" },
                    label = { Text("Email address") },
                    placeholder = { Text("you@example.com") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ProLinkNavy,
                        unfocusedBorderColor = ProLinkInputBorder
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                )

                if (mode != "Forgot password") {
                    Spacer(Modifier.height(12.dp))
                    PasswordOutlinedField(
                        value = password,
                        onValueChange = { password = it; errorMsg = "" },
                        label = "Password",
                        placeholder = "At least 8 characters",
                        visible = showPassword,
                        onToggleVisibility = { showPassword = !showPassword },
                        testTag = "auth_password_input"
                    )
                }

                if (mode == "Create account") {
                    Spacer(Modifier.height(12.dp))
                    PasswordOutlinedField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; errorMsg = "" },
                        label = "Confirm password",
                        placeholder = "Enter your password again",
                        visible = showConfirmPassword,
                        onToggleVisibility = { showConfirmPassword = !showConfirmPassword },
                        testTag = "auth_confirm_password_input"
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = acceptedTerms,
                            onCheckedChange = { acceptedTerms = it },
                            colors = CheckboxDefaults.colors(checkedColor = ProLinkNavy),
                            modifier = Modifier.testTag("auth_terms_checkbox")
                        )
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            Text(
                                text = "I confirm I am at least 18 and agree to the Terms of Service and Privacy Policy.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ProLinkMutedText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Read Terms",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ProLinkNavy,
                                    modifier = Modifier.clickable { legalDialogTitle = "Terms of Service" }.padding(vertical = 4.dp)
                                )
                                Text(
                                    text = "Read Privacy Policy",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ProLinkNavy,
                                    modifier = Modifier.clickable { legalDialogTitle = "Privacy Policy" }.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (mode == "Sign in") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = {
                            mode = "Forgot password"
                            errorMsg = ""
                            infoMsg = ""
                        }) {
                            Text("Forgot password?", color = ProLinkNavy, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (errorMsg.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    FeedbackBanner(message = errorMsg, isError = true)
                }
                if (infoMsg.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    FeedbackBanner(message = infoMsg, isError = false)
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        errorMsg = ""
                        infoMsg = ""
                        val cleanEmail = email.trim()
                        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                            errorMsg = "Enter a valid email address."
                            return@Button
                        }
                        when (mode) {
                            "Sign in" -> {
                                if (password.length < 8) {
                                    errorMsg = "Use a password with at least 8 characters."
                                } else {
                                    viewModel.signIn(cleanEmail, password) { errorMsg = it }
                                }
                            }
                            "Create account" -> {
                                when {
                                    countryCode.isBlank() -> errorMsg = "Select your home country before creating your account."
                                    !acceptedTerms -> errorMsg = "Please accept the Terms and Conditions and Privacy Policy."
                                    password.length < 8 -> errorMsg = "Use a password with at least 8 characters."
                                    password != confirmPassword -> errorMsg = "The passwords do not match."
                                    else -> viewModel.signUp(cleanEmail, password, countryCode) { errorMsg = it }
                                }
                            }
                            "Forgot password" -> {
                                infoMsg = "If $cleanEmail is registered, password recovery instructions have been prepared."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_submit_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy)
                ) {
                    Text(
                        text = if (mode == "Forgot password") "Send reset link" else mode,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (mode == "Forgot password") {
                        TextButton(onClick = { mode = "Sign in"; errorMsg = ""; infoMsg = "" }) {
                            Text("Back to sign in", color = ProLinkNavy, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            text = if (mode == "Sign in") "New to ProLink?" else "Already have an account?",
                            style = MaterialTheme.typography.bodySmall,
                            color = ProLinkMutedText
                        )
                        TextButton(
                            onClick = {
                                mode = if (mode == "Sign in") "Create account" else "Sign in"
                                errorMsg = ""
                                infoMsg = ""
                                password = ""
                                confirmPassword = ""
                                acceptedTerms = false
                            },
                            modifier = Modifier.testTag("auth_mode_switch_button")
                        ) {
                            Text(
                                text = if (mode == "Sign in") "Create account" else "Sign in",
                                color = ProLinkNavy,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGoogleChooser) {
        var googleEmail by remember { mutableStateOf(email.ifBlank { "user@gmail.com" }) }
        var googleName by remember { mutableStateOf("ProLink Member") }
        AlertDialog(
            onDismissRequest = { showGoogleChooser = false },
            title = { Text("Continue with Google", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Choose or confirm the Google account to sign in with Bidx ProLink:",
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkMutedText
                    )
                    OutlinedTextField(
                        value = googleName,
                        onValueChange = { googleName = it },
                        label = { Text("Display name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = googleEmail,
                        onValueChange = { googleEmail = it },
                        label = { Text("Google email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("google_account_email_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = googleEmail.trim()
                        if (clean.contains("@")) {
                            showGoogleChooser = false
                            viewModel.signInWithGoogle(
                                email = clean,
                                displayName = googleName.trim().ifBlank { "ProLink Member" },
                                countryCode = countryCode.takeIf { it.isNotBlank() }
                            ) { errorMsg = it }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                    modifier = Modifier.testTag("google_confirm_button")
                ) {
                    Text("Sign in")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoogleChooser = false }) { Text("Cancel") }
            }
        )
    }

    legalDialogTitle?.let { title ->
        val sections = if (title == "Privacy Policy") LegalTexts.privacySections else LegalTexts.termsSections
        AlertDialog(
            onDismissRequest = { legalDialogTitle = null },
            title = { Text(title, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(
                    modifier = Modifier.height(360.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    sections.forEach { sec ->
                        Text(sec.heading, style = MaterialTheme.typography.titleSmall, color = ProLinkNavy)
                        Text(sec.body, style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { legalDialogTitle = null }) { Text("Close") }
            }
        )
    }
}

@Composable
fun CountryGateScreen(viewModel: ProLinkViewModel) {
    var selectedCode by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ProLinkSoftSurface)
            .safeDrawingPadding()
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                BrandMark()
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "Select your home country",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ProLinkNavy
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Choose your country to finish setting up your ProLink account. This choice will be locked to your account.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ProLinkMutedText
                )
                Spacer(Modifier.height(18.dp))
                CountryPickerField(
                    selectedCode = selectedCode,
                    onSelect = { selectedCode = it.code; errorMsg = "" },
                    testTag = "country_gate_picker"
                )
                if (errorMsg.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    FeedbackBanner(message = errorMsg, isError = true)
                }
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        viewModel.setHomeCountry(selectedCode) { errorMsg = it }
                    },
                    enabled = selectedCode.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("country_gate_save_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy)
                ) {
                    Text("Save my country and continue", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                TextButton(
                    onClick = { viewModel.signOut() },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Sign out", color = ProLinkMutedText)
                }
            }
        }
    }
}
