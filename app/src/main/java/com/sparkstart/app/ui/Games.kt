package com.sparkstart.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sparkstart.app.content.Course
import com.sparkstart.app.data.Quiz
import com.sparkstart.app.data.Store
import kotlinx.coroutines.delay

// ======================================================================= scenarios

private enum class Rating { BEST, OK, UNSAFE }
private data class Choice(val text: String, val rating: Rating, val why: String)
private data class Scenario(val title: String, val situation: String, val choices: List<Choice>)

/** General good practice only. Site procedures and your supervisor come first. */
private val scenarios = listOf(
    Scenario(
        "Before you start",
        "You've been asked to replace a light switch. The circuit breaker is labelled. What do you do first?",
        listOf(
            Choice("Turn the breaker off, lock and tag it, then test-prove-test the switch dead with an approved tester", Rating.BEST, "Isolate, secure, and prove dead before touching anything. The label could be wrong."),
            Choice("Turn the breaker off and check with a non-contact volt stick", Rating.UNSAFE, "A non-contact tester can miss voltage. Use an approved contact tester and prove it on a known live source before and after."),
            Choice("Flick the light switch to see if the light goes off", Rating.UNSAFE, "That only tells you the lamp is off. The switch can still have a live active on it.")
        )
    ),
    Scenario(
        "Someone is getting a shock",
        "A workmate is stuck to a faulty extension lead and can't let go. What do you do?",
        listOf(
            Choice("Grab them and pull them off", Rating.UNSAFE, "You can become part of the circuit and get the same shock."),
            Choice("Cut the supply (switch off or unplug at the source) without touching them, then call 000 and start first aid", Rating.BEST, "Remove the supply first. Once it's dead, call for help and start CPR if they're not breathing normally."),
            Choice("Run to find a supervisor", Rating.OK, "Getting help matters, but cutting the supply comes first if you can do it safely.")
        )
    ),
    Scenario(
        "Fallen power line",
        "After a storm, a power line is lying across a parked car. A crowd is gathering. What do you do?",
        listOf(
            Choice("Lift it off the car with a dry piece of timber", Rating.UNSAFE, "Never approach it. Treat every fallen line as live."),
            Choice("Stay at least 8 m away, keep people back, and call the network operator's emergency line", Rating.BEST, "In Perth that's Western Power on 13 13 51 (Horizon Power 13 23 51 in regional WA). Call 000 if someone is hurt."),
            Choice("Tell the car owner to drive off it slowly", Rating.UNSAFE, "Anyone in the car should stay inside unless there's a fire. Stepping out can create a path to ground.")
        )
    ),
    Scenario(
        "RCD keeps tripping in the rain",
        "A house RCD trips every time it rains. The owner wants it fixed today. What's your approach?",
        listOf(
            Choice("Swap the RCD for a plain circuit breaker so it stops tripping", Rating.UNSAFE, "That removes protection the Wiring Rules require. The RCD is doing its job."),
            Choice("Isolate, then insulation-test the circuits on that RCD and check outdoor fittings and junction boxes for water", Rating.BEST, "Water getting into an outdoor fitting or buried join is a common cause. Find it, fix it, then re-test."),
            Choice("Replace the RCD with a new one", Rating.OK, "Possible if the RCD itself is faulty, but test the circuits first. A new RCD will trip on the same leak.")
        )
    ),
    Scenario(
        "Pump trips on overload",
        "A pump trips on overload a few minutes after each start. What's the best next step?",
        listOf(
            Choice("Turn the overload setting up until it stops tripping", Rating.UNSAFE, "The overload is set to protect the motor. Winding it up hides the fault and can burn the motor out."),
            Choice("Measure the running current on each phase at the starter and compare it with the motor nameplate", Rating.BEST, "High or uneven current points to a blocked or worn pump, a lost phase or a bad connection. Then find the cause."),
            Choice("Keep resetting it and restarting", Rating.UNSAFE, "Repeated hot restarts stress the motor. Find out why it's drawing too much current.")
        )
    ),
    Scenario(
        "Motor runs backwards",
        "You've reconnected a three-phase motor and it spins the wrong way. What do you change?",
        listOf(
            Choice("Swap active and neutral", Rating.UNSAFE, "A three-phase motor like this has no neutral to swap, and swapping active and neutral is never a fix."),
            Choice("Isolate, then swap any two of the three phases", Rating.BEST, "Swapping two phases reverses the rotating field. Isolate and prove dead first."),
            Choice("Swap all three phases around", Rating.OK, "Rotating all three (L1→L2→L3→L1) keeps the same direction. You need to swap just two.")
        )
    ),
    Scenario(
        "Testing a motor on a drive",
        "You need to insulation-test a motor that's fed from a variable speed drive. What do you do first?",
        listOf(
            Choice("Test straight from the drive output terminals", Rating.UNSAFE, "The test voltage can damage the drive's electronics."),
            Choice("Isolate, wait for the drive's capacitors to discharge, then disconnect the motor cable from the drive", Rating.BEST, "Drives store energy in their DC bus. Wait the time on the label, prove dead, disconnect, then test."),
            Choice("Set the drive to 0 Hz and test", Rating.UNSAFE, "0 Hz doesn't isolate anything. The drive is still connected and energised.")
        )
    ),
    Scenario(
        "Tingle from a tap",
        "A customer says they felt a tingle touching the kitchen tap. What do you do?",
        listOf(
            Choice("Tell them it's normal static", Rating.UNSAFE, "A tingle from a tap can mean a serious earthing or neutral fault."),
            Choice("Treat it as an electric shock: keep people away from it, and report it to the network operator straight away", Rating.BEST, "In WA, shocks must be reported immediately to the network operator. It may be a fault on their side or in the installation."),
            Choice("Come back next week to look at it", Rating.UNSAFE, "It could get worse. Make it safe and report it now.")
        )
    )
)

@Composable
fun ScenarioGame(store: Store, onBack: () -> Unit) {
    var round by remember { mutableIntStateOf(0) }
    val list = remember(round) { scenarios.shuffled() }
    var idx by remember(round) { mutableIntStateOf(0) }
    var score by remember(round) { mutableIntStateOf(0) }
    var picked by remember(round, idx) { mutableStateOf<Int?>(null) }
    var saved by remember(round) { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme

    Column(Modifier.fillMaxSize()) {
        Header("What would you do?", onBack)
        if (idx >= list.size) {
            LaunchedEffect(round) { if (!saved) { store.recordGame("scenario", score); saved = true } }
            GameOver("$score / ${list.size * 2}", "points. 2 for the best call, 1 for an OK one.", onAgain = { round++ }, onBack = onBack)
            return@Column
        }
        val sc = list[idx]
        LinearProgressIndicator(
            progress = { idx.toFloat() / list.size },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(6.dp).clip(RoundedCornerShape(3.dp))
        )
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(sc.title.uppercase(), style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = cs.primary, fontWeight = FontWeight.SemiBold)
            Text(sc.situation, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 10.dp))
            sc.choices.forEachIndexed { i, c ->
                val p = picked
                val shown = p != null
                val accent = when (c.rating) {
                    Rating.BEST -> Palette.Good
                    Rating.OK -> Accent.Fault
                    Rating.UNSAFE -> cs.error
                }
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (shown && (i == p || c.rating == Rating.BEST)) accent.copy(alpha = 0.10f) else cs.surface)
                        .border(1.dp, if (shown && (i == p || c.rating == Rating.BEST)) accent else cs.outlineVariant, RoundedCornerShape(12.dp))
                        .clickable(enabled = !shown) {
                            picked = i
                            score += when (c.rating) { Rating.BEST -> 2; Rating.OK -> 1; Rating.UNSAFE -> 0 }
                        }
                        .padding(14.dp)
                ) {
                    Text(c.text, style = MaterialTheme.typography.bodyLarge)
                    if (shown && (i == p || c.rating == Rating.BEST)) {
                        Text(
                            when (c.rating) { Rating.BEST -> "Best call"; Rating.OK -> "Not the best"; Rating.UNSAFE -> "Unsafe" },
                            fontWeight = FontWeight.SemiBold, color = accent, modifier = Modifier.padding(top = 8.dp)
                        )
                        Text(c.why, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
            Text("General good practice. Your site's procedures and your supervisor come first.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 10.dp))
        }
        if (picked != null) {
            Button(onClick = { idx++ }, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                Text(if (idx == list.lastIndex) "See my score" else "Next scenario")
            }
        }
    }
}

// ======================================================================= match-up

private val pairs = listOf(
    "RCD" to "Trips when current leaks to earth",
    "Circuit breaker" to "Trips on overload or short circuit",
    "RCBO" to "RCD and circuit breaker in one",
    "MEN link" to "Joins neutral to earth at the main switchboard",
    "Active" to "The wire at full voltage from the supply",
    "Neutral" to "The return path, close to earth potential",
    "Protective earth" to "Carries fault current so protection operates",
    "Insulation resistance test" to "Checks for leakage between conductors and earth",
    "Continuity test" to "Checks a conductor is joined all the way through",
    "Polarity test" to "Checks switches and fuses are in the active",
    "Contactor" to "A switch operated by a coil",
    "Overload relay" to "Protects a motor from drawing too much current for too long",
    "VSD" to "Controls motor speed by changing frequency",
    "PLC" to "A small industrial computer that runs control logic",
    "Class II appliance" to "Double insulated, no earth wire",
    "4 mA" to "0% on a 4-20 mA loop",
    "Test-prove-test" to "Prove the tester works before and after testing dead",
    "Voltage drop" to "Voltage lost along a cable under load",
    "Pilot core" to "Monitors earth continuity in a trailing cable",
    "Isolation" to "Disconnecting and securing a supply so it can't be turned on"
)

@Composable
fun MatchGame(store: Store, onBack: () -> Unit) {
    var round by remember { mutableIntStateOf(0) }
    val set = remember(round) { pairs.shuffled().take(5) }
    val rights = remember(round) { set.shuffled() }
    var selLeft by remember(round) { mutableStateOf<Int?>(null) }
    var matched by remember(round) { mutableStateOf(setOf<Int>()) }
    var misses by remember(round) { mutableIntStateOf(0) }
    var wrongFlash by remember(round) { mutableStateOf<Int?>(null) }
    var secs by remember(round) { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var roundsDone by remember { mutableIntStateOf(0) }
    val finished = matched.size == set.size
    val cs = MaterialTheme.colorScheme

    LaunchedEffect(round, finished) {
        while (!finished) { delay(1000); secs++ }
    }
    LaunchedEffect(wrongFlash) { if (wrongFlash != null) { delay(700); wrongFlash = null } }

    Column(Modifier.fillMaxSize()) {
        Header("Match-up", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text("Tap a term, then what it means.  ${secs}s · $misses missed", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(0.42f)) {
                    set.forEachIndexed { i, (term, _) ->
                        val done = i in matched
                        Tile(term, selected = selLeft == i, done = done, wrong = false) { if (!done) selLeft = i }
                    }
                }
                Column(Modifier.weight(0.58f)) {
                    rights.forEachIndexed { j, pr ->
                        val li = set.indexOf(pr)
                        val done = li in matched
                        Tile(pr.second, selected = false, done = done, wrong = wrongFlash == j) {
                            val l = selLeft ?: return@Tile
                            if (done) return@Tile
                            if (l == li) {
                                matched = matched + li
                                selLeft = null
                            } else {
                                misses++
                                wrongFlash = j
                            }
                        }
                    }
                }
            }
            if (finished) {
                val pts = (set.size * 10 - misses * 3 - secs / 5).coerceAtLeast(5)
                LaunchedEffect(round) {
                    total += pts
                    roundsDone++
                    store.recordGame("match", pts)
                }
                Text("All matched in ${secs}s with $misses missed: $pts points.", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                Button(onClick = { round++ }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Next set") }
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 16.dp)) { Text("Done") }
            }
        }
    }
}

@Composable
private fun Tile(text: String, selected: Boolean, done: Boolean, wrong: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val bg = when {
        done -> Palette.Good.copy(alpha = 0.12f)
        wrong -> cs.error.copy(alpha = 0.10f)
        selected -> cs.primaryContainer
        else -> cs.surface
    }
    val border = when {
        done -> Palette.Good
        wrong -> cs.error
        selected -> cs.primary
        else -> cs.outlineVariant
    }
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (done) cs.onSurfaceVariant else cs.onSurface,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 64.dp)
            .clip(RoundedCornerShape(10.dp)).background(bg).border(1.dp, border, RoundedCornerShape(10.dp))
            .clickable(enabled = !done) { onClick() }.padding(10.dp)
    )
}

// ======================================================================= speed round

@Composable
fun SpeedGame(store: Store, onBack: () -> Unit) {
    var round by remember { mutableIntStateOf(0) }
    var started by remember(round) { mutableStateOf(false) }
    val deck = remember(round) { Course.quizzes(null).filter { q -> q.options.all { it.length <= 60 } }.shuffled() }
    var idx by remember(round) { mutableIntStateOf(0) }
    var score by remember(round) { mutableIntStateOf(0) }
    var left by remember(round) { mutableIntStateOf(60) }
    var flash by remember(round) { mutableStateOf<Boolean?>(null) }
    val missed = remember(round) { mutableListOf<Quiz>() }
    var saved by remember(round) { mutableStateOf(false) }
    val over = started && (left <= 0 || idx >= deck.size)
    val cs = MaterialTheme.colorScheme

    LaunchedEffect(round, started) {
        if (started) while (left > 0) { delay(1000); left-- }
    }
    LaunchedEffect(flash) { if (flash != null) { delay(350); flash = null } }

    Column(Modifier.fillMaxSize()) {
        Header("Speed round", onBack)
        when {
            !started -> Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("60 seconds", fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text("Answer as many as you can. One tap per question, no second goes. You'll see the ones you missed at the end.", textAlign = TextAlign.Center, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                val best = store.bestGame("speed")
                if (best > 0) Text("Your best: $best", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 12.dp))
                Button(onClick = { started = true }, modifier = Modifier.fillMaxWidth().padding(top = 20.dp)) { Text("Start") }
            }
            over -> {
                LaunchedEffect(round) { if (!saved) { store.recordGame("speed", score); saved = true } }
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                    Text("$score right", fontSize = 36.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
                    Text("out of $idx answered", color = cs.onSurfaceVariant, modifier = Modifier.align(Alignment.CenterHorizontally))
                    if (missed.isNotEmpty()) {
                        SectionLabel("Review the ones you missed")
                        missed.forEach { q ->
                            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(cs.surface).border(1.dp, cs.outlineVariant, RoundedCornerShape(12.dp)).padding(12.dp)) {
                                Text(q.q, fontWeight = FontWeight.SemiBold)
                                Text("Answer: ${q.options[q.answer]}", color = Palette.Good, modifier = Modifier.padding(top = 4.dp))
                                Text(q.why, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                    Button(onClick = { round++ }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) { Text("Play again") }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) { Text("Done") }
                }
            }
            else -> {
                val q = deck[idx]
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${left}s", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (left <= 10) cs.error else cs.onSurface, modifier = Modifier.width(56.dp))
                    LinearProgressIndicator(progress = { left / 60f }, modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)))
                    Text("  $score", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                key(idx) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
                        Text(q.q, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 10.dp))
                        q.options.forEachIndexed { i, o ->
                            Text(
                                o,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp))
                                    .background(cs.surface).border(1.dp, cs.outlineVariant, RoundedCornerShape(12.dp))
                                    .clickable {
                                        val ok = i == q.answer
                                        if (ok) score++ else missed += q
                                        flash = ok
                                        idx++
                                    }
                                    .padding(14.dp)
                            )
                        }
                    }
                }
                val f = flash
                Text(
                    when (f) { true -> "Right"; false -> "Missed. It's in the review at the end."; null -> " " },
                    color = if (f == true) Palette.Good else cs.error,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun GameOver(big: String, small: String, onAgain: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(big, fontSize = 40.sp, fontWeight = FontWeight.Bold)
        Text(small, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onAgain, modifier = Modifier.fillMaxWidth().padding(top = 20.dp)) { Text("Play again") }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Done") }
    }
}
