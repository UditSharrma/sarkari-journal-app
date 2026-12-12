
package com.sarkarijournal.app

data class JobCategory(
    val title: String,
    val icon: SJIcon
)

data class JournalUpdate(
    val id: Int,
    val title: String,
    val category: String,
    val icon: SJIcon,
    val excerpt: String = "",
    val link: String = "",
    val date: String = ""
)

val homeCategories = listOf(
    JobCategory("Latest Jobs", SJIcon.Jobs),
    JobCategory("Admit Card", SJIcon.AdmitCard),
    JobCategory("Results", SJIcon.Results),
    JobCategory("Answer Key", SJIcon.Key),
    JobCategory("Syllabus", SJIcon.Book),
    JobCategory("View All", SJIcon.Grid)
)

val updateFilters = listOf(
    "All Updates",
    "Latest Jobs",
    "Results",
    "Admit Card",
    "Answer Key",
    "Syllabus"
)
