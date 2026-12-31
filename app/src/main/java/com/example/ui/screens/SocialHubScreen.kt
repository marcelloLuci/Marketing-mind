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
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AssetCategory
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
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.VioletSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SocialHubScreen(
    uiState: StudioUiState,
    onUpdateTopic: (String) -> Unit,
    onGenerateSocial: () -> Unit,
    onSaveToVault: (AssetCategory, String, String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val project = uiState.activeProject
    var selectedTab by remember { mutableIntStateOf(0) }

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
                title = "Social Media Hub",
                subtitle = "Transforme um tema ou dor do projeto em Carrossel Instagram, Roteiro Reels/TikTok, Post LinkedIn e legenda.",
                badgeText = "MÓDULO 05 • CONTEÚDO MULTICANAL"
            )

            if (uiState.isPlaceholderAi) {
                AiPreviewBanner(compact = true)
            }

            if (project != null) {
                val quickPains = remember(project.mainPains) {
                    project.mainPains.split(",", ";", "\n")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .take(4)
                }

                StudioSectionCard(
                    title = "Tema ou Dor da Pauta",
                    subtitle = "Escolha uma dor sugerida do projeto ou digite um tema",
                    icon = Icons.Outlined.AutoAwesomeMosaic,
                    iconTint = RoseAccent
                ) {
                    OutlinedTextField(
                        value = uiState.socialTopic,
                        onValueChange = onUpdateTopic,
                        label = { Text("Sobre o que vamos criar hoje?") },
                        placeholder = { Text("Ex: como parar de perder leads no WhatsApp") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("social_topic_input")
                    )

                    if (quickPains.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            quickPains.forEach { pain ->
                                FilterChip(
                                    selected = uiState.socialTopic == pain,
                                    onClick = { onUpdateTopic(pain) },
                                    label = {
                                        Text(
                                            text = pain,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onGenerateSocial,
                        enabled = !uiState.isGeneratingSocial,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_social_button"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Gerar Pacote Multicanal")
                    }
                }

                if (uiState.isGeneratingSocial) {
                    GeneratingCard("Produzindo Carrossel, Reels, LinkedIn e legenda otimizada...")
                }

                val report = uiState.outputs.socialReport
                if (report == null && !uiState.isGeneratingSocial) {
                    EmptyOutputState(
                        title = "Sua semana de conteúdo em um toque",
                        description = "Digite um tema ou toque em uma dor de ${project.name} para gerar quatro formatos prontos para publicar.",
                        icon = Icons.Outlined.AutoAwesomeMosaic
                    )
                }

                AnimatedResultContainer(visible = report != null && !uiState.isGeneratingSocial) {
                    report?.let { pack ->
                        val fullMarkdown = pack.toMarkdown(project.name)
                        val tabTitles = listOf("Carrossel IG", "Reels / TikTok", "LinkedIn", "Legenda & Tags")

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                PrimaryScrollableTabRow(
                                    selectedTabIndex = selectedTab,
                                    containerColor = Color.Transparent,
                                    edgePadding = 8.dp
                                ) {
                                    tabTitles.forEachIndexed { index, label ->
                                        Tab(
                                            selected = selectedTab == index,
                                            onClick = { selectedTab = index },
                                            text = { Text(label, fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Medium) },
                                            modifier = Modifier.testTag("social_tab_$index")
                                        )
                                    }
                                }
                            }

                            when (selectedTab) {
                                0 -> {
                                    StudioSectionCard(
                                        title = "Carrossel para Instagram (${pack.carouselSlides.size} slides)",
                                        subtitle = "Tema: ${pack.topic}",
                                        icon = Icons.Outlined.ViewCarousel,
                                        iconTint = RoseAccent
                                    ) {
                                        pack.carouselSlides.forEach { slide ->
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(RoseAccent),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = slide.number.toString(),
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = Color.White
                                                        )
                                                    }
                                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                        Text(
                                                            text = slide.role.uppercase(),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = RoseAccent,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = slide.headline,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = slide.body,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                1 -> {
                                    StudioSectionCard(
                                        title = "Roteiro de Reels / TikTok",
                                        subtitle = "Estrutura de retenção rápida",
                                        icon = Icons.Outlined.Movie,
                                        iconTint = VioletSecondary
                                    ) {
                                        ScriptBlock("GANCHO (0–3s)", pack.reelsScript.hook3s, RoseAccent)
                                        ScriptBlock("CONTEÚDO PRINCIPAL", pack.reelsScript.contentBody, IndigoPrimary)
                                        ScriptBlock("CHAMADA PARA AÇÃO (CTA)", pack.reelsScript.cta, VioletSecondary)
                                    }
                                }
                                2 -> {
                                    StudioSectionCard(
                                        title = "Post Estratégico para LinkedIn",
                                        subtitle = "Autoridade e conversa B2B",
                                        icon = Icons.Outlined.WorkOutline,
                                        iconTint = SkyAccent
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Text(
                                                text = pack.linkedInPost,
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.padding(14.dp)
                                            )
                                        }
                                    }
                                }
                                3 -> {
                                    StudioSectionCard(
                                        title = "Legenda Otimizada + Hashtags",
                                        subtitle = "Toque em uma hashtag para copiá-la",
                                        icon = Icons.Outlined.Tag,
                                        iconTint = IndigoPrimary
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Text(
                                                text = pack.caption,
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.padding(14.dp)
                                            )
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            pack.hashtags.forEach { tag ->
                                                SuggestionChip(
                                                    onClick = {
                                                        copyTextToClipboard(context, "Hashtag", tag)
                                                        onNotify("$tag copiada!")
                                                    },
                                                    label = { Text(tag, color = MaterialTheme.colorScheme.primary) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            OutputActionBar(
                                onCopy = {
                                    copyTextToClipboard(context, "Pacote Social ${pack.topic}", fullMarkdown)
                                    onNotify("Pacote multicanal copiado!")
                                },
                                onSave = {
                                    onSaveToVault(
                                        AssetCategory.SOCIAL,
                                        "Social Pack: ${pack.topic} — ${project.name}",
                                        fullMarkdown
                                    )
                                },
                                onShare = {
                                    shareMarkdownText(context, "Social Pack — ${project.name}", fullMarkdown)
                                },
                                copyTag = "social_copy_button",
                                saveTag = "social_save_vault_button"
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ScriptBlock(label: String, body: String, accent: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
