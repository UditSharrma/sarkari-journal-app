package com.sarkarijournal.app

data class JobCategory(
    val title: String,
    val icon: SJIcon
)

data class JournalUpdate(
    val id: Int,
    val title: String,
    val category: String,
    val icon: SJIcon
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

val sampleUpdates = listOf(
    JournalUpdate(
        1,
        "SSC Recruitment - Sample Notification",
        "Latest Jobs",
        SJIcon.Jobs
    ),
    JournalUpdate(
        2,
        "Railway Recruitment - Sample Update",
        "Latest Jobs",
        SJIcon.Jobs
    ),
    JournalUpdate(
        3,
        "UP Police - Sample Admit Card",
        "Admit Card",
        SJIcon.AdmitCard
    ),
    JournalUpdate(
        4,
        "SSC Examination - Sample Result",
        "Results",
        SJIcon.Results
    ),
    JournalUpdate(
        5,
        "Examination - Sample Answer Key",
        "Answer Key",
        SJIcon.Key
    ),
    JournalUpdate(
        6,
        "Competitive Examination - Sample Syllabus",
        "Syllabus",
        SJIcon.Book
    )
)