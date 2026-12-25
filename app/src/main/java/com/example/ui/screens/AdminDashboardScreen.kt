package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.EducatorsConstants
import com.example.data.AuditLog
import com.example.data.ModerationReport
import com.example.data.PaymentOrder
import com.example.data.TeachingResource
import com.example.ui.DataState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.orderStatusColor
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ErrorCoral

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    adminName: String,
    resourcesState: DataState<List<TeachingResource>>,
    ordersState: DataState<List<PaymentOrder>>,
    reportsState: DataState<List<ModerationReport>>,
    auditLogsState: DataState<List<AuditLog>>,
    onBack: () -> Unit,
    onPublishResource: (TeachingResource, () -> Unit) -> Unit,
    onDeleteResource: (TeachingResource) -> Unit,
    onVerifyOrder: (PaymentOrder, Boolean, String) -> Unit,
    onPublishAnnouncement: (String, String, String, () -> Unit) -> Unit,
    onResolveReport: (String, String) -> Unit,
    onBulkImportCsv: (String, () -> Unit) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    BackHandler(onBack = onBack)

    val resources = (resourcesState as? DataState.Success)?.data.orEmpty()
    val orders = (ordersState as? DataState.Success)?.data.orEmpty()
    val reports = (reportsState as? DataState.Success)?.data.orEmpty()
    val logs = (auditLogsState as? DataState.Success)?.data.orEmpty()
    val verifiedRevenue = orders.filter { it.status == "VERIFIED" }.sumOf { it.amountKes }
    val pendingCount = orders.count { it.status == "PENDING_VERIFICATION" || it.status == "AWAITING_BACKEND" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Console", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Revenue & Operational KPIs
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                AdminKpi("Revenue", "KSh $verifiedRevenue", ElectricGreen, Modifier.weight(1f))
                AdminKpi("Pending", "$pendingCount", AcademicGold, Modifier.weight(1f))
                AdminKpi("Docs", "${resources.size}", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
            }

            val tabs = listOf("Payments ($pendingCount)", "Publish", "Manage Docs", "CSV Import", "Alerts", "Reports", "Audit")
            ScrollableTabRow(
                selectedTabIndex = tab,
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = ElectricGreen
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(selected = tab == idx, onClick = { tab = idx }, text = { Text(label) })
                }
            }

            when (tab) {
                0 -> AdminPaymentsTab(orders = orders, onVerifyOrder = onVerifyOrder)
                1 -> AdminPublishTab(adminName = adminName, onPublish = onPublishResource)
                2 -> AdminManageDocsTab(resources = resources, onDelete = onDeleteResource)
                3 -> AdminCsvImportTab(onImport = onBulkImportCsv)
                4 -> AdminAnnouncementsTab(adminName = adminName, onPublish = onPublishAnnouncement)
                5 -> AdminReportsTab(reports = reports, onResolve = onResolveReport)
                6 -> AdminAuditTab(logs = logs)
            }
        }
    }
}

@Composable
private fun AdminKpi(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, CharcoalOutline),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(10.dp)) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminPaymentsTab(orders: List<PaymentOrder>, onVerifyOrder: (PaymentOrder, Boolean, String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (orders.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.ReceiptLong,
                    title = "No M-Pesa Orders Yet",
                    message = "Manual QR submissions and STK Push orders appear here for secure administrator verification."
                )
            }
        } else {
            items(orders, key = { it.id }) { order ->
                val actionable = order.status == "PENDING_VERIFICATION" || order.status == "AWAITING_BACKEND"
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, orderStatusColor(order.status).copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(order.orderRef, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                            StatusPill(order.status.replace('_', ' '), orderStatusColor(order.status))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(order.resourceTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text("Buyer: ${order.userEmail}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "Amount: KSh ${order.amountKes} · Code/Phone: ${order.mpesaCode ?: order.phoneNumber ?: "N/A"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AcademicGold
                        )
                        if (actionable) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { onVerifyOrder(order, true, "Verified by administrator.") },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = MaterialTheme.colorScheme.onPrimary),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Approve & Unlock")
                                }
                                OutlinedButton(
                                    onClick = { onVerifyOrder(order, false, "Transaction could not be confirmed.") },
                                    border = BorderStroke(1.dp, ErrorCoral),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, tint = ErrorCoral, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reject", color = ErrorCoral)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPublishTab(adminName: String, onPublish: (TeachingResource, () -> Unit) -> Unit) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("Primary") }
    var grade by remember { mutableStateOf("Grade 4") }
    var learningArea by remember { mutableStateOf("Mathematics") }
    var category by remember { mutableStateOf("Schemes of work") }
    var strand by remember { mutableStateOf("") }
    var subStrand by remember { mutableStateOf("") }
    var term by remember { mutableStateOf("Term 1") }
    var fileType by remember { mutableStateOf("PDF") }
    var fileSize by remember { mutableStateOf("350 KB") }
    var priceText by remember { mutableStateOf("5") }
    var downloadUrl by remember { mutableStateOf("") }
    var previewText by remember { mutableStateOf("") }
    var featured by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Resource Title") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_res_title"))
        }
        item {
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth().testTag("admin_res_desc"))
        }
        item {
            AdminChipRow("Level", EducatorsConstants.EDUCATION_LEVELS, level) {
                level = it
                grade = EducatorsConstants.GRADES_BY_LEVEL[it]?.firstOrNull() ?: "Grade 4"
            }
        }
        item {
            AdminChipRow("Grade", EducatorsConstants.GRADES_BY_LEVEL[level] ?: EducatorsConstants.ALL_GRADES, grade) { grade = it }
        }
        item {
            AdminChipRow("Learning Area", EducatorsConstants.LEARNING_AREAS, learningArea) { learningArea = it }
        }
        item {
            AdminChipRow("Category", EducatorsConstants.RESOURCE_CATEGORIES, category) { category = it }
        }
        item {
            AdminChipRow("Term", EducatorsConstants.TERMS, term) { term = it }
        }
        item {
            AdminChipRow("File Type", EducatorsConstants.FILE_TYPES, fileType) { fileType = it }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = strand, onValueChange = { strand = it }, label = { Text("Strand") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = subStrand, onValueChange = { subStrand = it }, label = { Text("Sub-strand") }, singleLine = true, modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter(Char::isDigit) },
                    label = { Text("Price (KSh)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(value = fileSize, onValueChange = { fileSize = it }, label = { Text("File Size") }, singleLine = true, modifier = Modifier.weight(1f))
            }
        }
        item {
            OutlinedTextField(value = downloadUrl, onValueChange = { downloadUrl = it }, label = { Text("External/Storage Download URL (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = previewText, onValueChange = { previewText = it }, label = { Text("Inline Preview Text (optional)") }, minLines = 3, maxLines = 6, modifier = Modifier.fillMaxWidth())
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = featured, onCheckedChange = { featured = it })
                Text("Mark as Featured on Homepage", style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Button(
                onClick = {
                    onPublish(
                        TeachingResource(
                            title = title,
                            description = desc,
                            educationLevel = level,
                            grade = grade,
                            learningArea = learningArea,
                            strand = strand.ifBlank { null },
                            subStrand = subStrand.ifBlank { null },
                            term = term,
                            academicYear = "2026",
                            category = category,
                            author = adminName.ifBlank { "Educators Forum" },
                            copyrightLicence = "Educators Forum Single-Teacher Licence",
                            fileType = fileType,
                            fileSize = fileSize.ifBlank { "250 KB" },
                            priceKes = priceText.toLongOrNull() ?: 5L,
                            verificationStatus = "VERIFIED",
                            featured = featured,
                            downloadUrl = downloadUrl.ifBlank { null },
                            previewText = previewText.ifBlank { null },
                            version = "1.0"
                        )
                    ) {
                        title = ""
                        desc = ""
                        previewText = ""
                        downloadUrl = ""
                    }
                },
                enabled = title.trim().length >= 2 && desc.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = MaterialTheme.colorScheme.onPrimary),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_publish_resource_button")
            ) {
                Icon(Icons.Filled.UploadFile, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publish Resource")
            }
        }
    }
}

@Composable
private fun AdminManageDocsTab(resources: List<TeachingResource>, onDelete: (TeachingResource) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (resources.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.UploadFile,
                    title = "No Documents Published",
                    message = "Use the Publish or CSV Import tab to add verified CBE documents."
                )
            }
        } else {
            items(resources, key = { it.id }) { res ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, CharcoalOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp).fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(res.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("${res.grade} · ${res.category} · KSh ${res.priceKes} · ${res.downloadCount} dl", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDelete(res) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete resource", tint = ErrorCoral)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCsvImportTab(onImport: (String, () -> Unit) -> Unit) {
    var csv by remember { mutableStateOf("") }
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text("Bulk CSV Metadata Import", style = MaterialTheme.typography.titleMedium, color = AcademicGold)
        Text(
            "One resource per line: title,educationLevel,grade,learningArea,category,term,fileType,priceKes",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = csv,
            onValueChange = { csv = it },
            placeholder = { Text("Grade 5 Science Revision,Primary,Grade 5,Science and Technology,Revision papers,Term 2,PDF,5") },
            minLines = 6,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onImport(csv) { csv = "" } },
            enabled = csv.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = MaterialTheme.colorScheme.onPrimary),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text("Import CSV Rows") }
    }
}

@Composable
private fun AdminAnnouncementsTab(adminName: String, onPublish: (String, String, String, () -> Unit) -> Unit) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text("Publish Platform Announcement", style = MaterialTheme.typography.titleMedium, color = AcademicGold)
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Announcement Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { onPublish(title, message, adminName) { title = ""; message = "" } },
            enabled = title.trim().length >= 2 && message.trim().length >= 2,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = MaterialTheme.colorScheme.onPrimary),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(Icons.Filled.Campaign, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Broadcast Announcement")
        }
    }
}

@Composable
private fun AdminReportsTab(reports: List<ModerationReport>, onResolve: (String, String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (reports.isEmpty()) {
            item {
                EmptyStateCard(Icons.Filled.Report, "No Moderation Reports", "Flagged community posts will appear here.")
            }
        } else {
            items(reports, key = { it.id }) { r ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, CharcoalOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Post: ${r.postId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            StatusPill(r.status, if (r.status == "OPEN") AcademicGold else ElectricGreen)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(r.reason, style = MaterialTheme.typography.bodyMedium)
                        if (r.status == "OPEN") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onResolve(r.id, "RESOLVED") }) { Text("Resolve") }
                                OutlinedButton(onClick = { onResolve(r.id, "DISMISSED") }) { Text("Dismiss") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAuditTab(logs: List<AuditLog>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (logs.isEmpty()) {
            item {
                EmptyStateCard(Icons.Filled.History, "No Audit Logs", "Admin actions are recorded immutably here.")
            }
        } else {
            items(logs, key = { it.id }) { log ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, CharcoalOutline),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${log.action} · ${log.targetType}", style = MaterialTheme.typography.labelMedium, color = AcademicGold)
                        Text(log.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        Text("By ${log.actorEmail}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminChipRow(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(options) { opt ->
                FilterChip(selected = selected == opt, onClick = { onSelect(opt) }, label = { Text(opt) })
            }
        }
    }
}
