package com.mindmatrix.arogyasahaya.ui

data class ParsedPrescription(
    val medicineName: String,
    val dosage: String,
    val slot: DoseSlot
)

object LocalPrescriptionAssistant {
    fun parse(input: String): ParsedPrescription? {
        val cleaned = input.trim()
        if (cleaned.isBlank()) return null

        val slot = when {
            cleaned.contains("night", ignoreCase = true) ||
                cleaned.contains("dinner", ignoreCase = true) -> DoseSlot.Night
            cleaned.contains("afternoon", ignoreCase = true) ||
                cleaned.contains("lunch", ignoreCase = true) -> DoseSlot.Afternoon
            else -> DoseSlot.Morning
        }

        val dosage = Regex("""\b\d+(\.\d+)?\s?(mg|ml|tablet|tab|capsule|cap|unit|units)\b""", RegexOption.IGNORE_CASE)
            .find(cleaned)
            ?.value
            ?: "1 tablet"

        val name = cleaned
            .replace(dosage, "", ignoreCase = true)
            .replace(Regex("""\b(morning|afternoon|night|breakfast|lunch|dinner|after|before|food|daily|once|twice)\b""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .ifBlank { cleaned.split(" ").firstOrNull().orEmpty() }

        return ParsedPrescription(
            medicineName = name.take(40),
            dosage = dosage,
            slot = slot
        )
    }
}
