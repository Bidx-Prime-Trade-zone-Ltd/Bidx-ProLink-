package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.catalogs.ProfessionsCatalog
import com.example.data.local.DirectoryProfessionalEntity
import com.example.data.local.PortfolioPhotoEntity
import com.example.ui.ProLinkViewModel
import com.example.ui.components.ProfessionalAvatar
import com.example.ui.components.StatusPill
import com.example.ui.theme.ProLinkAmber
import com.example.ui.theme.ProLinkDeepSlate
import com.example.ui.theme.ProLinkLightBluePill
import com.example.ui.theme.ProLinkMutedText
import com.example.ui.theme.ProLinkNavy
import com.example.ui.theme.ProLinkSoftBorder
import com.example.ui.theme.ProLinkSoftSurface
import com.example.ui.theme.ProLinkSuccessGreen
import com.example.ui.theme.ProLinkWhite

@Composable
fun ExploreHomeScreen(
    viewModel: ProLinkViewModel,
    onOpenProfessionBrowser: (String) -> Unit,
    onOpenProfessional: (DirectoryProfessionalEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val locationQuery by viewModel.locationQuery.collectAsStateWithLifecycle()
    val locationBusy by viewModel.locationBusy.collectAsStateWithLifecycle()
    val locationStatus by viewModel.locationStatus.collectAsStateWithLifecycle()
    val professionals by viewModel.filteredDirectory.collectAsStateWithLifecycle()
    val account by viewModel.currentAccount.collectAsStateWithLifecycle()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.detectDeviceLocation()
        } else {
            viewModel.showToast("Location permission denied. Enter your city manually.")
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(ProLinkWhite),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Dark Navy Search Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ProLinkNavy)
                    .padding(horizontal = 18.dp, vertical = 22.dp)
            ) {
                Text(
                    text = "What service do you need?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ProLinkWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                // Service search field
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(ProLinkDeepSlate)
                        .border(1.dp, Color(0xFF263132), RoundedCornerShape(11.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search service",
                        tint = Color(0xFFCBD4D2),
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search for a service...",
                                color = Color(0xFFAEB9B7),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = viewModel::updateSearchQuery,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = ProLinkWhite),
                            cursorBrush = SolidColor(ProLinkWhite),
                            modifier = Modifier.fillMaxWidth().testTag("home_service_search")
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = Color(0xFFCBD4D2), modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(Modifier.height(9.dp))
                // City / area filter field
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF14386D))
                        .border(1.dp, Color(0xFF274C82), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Location filter",
                        tint = Color(0xFFCBD4D2),
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (locationQuery.isEmpty()) {
                            Text(
                                text = "City or local area",
                                color = Color(0xFFAEB9B7),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        BasicTextField(
                            value = locationQuery,
                            onValueChange = viewModel::updateLocationQuery,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = ProLinkWhite),
                            cursorBrush = SolidColor(ProLinkWhite),
                            modifier = Modifier.fillMaxWidth().testTag("home_location_input")
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            locationBusy -> "Finding your location…"
                            locationStatus.isNotBlank() -> locationStatus
                            locationQuery.isNotBlank() -> "Location filter"
                            else -> "Use your current location to find nearby pros"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkLightBluePill,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (fine || coarse) {
                                viewModel.detectDeviceLocation()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                )
                            }
                        },
                        enabled = !locationBusy,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("use_my_location_button")
                    ) {
                        Text(
                            text = if (locationBusy) "Locating…" else "Use my location",
                            color = ProLinkAmber,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Category Shortcuts Intro + 3x3 Grid
        item {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp)) {
                Text(
                    text = "Find skilled professionals. Build your profile. Grow your work.",
                    style = MaterialTheme.typography.titleMedium,
                    color = ProLinkNavy
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Connect with vetted local professionals in ${account?.homeCountryName?.ifBlank { "your country" } ?: "your country"}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ProLinkMutedText
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onOpenProfessionBrowser("") }
                        .padding(vertical = 6.dp)
                        .testTag("register_as_professional_link"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Register as a professional",
                        style = MaterialTheme.typography.labelMedium,
                        color = ProLinkNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = ProLinkNavy,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))
                val tiles = ProfessionsCatalog.HOME_CATEGORY_TILES
                val rows = tiles.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { tile ->
                                Surface(
                                    color = if (tile.isMore) ProLinkLightBluePill else ProLinkSoftSurface,
                                    shape = RoundedCornerShape(9.dp),
                                    border = BorderStroke(1.dp, if (tile.isMore) ProLinkLightBluePill else ProLinkSoftBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { onOpenProfessionBrowser(if (tile.isMore) "" else tile.groupName) }
                                        .testTag("category_tile_${tile.displayName}")
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 6.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = tile.displayName,
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                            color = ProLinkNavy,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (tile.isMore) {
                                            Text(
                                                text = "View all",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = ProLinkMutedText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Approved Professionals Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Approved professionals",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ProLinkNavy
                    )
                    Text(
                        text = "Real professionals who have completed ProLink's manual review",
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkMutedText
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${professionals.size} listed",
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkMutedText
                    )
                    IconButton(
                        onClick = { viewModel.showToast("Directory refreshed.") },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh directory", tint = ProLinkNavy)
                    }
                }
            }
        }

        if (professionals.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ProLinkSoftSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "No approved professionals match your search in ${account?.homeCountryName ?: "your country"} yet. Try clearing filters or register as a professional.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ProLinkMutedText,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    val columns = if (maxWidth >= 620.dp) 2 else 1
                    val grouped = professionals.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        grouped.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { pro ->
                                    DirectoryProfessionalCard(
                                        pro = pro,
                                        onOpen = { onOpenProfessional(pro) },
                                        onToggleSave = { viewModel.toggleSaved(pro) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size < columns) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DirectoryProfessionalCard(
    pro: DirectoryProfessionalEntity,
    onOpen: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locationLabel = remember(pro) {
        listOf(pro.localArea, pro.city, pro.district, pro.region, pro.countryName)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
    }
    val skills = remember(pro.skillsCsv) {
        pro.skillsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(3)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .testTag("directory_card_${pro.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
        border = BorderStroke(1.dp, ProLinkSoftBorder)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                ProfessionalAvatar(
                    name = pro.professionalName.ifBlank { pro.fullName },
                    portraitUri = pro.portraitUri,
                    size = 48.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pro.professionalName.ifBlank { pro.fullName },
                        style = MaterialTheme.typography.titleMedium,
                        color = ProLinkNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pro.subcategory.ifBlank { pro.category },
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkMutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = ProLinkMutedText,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = locationLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = ProLinkMutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.size(36.dp).testTag("save_pro_${pro.id}")
                ) {
                    Icon(
                        imageVector = if (pro.isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (pro.isSaved) "Remove saved" else "Save professional",
                        tint = if (pro.isSaved) Color(0xFFD66C6C) else ProLinkMutedText,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(text = "Approved", tone = "approved", showCheckIcon = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = ProLinkAmber, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = if (pro.reviewCount > 0) "${pro.ratingLabel} (${pro.reviewCount})" else "New profile",
                        style = MaterialTheme.typography.labelSmall,
                        color = ProLinkMutedText
                    )
                }
            }

            if (skills.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    skills.forEach { skill ->
                        Surface(color = ProLinkSoftSurface, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = skill,
                                style = MaterialTheme.typography.labelSmall,
                                color = ProLinkNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onOpen,
                modifier = Modifier.fillMaxWidth().height(42.dp).testTag("view_profile_${pro.id}"),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, ProLinkLightBluePill)
            ) {
                Text("View professional profile", color = ProLinkNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfessionalDetailScreen(
    pro: DirectoryProfessionalEntity,
    portfolio: List<PortfolioPhotoEntity>,
    viewModel: ProLinkViewModel,
    onBack: () -> Unit,
    onRequestSentNavigate: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var showRequestDialog by remember { mutableStateOf(false) }
    var viewerInitialIndex by remember { mutableStateOf<Int?>(null) }

    val locationLabel = remember(pro) {
        listOf(pro.localArea, pro.city, pro.district, pro.region, pro.countryName)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
    }
    val skills = remember(pro.skillsCsv) {
        pro.skillsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProLinkSoftSurface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .padding(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onBack)
                .padding(vertical = 6.dp, horizontal = 4.dp)
                .testTag("detail_back_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ProLinkNavy, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Back", style = MaterialTheme.typography.labelLarge, color = ProLinkNavy)
        }

        // Hero Card
        Card(
            colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ProLinkSoftBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProfessionalAvatar(
                        name = pro.professionalName.ifBlank { pro.fullName },
                        portraitUri = pro.portraitUri,
                        size = 70.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pro.professionalName.ifBlank { pro.fullName },
                            style = MaterialTheme.typography.headlineSmall,
                            color = ProLinkNavy
                        )
                        Spacer(Modifier.height(4.dp))
                        StatusPill(text = "Verified", tone = "approved", showCheckIcon = true)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = pro.subcategory.ifBlank { pro.category },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ProLinkMutedText
                        )
                    }
                    IconButton(onClick = { viewModel.toggleSaved(pro) }) {
                        Icon(
                            imageVector = if (pro.isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Save professional",
                            tint = if (pro.isSaved) Color(0xFFD66C6C) else ProLinkMutedText
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = ProLinkMutedText, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(locationLabel, style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = ProLinkAmber, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (pro.reviewCount > 0) "${pro.ratingLabel} (${pro.reviewCount})" else "New profile",
                            style = MaterialTheme.typography.bodySmall,
                            color = ProLinkMutedText
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = ProLinkSoftSurface)
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (pro.completedJobs > 0) "${pro.completedJobs}" else "—", style = MaterialTheme.typography.titleLarge, color = ProLinkNavy)
                        Text("Completed jobs", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pro.experience.ifBlank { "Experienced" }, style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                        Text("Experience", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Approved", style = MaterialTheme.typography.titleMedium, color = ProLinkSuccessGreen)
                        Text("ProLink review", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    }
                }
            }
        }

        // Contact / Action Card
        Card(
            colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ProLinkSoftBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("START A CONVERSATION", style = MaterialTheme.typography.labelSmall, color = ProLinkNavy)
                Spacer(Modifier.height(6.dp))
                Text("Need help with a job?", style = MaterialTheme.typography.headlineSmall, color = ProLinkNavy)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Contact ${pro.fullName.split(" ").firstOrNull().orEmpty()} to discuss your project and agree on the next step.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ProLinkMutedText
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { showRequestDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("request_service_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Request a service", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        val digits = pro.businessPhone.replace(Regex("[^+0-9]"), "")
                        if (digits.isNotBlank()) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")))
                            }.onFailure { viewModel.showToast("No phone app available.") }
                        } else {
                            viewModel.showToast("This professional has not added a phone contact yet.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("call_professional_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ProLinkLightBluePill)
                ) {
                    Icon(Icons.Filled.Phone, contentDescription = null, tint = ProLinkNavy, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (pro.businessPhone.isNotBlank()) "Call professional" else "Phone not provided",
                        color = ProLinkNavy,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (pro.whatsapp.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val num = pro.whatsapp.replace(Regex("\\D"), "")
                            if (num.isNotBlank()) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$num")))
                                }.onFailure { viewModel.showToast("Could not open WhatsApp.") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("whatsapp_professional_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ProLinkLightBluePill)
                    ) {
                        Text("WhatsApp", color = ProLinkSuccessGreen, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = ProLinkMutedText, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Keep your agreement clear before work begins.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkMutedText
                    )
                }
            }
        }

        // About & Skills
        Card(
            colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ProLinkSoftBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("About this professional", style = MaterialTheme.typography.titleLarge, color = ProLinkNavy)
                Spacer(Modifier.height(8.dp))
                Text(pro.about, style = MaterialTheme.typography.bodyMedium, color = ProLinkMutedText)
                if (skills.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text("Skills & services", style = MaterialTheme.typography.titleSmall, color = ProLinkNavy)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        skills.forEach { skill ->
                            Surface(color = ProLinkSoftSurface, shape = RoundedCornerShape(7.dp)) {
                                Text(
                                    text = skill,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ProLinkNavy,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Work Gallery
        Card(
            colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ProLinkSoftBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Work gallery", style = MaterialTheme.typography.titleLarge, color = ProLinkNavy)
                        Text("Photos shared by this professional", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    }
                    Text("${portfolio.size} photos", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                }
                Spacer(Modifier.height(12.dp))
                if (portfolio.isEmpty()) {
                    Text(
                        "This professional has not added work photos yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkMutedText
                    )
                } else {
                    val rows = portfolio.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEachIndexed { rowIdx, items ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items.forEachIndexed { colIdx, photo ->
                                    val absoluteIdx = rowIdx * 3 + colIdx
                                    AsyncImage(
                                        model = Uri.parse(photo.imageUri),
                                        contentDescription = photo.caption.ifBlank { "Work photo" },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(100.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .clickable { viewerInitialIndex = absoluteIdx },
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                repeat(3 - items.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }

        // Qualifications & Verification
        Card(
            colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ProLinkSoftBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Qualifications & verification", style = MaterialTheme.typography.titleLarge, color = ProLinkNavy)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = ProLinkNavy)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Personal details & working ID", style = MaterialTheme.typography.titleSmall, color = ProLinkNavy)
                        Text("Manually reviewed by the ProLink Admin team.", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    }
                    Text("Verified", style = MaterialTheme.typography.labelSmall, color = ProLinkSuccessGreen, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Badge, contentDescription = null, tint = ProLinkNavy)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Certificates & qualifications", style = MaterialTheme.typography.titleSmall, color = ProLinkNavy)
                        Text("Professional credentials reviewed on registration.", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    }
                    Text("Reviewed", style = MaterialTheme.typography.labelSmall, color = ProLinkSuccessGreen, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showRequestDialog) {
        var description by remember { mutableStateOf("") }
        var preferredDate by remember { mutableStateOf("") }
        var jobLocation by remember { mutableStateOf("") }
        var sent by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showRequestDialog = false },
            title = {
                Text(
                    text = if (sent) "Request sent successfully" else "Tell ${pro.fullName.split(" ").firstOrNull().orEmpty()} what you need",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                if (sent) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ProLinkSuccessGreen, modifier = Modifier.size(48.dp))
                        Text(
                            "Your request has been delivered directly to ${pro.professionalName.ifBlank { pro.fullName }}. You can track the response in Messages.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ProLinkMutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Your request will go only to this professional.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ProLinkMutedText
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("What do you need done? *") },
                            placeholder = { Text("Describe the job and any important details...") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth().testTag("work_request_desc_input")
                        )
                        OutlinedTextField(
                            value = preferredDate,
                            onValueChange = { preferredDate = it },
                            label = { Text("Preferred date (YYYY-MM-DD)") },
                            placeholder = { Text("2026-12-15") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("work_request_date_input")
                        )
                        OutlinedTextField(
                            value = jobLocation,
                            onValueChange = { jobLocation = it },
                            label = { Text("Job location *") },
                            placeholder = { Text("Enter the job address or area") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("work_request_location_input")
                        )
                        Text(
                            "No payment is collected in Bidx ProLink. Agree on price and terms directly with the professional.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ProLinkMutedText
                        )
                    }
                }
            },
            confirmButton = {
                if (sent) {
                    Button(
                        onClick = {
                            showRequestDialog = false
                            onRequestSentNavigate()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy)
                    ) {
                        Text("View my requests")
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.sendWorkRequest(pro, description, preferredDate, jobLocation) {
                                sent = true
                            }
                        },
                        enabled = description.trim().length >= 10 && jobLocation.trim().length >= 2,
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                        modifier = Modifier.testTag("work_request_send_button")
                    ) {
                        Text("Send request")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showRequestDialog = false }) { Text("Close") }
            }
        )
    }

    viewerInitialIndex?.let { initial ->
        if (portfolio.isNotEmpty()) {
            Dialog(
                onDismissRequest = { viewerInitialIndex = null },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                val pagerState = rememberPagerState(initialPage = initial.coerceIn(0, portfolio.lastIndex)) { portfolio.size }
                Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                        val item = portfolio[page]
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            AsyncImage(
                                model = Uri.parse(item.imageUri),
                                contentDescription = item.caption,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                            if (item.caption.isNotBlank()) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.65f),
                                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(18.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = item.caption,
                                        color = ProLinkWhite,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp).align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewerInitialIndex = null },
                            modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.55f))
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close viewer", tint = ProLinkWhite)
                        }
                        Text(
                            text = "${pagerState.currentPage + 1} / ${portfolio.size}",
                            color = ProLinkWhite,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.size(40.dp))
                    }
                }
            }
        }
    }
}
