package com.sparkstart.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sparkstart.app.content.Profile
import com.sparkstart.app.data.Store

/**
 * First-launch setup: four quick questions that tailor the home screen and starting level.
 * Also used from Settings to edit the profile. Everything stays on the phone.
 */
@Composable
fun OnboardingScreen(store: Store, editing: Boolean, onDone: () -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(if (editing) 1 else 0) }
    var role by rememberSaveable { mutableIntStateOf(store.role) }
    var areas by remember { mutableStateOf(store.areas) }
    var exp by rememberSaveable { mutableIntStateOf(store.experience) }
    var goals by remember { mutableStateOf(store.goals) }

    BackHandler(enabled = step > (if (editing) 1 else 0)) { step-- }

    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(cs.background)) {
        when (step) {
            0 -> Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp)) {
                Spacer(Modifier.height(32.dp))
                Box(
                    Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(cs.primary),
                    contentAlignment = Alignment.Center
                ) { Icon(LineIcons.Bolt, null, tint = cs.onPrimary, modifier = Modifier.size(34.dp)) }
                Spacer(Modifier.height(20.dp))
                Text("Let's set SparkStart up for you", fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Four quick questions about your work and experience. We'll start you at the right level and show the areas you actually work in first.",
                    style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cs.surface)
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(14.dp)).padding(14.dp)
                ) {
                    Icon(LineIcons.Shield, null, tint = cs.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Your profile stays on this phone. No account, nothing uploaded. You can change it any time in Settings.", style = MaterialTheme.typography.bodyMedium)
                }
            }
            in 1..4 -> {
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (step > 1 || !editing) {
                        IconButton(onClick = { step-- }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    } else {
                        IconButton(onClick = onDone) { Icon(LineIcons.Close, contentDescription = "Close") }
                    }
                    LinearProgressIndicator(
                        progress = { step / 4f },
                        modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                    Text("$step of 4", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(horizontal = 12.dp))
                }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                    when (step) {
                        1 -> Question("What do you do?", "Pick the closest one.") {
                            Profile.roles.forEachIndexed { i, o -> OptionRow(o.label, o.sub, role == i, multi = false) { role = i } }
                        }
                        2 -> Question("Where do you work?", "Choose all that apply. You can still open every area.") {
                            Profile.areas.forEach { o ->
                                OptionRow(o.label, o.sub, o.key in areas, multi = true) {
                                    areas = if (o.key in areas) areas - o.key else areas + o.key
                                }
                            }
                        }
                        3 -> Question("How long have you been doing it?", "This sets your starting level.") {
                            Profile.experience.forEachIndexed { i, o -> OptionRow(o.label, "", exp == i, multi = false) { exp = i } }
                        }
                        else -> Question("What do you want from SparkStart?", "Choose all that apply.") {
                            Profile.goals.forEach { o ->
                                OptionRow(o.label, "", o.key in goals, multi = true) {
                                    goals = if (o.key in goals) goals - o.key else goals + o.key
                                }
                            }
                        }
                    }
                }
            }
            else -> Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                IconButton(onClick = { step-- }, modifier = Modifier.padding(top = 4.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Text("Your plan", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cs.surface)
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(14.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryLine("You are", Profile.roles.getOrNull(role)?.label ?: "Not set")
                    SummaryLine("Experience", Profile.experience.getOrNull(exp)?.label ?: "Not set")
                    SummaryLine("Your areas", if (areas.isEmpty()) "All areas" else Profile.areas.filter { it.key in areas }.joinToString(", ") { it.label })
                }
                val lvl = Profile.startLevel(exp)
                Column(
                    Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(14.dp)).background(cs.primaryContainer).padding(16.dp)
                ) {
                    Text("STARTING LEVEL", style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, color = cs.primary, fontWeight = FontWeight.SemiBold)
                    Text(lvl.label, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = cs.onPrimaryContainer, modifier = Modifier.padding(top = 4.dp))
                    Text(Profile.levelWhy(lvl), style = MaterialTheme.typography.bodyMedium, color = cs.onPrimaryContainer, modifier = Modifier.padding(top = 4.dp))
                }
                Text(
                    "Easier and harder lessons are always one tap away. Use \"All levels\" in any topic, or change your profile in Settings.",
                    style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 14.dp)
                )
            }
        }
        // bottom buttons
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            val answered = when (step) {
                1 -> role >= 0
                2 -> areas.isNotEmpty()
                3 -> exp >= 0
                4 -> goals.isNotEmpty()
                else -> true
            }
            Button(
                onClick = {
                    if (step < 5) step++
                    else {
                        store.saveProfile(role, areas, exp, goals)
                        onDone()
                    }
                },
                enabled = answered,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    when (step) {
                        0 -> "Get started"
                        5 -> if (editing) "Save profile" else "Start learning"
                        else -> "Continue"
                    },
                    fontSize = 16.sp
                )
            }
            if (step == 0) {
                TextButton(onClick = { store.skipOnboarding(); onDone() }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    Text("Skip for now")
                }
            }
        }
    }
}

@Composable
private fun Question(title: String, hint: String, content: @Composable () -> Unit) {
    Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp, modifier = Modifier.padding(top = 8.dp))
    Text(hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
    content()
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(100.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun OptionRow(label: String, sub: String, selected: Boolean, multi: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(if (selected) cs.primaryContainer else cs.surface)
            .border(if (selected) 2.dp else 1.dp, if (selected) cs.primary else cs.outlineVariant, shape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (selected) cs.onPrimaryContainer else cs.onSurface)
            if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        val markShape = if (multi) RoundedCornerShape(5.dp) else CircleShape
        Box(
            Modifier.size(20.dp).clip(markShape)
                .background(if (selected) cs.primary else Color.Transparent)
                .border(2.dp, if (selected) cs.primary else cs.outline, markShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) Icon(LineIcons.Check, null, tint = cs.onPrimary, modifier = Modifier.size(14.dp))
        }
    }
}
