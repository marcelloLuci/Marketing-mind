package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ProjectEntity
import com.example.data.model.StudioModule
import com.example.ui.components.MarketMindShell
import com.example.ui.components.ProjectEditorSheet
import com.example.ui.components.ProjectSwitcherSheet
import com.example.ui.screens.CopyStudioScreen
import com.example.ui.screens.DnaScreen
import com.example.ui.screens.FunnelScreen
import com.example.ui.screens.MarketAnalysisScreen
import com.example.ui.screens.SocialHubScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.state.MarketMindViewModel
import com.example.ui.theme.MarketMindTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as MarketMindApp).container

        setContent {
            MarketMindTheme {
                val studioViewModel: MarketMindViewModel = viewModel(
                    factory = MarketMindViewModel.Factory(
                        repository = appContainer.marketMindRepository,
                        aiRepository = appContainer.aiRepository
                    )
                )
                MarketMindRoot(viewModel = studioViewModel)
            }
        }
    }
}

@Composable
private fun MarketMindRoot(viewModel: MarketMindViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showProjectSwitcher by remember { mutableStateOf(false) }
    var showProjectEditor by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Back from secondary modules returns to Module 1 (DNA & ICP)
    BackHandler(enabled = uiState.selectedModule != StudioModule.DNA) {
        viewModel.selectModule(StudioModule.DNA)
    }

    if (showProjectSwitcher) {
        ProjectSwitcherSheet(
            projects = uiState.projects,
            activeProjectId = uiState.activeProject?.id,
            onSelectProject = viewModel::selectProject,
            onCreateNew = {
                editingProject = null
                showProjectEditor = true
            },
            onEditProject = { project ->
                editingProject = project
                showProjectEditor = true
            },
            onDeleteProject = { project ->
                viewModel.deleteProject(project.id)
            },
            onDismiss = { showProjectSwitcher = false }
        )
    }

    if (showProjectEditor) {
        ProjectEditorSheet(
            initialProject = editingProject,
            onSave = { project, isNew -> viewModel.saveProject(project, isNew) },
            onDismiss = { showProjectEditor = false }
        )
    }

    MarketMindShell(
        selectedModule = uiState.selectedModule,
        activeProject = uiState.activeProject,
        vaultCount = uiState.savedAssets.size,
        isPlaceholderAi = uiState.isPlaceholderAi,
        snackbarHostState = snackbarHostState,
        onSelectModule = viewModel::selectModule,
        onOpenProjectSwitcher = { showProjectSwitcher = true },
        onCreateProject = {
            editingProject = null
            showProjectEditor = true
        }
    ) {
        when (uiState.selectedModule) {
            StudioModule.DNA -> DnaScreen(
                uiState = uiState,
                onSaveProject = { viewModel.saveProject(it, isNew = false) },
                onGenerateIcp = viewModel::generateIcp,
                onSaveToVault = viewModel::saveToVault,
                onNotify = viewModel::notifyMessage
            )

            StudioModule.MARKET -> MarketAnalysisScreen(
                uiState = uiState,
                onGenerate = viewModel::generateMarketAnalysis,
                onSaveToVault = viewModel::saveToVault,
                onNotify = viewModel::notifyMessage
            )

            StudioModule.FUNNEL -> FunnelScreen(
                uiState = uiState,
                onSelectFunnelType = viewModel::selectFunnelType,
                onGenerateFunnel = viewModel::generateFunnel,
                onSaveToVault = viewModel::saveToVault,
                onNotify = viewModel::notifyMessage
            )

            StudioModule.COPY -> CopyStudioScreen(
                uiState = uiState,
                onSelectFramework = viewModel::selectCopyFramework,
                onSelectFormat = viewModel::selectCopyFormat,
                onUpdateExtraContext = viewModel::updateCopyExtraContext,
                onUpdateCopyText = viewModel::updateCopyText,
                onGenerateCopy = viewModel::generateCopy,
                onRefineCopy = viewModel::refineCopy,
                onSaveToVault = viewModel::saveToVault,
                onNotify = viewModel::notifyMessage
            )

            StudioModule.SOCIAL -> SocialHubScreen(
                uiState = uiState,
                onUpdateTopic = viewModel::updateSocialTopic,
                onGenerateSocial = viewModel::generateSocialPack,
                onSaveToVault = viewModel::saveToVault,
                onNotify = viewModel::notifyMessage
            )

            StudioModule.VAULT -> VaultScreen(
                uiState = uiState,
                onUpdateQuery = viewModel::updateVaultQuery,
                onSelectCategory = viewModel::selectVaultCategory,
                onToggleActiveProjectOnly = viewModel::toggleVaultActiveProjectOnly,
                onUpdateAsset = viewModel::updateSavedAsset,
                onDeleteAsset = viewModel::deleteSavedAsset,
                onNotify = viewModel::notifyMessage
            )
        }
    }
}
