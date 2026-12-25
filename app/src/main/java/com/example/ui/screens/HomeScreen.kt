package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.EducatorsConstants
import com.example.data.Announcement
import com.example.data.TeachingResource
import com.example.ui.DataState
import com.example.ui.components.CircularBrandLogo
import com.example.ui.components.EducatorsFooter
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ResourceCard
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ElectricGreenContainer

@Composable
fun HomeScreen(
    displayName: String,
    resourcesState: DataState<List<TeachingResource>>,
    announcementsState: DataState<List<Announcement>>,
    savedIds: Set<String>,
    purchasedIds: Set<String>,
    onSearchSubmitted: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onExploreResources: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenOfficialDirectory: () -> Unit,
    onOpenResource: (TeachingResource) -> Unit,
    onToggleSave: (TeachingResource, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchText by remember { mutableStateOf("") }
    val resources = (resourcesState as? DataState.Success)?.data.orEmpty()
    val featured = remember(resources) { resources.filter { it.featured }.take(5) }
    val recent = remember(resources) { resources.take(5) }
    val popular = remember(resources) { resources.sortedByDescending { it.downloadCount }.take(5) }
    val announcements = (announcementsState as? DataState.Success)?.data.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Brand Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                CircularBrandLogo(size = 46.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "EDUCATORS FORUM",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Welcome, ${displayName.substringBefore(" ").ifBlank { "Educator" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricGreen
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, AcademicGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "KSh 5 / doc",
                        style = MaterialTheme.typography.labelMedium,
                        color = AcademicGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Hero Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                ElectricGreenContainer,
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.hero_headline),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.hero_subheading),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = { Text("Search schemes, Grade 4 maths, TPAD...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = ElectricGreen
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricGreen,
                            unfocusedBorderColor = CharcoalOutline,
                            focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.8f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.65f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                if (searchText.isNotBlank()) onSearchSubmitted(searchText.trim())
                                else onExploreResources()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricGreen,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("explore_resources_button")
                        ) {
                            Text(
                                text = if (searchText.isNotBlank()) "Search" else "Explore Library",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenAiAssistant,
                            border = BorderStroke(1.dp, AcademicGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_ai_hero_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = AcademicGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AI Assistant",
                                color = AcademicGold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Announcements (real Firestore announcements)
        if (announcements.isNotEmpty()) {
            item {
                val latest = announcements.first()
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)),
                    border = BorderStroke(1.dp, AcademicGold.copy(alpha = 0.45f)),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = AcademicGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = latest.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = AcademicGold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = latest.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Quick Access Categories
        item {
            SectionHeader(
                title = "Quick Access Categories",
                actionLabel = "All 30",
                onAction = onExploreResources
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(EducatorsConstants.QUICK_ACCESS_CATEGORIES) { category ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CharcoalOutline),
                        modifier = Modifier
                            .clickable { onCategorySelected(category) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Category,
                                contentDescription = null,
                                tint = ElectricGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = category,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Featured / Marketplace Resources
        item {
            SectionHeader(
                title = if (featured.isNotEmpty()) "Featured Resources" else "CBE Resource Library",
                actionLabel = "Browse All",
                onAction = onExploreResources
            )
        }

        if (resources.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.FolderOpen,
                    title = "No Uploaded Resources Yet",
                    message = "Educators Forum never populates invented KICD or TSC documents. Administrators can publish verified CBE resources from the Admin Dashboard, or use the AI Teacher Assistant to draft lesson plans right away."
                )
            }
        } else {
            val showcase = if (featured.isNotEmpty()) featured else recent
            items(showcase, key = { "showcase_${it.id}" }) { res ->
                ResourceCard(
                    resource = res,
                    saved = res.id in savedIds,
                    unlocked = res.priceKes == 0L || res.id in purchasedIds,
                    onClick = { onOpenResource(res) },
                    onToggleSave = { onToggleSave(res, res.id in savedIds) }
                )
            }
        }

        // Most Downloaded (only when resources exist)
        if (popular.any { it.downloadCount > 0L }) {
            item {
                SectionHeader(
                    title = "Most Downloaded",
                    actionLabel = "View",
                    onAction = onExploreResources
                )
            }
            items(popular.filter { it.downloadCount > 0L }.take(3), key = { "pop_${it.id}" }) { res ->
                ResourceCard(
                    resource = res,
                    saved = res.id in savedIds,
                    unlocked = res.priceKes == 0L || res.id in purchasedIds,
                    onClick = { onOpenResource(res) },
                    onToggleSave = { onToggleSave(res, res.id in savedIds) }
                )
            }
        }

        // How M-Pesa Payment Works
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, ElectricGreen.copy(alpha = 0.35f)),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "How KSh 5 M-Pesa Access Works",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PaymentStepRow(Icons.Filled.Search, "1. Find Document", "Preview metadata, grade, strand, and file format.")
                    PaymentStepRow(Icons.Filled.QrCode2, "2. Pay via M-Pesa", "Use STK Push (when server enabled) or scan the official M-Pesa QR code.")
                    PaymentStepRow(Icons.Filled.VerifiedUser, "3. Server / Admin Verification", "Documents unlock strictly after verified payment confirmation.")
                    PaymentStepRow(Icons.Filled.Payments, "4. Permanent Library Access", "Download anytime from your personal dashboard without paying again.")
                }
            }
        }

        // Official KICD & TSC Directory Preview
        item {
            SectionHeader(
                title = "Official KICD & TSC Directory",
                actionLabel = "Open All",
                onAction = onOpenOfficialDirectory
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(EducatorsConstants.OFFICIAL_SOURCES.take(4)) { source ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, CharcoalOutline),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .width(230.dp)
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(source.url))
                                context.startActivity(intent)
                            }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = source.institution,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AcademicGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open external site",
                                    tint = ElectricGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = source.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = source.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            EducatorsFooter()
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onAction) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = ElectricGreen
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = ElectricGreen,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun PaymentStepRow(icon: ImageVector, title: String, desc: String) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.padding(vertical = 6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(ElectricGreenContainer)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricGreen,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(text = desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
