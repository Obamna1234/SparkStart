package com.sparkstart.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import com.sparkstart.app.content.SectorIcon

/** Simple line icons (24×24, drawn with strokes) so the app needs no emoji. */
object LineIcons {
    private fun icon(name: String, vararg paths: String): ImageVector {
        val b = ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        paths.forEach { d ->
            b.addPath(
                pathData = addPathNodes(d),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
        return b.build()
    }

    // circles and rectangles written as paths
    private fun circle(cx: Float, cy: Float, r: Float) =
        "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0"
    private fun rect(x: Float, y: Float, w: Float, h: Float) = "M$x ${y}h${w}v${h}h${-w}z"

    val Mine by lazy { icon("mine", "M3 21h18M5 21V10l7-5 7 5v11", "M12 5V2M9 21v-5h6v5") }
    val Bolt by lazy { icon("bolt", "M13 2 4 14h7l-1 8 9-12h-7z") }
    val Shield by lazy { icon("shield", "M12 3 4 6v6c0 5 3.5 8 8 9 4.5-1 8-4 8-9V6z") }
    val Meter by lazy { icon("meter", "M8 2h8a2 2 0 0 1 2 2v16a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2z", circle(12f, 10f, 3f), "M10 17h4") }
    val Book by lazy { icon("book", "M4 4h11l5 5v11H4z", "M8 12h8M8 16h6") }
    val House by lazy { icon("house", "M3 11 12 4l9 7", "M5 10v10h14V10") }
    val Office by lazy { icon("office", rect(4f, 3f, 16f, 18f), "M8 7h2M14 7h2M8 11h2M14 11h2M8 15h2M14 15h2") }
    val Factory by lazy { icon("factory", "M3 21V11l5 3V11l5 3V8l8 5v8z") }
    val Build by lazy { icon("build", "M2 20h20M6 20V9l6-4 6 4v11", "M10 13h4v7h-4z") }
    val Alert by lazy { icon("alert", "M12 3 2 20h20z", "M12 10v4M12 17v.5") }
    val Sun by lazy { icon("sun", circle(12f, 12f, 4f), "M12 2v2M12 20v2M2 12h2M20 12h2M5 5l1.5 1.5M17.5 17.5 19 19M5 19l1.5-1.5M17.5 6.5 19 5") }
    val Gauge by lazy { icon("gauge", "M4 16a8 8 0 1 1 16 0", "M12 16l4-5") }

    // tabs and actions
    val Learn by lazy { icon("learn", "M4 5a2 2 0 0 1 2-2h13v16H6a2 2 0 0 0-2 2z", "M4 21V5", "M8 7h7") }
    val Search by lazy { icon("search", circle(11f, 11f, 7f), "M20 20l-4-4") }
    val Practice by lazy { icon("practice", circle(12f, 12f, 9f), circle(12f, 12f, 5f), circle(12f, 12f, 1f)) }
    val Progress by lazy { icon("progress", "M4 20h16", "M7 16v-5M12 16V7M17 16v-8") }
    val Settings by lazy { icon("settings", circle(12f, 12f, 3f), "M12 2v3M12 19v3M2 12h3M19 12h3M4.9 4.9l2.1 2.1M17 17l2.1 2.1M4.9 19.1 7 17M17 7l2.1-2.1") }
    val Chevron by lazy { icon("chevron", "M9 6l6 6-6 6") }
    val Close by lazy { icon("close", "M6 6l12 12M18 6 6 18") }
    val Flag by lazy { icon("flag", "M5 21V4", "M5 4h11l-2 4 2 4H5") }
    val Check by lazy { icon("check", "M5 12l5 5 9-10") }
    val Cards by lazy { icon("cards", rect(3f, 6f, 14f, 14f), "M7 6V4h14v14h-4") }
    val Calc by lazy { icon("calc", rect(5f, 2f, 14f, 20f), "M8 6h8", "M8 11h.5M12 11h.5M16 11h.5M8 15h.5M12 15h.5M16 15h.5M8 19h.5M12 19h4") }
    val Timer by lazy { icon("timer", circle(12f, 13f, 8f), "M12 13V9M9 2h6") }
    val Link by lazy { icon("link", "M10 14a4 4 0 0 0 6 0l3-3a4 4 0 0 0-6-6l-1 1", "M14 10a4 4 0 0 0-6 0l-3 3a4 4 0 0 0 6 6l1-1") }
    val Wrench by lazy { icon("wrench", "M14 6a4 4 0 0 0 5 5l-9 9a2 2 0 0 1-3-3l9-9a4 4 0 0 0-2-2z") }

    fun forSector(i: SectorIcon): ImageVector = when (i) {
        SectorIcon.FUNDAMENTALS -> Bolt
        SectorIcon.SAFETY -> Shield
        SectorIcon.TESTING -> Meter
        SectorIcon.RULES -> Book
        SectorIcon.RESIDENTIAL -> House
        SectorIcon.COMMERCIAL -> Office
        SectorIcon.INDUSTRIAL -> Factory
        SectorIcon.CONSTRUCTION -> Build
        SectorIcon.EMERGENCY -> Alert
        SectorIcon.SOLAR -> Sun
        SectorIcon.APPLIANCES -> Gauge
        SectorIcon.MINING -> Mine
    }
}
