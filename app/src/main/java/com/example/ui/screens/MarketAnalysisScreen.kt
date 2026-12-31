package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AssetCategory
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
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.VioletSecondary

@Composable
fun MarketAnalysisScreen(
    uiState: StudioUiState,
    onGenerate: () -> Unit,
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
                title = "Análise de Mercado & Nicho",
                subtitle = "Extraia o posicionamento único (USP), análise SWOT, ângulos contra concorrentes e oportunidades de subnicho.",
                badgeText = "MÓDULO 02 • INTELIGÊNCIA COMPETITIVA"
            )

            if (uiState.isPlaceholderAi) {
                AiPreviewBanner(compact = true)
            }

            if (project != null) {
                StudioSectionCard(
                    title = "Base analisada: ${project.name}",
                    subtitle = "${project.niche} • ${project.ticketPrice}",
                    icon = Icons.Outlined.Analytics,
                    iconTint = SkyAccent
                ) {
                    Text(
                        text = project.mainPromise,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onGenerate,
                        enabled = !uiState.isGeneratingMarket,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_market_button"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (uiState.outputs.marketReport == null) "Analisar Mercado & Nicho" else "Atualizar Análise")
                    }
                }

                if (uiState.isGeneratingMarket) {
                    GeneratingCard("Construindo USP, SWOT e oportunidades de subnicho...")
                }

                val report = uiState.outputs.marketReport
                if (report == null && !uiState.isGeneratingMarket) {
                    EmptyOutputState(
                        title = "Nenhuma análise gerada ainda",
                        description = "Use os dados do Projeto Ativo para descobrir seu diferencial competitivo e subnichos menos saturados.",
                        icon = Icons.Outlined.Analytics
                    )
                }

                AnimatedResultContainer(visible = report != null && !uiState.isGeneratingMarket) {
                    report?.let { data ->
                        val markdown = data.toMarkdown(project.name)
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // USP Card
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, IndigoPrimary.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Verified,
                                            contentDescription = null,
                                            tint = IndigoPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "POSICIONAMENTO ÚNICO (USP)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = IndigoPrimary
                                        )
                                    }
                                    Text(
                                        text = data.usp,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Adaptive SWOT Grid
                            Text(
                                text = "Análise SWOT Simplificada",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val twoColumns = maxWidth >= 560.dp
                                if (twoColumns) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            SwotQuadrantCard("Forças", data.strengths, EmeraldAccent, Icons.Outlined.TrendingUp, Modifier.weight(1f))
                                            SwotQuadrantCard("Fraquezas", data.weaknesses, AmberAccent, Icons.Outlined.WarningAmber, Modifier.weight(1f))
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            SwotQuadrantCard("Oportunidades", data.opportunities, SkyAccent, Icons.Outlined.Explore, Modifier.weight(1f))
                                            SwotQuadrantCard("Ameaças", data.threats, RoseAccent, Icons.Outlined.Shield, Modifier.weight(1f))
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        SwotQuadrantCard("Forças", data.strengths, EmeraldAccent, Icons.Outlined.TrendingUp)
                                        SwotQuadrantCard("Fraquezas", data.weaknesses, AmberAccent, Icons.Outlined.WarningAmber)
                                        SwotQuadrantCard("Oportunidades", data.opportunities, SkyAccent, Icons.Outlined.Explore)
                                        SwotQuadrantCard("Ameaças", data.threats, RoseAccent, Icons.Outlined.Shield)
                                    }
                                }
                            }

                            StudioSectionCard(
                                title = "Ângulos de Diferenciação",
                                subtitle = "Como se destacar frente aos concorrentes",
                                icon = Icons.Outlined.CompareArrows,
                                iconTint = VioletSecondary
                            ) {
                                data.differentiationAngles.forEach { BulletListItem(it, VioletSecondary) }
                            }

                            StudioSectionCard(
                                title = "Oportunidades de Subnicho",
                                subtitle = "Recortes lucrativos com menor concorrência",
                                icon = Icons.Outlined.Explore,
                                iconTint = SkyAccent
                            ) {
                                data.subnicheOpportunities.forEach { BulletListItem(it, SkyAccent) }
                            }

                            OutputActionBar(
                                onCopy = {
                                    copyTextToClipboard(context, "Análise de Mercado", markdown)
                                    onNotify("Análise de mercado copiada!")
                                },
                                onSave = {
                                    onSaveToVault(
                                        AssetCategory.MERCADO,
                                        "Análise de Mercado & SWOT — ${project.name}",
                                        markdown
                                    )
                                },
                                onShare = {
                                    shareMarkdownText(context, "Análise SWOT — ${project.name}", markdown)
                                },
                                copyTag = "market_copy_button",
                                saveTag = "market_save_vault_button"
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
private fun SwotQuadrantCard(
    title: String,
    items: List<String>,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
            }
            items.forEach { BulletListItem(it, accent) }
        }
    }
}
