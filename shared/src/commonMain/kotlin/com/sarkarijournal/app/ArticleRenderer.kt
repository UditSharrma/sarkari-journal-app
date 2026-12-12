package com.sarkarijournal.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.*
import coil3.compose.AsyncImage
import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.nodes.Element
import com.fleeksoft.ksoup.nodes.Node
import com.fleeksoft.ksoup.nodes.TextNode

private val LinkBlue = Color(0xFF206DB0)
private val DefaultBorder = Color(0xFF777777)

private val excluded = setOf(
    "script", "style", "iframe",
    "object", "embed", "noscript",
    "form", "svg"
)

private val headings = setOf(
    "h1", "h2", "h3",
    "h4", "h5", "h6"
)

private val blocks = setOf(
    "p", "div", "section", "article",
    "header", "footer", "figure",
    "figcaption", "blockquote",
    "ul", "ol", "li", "table",
    "hr", "img", "pre", "center"
) + headings

// READ INLINE CSS

private fun Element.css(
    property: String
): String? {
    return attr("style")
        .split(";")
        .mapNotNull { declaration ->
            val parts = declaration.split(
                ":",
                limit = 2
            )

            if (parts.size == 2) {
                parts[0].trim().lowercase() to
                        parts[1]
                            .substringBefore("!important")
                            .trim()
            } else {
                null
            }
        }
        .lastOrNull {
            it.first == property.lowercase()
        }
        ?.second
}

// HTML COLOR PARSER

private fun parseColor(
    value: String?
): Color? {
    val color = value
        ?.trim()
        ?.lowercase()
        ?: return null

    return when (color) {
        "black" -> Color.Black
        "white" -> Color.White
        "blue" -> Color.Blue
        "red" -> Color.Red
        "green" -> Color(0xFF008000)
        "yellow" -> Color.Yellow
        "gray", "grey" -> Color.Gray
        "navy" -> Color(0xFF000080)
        "orange" -> Color(0xFFFFA500)
        "purple" -> Color(0xFF800080)
        "maroon" -> Color(0xFF800000)
        "teal" -> Color(0xFF008080)
        "transparent" -> Color.Transparent

        else -> {
            when {
                color.startsWith("#") -> {
                    val raw = color.drop(1)

                    val hex = when (raw.length) {
                        3 -> raw.map {
                            "$it$it"
                        }.joinToString("")

                        6 -> raw

                        else -> return null
                    }

                    val number =
                        hex.toLongOrNull(16)
                            ?: return null

                    Color(
                        (0xFF000000L or number)
                            .toInt()
                    )
                }

                color.startsWith("rgb(") ||
                        color.startsWith("rgba(") -> {
                    val parts = color
                        .substringAfter("(")
                        .substringBefore(")")
                        .split(",")
                        .map { it.trim() }

                    if (parts.size !in 3..4) {
                        return null
                    }

                    val r = parts[0]
                        .toIntOrNull()
                        ?: return null

                    val g = parts[1]
                        .toIntOrNull()
                        ?: return null

                    val b = parts[2]
                        .toIntOrNull()
                        ?: return null

                    val alpha = parts
                        .getOrNull(3)
                        ?.toFloatOrNull()
                        ?: 1f

                    Color(
                        red = r.coerceIn(0, 255) / 255f,
                        green = g.coerceIn(0, 255) / 255f,
                        blue = b.coerceIn(0, 255) / 255f,
                        alpha = alpha.coerceIn(0f, 1f)
                    )
                }

                else -> null
            }
        }
    }
}

// TEXT ALIGNMENT

private fun Element.htmlAlignment(): TextAlign? {
    val value = css("text-align")
        ?: attr("align").ifBlank { null }

    when (value?.lowercase()) {
        "center" -> return TextAlign.Center
        "left" -> return TextAlign.Left
        "right" -> return TextAlign.Right
        "justify" -> return TextAlign.Justify
        "start" -> return TextAlign.Start
        "end" -> return TextAlign.End
    }

    val classes = attr("class")
        .lowercase()
        .split(Regex("\\s+"))

    return when {
        tagName() == "center" ->
            TextAlign.Center

        "has-text-align-center" in classes ||
                "aligncenter" in classes ->
            TextAlign.Center

        "has-text-align-right" in classes ||
                "alignright" in classes ->
            TextAlign.Right

        "has-text-align-left" in classes ||
                "alignleft" in classes ->
            TextAlign.Left

        else -> null
    }
}

// FONT SIZE SUPPORT

private fun fontSize(
    value: String?,
    inherited: Float
): Float {
    val size = value
        ?.trim()
        ?.lowercase()
        ?: return inherited

    val result = when {
        size.endsWith("px") ->
            size.removeSuffix("px")
                .toFloatOrNull()

        size.endsWith("pt") ->
            size.removeSuffix("pt")
                .toFloatOrNull()
                ?.times(1.333f)

        size.endsWith("rem") ->
            size.removeSuffix("rem")
                .toFloatOrNull()
                ?.times(16f)

        size.endsWith("em") ->
            size.removeSuffix("em")
                .toFloatOrNull()
                ?.times(inherited)

        size.endsWith("%") ->
            size.removeSuffix("%")
                .toFloatOrNull()
                ?.times(inherited / 100f)

        else -> size.toFloatOrNull()
    }

    return result
        ?.takeIf { it.isFinite() }
        ?.coerceIn(10f, 40f)
        ?: inherited
}

// INHERITED HTML STYLE

private data class HtmlStyle(
    val alignment: TextAlign? = null,
    val color: Color = Color.Black,
    val size: Float = 16f,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strike: Boolean = false
)

private fun Element.resolveStyle(
    parent: HtmlStyle
): HtmlStyle {
    val tag = tagName().lowercase()

    val weight = css("font-weight")
        ?.lowercase()

    val defaultSize = when (tag) {
        "h1" -> 26f
        "h2" -> 23f
        "h3" -> 21f
        "h4" -> 19f
        "h5" -> 17f
        "h6" -> 16f
        else -> parent.size
    }

    val bold = when {
        weight == "normal" -> false
        weight == "bold" -> true
        weight?.toIntOrNull() != null ->
            weight.toInt() >= 600

        tag in headings ||
                tag in setOf("strong", "b", "th") ->
            true

        else -> parent.bold
    }

    val decoration =
        css("text-decoration")
            ?.lowercase()

    return HtmlStyle(
        alignment =
            htmlAlignment()
                ?: parent.alignment,

        color = parseColor(
            css("color")
                ?: attr("color")
                    .ifBlank { null }
        ) ?: parent.color,

        size = fontSize(
            css("font-size"),
            defaultSize
        ),

        bold = bold,

        italic = when (css("font-style")) {
            "normal" -> false
            "italic" -> true
            else ->
                tag in setOf("i", "em") ||
                        parent.italic
        },

        underline =
            tag == "u" ||
                    decoration?.contains(
                        "underline"
                    ) == true ||
                    parent.underline,

        strike =
            tag in setOf("s", "del", "strike") ||
                    decoration?.contains(
                        "line-through"
                    ) == true ||
                    parent.strike
    )
}

private fun HtmlStyle.span(): SpanStyle {
    val decorations =
        mutableListOf<TextDecoration>()

    if (underline) {
        decorations.add(
            TextDecoration.Underline
        )
    }

    if (strike) {
        decorations.add(
            TextDecoration.LineThrough
        )
    }

    return SpanStyle(
        color = color,
        fontSize = size.sp,

        fontWeight = if (bold) {
            FontWeight.Bold
        } else {
            FontWeight.Normal
        },

        fontStyle = if (italic) {
            FontStyle.Italic
        } else {
            FontStyle.Normal
        },

        textDecoration =
            if (decorations.isNotEmpty()) {
                TextDecoration.combine(
                    decorations
                )
            } else {
                null
            }
    )
}

// SAFE EXTERNAL LINKS

private fun Element.safeUrl(
    attribute: String
): String? {
    return absUrl(attribute)
        .takeIf {
            it.startsWith(
                "https://",
                ignoreCase = true
            )
        }
}

// HTML TO ANNOTATED TEXT

private fun AnnotatedString.Builder.renderInline(
    node: Node,
    inherited: HtmlStyle
) {
    when (node) {
        is TextNode -> {
            pushStyle(inherited.span())
            append(node.text())
            pop()
        }

        is Element -> {
            val tag = node.tagName()
                .lowercase()

            if (tag in excluded) return

            if (tag == "br") {
                append("\n")
                return
            }

            if (tag == "img") {
                append(node.attr("alt"))
                return
            }

            val style =
                node.resolveStyle(inherited)

            val url = if (tag == "a") {
                node.safeUrl("href")
            } else {
                null
            }

            if (url != null) {
                pushLink(
                    LinkAnnotation.Url(
                        url = url,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = LinkBlue,
                                textDecoration =
                                    TextDecoration.Underline
                            )
                        )
                    )
                )
            }

            node.childNodes().forEach {
                renderInline(it, style)
            }

            if (url != null) {
                pop()
            }

            if (
                tag in blocks &&
                tag != "img"
            ) {
                append("\n")
            }
        }
    }
}

// NATIVE RICH TEXT

@Composable
private fun Rich(
    nodes: List<Node>,
    style: HtmlStyle
) {
    val text = remember(nodes, style) {
        buildAnnotatedString {
            nodes.forEach {
                renderInline(it, style)
            }
        }
    }

    if (text.text.isNotBlank()) {
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            textAlign =
                style.alignment
                    ?: TextAlign.Start,
            color = style.color,
            fontSize = style.size.sp,
            lineHeight =
                (style.size * 1.45f).sp
        )
    }
}

// BORDER AND BACKGROUND SUPPORT

private fun Element.backgroundColor(): Color? {
    return parseColor(
        css("background-color")
            ?: css("background")
            ?: attr("bgcolor")
                .ifBlank { null }
    )
}

private fun Element.borderWidth(): Dp {
    val border = css("border")

    if (
        border == "none" ||
        border == "0" ||
        border == "0px"
    ) {
        return 0.dp
    }

    val value =
        css("border-width")
            ?: border?.split(" ")
                ?.firstOrNull {
                    it.endsWith("px")
                }
            ?: attr("border")
                .ifBlank { null }

    val width = value
        ?.removeSuffix("px")
        ?.trim()
        ?.toFloatOrNull()

    return when {
        width != null &&
                width.isFinite() ->
            width.coerceIn(0f, 5f).dp

        !border.isNullOrBlank() ->
            1.dp

        else -> 0.dp
    }
}

private fun Element.borderColor(): Color {
    return parseColor(
        css("border-color")
    ) ?: css("border")
        ?.split(" ")
        ?.mapNotNull {
            parseColor(it)
        }
        ?.firstOrNull()
    ?: DefaultBorder
}

private fun Element.paddingSize(): Dp {
    val value = css("padding")
        ?.substringBefore(" ")
        ?.removeSuffix("px")
        ?.toFloatOrNull()

    return value
        ?.takeIf { it.isFinite() }
        ?.coerceIn(0f, 24f)
        ?.dp
        ?: 0.dp
}

private fun Element.blockModifier(): Modifier {
    var modifier = Modifier.fillMaxWidth()

    backgroundColor()?.let {
        modifier =
            modifier.background(it)
    }

    val border = borderWidth()

    if (border > 0.dp) {
        modifier = modifier.border(
            border,
            borderColor()
        )
    }

    val padding = paddingSize()

    if (padding > 0.dp) {
        modifier = modifier.padding(padding)
    } else if (border > 0.dp) {
        modifier = modifier.padding(10.dp)
    }

    return modifier
}

// TABLE COLUMN SPAN

private fun Element.columnSpan(): Int {
    return (
            attr("colspan")
                .toIntOrNull() ?: 1
            ).coerceIn(1, 30)
}

// UNIVERSAL TABLE RENDERER

@Composable
private fun TableBlock(
    table: Element,
    inherited: HtmlStyle
) {
    val tableStyle =
        table.resolveStyle(inherited)

    val rows = remember(table) {
        table.children().flatMap { section ->
            if (section.tagName() == "tr") {
                listOf(section)
            } else {
                section.children().filter {
                    it.tagName() == "tr"
                }
            }
        }
    }

    val columns = rows.maxOfOrNull { row ->
        row.children()
            .filter {
                it.tagName() in setOf(
                    "td", "th"
                )
            }
            .sumOf {
                it.columnSpan()
            }
    }?.coerceAtLeast(1) ?: 1

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth()
    ) {
        val columnWidth =
            if (columns == 1) {
                maxWidth
            } else {
                (maxWidth / columns.toFloat())
                    .coerceAtLeast(110.dp)
            }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    rememberScrollState()
                )
        ) {
            rows.forEach { row ->

                val rowStyle =
                    row.resolveStyle(tableStyle)

                Row(
                    modifier = Modifier.height(
                        IntrinsicSize.Min
                    )
                ) {
                    row.children()
                        .filter {
                            it.tagName() in setOf(
                                "td", "th"
                            )
                        }
                        .forEach { cell ->

                            val header =
                                cell.tagName() == "th"

                            val originalStyle =
                                cell.resolveStyle(rowStyle)

                            val alignment =
                                originalStyle.alignment
                                    ?: if (header) {
                                        TextAlign.Center
                                    } else if (
                                        cell.columnSpan() > 1
                                    ) {
                                        TextAlign.Center
                                    } else if (
                                        cell.select("a")
                                            .isNotEmpty()
                                    ) {
                                        TextAlign.Center
                                    } else {
                                        TextAlign.Start
                                    }

                            val cellStyle =
                                originalStyle.copy(
                                    alignment = alignment
                                )

                            val background =
                                cell.backgroundColor()
                                    ?: row.backgroundColor()
                                    ?: table.backgroundColor()
                                    ?: if (header) {
                                        Color(0xFFF2F5F8)
                                    } else {
                                        Color.White
                                    }

                            Box(
                                modifier = Modifier
                                    .width(
                                        columnWidth *
                                                cell.columnSpan()
                                                    .toFloat()
                                    )
                                    .fillMaxHeight()
                                    .background(background)
                                    .border(
                                        width = 0.5.dp,
                                        color = cell.borderColor()
                                    )
                                    .padding(10.dp),
                                contentAlignment =
                                    Alignment.Center
                            ) {
                                Column(
                                    modifier =
                                        Modifier.fillMaxWidth(),
                                    verticalArrangement =
                                        Arrangement.spacedBy(
                                            4.dp
                                        )
                                ) {
                                    RenderChildren(
                                        element = cell,
                                        inherited = cellStyle,
                                        allowMedia = false
                                    )
                                }
                            }
                        }
                }
            }
        }
    }
}

// IMAGE RENDERER

@Composable
private fun ImageBlock(
    element: Element
) {
    val url = element.safeUrl("src")
        ?: element.safeUrl("data-src")

    val alt = element.attr("alt")

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription =
                    alt.ifBlank {
                        "Article image"
                    },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(
                        min = 80.dp,
                        max = 420.dp
                    )
            )
        } else if (alt.isNotBlank()) {
            Text(
                text = alt,
                textAlign = TextAlign.Center
            )
        }
    }
}

// CHECK BLOCK ELEMENTS

private fun Element.isBlock(
    allowMedia: Boolean
): Boolean {
    if (
        !allowMedia &&
        tagName() in setOf("img", "table")
    ) {
        return false
    }

    return tagName() in blocks ||
            htmlAlignment() != null ||
            borderWidth() > 0.dp ||
            (
                    allowMedia &&
                            select("img,table")
                                .isNotEmpty()
                    )
}

// PROCESS HTML CHILDREN

@Composable
private fun RenderChildren(
    element: Element,
    inherited: HtmlStyle,
    allowMedia: Boolean = true
) {
    val groups = remember(
        element,
        allowMedia
    ) {
        val result =
            mutableListOf<List<Node>>()

        val pending =
            mutableListOf<Node>()

        fun flush() {
            if (pending.isNotEmpty()) {
                result.add(
                    pending.toList()
                )
                pending.clear()
            }
        }

        element.childNodes().forEach { node ->
            if (
                node is Element &&
                node.tagName() in excluded
            ) {
                return@forEach
            }

            if (
                node is Element &&
                node.isBlock(allowMedia)
            ) {
                flush()
                result.add(listOf(node))
            } else {
                pending.add(node)
            }
        }

        flush()
        result
    }

    groups.forEach { group ->
        val single = group.singleOrNull()

        if (
            single is Element &&
            single.isBlock(allowMedia)
        ) {
            RenderBlock(
                element = single,
                inherited = inherited,
                allowMedia = allowMedia
            )
        } else {
            Rich(
                nodes = group,
                style = inherited
            )
        }
    }
}

// LIST RENDERER

@Composable
private fun ListBlock(
    element: Element,
    style: HtmlStyle,
    allowMedia: Boolean
) {
    val ordered =
        element.tagName() == "ol"

    val start =
        element.attr("start")
            .toIntOrNull() ?: 1

    Column(
        verticalArrangement =
            Arrangement.spacedBy(6.dp)
    ) {
        element.children()
            .filter {
                it.tagName() == "li"
            }
            .forEachIndexed { index, item ->

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (ordered) {
                            "${start + index}."
                        } else {
                            "•"
                        },
                        color = style.color,
                        fontSize = style.size.sp
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        RenderChildren(
                            element = item,
                            inherited =
                                item.resolveStyle(style),
                            allowMedia = allowMedia
                        )
                    }
                }
            }
    }
}

// MAIN HTML BLOCK RENDERER

@Composable
private fun RenderBlock(
    element: Element,
    inherited: HtmlStyle,
    allowMedia: Boolean = true
) {
    val tag = element.tagName()
        .lowercase()

    if (tag in excluded) return

    val resolved =
        element.resolveStyle(inherited)

    val style = if (
        tag in headings &&
        resolved.alignment == null
    ) {
        resolved.copy(
            alignment = TextAlign.Center
        )
    } else {
        resolved
    }

    Column(
        modifier = element.blockModifier(),
        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {
        when {
            tag == "table" && allowMedia -> {
                TableBlock(
                    table = element,
                    inherited = inherited
                )
            }

            tag == "img" && allowMedia -> {
                ImageBlock(element)
            }

            tag == "hr" -> {
                HorizontalDivider(
                    color = DefaultBorder
                )
            }

            tag == "ul" || tag == "ol" -> {
                ListBlock(
                    element = element,
                    style = style,
                    allowMedia = allowMedia
                )
            }

            else -> {
                RenderChildren(
                    element = element,
                    inherited = style,
                    allowMedia = allowMedia
                )
            }
        }
    }
}

// MAIN ARTICLE ENTRY POINT

@Composable
internal fun ArticleRenderer(
    body: Element
) {
    val defaultStyle = HtmlStyle(
        color = Color.Black,
        size = 16f
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White),
        verticalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {
        RenderChildren(
            element = body,
            inherited =
                body.resolveStyle(defaultStyle)
        )
    }
}

// HTML PARSER

internal fun parseArticle(
    html: String,
    baseUrl: String
): Element {
    return Ksoup.parse(
        html = html,
        baseUri = baseUrl
    ).body()
}
