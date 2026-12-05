package ru.memoryassistant.memory

import ru.memoryassistant.narrative.NarrativeRecord
import ru.memoryassistant.narrative.RecordStatus
import ru.memoryassistant.narrative.StorySnapshot
import ru.memoryassistant.narrative.SpeakerRole

/** Builds a bounded, chat-isolated context packet from confirmed memories only. */
class MemoryContextComposer {
    fun compose(snapshot: StorySnapshot, maxRecords: Int = 18, maxRecentMessages: Int = 10): String {
        val records = snapshot.confirmedRecords
            .filter { it.chatId == snapshot.chatId && it.status == RecordStatus.CONFIRMED }
            .sortedWith(compareByDescending<NarrativeRecord> { it.importance }.thenByDescending { it.updatedAtEpochMs })
            .take(maxRecords)
        val recent = snapshot.recentMessages
            .filter { it.chatId == snapshot.chatId }
            .takeLast(maxRecentMessages)

        return buildString {
            appendLine("[OOC — краткая внешняя память этой истории]")
            appendLine("Используй сведения как контекст, не пересказывай их без необходимости.")
            if (records.isNotEmpty()) {
                appendLine("Подтверждённые воспоминания:")
                records.forEach { appendLine("- ${it.predicate}: ${it.value}") }
            }
            if (recent.isNotEmpty()) {
                appendLine("Последние сообщения:")
                recent.forEach { message ->
                    val speaker = when (message.speaker) {
                        SpeakerRole.USER -> "Пользователь"
                        SpeakerRole.CHARACTER -> "Персонаж"
                        SpeakerRole.UNKNOWN -> "Автор не определён"
                    }
                    appendLine("- $speaker: ${message.text}")
                }
            }
        }.trim()
    }
}
