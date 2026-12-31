package com.example.data.repository

import android.util.Log
import com.example.data.model.CarouselSlide
import com.example.data.model.CopyFormat
import com.example.data.model.CopyFramework
import com.example.data.model.CopyOutput
import com.example.data.model.CopyRefinement
import com.example.data.model.FunnelReport
import com.example.data.model.FunnelStage
import com.example.data.model.FunnelType
import com.example.data.model.IcpReport
import com.example.data.model.MarketAnalysisReport
import com.example.data.model.ProjectEntity
import com.example.data.model.ReelsScript
import com.example.data.model.SocialPackReport
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "FirebaseAiRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private val SYSTEM_INSTRUCTION = content {
    text(
        """
        Você é o MarketMind Studio, um estrategista sênior de marketing digital, posicionamento, funis de vendas e copywriting em português do Brasil (pt-BR).
        Sempre personalize profundamente suas respostas com base nos dados do Projeto Ativo fornecidos.
        Seja específico, prático, persuasivo e direto — sem jargões vazios nem promessas enganosas.
        Responda sempre em português natural e profissional do Brasil.
        """.trimIndent()
    )
}

class FirebaseAiRepository : AiRepository {
    override val isUsingPlaceholderMode: Boolean = false

    // Text models (Copywriting & Refinements)
    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = SYSTEM_INSTRUCTION,
            generationConfig = generationConfig {
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTextModel by lazy {
        createTextModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackTextModel by lazy {
        createTextModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    // Structured JSON helper
    private fun createJsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = SYSTEM_INSTRUCTION,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = 8192
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    // Schemas
    private val icpSchema = Schema.obj(
        properties = mapOf(
            "deepPains" to Schema.array(Schema.string(), description = "4 a 5 dores profundas do cliente ideal"),
            "hiddenDesires" to Schema.array(Schema.string(), description = "4 desejos ocultos ou transformações emocionais"),
            "buyingObjections" to Schema.array(Schema.string(), description = "4 objeções de compra com breve resposta"),
            "mentalTriggers" to Schema.array(Schema.string(), description = "4 a 5 gatilhos mentais aplicáveis"),
            "awarenessLevel" to Schema.string(description = "Nível de consciência segundo Eugene Schwartz"),
            "awarenessJustification" to Schema.string(description = "Justificativa objetiva do nível de consciência")
        )
    )

    private val marketSchema = Schema.obj(
        properties = mapOf(
            "usp" to Schema.string(description = "Posicionamento único de valor claro e direto"),
            "strengths" to Schema.array(Schema.string(), description = "Forças da oferta"),
            "weaknesses" to Schema.array(Schema.string(), description = "Fraquezas ou riscos internos"),
            "opportunities" to Schema.array(Schema.string(), description = "Oportunidades de crescimento no nicho"),
            "threats" to Schema.array(Schema.string(), description = "Ameaças externas e concorrência"),
            "differentiationAngles" to Schema.array(Schema.string(), description = "Ângulos práticos de diferenciação"),
            "subnicheOpportunities" to Schema.array(Schema.string(), description = "Subnichos promissores e menos saturados")
        )
    )

    private val funnelSchema = Schema.obj(
        properties = mapOf(
            "overview" to Schema.string(description = "Resumo estratégico do funil para este produto"),
            "stages" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "stageName" to Schema.string(description = "Ex: Topo • Captação & Despertar"),
                        "objective" to Schema.string(description = "Objetivo claro desta etapa"),
                        "contentFormats" to Schema.array(Schema.string(), description = "Formatos de conteúdo recomendados"),
                        "offer" to Schema.string(description = "Oferta ou próximo passo da etapa"),
                        "kpis" to Schema.array(Schema.string(), description = "Métricas-chave (KPIs)")
                    )
                ),
                description = "Exatamente 4 etapas: Topo, Meio, Fundo e Pós-venda"
            )
        )
    )

    private val socialSchema = Schema.obj(
        properties = mapOf(
            "carouselSlides" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "number" to Schema.integer(description = "Número sequencial do slide começando em 1"),
                        "role" to Schema.string(description = "Papel do slide (Capa, Dor, Passo, Prova, CTA)"),
                        "headline" to Schema.string(description = "Título impactante do slide"),
                        "body" to Schema.string(description = "Texto curto e escaneável do slide")
                    )
                ),
                description = "6 a 7 slides completos de carrossel para Instagram"
            ),
            "reelsScript" to Schema.obj(
                properties = mapOf(
                    "hook3s" to Schema.string(description = "Gancho falado/visual dos primeiros 3 segundos"),
                    "contentBody" to Schema.string(description = "Desenvolvimento direto e dinâmico"),
                    "cta" to Schema.string(description = "Chamada para ação final")
                )
            ),
            "linkedInPost" to Schema.string(description = "Post estratégico pronto para LinkedIn com quebras de linha"),
            "caption" to Schema.string(description = "Legenda otimizada para Instagram/TikTok"),
            "hashtags" to Schema.array(Schema.string(), description = "6 a 8 hashtags começando com #")
        )
    )

    // Lazy JSON model pairs (primary + fallback mirroring schema & systemInstruction)
    private val primaryIcpModel by lazy { createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, icpSchema) }
    private val fallbackIcpModel by lazy { createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, icpSchema) }

    private val primaryMarketModel by lazy { createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, marketSchema) }
    private val fallbackMarketModel by lazy { createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, marketSchema) }

    private val primaryFunnelModel by lazy { createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, funnelSchema) }
    private val fallbackFunnelModel by lazy { createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, funnelSchema) }

    private val primarySocialModel by lazy { createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, socialSchema) }
    private val fallbackSocialModel by lazy { createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, socialSchema) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamToText(model: GenerativeModel, prompt: String): String {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
            }
        }
        val result = buffer.toString()
        if (result.isBlank()) {
            throw IllegalStateException("O modelo retornou uma resposta vazia. Tente novamente.")
        }
        return result
    }

    private fun projectContextBlock(project: ProjectEntity): String = """
        DADOS DO PROJETO ATIVO:
        - Nome do Produto/Serviço: ${project.name}
        - Nicho de Mercado: ${project.niche}
        - Ticket/Preço: ${project.ticketPrice}
        - Promessa Principal: ${project.mainPromise}
        - Público-Alvo (Cliente Ideal): ${project.targetAudience}
        - Principais Dores: ${project.mainPains}
        - Tom de Voz: ${project.toneOfVoice}
    """.trimIndent()

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).mapNotNull { idx -> optString(idx).takeIf { it.isNotBlank() } }

    override suspend fun generateIcp(project: ProjectEntity): IcpReport {
        val prompt = """
            ${projectContextBlock(project)}

            Gere o Mapa Completo do Cliente Ideal (ICP) para este projeto, contendo:
            - Dores profundas e emocionais
            - Desejos ocultos
            - Objeções de compra reais (com breve sugestão de como quebrar cada objeção)
            - Gatilhos mentais mais eficazes
            - Nível de consciência do público e justificativa objetiva
        """.trimIndent()

        val rawJson = runWithFallback(primaryIcpModel, fallbackIcpModel) { model ->
            streamToText(model, prompt)
        }

        val json = JSONObject(rawJson)
        return IcpReport(
            deepPains = json.getJSONArray("deepPains").toStringList(),
            hiddenDesires = json.getJSONArray("hiddenDesires").toStringList(),
            buyingObjections = json.getJSONArray("buyingObjections").toStringList(),
            mentalTriggers = json.getJSONArray("mentalTriggers").toStringList(),
            awarenessLevel = json.getString("awarenessLevel"),
            awarenessJustification = json.getString("awarenessJustification"),
            isSample = false
        )
    }

    override suspend fun generateMarketAnalysis(project: ProjectEntity): MarketAnalysisReport {
        val prompt = """
            ${projectContextBlock(project)}

            Faça uma Análise Estratégica de Mercado & Nicho para este projeto, entregando:
            - Posicionamento Único (USP) memorável e específico
            - Análise SWOT simplificada (3 a 4 itens em cada quadrante: strengths, weaknesses, opportunities, threats)
            - Ângulos de diferenciação contra concorrentes
            - Oportunidades de subnicho menos saturadas
        """.trimIndent()

        val rawJson = runWithFallback(primaryMarketModel, fallbackMarketModel) { model ->
            streamToText(model, prompt)
        }

        val json = JSONObject(rawJson)
        return MarketAnalysisReport(
            usp = json.getString("usp"),
            strengths = json.getJSONArray("strengths").toStringList(),
            weaknesses = json.getJSONArray("weaknesses").toStringList(),
            opportunities = json.getJSONArray("opportunities").toStringList(),
            threats = json.getJSONArray("threats").toStringList(),
            differentiationAngles = json.getJSONArray("differentiationAngles").toStringList(),
            subnicheOpportunities = json.getJSONArray("subnicheOpportunities").toStringList(),
            isSample = false
        )
    }

    override suspend fun generateFunnel(project: ProjectEntity, funnelType: FunnelType): FunnelReport {
        val prompt = """
            ${projectContextBlock(project)}

            Modelo de Funil escolhido: ${funnelType.label} (${funnelType.summary})

            Projete a arquitetura completa do funil dividida em exatamente 4 etapas:
            1. Topo (atração e captação)
            2. Meio (aquecimento, nutrição e autoridade)
            3. Fundo (oferta e conversão)
            4. Pós-venda (ativação, retenção e LTV)

            Para cada etapa, traga objetivo, formatos de conteúdo, oferta/próximo passo e métricas-chave (KPIs).
        """.trimIndent()

        val rawJson = runWithFallback(primaryFunnelModel, fallbackFunnelModel) { model ->
            streamToText(model, prompt)
        }

        val json = JSONObject(rawJson)
        val stagesArray = json.getJSONArray("stages")
        val stages = (0 until stagesArray.length()).map { index ->
            val obj = stagesArray.getJSONObject(index)
            FunnelStage(
                stageName = obj.getString("stageName"),
                objective = obj.getString("objective"),
                contentFormats = obj.getJSONArray("contentFormats").toStringList(),
                offer = obj.getString("offer"),
                kpis = obj.getJSONArray("kpis").toStringList()
            )
        }

        return FunnelReport(
            funnelType = funnelType,
            overview = json.getString("overview"),
            stages = stages,
            isSample = false
        )
    }

    override suspend fun generateCopy(
        project: ProjectEntity,
        framework: CopyFramework,
        format: CopyFormat,
        extraContext: String
    ): CopyOutput {
        val extra = extraContext.trim().takeIf { it.isNotBlank() }?.let { "\n- Foco/Oferta adicional: $it" } ?: ""
        val prompt = """
            ${projectContextBlock(project)}$extra

            Escreva uma copy pronta para uso aplicando rigorosamente:
            - Framework persuasivo: ${framework.label} (${framework.hint})
            - Formato de entrega: ${format.label}

            Regras:
            - Mantenha exatamente o tom de voz "${project.toneOfVoice}".
            - Escreva texto limpo em português, com títulos de seção claros em maiúsculas (sem blocos markdown ```).
            - Se for Sequência de 5 E-mails, entregue os 5 e-mails completos com assunto e corpo.
            - Se for Anúncio Meta/Google Ads, entregue variações prontas com títulos, texto principal e CTA.
            - Finalize sempre com uma chamada para ação clara e irresistível.
        """.trimIndent()

        val body = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            streamToText(model, prompt)
        }.trim()

        return CopyOutput(
            title = "${format.label} — ${framework.label}",
            body = body,
            framework = framework,
            format = format,
            isSample = false
        )
    }

    override suspend fun refineCopy(
        project: ProjectEntity,
        currentText: String,
        refinement: CopyRefinement,
        targetTone: String?
    ): String {
        val instruction = when (refinement) {
            CopyRefinement.MORE_PERSUASIVE ->
                "Reescreva o texto deixando-o muito mais persuasivo, específico e focado em conversão, com ganchos fortes e urgência ética, mantendo a promessa real do projeto."
            CopyRefinement.SHORTEN ->
                "Encurte significativamente o texto mantendo apenas os argumentos mais poderosos, ritmo ágil e chamada para ação clara."
            CopyRefinement.CHANGE_TONE ->
                "Reescreva o texto inteiramente no tom de voz: \"${targetTone ?: project.toneOfVoice}\", preservando a mensagem central e oferta."
        }

        val prompt = """
            ${projectContextBlock(project)}

            Tarefa: $instruction
            Entregue apenas o texto final revisado, pronto para copiar e usar (sem introduções como "Aqui está").

            TEXTO ATUAL:
            $currentText
        """.trimIndent()

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            streamToText(model, prompt)
        }.trim()
    }

    override suspend fun generateSocialPack(project: ProjectEntity, topic: String): SocialPackReport {
        val chosenTopic = topic.trim().ifBlank {
            project.mainPains.split(",", ";", "\n").firstOrNull()?.trim().orEmpty().ifBlank {
                "resultados previsíveis em ${project.niche}"
            }
        }

        val prompt = """
            ${projectContextBlock(project)}

            Tema ou Dor da pauta: "$chosenTopic"

            Crie um pacote completo de conteúdo multicanal:
            1. Carrossel para Instagram (6 a 7 slides: Capa, desenvolvimento, prova/passo prático e CTA)
            2. Roteiro para Reels / TikTok (Gancho forte de 3s, conteúdo objetivo, CTA)
            3. Post estratégico pronto para LinkedIn (formatação natural com espaçamento entre parágrafos)
            4. Legenda otimizada para redes sociais + 6 a 8 hashtags relevantes
        """.trimIndent()

        val rawJson = runWithFallback(primarySocialModel, fallbackSocialModel) { model ->
            streamToText(model, prompt)
        }

        val json = JSONObject(rawJson)
        val slidesArray = json.getJSONArray("carouselSlides")
        val slides = (0 until slidesArray.length()).map { idx ->
            val obj = slidesArray.getJSONObject(idx)
            CarouselSlide(
                number = obj.optInt("number", idx + 1),
                role = obj.getString("role"),
                headline = obj.getString("headline"),
                body = obj.getString("body")
            )
        }

        val reelsObj = json.getJSONObject("reelsScript")
        val reels = ReelsScript(
            hook3s = reelsObj.getString("hook3s"),
            contentBody = reelsObj.getString("contentBody"),
            cta = reelsObj.getString("cta")
        )

        return SocialPackReport(
            topic = chosenTopic,
            carouselSlides = slides,
            reelsScript = reels,
            linkedInPost = json.getString("linkedInPost"),
            caption = json.getString("caption"),
            hashtags = json.getJSONArray("hashtags").toStringList(),
            isSample = false
        )
    }
}
