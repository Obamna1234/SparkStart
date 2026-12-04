package com.sparkstart.app.visuals

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sparkstart.app.ui.Palette
import kotlin.math.roundToInt

private val ZoneCols = listOf(
    Color(0xFF4F7FA8), // zone 0
    Color(0xFF6F98BA), // zone 1
    Color(0xFF9DB8CF), // zone 2
    Color(0xFFC9D7E3)  // zone 3
)

/** Side view of a bath with zones 0-3. Move a fitting and see which zone it lands in. */
@Composable
internal fun BathroomZonesSim() {
    var dist by remember { mutableFloatStateOf(0.3f) }   // metres from the bath edge (negative = over the bath)
    var height by remember { mutableFloatStateOf(1.2f) } // metres above the floor
    val ink = ink()
    val rim = 0.55f
    val zone = when {
        dist < 0f && height <= rim -> 0
        dist < 0f -> 1
        dist < 0.6f -> 2
        dist < 3.0f -> 3
        else -> 4
    }
    LabeledSlider("Distance from the bath edge: ${if (dist < 0) "over the bath" else f1(dist) + " m"}", dist, -0.6f..3.4f) { dist = it }
    LabeledSlider("Height above the floor: ${f1(height)} m", height, 0.1f..2.25f) { height = it }
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val left = 8.dp.toPx()
        val floor = size.height - 18.dp.toPx()
        val top = 10.dp.toPx()
        // horizontal scale: -1.0 m .. 3.6 m
        val mx = (size.width - left * 2) / 4.6f
        fun x(m: Float) = left + (m + 1.0f) * mx
        val my = (floor - top) / 2.25f
        fun y(m: Float) = floor - m * my
        // zones (back to front)
        drawRect(ZoneCols[3], Offset(x(0.6f), y(2.25f)), Size(x(3.0f) - x(0.6f), y(0f) - y(2.25f)))
        drawRect(ZoneCols[2], Offset(x(0f), y(2.25f)), Size(x(0.6f) - x(0f), y(0f) - y(2.25f)))
        drawRect(ZoneCols[1], Offset(x(-1.0f), y(2.25f)), Size(x(0f) - x(-1.0f), y(rim) - y(2.25f)))
        drawRect(ZoneCols[0], Offset(x(-1.0f), y(rim)), Size(x(0f) - x(-1.0f), y(0f) - y(rim)))
        // bath outline and floor
        drawRect(ink, Offset(x(-1.0f), y(rim)), Size(x(0f) - x(-1.0f), y(0f) - y(rim)), style = Stroke(2.dp.toPx()))
        drawLine(ink, Offset(0f, floor), Offset(size.width, floor), 2.dp.toPx())
        label("0", (x(-1f) + x(0f)) / 2, y(rim / 2) + 4.dp.toPx(), Color.White, 12f)
        label("1", (x(-1f) + x(0f)) / 2, y(1.4f), Color.White, 12f)
        label("2", (x(0f) + x(0.6f)) / 2, y(1.4f), Color(0xFF1B1F24), 12f)
        label("3", (x(0.6f) + x(3.0f)) / 2, y(1.4f), Color(0xFF1B1F24), 12f)
        label("0.6 m", (x(0f) + x(0.6f)) / 2, size.height - 3.dp.toPx(), ink, 9f)
        label("2.4 m", (x(0.6f) + x(3.0f)) / 2, size.height - 3.dp.toPx(), ink, 9f)
        // the fitting
        val p = Offset(x(dist), y(height))
        drawCircle(Palette.Current, 8.dp.toPx(), p)
        drawCircle(ink, 8.dp.toPx(), p, style = Stroke(2.dp.toPx()))
    }
    Explain(
        when (zone) {
            0 -> "Zone 0: inside the bath itself. Almost nothing electrical is allowed here."
            1 -> "Zone 1: above the bath, up to 2.25 m. Only equipment made for it, with a high IP rating."
            2 -> "Zone 2: the 0.6 m strip beside the bath. Switches and outlets need protection from splashing (IP rating), or move them further out."
            3 -> "Zone 3: the next 2.4 m out. Fewer limits, but still check the tables for what is allowed."
            else -> "Outside the zones. Normal rules apply, and every circuit in a home still needs an RCD."
        }
    )
    Explain("This is a simplified bath drawing. Showers, basins and rooms without a screen have their own figures in Section 6. Check the one that matches your room.", MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Start/stop latch: STOP (NC), START (NO) with a holding contact, overload (NC), contactor coil. */
@Composable
internal fun LadderLatchSim() {
    var running by remember { mutableStateOf(false) }
    var olTripped by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("Press START.") }
    val ink = ink()
    val live = Palette.Active
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        OutlinedButton(onClick = {
            if (olTripped) msg = "Nothing happens: the overload contact is open. Reset it first."
            else { running = true; msg = "START closes for a moment, the coil pulls in, and the holding contact keeps it in after you let go." }
        }, modifier = Modifier.weight(1f).padding(end = 4.dp)) { Text("START") }
        OutlinedButton(onClick = {
            running = false; msg = "STOP opens the circuit. The coil drops out and so does the holding contact."
        }, modifier = Modifier.weight(1f).padding(horizontal = 2.dp)) { Text("STOP") }
    }
    Row(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = {
            olTripped = true; running = false
            msg = "The overload opens its NC contact in the coil circuit. The motor stops."
        }, modifier = Modifier.weight(1f).padding(end = 4.dp)) { Text("Trip overload") }
        OutlinedButton(onClick = {
            olTripped = false
            msg = "Overload reset. The motor does NOT restart by itself because the latch dropped out. You must press START again."
        }, modifier = Modifier.weight(1f).padding(start = 4.dp)) { Text("Reset overload") }
    }
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val w = size.width
        val l1 = 14.dp.toPx()
        val l2 = w - 14.dp.toPx()
        val r1 = 50.dp.toPx()
        val r2 = 110.dp.toPx()
        val sw = 3.dp.toPx()
        // rails
        drawLine(live, Offset(l1, 10.dp.toPx()), Offset(l1, size.height - 10.dp.toPx()), sw)
        drawLine(ink, Offset(l2, 10.dp.toPx()), Offset(l2, size.height - 10.dp.toPx()), sw)
        val xs = w * 0.18f; val xe = w * 0.30f   // STOP
        val ys = w * 0.38f; val ye = w * 0.50f   // START / holding contact
        val os = w * 0.58f; val oe = w * 0.68f   // overload
        val cx = w * 0.82f                       // coil
        val stopClosed = true
        val olClosed = !olTripped
        val energ = running && olClosed
        val c1 = live
        val afterStop = if (stopClosed) c1 else ink
        val afterStart = if (energ) live else ink
        // rung 1 wiring
        drawLine(c1, Offset(l1, r1), Offset(xs, r1), sw)
        drawLine(afterStop, Offset(xe, r1), Offset(ys, r1), sw)
        drawLine(afterStart, Offset(ye, r1), Offset(os, r1), sw)
        drawLine(if (energ) live else ink, Offset(oe, r1), Offset(cx - 14.dp.toPx(), r1), sw)
        drawLine(ink, Offset(cx + 14.dp.toPx(), r1), Offset(l2, r1), sw)
        // STOP (NC): bar across
        drawLine(ink, Offset(xs, r1 - 10.dp.toPx()), Offset(xs, r1 + 10.dp.toPx()), sw)
        drawLine(ink, Offset(xe, r1 - 10.dp.toPx()), Offset(xe, r1 + 10.dp.toPx()), sw)
        drawLine(ink, Offset(xs - 3.dp.toPx(), r1 + 12.dp.toPx()), Offset(xe + 3.dp.toPx(), r1 - 12.dp.toPx()), 2.dp.toPx())
        label("STOP", (xs + xe) / 2, r1 - 16.dp.toPx(), ink, 10f)
        // START (NO, momentary): open
        drawLine(ink, Offset(ys, r1 - 10.dp.toPx()), Offset(ys, r1 + 10.dp.toPx()), sw)
        drawLine(ink, Offset(ye, r1 - 10.dp.toPx()), Offset(ye, r1 + 10.dp.toPx()), sw)
        label("START", (ys + ye) / 2, r1 - 16.dp.toPx(), ink, 10f)
        // holding contact (NO, closed when running) in parallel with START
        drawLine(afterStop, Offset(ys - 8.dp.toPx(), r1), Offset(ys - 8.dp.toPx(), r2), sw)
        drawLine(afterStop, Offset(ys - 8.dp.toPx(), r2), Offset(ys, r2), sw)
        drawLine(ink, Offset(ys, r2 - 10.dp.toPx()), Offset(ys, r2 + 10.dp.toPx()), sw)
        drawLine(ink, Offset(ye, r2 - 10.dp.toPx()), Offset(ye, r2 + 10.dp.toPx()), sw)
        if (energ) drawLine(live, Offset(ys, r2), Offset(ye, r2), sw)
        drawLine(afterStart, Offset(ye, r2), Offset(ye + 8.dp.toPx(), r2), sw)
        drawLine(afterStart, Offset(ye + 8.dp.toPx(), r2), Offset(ye + 8.dp.toPx(), r1), sw)
        label("K1 holding contact", (ys + ye) / 2, r2 + 24.dp.toPx(), ink, 10f)
        // overload NC contact
        drawLine(ink, Offset(os, r1 - 10.dp.toPx()), Offset(os, r1 + 10.dp.toPx()), sw)
        drawLine(ink, Offset(oe, r1 - 10.dp.toPx()), Offset(oe, r1 + 10.dp.toPx()), sw)
        if (olClosed) drawLine(if (energ) live else ink, Offset(os, r1), Offset(oe, r1), sw)
        label(if (olClosed) "O/L" else "O/L TRIPPED", (os + oe) / 2, r1 - 16.dp.toPx(), if (olClosed) ink else Palette.Bad, 10f)
        // coil
        drawCircle(if (energ) Palette.Current else Color.Transparent, 14.dp.toPx(), Offset(cx, r1))
        drawCircle(ink, 14.dp.toPx(), Offset(cx, r1), style = Stroke(sw))
        label("K1", cx, r1 + 4.dp.toPx(), ink, 11f)
        label(if (energ) "MOTOR RUNNING" else "motor stopped", w / 2, size.height - 4.dp.toPx(), if (energ) Palette.Good else ink, 12f)
    }
    Explain(msg)
}

/** 4-20 mA loop: level to current, and what a broken wire looks like. */
@Composable
internal fun Loop420Sim() {
    var level by remember { mutableFloatStateOf(50f) }
    var broken by remember { mutableStateOf(false) }
    val ma = if (broken) 0f else 4f + 16f * level / 100f
    val volts = ma * 250f / 1000f
    val ink = ink()
    LabeledSlider("Tank level: ${level.roundToInt()} %", level, 0f..100f) { level = it }
    Row(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { broken = !broken }, modifier = Modifier.fillMaxWidth()) {
            Text(if (broken) "Repair the wire" else "Break the wire")
        }
    }
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val w = size.width
        // tank
        val tx = 12.dp.toPx(); val ty = 16.dp.toPx(); val tw = w * 0.22f; val th = size.height - 32.dp.toPx()
        drawRect(Palette.Water.copy(alpha = 0.55f), Offset(tx, ty + th * (1 - level / 100f)), Size(tw, th * level / 100f))
        drawRect(ink, Offset(tx, ty), Size(tw, th), style = Stroke(2.dp.toPx()))
        label("tank", tx + tw / 2, ty - 4.dp.toPx(), ink, 10f)
        // transmitter
        val sx = tx + tw + 14.dp.toPx()
        box(Offset(sx, size.height / 2 - 18.dp.toPx()), Size(w * 0.16f, 36.dp.toPx()), Color(0xFFE9ECEF), ink)
        label("sensor", sx + w * 0.08f, size.height / 2 + 4.dp.toPx(), Color(0xFF1B1F24), 10f)
        // loop wires to the controller
        val px = w * 0.68f
        val wireCol = if (broken) ink else Palette.Current
        drawLine(wireCol, Offset(sx + w * 0.16f, size.height / 2 - 10.dp.toPx()), Offset(px, size.height / 2 - 10.dp.toPx()), 3.dp.toPx())
        if (broken) {
            val mid = (sx + w * 0.16f + px) / 2
            drawLine(ink, Offset(mid - 6.dp.toPx(), size.height / 2 + 10.dp.toPx()), Offset(mid - 2.dp.toPx(), size.height / 2 + 10.dp.toPx()), 3.dp.toPx())
            drawLine(ink, Offset(sx + w * 0.16f, size.height / 2 + 10.dp.toPx()), Offset(mid - 8.dp.toPx(), size.height / 2 + 10.dp.toPx()), 3.dp.toPx())
            drawLine(ink, Offset(mid + 8.dp.toPx(), size.height / 2 + 10.dp.toPx()), Offset(px, size.height / 2 + 10.dp.toPx()), 3.dp.toPx())
            label("break", mid, size.height / 2 + 28.dp.toPx(), Palette.Bad, 10f)
        } else {
            drawLine(wireCol, Offset(sx + w * 0.16f, size.height / 2 + 10.dp.toPx()), Offset(px, size.height / 2 + 10.dp.toPx()), 3.dp.toPx())
        }
        // controller
        box(Offset(px, 18.dp.toPx()), Size(w - px - 8.dp.toPx(), size.height - 36.dp.toPx()), Color(0xFFE9ECEF), ink)
        label("controller", px + (w - px) / 2, 36.dp.toPx(), Color(0xFF1B1F24), 10f)
        label("${f1(ma)} mA", px + (w - px) / 2, size.height / 2 + 4.dp.toPx(), Color(0xFF1B1F24), 14f)
        label("${f2(volts)} V on 250 Ω", px + (w - px) / 2, size.height / 2 + 22.dp.toPx(), Color(0xFF1B1F24), 9f)
    }
    Explain(
        if (broken) "0 mA. A real reading can never be below 4 mA, so the controller knows this is a fault (broken wire or dead sensor), not an empty tank."
        else "${level.roundToInt()} % → 4 + 16 × ${level.roundToInt()}/100 = ${f1(ma)} mA. Across a 250 Ω input that's ${f2(volts)} V (4 mA = 1 V, 20 mA = 5 V)."
    )
}

/** Panels in series: string voltage, and how cold raises it. Example numbers only. */
@Composable
internal fun PvStringSim() {
    var n by remember { mutableFloatStateOf(10f) }
    var temp by remember { mutableFloatStateOf(25f) }
    val panels = n.roundToInt()
    val vocPanel = 45f            // example panel open-circuit voltage at 25 °C
    val coeff = -0.0028f          // example: -0.28 % per °C
    val vPanel = vocPanel * (1f + coeff * (temp - 25f))
    val vString = vPanel * panels
    val limit = 600f              // example inverter maximum input voltage
    val over = vString > limit
    val ink = ink()
    LabeledSlider("Panels in the string: $panels", n, 1f..16f) { n = it }
    LabeledSlider("Cell temperature: ${temp.roundToInt()} °C", temp, -5f..70f) { temp = it }
    Canvas(Modifier.fillMaxWidth().height(120.dp)) {
        val cols = 16
        val pw = (size.width - 16.dp.toPx()) / cols
        for (i in 0 until panels) {
            val x = 8.dp.toPx() + i * pw
            drawRect(Color(0xFF2F4A66), Offset(x + 2.dp.toPx(), 20.dp.toPx()), Size(pw - 4.dp.toPx(), 44.dp.toPx()))
            drawRect(ink, Offset(x + 2.dp.toPx(), 20.dp.toPx()), Size(pw - 4.dp.toPx(), 44.dp.toPx()), style = Stroke(1.dp.toPx()))
        }
        // bar of the string voltage against the example limit
        val barW = size.width - 16.dp.toPx()
        val frac = (vString / 800f).coerceIn(0f, 1f)
        drawRect(Color(0xFFE9ECEF), Offset(8.dp.toPx(), 80.dp.toPx()), Size(barW, 14.dp.toPx()))
        drawRect(if (over) Palette.Bad else Palette.Good, Offset(8.dp.toPx(), 80.dp.toPx()), Size(barW * frac, 14.dp.toPx()))
        val lx = 8.dp.toPx() + barW * (limit / 800f)
        drawLine(ink, Offset(lx, 74.dp.toPx()), Offset(lx, 100.dp.toPx()), 2.dp.toPx())
        label("example limit ${limit.roundToInt()} V", lx, 112.dp.toPx(), ink, 9f)
    }
    Explain(
        "Each panel ${f1(vPanel)} V × $panels = ${vString.roundToInt()} V open-circuit. " +
            (if (over) "That is over the example inverter limit. On a cold morning this string could damage the inverter."
            else "Under the example limit.") +
            " Colder panels make MORE voltage, so designers check the coldest expected temperature."
    )
    Explain("Example figures only (45 V panel, -0.28 %/°C, 600 V inverter). Use the real panel and inverter datasheets and AS/NZS 5033.", MaterialTheme.colorScheme.onSurfaceVariant)
}
