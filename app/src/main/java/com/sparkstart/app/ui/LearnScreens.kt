package com.sparkstart.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sparkstart.app.content.Course
import com.sparkstart.app.content.Profile
import com.sparkstart.app.content.Sector
import com.sparkstart.app.content.Sectors
import com.sparkstart.app.data.Lesson
import com.sparkstart.app.data.Level
import com.sparkstart.app.data.Order
import com.sparkstart.app.data.Quiz
import com.sparkstart.app.data.Store
import java.time.LocalTime

// ---------------------------------------------------------------- shared list pieces

/** A white rounded group that holds rows, like a settings list. */
@Composable
fun ListGroup(content: @Composable ColumnScope.() -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cs.surface)
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(14.dp)),
        content = content
    )
}

@Composable
fun NavRow(
    title: String,
    sub: String,
    icon: ImageVector? = null,
    trailing: String? = null,
    showDivider: Boolean = false,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    if (showDivider) HorizontalDivider(Modifier.padding(start = if (icon != null) 64.dp else 14.dp), color = cs.outlineVariant)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable { onClick() }.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(cs.primaryContainer),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = cs.primary, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (trailing != null) {
            Text(trailing, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 8.dp))
        }
        Icon(LineIcons.Chevron, null, tint = cs.outline, modifier = Modifier.size(18.dp).padding(start = 2.dp))
    }
}

private fun sectorProgress(store: Store, s: Sector): Pair<Int, Int> {
    val ids = Sectors.sectorLessonIds(s)
    return ids.count { it in store.done } to ids.size
}

private fun greeting(): String = when (LocalTime.now().hour) {
    in 4..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    else -> "Good evening"
}

// ---------------------------------------------------------------- home

@Composable
fun HomeScreen(
    store: Store,
    onSector: (String) -> Unit,
    onLesson: (String) -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onAllLevels: () -> Unit
) {
    val v = store.version
    val cs = MaterialTheme.colorScheme
    val done = store.done
    val mine = Sectors.all.filter { it.id in store.areas }
    val core = Sectors.all.filter { it.id in Profile.coreSectorIds }
    val more = Sectors.all.filter { it.id !in store.areas && it.id !in Profile.coreSectorIds }
    val recs = remember(done, store.areas, store.experience, store.goals, v) {
        Profile.recommended(store.areas, store.experience, store.goals, done)
    }
    val level = Profile.startLevel(store.experience)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(greeting(), style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                    Text("What do you want to learn?", fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
                }
                IconButton(onClick = onSettings) { Icon(LineIcons.Settings, contentDescription = "Settings") }
            }
            // profile chip
            Row(
                Modifier.padding(top = 10.dp).clip(RoundedCornerShape(50)).background(cs.surface)
                    .border(1.dp, cs.outlineVariant, RoundedCornerShape(50)).clickable { onProfile() }
                    .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(24.dp).clip(CircleShape).background(cs.primaryContainer), contentAlignment = Alignment.Center) {
                    Text((Profile.roles.getOrNull(store.role)?.label ?: "?").take(1), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = cs.primary)
                }
                Spacer(Modifier.width(8.dp))
                Text(Profile.summary(store.role, store.experience, store.areas), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                Text("  Edit", style = MaterialTheme.typography.bodyMedium, color = cs.primary, fontWeight = FontWeight.SemiBold)
            }
            // continue
            val last = store.lastLesson()?.let { Course.lesson(it) }
            if (last != null && last.id !in done) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(14.dp)).background(cs.primary)
                        .clickable { onLesson(last.id) }.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        val streak = store.displayStreak()
                        Text("Continue" + if (streak > 1) " · $streak day streak" else "", style = MaterialTheme.typography.labelMedium, color = cs.onPrimary.copy(alpha = 0.8f))
                        Text(last.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = cs.onPrimary)
                    }
                    Icon(LineIcons.Chevron, null, tint = cs.onPrimary)
                }
            }
            if (recs.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("RECOMMENDED FOR YOU", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Text("All levels", style = MaterialTheme.typography.labelLarge, color = cs.primary, modifier = Modifier.clickable { onAllLevels() }.padding(4.dp))
                }
            }
        }
        if (recs.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(recs, key = { it.id }) { l -> RecCard(l, l.level == level) { onLesson(l.id) } }
                }
            }
        }
        if (mine.isNotEmpty()) {
            item { SectionLabel("Your areas") }
            item { SectorGroup(store, mine, onSector) }
        }
        item { SectionLabel("Core skills") }
        item { SectorGroup(store, core, onSector) }
        item { SectionLabel(if (mine.isEmpty()) "Trade areas" else "More areas") }
        item { SectorGroup(store, more, onSector) }
        item {
            Text(
                "A study aid only. Your training, supervisor, site procedures and the standards come first.",
                style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
private fun RecCard(l: Lesson, atYourLevel: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.width(170.dp).heightIn(min = 112.dp).clip(RoundedCornerShape(14.dp)).background(cs.surface)
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(14.dp)).clickable { onClick() }.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(l.level.label.uppercase(), style = MaterialTheme.typography.labelSmall, letterSpacing = 0.6.sp, color = if (atYourLevel) cs.primary else cs.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
        Text(l.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Text("${l.minutes} min", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
    }
}

@Composable
private fun SectorGroup(store: Store, list: List<Sector>, onSector: (String) -> Unit) {
    ListGroup {
        list.forEachIndexed { i, s ->
            val (n, total) = sectorProgress(store, s)
            NavRow(
                title = s.title,
                sub = s.blurb + if (n > 0) " · ${n * 100 / maxOf(total, 1)}% done" else "",
                icon = LineIcons.forSector(s.icon),
                showDivider = i > 0
            ) { onSector(s.id) }
        }
    }
}

// ---------------------------------------------------------------- sector and topic

@Composable
fun SectorScreen(store: Store, id: String, onBack: () -> Unit, onTopic: (String) -> Unit, onQuiz: (String) -> Unit) {
    val s = Sectors.sector(id) ?: return
    val v = store.version
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize()) {
        Header(s.title, onBack)
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
            item {
                Text(s.blurb, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                SectionLabel("Topics")
            }
            item {
                ListGroup {
                    s.subs.forEachIndexed { i, sub ->
                        val ls = Sectors.lessons(sub)
                        val n = if (v >= 0) ls.count { it.id in store.done } else 0
                        NavRow(
                            title = sub.title,
                            sub = sub.blurb,
                            trailing = "$n/${ls.size}",
                            showDivider = i > 0
                        ) { onTopic(sub.id) }
                    }
                }
            }
            item {
                OutlinedButton(onClick = { onQuiz(s.id) }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    Text("Quiz me on ${s.title}")
                }
            }
        }
    }
}

@Composable
fun TopicScreen(store: Store, subId: String, onBack: () -> Unit, onLesson: (String) -> Unit, onQuiz: (String) -> Unit) {
    val (sector, sub) = Sectors.sub(subId) ?: return
    val v = store.version
    val cs = MaterialTheme.colorScheme
    val all = Sectors.lessons(sub)
    val mine = Profile.startLevel(store.experience)
    val levelsHere = Level.entries.filter { l -> all.any { it.level == l } }
    // 0 = suited to you, 1 = all levels, 2.. = one level
    var filter by rememberSaveable(subId) { mutableIntStateOf(if (store.onboarded && store.experience >= 0) 0 else 1) }
    val suited = all.filter { kotlin.math.abs(it.level.ordinal - mine.ordinal) <= 0 }
    val shown = when {
        filter == 0 -> suited.ifEmpty { all }
        filter == 1 -> all
        else -> all.filter { it.level == levelsHere.getOrNull(filter - 2) }
    }
    Column(Modifier.fillMaxSize()) {
        Header(sub.title, onBack)
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
            item {
                Text("${sector.title} · ${sub.blurb}", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 10.dp)) {
                    Pill("For you", filter == 0, { filter = 0 })
                    Pill("All levels", filter == 1, { filter = 1 })
                    levelsHere.forEachIndexed { i, l -> Pill(l.label, filter == i + 2, { filter = i + 2 }) }
                }
                if (filter == 0 && suited.isEmpty() && all.isNotEmpty()) {
                    Text("Nothing at your level here, so you're seeing everything.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
                }
            }
            item {
                ListGroup {
                    shown.forEachIndexed { i, l ->
                        val isDone = l.id in store.done
                        val pos = if (v >= 0) store.position(l.id) else 0
                        val extra = when {
                            isDone -> " · Done"
                            pos > 0 -> " · Page ${pos + 1} of ${l.pages.size}"
                            else -> ""
                        }
                        LessonRow(l, "${l.level.label} · ${l.minutes} min$extra", isDone, i > 0) { onLesson(l.id) }
                    }
                }
            }
            item {
                OutlinedButton(onClick = { onQuiz(sub.id) }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    Text("Quiz me on this topic")
                }
            }
        }
    }
}

@Composable
private fun LessonRow(l: Lesson, meta: String, isDone: Boolean, divider: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    if (divider) HorizontalDivider(Modifier.padding(start = 52.dp), color = cs.outlineVariant)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 60.dp).clickable { onClick() }.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(24.dp).clip(CircleShape)
                .background(if (isDone) cs.primary else cs.surface)
                .border(2.dp, if (isDone) cs.primary else cs.outline, CircleShape),
            contentAlignment = Alignment.Center
        ) { if (isDone) Icon(LineIcons.Check, null, tint = cs.onPrimary, modifier = Modifier.size(14.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(l.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(meta, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        Icon(LineIcons.Chevron, null, tint = cs.outline, modifier = Modifier.size(18.dp))
    }
}

/** Every lesson, grouped by level. Reached from "All levels" on the home screen. */
@Composable
fun AllLessonsScreen(store: Store, onBack: () -> Unit, onLesson: (String) -> Unit) {
    var level by rememberSaveable { mutableIntStateOf(Profile.startLevel(store.experience).ordinal) }
    val cs = MaterialTheme.colorScheme
    val lessons = remember(level) {
        Sectors.all.flatMap { s -> s.subs.flatMap { it.lessonIds } }.distinct()
            .mapNotNull { Course.lesson(it) }.filter { it.level.ordinal == level }
    }
    Column(Modifier.fillMaxSize()) {
        Header("All lessons by level", onBack)
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(bottom = 10.dp)) {
                    Level.entries.forEach { l -> Pill(l.label, level == l.ordinal, { level = l.ordinal }) }
                }
                Text("${lessons.size} lessons", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(bottom = 6.dp))
            }
            item {
                ListGroup {
                    lessons.forEachIndexed { i, l ->
                        LessonRow(l, "${l.minutes} min" + if (l.id in store.done) " · Done" else "", l.id in store.done, i > 0) { onLesson(l.id) }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- lesson

@Composable
fun LessonScreen(store: Store, id: String, onClose: () -> Unit, onOpenLesson: (String) -> Unit) {
    val lesson = Course.lesson(id) ?: return
    val cs = MaterialTheme.colorScheme
    val reviewing = id in store.done
    var pageIdx by remember(id) { mutableIntStateOf(store.position(id).coerceIn(0, lesson.pages.lastIndex)) }
    var finished by remember(id) { mutableStateOf(false) }
    var showFlag by remember { mutableStateOf(false) }
    LaunchedEffect(id) { store.setLast(id) }

    if (finished) {
        val next = Course.nextLesson(id)
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(Modifier.size(64.dp).clip(CircleShape).background(cs.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(LineIcons.Check, null, tint = cs.primary, modifier = Modifier.size(34.dp))
            }
            Text("Lesson complete", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            Text(lesson.title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, color = cs.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
            if (next != null) {
                Button(onClick = { onOpenLesson(next.id) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Next: ${next.title}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text("Back to the list")
            }
        }
        return
    }

    val page = lesson.pages[pageIdx]
    val needs = page.blocks.count { it is Quiz || it is Order }
    var solved by remember(id, pageIdx) { mutableIntStateOf(0) }
    val canGo = reviewing || solved >= needs

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(LineIcons.Close, contentDescription = "Close lesson") }
            LinearProgressIndicator(
                progress = { (pageIdx + 1f) / lesson.pages.size },
                modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp))
            )
            IconButton(onClick = { showFlag = true }) { Icon(LineIcons.Flag, contentDescription = "Flag this page") }
        }
        key(id, pageIdx) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)
            ) {
                Text(
                    "${lesson.title} · ${pageIdx + 1} of ${lesson.pages.size}",
                    style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant
                )
                Text(page.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                page.blocks.forEach { b -> BlockView(b, onSolved = { solved++ }) }
                Spacer(Modifier.height(24.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp)) {
            if (pageIdx > 0) {
                OutlinedButton(onClick = {
                    pageIdx--
                    store.setPosition(id, pageIdx)
                }) { Text("Back") }
                Spacer(Modifier.width(8.dp))
            }
            val last = pageIdx == lesson.pages.lastIndex
            Button(
                onClick = {
                    if (last) {
                        store.completeLesson(id)
                        finished = true
                    } else {
                        pageIdx++
                        store.setPosition(id, pageIdx)
                    }
                },
                enabled = canGo,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    when {
                        !canGo -> "Answer the question to continue"
                        last -> "Finish lesson"
                        else -> "Next"
                    }
                )
            }
        }
    }

    if (showFlag) {
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFlag = false },
            title = { Text("Flag this page") },
            text = {
                Column {
                    Text("Think something here is wrong or unclear? Save a note and check it with your lecturer or supervisor. It's listed under Progress, then My flags.")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("What looks wrong? (optional)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    store.addFlag("${lesson.title} – page ${pageIdx + 1}: ${page.title}", note)
                    showFlag = false
                }) { Text("Save flag") }
            },
            dismissButton = { TextButton(onClick = { showFlag = false }) { Text("Cancel") } }
        )
    }
}
