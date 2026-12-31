package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AssetCategory
import com.example.data.model.ProjectEntity
import com.example.data.model.TONE_OPTIONS
import com.example.ui.components.AiPreviewBanner
import com.example.ui.components.AnimatedResultContainer
import com.example.ui.components.BulletListItem
import com.example.ui.components.EmptyOutputState
import com.example.ui.components.GeneratingCard
import com.example.ui.components.ModuleHeaderHero
import com.example.ui.components.OutputActionBar
import com.example.ui.components.StudioSectionCard
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.shareMarkdownText
import com.example.ui.state.StudioUiState
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DnaScreen(
    uiState: StudioUiState,
    onSaveProject: (ProjectEntity) -> Unit,
    onGenerateIcp: () -> Unit,
    onSaveToVault: (AssetCategory, String, String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val project = uiState.activeProject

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
                .widthIn(max = 920.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ModuleHeaderHero(
                title = "DNA do Negócio & Cliente Ideal",
                subtitle = "Defina o contexto global que alimenta automaticamente todas as ferramentas de estratégia, funil, copy e conteúdo.",
                badgeText = "MÓDULO 01 • CÉREBRO GLOBAL"
            )

            if (uiState.isPlaceholderAi) {
                AiPreviewBanner()
            }

            if (project != null) {
                var name by remember(project.id, project.updatedAt) { mutableStateOf(project.name) }
                var niche by remember(project.id, project.updatedAt) { mutableStateOf(project.niche) }
                var ticketPrice by remember(project.id, project.updatedAt) { mutableStateOf(project.ticketPrice) }
                var mainPromise by remember(project.id, project.updatedAt) { mutableStateOf(project.mainPromise) }
                var targetAudience by remember(project.id, project.updatedAt) { mutableStateOf(project.targetAudience) }
                var mainPains by remember(project.id, project.updatedAt) { mutableStateOf(project.mainPains) }
                var toneOfVoice by remember(project.id, project.updatedAt) { mutableStateOf(project.toneOfVoice) }

                fun currentDraft(): ProjectEntity = project.copy(
                    name = name.trim().ifBlank { project.name },
                    niche = niche.trim().ifBlank { project.niche },
                    ticketPrice = ticketPrice.trim(),
                    mainPromise = mainPromise.trim(),
                    targetAudience = targetAudience.trim(),
                    mainPains = mainPains.trim(),
                    toneOfVoice = toneOfVoice.trim().ifBlank { TONE_OPTIONS.first() }
                )

                StudioSectionCard(
                    title = "Identidade & Oferta do Projeto",
                    subtitle = "Salvo localmente no dispositivo e compartilhado com todos os módulos",
                    icon = Icons.Outlined.Psychology,
                    iconTint = IndigoPrimary
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome do Produto / Serviço") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dna_name_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = niche,
                            onValueChange = { niche = it },
                            label = { Text("Nicho de Mercado") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = ticketPrice,
                            onValueChange = { ticketPrice = it },
                            label = { Text("Ticket / Preço") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = mainPromise,
                        onValueChange = { mainPromise = it },
                        label = { Text("Promessa Principal") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = targetAudience,
                        onValueChange = { targetAudience = it },
                        label = { Text("Público-Alvo (Cliente Ideal)") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = mainPains,
                        onValueChange = { mainPains = it },
                        label = { Text("Principais Dores (separe por vírgula)") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Tom de Voz da Marca",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TONE_OPTIONS.forEach { tone ->
                                FilterChip(
                                    selected = toneOfVoice == tone,
                                    onClick = { toneOfVoice = tone },
                                    label = { Text(tone) }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSaveProject(currentDraft()) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dna_save_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Salvar DNA")
                        }
                        Button(
                            onClick = {
                                onSaveProject(currentDraft())
                                onGenerateIcp()
                            },
                            enabled = !uiState.isGeneratingIcp,
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("generate_icp_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Gerar Mapa do ICP")
                        }
                    }
                }

                if (uiState.isGeneratingIcp) {
                    GeneratingCard("Mapeando dores profundas, desejos, objeções e gatilhos mentais...")
                }

                val icp = uiState.outputs.icpReport
                if (icp == null && !uiState.isGeneratingIcp) {
                    EmptyOutputState(
                        title = "Pronto para diagnosticar seu cliente ideal",
                        description = "Toque em \"Gerar Mapa do ICP\" para extrair dores profundas, desejos ocultos, objeções de compra, gatilhos mentais e nível de consciência de ${project.name}.",
                        icon = Icons.Outlined.Psychology
                    )
                }

                AnimatedResultContainer(visible = icp != null && !uiState.isGeneratingIcp) {
                    icp?.let { report ->
                        val markdown = report.toMarkdown(project.name)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Layers,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "NÍVEL DE CONSCIÊNCIA DO PÚBLICO",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = report.awarenessLevel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = report.awarenessJustification,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            StudioSectionCard(
                                title = "Dores Profundas",
                                icon = Icons.Outlined.WarningAmber,
                                iconTint = RoseAccent
                            ) {
                                report.deepPains.forEach { BulletListItem(it, RoseAccent) }
                            }

                            StudioSectionCard(
                                title = "Desejos Ocultos",
                                icon = Icons.Outlined.FavoriteBorder,
                                iconTint = VioletSecondary
                            ) {
                                report.hiddenDesires.forEach { BulletListItem(it, VioletSecondary) }
                            }

                            StudioSectionCard(
                                title = "Objeções de Compra",
                                icon = Icons.Outlined.Shield,
                                iconTint = AmberAccent
                            ) {
                                report.buyingObjections.forEach { BulletListItem(it, AmberAccent) }
                            }

                            StudioSectionCard(
                                title = "Gatilhos Mentais Recomendados",
                                icon = Icons.Outlined.Bolt,
                                iconTint = EmeraldAccent
                            ) {
                                report.mentalTriggers.forEach { BulletListItem(it, EmeraldAccent) }
                            }

                            OutputActionBar(
                                onCopy = {
                                    copyTextToClipboard(context, "ICP ${project.name}", markdown)
                                    onNotify("Mapa do ICP copiado!")
                                },
                                onSave = {
                                    onSaveToVault(
                                        AssetCategory.ICP,
                                        "Mapa Completo do ICP — ${project.name}",
                                        markdown
                                    )
                                },
                                onShare = {
                                    shareMarkdownText(context, "Mapa ICP — ${project.name}", markdown)
                                },
                                copyTag = "icp_copy_button",
                                saveTag = "icp_save_vault_button"
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
