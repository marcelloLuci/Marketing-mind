package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AssetCategory
import com.example.data.model.CopyFormat
import com.example.data.model.CopyFramework
import com.example.data.model.CopyRefinement
import com.example.data.model.FunnelReport
import com.example.data.model.FunnelType
import com.example.data.model.IcpReport
import com.example.data.model.MarketAnalysisReport
import com.example.data.model.ProjectEntity
import com.example.data.model.SavedAssetEntity
import com.example.data.model.SocialPackReport
import com.example.data.model.StudioModule
import com.example.data.repository.AiRepository
import com.example.data.repository.MarketMindRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ModuleOutputs(
    val icpReport: IcpReport? = null,
    val marketReport: MarketAnalysisReport? = null,
    val funnelReport: FunnelReport? = null,
    val copyTitle: String = "",
    val copyText: String = "",
    val copyIsSample: Boolean = false,
    val socialReport: SocialPackReport? = null
)

data class StudioUiState(
    val selectedModule: StudioModule = StudioModule.DNA,
    val projects: List<ProjectEntity> = emptyList(),
    val activeProject: ProjectEntity? = null,
    val savedAssets: List<SavedAssetEntity> = emptyList(),
    val isPlaceholderAi: Boolean = true,
    val isGeneratingIcp: Boolean = false,
    val isGeneratingMarket: Boolean = false,
    val isGeneratingFunnel: Boolean = false,
    val selectedFunnelType: FunnelType = FunnelType.PERPETUO,
    val isGeneratingCopy: Boolean = false,
    val isRefiningCopy: Boolean = false,
    val selectedFramework: CopyFramework = CopyFramework.PAS,
    val selectedFormat: CopyFormat = CopyFormat.PAGINA_VENDAS,
    val copyExtraContext: String = "",
    val isGeneratingSocial: Boolean = false,
    val socialTopic: String = "",
    val vaultQuery: String = "",
    val vaultCategoryFilter: AssetCategory? = null,
    val vaultOnlyActiveProject: Boolean = false,
    val outputs: ModuleOutputs = ModuleOutputs(),
    val errorMessage: String? = null
) {
    val filteredAssets: List<SavedAssetEntity>
        get() = savedAssets.filter { asset ->
            val matchesProject = !vaultOnlyActiveProject || activeProject == null || asset.projectId == activeProject.id
            val matchesCategory = vaultCategoryFilter == null || asset.category.equals(vaultCategoryFilter.label, ignoreCase = true)
            val q = vaultQuery.trim()
            val matchesQuery = q.isEmpty() ||
                asset.title.contains(q, ignoreCase = true) ||
                asset.content.contains(q, ignoreCase = true) ||
                asset.projectName.contains(q, ignoreCase = true)
            matchesProject && matchesCategory && matchesQuery
        }
}

class MarketMindViewModel(
    private val repository: MarketMindRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _selectedModule = MutableStateFlow(StudioModule.DNA)
    private val _outputsByProject = MutableStateFlow<Map<String, ModuleOutputs>>(emptyMap())
    private val _localUiState = MutableStateFlow(StudioUiState(isPlaceholderAi = aiRepository.isUsingPlaceholderMode))

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val uiState: StateFlow<StudioUiState> = combine(
        repository.projects,
        repository.activeProjectId,
        repository.savedAssets,
        _selectedModule,
        combine(_outputsByProject, _localUiState) { outputs, local -> outputs to local }
    ) { projects, activeId, assets, module, (outputsMap, local) ->
        val activeProject = projects.firstOrNull { it.id == activeId } ?: projects.firstOrNull()
        val activeOutputs = activeProject?.let { outputsMap[it.id] } ?: ModuleOutputs()
        local.copy(
            selectedModule = module,
            projects = projects,
            activeProject = activeProject,
            savedAssets = assets,
            outputs = activeOutputs,
            isPlaceholderAi = aiRepository.isUsingPlaceholderMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StudioUiState(isPlaceholderAi = aiRepository.isUsingPlaceholderMode)
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectModule(module: StudioModule) {
        _selectedModule.value = module
    }

    fun selectProject(projectId: String) {
        repository.setActiveProjectId(projectId)
    }

    fun saveProject(project: ProjectEntity, isNew: Boolean = false) {
        viewModelScope.launch {
            repository.saveProject(project)
            if (isNew) {
                repository.setActiveProjectId(project.id)
                _snackbarEvents.emit("Novo projeto \"${project.name}\" criado e ativado")
            } else {
                _snackbarEvents.emit("Projeto \"${project.name}\" atualizado no Cérebro")
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            _outputsByProject.update { it - projectId }
            _snackbarEvents.emit("Projeto removido")
        }
    }

    private fun updateOutputs(projectId: String, transform: (ModuleOutputs) -> ModuleOutputs) {
        _outputsByProject.update { map ->
            val current = map[projectId] ?: ModuleOutputs()
            map + (projectId to transform(current))
        }
    }

    fun generateIcp() {
        val project = uiState.value.activeProject ?: return
        viewModelScope.launch {
            _localUiState.update { it.copy(isGeneratingIcp = true, errorMessage = null) }
            try {
                val report = aiRepository.generateIcp(project)
                updateOutputs(project.id) { it.copy(icpReport = report) }
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                android.util.Log.e("MarketMindVM", "ICP generation timed out", e)
                _snackbarEvents.emit("Tempo esgotado ao gerar ICP. Tente novamente.")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("MarketMindVM", "ICP generation failed", e)
                _snackbarEvents.emit("Erro ao gerar ICP: ${e.localizedMessage ?: "tente novamente"}")
            } finally {
                _localUiState.update { it.copy(isGeneratingIcp = false) }
            }
        }
    }

    fun generateMarketAnalysis() {
        val project = uiState.value.activeProject ?: return
        viewModelScope.launch {
            _localUiState.update { it.copy(isGeneratingMarket = true, errorMessage = null) }
            try {
                val report = aiRepository.generateMarketAnalysis(project)
                updateOutputs(project.id) { it.copy(marketReport = report) }
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                android.util.Log.e("MarketMindVM", "Market analysis timed out", e)
                _snackbarEvents.emit("Tempo esgotado na análise de mercado. Tente novamente.")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("MarketMindVM", "Market analysis failed", e)
                _snackbarEvents.emit("Erro na análise: ${e.localizedMessage ?: "tente novamente"}")
            } finally {
                _localUiState.update { it.copy(isGeneratingMarket = false) }
            }
        }
    }

    fun selectFunnelType(type: FunnelType) {
        _localUiState.update { it.copy(selectedFunnelType = type) }
    }

    fun generateFunnel() {
        val project = uiState.value.activeProject ?: return
        val type = uiState.value.selectedFunnelType
        viewModelScope.launch {
            _localUiState.update { it.copy(isGeneratingFunnel = true, errorMessage = null) }
            try {
                val report = aiRepository.generateFunnel(project, type)
                updateOutputs(project.id) { it.copy(funnelReport = report) }
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                android.util.Log.e("MarketMindVM", "Funnel generation timed out", e)
                _snackbarEvents.emit("Tempo esgotado ao gerar funil. Tente novamente.")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("MarketMindVM", "Funnel generation failed", e)
                _snackbarEvents.emit("Erro ao gerar funil: ${e.localizedMessage ?: "tente novamente"}")
            } finally {
                _localUiState.update { it.copy(isGeneratingFunnel = false) }
            }
        }
    }

    fun selectCopyFramework(framework: CopyFramework) {
        _localUiState.update { it.copy(selectedFramework = framework) }
    }

    fun selectCopyFormat(format: CopyFormat) {
        _localUiState.update { it.copy(selectedFormat = format) }
    }

    fun updateCopyExtraContext(value: String) {
        _localUiState.update { it.copy(copyExtraContext = value) }
    }

    fun updateCopyText(text: String) {
        val project = uiState.value.activeProject ?: return
        updateOutputs(project.id) { it.copy(copyText = text) }
    }

    fun generateCopy() {
        val project = uiState.value.activeProject ?: return
        val state = uiState.value
        viewModelScope.launch {
            _localUiState.update { it.copy(isGeneratingCopy = true, errorMessage = null) }
            try {
                val output = aiRepository.generateCopy(
                    project = project,
                    framework = state.selectedFramework,
                    format = state.selectedFormat,
                    extraContext = state.copyExtraContext
                )
                updateOutputs(project.id) {
                    it.copy(
                        copyTitle = output.title,
                        copyText = output.body,
                        copyIsSample = output.isSample
                    )
                }
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                android.util.Log.e("MarketMindVM", "Copy generation timed out", e)
                _snackbarEvents.emit("Tempo esgotado ao gerar copy. Tente novamente.")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("MarketMindVM", "Copy generation failed", e)
                _snackbarEvents.emit("Erro ao gerar copy: ${e.localizedMessage ?: "tente novamente"}")
            } finally {
                _localUiState.update { it.copy(isGeneratingCopy = false) }
            }
        }
    }

    fun refineCopy(refinement: CopyRefinement, targetTone: String? = null) {
        val project = uiState.value.activeProject ?: return
        val currentText = uiState.value.outputs.copyText
        if (currentText.isBlank()) {
            viewModelScope.launch { _snackbarEvents.emit("Gere ou escreva uma copy primeiro.") }
            return
        }
        viewModelScope.launch {
            _localUiState.update { it.copy(isRefiningCopy = true) }
            try {
                val updated = aiRepository.refineCopy(project, currentText, refinement, targetTone)
                updateOutputs(project.id) { it.copy(copyText = updated) }
                _snackbarEvents.emit("Copy ajustada: ${refinement.label}")
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                android.util.Log.e("MarketMindVM", "Copy refinement timed out", e)
                _snackbarEvents.emit("Tempo esgotado ao refinar copy. Tente novamente.")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("MarketMindVM", "Copy refinement failed", e)
                _snackbarEvents.emit("Erro ao refinar copy: ${e.localizedMessage ?: "tente novamente"}")
            } finally {
                _localUiState.update { it.copy(isRefiningCopy = false) }
            }
        }
    }

    fun updateSocialTopic(topic: String) {
        _localUiState.update { it.copy(socialTopic = topic) }
    }

    fun generateSocialPack() {
        val project = uiState.value.activeProject ?: return
        val topic = uiState.value.socialTopic
        viewModelScope.launch {
            _localUiState.update { it.copy(isGeneratingSocial = true, errorMessage = null) }
            try {
                val report = aiRepository.generateSocialPack(project, topic)
                updateOutputs(project.id) { it.copy(socialReport = report) }
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                android.util.Log.e("MarketMindVM", "Social pack timed out", e)
                _snackbarEvents.emit("Tempo esgotado ao gerar conteúdo social. Tente novamente.")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("MarketMindVM", "Social pack failed", e)
                _snackbarEvents.emit("Erro ao gerar conteúdo social: ${e.localizedMessage ?: "tente novamente"}")
            } finally {
                _localUiState.update { it.copy(isGeneratingSocial = false) }
            }
        }
    }

    fun updateVaultQuery(query: String) {
        _localUiState.update { it.copy(vaultQuery = query) }
    }

    fun selectVaultCategory(category: AssetCategory?) {
        _localUiState.update { it.copy(vaultCategoryFilter = category) }
    }

    fun toggleVaultActiveProjectOnly() {
        _localUiState.update { it.copy(vaultOnlyActiveProject = !it.vaultOnlyActiveProject) }
    }

    fun saveToVault(category: AssetCategory, title: String, content: String) {
        val project = uiState.value.activeProject ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.saveAsset(project, category, title, content)
            _snackbarEvents.emit("Salvo no Cofre de Ativos (${category.label})")
        }
    }

    fun updateSavedAsset(asset: SavedAssetEntity) {
        viewModelScope.launch {
            repository.updateAsset(asset)
            _snackbarEvents.emit("Ativo atualizado no Cofre")
        }
    }

    fun deleteSavedAsset(id: String) {
        viewModelScope.launch {
            repository.deleteAsset(id)
            _snackbarEvents.emit("Ativo excluído do Cofre")
        }
    }

    fun notifyMessage(message: String) {
        viewModelScope.launch { _snackbarEvents.emit(message) }
    }

    class Factory(
        private val repository: MarketMindRepository,
        private val aiRepository: AiRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MarketMindViewModel(repository, aiRepository) as T
        }
    }
}
