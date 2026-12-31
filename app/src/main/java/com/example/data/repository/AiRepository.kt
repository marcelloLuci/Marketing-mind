package com.example.data.repository

import com.example.data.model.CopyFormat
import com.example.data.model.CopyFramework
import com.example.data.model.CopyOutput
import com.example.data.model.CopyRefinement
import com.example.data.model.FunnelReport
import com.example.data.model.FunnelType
import com.example.data.model.IcpReport
import com.example.data.model.MarketAnalysisReport
import com.example.data.model.ProjectEntity
import com.example.data.model.SocialPackReport

interface AiRepository {
    val isUsingPlaceholderMode: Boolean

    suspend fun generateIcp(project: ProjectEntity): IcpReport

    suspend fun generateMarketAnalysis(project: ProjectEntity): MarketAnalysisReport

    suspend fun generateFunnel(project: ProjectEntity, funnelType: FunnelType): FunnelReport

    suspend fun generateCopy(
        project: ProjectEntity,
        framework: CopyFramework,
        format: CopyFormat,
        extraContext: String
    ): CopyOutput

    suspend fun refineCopy(
        project: ProjectEntity,
        currentText: String,
        refinement: CopyRefinement,
        targetTone: String? = null
    ): String

    suspend fun generateSocialPack(
        project: ProjectEntity,
        topic: String
    ): SocialPackReport
}
