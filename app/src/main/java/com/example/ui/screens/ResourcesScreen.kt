package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.EducatorsConstants
import com.example.core.OfficialSourceLink
import com.example.data.TeachingResource
import com.example.ui.DataState
import com.example.ui.ResourceFilter
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ResourceCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.InfoSky

@Composable
fun ResourcesScreen(
    resourcesState: DataState<List<TeachingResource>>,
    filter: ResourceFilter,
    savedIds: Set<String>,
    purchasedIds: Set<String>,
    initialTab: Int = 0,
    onUpdateFilter: ((ResourceFilter) -> ResourceFilter) -> Unit,
    onResetFilters: () -> Unit,
    onOpenResource: (TeachingResource) -> Unit,
    onToggleSave: (TeachingResource, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var showAdvancedFilters by remember { mutableStateOf(false) }

    val allResources = (resourcesState as? DataState.Success)?.data.orEmpty()
    val filteredResources = remember(allResources, filter) {
        val q = filter.query.trim().lowercase()
        allResources.filter { res ->
            val matchesQuery = q.isEmpty() ||
                res.title.lowercase().contains(q) ||
                res.description.lowercase().contains(q) ||
                res.grade.lowercase().contains(q) ||
                res.learningArea.lowercase().contains(q) ||
                res.category.lowercase().contains(q) ||
                (res.strand?.lowercase()?.contains(q) == true) ||
                (res.subStrand?.lowercase()?.contains(q) == true)
            val matchesLevel = filter.educationLevel == "All" || res.educationLevel == filter.educationLevel
            val matchesGrade = filter.grade == "All" || res.grade == filter.grade
            val matchesCategory = filter.category == "All" || res.category == filter.category
            val matchesLearning = filter.learningArea == "All" || res.learningArea == filter.learningArea
            val matchesTerm = filter.term == "All" || res.term == filter.term
            val matchesFile = filter.fileType == "All" || res.fileType.equals(filter.fileType, ignoreCase = true)
            val matchesPrice = when (filter.priceFilter) {
                "Free" -> res.priceKes == 0L
                "KSh 5" -> res.priceKes == 5L
                "Paid" -> res.priceKes > 0L
                else -> true
            }
            matchesQuery && matchesLevel && matchesGrade && matchesCategory &&
                matchesLearning && matchesTerm && matchesFile && matchesPrice
        }.let { list ->
            when (filter.sortBy) {
                "Most Downloaded" -> list.sortedByDescending { it.downloadCount }
                "Price Low" -> list.sortedBy { it.priceKes }
                else -> list
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "CBE Resource Library",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Kenyan Pre-primary, Primary, Junior, Senior & SNE resources",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = ElectricGreen
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Marketplace (${filteredResources.size})") },
                modifier = Modifier.testTag("tab_marketplace")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("KICD & TSC Links") },
                modifier = Modifier.testTag("tab_official_links")
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    OutlinedTextField(
                        value = filter.query,
                        onValueChange = { q -> onUpdateFilter { it.copy(query = q) } },
                        placeholder = { Text("Search title, strand, sub-strand, grade...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricGreen) },
                        trailingIcon = {
                            if (filter.query.isNotEmpty()) {
                                IconButton(onClick = { onUpdateFilter { it.copy(query = "") } }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricGreen,
                            unfocusedBorderColor = CharcoalOutline
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("resources_search_input")
                    )
                }

                // Education Level Chips
                item {
                    val levels = listOf("All") + EducatorsConstants.EDUCATION_LEVELS
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(levels) { level ->
                            FilterChip(
                                selected = filter.educationLevel == level,
                                onClick = {
                                    onUpdateFilter { it.copy(educationLevel = level, grade = "All") }
                                },
                                label = { Text(level) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = ElectricGreen
                                )
                            )
                        }
                    }
                }

                // Filter toggle + sort row
                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { showAdvancedFilters = !showAdvancedFilters }) {
                            Icon(Icons.Filled.FilterList, contentDescription = null, tint = AcademicGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (showAdvancedFilters) "Hide Filters" else "More Filters",
                                color = AcademicGold
                            )
                        }
                        if (filter != ResourceFilter()) {
                            TextButton(onClick = onResetFilters) {
                                Text("Reset All", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                if (showAdvancedFilters) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, CharcoalOutline),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                FilterChipStrip(
                                    label = "Grade",
                                    options = listOf("All") + (EducatorsConstants.GRADES_BY_LEVEL[filter.educationLevel]
                                        ?: EducatorsConstants.ALL_GRADES),
                                    selected = filter.grade,
                                    onSelect = { g -> onUpdateFilter { it.copy(grade = g) } }
                                )
                                FilterChipStrip(
                                    label = "Category (30 CBE Types)",
                                    options = listOf("All") + EducatorsConstants.RESOURCE_CATEGORIES,
                                    selected = filter.category,
                                    onSelect = { c -> onUpdateFilter { it.copy(category = c) } }
                                )
                                FilterChipStrip(
                                    label = "Term",
                                    options = listOf("All") + EducatorsConstants.TERMS,
                                    selected = filter.term,
                                    onSelect = { t -> onUpdateFilter { it.copy(term = t) } }
                                )
                                FilterChipStrip(
                                    label = "File Type",
                                    options = listOf("All") + EducatorsConstants.FILE_TYPES,
                                    selected = filter.fileType,
                                    onSelect = { f -> onUpdateFilter { it.copy(fileType = f) } }
                                )
                                FilterChipStrip(
                                    label = "Price",
                                    options = listOf("All", "Free", "KSh 5", "Paid"),
                                    selected = filter.priceFilter,
                                    onSelect = { p -> onUpdateFilter { it.copy(priceFilter = p) } }
                                )
                                FilterChipStrip(
                                    label = "Sort By",
                                    options = listOf("Newest", "Most Downloaded", "Price Low"),
                                    selected = filter.sortBy,
                                    onSelect = { s -> onUpdateFilter { it.copy(sortBy = s) } }
                                )
                            }
                        }
                    }
                }

                // Active category pill hint
                if (filter.category != "All" || filter.grade != "All") {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (filter.category != "All") StatusPill(filter.category, ElectricGreen)
                            if (filter.grade != "All") StatusPill(filter.grade, AcademicGold)
                        }
                    }
                }

                when (resourcesState) {
                    is DataState.Loading -> {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.FolderOpen,
                                title = "Loading Marketplace...",
                                message = "Connecting securely to Educators Forum Firestore repository."
                            )
                        }
                    }
                    is DataState.Error -> {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.FolderOpen,
                                title = "Could Not Load Resources",
                                message = resourcesState.message
                            )
                        }
                    }
                    is DataState.Success -> {
                        if (filteredResources.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Filled.FolderOpen,
                                    title = if (allResources.isEmpty()) "Library Awaiting Uploads" else "No Matching Resources",
                                    message = if (allResources.isEmpty()) {
                                        "No documents have been published yet. Administrators can upload verified teaching resources or import CSV metadata from the Admin Dashboard."
                                    } else {
                                        "Try clearing your search or choosing another grade/category."
                                    }
                                )
                            }
                        } else {
                            items(filteredResources, key = { it.id }) { res ->
                                ResourceCard(
                                    resource = res,
                                    saved = res.id in savedIds,
                                    unlocked = res.priceKes == 0L || res.id in purchasedIds,
                                    onClick = { onOpenResource(res) },
                                    onToggleSave = { onToggleSave(res, res.id in savedIds) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)),
                        border = BorderStroke(1.dp, AcademicGold.copy(alpha = 0.45f)),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Official Education Sources Directory",
                                style = MaterialTheme.typography.titleMedium,
                                color = AcademicGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.disclaimer_independence) + " All links open directly on the official government portals without bypassing logins or copyright restrictions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                items(EducatorsConstants.OFFICIAL_SOURCES) { source ->
                    OfficialSourceCard(source = source) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(source.url))
                        context.startActivity(intent)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipStrip(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { option ->
                FilterChip(
                    selected = selected == option,
                    onClick = { onSelect(option) },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = ElectricGreen
                    )
                )
            }
        }
    }
}

@Composable
private fun OfficialSourceCard(
    source: OfficialSourceLink,
    onOpen: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, CharcoalOutline),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(14.dp)
        ) {
            Surface(
                color = InfoSky.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Link,
                    contentDescription = null,
                    tint = InfoSky,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = source.institution, style = MaterialTheme.typography.labelSmall, color = AcademicGold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = source.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = source.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(source.level, ElectricGreen)
                    StatusPill(source.availability, InfoSky)
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open ${source.title}",
                tint = ElectricGreen,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
