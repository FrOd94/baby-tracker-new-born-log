package com.example.babytracker.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Crisp, zero-dependency rounded stroke vector icons (24x24 viewport) replacing
 * raw emojis across every tab, card, badge, and action button.
 */
object NurseryIcons {

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(block).build()

    private val stroke = SolidColor(Color.Black)

    val Bottle: ImageVector by lazy {
        icon("Bottle") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(10f, 3f); lineTo(14f, 3f); curveTo(14.5f, 3f, 14.5f, 6f, 14.5f, 6f)
                lineTo(9.5f, 6f); curveTo(9.5f, 6f, 9.5f, 3f, 10f, 3f); close()
                moveTo(8f, 6f); lineTo(16f, 6f); lineTo(16f, 9f); lineTo(8f, 9f); close()
                moveTo(8.5f, 9f); lineTo(15.5f, 9f)
                curveTo(16.8f, 9f, 17f, 10f, 17f, 11.5f)
                lineTo(17f, 19f); curveTo(17f, 20.4f, 15.9f, 21f, 14.5f, 21f)
                lineTo(9.5f, 21f); curveTo(8.1f, 21f, 7f, 20.4f, 7f, 19f)
                lineTo(7f, 11.5f); curveTo(7f, 10f, 7.2f, 9f, 8.5f, 9f); close()
                moveTo(10.5f, 13f); lineTo(13f, 13f)
                moveTo(10.5f, 16.5f); lineTo(12.2f, 16.5f)
            }
        }
    }

    val Heart: ImageVector by lazy {
        icon("Heart") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 20.5f)
                curveTo(12f, 20.5f, 4f, 15.5f, 4f, 9.2f)
                curveTo(4f, 6.2f, 6.4f, 4f, 9f, 4f)
                curveTo(10.5f, 4f, 11.5f, 4.8f, 12f, 5.8f)
                curveTo(12.5f, 4.8f, 13.5f, 4f, 15f, 4f)
                curveTo(17.6f, 4f, 20f, 6.2f, 20f, 9.2f)
                curveTo(20f, 15.5f, 12f, 20.5f, 12f, 20.5f)
                close()
            }
        }
    }

    val Droplet: ImageVector by lazy {
        icon("Droplet") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 3f)
                curveTo(12f, 3f, 6f, 10f, 6f, 14.5f)
                curveTo(6f, 18f, 8.7f, 20.8f, 12f, 20.8f)
                curveTo(15.3f, 20.8f, 18f, 18f, 18f, 14.5f)
                curveTo(18f, 10f, 12f, 3f, 12f, 3f)
                close()
            }
        }
    }

    val DiaperDirty: ImageVector by lazy {
        icon("DiaperDirty") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Clean soft rounded swirl / cloud badge representing dirty diaper
                moveTo(6.5f, 19f)
                horizontalLineTo(17.5f)
                curveTo(19.4f, 19f, 21f, 17.6f, 21f, 15.8f)
                curveTo(21f, 14.1f, 19.7f, 12.8f, 18f, 12.6f)
                curveTo(18.2f, 10.6f, 16.6f, 9f, 14.6f, 9f)
                curveTo(14.3f, 6.7f, 12.3f, 5f, 10f, 5f)
                curveTo(10.5f, 6.8f, 9.8f, 8.5f, 8.2f, 9.5f)
                curveTo(6.4f, 10.5f, 5.5f, 11.7f, 5.8f, 13f)
                curveTo(4.2f, 13.4f, 3f, 14.6f, 3f, 16.1f)
                curveTo(3f, 17.7f, 4.5f, 19f, 6.5f, 19f)
                close()
            }
        }
    }

    val SparkleBoth: ImageVector by lazy {
        icon("SparkleBoth") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 3f)
                lineTo(13.8f, 9.2f)
                lineTo(20f, 11f)
                lineTo(13.8f, 12.8f)
                lineTo(12f, 19f)
                lineTo(10.2f, 12.8f)
                lineTo(4f, 11f)
                lineTo(10.2f, 9.2f)
                close()
                moveTo(18.5f, 16f); lineTo(18.5f, 20f)
                moveTo(16.5f, 18f); lineTo(20.5f, 18f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        icon("Moon") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(20f, 14.2f)
                curveTo(18.8f, 14.8f, 17.4f, 15.1f, 16f, 15.1f)
                curveTo(11.5f, 15.1f, 7.9f, 11.5f, 7.9f, 7f)
                curveTo(7.9f, 5.6f, 8.2f, 4.2f, 8.8f, 3f)
                curveTo(5.4f, 4.1f, 3f, 7.3f, 3f, 11.1f)
                curveTo(3f, 15.9f, 6.9f, 19.8f, 11.7f, 19.8f)
                curveTo(15.5f, 19.8f, 18.8f, 17.4f, 20f, 14.2f)
                close()
            }
        }
    }

    val Sun: ImageVector by lazy {
        icon("Sun") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 8f); curveTo(14.2f, 8f, 16f, 9.8f, 16f, 12f)
                curveTo(16f, 14.2f, 14.2f, 16f, 12f, 16f)
                curveTo(9.8f, 16f, 8f, 14.2f, 8f, 12f)
                curveTo(8f, 9.8f, 9.8f, 8f, 12f, 8f); close()
                moveTo(12f, 2.5f); lineTo(12f, 4.5f)
                moveTo(12f, 19.5f); lineTo(12f, 21.5f)
                moveTo(4.5f, 12f); lineTo(2.5f, 12f)
                moveTo(21.5f, 12f); lineTo(19.5f, 12f)
                moveTo(5.4f, 5.4f); lineTo(6.8f, 6.8f)
                moveTo(17.2f, 17.2f); lineTo(18.6f, 18.6f)
                moveTo(18.6f, 5.4f); lineTo(17.2f, 6.8f)
                moveTo(6.8f, 17.2f); lineTo(5.4f, 18.6f)
            }
        }
    }

    val LogTab: ImageVector by lazy {
        icon("LogTab") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    val HistoryTab: ImageVector by lazy {
        icon("HistoryTab") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 4f); curveTo(16.4f, 4f, 20f, 7.6f, 20f, 12f)
                curveTo(20f, 16.4f, 16.4f, 20f, 12f, 20f)
                curveTo(7.6f, 20f, 4f, 16.4f, 4f, 12f)
                curveTo(4f, 7.6f, 7.6f, 4f, 12f, 4f); close()
                moveTo(12f, 7.5f); lineTo(12f, 12f); lineTo(15.2f, 14f)
            }
        }
    }

    val TrendsTab: ImageVector by lazy {
        icon("TrendsTab") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 19f); lineTo(20f, 19f)
                moveTo(6.5f, 19f); lineTo(6.5f, 13f)
                moveTo(12f, 19f); lineTo(12f, 7f)
                moveTo(17.5f, 19f); lineTo(17.5f, 10.5f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        icon("Settings") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 9f); curveTo(13.7f, 9f, 15f, 10.3f, 15f, 12f)
                curveTo(15f, 13.7f, 13.7f, 15f, 12f, 15f)
                curveTo(10.3f, 15f, 9f, 13.7f, 9f, 12f)
                curveTo(9f, 10.3f, 10.3f, 9f, 12f, 9f); close()
                moveTo(19.4f, 15f); lineTo(20.6f, 16.5f); lineTo(18.5f, 19f); lineTo(16.8f, 18.2f)
                lineTo(15f, 19.3f); lineTo(14.6f, 21f); lineTo(9.4f, 21f); lineTo(9f, 19.3f)
                lineTo(7.2f, 18.2f); lineTo(5.5f, 19f); lineTo(3.4f, 16.5f); lineTo(4.6f, 15f)
                lineTo(4.6f, 9f); lineTo(3.4f, 7.5f); lineTo(5.5f, 5f); lineTo(7.2f, 5.8f)
                lineTo(9f, 4.7f); lineTo(9.4f, 3f); lineTo(14.6f, 3f); lineTo(15f, 4.7f)
                lineTo(16.8f, 5.8f); lineTo(18.5f, 5f); lineTo(20.6f, 7.5f); lineTo(19.4f, 9f)
                close()
            }
        }
    }

    val ArrowBack: ImageVector by lazy {
        icon("ArrowBack") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19f, 12f); lineTo(5f, 12f)
                moveTo(11f, 6f); lineTo(5f, 12f); lineTo(11f, 18f)
            }
        }
    }

    val Play: ImageVector by lazy {
        icon("Play") {
            path(
                stroke = stroke,
                fill = stroke,
                strokeLineWidth = 1.4f,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(7f, 5.5f); lineTo(18.5f, 12f); lineTo(7f, 18.5f); close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        icon("Pause") {
            path(
                stroke = stroke,
                strokeLineWidth = 2.6f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(8.5f, 6f); lineTo(8.5f, 18f)
                moveTo(15.5f, 6f); lineTo(15.5f, 18f)
            }
        }
    }

    val Stop: ImageVector by lazy {
        icon("Stop") {
            path(
                fill = stroke,
                stroke = stroke,
                strokeLineWidth = 1.4f,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6.5f, 6.5f); lineTo(17.5f, 6.5f)
                lineTo(17.5f, 17.5f); lineTo(6.5f, 17.5f); close()
            }
        }
    }

    val Check: ImageVector by lazy {
        icon("Check") {
            path(
                stroke = stroke,
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 12.5f); lineTo(9.5f, 17f); lineTo(19f, 7f)
            }
        }
    }

    val Close: ImageVector by lazy {
        icon("Close") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }
    }

    val Delete: ImageVector by lazy {
        icon("Delete") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4.5f); lineTo(15f, 4.5f); lineTo(15f, 7f)
                moveTo(6.5f, 7f); lineTo(7.5f, 19.5f)
                curveTo(7.6f, 20.4f, 8.3f, 21f, 9.2f, 21f)
                lineTo(14.8f, 21f); curveTo(15.7f, 21f, 16.4f, 20.4f, 16.5f, 19.5f)
                lineTo(17.5f, 7f)
                moveTo(10.5f, 11f); lineTo(10.5f, 17f)
                moveTo(13.5f, 11f); lineTo(13.5f, 17f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        icon("ChevronDown") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 9.5f); lineTo(12f, 15.5f); lineTo(18f, 9.5f)
            }
        }
    }

    val Folder: ImageVector by lazy {
        icon("Folder") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 7.5f); curveTo(3f, 6.4f, 3.9f, 5.5f, 5f, 5.5f)
                lineTo(9.5f, 5.5f); lineTo(11.5f, 8f); lineTo(19f, 8f)
                curveTo(20.1f, 8f, 21f, 8.9f, 21f, 10f)
                lineTo(21f, 17.5f); curveTo(21f, 18.6f, 20.1f, 19.5f, 19f, 19.5f)
                lineTo(5f, 19.5f); curveTo(3.9f, 19.5f, 3f, 18.6f, 3f, 17.5f); close()
            }
        }
    }

    val Export: ImageVector by lazy {
        icon("Export") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 15f); lineTo(12f, 4f)
                moveTo(8f, 8f); lineTo(12f, 4f); lineTo(16f, 8f)
                moveTo(5f, 14f); lineTo(5f, 18.5f)
                curveTo(5f, 19.3f, 5.7f, 20f, 6.5f, 20f)
                lineTo(17.5f, 20f); curveTo(18.3f, 20f, 19f, 19.3f, 19f, 18.5f)
                lineTo(19f, 14f)
            }
        }
    }

    val Import: ImageVector by lazy {
        icon("Import") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 4f); lineTo(12f, 15f)
                moveTo(8f, 11f); lineTo(12f, 15f); lineTo(16f, 11f)
                moveTo(5f, 14f); lineTo(5f, 18.5f)
                curveTo(5f, 19.3f, 5.7f, 20f, 6.5f, 20f)
                lineTo(17.5f, 20f); curveTo(18.3f, 20f, 19f, 19.3f, 19f, 18.5f)
                lineTo(19f, 14f)
            }
        }
    }

    val Calendar: ImageVector by lazy {
        icon("Calendar") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 6f); lineTo(19f, 6f)
                curveTo(20.1f, 6f, 21f, 6.9f, 21f, 8f)
                lineTo(21f, 18f); curveTo(21f, 19.1f, 20.1f, 20f, 19f, 20f)
                lineTo(5f, 20f); curveTo(3.9f, 20f, 3f, 19.1f, 3f, 18f)
                lineTo(3f, 8f); curveTo(3f, 6.9f, 3.9f, 6f, 5f, 6f); close()
                moveTo(3f, 10f); lineTo(21f, 10f)
                moveTo(8f, 4f); lineTo(8f, 7f)
                moveTo(16f, 4f); lineTo(16f, 7f)
            }
        }
    }

    val Note: ImageVector by lazy {
        icon("Note") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 4f); lineTo(15f, 4f); lineTo(19f, 8f); lineTo(19f, 19f)
                curveTo(19f, 20.1f, 18.1f, 21f, 17f, 21f)
                lineTo(6f, 21f); curveTo(4.9f, 21f, 4f, 20.1f, 4f, 19f)
                lineTo(4f, 6f); curveTo(4f, 4.9f, 4.9f, 4f, 6f, 4f); close()
                moveTo(8f, 12f); lineTo(15f, 12f)
                moveTo(8f, 16f); lineTo(13f, 16f)
            }
        }
    }

    val Baby: ImageVector by lazy {
        icon("Baby") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 4.5f); curveTo(16.1f, 4.5f, 19.5f, 7.9f, 19.5f, 12f)
                curveTo(19.5f, 16.1f, 16.1f, 19.5f, 12f, 19.5f)
                curveTo(7.9f, 19.5f, 4.5f, 16.1f, 4.5f, 12f)
                curveTo(4.5f, 7.9f, 7.9f, 4.5f, 12f, 4.5f); close()
                moveTo(12f, 4.5f); curveTo(10.8f, 6f, 11.2f, 8f, 12.8f, 8.2f)
                moveTo(9.2f, 11.8f); lineTo(9.3f, 11.8f)
                moveTo(14.7f, 11.8f); lineTo(14.8f, 11.8f)
                moveTo(9.6f, 15f); curveTo(10.8f, 16.3f, 13.2f, 16.3f, 14.4f, 15f)
            }
        }
    }

    val Pump: ImageVector by lazy {
        icon("Pump") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 6f); lineTo(12f, 12f)
                moveTo(10f, 3.5f); lineTo(4f, 9.5f)
                moveTo(12f, 12f); lineTo(17f, 12f)
                curveTo(18.1f, 12f, 19f, 12.9f, 19f, 14f)
                lineTo(19f, 19f); curveTo(19f, 20.1f, 18.1f, 21f, 17f, 21f)
                lineTo(11f, 21f); curveTo(9.9f, 21f, 9f, 20.1f, 9f, 19f)
                lineTo(9f, 14f); curveTo(9f, 12.9f, 9.9f, 12f, 11f, 12f)
                moveTo(12.5f, 16.5f); lineTo(15.5f, 16.5f)
            }
        }
    }

    val Shield: ImageVector by lazy {
        icon("Shield") {
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 3f); lineTo(19f, 6f); lineTo(19f, 11.5f)
                curveTo(19f, 16f, 16f, 19.6f, 12f, 21f)
                curveTo(8f, 19.6f, 5f, 16f, 5f, 11.5f)
                lineTo(5f, 6f); close()
                moveTo(9f, 12.2f); lineTo(11.2f, 14.4f); lineTo(15.2f, 10f)
            }
        }
    }
}
