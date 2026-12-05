package ru.memoryassistant.narrative

/**
 * Conservative, deterministic guardrail builder. This does not invent plot:
 * it reminds the roleplay model of continuity and agency constraints.
 */
class StoryDirector {
    fun buildGuidance(snapshot: StorySnapshot): String {
        val records = snapshot.confirmedRecords.filter { it.chatId == snapshot.chatId }
        val threads = snapshot.unresolvedThreads.filter { it.chatId == snapshot.chatId }
        return buildString {
            appendLine("[OOC — естественное развитие истории]")
            appendLine("Продолжай сцену из текущего положения, не перескакивай через важные последствия.")
            appendLine("Каждое значимое событие должно иметь понятную причину и влиять на дальнейшие реакции.")
            appendLine("Сохраняй темп: доверие, привязанность, прощение и вражда меняются постепенно, через поступки.")
            appendLine("У персонажей есть собственные цели, границы и право не соглашаться, отказывать и ошибаться.")
            appendLine("Не навязывай внезапные признания, конфликты, примирения или сюжетные повороты без основания.")
            appendLine("Не описывай мысли, чувства, решения или действия за роль пользователя.")
            if (threads.isNotEmpty()) {
                appendLine("Не потеряй незавершённые сюжетные линии:")
                threads.take(6).forEach { appendLine("- ${it.predicate}: ${it.value}") }
            }
            if (records.isNotEmpty()) {
                appendLine("Учитывай подтверждённые последствия:")
                records.sortedByDescending { it.importance }.take(8)
                    .forEach { appendLine("- ${it.predicate}: ${it.value}") }
            }
        }.trim()
    }
}
