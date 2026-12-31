package com.example.data.repository

import android.content.Context
import com.example.data.db.ProjectDao
import com.example.data.db.SavedAssetDao
import com.example.data.model.AssetCategory
import com.example.data.model.ProjectEntity
import com.example.data.model.SavedAssetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val PREFS_NAME = "marketmind_prefs"
private const val KEY_ACTIVE_PROJECT_ID = "active_project_id"

class MarketMindRepository(
    context: Context,
    private val projectDao: ProjectDao,
    private val savedAssetDao: SavedAssetDao
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val projects: Flow<List<ProjectEntity>> = projectDao.observeAll()
    val savedAssets: Flow<List<SavedAssetEntity>> = savedAssetDao.observeAll()

    private val _activeProjectId = MutableStateFlow(prefs.getString(KEY_ACTIVE_PROJECT_ID, null))
    val activeProjectId: StateFlow<String?> = _activeProjectId.asStateFlow()

    suspend fun ensureSeeded() {
        if (projectDao.count() == 0) {
            val defaultProject = ProjectEntity(
                id = "seed-fluxopro-crm",
                name = "FluxoPro CRM",
                niche = "Software B2B / SaaS para Vendas Consultivas",
                ticketPrice = "R$ 297/mês por equipe (até 5 usuários)",
                mainPromise = "Organize seu funil comercial, reduza em 40% os leads esquecidos e feche mais contratos em menos de 14 dias — sem planilhas complexas.",
                targetAudience = "Gestores comerciais, donos de agências, consultorias e pequenas empresas B2B com times de 2 a 20 vendedores.",
                mainPains = "Leads perdidos no WhatsApp, falta de previsibilidade de receita, vendedores que não atualizam o CRM, follow-ups manuais e retrabalho em relatórios semanais.",
                toneOfVoice = "Consultivo e confiante"
            )
            projectDao.upsert(defaultProject)
            setActiveProjectId(defaultProject.id)

            if (savedAssetDao.count() == 0) {
                savedAssetDao.upsert(
                    SavedAssetEntity(
                        id = "seed-asset-icp",
                        projectId = defaultProject.id,
                        projectName = defaultProject.name,
                        category = AssetCategory.ICP.label,
                        title = "ICP Base — Gestores Comerciais B2B",
                        content = """
                            # ICP Base — FluxoPro CRM
                            
                            ## Dores Profundas
                            - Perda silenciosa de oportunidades quentes por falta de follow-up estruturado
                            - Reuniões comerciais baseadas em achismos em vez de pipeline confiável
                            - Resistência do time em alimentar CRMs lentos e cheios de campos obrigatórios
                            
                            ## Desejos Ocultos
                            - Ter previsibilidade de faturamento até o final do mês
                            - Assumir papel estratégico de liderança sem microgerenciar planilhas
                            - Escalar o time comercial sem multiplicar o caos operacional
                            
                            ## Nível de Consciência
                            Consciente da Solução — já sabe que precisa de um CRM, mas teme baixa adesão da equipe.
                        """.trimIndent()
                    )
                )
                savedAssetDao.upsert(
                    SavedAssetEntity(
                        id = "seed-asset-copy",
                        projectId = defaultProject.id,
                        projectName = defaultProject.name,
                        category = AssetCategory.COPY.label,
                        title = "Anúncio Meta Ads — Leads Perdidos (PAS)",
                        content = """
                            Quantos contratos sua equipe deixou na mesa este mês só porque ninguém respondeu o lead na hora certa?
                            
                            Quando as negociações ficam espalhadas entre WhatsApp, cadernos e planilhas, a venda depende da memória de cada vendedor — e não de um processo.
                            
                            O FluxoPro CRM centraliza seu funil em uma visão simples que seu time realmente usa. Configure em menos de 14 dias e reduza em até 40% os leads esquecidos.
                            
                            CTA: Solicite uma demonstração gratuita e veja seu pipeline organizado hoje mesmo.
                        """.trimIndent()
                    )
                )
            }
        } else if (_activeProjectId.value == null) {
            projectDao.getAll().firstOrNull()?.let { setActiveProjectId(it.id) }
        }
    }

    fun setActiveProjectId(id: String) {
        _activeProjectId.value = id
        prefs.edit().putString(KEY_ACTIVE_PROJECT_ID, id).apply()
    }

    suspend fun saveProject(project: ProjectEntity) {
        projectDao.upsert(project.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteProject(projectId: String) {
        projectDao.deleteById(projectId)
        val remaining = projectDao.getAll()
        if (_activeProjectId.value == projectId) {
            val nextId = remaining.firstOrNull()?.id
            _activeProjectId.value = nextId
            prefs.edit().putString(KEY_ACTIVE_PROJECT_ID, nextId).apply()
        }
    }

    suspend fun saveAsset(
        project: ProjectEntity,
        category: AssetCategory,
        title: String,
        content: String
    ): SavedAssetEntity {
        val asset = SavedAssetEntity(
            projectId = project.id,
            projectName = project.name,
            category = category.label,
            title = title.trim().ifBlank { "${category.label} — ${project.name}" },
            content = content.trim()
        )
        savedAssetDao.upsert(asset)
        return asset
    }

    suspend fun updateAsset(asset: SavedAssetEntity) {
        savedAssetDao.upsert(asset.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteAsset(id: String) {
        savedAssetDao.deleteById(id)
    }
}
