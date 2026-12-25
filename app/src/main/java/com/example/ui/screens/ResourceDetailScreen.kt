package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PaymentOrder
import com.example.data.TeachingResource
import com.example.ui.components.PriceBadge
import com.example.ui.components.ResourceCard
import com.example.ui.components.StatusPill
import com.example.ui.components.VerificationRow
import com.example.ui.components.fileTypeIcon
import com.example.ui.components.fileTypeTint
import com.example.ui.components.orderStatusColor
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ElectricGreenContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourceDetailScreen(
    resource: TeachingResource,
    saved: Boolean,
    unlocked: Boolean,
    savedIds: Set<String>,
    purchasedIds: Set<String>,
    relatedResources: List<TeachingResource>,
    existingOrder: PaymentOrder?,
    onBack: () -> Unit,
    onToggleSave: (TeachingResource, Boolean) -> Unit,
    onOpenRelated: (TeachingResource) -> Unit,
    onDownloadClick: (TeachingResource) -> Unit,
    onSubmitManualQr: (String, (String) -> Unit) -> Unit,
    onSubmitStkPush: (String, (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var showPaymentSheet by remember { mutableStateOf(false) }
    var currentPage by remember { mutableIntStateOf(1) }

    BackHandler(onBack = onBack)

    val pages = remember(resource.previewText) {
        val text = resource.previewText.orEmpty().trim()
        if (text.isEmpty()) emptyList()
        else text.chunked(700)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Document Viewer", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("viewer_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onToggleSave(resource, saved) }) {
                        Icon(
                            imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(if (saved) R.string.cd_saved else R.string.cd_save),
                            tint = if (saved) AcademicGold else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Document Header Card
            item {
                val tint = fileTypeTint(resource.fileType)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, CharcoalOutline),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(tint.copy(alpha = 0.14f))
                            ) {
                                Icon(
                                    imageVector = fileTypeIcon(resource.fileType),
                                    contentDescription = resource.fileType,
                                    tint = tint,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill(resource.fileType, tint)
                                    if (resource.verificationStatus == "VERIFIED") {
                                        Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = ElectricGreen, modifier = Modifier.size(16.dp))
                                        Text("Verified", style = MaterialTheme.typography.labelSmall, color = ElectricGreen)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                PriceBadge(priceKes = resource.priceKes, unlocked = unlocked)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = resource.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = resource.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Existing order status banner
                        existingOrder?.let { order ->
                            Surface(
                                color = orderStatusColor(order.status).copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, orderStatusColor(order.status).copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Order ${order.orderRef}: ${order.status.replace('_', ' ')}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = orderStatusColor(order.status),
                                        fontWeight = FontWeight.Bold
                                    )
                                    order.mpesaCode?.let {
                                        Text("M-Pesa Code: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                    order.adminNote?.let {
                                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Primary CTA Button
                        if (unlocked) {
                            Button(
                                onClick = {
                                    onDownloadClick(resource)
                                    if (!resource.downloadUrl.isNullOrBlank()) {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(resource.downloadUrl)))
                                    } else {
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, resource.title)
                                            putExtra(Intent.EXTRA_TEXT, resource.previewText ?: resource.description)
                                        }
                                        context.startActivity(Intent.createChooser(share, "Save or Share Document"))
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricGreen,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("download_document_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("DOWNLOAD DOCUMENT", style = MaterialTheme.typography.titleMedium)
                            }
                        } else {
                            Button(
                                onClick = { showPaymentSheet = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricGreen,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("buy_document_button")
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("BUY DOCUMENT – KSh ${resource.priceKes}", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }

            // Document Preview Reader
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, CharcoalOutline),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Document Preview", style = MaterialTheme.typography.titleMedium, color = AcademicGold)
                            if (pages.isNotEmpty()) {
                                Text(
                                    "Page $currentPage of ${pages.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (pages.isNotEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CharcoalOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = pages[currentPage - 1],
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                            if (pages.size > 1) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedButton(
                                        onClick = { if (currentPage > 1) currentPage-- },
                                        enabled = currentPage > 1
                                    ) { Text("Previous") }
                                    OutlinedButton(
                                        onClick = { if (currentPage < pages.size) currentPage++ },
                                        enabled = currentPage < pages.size
                                    ) { Text("Next Page") }
                                }
                            }
                        } else {
                            Text(
                                text = "This ${resource.fileType} (${resource.fileSize}) file does not have an inline text preview. ${if (unlocked) "Tap Download Document above to open or save it." else "Complete verified KSh ${resource.priceKes} M-Pesa payment to unlock secure download."}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Full Metadata Table
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, CharcoalOutline),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Resource Metadata", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(10.dp))
                        MetadataRow("Education Level", resource.educationLevel)
                        MetadataRow("Grade", resource.grade)
                        MetadataRow("Learning Area", resource.learningArea)
                        if (!resource.strand.isNullOrBlank()) MetadataRow("Strand", resource.strand)
                        if (!resource.subStrand.isNullOrBlank()) MetadataRow("Sub-strand", resource.subStrand)
                        MetadataRow("Term / Year", "${resource.term} · ${resource.academicYear}")
                        MetadataRow("Category", resource.category)
                        MetadataRow("Author", resource.author)
                        MetadataRow("Licence", resource.copyrightLicence)
                        MetadataRow("Version", resource.version)
                        MetadataRow("File Info", "${resource.fileType} · ${resource.fileSize}")
                        MetadataRow("Downloads", "${resource.downloadCount}")
                    }
                }
            }

            if (relatedResources.isNotEmpty()) {
                item {
                    Text("Related Resources", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                }
                items(relatedResources, key = { "rel_${it.id}" }) { rel ->
                    ResourceCard(
                        resource = rel,
                        saved = rel.id in savedIds,
                        unlocked = rel.priceKes == 0L || rel.id in purchasedIds,
                        onClick = { onOpenRelated(rel) },
                        onToggleSave = { onToggleSave(rel, rel.id in savedIds) }
                    )
                }
            }
        }
    }

    if (showPaymentSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPaymentSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            MpesaPaymentSheetContent(
                resource = resource,
                onSubmitManualQr = { code ->
                    onSubmitManualQr(code) { showPaymentSheet = false }
                },
                onSubmitStkPush = { phone ->
                    onSubmitStkPush(phone) { showPaymentSheet = false }
                }
            )
        }
    }
}

@Composable
private fun MpesaPaymentSheetContent(
    resource: TeachingResource,
    onSubmitManualQr: (String) -> Unit,
    onSubmitStkPush: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var phoneInput by remember { mutableStateOf("") }
    var mpesaCodeInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = "M-Pesa Payment — KSh ${resource.priceKes}.00",
            style = MaterialTheme.typography.headlineMedium,
            color = ElectricGreen
        )
        Text(
            text = resource.title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        PrimaryTabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(
                selected = tab == 0,
                onClick = { tab = 0 },
                icon = { Icon(Icons.Filled.QrCode2, contentDescription = null) },
                text = { Text("M-Pesa QR") },
                modifier = Modifier.testTag("payment_tab_qr")
            )
            Tab(
                selected = tab == 1,
                onClick = { tab = 1 },
                icon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
                text = { Text("STK Push") },
                modifier = Modifier.testTag("payment_tab_stk")
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (tab == 0) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, ElectricGreen.copy(alpha = 0.7f)),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(210.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mpesa_qr),
                        contentDescription = stringResource(R.string.cd_mpesa_qr),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .aspectRatio(1f)
                            .padding(8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Scan with M-Pesa app, pay exactly KSh ${resource.priceKes}, then enter your confirmation code below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = mpesaCodeInput,
                    onValueChange = { mpesaCodeInput = it.uppercase() },
                    label = { Text("M-Pesa Transaction Code (e.g. SJK4X9P2LM)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mpesa_code_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onSubmitManualQr(mpesaCodeInput) },
                    enabled = mpesaCodeInput.trim().length >= 6,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = MaterialTheme.colorScheme.onPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_manual_qr_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit for Verification")
                }
                Spacer(modifier = Modifier.height(8.dp))
                VerificationRow("Manual QR orders remain PENDING until verified by an admin.")
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = ElectricGreenContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ElectricGreen.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "STK Push uses Safaricom Daraja via your secure backend server. Consumer keys and passkeys are never stored inside this app. Orders remain AWAITING_BACKEND until your server callback verifies payment.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    label = { Text("Safaricom Phone (e.g. 0712345678)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stk_phone_input")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onSubmitStkPush(phoneInput) },
                    enabled = phoneInput.filter { it.isDigit() }.length >= 9,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = MaterialTheme.colorScheme.onPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_stk_order_button")
                ) {
                    Text("Create KSh ${resource.priceKes} STK Order")
                }
            }
        }
    }
}

@Composable
private fun MetadataRow(label: String, value: String) {
    Column {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.42f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.58f)
            )
        }
        HorizontalDivider(color = CharcoalOutline)
    }
}
