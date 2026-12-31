package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class StudioModule(
    val id: String,
    val title: String,
    val shortLabel: String,
    val subtitle: String,
) {
    DNA(
        id = "dna",
        title = "DNA do Negócio & Cliente Ideal",
        shortLabel = "DNA & ICP",
        subtitle = "Configure o cérebro do projeto e mapeie o ICP"
    ),
    MARKET(
        id = "market",
        title = "Análise de Mercado & Nicho",
        shortLabel = "Mercado",
        subtitle = "USP, SWOT, diferenciação e subnichos"
    ),
    FUNNEL(
        id = "funnel",
        title = "Arquiteto de Funil de Vendas",
        shortLabel = "Funis",
        subtitle = "Mapa estratégico do topo ao pós-venda"
    ),
    COPY(
        id = "copy",
        title = "Estúdio de Copywriting",
        shortLabel = "Copy",
        subtitle = "Frameworks persuasivos e editor interativo"
    ),
    SOCIAL(
        id = "social",
        title = "Social Media Hub",
        shortLabel = "Social",
        subtitle = "Carrosséis, Reels, LinkedIn e legendas"
    ),
    VAULT(
        id = "vault",
        title = "Cofre de Ativos Salvos",
        shortLabel = "Cofre",
        subtitle = "Pesquise, edite e exporte sua biblioteca"
    )
}

enum class AssetCategory(val label: String) {
    ICP("ICP"),
    MERCADO("Mercado"),
    FUNIL("Funil"),
    COPY("Copy"),
    SOCIAL("Social")
}

enum class FunnelType(val label: String, val summary: String) {
    LANCAMENTO("Lançamento", "Pico de vendas com evento, aquecimento e escassez"),
    PERPETUO("Perpétuo", "Vendas diárias automatizadas com página e remarketing"),
    HIGH_TICKET("High-Ticket / Aplicação", "Qualificação por formulário e fechamento consultivo"),
    ISCA_TRIPWIRE("Isca Digital + Tripwire", "Captura rápida, oferta de entrada e upsell imediato"),
    LOCAL_WHATSAPP("Local / WhatsApp", "Tráfego direto para conversa e atendimento ágil")
}

enum class CopyFramework(val label: String, val hint: String) {
    AIDA("AIDA", "Atenção, Interesse, Desejo e Ação"),
    PAS("PAS", "Problema, Agitação e Solução"),
    HISTORIA("História / Transformação", "Jornada antes, ponto de virada e resultado"),
    ANTES_DEPOIS_PONTE("Antes-Depois-Ponte", "Contraste de cenários com o produto como ponte")
}

enum class CopyFormat(val label: String) {
    PAGINA_VENDAS("Página de Vendas completa"),
    ANUNCIO_ADS("Anúncio Meta / Google Ads"),
    SCRIPT_VSL("Script de VSL"),
    SEQUENCIA_EMAILS("Sequência de 5 E-mails"),
    SCRIPT_WHATSAPP("Script de Abordagem WhatsApp")
}

enum class CopyRefinement(val label: String) {
    MORE_PERSUASIVE("Deixar mais persuasivo"),
    SHORTEN("Encurtar"),
    CHANGE_TONE("Mudar o tom")
}

val TONE_OPTIONS = listOf(
    "Consultivo e confiante",
    "Direto e provocativo",
    "Didático e acessível",
    "Sofisticado e executivo",
    "Inspirador e empático",
    "Descontraído e próximo"
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val niche: String,
    val ticketPrice: String,
    val mainPromise: String,
    val targetAudience: String,
    val mainPains: String,
    val toneOfVoice: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_assets")
data class SavedAssetEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val projectName: String,
    val category: String,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// Structured AI outputs for rich SaaS rendering
data class IcpReport(
    val deepPains: List<String>,
    val hiddenDesires: List<String>,
    val buyingObjections: List<String>,
    val mentalTriggers: List<String>,
    val awarenessLevel: String,
    val awarenessJustification: String,
    val isSample: Boolean = true
) {
    fun toMarkdown(projectName: String): String = buildString {
        appendLine("# Mapa Completo do Cliente Ideal (ICP) — $projectName")
        appendLine()
        appendLine("## Dores Profundas")
        deepPains.forEach { appendLine("- $it") }
        appendLine()
        appendLine("## Desejos Ocultos")
        hiddenDesires.forEach { appendLine("- $it") }
        appendLine()
        appendLine("## Objeções de Compra")
        buyingObjections.forEach { appendLine("- $it") }
        appendLine()
        appendLine("## Gatilhos Mentais Recomendados")
        mentalTriggers.forEach { appendLine("- $it") }
        appendLine()
        appendLine("## Nível de Consciência")
        appendLine("**$awarenessLevel**")
        appendLine(awarenessJustification)
    }
}

data class MarketAnalysisReport(
    val usp: String,
    val strengths: List<String>,
    val weaknesses: List<String>,
    val opportunities: List<String>,
    val threats: List<String>,
    val differentiationAngles: List<String>,
    val subnicheOpportunities: List<String>,
    val isSample: Boolean = true
) {
    fun toMarkdown(projectName: String): String = buildString {
        appendLine("# Análise de Mercado & Nicho — $projectName")
        appendLine()
        appendLine("## Posicionamento Único (USP)")
        appendLine(usp)
        appendLine()
        appendLine("## Análise SWOT")
        appendLine("### Forças")
        strengths.forEach { appendLine("- $it") }
        appendLine("### Fraquezas")
        weaknesses.forEach { appendLine("- $it") }
        appendLine("### Oportunidades")
        opportunities.forEach { appendLine("- $it") }
        appendLine("### Ameaças")
        threats.forEach { appendLine("- $it") }
        appendLine()
        appendLine("## Ângulos de Diferenciação")
        differentiationAngles.forEach { appendLine("- $it") }
        appendLine()
        appendLine("## Oportunidades de Subnicho")
        subnicheOpportunities.forEach { appendLine("- $it") }
    }
}

data class FunnelStage(
    val stageName: String,
    val objective: String,
    val contentFormats: List<String>,
    val offer: String,
    val kpis: List<String>
)

data class FunnelReport(
    val funnelType: FunnelType,
    val overview: String,
    val stages: List<FunnelStage>,
    val isSample: Boolean = true
) {
    fun toMarkdown(projectName: String): String = buildString {
        appendLine("# Arquitetura de Funil: ${funnelType.label} — $projectName")
        appendLine()
        appendLine(overview)
        appendLine()
        stages.forEachIndexed { index, stage ->
            appendLine("## ${index + 1}. ${stage.stageName}")
            appendLine("**Objetivo:** ${stage.objective}")
            appendLine("**Formatos de Conteúdo:** ${stage.contentFormats.joinToString(", ")}")
            appendLine("**Oferta / Próximo Passo:** ${stage.offer}")
            appendLine("**KPIs:** ${stage.kpis.joinToString(" • ")}")
            appendLine()
        }
    }
}

data class CarouselSlide(
    val number: Int,
    val role: String,
    val headline: String,
    val body: String
)

data class ReelsScript(
    val hook3s: String,
    val contentBody: String,
    val cta: String
)

data class SocialPackReport(
    val topic: String,
    val carouselSlides: List<CarouselSlide>,
    val reelsScript: ReelsScript,
    val linkedInPost: String,
    val caption: String,
    val hashtags: List<String>,
    val isSample: Boolean = true
) {
    fun toMarkdown(projectName: String): String = buildString {
        appendLine("# Pacote Social Media: $topic — $projectName")
        appendLine()
        appendLine("## Carrossel para Instagram")
        carouselSlides.forEach { slide ->
            appendLine("**Slide ${slide.number} (${slide.role}):** ${slide.headline}")
            appendLine(slide.body)
            appendLine()
        }
        appendLine("## Roteiro Reels / TikTok")
        appendLine("**Gancho (3s):** ${reelsScript.hook3s}")
        appendLine("**Conteúdo:** ${reelsScript.contentBody}")
        appendLine("**CTA:** ${reelsScript.cta}")
        appendLine()
        appendLine("## Post Estratégico para LinkedIn")
        appendLine(linkedInPost)
        appendLine()
        appendLine("## Legenda Otimizada")
        appendLine(caption)
        appendLine()
        appendLine("**Hashtags:** ${hashtags.joinToString(" ")}")
    }
}

data class CopyOutput(
    val title: String,
    val body: String,
    val framework: CopyFramework,
    val format: CopyFormat,
    val isSample: Boolean = true
)
