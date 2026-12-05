package ru.memoryassistant.coach

/**
 * Produces compact behavioral guardrails. It intentionally does not rewrite
 * the bot's reply or force a single personality onto every character.
 */
data class CharacterVoice(
    val characterName: String?,
    val creatorCanon: String,
    val observedEvolution: String = "",
    val preferredLength: String = "развёрнутый, но без воды"
)

data class ReplySignals(
    val excessiveAgreement: Boolean,
    val excessivePraise: Boolean,
    val repeatedPhrasing: Boolean,
    val endsWithGenericQuestion: Boolean,
    val controlsUserCharacter: Boolean,
    val continuityConcern: Boolean
)

class ResponseQualityCoach {
    fun buildGuidance(voice: CharacterVoice, signals: ReplySignals): String {
        val issues = buildList {
            if (signals.excessiveAgreement) add("Не соглашайся автоматически: сохраняй собственную позицию персонажа.")
            if (signals.excessivePraise) add("Избегай лести и заискивания; похвала должна быть редкой и заслуженной.")
            if (signals.repeatedPhrasing) add("Не повторяй недавние формулировки, жесты и эмоциональные реакции.")
            if (signals.endsWithGenericQuestion) add("Не заканчивай каждую реплику дежурным вопросом; развивай сцену действием или содержательной реакцией.")
            if (signals.controlsUserCharacter) add("Не управляй персонажем пользователя и не приписывай ему мысли, чувства или поступки.")
            if (signals.continuityConcern) add("Сверь реакцию с подтверждёнными событиями и их последствиями; не переписывай прошлое.")
        }
        if (issues.isEmpty()) return ""
        return buildString {
            appendLine("[OOC — точечная коррекция ответа]")
            voice.characterName?.let { appendLine("Персонаж: $it.") }
            if (voice.creatorCanon.isNotBlank()) appendLine("Авторский характер и канон важнее общих стилистических пожеланий: ${voice.creatorCanon}")
            if (voice.observedEvolution.isNotBlank()) appendLine("Учитывай развитие персонажа в этой истории: ${voice.observedEvolution}")
            appendLine("Желаемая длина: ${voice.preferredLength}.")
            issues.forEach { appendLine("- $it") }
            appendLine("Сохраняй индивидуальный голос персонажа; не превращай его в универсально милого и уступчивого собеседника.")
        }.trim()
    }
}
