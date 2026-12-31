package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AssetCategory
import com.example.data.model.SavedAssetEntity
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyOutputState
import com.example.ui.components.ModuleHeaderHero
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.shareMarkdownText
import com.example.ui.state.StudioUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    uiState: StudioUiState,
    onUpdateQuery: (String) -> Unit,
    onSelectCategory: (AssetCategory?) -> Unit,
    onToggleActiveProjectOnly: () -> Unit,
    onUpdateAsset: (SavedAssetEntity) -> Unit,
    onDeleteAsset: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var inspectingAsset by remember { mutableStateOf<SavedAssetEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<SavedAssetEntity?>(null) }
    var pendingExportContent by remember { mutableStateOf<Pair<String, String>?>(null) }

    val exportMarkdownLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        val payload = pendingExportContent
        if (uri != null && payload != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(payload.second.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onNotify("Arquivo exportado em Markdown!")
            }.onFailure {
                onNotify("Não foi possível exportar o arquivo.")
            }
        }
        pendingExportContent = null
    }

    val exportTxtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val payload = pendingExportContent
        if (uri != null && payload != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(payload.second.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onNotify("Arquivo exportado em TXT!")
            }.onFailure {
                onNotify("Não foi possível exportar o arquivo.")
            }
        }
        pendingExportContent = null
    }

    if (pendingDelete != null) {
        val target = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Excluir ativo?") },
            text = { Text("\"${target.title}\" será removido permanentemente do seu Cofre local.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAsset(target.id)
                        if (inspectingAsset?.id == target.id) inspectingAsset = null
                        pendingDelete = null
                    }
                ) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (inspectingAsset != null) {
        val asset = inspectingAsset!!
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var editTitle by remember(asset.id) { mutableStateOf(asset.title) }
        var editContent by remember(asset.id) { mutableStateOf(asset.content) }

        ModalBottomSheet(
            onDismissRequest = { inspectingAsset = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryBadge(asset.category)
                        Text(
                            text = asset.projectName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { inspectingAsset = null }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Fechar")
                    }
                }

                OutlinedTextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    label = { Text("Título do ativo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = editContent,
                    onValueChange = { editContent = it },
                    label = { Text("Conteúdo (editável)") },
                    minLines = 8,
                    maxLines = 18,
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            copyTextToClipboard(context, editTitle, editContent)
                            onNotify("Ativo copiado!")
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.ContentCopy, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Copiar")
                    }

                    OutlinedButton(
                        onClick = {
                            val fileName = editTitle.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "ativo" }
                            pendingExportContent = fileName to editContent
                            exportMarkdownLauncher.launch("$fileName.md")
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.Download, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Exportar .MD")
                    }

                    OutlinedButton(
                        onClick = {
                            val fileName = editTitle.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "ativo" }
                            pendingExportContent = fileName to editContent
                            exportTxtLauncher.launch("$fileName.txt")
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.Download, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Exportar .TXT")
                    }

                    OutlinedButton(
                        onClick = { shareMarkdownText(context, editTitle, editContent) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.Share, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Compartilhar")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { pendingDelete = asset },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 13.dp, horizontal = 14.dp)
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error)
                    }
                    Button(
                        onClick = {
                            onUpdateAsset(
                                asset.copy(
                                    title = editTitle.trim().ifBlank { asset.title },
                                    content = editContent.trim()
                                )
                            )
                            inspectingAsset = null
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 13.dp)
                    ) {
                        Text("Salvar Edição")
                    }
                }
            }
        }
    }

    val filtered = uiState.filteredAssets
    val dateFormat = remember { SimpleDateFormat("dd/MM/yy • HH:mm", Locale.forLanguageTag("pt-BR")) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 920.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ModuleHeaderHero(
                    title = "Cofre de Ativos Salvos",
                    subtitle = "${uiState.savedAssets.size} ativo(s) salvo(s) localmente • pesquise, edite e exporte em Markdown ou TXT.",
                    badgeText = "MÓDULO 06 • BIBLIOTECA ESTRATÉGICA"
                )

                OutlinedTextField(
                    value = uiState.vaultQuery,
                    onValueChange = onUpdateQuery,
                    placeholder = { Text("Buscar por título, conteúdo ou projeto...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.vaultQuery.isNotEmpty()) {
                            IconButton(onClick = { onUpdateQuery("") }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Limpar busca")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_search_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = uiState.vaultCategoryFilter == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("Todos") }
                    )
                    AssetCategory.entries.forEach { category ->
                        FilterChip(
                            selected = uiState.vaultCategoryFilter == category,
                            onClick = {
                                onSelectCategory(if (uiState.vaultCategoryFilter == category) null else category)
                            },
                            label = { Text(category.label) },
                            modifier = Modifier.testTag("vault_filter_${category.name.lowercase()}")
                        )
                    }
                    FilterChip(
                        selected = uiState.vaultOnlyActiveProject,
                        onClick = onToggleActiveProjectOnly,
                        label = { Text("Só projeto ativo") }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                BoxWrapperMax {
                    EmptyOutputState(
                        title = "Nenhum ativo encontrado",
                        description = if (uiState.savedAssets.isEmpty()) {
                            "Salve saídas dos módulos de ICP, Mercado, Funil, Copy ou Social para construir sua biblioteca."
                        } else {
                            "Tente ajustar a busca ou limpar os filtros de categoria."
                        },
                        icon = Icons.Outlined.Inventory2
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { asset ->
                BoxWrapperMax {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { inspectingAsset = asset }
                            .testTag("vault_asset_${asset.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CategoryBadge(asset.category)
                                    Text(
                                        text = asset.projectName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = dateFormat.format(Date(asset.updatedAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = asset.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = asset.content.replace(Regex("[#*]"), "").trim(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        copyTextToClipboard(context, asset.title, asset.content)
                                        onNotify("Copiado!")
                                    }
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Copiar", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { shareMarkdownText(context, asset.title, asset.content) }
                                ) {
                                    Icon(Icons.Outlined.Share, contentDescription = "Exportar / Compartilhar", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { pendingDelete = asset }) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = "Excluir ativo",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun BoxWrapperMax(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 920.dp)
    ) {
        content()
    }
}
