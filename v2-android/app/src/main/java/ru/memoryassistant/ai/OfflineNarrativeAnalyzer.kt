package ru.memoryassistant.ai

import ru.memoryassistant.narrative.EvidenceRef
import ru.memoryassistant.narrative.NarrativeKind
import ru.memoryassistant.narrative.NarrativeRecord
import ru.memoryassistant.narrative.RecordStatus
import ru.memoryassistant.narrative.SpeakerRole
import java.security.MessageDigest

/**
 * Conservative offline extractor for explicit promises only.
 *
 * This is deliberately not a substitute for an LLM: it recognizes a narrow set
 * of literal Russian/English promise markers and emits reviewable candidates
 * with exact source evidence. It never promotes a candidate to CONFIRMED.
 */
class OfflineNarrativeAnalyzer(
    private val now: () -> Long = System::currentTimeMillis
) : NarrativeAnalyzer {

    private val promiseMarkers = listOf(
        Regex("""(?iu)\\b(?:я\\s+)?обещаю\\b"""),
        Regex("""(?iu)\\b(?:я\\s+)?пообещал(?:а|и)?\\b"""),
        Regex("""(?iu)\\b(?:даю\\s+слово|держу\\s+слово)\\b"""),
        Regex("""(?iu)\\b(?:i\\s+promise|i\\s+swear)\\b""")
    )

    override suspend fun analyze(request: AnalysisRequest): AnalysisResult {
        if (request.chatId.isBlank()) {
            return AnalysisResult("", emptyList(), listOf("Не задан идентификатор чата; анализ отменён."))
        }

        val existingKeys = request.existingRecords
            .filter { it.chatId == request.chatId && it.kind == NarrativeKind.PROMISE }
            .map { fingerprint(it.value) }
            .toSet()

        val candidates = mutableListOf<NarrativeRecord>()
        val seen = mutableSetOf<String>()

        request.messages
            .asSequence()
            .filter { it.chatId == request.chatId }
            .filter { it.text.isNotBlank() }
            .forEach { message ->
                splitSentences(message.text).forEach { sentence ->
                    if (promiseMarkers.any { it.containsMatchIn(sentence) }) {
                        val normalized = sentence.trim().take(500)
                        val key = fingerprint(normalized)
                        if (key !in existingKeys && seen.add(key)) {
                            val timestamp = message.capturedAtEpochMs
                            val speaker = when (message.speaker) {
                                SpeakerRole.USER -> "Пользователь"
                                SpeakerRole.CHARACTER -> "Персонаж"
                                SpeakerRole.UNKNOWN -> "Автор не определён"
                            }
                            candidates += NarrativeRecord(
                                id = "offline-promise-$key",
                                chatId = request.chatId,
                                kind = NarrativeKind.PROMISE,
                                subject = speaker,
                                predicate = "Явное обещание в сообщении",
                                value = normalized,
                                importance = 4,
                                confidence = 0.78f,
                                status = RecordStatus.CANDIDATE,
                                evidence = listOf(
                                    EvidenceRef(
                                        messageId = message.id,
                                        excerpt = normalized,
                                        capturedAtEpochMs = timestamp
                                    )
                                ),
                                createdAtEpochMs = now(),
                                updatedAtEpochMs = now()
                            )
                        }
                    }
                }
            }

        return AnalysisResult(
            chatId = request.chatId,
            candidates = candidates,
            warnings = if (candidates.isEmpty()) emptyList() else listOf(
                "Офлайн-анализатор нашёл буквальные маркеры обещаний. Проверь кандидатов: они не подтверждаются автоматически."
            )
        )
    }

    private fun splitSentences(text: String): List<String> =
        text.split(Regex("""(?<=[.!?…])\\s+|\\n+"""))
            .map(String::trim)
            .filter(String::isNotEmpty)

    private fun fingerprint(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(value.lowercase().replace(Regex("""\\s+"""), " ").trim().toByteArray(Charsets.UTF_8))
        return bytes.take(12).joinToString("") { "%02x".format(it) }
    }
}
