package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.catalogs.ProfessionsCatalog
import com.example.data.local.DirectoryProfessionalEntity
import com.example.data.local.UserAccountEntity
import com.example.ui.AppDestination
import com.example.ui.ProLinkViewModel
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.ProfessionalAvatar
import com.example.ui.components.StatusPill
import com.example.ui.theme.ProLinkActionBlue
import com.example.ui.theme.ProLinkAmberSoft
import com.example.ui.theme.ProLinkAmberText
import com.example.ui.theme.ProLinkDangerRed
import com.example.ui.theme.ProLinkLightBluePill
import com.example.ui.theme.ProLinkMutedText
import com.example.ui.theme.ProLinkNavy
import com.example.ui.theme.ProLinkSoftBorder
import com.example.ui.theme.ProLinkSoftSurface
import com.example.ui.theme.ProLinkSuccessGreen
import com.example.ui.theme.ProLinkWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PersonalProfileScreen(
    viewModel: ProLinkViewModel,
    account: UserAccountEntity,
    onOpenProfessionalProfile: () -> Unit,
    onStartOnboarding: () -> Unit,
    onNavigate: (AppDestination) -> Unit
) {
    var title by remember(account.userId, account.title) { mutableStateOf(account.title) }
    var fullName by remember(account.userId, account.fullName) { mutableStateOf(account.fullName) }
    var phone by remember(account.userId, account.phone) { mutableStateOf(account.phone) }
    var whatsapp by remember(account.userId, account.whatsapp) { mutableStateOf(account.whatsapp) }
    var region by remember(account.userId, account.region) { mutableStateOf(account.region) }
    var district by remember(account.userId, account.district) { mutableStateOf(account.district) }
    var city by remember(account.userId, account.city) { mutableStateOf(account.city) }
    var localArea by remember(account.userId, account.localArea) { mutableStateOf(account.localArea) }
    var postalCode by remember(account.userId, account.postalCode) { mutableStateOf(account.postalCode) }
    var address by remember(account.userId, account.address) { mutableStateOf(account.address) }

    val portraitPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.savePortrait(uri)
    }

    val isApproved = account.approvedAtMillis != null

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ProLinkSoftSurface),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("PERSONAL ACCOUNT", style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
                    Text("Personal Profile", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
                }
                if (isApproved) {
                    StatusPill(text = "Approved", tone = "approved", showCheckIcon = true)
                } else if (account.onboardingStatus == "submitted_for_review") {
                    StatusPill(text = "Pending Review", tone = "pending")
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ProLinkSoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        ProfessionalAvatar(
                            name = account.fullName.ifBlank { account.email },
                            portraitUri = account.portraitUri,
                            size = 64.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(account.fullName.ifBlank { "Your Portrait" }, style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                            Text(account.email, style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { portraitPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("upload_portrait_button")
                        ) {
                            Text(if (account.portraitUri.isBlank()) "Upload portrait" else "Change portrait")
                        }
                        if (account.portraitUri.isNotBlank()) {
                            OutlinedButton(
                                onClick = { viewModel.removePortrait() },
                                modifier = Modifier.height(44.dp).testTag("remove_portrait_button")
                            ) {
                                Text("Remove", color = ProLinkDangerRed)
                            }
                        }
                    }
                }
            }
        }

        if (isApproved) {
            item {
                Surface(color = ProLinkAmberSoft, shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = ProLinkAmberText)
                        Text(
                            "Approved personal & legal details are locked under the 30-day verification guard. Submitting edits sends a Profile Change Request for Admin review.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ProLinkAmberText
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ProLinkSoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Account & location", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                    Surface(color = ProLinkSoftSurface, shape = RoundedCornerShape(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Home Country (Locked)", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                            Text(account.homeCountryName.ifBlank { account.homeCountryCode }, style = MaterialTheme.typography.labelMedium, color = ProLinkNavy)
                        }
                    }
                    SimpleDropdownField(
                        label = "Title",
                        selected = title,
                        options = listOf("Mr.", "Mrs.", "Ms.", "Mx.", "Dr."),
                        placeholder = "Select title",
                        onSelect = { title = it }
                    )
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full legal name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter(Char::isDigit).take(15) },
                        label = { Text("Phone number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it.filter(Char::isDigit).take(15) },
                        label = { Text("WhatsApp number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("State / Region") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("District / LGA / County") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City / Town") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = localArea, onValueChange = { localArea = it }, label = { Text("Area / Neighbourhood") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = postalCode, onValueChange = { postalCode = it }, label = { Text("Postal / ZIP code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Street address") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = {
                            viewModel.saveProfile { cur ->
                                cur.copy(
                                    title = title,
                                    fullName = fullName.trim(),
                                    phone = phone,
                                    whatsapp = whatsapp,
                                    region = region.trim(),
                                    district = district.trim(),
                                    city = city.trim(),
                                    localArea = localArea.trim(),
                                    postalCode = postalCode.trim(),
                                    address = address.trim()
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_personal_profile_button")
                    ) {
                        Text(if (isApproved) "Request changes" else "Save personal profile")
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ProLinkSoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Professional workspace", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                    if (account.onboardingStatus.isBlank()) {
                        Text(
                            "Showcase your trade, upload qualification documents, and get listed in the ${account.homeCountryName} directory.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ProLinkMutedText
                        )
                        Button(
                            onClick = onStartOnboarding,
                            colors = ButtonDefaults.buttonColors(containerColor = ProLinkActionBlue),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_register_pro_button")
                        ) {
                            Text("Register as a professional")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onOpenProfessionalProfile,
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Text("Manage Professional Profile", color = ProLinkNavy)
                        }
                        OutlinedButton(
                            onClick = { onNavigate(AppDestination.Portfolio) },
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Text("My Work Portfolio", color = ProLinkNavy)
                        }
                    }
                    HorizontalDivider(color = ProLinkSoftSurface)
                    TextButton(
                        onClick = { viewModel.signOut() },
                        modifier = Modifier.fillMaxWidth().testTag("profile_sign_out_button")
                    ) {
                        Text("Sign out", color = ProLinkDangerRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfessionalProfileScreen(
    viewModel: ProLinkViewModel,
    account: UserAccountEntity,
    onStartOnboarding: () -> Unit,
    onNavigate: (AppDestination) -> Unit
) {
    val reviewRecords by viewModel.myReviewRecords.collectAsStateWithLifecycle()
    val changeRequests by viewModel.profileChangeRequests.collectAsStateWithLifecycle()

    var businessName by remember(account.userId, account.businessName) { mutableStateOf(account.businessName) }
    var category by remember(account.userId, account.category) { mutableStateOf(account.category) }
    var subcategory by remember(account.userId, account.subcategory) { mutableStateOf(account.subcategory) }
    var experience by remember(account.userId, account.experience) { mutableStateOf(account.experience) }
    var skills by remember(account.userId, account.skillsCsv) { mutableStateOf(account.skillsCsv) }
    var businessPhone by remember(account.userId, account.businessPhone) { mutableStateOf(account.businessPhone) }
    var businessEmail by remember(account.userId, account.businessEmail) { mutableStateOf(account.businessEmail) }
    var website by remember(account.userId, account.website) { mutableStateOf(account.website) }
    var businessAddress by remember(account.userId, account.businessAddress) { mutableStateOf(account.businessAddress) }
    var about by remember(account.userId, account.about) { mutableStateOf(account.about) }

    val selectedGroupObj = remember(category) {
        ProfessionsCatalog.PROFESSION_GROUPS.find { it.name == category }
    }
    val isApproved = account.approvedAtMillis != null

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ProLinkSoftSurface),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("PROFESSIONAL IDENTITY", style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
                    Text("Professional Profile", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
                }
                StatusPill(
                    text = when {
                        isApproved -> "Approved"
                        account.onboardingStatus == "submitted_for_review" -> "In Review"
                        account.onboardingStatus == "rejected" -> "Action Needed"
                        else -> "Not Listed"
                    },
                    tone = when {
                        isApproved -> "approved"
                        account.onboardingStatus == "rejected" -> "danger"
                        else -> "pending"
                    },
                    showCheckIcon = isApproved
                )
            }
        }

        if (account.onboardingStatus.isBlank()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ProLinkSoftBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Register as a ProLink professional", style = MaterialTheme.typography.titleLarge, color = ProLinkNavy)
                        Text(
                            "Complete the 2-step verification (Working ID + Trade qualification documents) to appear in ${account.homeCountryName} search results.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ProLinkMutedText
                        )
                        Button(
                            onClick = onStartOnboarding,
                            colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Start professional onboarding")
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ProLinkSoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Business & trade details", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                    OutlinedTextField(value = businessName, onValueChange = { businessName = it }, label = { Text("Business / trading name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SimpleDropdownField(
                        label = "Main profession category",
                        selected = category,
                        options = ProfessionsCatalog.PROFESSION_GROUPS.map { it.name },
                        placeholder = "Select category",
                        onSelect = {
                            category = it
                            subcategory = ""
                        }
                    )
                    SimpleDropdownField(
                        label = "Specialisation / service",
                        selected = subcategory,
                        options = selectedGroupObj?.services ?: emptyList(),
                        placeholder = "Select specialisation",
                        onSelect = { subcategory = it }
                    )
                    SimpleDropdownField(
                        label = "Years of experience",
                        selected = experience,
                        options = listOf("Less than 1 year", "1–2 years", "3–5 years", "6–10 years", "10+ years"),
                        placeholder = "Select experience",
                        onSelect = { experience = it }
                    )
                    OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("Skills & services (comma separated)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = about, onValueChange = { about = it }, label = { Text("About your services") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = businessPhone, onValueChange = { businessPhone = it.filter(Char::isDigit).take(15) }, label = { Text("Business phone") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = businessEmail, onValueChange = { businessEmail = it }, label = { Text("Business email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Website") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = businessAddress, onValueChange = { businessAddress = it }, label = { Text("Business address") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = {
                            viewModel.saveProfile { cur ->
                                cur.copy(
                                    businessName = businessName.trim(),
                                    category = category,
                                    subcategory = subcategory,
                                    experience = experience,
                                    skillsCsv = skills.trim(),
                                    about = about.trim(),
                                    businessPhone = businessPhone,
                                    businessEmail = businessEmail.trim(),
                                    website = website.trim(),
                                    businessAddress = businessAddress.trim()
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_pro_profile_button")
                    ) {
                        Text(if (isApproved) "Request changes" else "Save professional profile")
                    }
                }
            }
        }

        if (reviewRecords.isNotEmpty() || changeRequests.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ProLinkSoftBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Verification & change history", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                        reviewRecords.forEach { rec ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(rec.summary, style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText, modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(8.dp))
                                StatusPill(
                                    text = rec.status.replaceFirstChar { it.uppercase() },
                                    tone = when (rec.status) {
                                        "approved" -> "approved"
                                        "rejected" -> "danger"
                                        else -> "pending"
                                    }
                                )
                            }
                        }
                        changeRequests.forEach { cr ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cr.summary, style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText, modifier = Modifier.weight(1f))
                                StatusPill(text = cr.status.replaceFirstChar { it.uppercase() }, tone = "pending")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onNavigate(AppDestination.Portfolio) }, modifier = Modifier.weight(1f).height(46.dp)) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = ProLinkNavy, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Work Portfolio", color = ProLinkNavy)
                }
                OutlinedButton(onClick = { onNavigate(AppDestination.Plan) }, modifier = Modifier.weight(1f).height(46.dp)) {
                    Icon(Icons.Filled.CardMembership, contentDescription = null, tint = ProLinkNavy, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Membership", color = ProLinkNavy)
                }
            }
        }
    }
}

@Composable
fun PortfolioScreen(viewModel: ProLinkViewModel) {
    val portfolio by viewModel.myPortfolio.collectAsStateWithLifecycle()
    var caption by remember { mutableStateOf("") }
    var previewPhotoUri by remember { mutableStateOf<String?>(null) }

    val multiPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(15)) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addPortfolioPhotos(uris, caption)
            caption = ""
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ProLinkSoftSurface),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("WORK SHOWCASE", style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
                    Text("My Work Portfolio", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
                }
                StatusPill(text = "${portfolio.size} / 15 photos", tone = "neutral")
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ProLinkSoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it.take(140) },
                        label = { Text("Caption for uploaded photos (optional)") },
                        placeholder = { Text("e.g. Commercial solar inverter installation in Lekki") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            multiPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = portfolio.size < 15,
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("upload_portfolio_button")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (portfolio.size < 15) "Select & upload work photos" else "15 / 15 limit reached")
                    }
                }
            }
        }

        if (portfolio.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ProLinkSoftBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = ProLinkMutedText, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No portfolio photos yet", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                        Text("Upload up to 15 examples of completed work so customers can view your craft.", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    }
                }
            }
        } else {
            val rows = portfolio.chunked(2)
            items(rows) { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { photo ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ProLinkSoftBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column {
                                AsyncImage(
                                    model = Uri.parse(photo.imageUri),
                                    contentDescription = photo.caption.ifBlank { "Portfolio photo" },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clickable { previewPhotoUri = photo.imageUri },
                                    contentScale = ContentScale.Crop
                                )
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (photo.caption.isNotBlank()) {
                                        Text(photo.caption, style = MaterialTheme.typography.bodySmall, color = ProLinkNavy, maxLines = 2)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.removePortfolioPhoto(photo.id) },
                                        modifier = Modifier.fillMaxWidth().height(38.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = null, tint = ProLinkDangerRed, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Remove", color = ProLinkDangerRed, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }

    previewPhotoUri?.let { uriStr ->
        AlertDialog(
            onDismissRequest = { previewPhotoUri = null },
            text = {
                AsyncImage(
                    model = Uri.parse(uriStr),
                    contentDescription = "Portfolio preview",
                    modifier = Modifier.fillMaxWidth().height(320.dp).clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Fit
                )
            },
            confirmButton = { TextButton(onClick = { previewPhotoUri = null }) { Text("Close") } }
        )
    }
}

@Composable
fun MembershipScreen(
    account: UserAccountEntity,
    onShowToast: (String) -> Unit
) {
    val now = System.currentTimeMillis()
    val isActive = account.membershipExpiresAtMillis != null && account.membershipExpiresAtMillis > now
    val isExpired = account.membershipExpiresAtMillis != null && account.membershipExpiresAtMillis <= now
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    var showPaymentNotice by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ProLinkSoftSurface),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("MEMBERSHIP", style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
            Text("Professional Annual Membership", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ProLinkSoftBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Current status", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                        StatusPill(
                            text = when {
                                isActive -> "Active"
                                isExpired -> "Expired"
                                else -> "Not subscribed"
                            },
                            tone = when {
                                isActive -> "approved"
                                isExpired -> "danger"
                                else -> "pending"
                            },
                            showCheckIcon = isActive
                        )
                    }
                    Text(
                        text = when {
                            isActive -> "Your membership is active through ${dateFmt.format(Date(account.membershipExpiresAtMillis!!))}."
                            isExpired -> "Your annual membership expired on ${dateFmt.format(Date(account.membershipExpiresAtMillis!!))}."
                            else -> "Subscribe once a year to keep your approved professional profile featured across ${account.homeCountryName.ifBlank { "your country" }}."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkMutedText
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ProLinkNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("PROLINK ANNUAL PLAN", style = MaterialTheme.typography.labelSmall, color = ProLinkLightBluePill)
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("US$5.00", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = ProLinkWhite)
                        Text("/ year", style = MaterialTheme.typography.bodyMedium, color = ProLinkLightBluePill, modifier = Modifier.padding(bottom = 4.dp))
                    }
                    Text(
                        "• Single global annual price with no automatic recurring charges\n• Verified directory placement & work portfolio\n• Direct customer work requests & itemized invoices\n• Support priority access",
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkLightBluePill
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            // TODO: Wire Google Play Billing or Flutterwave checkout once merchant billing keys are configured.
                            showPaymentNotice = true
                            onShowToast("Payment provider checkout is not configured yet.")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkWhite, contentColor = ProLinkNavy),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("subscribe_membership_button")
                    ) {
                        Text("Subscribe for US$5.00", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (showPaymentNotice) {
            item {
                FeedbackBanner(
                    message = "Billing checkout placeholder: Configure your payment provider (Google Play Billing or Flutterwave) to enable live US$5.00 annual payments.",
                    isError = false
                )
            }
        }
    }
}

@Composable
fun SavedProfessionalsScreen(
    viewModel: ProLinkViewModel,
    onOpenProfessional: (DirectoryProfessionalEntity) -> Unit
) {
    val saved by viewModel.savedProfessionals.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ProLinkSoftSurface),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("MY ACTIVITIES", style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
            Text("Saved Professionals", style = MaterialTheme.typography.headlineMedium, color = ProLinkNavy)
        }
        if (saved.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ProLinkSoftBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(22.dp)) {
                        Text("No saved professionals yet", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                        Spacer(Modifier.height(4.dp))
                        Text("Tap the heart icon on any verified professional card to save them here for quick access.", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    }
                }
            }
        } else {
            items(saved, key = { it.id }) { pro ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ProLinkSoftBorder),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenProfessional(pro) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProfessionalAvatar(name = pro.professionalName, portraitUri = pro.portraitUri, size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pro.professionalName, style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                            Text("${pro.subcategory.ifBlank { pro.category }} • ${pro.city}", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                        }
                        TextButton(onClick = { viewModel.toggleSaved(pro) }) {
                            Text("Remove", color = ProLinkDangerRed)
                        }
                    }
                }
            }
        }
    }
}
