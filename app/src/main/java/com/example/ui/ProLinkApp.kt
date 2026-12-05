package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.UserAccountEntity
import com.example.ui.components.BrandMark
import com.example.ui.components.ProfessionalAvatar
import com.example.ui.screens.AccountSecurityScreen
import com.example.ui.screens.AdminReviewScreen
import com.example.ui.screens.AuthEntryScreen
import com.example.ui.screens.CountryGateScreen
import com.example.ui.screens.ExploreHomeScreen
import com.example.ui.screens.InfoPagesScreen
import com.example.ui.screens.MembershipScreen
import com.example.ui.screens.OnboardingFlowDialog
import com.example.ui.screens.PersonalProfileScreen
import com.example.ui.screens.PortfolioScreen
import com.example.ui.screens.ProfessionBrowserDialog
import com.example.ui.screens.ProfessionalDetailScreen
import com.example.ui.screens.ProfessionalProfileScreen
import com.example.ui.screens.SavedProfessionalsScreen
import com.example.ui.screens.SupportChatFabAndDialog
import com.example.ui.screens.WorkRequestsScreen
import com.example.ui.theme.ProLinkActionBlue
import com.example.ui.theme.ProLinkDangerRed
import com.example.ui.theme.ProLinkLightBluePill
import com.example.ui.theme.ProLinkMutedText
import com.example.ui.theme.ProLinkNavy
import com.example.ui.theme.ProLinkSoftBorder
import com.example.ui.theme.ProLinkSoftSurface
import com.example.ui.theme.ProLinkWhite

@Composable
fun ProLinkApp(viewModel: ProLinkViewModel = viewModel()) {
    val authReady by viewModel.authReady.collectAsStateWithLifecycle()
    val currentAccount by viewModel.currentAccount.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        if (!toastMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toastMessage!!)
            viewModel.clearToast()
        }
    }

    if (!authReady) {
        Box(
            modifier = Modifier.fillMaxSize().background(ProLinkSoftSurface),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BrandMark()
                CircularProgressIndicator(color = ProLinkNavy)
            }
        }
        return
    }

    if (currentAccount == null) {
        AuthEntryScreen(viewModel = viewModel)
        return
    }

    val account = currentAccount!!
    if (account.homeCountryCode.isBlank()) {
        CountryGateScreen(viewModel = viewModel)
        return
    }

    MainSignedInShell(
        account = account,
        viewModel = viewModel,
        snackbarHostState = snackbarHostState
    )
}

@Composable
private fun MainSignedInShell(
    account: UserAccountEntity,
    viewModel: ProLinkViewModel,
    snackbarHostState: SnackbarHostState
) {
    var destination by remember { mutableStateOf(AppDestination.Explore) }
    var drawerOpen by remember { mutableStateOf(false) }
    var professionBrowserOpen by remember { mutableStateOf(false) }
    var professionBrowserGroup by remember { mutableStateOf("") }
    var onboardingOpen by remember { mutableStateOf(false) }
    var onboardingCategory by remember { mutableStateOf("") }
    var onboardingService by remember { mutableStateOf("") }
    var supportOpen by remember { mutableStateOf(false) }

    val selectedPro by viewModel.selectedProfessional.collectAsStateWithLifecycle()
    val selectedPortfolio by viewModel.selectedProfessionalPortfolio.collectAsStateWithLifecycle()
    val unreadWorkRequests by viewModel.unreadWorkRequestCount.collectAsStateWithLifecycle()
    val pendingAdminReviews by viewModel.pendingAdminReviews.collectAsStateWithLifecycle()

    val showBackInTopBar = selectedPro != null || destination != AppDestination.Explore

    BackHandler(enabled = drawerOpen || selectedPro != null || destination != AppDestination.Explore) {
        when {
            drawerOpen -> drawerOpen = false
            selectedPro != null -> viewModel.selectProfessional(null)
            else -> destination = AppDestination.Explore
        }
    }

    fun navigateTo(next: AppDestination) {
        viewModel.selectProfessional(null)
        viewModel.setActiveWorkRequest(null)
        destination = next
        drawerOpen = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = ProLinkSoftSurface,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Surface(color = ProLinkWhite, shadowElevation = 2.dp) {
                    Column(modifier = Modifier.statusBarsPadding()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(62.dp)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (showBackInTopBar) {
                                    IconButton(
                                        onClick = {
                                            if (selectedPro != null) viewModel.selectProfessional(null)
                                            else destination = AppDestination.Explore
                                        },
                                        modifier = Modifier.testTag("topbar_back_button")
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back",
                                            tint = ProLinkNavy
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier.clickable { navigateTo(AppDestination.Explore) }
                                ) {
                                    BrandMark(compact = true)
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (account.homeCountryCode.isNotBlank()) {
                                    Surface(color = ProLinkSoftSurface, shape = CircleShape) {
                                        Text(
                                            text = account.homeCountryCode,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ProLinkNavy,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { drawerOpen = true },
                                    modifier = Modifier.testTag("topbar_menu_button")
                                ) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Open navigation menu", tint = ProLinkNavy)
                                }
                            }
                        }
                        HorizontalDivider(color = ProLinkSoftBorder)
                    }
                }
            },
            bottomBar = {
                if (selectedPro == null) {
                    NavigationBar(
                        containerColor = ProLinkWhite,
                        tonalElevation = 4.dp
                    ) {
                        NavigationBarItem(
                            selected = destination == AppDestination.Explore,
                            onClick = { navigateTo(AppDestination.Explore) },
                            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                            label = { Text("Home") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ProLinkNavy,
                                selectedTextColor = ProLinkNavy,
                                indicatorColor = ProLinkLightBluePill
                            ),
                            modifier = Modifier.testTag("nav_home")
                        )
                        NavigationBarItem(
                            selected = destination == AppDestination.Messages || destination == AppDestination.Requests,
                            onClick = { navigateTo(AppDestination.Messages) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (unreadWorkRequests > 0) {
                                            Badge { Text(unreadWorkRequests.toString()) }
                                        }
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Messages")
                                }
                            },
                            label = { Text("Messages") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ProLinkNavy,
                                selectedTextColor = ProLinkNavy,
                                indicatorColor = ProLinkLightBluePill
                            ),
                            modifier = Modifier.testTag("nav_messages")
                        )
                        NavigationBarItem(
                            selected = destination == AppDestination.Profile || destination == AppDestination.ProfessionalProfile,
                            onClick = { navigateTo(AppDestination.Profile) },
                            icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
                            label = { Text("Profile") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ProLinkNavy,
                                selectedTextColor = ProLinkNavy,
                                indicatorColor = ProLinkLightBluePill
                            ),
                            modifier = Modifier.testTag("nav_profile")
                        )
                        NavigationBarItem(
                            selected = destination == AppDestination.Plan,
                            onClick = { navigateTo(AppDestination.Plan) },
                            icon = { Icon(Icons.Filled.CardMembership, contentDescription = "Membership") },
                            label = { Text("Membership") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ProLinkNavy,
                                selectedTextColor = ProLinkNavy,
                                indicatorColor = ProLinkLightBluePill
                            ),
                            modifier = Modifier.testTag("nav_membership")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val activePro = selectedPro
                if (activePro != null) {
                    ProfessionalDetailScreen(
                        pro = activePro,
                        portfolio = selectedPortfolio,
                        viewModel = viewModel,
                        onBack = { viewModel.selectProfessional(null) },
                        onRequestSentNavigate = { navigateTo(AppDestination.Requests) }
                    )
                } else {
                    when (destination) {
                        AppDestination.Explore -> ExploreHomeScreen(
                            viewModel = viewModel,
                            onOpenProfessionBrowser = { grp ->
                                professionBrowserGroup = grp
                                professionBrowserOpen = true
                            },
                            onOpenProfessional = { pro -> viewModel.selectProfessional(pro) }
                        )

                        AppDestination.Messages -> WorkRequestsScreen(
                            viewModel = viewModel,
                            account = account,
                            direction = "all",
                            onExploreClick = { navigateTo(AppDestination.Explore) }
                        )

                        AppDestination.Requests -> WorkRequestsScreen(
                            viewModel = viewModel,
                            account = account,
                            direction = "outgoing",
                            onExploreClick = { navigateTo(AppDestination.Explore) }
                        )

                        AppDestination.Profile -> PersonalProfileScreen(
                            viewModel = viewModel,
                            account = account,
                            onOpenProfessionalProfile = { navigateTo(AppDestination.ProfessionalProfile) },
                            onStartOnboarding = {
                                professionBrowserGroup = ""
                                professionBrowserOpen = true
                            },
                            onNavigate = { navigateTo(it) }
                        )

                        AppDestination.ProfessionalProfile -> ProfessionalProfileScreen(
                            viewModel = viewModel,
                            account = account,
                            onStartOnboarding = {
                                professionBrowserGroup = ""
                                professionBrowserOpen = true
                            },
                            onNavigate = { navigateTo(it) }
                        )

                        AppDestination.Portfolio -> PortfolioScreen(viewModel = viewModel)

                        AppDestination.Plan -> MembershipScreen(
                            account = account,
                            onShowToast = { viewModel.showToast(it) }
                        )

                        AppDestination.Saved -> SavedProfessionalsScreen(
                            viewModel = viewModel,
                            onOpenProfessional = { pro -> viewModel.selectProfessional(pro) }
                        )

                        AppDestination.PasswordSecurity,
                        AppDestination.PrivacySettings,
                        AppDestination.DeleteAccount -> AccountSecurityScreen(
                            mode = destination,
                            account = account,
                            viewModel = viewModel,
                            onOpenSupport = { supportOpen = true }
                        )

                        AppDestination.HowItWorks,
                        AppDestination.Help,
                        AppDestination.Contact,
                        AppDestination.Terms,
                        AppDestination.PlatformPolicy,
                        AppDestination.PrivacyPolicy -> InfoPagesScreen(
                            destination = destination,
                            onStartOnboarding = {
                                professionBrowserGroup = ""
                                professionBrowserOpen = true
                            },
                            onOpenSupport = { supportOpen = true }
                        )

                        AppDestination.AdminReview -> AdminReviewScreen(viewModel = viewModel)
                    }
                }
            }
        }

        // Floating Support Chat Trigger & Modal
        if (!drawerOpen) {
            SupportChatFabAndDialog(
                viewModel = viewModel,
                open = supportOpen,
                onOpenChange = { supportOpen = it },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 16.dp, bottom = if (selectedPro == null) 88.dp else 20.dp)
            )
        }

        // Right-Side Slide-Over Drawer
        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { drawerOpen = false }
            )
        }

        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            RightNavigationDrawerSheet(
                account = account,
                currentDestination = destination,
                unreadRequests = unreadWorkRequests,
                pendingAdminReviews = pendingAdminReviews.size,
                onSelectDestination = { navigateTo(it) },
                onBrowseProfessions = {
                    drawerOpen = false
                    professionBrowserGroup = ""
                    professionBrowserOpen = true
                },
                onClose = { drawerOpen = false },
                onSignOut = {
                    drawerOpen = false
                    viewModel.signOut()
                }
            )
        }
    }

    if (professionBrowserOpen) {
        ProfessionBrowserDialog(
            initialGroup = professionBrowserGroup,
            onDismiss = { professionBrowserOpen = false },
            onSelectService = { grp, svc ->
                professionBrowserOpen = false
                onboardingCategory = grp
                onboardingService = svc
                onboardingOpen = true
            }
        )
    }

    if (onboardingOpen) {
        OnboardingFlowDialog(
            viewModel = viewModel,
            initialCategory = onboardingCategory,
            initialService = onboardingService,
            onDismiss = { onboardingOpen = false }
        )
    }
}

@Composable
private fun RightNavigationDrawerSheet(
    account: UserAccountEntity,
    currentDestination: AppDestination,
    unreadRequests: Int,
    pendingAdminReviews: Int,
    onSelectDestination: (AppDestination) -> Unit,
    onBrowseProfessions: () -> Unit,
    onClose: () -> Unit,
    onSignOut: () -> Unit
) {
    val isAdmin = account.email.equals("ojepaamedu@gmail.com", ignoreCase = true)

    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .widthIn(max = 320.dp)
            .fillMaxWidth(0.84f),
        color = ProLinkWhite,
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Drawer Header
            Surface(color = ProLinkNavy, contentColor = ProLinkWhite) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            ProfessionalAvatar(
                                name = account.fullName.ifBlank { account.email },
                                portraitUri = account.portraitUri,
                                size = 44.dp
                            )
                            Column {
                                Text(
                                    text = account.fullName.ifBlank { "ProLink Member" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ProLinkWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = account.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ProLinkLightBluePill,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(onClick = onClose, modifier = Modifier.testTag("drawer_close_button")) {
                            Icon(Icons.Filled.Close, contentDescription = "Close menu", tint = ProLinkWhite)
                        }
                    }
                    Button(
                        onClick = onBrowseProfessions,
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkWhite, contentColor = ProLinkNavy),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp).testTag("drawer_register_pro_button")
                    ) {
                        Text("Register as a professional", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
            ) {
                DrawerSectionTitle("EXPLORE PROFESSIONALS")
                DrawerItem("Home & Directory", Icons.Filled.Home, currentDestination == AppDestination.Explore) {
                    onSelectDestination(AppDestination.Explore)
                }
                DrawerItem("Browse Professions", Icons.Filled.Search, false) {
                    onBrowseProfessions()
                }
                DrawerItem("How it works", Icons.Filled.Info, currentDestination == AppDestination.HowItWorks) {
                    onSelectDestination(AppDestination.HowItWorks)
                }

                DrawerSectionTitle("MY PROFESSIONAL WORKSPACE")
                DrawerItem("Personal Profile", Icons.Filled.Person, currentDestination == AppDestination.Profile) {
                    onSelectDestination(AppDestination.Profile)
                }
                DrawerItem("Professional Profile", Icons.Filled.Badge, currentDestination == AppDestination.ProfessionalProfile) {
                    onSelectDestination(AppDestination.ProfessionalProfile)
                }
                DrawerItem("My Work Portfolio", Icons.Filled.PhotoLibrary, currentDestination == AppDestination.Portfolio) {
                    onSelectDestination(AppDestination.Portfolio)
                }
                DrawerItem("Membership (US$5/yr)", Icons.Filled.CardMembership, currentDestination == AppDestination.Plan) {
                    onSelectDestination(AppDestination.Plan)
                }

                DrawerSectionTitle("MY ACTIVITIES")
                DrawerItem(
                    label = "Messages & Requests",
                    icon = Icons.AutoMirrored.Filled.Chat,
                    selected = currentDestination == AppDestination.Messages,
                    badgeCount = unreadRequests
                ) { onSelectDestination(AppDestination.Messages) }
                DrawerItem("My Sent Requests", Icons.Filled.ReceiptLong, currentDestination == AppDestination.Requests) {
                    onSelectDestination(AppDestination.Requests)
                }
                DrawerItem("Saved Professionals", Icons.Filled.FavoriteBorder, currentDestination == AppDestination.Saved) {
                    onSelectDestination(AppDestination.Saved)
                }

                DrawerSectionTitle("ACCOUNT & SECURITY")
                DrawerItem("Password & Security", Icons.Filled.Lock, currentDestination == AppDestination.PasswordSecurity) {
                    onSelectDestination(AppDestination.PasswordSecurity)
                }
                DrawerItem("Privacy Settings", Icons.Filled.Shield, currentDestination == AppDestination.PrivacySettings) {
                    onSelectDestination(AppDestination.PrivacySettings)
                }
                DrawerItem("Delete My Account", Icons.Filled.DeleteOutline, currentDestination == AppDestination.DeleteAccount) {
                    onSelectDestination(AppDestination.DeleteAccount)
                }

                DrawerSectionTitle("HELP & POLICIES")
                DrawerItem("Help Centre", Icons.AutoMirrored.Filled.HelpOutline, currentDestination == AppDestination.Help) {
                    onSelectDestination(AppDestination.Help)
                }
                DrawerItem("Contact & Support", Icons.AutoMirrored.Filled.Chat, currentDestination == AppDestination.Contact) {
                    onSelectDestination(AppDestination.Contact)
                }
                DrawerItem("Terms & Conditions", Icons.Filled.Policy, currentDestination == AppDestination.Terms) {
                    onSelectDestination(AppDestination.Terms)
                }
                DrawerItem("ProLink Platform Policy", Icons.Filled.Policy, currentDestination == AppDestination.PlatformPolicy) {
                    onSelectDestination(AppDestination.PlatformPolicy)
                }
                DrawerItem("Privacy Policy", Icons.Filled.Policy, currentDestination == AppDestination.PrivacyPolicy) {
                    onSelectDestination(AppDestination.PrivacyPolicy)
                }

                if (isAdmin) {
                    DrawerSectionTitle("ADMINISTRATION")
                    DrawerItem(
                        label = "Admin Review Queue",
                        icon = Icons.Filled.AdminPanelSettings,
                        selected = currentDestination == AppDestination.AdminReview,
                        badgeCount = pendingAdminReviews
                    ) { onSelectDestination(AppDestination.AdminReview) }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ProLinkSoftBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onSignOut)
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                        .testTag("drawer_sign_out_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = ProLinkDangerRed, modifier = Modifier.size(20.dp))
                    Text("Sign out", style = MaterialTheme.typography.labelLarge, color = ProLinkDangerRed)
                }
            }
        }
    }
}

@Composable
private fun DrawerSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = ProLinkActionBlue,
        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 4.dp)
    )
}

@Composable
private fun DrawerItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) ProLinkSoftSurface else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) ProLinkNavy else ProLinkMutedText,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) ProLinkNavy else ProLinkMutedText
            )
        }
        if (badgeCount > 0) {
            Surface(color = ProLinkNavy, shape = CircleShape) {
                Text(
                    text = badgeCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ProLinkWhite,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}
