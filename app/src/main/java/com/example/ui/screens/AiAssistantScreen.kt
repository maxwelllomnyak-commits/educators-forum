package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.AiGeneratorRequest
import com.example.ui.AiUiState
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.ElectricGreen

@Composable
fun AiAssistantScreen(
    aiState: AiUiState,
    editableDraft: String,
    onDraftEdited: (String) -> Unit,
    onGenerate: (AiGeneratorRequest) -> Unit,
    onSaveDraft: (toolType: String, grade: String, learningArea: String, strand: String, subStrand: String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTool by remember { mutableStateOf(EducatorsConstants.AI_TOOLS.first()) }
    var selectedLevel by remember { mutableStateOf("Primary") }
    var selectedGrade by remember { mutableStateOf("Grade 4") }
    var selectedLearningArea by remember { mutableStateOf("Mathematics") }
    var selectedTerm by remember { mutableStateOf("Term 1") }
    var strand by remember { mutableStateOf("") }
    var subStrand by remember { mutableStateOf("") }
    var outcomes by remember { mutableStateOf("") }
    var extraNotes by remember { mutableStateOf("") }

    val isGenerating = aiState is AiUiState.Loading || aiState is AiUiState.Streaming

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = AcademicGold, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("AI Teacher Assistant", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text("CBE schemes, lesson plans, rubrics & assessments", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Mandatory AI-assisted draft warning
        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, AcademicGold.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(12.dp)) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = AcademicGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.ai_draft_warning),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Tool Picker
        item {
            Text("1. Select Document Type", style = MaterialTheme.typography.titleSmall, color = ElectricGreen)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EducatorsConstants.AI_TOOLS) { tool ->
                    FilterChip(
                        selected = selectedTool == tool,
                        onClick = { selectedTool = tool },
                        label = { Text(tool) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = ElectricGreen
                        )
                    )
                }
            }
        }

        // Curriculum Parameters Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, CharcoalOutline),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text("2. CBE Curriculum Context", style = MaterialTheme.typography.titleSmall, color = AcademicGold)

                    ChipSelector(
                        label = "Education Level",
                        options = EducatorsConstants.EDUCATION_LEVELS,
                        selected = selectedLevel,
                        onSelect = { lvl ->
                            selectedLevel = lvl
                            selectedGrade = EducatorsConstants.GRADES_BY_LEVEL[lvl]?.firstOrNull() ?: "Grade 4"
                        }
                    )
                    ChipSelector(
                        label = "Grade",
                        options = EducatorsConstants.GRADES_BY_LEVEL[selectedLevel] ?: EducatorsConstants.ALL_GRADES,
                        selected = selectedGrade,
                        onSelect = { selectedGrade = it }
                    )
                    ChipSelector(
                        label = "Learning Area",
                        options = EducatorsConstants.LEARNING_AREAS,
                        selected = selectedLearningArea,
                        onSelect = { selectedLearningArea = it }
                    )
                    ChipSelector(
                        label = "Term",
                        options = EducatorsConstants.TERMS,
                        selected = selectedTerm,
                        onSelect = { selectedTerm = it }
                    )

                    OutlinedTextField(
                        value = strand,
                        onValueChange = { strand = it },
                        label = { Text("Strand (e.g. Numbers)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("ai_strand_input")
                    )
                    OutlinedTextField(
                        value = subStrand,
                        onValueChange = { subStrand = it },
                        label = { Text("Sub-strand (e.g. Fractions)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("ai_substrand_input")
                    )
                    OutlinedTextField(
                        value = outcomes,
                        onValueChange = { outcomes = it },
                        label = { Text("Specific Learning Outcomes") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("ai_outcomes_input")
                    )
                    OutlinedTextField(
                        value = extraNotes,
                        onValueChange = { extraNotes = it },
                        label = { Text("Additional notes (no learner personal info)") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onGenerate(
                                AiGeneratorRequest(
                                    toolType = selectedTool,
                                    educationLevel = selectedLevel,
                                    grade = selectedGrade,
                                    learningArea = selectedLearningArea,
                                    strand = strand,
                                    subStrand = subStrand,
                                    term = selectedTerm,
                                    outcomes = outcomes,
                                    extraNotes = extraNotes
                                )
                            )
                        },
                        enabled = !isGenerating,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = MaterialTheme.colorScheme.onPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ai_generate_button")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(if (aiState is AiUiState.Streaming) "Streaming draft..." else "Generating draft...")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate $selectedTool Draft")
                        }
                    }
                }
            }
        }

        if (aiState is AiUiState.Error) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = aiState.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        if (editableDraft.isNotBlank() || aiState is AiUiState.Streaming || aiState is AiUiState.Success) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, ElectricGreen.copy(alpha = 0.45f)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Editable AI-Assisted Draft",
                            style = MaterialTheme.typography.titleMedium,
                            color = ElectricGreen
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editableDraft,
                            onValueChange = onDraftEdited,
                            minLines = 10,
                            maxLines = 26,
                            textStyle = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_draft_editor")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    onSaveDraft(selectedTool, selectedGrade, selectedLearningArea, strand, subStrand)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = MaterialTheme.colorScheme.onPrimary),
                                modifier = Modifier.weight(1f).testTag("ai_save_draft_button")
                            ) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save")
                            }
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Educators Forum AI Draft", editableDraft))
                                    onNotify("Draft copied to clipboard.")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy")
                            }
                            OutlinedButton(
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "$selectedGrade $selectedLearningArea $selectedTool (AI Draft)")
                                        putExtra(Intent.EXTRA_TEXT, editableDraft)
                                    }
                                    context.startActivity(Intent.createChooser(share, "Export AI Draft"))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipSelector(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { opt ->
                FilterChip(
                    selected = selected == opt,
                    onClick = { onSelect(opt) },
                    label = { Text(opt) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = AcademicGold
                    )
                )
            }
        }
    }
}
