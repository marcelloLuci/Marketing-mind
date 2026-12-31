package com.example.data.repository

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
import kotlinx.coroutines.delay

/**
 * Placeholder implementation returning clearly labeled, context-aware sample outputs in Portuguese
 * derived directly from the active [ProjectEntity]. No network calls or API keys are used.
 */
class PlaceholderAiRepository : AiRepository {
    override val isUsingPlaceholderMode: Boolean = true

    private fun extractPains(project: ProjectEntity): List<String> {
        val raw = project.mainPains
            .split(",", ";", "\n")
            .map { it.trim().removePrefix("-").trim() }
            .filter { it.isNotBlank() }
        return raw.ifEmpty {
            listOf(
                "falta de previsibilidade nos resultados",
                "excesso de tarefas manuais sem retorno claro",
                "dificuldade em diferenciar a oferta no mercado"
            )
        }
    }

    override suspend fun generateIcp(project: ProjectEntity): IcpReport {
        delay(650)
        val pains = extractPains(project)
        val firstPain = pains.getOrElse(0) { "desorganização operacional" }
        val secondPain = pains.getOrElse(1) { "perda de tempo com processos lentos" }
        val thirdPain = pains.getOrElse(2) { "baixa previsibilidade de resultados" }

        return IcpReport(
            deepPains = listOf(
                "Frustração recorrente com $firstPain, gerando sensação de apagar incêndios todos os dias.",
                "Desgaste financeiro e perda silenciosa de oportunidades ligadas a $secondPain.",
                "Insegurança na tomada de decisão por causa de $thirdPain e falta de visibilidade real.",
                "Receio de investir em soluções complexas que ${project.targetAudience.lowercase()} não consigam adotar no dia a dia."
            ),
            hiddenDesires = listOf(
                "Sentir controle total sobre os resultados sem depender de esforço heroico ou improviso.",
                "Ser reconhecido como referência no nicho de ${project.niche} com processos modernos e escaláveis.",
                "Ganhar tempo livre e paz mental sabendo que o sistema funciona com consistência.",
                "Alcançar com segurança a transformação prometida: ${project.mainPromise}"
            ),
            buyingObjections = listOf(
                "\"Será que vale o investimento de ${project.ticketPrice} agora?\" — Exige clareza de ROI e rapidez de retorno.",
                "\"Já tentei ferramentas ou métodos parecidos e ninguém usou direito.\" — Pede prova de simplicidade.",
                "\"Não tenho tempo para implementar algo complicado esta semana.\" — Reduzir com onboarding rápido.",
                "\"Funciona especificamente para a minha realidade em ${project.niche}?\" — Responder com casos práticos."
            ),
            mentalTriggers = listOf(
                "Especificidade e clareza: mostrar números, etapas curtas e resultados tangíveis.",
                "Prova social qualificada: depoimentos de quem compartilha o mesmo perfil (${project.targetAudience.take(60)}).",
                "Redução de risco: garantia, diagnóstico sem compromisso ou teste guiado.",
                "Contraste antes vs. depois: evidenciar o custo oculto de continuar com $firstPain.",
                "Autoridade prática: usar o tom \"${project.toneOfVoice}\" com recomendações acionáveis."
            ),
            awarenessLevel = "Consciente do Problema / Solução (Estágio 3)",
            awarenessJustification = "O público já sente o peso de $firstPain no cotidiano e compara alternativas em ${project.niche}, mas precisa confiar que ${project.name} é mais simples, rápido e seguro do que continuar no método atual.",
            isSample = true
        )
    }

    override suspend fun generateMarketAnalysis(project: ProjectEntity): MarketAnalysisReport {
        delay(650)
        val pains = extractPains(project)
        val firstPain = pains.first()

        return MarketAnalysisReport(
            usp = "${project.name} é a escolha ideal em ${project.niche} para ${project.targetAudience} que precisam eliminar $firstPain — entregando ${project.mainPromise} com investimento transparente (${project.ticketPrice}).",
            strengths = listOf(
                "Promessa direta e focada em resultado concreto em vez de recursos genéricos.",
                "Tom de voz definido (\"${project.toneOfVoice}\") que cria conexão imediata com o decisor.",
                "Aderência às dores reais: ${pains.take(2).joinToString(" e ")}.",
                "Ticket (${project.ticketPrice}) bem posicionado para justificar retorno rápido."
            ),
            weaknesses = listOf(
                "Necessidade de comprovar resultados nos primeiros dias para evitar cancelamento ou ceticismo.",
                "Concorrência por atenção em canais saturados do nicho de ${project.niche}.",
                "Dependência de clareza na oferta para educar leads ainda pouco conscientes."
            ),
            opportunities = listOf(
                "Criar conteúdo comparativo mostrando o custo invisível de manter $firstPain.",
                "Desenvolver demonstrações rápidas e interativas para reduzir o ciclo de venda.",
                "Atacar microsegmentos negligenciados por concorrentes maiores e engessados.",
                "Explorar parcerias estratégicas com quem já atende ${project.targetAudience.take(50)}."
            ),
            threats = listOf(
                "Alternativas gratuitas ou \"jeitinhos\" manuais que geram falsa economia.",
                "Aumento do custo por clique (CPC) nas campanhas diretas de fundo de funil.",
                "Fadiga de promessas exageradas exigindo comunicação mais transparente e consultiva."
            ),
            differentiationAngles = listOf(
                "Ângulo Velocidade + Simplicidade: mostrar como sair do zero sem semanas de configuração.",
                "Ângulo Custo da Inação: quantificar quanto $firstPain custa todo mês vs. ${project.ticketPrice}.",
                "Ângulo Especialização: falar diretamente a língua de quem atua em ${project.niche}.",
                "Ângulo Acompanhamento: reforçar o suporte próximo e orientação prática."
            ),
            subnicheOpportunities = listOf(
                "Profissionais e empresas em fase de transição que cresceram no improviso e precisam padronizar.",
                "Pequenas operações regionais com alta demanda por atendimento ágil no WhatsApp.",
                "Times enxutos que preferem eficiência prática em vez de plataformas complexas.",
                "Clientes que já compraram concorrentes caros e buscam uma alternativa mais direta."
            ),
            isSample = true
        )
    }

    override suspend fun generateFunnel(project: ProjectEntity, funnelType: FunnelType): FunnelReport {
        delay(650)
        val pains = extractPains(project)
        val primaryPain = pains.first()
        val secondaryPain = pains.getOrElse(1) { "falta de processo" }

        val stages = when (funnelType) {
            FunnelType.LANCAMENTO -> listOf(
                FunnelStage(
                    stageName = "Topo • Captação & Despertar",
                    objective = "Atrair ${project.targetAudience.take(65)} com foco em $primaryPain e captar leads qualificados.",
                    contentFormats = listOf("Anúncios em vídeo curto (Meta/YouTube)", "Reels de diagnóstico rápido", "Página de inscrição de evento gratuito"),
                    offer = "Inscrição gratuita na Aula/Workshop \"Como resolver $primaryPain em ${project.niche}\".",
                    kpis = listOf("CPL (Custo por Lead)", "Taxa de conversão da página (>25%)", "CTR dos anúncios (>1,5%)")
                ),
                FunnelStage(
                    stageName = "Meio • Aquecimento & Autoridade",
                    objective = "Elevar a consciência da audiência, quebrar objeções e construir desejo por ${project.name}.",
                    contentFormats = listOf("Sequência de e-mails + WhatsApp", "Lives de bastidores e casos reais", "Carrosséis educativos comparando antes x depois"),
                    offer = "Checklist gratuito + participação ativa no grupo VIP do lançamento.",
                    kpis = listOf("Taxa de abertura (>35%)", "Presença nas aulas (>30%)", "Engajamento no grupo VIP")
                ),
                FunnelStage(
                    stageName = "Fundo • Abertura de Carrinho",
                    objective = "Converter leads aquecidos com urgência real e condição especial para ${project.ticketPrice}.",
                    contentFormats = listOf("Página de vendas + VSL objetiva", "E-mails de objeção e escassez", "Atendimento consultivo no WhatsApp para indecisos"),
                    offer = "${project.name} (${project.ticketPrice}) + bônus de implementação rápida por tempo limitado.",
                    kpis = listOf("Taxa de conversão do evento", "ROAS da campanha", "Recuperação de checkout/boleto")
                ),
                FunnelStage(
                    stageName = "Pós-venda • Ativação & Retenção",
                    objective = "Garantir o primeiro resultado rápido e transformar clientes em promotores.",
                    contentFormats = listOf("Onboarding guiado em vídeo curto", "E-mail de boas-vindas com plano de 7 dias", "Pesquisa NPS e pedido de depoimento"),
                    offer = "Upgrade / plano anual ou programa de indicação com benefício exclusivo.",
                    kpis = listOf("Taxa de ativação em 7 dias", "NPS", "Churn / Reembolsos (<5%)")
                )
            )
            FunnelType.PERPETUO -> listOf(
                FunnelStage(
                    stageName = "Topo • Tráfego Direto & Descoberta",
                    objective = "Capturar demanda ativa e gerar interesse constante sobre $primaryPain.",
                    contentFormats = listOf("Anúncios Google Search (fundo/meio)", "Criativos Meta Ads com gancho PAS", "Artigos e Reels otimizados"),
                    offer = "Acesso imediato à apresentação de ${project.name} ou diagnóstico rápido.",
                    kpis = listOf("CPC", "CTR (>1,8%)", "Tempo médio na página (>1m30s)")
                ),
                FunnelStage(
                    stageName = "Meio • Educação & Remarketing",
                    objective = "Nutrir visitantes que ainda não compraram respondendo objeções sobre $secondaryPain.",
                    contentFormats = listOf("Remarketing com depoimentos", "Sequência automatizada de 5 e-mails", "Comparativo: método antigo vs. ${project.name}"),
                    offer = "Estudo de caso gratuito demonstrando ${project.mainPromise}",
                    kpis = listOf("Frequência de remarketing", "Taxa de cliques no e-mail (>4%)", "Retorno de visitantes")
                ),
                FunnelStage(
                    stageName = "Fundo • Conversão Contínua",
                    objective = "Fechar vendas diariamente com fricção mínima e prova clara de valor.",
                    contentFormats = listOf("Página de vendas de alta conversão", "Checkout otimizado para mobile", "Botão direto de dúvidas no WhatsApp"),
                    offer = "${project.name} — ${project.ticketPrice} com garantia e suporte de início.",
                    kpis = listOf("Taxa de conversão da página", "CAC", "Taxa de abandono de checkout")
                ),
                FunnelStage(
                    stageName = "Pós-venda • Expansão de LTV",
                    objective = "Aumentar recorrência, satisfação e receita por cliente.",
                    contentFormats = listOf("Fluxo automatizado de ativação", "Check-in de sucesso aos 15 dias", "Oferta de complemento/upsell"),
                    offer = "Serviço complementar ou plano superior para acelerar ainda mais os resultados.",
                    kpis = listOf("LTV", "Retenção 90 dias", "Taxa de indicação")
                )
            )
            FunnelType.HIGH_TICKET -> listOf(
                FunnelStage(
                    stageName = "Topo • Atração de Decisores",
                    objective = "Chamar atenção de decisores em ${project.niche} cansados de $primaryPain.",
                    contentFormats = listOf("Posts estratégicos no LinkedIn", "Anúncios diretos com posicionamento executivo", "Estudos de caso curtos em vídeo"),
                    offer = "Convite para diagnóstico estratégico gratuito com aplicação.",
                    kpis = listOf("Taxa de cliques qualificados", "Custo por aplicação", "Perfil dos leads (fit)")
                ),
                FunnelStage(
                    stageName = "Meio • Qualificação & Aplicação",
                    objective = "Filtrar perfil, urgência e capacidade de investimento antes da reunião.",
                    contentFormats = listOf("Página de aplicação objetiva", "Formulário de 5 perguntas estratégicas", "Vídeo pré-reunião de 3 minutos"),
                    offer = "Sessão de Diagnóstico Personalizado (${project.name}).",
                    kpis = listOf("% de aplicações qualificadas", "Taxa de agendamento", "Taxa de comparecimento (>70%)")
                ),
                FunnelStage(
                    stageName = "Fundo • Reunião Consultiva",
                    objective = "Mapear lacunas ligadas a $secondaryPain e apresentar proposta sob medida.",
                    contentFormats = listOf("Roteiro de discovery + demo guiada", "Proposta executiva em 1 página", "Follow-up multicanal em 48h"),
                    offer = "Implementação completa de ${project.name} (${project.ticketPrice}) com plano de ação.",
                    kpis = listOf("Taxa de fechamento (>25%)", "Ciclo médio de venda", "Ticket médio fechado")
                ),
                FunnelStage(
                    stageName = "Pós-venda • Sucesso & Cases",
                    objective = "Entregar vitória rápida nos primeiros 30 dias e gerar estudos de caso.",
                    contentFormats = listOf("Reunião de kickoff", "Relatório quinzenal de progresso", "Coleta de case para novo topo de funil"),
                    offer = "Renovação anual ou expansão para toda a equipe.",
                    kpis = listOf("Satisfação (CSAT)", "Renovação", "Número de novos cases")
                )
            )
            FunnelType.ISCA_TRIPWIRE -> listOf(
                FunnelStage(
                    stageName = "Topo • Captura com Isca Irresistível",
                    objective = "Resolver uma micro-dor ligada a $primaryPain em minutos.",
                    contentFormats = listOf("Anúncios de conversão direta", "Reels com palavra-chave nos comentários", "Landing page limpa de 1 dobra"),
                    offer = "Template/Checklist gratuito: \"Guia Rápido para vencer $primaryPain\".",
                    kpis = listOf("CPL", "Taxa de opt-in (>35%)", "Custo por clique")
                ),
                FunnelStage(
                    stageName = "Meio • Oferta Tripwire Imediata",
                    objective = "Transformar lead frio em comprador de baixo risco logo após o cadastro.",
                    contentFormats = listOf("Página de obrigado com vídeo de 2 min", "E-mail imediato de entrega + oferta", "Bônus de ação rápida"),
                    offer = "Kit Prático / Diagnóstico Expresso com valor simbólico de entrada.",
                    kpis = listOf("Conversão do tripwire (3%–10%)", "Autoliquidação de tráfego", "Taxa de abertura")
                ),
                FunnelStage(
                    stageName = "Fundo • Upsell para Oferta Principal",
                    objective = "Conduzir quem deu o primeiro passo para a solução completa (${project.name}).",
                    contentFormats = listOf("Sequência de 4 e-mails de caso real", "Convite pessoal no WhatsApp", "Demonstração focada em ROI"),
                    offer = "${project.name} (${project.ticketPrice}) com crédito/desconto para quem adquiriu a entrada.",
                    kpis = listOf("Conversão de comprador para cliente principal", "Receita por lead (RPL)", "CAC líquido")
                ),
                FunnelStage(
                    stageName = "Pós-venda • Fidelização",
                    objective = "Maximizar retenção e criar ciclo contínuo de indicação.",
                    contentFormats = listOf("Onboarding em 3 passos", "Comunidade ou canal de dicas", "Convite para avaliação/indicação"),
                    offer = "Plano trimestral/anual ou bônus por indicação bem-sucedida.",
                    kpis = listOf("NPS", "Taxa de retenção", "Indicações por cliente")
                )
            )
            FunnelType.LOCAL_WHATSAPP -> listOf(
                FunnelStage(
                    stageName = "Topo • Tráfego Direto para Conversa",
                    objective = "Gerar mensagens diárias de pessoas em ${project.niche} sofrendo com $primaryPain.",
                    contentFormats = listOf("Anúncios Click-to-WhatsApp", "Perfil do Google / Instagram otimizado", "Vídeos curtos com rosto e prova local"),
                    offer = "Avaliação rápida ou orçamento personalizado sem compromisso pelo WhatsApp.",
                    kpis = listOf("Custo por conversa iniciada", "CTR local", "Volume diário de mensagens")
                ),
                FunnelStage(
                    stageName = "Meio • Triagem Rápida em 3 Perguntas",
                    objective = "Responder em menos de 5 minutos, diagnosticar $secondaryPain e gerar confiança.",
                    contentFormats = listOf("Script de atendimento humanizado", "Áudio curto personalizado", "Envio de 1 prova social relevante"),
                    offer = "Recomendação objetiva de como ${project.name} resolve o cenário do lead.",
                    kpis = listOf("Tempo de primeira resposta", "Taxa de resposta à triagem", "Leads qualificados/semana")
                ),
                FunnelStage(
                    stageName = "Fundo • Fechamento Consultivo & Follow-up",
                    objective = "Conduzir ao sim com clareza sobre ${project.ticketPrice} e follow-up sem ser invasivo.",
                    contentFormats = listOf("Link de pagamento / agendamento", "Cadência de 3 follow-ups (D+1, D+3, D+7)", "Quebra direta de objeção de preço"),
                    offer = "${project.name} (${project.ticketPrice}) com início imediato.",
                    kpis = listOf("Taxa de fechamento no WhatsApp", "Conversões por follow-up", "Faturamento mensal")
                ),
                FunnelStage(
                    stageName = "Pós-venda • Reativação & Boca a Boca",
                    objective = "Estimular recompra, avaliações e indicações orgânicas.",
                    contentFormats = listOf("Mensagem de acompanhamento após entrega", "Link para avaliação positiva", "Lista de transmissão com novidades"),
                    offer = "Condição exclusiva para retorno ou indicação de parceiros.",
                    kpis = listOf("Avaliações 5 estrelas", "Taxa de recompra", "Leads vindos por indicação")
                )
            )
        }

        return FunnelReport(
            funnelType = funnelType,
            overview = "Estrutura recomendada para ${project.name} (${project.ticketPrice}) com foco em ${project.targetAudience}, usando tom ${project.toneOfVoice.lowercase()}.",
            stages = stages,
            isSample = true
        )
    }

    override suspend fun generateCopy(
        project: ProjectEntity,
        framework: CopyFramework,
        format: CopyFormat,
        extraContext: String
    ): CopyOutput {
        delay(650)
        val pains = extractPains(project)
        val mainPain = pains.first()
        val secondPain = pains.getOrElse(1) { "retrabalho constante" }
        val angleLine = extraContext.takeIf { it.isNotBlank() }?.let { "\n\nFoco adicional considerado: $it" } ?: ""

        val coreNarrative = when (framework) {
            CopyFramework.AIDA -> """
                [ATENÇÃO]
                Ainda perdendo resultados por causa de $mainPain?
                
                [INTERESSE]
                Em ${project.niche}, a maioria de ${project.targetAudience} acredita que precisa trabalhar o dobro para compensar $secondPain. A verdade é que o problema raramente é esforço — é falta de um processo simples e previsível.
                
                [DESEJO]
                Com o ${project.name}, você conquista: ${project.mainPromise}
                Tudo isso em uma experiência direta, alinhada a um investimento de ${project.ticketPrice}.
                
                [AÇÃO]
                Dê o próximo passo agora: clique no botão abaixo e comece a transformar seus resultados com o ${project.name}.
            """.trimIndent()

            CopyFramework.PAS -> """
                [PROBLEMA]
                Todos os dias, ${project.targetAudience} enfrentam o mesmo gargalo em ${project.niche}: $mainPain.
                
                [AGITAÇÃO]
                E o custo de deixar isso para depois cresce em silêncio. Enquanto $secondPain continua consumindo sua energia e seu caixa, concorrentes mais organizados fecham as melhores oportunidades e operam com muito menos estresse.
                
                [SOLUÇÃO]
                É exatamente por isso que criamos o ${project.name}. ${project.mainPromise}
                Por ${project.ticketPrice}, você troca o improviso por clareza real.
                
                CTA: Garanta sua conversa ou acesso agora mesmo.
            """.trimIndent()

            CopyFramework.HISTORIA -> """
                [CONTEXTO / ANTES]
                Há pouco tempo, atender ${project.targetAudience} em ${project.niche} significava conviver com $mainPain e a sensação de que todo esforço escorria pelo ralo por causa de $secondPain.
                
                [PONTO DE VIRADA]
                Foi quando percebemos que adicionar mais complexidade só piorava o cenário. Precisávamos de um caminho direto, prático e pensado para a rotina real.
                
                [TRANSFORMAÇÃO]
                Assim nasceu o ${project.name}: ${project.mainPromise}
                Hoje, com investimento acessível de ${project.ticketPrice}, o foco sai da correria e volta para o crescimento previsível.
                
                CTA: Quer viver essa virada? Fale conosco e conheça o ${project.name}.
            """.trimIndent()

            CopyFramework.ANTES_DEPOIS_PONTE -> """
                [ANTES]
                Hoje: lidar diariamente com $mainPain, improvisar soluções para $secondPain e terminar a semana sem previsibilidade.
                
                [DEPOIS]
                Imagine: rotina clara, decisões apoiadas em dados simples e a entrega real da promessa — ${project.mainPromise}
                
                [A PONTE]
                A ponte entre esses dois cenários é o ${project.name}. Feito sob medida para ${project.targetAudience} (${project.ticketPrice}), no tom ${project.toneOfVoice.lowercase()}.
                
                CTA: Dê o primeiro passo hoje e atravesse essa ponte com a nossa equipe.
            """.trimIndent()
        }

        val formattedBody = when (format) {
            CopyFormat.PAGINA_VENDAS -> """
                HEADLINE: Pare de perder tempo e receita com $mainPain.
                SUBHEADLINE: ${project.mainPromise}
                
                ${coreNarrative}
                
                ---
                SEÇÃO DE BENEFÍCIOS:
                • Clareza imediata no dia a dia de ${project.niche}
                • Elimina $secondPain sem curva longa de aprendizado
                • Ideal para ${project.targetAudience}
                
                INVESTIMENTO: ${project.ticketPrice}
                GARANTIA: Teste com tranquilidade e suporte próximo na implementação.$angleLine
            """.trimIndent()

            CopyFormat.ANUNCIO_ADS -> """
                [VARIAÇÃO 1 — META ADS / FEED & REELS]
                Texto principal:
                ${coreNarrative}
                
                Título curto: Conheça o ${project.name}
                Botão sugerido: Saiba mais
                
                ---
                [VARIAÇÃO 2 — GOOGLE ADS / PESQUISA]
                Título 1: ${project.name} | Solução em ${project.niche.take(28)}
                Título 2: Elimine $mainPain Hoje
                Descrição: ${project.mainPromise.take(88)}...$angleLine
            """.trimIndent()

            CopyFormat.SCRIPT_VSL -> """
                [0:00 - 0:20 • GANCHO]
                Se você atua em ${project.niche} e está cansado de $mainPain, os próximos 3 minutos podem mudar seu próximo trimestre.
                
                [0:20 - 1:30 • DESENVOLVIMENTO]
                ${coreNarrative}
                
                [1:30 - 2:15 • PROVA & OFERTA]
                O ${project.name} foi desenhado exatamente para ${project.targetAudience}. Por ${project.ticketPrice}, você tem acesso imediato sem burocracia.
                
                [2:15 - 2:40 • CHAMADA FINAL]
                Clique abaixo enquanto a condição especial está disponível.$angleLine
            """.trimIndent()

            CopyFormat.SEQUENCIA_EMAILS -> """
                E-MAIL 1 — O custo silencioso de $mainPain
                Assunto: Você já calculou quanto isso custa por mês?
                Resumo: Apresenta o problema central e gera identificação com ${project.targetAudience}.
                
                E-MAIL 2 — O erro mais comum em ${project.niche}
                Assunto: Por que mais esforço não resolve $secondPain
                Resumo: Mostra que o segredo está no método, não em trabalhar mais horas.
                
                E-MAIL 3 — Como o ${project.name} funciona na prática
                Assunto: ${project.mainPromise.take(55)}
                Resumo: Demonstração clara do mecanismo e dos benefícios.
                
                E-MAIL 4 — Quebra de objeção (${project.ticketPrice})
                Assunto: "Vale a pena implementar agora?"
                Resumo: Compara o investimento com o custo da inação.
                
                E-MAIL 5 — Convite final (framework ${framework.label})
                Assunto: Última chamada para dar o próximo passo
                Corpo:
                ${coreNarrative}$angleLine
            """.trimIndent()

            CopyFormat.SCRIPT_WHATSAPP -> """
                [MENSAGEM 1 — ABERTURA]
                Olá! Tudo bem? Vi que você atua com ${project.niche} e quis fazer uma pergunta rápida: hoje, $mainPain ainda toma muito tempo por aí?
                
                [MENSAGEM 2 — CONEXÃO APÓS RESPOSTA]
                Faz todo sentido. Muitos clientes com perfil de ${project.targetAudience.take(55)} passam pelo mesmo — principalmente com $secondPain.
                
                [MENSAGEM 3 — APRESENTAÇÃO RÁPIDA]
                No ${project.name}, a gente entrega exatamente isso: ${project.mainPromise}
                O investimento fica em ${project.ticketPrice}.
                
                [MENSAGEM 4 — CTA LEVE]
                Posso te mandar um resumo prático de 2 minutos mostrando como aplicaria no seu cenário?$angleLine
            """.trimIndent()
        }

        return CopyOutput(
            title = "${format.label} — ${framework.label}",
            body = formattedBody,
            framework = framework,
            format = format,
            isSample = true
        )
    }

    override suspend fun refineCopy(
        project: ProjectEntity,
        currentText: String,
        refinement: CopyRefinement,
        targetTone: String?
    ): String {
        delay(480)
        val clean = currentText.trim()
        return when (refinement) {
            CopyRefinement.MORE_PERSUASIVE -> buildString {
                appendLine("🔥 VERSÃO REFORÇADA — MAIOR PERSUASÃO (${project.name})")
                appendLine()
                appendLine("Cada semana adiando essa decisão custa caro — em tempo, energia e vendas perdidas.")
                appendLine()
                appendLine(clean)
                appendLine()
                appendLine("👉 Aja agora: ${project.mainPromise} (Investimento: ${project.ticketPrice}).")
            }.trim()

            CopyRefinement.SHORTEN -> {
                val lines = clean.lines().map { it.trim() }.filter { it.isNotBlank() }
                val condensed = lines.filterIndexed { index, line ->
                    index == 0 || line.startsWith("CTA", true) || line.startsWith("HEADLINE", true) || index % 2 == 1
                }.take(8)
                condensed.joinToString("\n\n") +
                    "\n\n[Resumo direto — ${project.name}: ${project.ticketPrice}]"
            }

            CopyRefinement.CHANGE_TONE -> {
                val tone = targetTone ?: project.toneOfVoice
                buildString {
                    appendLine("[Tom ajustado para: $tone]")
                    appendLine()
                    val adjusted = when {
                        tone.contains("provocativo", true) ->
                            "Vamos direto ao ponto: continuar ignorando isso não é estratégia, é prejuízo.\n\n$clean"
                        tone.contains("executivo", true) ->
                            "Visão executiva para ${project.niche}: eficiência, previsibilidade e retorno mensurável.\n\n$clean"
                        tone.contains("descontraído", true) ->
                            "Papinho reto de quem entende sua rotina: dá para resolver isso de um jeito bem mais leve!\n\n$clean"
                        else ->
                            "Em uma abordagem $tone, o foco está em clareza e confiança para decidir com segurança:\n\n$clean"
                    }
                    append(adjusted)
                }.trim()
            }
        }
    }

    override suspend fun generateSocialPack(project: ProjectEntity, topic: String): SocialPackReport {
        delay(650)
        val focusTopic = topic.trim().ifBlank { extractPains(project).first() }
        val cleanTag = project.name.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "estrategia" }
        val nicheTag = project.niche.split("/", " ").firstOrNull()?.lowercase()?.replace(Regex("[^a-z0-9]"), "") ?: "marketing"

        return SocialPackReport(
            topic = focusTopic,
            carouselSlides = listOf(
                CarouselSlide(1, "Capa", "Por que \"$focusTopic\" ainda trava seu crescimento em ${project.niche}?", "Arraste para descobrir o método prático de 3 etapas."),
                CarouselSlide(2, "Identificação", "O sintoma que quase ninguém enxerga", "Você se esforça mais, contrata ou tenta novas ferramentas, mas o resultado continua oscilando por falta de direção."),
                CarouselSlide(3, "Causa Raiz", "Improviso custa mais caro que processo", "Para ${project.targetAudience.take(65)}, cada tarefa sem padrão drena foco e receita."),
                CarouselSlide(4, "Passo 1", "Elimine o atrito principal", "Mapeie onde o fluxo trava hoje em torno de $focusTopic e simplifique o caminho."),
                CarouselSlide(5, "Passo 2", "Padronize o que gera retorno", "Defina indicadores simples semanais para não depender de memória ou achismos."),
                CarouselSlide(6, "Passo 3", "Apoie-se na solução certa", "${project.name} entrega: ${project.mainPromise.take(90)}"),
                CarouselSlide(7, "CTA", "Quer aplicar isso esta semana?", "Salve este post e comente \"QUERO\" para receber os próximos passos sobre ${project.name}.")
            ),
            reelsScript = ReelsScript(
                hook3s = "(Olhando para a câmera, ritmo firme) \"Se você sofre com $focusTopic, pare de tentar resolver isso do jeito mais difícil.\"",
                contentBody = "A maioria de quem atua em ${project.niche} acha que precisa de mais volume — quando na verdade precisa de clareza.\n\nNo ${project.name}, a lógica é direta: ${project.mainPromise}\n\nEm vez de acumular tarefas soltas, você foca no que realmente destrava resultado.",
                cta = "\"Curtiu? Segue o perfil para mais insights de ${project.niche} e clica no link da bio para conhecer o ${project.name}.\""
            ),
            linkedInPost = """
                Um erro silencioso que vejo toda semana em ${project.niche}: tentar resolver "$focusTopic" adicionando mais complexidade.
                
                Quem lidera ou atua com ${project.targetAudience.take(60)} sabe que a equipe não precisa de mais uma burocracia — precisa de clareza.
                
                3 aprendizados práticos:
                1. Simplifique antes de escalar.
                2. Meça o impacto real, não apenas o esforço.
                3. Escolha soluções que gerem adesão nos primeiros dias.
                
                É com essa mentalidade que construímos o ${project.name}: ${project.mainPromise}
                
                Na sua operação hoje, qual é o maior gargalo em relação a "$focusTopic"? Vamos trocar ideias nos comentários.
            """.trimIndent(),
            caption = "Não deixe \"$focusTopic\" roubar os resultados da sua operação em ${project.niche}. 🚀\n\nQuando você troca o improviso por um processo claro, sobra tempo e previsibilidade. Com o ${project.name}, ${project.mainPromise.replaceFirstChar { it.lowercase() }}\n\nSalve este conteúdo para consultar sempre que precisar e compartilhe com alguém do seu time!",
            hashtags = listOf(
                "#$cleanTag",
                "#$nicheTag",
                "#marketingdigital",
                "#estrategiadenegocios",
                "#crescimentoprevisivel",
                "#gestaocomercial",
                "#produtividade"
            ),
            isSample = true
        )
    }
}
