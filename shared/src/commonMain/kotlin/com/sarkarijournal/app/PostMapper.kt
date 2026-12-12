
package com.sarkarijournal.app

import com.sarkarijournal.app.com.sarkarijournal.app.network.WordPressPost

object PostMapper {

    private val tags = Regex("<[^>]*>")

    private val entities = Regex(
        "&(#x[0-9a-fA-F]+|#[0-9]+|amp|lt|gt|quot|apos|nbsp|ndash|mdash|lsquo|rsquo|ldquo|rdquo|hellip);"
    )

    fun plainText(html: String): String =
        entities.replace(html.replace(tags, " ")) { match ->

            val value = match.groupValues[1]

            when (value) {
                "amp" -> "&"
                "lt" -> "<"
                "gt" -> ">"
                "quot", "ldquo", "rdquo" -> "\""
                "apos", "lsquo", "rsquo" -> "'"
                "nbsp" -> " "
                "ndash" -> "–"
                "mdash" -> "—"
                "hellip" -> "…"

                else -> {
                    val n = if (value.startsWith("#x")) {
                        value.drop(2).toIntOrNull(16)
                    } else {
                        value.drop(1).toIntOrNull()
                    }

                    when {
                        n == null ||
                                n !in 1..0x10FFFF ||
                                n in 0xD800..0xDFFF ->
                            match.value

                        n <= 0xFFFF ->
                            n.toChar().toString()

                        else -> {
                            val cp = n - 0x10000

                            "${(0xD800 + (cp shr 10)).toChar()}${(0xDC00 + (cp and 0x3FF)).toChar()}"
                        }
                    }
                }
            }
        }.replace(Regex("\\s+"), " ").trim()

    fun map(
        post: WordPressPost,
        preferred: String
    ): JournalUpdate {

        val category = CategoryMapping.labelFor(
            post.categories,
            preferred
        )

        return JournalUpdate(
            id = post.id,
            title = plainText(post.title)
                .ifBlank { "Untitled update" },
            category = category,
            icon = CategoryMapping.iconFor(category),
            excerpt = plainText(post.excerpt),
            link = post.link,
            date = post.date
        )
    }
}
