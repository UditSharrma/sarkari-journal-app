package com.sarkarijournal.app
object CategoryMapping{
    private val categories = linkedMapOf(
        "Admit Card" to 1554,
        "Results" to 2251,
        "Syllabus" to 447,
        "Admission" to 469,
        "Latest Jobs" to 1567,
        "Apply Online / Documents" to 69
    )
    fun normalize(label: String): String =
        when (label.trim().lowercase()) {

            "all updates", "view all" -> "All Updates"
            "jobs", "latest jobs" -> "Latest Jobs"
            "result", "results" -> "Results"
            "admit card" -> "Admit Card"
            "syllabus" -> "Syllabus"
            "admission" -> "Admission"

            "apply online", "apply online / documents" ->
                "Apply Online / Documents"

            "answer key" -> "Answer Key"

            else -> label.trim()
        }

    fun categoryId(label: String): Int? =
        categories[normalize(label)]

    fun isSupported(label: String): Boolean =
        normalize(label) == "All Updates" ||
                categoryId(label) != null

    fun labelFor(
        ids: List<Int>,
        preferred: String
    ): String {

        val normalized = normalize(preferred)

        if (categoryId(normalized)?.let {
                it in ids
            } == true) {
            return normalized
        }
        return categories.entries
            .firstOrNull { it.value in ids }
            ?.key ?: "Other Updates"
    }
    fun iconFor(label: String): SJIcon =
        when (label) {
            "Latest Jobs" -> SJIcon.Jobs
            "Admit Card" -> SJIcon.AdmitCard
            "Results" -> SJIcon.Results
            "Answer Key" -> SJIcon.Key
            else -> SJIcon.Book
        }
}