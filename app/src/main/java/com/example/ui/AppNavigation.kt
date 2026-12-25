package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.core.signOutUser
import com.example.data.AiAssistantRepository
import com.example.data.EducatorsRepository
import com.example.data.TeachingResource
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ResourceDetailScreen
import com.example.ui.screens.ResourcesScreen
import com.example.ui.theme.ElectricGreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    RESOURCES("Library", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_resources"),
    AI("AI Tools", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai"),
    COMMUNITY("Forum", Icons.Filled.Forum, Icons.Outlined.Forum, "nav_community"),
    DASHBOARD("Account", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle, "nav_dashboard")
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val user = currentUser!!
        key(user.uid) {
            AuthenticatedAppShell(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
                userDisplayName = user.displayName.orEmpty().ifBlank { "Educator" }
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUserId: String,
    userEmail: String,
    userDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: EducatorsViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                EducatorsViewModel(
                    repository = EducatorsRepository(db),
                    aiRepository = AiAssistantRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val feedback by vm.feedbackMessage.collectAsStateWithLifecycle()
    val filter by vm.filter.collectAsStateWithLifecycle()
    val profileState by vm.profile.collectAsStateWithLifecycle()
    val resourcesState by vm.resources.collectAsStateWithLifecycle()
    val savedState by vm.savedResources.collectAsStateWithLifecycle()
    val draftsState by vm.aiDrafts.collectAsStateWithLifecycle()
    val notificationsState by vm.notifications.collectAsStateWithLifecycle()
    val ordersState by vm.userOrders.collectAsStateWithLifecycle()
    val purchasesState by vm.userPurchases.collectAsStateWithLifecycle()
    val postsState by vm.communityPosts.collectAsStateWithLifecycle()
    val announcementsState by vm.announcements.collectAsStateWithLifecycle()
    val adminOrdersState by vm.adminAllOrders.collectAsStateWithLifecycle()
    val adminReportsState by vm.adminReports.collectAsStateWithLifecycle()
    val adminAuditState by vm.adminAuditLogs.collectAsStateWithLifecycle()
    val aiState by vm.aiState.collectAsStateWithLifecycle()
    val editableAiDraft by vm.editableAiDraft.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearFeedback()
        }
    }

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var resourcesInitialTab by remember { mutableIntStateOf(0) }
    var openedResource by remember { mutableStateOf<TeachingResource?>(null) }
    var showAdminScreen by remember { mutableStateOf(false) }

    val allResources = (resourcesState as? DataState.Success)?.data.orEmpty()
    val savedIds = remember(savedState) {
        (savedState as? DataState.Success)?.data?.map { it.resourceId }?.toSet().orEmpty()
    }
    val purchasedIds = remember(purchasesState) {
        (purchasesState as? DataState.Success)?.data?.map { it.resourceId }?.toSet().orEmpty()
    }
    val userOrders = (ordersState as? DataState.Success)?.data.orEmpty()
    val effectiveName = (profileState as? DataState.Success)?.data?.displayName ?: userDisplayName

    // Secondary full-screen routes with BackHandler
    openedResource?.let { res ->
        val latestRes = allResources.firstOrNull { it.id == res.id } ?: res
        val existingOrder = userOrders.firstOrNull { it.resourceId == latestRes.id }
        val related = remember(allResources, latestRes.id) {
            allResources.filter {
                it.id != latestRes.id && (it.grade == latestRes.grade || it.category == latestRes.category)
            }.take(4)
        }
        ResourceDetailScreen(
            resource = latestRes,
            saved = latestRes.id in savedIds,
            unlocked = latestRes.priceKes == 0L || latestRes.id in purchasedIds,
            savedIds = savedIds,
            purchasedIds = purchasedIds,
            relatedResources = related,
            existingOrder = existingOrder,
            onBack = { openedResource = null },
            onToggleSave = { r, s -> vm.toggleSave(r, s) },
            onOpenRelated = { rel ->
                vm.onResourceOpened(rel)
                openedResource = rel
            },
            onDownloadClick = { vm.logDownload(it) },
            onSubmitManualQr = { code, done -> vm.submitManualQrPayment(latestRes, code) { done(it) } },
            onSubmitStkPush = { phone, done -> vm.submitStkPushOrder(latestRes, phone) { done(it) } }
        )
        return
    }

    if (showAdminScreen && isAdmin) {
        AdminDashboardScreen(
            adminName = effectiveName,
            resourcesState = resourcesState,
            ordersState = adminOrdersState,
            reportsState = adminReportsState,
            auditLogsState = adminAuditState,
            onBack = { showAdminScreen = false },
            onPublishResource = { r, done -> vm.publishResource(r, done) },
            onDeleteResource = { vm.deleteResource(it) },
            onVerifyOrder = { order, approve, note -> vm.verifyOrder(order, approve, note) },
            onPublishAnnouncement = { t, m, a, done -> vm.publishAnnouncement(t, m, a, done) },
            onResolveReport = { id, status -> vm.resolveReport(id, status) },
            onBulkImportCsv = { csv, done -> vm.bulkImportCsv(csv, done) }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (tab == MainTab.RESOURCES) resourcesInitialTab = 0
                                    activeTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricGreen,
                                    selectedTextColor = ElectricGreen,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Row(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (tab == MainTab.RESOURCES) resourcesInitialTab = 0
                                    activeTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricGreen,
                                    selectedTextColor = ElectricGreen,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (activeTab) {
                        MainTab.HOME -> HomeScreen(
                            displayName = effectiveName,
                            resourcesState = resourcesState,
                            announcementsState = announcementsState,
                            savedIds = savedIds,
                            purchasedIds = purchasedIds,
                            onSearchSubmitted = { query ->
                                vm.updateFilter { it.copy(query = query) }
                                resourcesInitialTab = 0
                                activeTab = MainTab.RESOURCES
                            },
                            onCategorySelected = { cat ->
                                vm.updateFilter { it.copy(category = cat) }
                                resourcesInitialTab = 0
                                activeTab = MainTab.RESOURCES
                            },
                            onExploreResources = {
                                resourcesInitialTab = 0
                                activeTab = MainTab.RESOURCES
                            },
                            onOpenAiAssistant = { activeTab = MainTab.AI },
                            onOpenOfficialDirectory = {
                                resourcesInitialTab = 1
                                activeTab = MainTab.RESOURCES
                            },
                            onOpenResource = { res ->
                                vm.onResourceOpened(res)
                                openedResource = res
                            },
                            onToggleSave = { r, s -> vm.toggleSave(r, s) }
                        )

                        MainTab.RESOURCES -> ResourcesScreen(
                            resourcesState = resourcesState,
                            filter = filter,
                            savedIds = savedIds,
                            purchasedIds = purchasedIds,
                            initialTab = resourcesInitialTab,
                            onUpdateFilter = { vm.updateFilter(it) },
                            onResetFilters = { vm.resetFilters() },
                            onOpenResource = { res ->
                                vm.onResourceOpened(res)
                                openedResource = res
                            },
                            onToggleSave = { r, s -> vm.toggleSave(r, s) }
                        )

                        MainTab.AI -> AiAssistantScreen(
                            aiState = aiState,
                            editableDraft = editableAiDraft,
                            onDraftEdited = { vm.updateEditableAiDraft(it) },
                            onGenerate = { vm.generateAiDraft(it) },
                            onSaveDraft = { tool, grade, la, strand, sub ->
                                vm.saveCurrentAiDraft(tool, grade, la, strand, sub)
                            },
                            onNotify = { vm.postFeedback(it) }
                        )

                        MainTab.COMMUNITY -> CommunityScreen(
                            currentUserId = currentUserId,
                            authorName = effectiveName,
                            isAdmin = isAdmin,
                            postsState = postsState,
                            onCreatePost = { cat, title, body, done ->
                                vm.createPost(cat, title, body, effectiveName, done)
                            },
                            onLikePost = { vm.likePost(it) },
                            onDeletePost = { vm.deletePost(it) },
                            onReportPost = { postId, reason, done -> vm.reportPost(postId, reason, done) }
                        )

                        MainTab.DASHBOARD -> DashboardScreen(
                            email = userEmail,
                            fallbackName = userDisplayName,
                            isAdmin = isAdmin,
                            profileState = profileState,
                            purchasesState = purchasesState,
                            savedState = savedState,
                            ordersState = ordersState,
                            draftsState = draftsState,
                            notificationsState = notificationsState,
                            onOpenAdminDashboard = { showAdminScreen = true },
                            onOpenResourceById = { id ->
                                val match = allResources.firstOrNull { it.id == id }
                                if (match != null) {
                                    vm.onResourceOpened(match)
                                    openedResource = match
                                } else {
                                    vm.postFeedback("Document details are currently unavailable.")
                                }
                            },
                            onSaveProfile = { n, s, c, t -> vm.saveProfile(n, s, c, t) },
                            onDeleteDraft = { vm.deleteAiDraft(it) },
                            onMarkNotificationRead = { vm.markNotificationRead(it) },
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
