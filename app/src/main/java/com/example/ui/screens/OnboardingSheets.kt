package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalogs.ProfessionalRequirementsCatalog
import com.example.data.catalogs.ProfessionsCatalog
import com.example.ui.PickedFileInfo
import com.example.ui.ProLinkViewModel
import com.example.ui.components.FeedbackBanner
import com.example.ui.theme.ProLinkAmberSoft
import com.example.ui.theme.ProLinkAmberText
import com.example.ui.theme.ProLinkInputBorder
import com.example.ui.theme.ProLinkLightBluePill
import com.example.ui.theme.ProLinkMutedText
import com.example.ui.theme.ProLinkNavy
import com.example.ui.theme.ProLinkSoftBorder
import com.example.ui.theme.ProLinkSoftSurface
import com.example.ui.theme.ProLinkWhite
import java.util.Calendar

@Composable
fun ProfessionBrowserDialog(
    initialGroup: String,
    onDismiss: () -> Unit,
    onSelectService: (group: String, service: String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf(initialGroup) }
    var groupMenuExpanded by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 24.dp),
            shape = RoundedCornerShape(18.dp),
            color = ProLinkWhite
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ProLinkNavy)
                    }
                    Text("Select your profession", style = MaterialTheme.typography.titleLarge, color = ProLinkNavy)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = ProLinkNavy)
                    }
                }
                Text(
                    "Search and choose your service before registration.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ProLinkMutedText,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search profession or trade") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profession_browser_search")
                )
                Spacer(Modifier.height(8.dp))

                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .border(1.dp, ProLinkInputBorder, RoundedCornerShape(9.dp))
                            .clickable { groupMenuExpanded = true }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedGroup.ifBlank { "All professional categories" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ProLinkNavy
                        )
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Filter category", tint = ProLinkMutedText)
                    }
                    DropdownMenu(expanded = groupMenuExpanded, onDismissRequest = { groupMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("All professional categories") },
                            onClick = { selectedGroup = ""; groupMenuExpanded = false }
                        )
                        ProfessionsCatalog.PROFESSION_GROUPS.forEach { grp ->
                            DropdownMenuItem(
                                text = { Text(grp.name) },
                                onClick = { selectedGroup = grp.name; groupMenuExpanded = false }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                val filteredGroups = remember(search, selectedGroup) {
                    val q = search.trim().lowercase()
                    ProfessionsCatalog.PROFESSION_GROUPS
                        .filter { selectedGroup.isBlank() || it.name == selectedGroup }
                        .mapNotNull { grp ->
                            val matches = grp.services.filter { svc ->
                                q.isEmpty() || svc.lowercase().contains(q) || grp.name.lowercase().contains(q)
                            }
                            if (matches.isEmpty()) null else grp.copy(services = matches)
                        }
                }

                LazyColumn(modifier = Modifier.weight(1f)) {
                    filteredGroups.forEach { grp ->
                        item(key = "hdr_${grp.name}") {
                            Text(
                                text = grp.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = ProLinkNavy,
                                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                            )
                        }
                        items(grp.services, key = { "${grp.name}_$it" }) { service ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectService(grp.name, service) }
                                    .padding(vertical = 12.dp, horizontal = 4.dp)
                                    .testTag("select_service_$service"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(service, style = MaterialTheme.typography.bodyMedium, color = ProLinkNavy)
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = ProLinkMutedText, modifier = Modifier.size(18.dp))
                            }
                            HorizontalDivider(color = ProLinkSoftSurface)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "${ProfessionsCatalog.ALL_PROFESSIONS.size} listed professions and specialisations",
                    style = MaterialTheme.typography.bodySmall,
                    color = ProLinkMutedText
                )
            }
        }
    }
}

@Composable
fun OnboardingFlowDialog(
    viewModel: ProLinkViewModel,
    initialCategory: String,
    initialService: String,
    onDismiss: () -> Unit
) {
    val account by viewModel.currentAccount.collectAsStateWithLifecycle()
    val draft by viewModel.onboardingDraft.collectAsStateWithLifecycle()
    val regionSuggestions by viewModel.regionSuggestions.collectAsStateWithLifecycle()

    var step by remember { mutableIntStateOf(1) }
    var workingIdFile by remember { mutableStateOf<PickedFileInfo?>(null) }
    var portraitUri by remember { mutableStateOf<Uri?>(null) }
    val requirementFiles = remember { mutableStateMapOf<String, PickedFileInfo>() }
    val requirementRefs = remember { mutableStateMapOf<String, String>() }
    val requirementExpiries = remember { mutableStateMapOf<String, String>() }
    var errorMsg by remember { mutableStateOf("") }

    var activeReqIdForPicker by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialCategory, initialService) {
        if (initialCategory.isNotBlank() || initialService.isNotBlank()) {
            viewModel.updateOnboardingDraft { d ->
                d.copy(
                    category = initialCategory.ifBlank { d.category },
                    subcategory = initialService.ifBlank { d.subcategory }
                )
            }
        }
    }

    LaunchedEffect(account?.homeCountryIso3) {
        account?.homeCountryIso3?.takeIf { it.isNotBlank() }?.let {
            viewModel.loadRegionSuggestions(it)
        }
    }

    val workingIdLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { workingIdFile = viewModel.resolvePickedFile(it) }
    }
    val reqDocLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val reqId = activeReqIdForPicker
        if (uri != null && reqId != null) {
            viewModel.resolvePickedFile(uri)?.let { requirementFiles[reqId] = it }
        }
    }
    val portraitLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { portraitUri = it }
    }

    val requirements = remember(account?.homeCountryIso3, draft.category, draft.subcategory) {
        ProfessionalRequirementsCatalog.getRequirements(
            countryIso3 = account?.homeCountryIso3.orEmpty(),
            group = draft.category,
            profession = draft.subcategory
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            shape = RoundedCornerShape(18.dp),
            color = ProLinkWhite
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header & Progress
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (step > 1) step = 1 else onDismiss() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ProLinkNavy)
                        }
                        Text(
                            "PROFESSIONAL REGISTRATION · STEP $step OF 2",
                            style = MaterialTheme.typography.labelSmall,
                            color = ProLinkNavy
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = ProLinkNavy)
                        }
                    }
                    LinearProgressIndicator(
                        progress = { step / 2f },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = ProLinkNavy,
                        trackColor = ProLinkSoftSurface
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Build your professional profile", style = MaterialTheme.typography.headlineSmall, color = ProLinkNavy)
                    Text(
                        "Complete your details so customers can understand your services and experience.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkMutedText
                    )
                }

                // Form Scroll Area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (step == 1) {
                        SimpleDropdownField(
                            label = "Title *",
                            selected = draft.title,
                            options = listOf("Mr", "Mrs", "Ms", "Miss", "Master", "Dr", "Prof", "Rev", "Other"),
                            placeholder = "Select title",
                            onSelect = { v -> viewModel.updateOnboardingDraft { it.copy(title = v) } }
                        )
                        OutlinedTextField(
                            value = draft.fullName,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(fullName = v) } },
                            label = { Text("Full legal name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("onboard_full_name")
                        )
                        OutlinedTextField(
                            value = account?.email.orEmpty(),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Login email") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.phone,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(phone = v.filter(Char::isDigit).take(15)) } },
                            label = { Text("Phone number *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("onboard_phone")
                        )
                        OutlinedTextField(
                            value = draft.whatsapp,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(whatsapp = v.filter(Char::isDigit).take(15)) } },
                            label = { Text("WhatsApp number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        // Date of birth
                        Text("Date of birth * (must be 18+)", style = MaterialTheme.typography.labelMedium, color = ProLinkNavy)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = draft.dobDay,
                                onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(dobDay = v.filter(Char::isDigit).take(2)) } },
                                label = { Text("DD") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("onboard_dob_day")
                            )
                            OutlinedTextField(
                                value = draft.dobMonth,
                                onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(dobMonth = v.filter(Char::isDigit).take(2)) } },
                                label = { Text("MM") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("onboard_dob_month")
                            )
                            OutlinedTextField(
                                value = draft.dobYear,
                                onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(dobYear = v.filter(Char::isDigit).take(4)) } },
                                label = { Text("YYYY") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1.4f).testTag("onboard_dob_year")
                            )
                        }
                        OutlinedTextField(
                            value = account?.homeCountryName.orEmpty(),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Home country (locked)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (regionSuggestions.isNotEmpty()) {
                            SimpleDropdownField(
                                label = "State / province / region *",
                                selected = draft.region,
                                options = regionSuggestions,
                                placeholder = "Select state / region",
                                onSelect = { v -> viewModel.updateOnboardingDraft { it.copy(region = v) } }
                            )
                        } else {
                            OutlinedTextField(
                                value = draft.region,
                                onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(region = v) } },
                                label = { Text("State / province / region *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboard_region")
                            )
                        }
                        OutlinedTextField(
                            value = draft.district,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(district = v) } },
                            label = { Text("District / county / LGA") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.city,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(city = v) } },
                            label = { Text("City / town *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("onboard_city")
                        )
                        OutlinedTextField(
                            value = draft.localArea,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(localArea = v) } },
                            label = { Text("Local area / neighbourhood") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.postalCode,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(postalCode = v) } },
                            label = { Text("Postal / ZIP code") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.address,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(address = v) } },
                            label = { Text("Residential street address *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("onboard_address")
                        )
                        // Working ID upload box
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ProLinkSoftBorder),
                            color = ProLinkSoftSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Working ID / professional ID card *", style = MaterialTheme.typography.titleSmall, color = ProLinkNavy)
                                Text(
                                    "Upload a clear photo or scan of your current work ID, staff ID, or trade identification card. National identity numbers are not required.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ProLinkMutedText
                                )
                                OutlinedButton(
                                    onClick = { workingIdLauncher.launch(arrayOf("image/*", "application/pdf")) },
                                    modifier = Modifier.testTag("onboard_working_id_button")
                                ) {
                                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(workingIdFile?.displayName ?: "Choose Working ID (Image or PDF)")
                                }
                            }
                        }
                    } else {
                        // Step 2: Business & Qualification Docs
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ProLinkSoftBorder),
                            color = ProLinkSoftSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Professional portrait (recommended)", style = MaterialTheme.typography.titleSmall, color = ProLinkNavy)
                                Text(
                                    "Upload a clear photograph of your face for your public listing.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ProLinkMutedText
                                )
                                OutlinedButton(
                                    onClick = { portraitLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                                ) {
                                    Text(if (portraitUri != null) "Portrait selected" else "Choose portrait photo")
                                }
                            }
                        }
                        OutlinedTextField(
                            value = draft.businessName,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(businessName = v) } },
                            label = { Text("Professional / business name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("onboard_business_name")
                        )
                        SimpleDropdownField(
                            label = "Professional category *",
                            selected = draft.category,
                            options = ProfessionsCatalog.PROFESSION_GROUPS.map { it.name },
                            placeholder = "Select category",
                            onSelect = { cat -> viewModel.updateOnboardingDraft { it.copy(category = cat, subcategory = "") } }
                        )
                        val servicesInCat = ProfessionsCatalog.PROFESSION_GROUPS.find { it.name == draft.category }?.services.orEmpty()
                        SimpleDropdownField(
                            label = "Specialisation / subcategory *",
                            selected = draft.subcategory,
                            options = servicesInCat,
                            placeholder = "Select service",
                            onSelect = { svc -> viewModel.updateOnboardingDraft { it.copy(subcategory = svc) } }
                        )
                        SimpleDropdownField(
                            label = "Years of experience *",
                            selected = draft.experience,
                            options = listOf("Less than 1 year", "1–2 years", "3–5 years", "6–10 years", "More than 10 years"),
                            placeholder = "Select experience",
                            onSelect = { exp -> viewModel.updateOnboardingDraft { it.copy(experience = exp) } }
                        )
                        OutlinedTextField(
                            value = draft.skills,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(skills = v) } },
                            label = { Text("Skills and services offered *") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("onboard_skills")
                        )
                        OutlinedTextField(
                            value = draft.about,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(about = v) } },
                            label = { Text("About your professional work") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Country & profession document requirements
                        Text(
                            "Documents required for ${draft.subcategory.ifBlank { "your profession" }}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ProLinkNavy
                        )
                        Surface(color = ProLinkAmberSoft, shape = RoundedCornerShape(9.dp)) {
                            Text(
                                text = ProfessionalRequirementsCatalog.getCredentialGuidance(account?.homeCountryIso3.orEmpty()),
                                style = MaterialTheme.typography.bodySmall,
                                color = ProLinkAmberText,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        requirements.forEach { req ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ProLinkSoftBorder),
                                color = ProLinkWhite,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "${req.title} ${if (req.required) "*" else "(if applicable)"}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ProLinkNavy
                                    )
                                    Text(req.description, style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                                    if (!req.authority.isNullOrBlank()) {
                                        Text("Authority: ${req.authority}", style = MaterialTheme.typography.labelSmall, color = ProLinkNavy)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            activeReqIdForPicker = req.id
                                            reqDocLauncher.launch(arrayOf("image/*", "application/pdf"))
                                        }
                                    ) {
                                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(requirementFiles[req.id]?.displayName ?: "Upload document (Image/PDF)")
                                    }
                                    if (req.collectReference) {
                                        OutlinedTextField(
                                            value = requirementRefs[req.id].orEmpty(),
                                            onValueChange = { requirementRefs[req.id] = it },
                                            label = { Text("Licence / registration number (optional)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = requirementExpiries[req.id].orEmpty(),
                                            onValueChange = { requirementExpiries[req.id] = it },
                                            label = { Text("Expiry date (YYYY-MM-DD)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = draft.businessPhone,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(businessPhone = v.filter(Char::isDigit).take(15)) } },
                            label = { Text("Business phone") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.businessEmail,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(businessEmail = v) } },
                            label = { Text("Business email (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.website,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(website = v) } },
                            label = { Text("Website (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.businessAddress,
                            onValueChange = { v -> viewModel.updateOnboardingDraft { it.copy(businessAddress = v) } },
                            label = { Text("Business / operating address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (errorMsg.isNotBlank()) {
                        FeedbackBanner(message = errorMsg, isError = true)
                    }
                    Spacer(Modifier.height(8.dp))
                }

                // Bottom Bar Actions
                HorizontalDivider(color = ProLinkSoftSurface)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 1) {
                        OutlinedButton(
                            onClick = { step = 1; errorMsg = "" },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Back")
                        }
                    }
                    Button(
                        onClick = {
                            errorMsg = ""
                            if (step == 1) {
                                val day = draft.dobDay.toIntOrNull() ?: 0
                                val month = draft.dobMonth.toIntOrNull() ?: 0
                                val year = draft.dobYear.toIntOrNull() ?: 0
                                val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                                val dobOk = draft.dobDay.length == 2 && month in 1..12 && day in 1..31 && year in 1920..(currentYear - 18)
                                when {
                                    draft.title.isBlank() || draft.fullName.isBlank() || draft.phone.isBlank() ->
                                        errorMsg = "Enter your title, full legal name, and phone number."
                                    !dobOk ->
                                        errorMsg = "Enter a valid date of birth (you must be at least 18 years old)."
                                    draft.region.isBlank() || draft.city.isBlank() || draft.address.isBlank() ->
                                        errorMsg = "Enter your state/region, city, and residential street address."
                                    workingIdFile == null ->
                                        errorMsg = "Upload your working ID / professional ID card."
                                    else -> viewModel.submitOnboardingStep1(
                                        workingIdName = workingIdFile!!.displayName,
                                        onSuccess = { step = 2 },
                                        onError = { errorMsg = it }
                                    )
                                }
                            } else {
                                val missingReq = requirements.filter { it.required && requirementFiles[it.id] == null }
                                when {
                                    draft.businessName.isBlank() || draft.category.isBlank() || draft.subcategory.isBlank() || draft.experience.isBlank() || draft.skills.isBlank() ->
                                        errorMsg = "Complete your business name, category, specialisation, experience, and skills."
                                    missingReq.isNotEmpty() ->
                                        errorMsg = "Please upload: ${missingReq.joinToString(", ") { it.title }}"
                                    else -> viewModel.submitOnboardingStep2(
                                        portraitUri = portraitUri,
                                        docSummaries = requirementFiles.map { (id, info) -> "$id: ${info.displayName}" },
                                        onSuccess = onDismiss,
                                        onError = { errorMsg = it }
                                    )
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("onboarding_next_submit_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy)
                    ) {
                        Text(if (step == 1) "Submit legal details" else "Submit professional details")
                    }
                }
            }
        }
    }
}

@Composable
fun SimpleDropdownField(
    label: String,
    selected: String,
    options: List<String>,
    placeholder: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = ProLinkNavy)
        Spacer(Modifier.height(5.dp))
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, ProLinkInputBorder, RoundedCornerShape(10.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selected.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected.isNotBlank()) ProLinkNavy else ProLinkMutedText
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = ProLinkMutedText)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { opt ->
                    DropdownMenuItem(
                        text = { Text(opt) },
                        onClick = { onSelect(opt); expanded = false }
                    )
                }
            }
        }
    }
}
