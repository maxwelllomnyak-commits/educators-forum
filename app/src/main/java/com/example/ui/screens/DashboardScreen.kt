package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.EducatorsConstants
import com.example.data.AiDraft
import com.example.data.NotificationItem
import com.example.data.PaymentOrder
import com.example.data.PurchaseRecord
import com.example.data.SavedResource
import com.example.data.UserProfile
import com.example.ui.DataState
import com.example.ui.components.CircularBrandLogo
import com.example.ui.components.EducatorsFooter
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.orderStatusColor
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.ElectricGreen

@Composable
fun DashboardScreen(
    email: String,
    fallbackName: String,
    isAdmin: Boolean,
    profileState: DataState<UserProfile?>,
    purchasesState: DataState<List<PurchaseRecord>>,
    savedState: DataState<List<SavedResource>>,
    ordersState: DataState<List<PaymentOrder>>,
    draftsState: DataState<List<AiDraft>>,
    notificationsState: DataState<List<NotificationItem>>,
    onOpenAdminDashboard: () -> Unit,
    onOpenResourceById: (String) -> Unit,
    onSaveProfile: (name: String, school: String, county: String, tsc: String) -> Unit,
    onDeleteDraft: (String) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var tabIndex by remember { mutableIntStateOf(0) }
    var showEditProfile by remember { mutableStateOf(false) }

    val profile = (profileState as? DataState.Success)?.data
    val purchases = (purchasesState as? DataState.Success)?.data.orEmpty()
    val saved = (savedState as? DataState.Success)?.data.orEmpty()
    val orders = (ordersState as? DataState.Success)?.data.orEmpty()
    val drafts = (draftsState as? DataState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? DataState.Success)?.data.orEmpty()
    val unreadCount = notifications.count { !it.read }

    Column(modifier = modifier.fillMaxSize()) {
        // Profile Header
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, CharcoalOutline),
            shape = RoundedCornerShape(0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularBrandLogo(size = 52.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName ?: fallbackName.ifBlank { "Educator" },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = profile?.email ?: email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(if (isAdmin) "ADMIN" else "TEACHER", if (isAdmin) AcademicGold else ElectricGreen)
                            profile?.county?.takeIf { it.isNotBlank() }?.let {
                                StatusPill(it, MaterialTheme.colorScheme.tertiary)
                            }
                        }
                    }
                    IconButton(onClick = { showEditProfile = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = AcademicGold)
                    }
                    IconButton(onClick = onSignOut, modifier = Modifier.testTag("sign_out_button")) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = stringResource(R.string.cd_sign_out), tint = MaterialTheme.colorScheme.error)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatTile("Unlocked", "${purchases.size}", ElectricGreen, Modifier.weight(1f))
                    StatTile("Saved", "${saved.size}", AcademicGold, Modifier.weight(1f))
                    StatTile("AI Drafts", "${drafts.size}", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                    StatTile("Orders", "${orders.size}", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                }

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenAdminDashboard,
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicGold, contentColor = MaterialTheme.colorScheme.onSecondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_admin_dashboard_button")
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Administrator Console", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        val tabs = listOf(
            "Purchased",
            "Saved",
            "Orders",
            "AI Drafts",
            if (unreadCount > 0) "Alerts ($unreadCount)" else "Alerts",
            "Legal & About"
        )
        ScrollableTabRow(
            selectedTabIndex = tabIndex,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = ElectricGreen
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx },
                    text = { Text(title) }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            when (tabIndex) {
                0 -> { // Purchased Library
                    if (purchases.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.LockOpen,
                                title = "No Purchased Documents Yet",
                                message = "Verified KSh 5 M-Pesa purchases appear here permanently so you can re-download without paying again."
                            )
                        }
                    } else {
                        items(purchases, key = { it.id }) { p ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, ElectricGreen.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().clickable { onOpenResourceById(p.resourceId) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(14.dp).fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.resourceTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Paid KSh ${p.amountKes} · Verified", style = MaterialTheme.typography.bodySmall, color = ElectricGreen)
                                    }
                                    StatusPill("UNLOCKED", ElectricGreen)
                                }
                            }
                        }
                    }
                }
                1 -> { // Saved
                    if (saved.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Bookmark,
                                title = "No Saved Documents",
                                message = "Tap the bookmark icon on any CBE resource to keep it handy in your personal library."
                            )
                        }
                    } else {
                        items(saved, key = { it.id }) { s ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, CharcoalOutline),
                                modifier = Modifier.fillMaxWidth().clickable { onOpenResourceById(s.resourceId) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(14.dp).fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(s.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text("${s.grade} · ${s.learningArea} · ${s.fileType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusPill(if (s.priceKes == 0L) "FREE" else "KSh ${s.priceKes}", AcademicGold)
                                }
                            }
                        }
                    }
                }
                2 -> { // Orders
                    if (orders.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.ReceiptLong,
                                title = "No Payment Orders",
                                message = "Your M-Pesa STK Push and manual QR payment submissions will show live verification status here."
                            )
                        }
                    } else {
                        items(orders, key = { it.id }) { o ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, orderStatusColor(o.status).copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(o.orderRef, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                                        StatusPill(o.status.replace('_', ' '), orderStatusColor(o.status))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(o.resourceTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "KSh ${o.amountKes} · ${if (o.paymentMethod == "QR_MANUAL") "Manual QR (${o.mpesaCode.orEmpty()})" else "STK (${o.phoneNumber.orEmpty()})"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    o.adminNote?.takeIf { it.isNotBlank() }?.let {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(it, style = MaterialTheme.typography.bodySmall, color = AcademicGold)
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> { // AI Drafts
                    if (drafts.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.AutoAwesome,
                                title = "No Saved AI Drafts",
                                message = "Generate schemes of work, lesson plans, worksheets or rubrics in the AI Assistant tab and tap Save."
                            )
                        }
                    } else {
                        items(drafts, key = { it.id }) { d ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, CharcoalOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        StatusPill(d.toolType, AcademicGold)
                                        Row {
                                            IconButton(onClick = {
                                                val share = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_SUBJECT, d.title)
                                                    putExtra(Intent.EXTRA_TEXT, d.content)
                                                }
                                                context.startActivity(Intent.createChooser(share, "Share AI Draft"))
                                            }) {
                                                Icon(Icons.Filled.Share, contentDescription = "Share draft", tint = ElectricGreen, modifier = Modifier.size(19.dp))
                                            }
                                            IconButton(onClick = { onDeleteDraft(d.id) }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete draft", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(19.dp))
                                            }
                                        }
                                    }
                                    Text(d.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = d.content.take(240) + if (d.content.length > 240) "..." else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                4 -> { // Notifications
                    if (notifications.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Notifications,
                                title = "No Notifications",
                                message = "Order verifications and platform updates will appear here."
                            )
                        }
                    } else {
                        items(notifications, key = { it.id }) { n ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (n.read) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                ),
                                border = BorderStroke(1.dp, if (n.read) CharcoalOutline else ElectricGreen.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().clickable { if (!n.read) onMarkNotificationRead(n.id) }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall, color = if (n.read) MaterialTheme.colorScheme.onSurface else ElectricGreen)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(n.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                5 -> { // Legal & About
                    items(EducatorsConstants.LEGAL_SECTIONS) { section ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, CharcoalOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Gavel, contentDescription = null, tint = AcademicGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(section.title, style = MaterialTheme.typography.titleSmall, color = AcademicGold)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(section.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item {
                        EducatorsFooter()
                    }
                }
            }
        }
    }

    if (showEditProfile) {
        EditProfileDialog(
            initialName = profile?.displayName ?: fallbackName,
            initialSchool = profile?.schoolName.orEmpty(),
            initialCounty = profile?.county.orEmpty(),
            initialTsc = profile?.tscNumber.orEmpty(),
            onDismiss = { showEditProfile = false },
            onSave = { name, school, county, tsc ->
                onSaveProfile(name, school, county, tsc)
                showEditProfile = false
            }
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CharcoalOutline),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialSchool: String,
    initialCounty: String,
    initialTsc: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var school by remember { mutableStateOf(initialSchool) }
    var county by remember { mutableStateOf(initialCounty) }
    var tsc by remember { mutableStateOf(initialTsc) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Teacher Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                OutlinedTextField(value = school, onValueChange = { school = it }, label = { Text("School (optional)") }, singleLine = true)
                OutlinedTextField(value = county, onValueChange = { county = it }, label = { Text("County (optional)") }, singleLine = true)
                OutlinedTextField(value = tsc, onValueChange = { tsc = it }, label = { Text("TSC Number (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, school, county, tsc) },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = MaterialTheme.colorScheme.onPrimary)
            ) { Text("Save") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
