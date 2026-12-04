package com.sparkstart.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sparkstart.app.data.Ask
import com.sparkstart.app.data.Block
import com.sparkstart.app.data.Bullets
import com.sparkstart.app.data.Deep
import com.sparkstart.app.data.FaultFind
import com.sparkstart.app.data.Hazard
import com.sparkstart.app.data.Order
import com.sparkstart.app.data.P
import com.sparkstart.app.data.Quiz
import com.sparkstart.app.data.Std
import com.sparkstart.app.data.Tip
import com.sparkstart.app.data.Vis
import com.sparkstart.app.data.WhyNot
import com.sparkstart.app.visuals.VisualHost

@Composable
fun Header(title: String, onBack: (() -> Unit)? = null, trailing: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
        } else {
            Spacer(Modifier.width(16.dp))
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
            maxLines = 2
        )
        trailing()
    }
}

/** Small section label, e.g. "UNDERGROUND MINING". */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        letterSpacing = 1.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = 16.dp, bottom = 6.dp)
    )
}

@Composable
fun Pill(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Text(
        text,
        color = if (selected) cs.onPrimary else cs.onSurface,
        fontSize = 13.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        modifier = modifier
            .padding(3.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) cs.primary else cs.surface)
            .border(1.dp, if (selected) cs.primary else cs.outline, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

/** Quiet callout: thin coloured bar on the left, small label, normal text. */
@Composable
fun Callout(label: String, body: String, accent: Color) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(8.dp))
            .background(accent.copy(alpha = 0.07f))
    ) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(accent))
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, color = accent, fontWeight = FontWeight.SemiBold)
            Text(body, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
fun BlockView(b: Block, onSolved: () -> Unit) {
    when (b) {
        is P -> Text(b.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 6.dp))
        is Bullets -> Column(Modifier.padding(vertical = 4.dp)) {
            b.items.forEach {
                Row(Modifier.padding(vertical = 3.dp)) {
                    Box(
                        Modifier.padding(top = 9.dp).size(5.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(it, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        is Tip -> Callout("Tip", b.text, Accent.Tip)
        is Hazard -> Callout("Hazard", b.text, Accent.Hazard)
        is WhyNot -> Callout("Why you can't do it that way", b.text, Accent.WhyNot)
        is FaultFind -> FaultBlock(b)
        is Std -> Callout(
            "Standard: ${b.ref}",
            b.text + "\n\nCheck this in your own copy. Clause numbers and limits can change with amendments.",
            Accent.Standard
        )
        is Ask -> Callout("Confirm on site", b.text, Accent.Site)
        is Vis -> VisualHost(b.visual, b.caption)
        is Deep -> DeepBox(b.text)
        is Quiz -> QuizBlock(b, onSolved)
        is Order -> OrderBlock(b, onSolved)
    }
}

@Composable
private fun FaultBlock(b: FaultFind) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(8.dp))
            .background(Accent.Fault.copy(alpha = 0.07f))
    ) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(Accent.Fault))
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text("HOW TO FIND THE FAULT", style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, color = Accent.Fault, fontWeight = FontWeight.SemiBold)
            b.steps.forEachIndexed { i, s ->
                Row(Modifier.padding(top = 6.dp)) {
                    Text("${i + 1}.", fontWeight = FontWeight.SemiBold, modifier = Modifier.width(26.dp))
                    Text(s, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun DeepBox(text: String) {
    var open by remember(text) { mutableStateOf(false) }
    OutlinedCard(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { open = !open }) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Go deeper", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                Text(if (open) "Hide" else "Show", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            AnimatedVisibility(open) {
                Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

/**
 * Multiple-choice question: pick an answer, then press Check.
 * A wrong answer is greyed out and you get another go; the answer is only shown after
 * two wrong tries (or when only one option is left).
 * [onDone] is called once with true if it was right on the first try.
 */
@Composable
fun ChoiceQuestion(q: Quiz, onDone: (firstTry: Boolean) -> Unit) {
    val cs = MaterialTheme.colorScheme
    var selected by remember(q) { mutableStateOf<Int?>(null) }
    var wrong by remember(q) { mutableStateOf(setOf<Int>()) }
    var finished by remember(q) { mutableStateOf(false) }
    var gotIt by remember(q) { mutableStateOf(false) }
    var lastWrong by remember(q) { mutableStateOf(false) }

    Column {
        q.options.forEachIndexed { i, o ->
            val isWrong = i in wrong
            val isAnswer = i == q.answer
            val isSel = selected == i
            val bg = when {
                finished && isAnswer -> Palette.Good.copy(alpha = 0.14f)
                isWrong -> cs.error.copy(alpha = 0.08f)
                isSel -> cs.primaryContainer
                else -> cs.surface
            }
            val border = when {
                finished && isAnswer -> Palette.Good
                isSel && !finished -> cs.primary
                else -> cs.outlineVariant
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .border(BorderStroke(1.dp, border), RoundedCornerShape(10.dp))
                    .clickable(enabled = !finished && !isWrong) { selected = i; lastWrong = false }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(18.dp).clip(CircleShape)
                        .border(2.dp, if (isSel && !finished) cs.primary else cs.outline, CircleShape)
                        .background(if (isSel && !finished) cs.primary else Color.Transparent)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    o,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isWrong) cs.onSurfaceVariant else cs.onSurface,
                    textDecoration = if (isWrong) TextDecoration.LineThrough else null
                )
            }
        }
        if (!finished) {
            if (lastWrong) {
                Text(
                    "Not quite. Have another look and try again.",
                    color = cs.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            Button(
                onClick = {
                    val s = selected ?: return@Button
                    if (s == q.answer) {
                        gotIt = wrong.isEmpty()
                        finished = true
                        onDone(gotIt)
                    } else {
                        wrong = wrong + s
                        selected = null
                        lastWrong = true
                        val left = q.options.size - wrong.size
                        if (wrong.size >= 2 || left <= 1) {
                            finished = true
                            gotIt = false
                            onDone(false)
                        }
                    }
                },
                enabled = selected != null,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) { Text("Check answer") }
        } else {
            Column(Modifier.padding(top = 8.dp)) {
                Text(
                    if (gotIt) "Correct" else if (wrong.isEmpty()) "Correct" else if (selected == q.answer) "Got there" else "The answer is: ${q.options[q.answer]}",
                    fontWeight = FontWeight.SemiBold,
                    color = if (gotIt || selected == q.answer) Palette.Good else cs.onSurface
                )
                Text(q.why, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun QuizBlock(q: Quiz, onSolved: () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text("QUICK CHECK", style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            Text(q.q, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp, bottom = 6.dp))
            ChoiceQuestion(q) { onSolved() }
        }
    }
}

@Composable
fun OrderBlock(o: Order, onSolved: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shuffled = remember(o) {
        var s = o.steps.shuffled()
        var guard = 0
        while (s == o.steps && o.steps.size > 1 && guard < 10) {
            s = o.steps.shuffled(); guard++
        }
        s
    }
    var chosen by remember(o) { mutableStateOf(listOf<String>()) }
    var wrong by remember(o) { mutableStateOf<String?>(null) }
    val finished = chosen.size == o.steps.size
    OutlinedCard(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text("PUT IT IN ORDER", style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, color = cs.primary, fontWeight = FontWeight.SemiBold)
            Text(o.prompt, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp, bottom = 6.dp))
            chosen.forEachIndexed { i, s ->
                Text(
                    "${i + 1}.  $s",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Palette.Good.copy(alpha = 0.12f))
                        .padding(10.dp)
                )
            }
            if (!finished) {
                Text("Tap the next step:", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp, bottom = 2.dp))
                shuffled.filter { it !in chosen }.forEach { s ->
                    Text(
                        s,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (wrong == s) cs.error.copy(alpha = 0.08f) else cs.surface)
                            .border(1.dp, cs.outlineVariant, RoundedCornerShape(10.dp))
                            .clickable {
                                if (s == o.steps[chosen.size]) {
                                    chosen = chosen + s
                                    wrong = null
                                    if (chosen.size == o.steps.size) onSolved()
                                } else {
                                    wrong = s
                                }
                            }
                            .padding(10.dp)
                    )
                }
                if (wrong != null) {
                    Text("Not yet. Something else has to happen first.", color = cs.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                }
            } else {
                Text("All in the right order.", fontWeight = FontWeight.SemiBold, color = Palette.Good, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

@Composable
fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
