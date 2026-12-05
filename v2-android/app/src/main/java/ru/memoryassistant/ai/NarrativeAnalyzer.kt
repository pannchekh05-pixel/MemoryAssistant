package ru.memoryassistant.ai

import ru.memoryassistant.narrative.NarrativeRecord
import ru.memoryassistant.narrative.StoryMessage

data class AnalysisRequest(
    val chatId: String,
    val messages: List<StoryMessage>,
    val existingRecords: List<NarrativeRecord>
)

data class AnalysisResult(
    val chatId: String,
    val candidates: List<NarrativeRecord>,
    val warnings: List<String> = emptyList()
)

/** Provider-neutral boundary. Implementations must return evidence-backed candidates only. */
interface NarrativeAnalyzer {
    suspend fun analyze(request: AnalysisRequest): AnalysisResult
}

/** Safe default until an AI provider is explicitly configured. Never fabricates memories. */
class DisabledNarrativeAnalyzer : NarrativeAnalyzer {
    override suspend fun analyze(request: AnalysisRequest): AnalysisResult =
        AnalysisResult(
            chatId = request.chatId,
            candidates = emptyList(),
            warnings = listOf("ИИ-анализатор не настроен: смысловые воспоминания пока не создаются.")
        )
}
