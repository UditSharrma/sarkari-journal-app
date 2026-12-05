package com.sarkarijournal.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class SJIcon {
    Home,
    Academy,
    Bookmark,
    Community,
    Notification,
    Profile,
    Search,
    Jobs,
    AdmitCard,
    Results,
    Key,
    Book,
    Grid,
    ArrowRight,
    Back
}

@Composable
fun JournalIcon(
    icon: SJIcon,
    modifier: Modifier = Modifier,
    color: Color = BrandColors.Black,
    size: Dp = 24.dp,
    filled: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {

        val u = this.size.width / 24f
        val stroke = 1.8f * u

        fun line(
            x1: Float,
            y1: Float,
            x2: Float,
            y2: Float
        ) {
            drawLine(
                color = color,
                start = Offset(x1 * u, y1 * u),
                end = Offset(x2 * u, y2 * u),
                strokeWidth = stroke
            )
        }

        fun circle(
            x: Float,
            y: Float,
            radius: Float
        ) {
            drawCircle(
                color = color,
                radius = radius * u,
                center = Offset(x * u, y * u),
                style = Stroke(width = stroke)
            )
        }

        fun rect(
            x: Float,
            y: Float,
            width: Float,
            height: Float
        ) {
            drawRect(
                color = color,
                topLeft = Offset(x * u, y * u),
                size = Size(width * u, height * u),
                style = Stroke(width = stroke)
            )
        }

        fun outline(vararg points: Pair<Float, Float>) {
            val path = Path()

            if (points.isNotEmpty()) {
                path.moveTo(
                    points[0].first * u,
                    points[0].second * u
                )

                for (index in 1 until points.size) {
                    path.lineTo(
                        points[index].first * u,
                        points[index].second * u
                    )
                }

                path.close()

                if (filled) {
                    drawPath(path, color)
                } else {
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = stroke)
                    )
                }
            }
        }

        when (icon) {

            SJIcon.Home -> {
                outline(
                    3f to 10f,
                    12f to 3f,
                    21f to 10f,
                    19f to 10f,
                    19f to 21f,
                    5f to 21f,
                    5f to 10f
                )
                rect(10f, 14f, 4f, 7f)
            }

            SJIcon.Academy -> {
                outline(
                    2f to 8f,
                    12f to 3f,
                    22f to 8f,
                    12f to 13f
                )
                line(6f, 11f, 6f, 17f)
                line(6f, 17f, 12f, 20f)
                line(12f, 20f, 18f, 17f)
                line(18f, 17f, 18f, 11f)
                line(22f, 8f, 22f, 16f)
            }

            SJIcon.Bookmark -> {
                outline(
                    6f to 3f,
                    18f to 3f,
                    18f to 21f,
                    12f to 16f,
                    6f to 21f
                )
            }

            SJIcon.Community -> {
                circle(9f, 7f, 3f)
                circle(18f, 8f, 2.5f)
                rect(3f, 13f, 12f, 7f)
                line(17f, 13f, 21f, 13f)
                line(21f, 13f, 21f, 20f)
            }

            SJIcon.Notification -> {
                outline(
                    5f to 17f,
                    7f to 13f,
                    7f to 7f,
                    9f to 4f,
                    15f to 4f,
                    17f to 7f,
                    17f to 13f,
                    19f to 17f
                )
                line(10f, 21f, 14f, 21f)
            }

            SJIcon.Profile -> {
                circle(12f, 7f, 4f)
                outline(
                    4f to 21f,
                    4f to 17f,
                    8f to 13f,
                    16f to 13f,
                    20f to 17f,
                    20f to 21f
                )
            }

            SJIcon.Search -> {
                circle(10f, 10f, 6f)
                line(14.5f, 14.5f, 21f, 21f)
            }

            SJIcon.Jobs -> {
                rect(3f, 7f, 18f, 14f)
                rect(8f, 3f, 8f, 4f)
                line(3f, 12f, 21f, 12f)
            }

            SJIcon.AdmitCard -> {
                rect(2f, 5f, 20f, 14f)
                circle(7f, 10f, 2f)
                line(5f, 15f, 9f, 15f)
                line(12f, 9f, 19f, 9f)
                line(12f, 14f, 19f, 14f)
            }

            SJIcon.Results -> {
                rect(5f, 3f, 14f, 18f)
                line(8f, 8f, 16f, 8f)
                line(8f, 13f, 11f, 16f)
                line(11f, 16f, 17f, 10f)
            }

            SJIcon.Key -> {
                circle(8f, 8f, 5f)
                line(12f, 12f, 21f, 21f)
                line(17f, 17f, 20f, 14f)
            }

            SJIcon.Book -> {
                rect(3f, 4f, 18f, 16f)
                line(12f, 4f, 12f, 20f)
                line(6f, 8f, 9f, 8f)
                line(15f, 8f, 18f, 8f)
            }

            SJIcon.Grid -> {
                rect(3f, 3f, 7f, 7f)
                rect(14f, 3f, 7f, 7f)
                rect(3f, 14f, 7f, 7f)
                rect(14f, 14f, 7f, 7f)
            }

            SJIcon.ArrowRight -> {
                line(4f, 12f, 20f, 12f)
                line(14f, 6f, 20f, 12f)
                line(20f, 12f, 14f, 18f)
            }

            SJIcon.Back -> {
                line(4f, 12f, 20f, 12f)
                line(4f, 12f, 10f, 6f)
                line(4f, 12f, 10f, 18f)
            }
        }
    }
}