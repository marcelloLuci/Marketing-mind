package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AssetCategory
import com.example.data.model.CopyFormat
import com.example.data.model.CopyFramework
import com.example.data.model.CopyRefinement
import com.example.data.model.TONE_OPTIONS
import com.example.ui.components.AiPreviewBanner
import com.example.ui.components.GeneratingCard
import com.example.ui.components.ModuleHeaderHero
import com.example.ui.components.OutputActionBar
import com.example.ui.components.StudioSectionCard
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.shareMarkdownText
import com.example.ui.state.StudioUiState
import com.example.ui.theme.VioletSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CopyStudioScreen(
    uiState: StudioUiState,
    onSelectFramework: (CopyFramework) -> Unit,
    onSelectFormat: (CopyFormat) -> Unit,
    onUpdateExtraContext: (String) -> Unit,
    onUpdateCopyText: (String) -> Unit,
    onGenerateCopy: () -> Unit,
    onRefineCopy: (CopyRefinement, String?) -> Unit,
    onSaveToVault: (AssetCategory, String, String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val project = uiState.activeProject
    var showToneDialog by remember { mutableStateOf(false) }

    if (showToneDialog) {
        AlertDialog(
            onDismissRequest = { showToneDialog = false },
            title = { Text("Escolha o novo tom de voz") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TONE_OPTIONS.forEach { tone ->
                        OutlinedButton(
                            onClick = {
                                showToneDialog = false
                                onRefineCopy(CopyRefinement.CHANGE_TONE, tone)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(tone)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showToneDialog = false }) {
                    Text("Fechar")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ModuleHeaderHero(
                title = "Estúdio de Copywriting",
                subtitle = "Combine frameworks clássicos e formatos de alta conversão com um editor interativo pronto para refinar.",
                badgeText = "MÓDULO 04 • COPY & PERSUASÃO"
            )

            if (uiState.isPlaceholderAi) {
                AiPreviewBanner(compact = true)
            }

            if (project != null) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val splitLayout = maxWidth >= 780.dp

                    val configPane: @Composable (Modifier) -> Unit = { mod ->
                        StudioSectionCard(
                            modifier = mod,
                            title = "Briefing da Peça",
                            subtitle = "Framework + Formato + Foco opcional",
                            icon = Icons.Outlined.EditNote,
                            iconTint = VioletSecondary
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Framework Persuasivo",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    CopyFramework.entries.forEach { framework ->
                                        FilterChip(
                                            selected = uiState.selectedFramework == framework,
                                            onClick = { onSelectFramework(framework) },
                                            label = { Text(framework.label) },
                                            modifier = Modifier.testTag("framework_chip_${framework.name.lowercase()}")
                                        )
                                    }
                                }
                                Text(
                                    text = uiState.selectedFramework.hint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Formato de Entrega",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    CopyFormat.entries.forEach { format ->
                                        FilterChip(
                                            selected = uiState.selectedFormat == format,
                                            onClick = { onSelectFormat(format) },
                                            label = { Text(format.label) },
                                            modifier = Modifier.testTag("format_chip_${format.name.lowercase()}")
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = uiState.copyExtraContext,
                                onValueChange = onUpdateExtraContext,
                                label = { Text("Foco / Oferta / Bônus (opcional)") },
                                placeholder = { Text("Ex: enfatizar garantia de 14 dias e vaga limitada") },
                                minLines = 2,
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = onGenerateCopy,
                                enabled = !uiState.isGeneratingCopy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("generate_copy_button"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 14.dp)
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Gerar Copy Persuasiva")
                            }
                        }
                    }

                    val editorPane: @Composable (Modifier) -> Unit = { mod ->
                        val copyText = uiState.outputs.copyText
                        val wordCount = if (copyText.isBlank()) 0 else copyText.trim().split(Regex("\\s+")).size
                        val title = uiState.outputs.copyTitle.ifBlank { "${uiState.selectedFormat.label} — ${uiState.selectedFramework.label}" }

                        Column(
                            modifier = mod,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (uiState.isGeneratingCopy) {
                                GeneratingCard("Escrevendo sua copy com o framework ${uiState.selectedFramework.label}...")
                            }

                            StudioSectionCard(
                                title = "Editor de Copy",
                                subtitle = "$wordCount palavras • ${copyText.length} caracteres",
                                headerTrailing = if (uiState.isRefiningCopy) {
                                    { CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp) }
                                } else null
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        border = BorderStroke(1.dp, VioletSecondary.copy(alpha = 0.25f)),
                                        onClick = { onRefineCopy(CopyRefinement.MORE_PERSUASIVE, null) },
                                        enabled = !uiState.isRefiningCopy && copyText.isNotBlank(),
                                        modifier = Modifier.testTag("refine_persuasive_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(Icons.Outlined.Bolt, null, tint = VioletSecondary, modifier = Modifier.size(15.dp))
                                            Text("Mais persuasivo", style = MaterialTheme.typography.labelMedium, color = VioletSecondary, fontWeight = FontWeight.SemiBold)
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        onClick = { onRefineCopy(CopyRefinement.SHORTEN, null) },
                                        enabled = !uiState.isRefiningCopy && copyText.isNotBlank(),
                                        modifier = Modifier.testTag("refine_shorten_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(Icons.Outlined.Compress, null, modifier = Modifier.size(15.dp))
                                            Text("Encurtar", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        onClick = { showToneDialog = true },
                                        enabled = !uiState.isRefiningCopy && copyText.isNotBlank(),
                                        modifier = Modifier.testTag("refine_tone_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(Icons.Outlined.RecordVoiceOver, null, modifier = Modifier.size(15.dp))
                                            Text("Mudar tom", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = copyText,
                                    onValueChange = onUpdateCopyText,
                                    placeholder = { Text("Gere uma copy com o painel ao lado ou comece a escrever aqui...") },
                                    minLines = 11,
                                    maxLines = 24,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("copy_editor_input")
                                )

                                OutputActionBar(
                                    onCopy = {
                                        if (copyText.isNotBlank()) {
                                            copyTextToClipboard(context, title, copyText)
                                            onNotify("Copy copiada!")
                                        }
                                    },
                                    onSave = {
                                        if (copyText.isNotBlank()) {
                                            onSaveToVault(AssetCategory.COPY, "$title — ${project.name}", copyText)
                                        } else {
                                            onNotify("Escreva ou gere uma copy antes de salvar.")
                                        }
                                    },
                                    onShare = {
                                        if (copyText.isNotBlank()) {
                                            shareMarkdownText(context, title, copyText)
                                        }
                                    },
                                    copyTag = "copy_studio_copy_button",
                                    saveTag = "copy_studio_save_button"
                                )
                            }
                        }
                    }

                    if (splitLayout) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            configPane(Modifier.weight(0.42f))
                            editorPane(Modifier.weight(0.58f))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            configPane(Modifier.fillMaxWidth())
                            editorPane(Modifier.fillMaxWidth())
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
