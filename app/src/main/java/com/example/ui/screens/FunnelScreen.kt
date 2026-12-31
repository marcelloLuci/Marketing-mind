package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AssetCategory
import com.example.data.model.FunnelStage
import com.example.data.model.FunnelType
import com.example.ui.components.AiPreviewBanner
import com.example.ui.components.AnimatedResultContainer
import com.example.ui.components.EmptyOutputState
import com.example.ui.components.GeneratingCard
import com.example.ui.components.ModuleHeaderHero
import com.example.ui.components.OutputActionBar
import com.example.ui.components.StudioSectionCard
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.shareMarkdownText
import com.example.ui.state.StudioUiState
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.VioletSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FunnelScreen(
    uiState: StudioUiState,
    onSelectFunnelType: (FunnelType) -> Unit,
    onGenerateFunnel: () -> Unit,
    onSaveToVault: (AssetCategory, String, String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val project = uiState.activeProject

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 920.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ModuleHeaderHero(
                title = "Arquiteto de Funil de Vendas",
                subtitle = "Escolha o modelo ideal e gere a jornada completa: Topo, Meio, Fundo e Pós-venda com ofertas e KPIs.",
                badgeText = "MÓDULO 03 • ARQUITETURA DE CONVERSÃO"
            )

            if (uiState.isPlaceholderAi) {
                AiPreviewBanner(compact = true)
            }

            if (project != null) {
                StudioSectionCard(
                    title = "Selecione o tipo de funil",
                    subtitle = uiState.selectedFunnelType.summary,
                    icon = Icons.Outlined.AccountTree,
                    iconTint = EmeraldAccent
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FunnelType.entries.forEach { type ->
                            FilterChip(
                                selected = uiState.selectedFunnelType == type,
                                onClick = { onSelectFunnelType(type) },
                                label = { Text(type.label) },
                                modifier = Modifier.testTag("funnel_chip_${type.name.lowercase()}")
                            )
                        }
                    }

                    Button(
                        onClick = onGenerateFunnel,
                        enabled = !uiState.isGeneratingFunnel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_funnel_button"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Projetar Funil ${uiState.selectedFunnelType.label}")
                    }
                }

                if (uiState.isGeneratingFunnel) {
                    GeneratingCard("Desenhando etapas, formatos de conteúdo, ofertas e métricas...")
                }

                val report = uiState.outputs.funnelReport
                if (report == null && !uiState.isGeneratingFunnel) {
                    EmptyOutputState(
                        title = "Estruture sua máquina de vendas",
                        description = "Escolha um modelo de funil acima e gere o blueprint completo personalizado para ${project.name}.",
                        icon = Icons.Outlined.AccountTree
                    )
                }

                AnimatedResultContainer(visible = report != null && !uiState.isGeneratingFunnel) {
                    report?.let { data ->
                        val markdown = data.toMarkdown(project.name)
                        val stageColors = listOf(SkyAccent, IndigoPrimary, VioletSecondary, EmeraldAccent)

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = data.overview,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }

                            data.stages.forEachIndexed { index, stage ->
                                FunnelStageCard(
                                    index = index + 1,
                                    stage = stage,
                                    accent = stageColors.getOrElse(index) { IndigoPrimary },
                                    showConnector = index < data.stages.lastIndex
                                )
                            }

                            OutputActionBar(
                                onCopy = {
                                    copyTextToClipboard(context, "Funil ${data.funnelType.label}", markdown)
                                    onNotify("Blueprint do funil copiado!")
                                },
                                onSave = {
                                    onSaveToVault(
                                        AssetCategory.FUNIL,
                                        "Funil ${data.funnelType.label} — ${project.name}",
                                        markdown
                                    )
                                },
                                onShare = {
                                    shareMarkdownText(context, "Funil ${data.funnelType.label} — ${project.name}", markdown)
                                },
                                copyTag = "funnel_copy_button",
                                saveTag = "funnel_save_vault_button"
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FunnelStageCard(
    index: Int,
    stage: FunnelStage,
    accent: Color,
    showConnector: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = index.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = stage.stageName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "OBJETIVO",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(stage.objective, style = MaterialTheme.typography.bodyMedium)
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "OFERTA / PRÓXIMO PASSO",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(stage.offer, style = MaterialTheme.typography.bodyMedium)
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "FORMATOS DE CONTEÚDO",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stage.contentFormats.forEach { format ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accent.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = format,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "MÉTRICAS-CHAVE (KPIs)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stage.kpis.forEach { kpi ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = kpi,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        if (showConnector) {
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(14.dp)
                    .background(accent.copy(alpha = 0.35f))
            )
        }
    }
}
