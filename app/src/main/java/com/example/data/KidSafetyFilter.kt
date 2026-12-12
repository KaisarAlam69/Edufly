package com.example.data

object KidSafetyFilter {
    private val blockedTerms = setOf(
        "fuck", "shit", "bitch", "asshole", "bastard", "dick", "porn", "sex",
        "nude", "naked", "kill", "murder", "suicide", "drugs", "cocaine",
        "weed", "alcohol", "beer", "vodka", "gamble", "betting", "casino",
        "stupid", "idiot", "dumb", "loser", "hate", "shut up", "damn", "hell",
        "crap", "wtf", "stfu", "bc", "mc", "chutiya", "madarchod", "behenchod",
        "harami", "kamina", "gandu", "saala", "bakwas"
    )

    private val contactPattern = Regex(
        "(https?://\\S+|www\\.\\S+|\\b\\d{10}\\b|@[a-zA-Z0-9_]{3,}|whatsapp|telegram|instagram\\.com|snapchat)",
        RegexOption.IGNORE_CASE
    )

    data class FilterResult(
        val isClean: Boolean,
        val friendlyMessage: String = ""
    )

    fun checkText(input: String, allowCodeUrls: Boolean = false): FilterResult {
        val normalized = input.lowercase().trim()
        if (normalized.isEmpty()) {
            return FilterResult(false, "Please type something positive first!")
        }
        val words = normalized.split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }
        val hitWord = blockedTerms.firstOrNull { term ->
            if (term.contains(" ")) normalized.contains(term) else words.contains(term)
        }
        if (hitWord != null) {
            return FilterResult(
                isClean = false,
                friendlyMessage = "Let's keep EduFly Golden & Clean! Please remove unkind or unsafe words."
            )
        }
        if (!allowCodeUrls && contactPattern.containsMatchIn(normalized)) {
            return FilterResult(
                isClean = false,
                friendlyMessage = "For kid safety, please don't share phone numbers, social handles, or external links!"
            )
        }
        return FilterResult(true)
    }
}
