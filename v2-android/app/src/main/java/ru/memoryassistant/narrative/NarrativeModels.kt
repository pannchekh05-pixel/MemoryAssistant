package ru.memoryassistant.narrative

/**
 * Typed narrative memory records. All records belong to one chatId.
 * Evidence is retained so later analysis can revise, not silently erase, history.
 */
enum class NarrativeKind { FACT, EVENT, RELATIONSHIP_CHANGE, PROMISE, OPEN_THREAD, SCENE_STATE, CHARACTER_TRAIT }
enum class RecordStatus { CANDIDATE, CONFIRMED, SUPERSEDED, REJECTED }
enum class SpeakerRole { USER, CHARACTER, UNKNOWN }

data class EvidenceRef(
    val messageId: String,
    val excerpt: String,
    val capturedAtEpochMs: Long
)

data class NarrativeRecord(
    val id: String,
    val chatId: String,
    val kind: NarrativeKind,
    val subject: String?,
    val predicate: String,
    val value: String,
    val importance: Int,
    val confidence: Float,
    val status: RecordStatus,
    val evidence: List<EvidenceRef>,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
) {
    init {
        require(chatId.isNotBlank())
        require(predicate.isNotBlank())
        require(value.isNotBlank())
        require(importance in 1..5)
        require(confidence in 0f..1f)
    }
}

data class StoryMessage(
    val id: String,
    val chatId: String,
    val speaker: SpeakerRole,
    val text: String,
    val capturedAtEpochMs: Long
)

data class StorySnapshot(
    val chatId: String,
    val confirmedRecords: List<NarrativeRecord>,
    val recentMessages: List<StoryMessage>,
    val unresolvedThreads: List<NarrativeRecord>
)
