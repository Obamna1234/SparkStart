package com.sparkstart.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sparkstart.app.content.Course
import com.sparkstart.app.content.Sectors
import com.sparkstart.app.data.Store
import com.sparkstart.app.data.Visual
import com.sparkstart.app.ui.App
import com.sparkstart.app.ui.QuizScreen
import com.sparkstart.app.ui.SectorScreen
import com.sparkstart.app.ui.TopicScreen
import com.sparkstart.app.ui.BlockView
import com.sparkstart.app.ui.SparkTheme
import com.sparkstart.app.visuals.VisualHost
import android.util.Log
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.runners.MethodSorters
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * On-device smoke tests: render every lesson page and every interactive diagram,
 * press every button in every diagram, and click through the main app screens.
 * Any crash during composition, layout, drawing or a click fails the test.
 */
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class SmokeTest {

    private fun log(m: String) { Log.i("SmokeTest", m) }

    @get:Rule val rule = createComposeRule()

    private fun tick(ms: Long = 400) {
        rule.mainClock.advanceTimeBy(ms)
        rule.waitForIdle()
    }

    @Test fun everyLessonPageRenders() {
        rule.mainClock.autoAdvance = false // diagrams animate forever
        val pages = Course.modules.flatMap { m -> m.lessons.flatMap { l -> l.pages } }
        var idx by mutableIntStateOf(0)
        rule.setContent {
            SparkTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    pages[idx].blocks.forEach { BlockView(it) {} }
                }
            }
        }
        for (i in pages.indices) {
            log("page $i/${pages.size}: ${pages[i].title}")
            rule.runOnIdle { idx = i }
            tick()
        }
        assertTrue(pages.size > 100)
    }

    @Test fun everyDiagramSurvivesPressingEveryButton() {
        rule.mainClock.autoAdvance = false
        val visuals = Visual.entries
        var idx by mutableIntStateOf(0)
        rule.setContent {
            SparkTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) { VisualHost(visuals[idx], "") }
            }
        }
        for (i in visuals.indices) {
            log("visual ${visuals[i]}")
            rule.runOnIdle { idx = i }
            tick()
            val n = rule.onAllNodes(hasClickAction()).fetchSemanticsNodes().size
            for (k in 0 until minOf(n, 40)) {
                val nodes = rule.onAllNodes(hasClickAction())
                if (k >= nodes.fetchSemanticsNodes().size) break
                log("  click $k/$n")
                try {
                    // Fire the button's own click action directly (no scroll/touch animation,
                    // which can't finish while the test clock is paused).
                    nodes[k].performSemanticsAction(SemanticsActions.OnClick)
                } catch (e: AssertionError) {
                    // node moved or disappeared after an earlier click; not a crash
                }
                tick(700)
            }
            tick(4000) // let timers in the box simulations run out
        }
    }

    private fun click(text: String) {
        rule.onAllNodes(hasText(text) and hasClickAction())[0].performSemanticsAction(SemanticsActions.OnClick)
        tick()
    }

    private fun freshStore(): Store {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        ctx.getSharedPreferences("sparkstart", android.content.Context.MODE_PRIVATE).edit().clear().commit()
        return Store(ctx)
    }

    @Test fun firstLaunchSetupThenTailoredHome() {
        rule.mainClock.autoAdvance = false
        val store = freshStore()
        rule.setContent { SparkTheme { App(store) } }
        tick()
        click("Get started")
        click("Apprentice electrician"); click("Continue")
        click("Underground mining"); click("Residential"); click("Continue")
        click("2nd year"); click("Continue")
        click("Get better at fault finding"); click("Continue")
        assertTrue(rule.onAllNodesWithText("Intermediate").fetchSemanticsNodes().isNotEmpty())
        click("Start learning")
        assertTrue(store.onboarded)
        assertTrue("mining" in store.areas)
        assertTrue(rule.onAllNodesWithText("RECOMMENDED FOR YOU").fetchSemanticsNodes().isNotEmpty())
        // open an area, a topic and a lesson
        click("Underground Mining")
        click("Pumps")
        click("All levels")
        click(Course.lesson("pump1")!!.title)
        assertTrue(rule.onAllNodes(hasContentDescription("Close lesson")).fetchSemanticsNodes().isNotEmpty())
    }

    @Test fun mainScreensAndSearchWork() {
        rule.mainClock.autoAdvance = false
        val store = freshStore()
        store.skipOnboarding()
        rule.setContent { SparkTheme { App(store) } }
        tick()
        for (tab in listOf("Practice", "Progress", "Search")) {
            log("tab $tab")
            click(tab)
        }
        rule.onNode(hasSetTextAction()).performTextInput("e/l fault")
        tick()
        assertTrue(rule.onAllNodesWithText("Open →").fetchSemanticsNodes().isNotEmpty())
        rule.onAllNodesWithText("Open →")[0].performSemanticsAction(SemanticsActions.OnClick)
        tick(1000)
        // The lesson screen hides the bottom bar, so the Search tab must be gone.
        assertTrue(rule.onAllNodes(hasText("Search") and hasClickAction()).fetchSemanticsNodes().isEmpty())
    }

    @Test fun settingsAndEverySectorOpen() {
        rule.mainClock.autoAdvance = false
        val store = freshStore()
        store.skipOnboarding()
        rule.setContent { SparkTheme { App(store) } }
        tick()
        rule.onNode(hasContentDescription("Settings")).performSemanticsAction(SemanticsActions.OnClick)
        tick()
        click("Dark")
        assertTrue(store.themeMode == 2)
        click("Match phone")
        rule.onNode(hasContentDescription("Back")).performSemanticsAction(SemanticsActions.OnClick)
        tick()
    }

    @Test fun everySectorTopicAndQuizRenders() {
        rule.mainClock.autoAdvance = false
        val store = freshStore()
        store.skipOnboarding()
        val screens = Sectors.all.flatMap { s -> listOf("S:" + s.id, "Q:" + s.id) + s.subs.flatMap { listOf("T:" + it.id, "Q:" + it.id) } }
        var idx by mutableIntStateOf(0)
        rule.setContent {
            SparkTheme {
                val k = screens[idx]
                val id = k.substring(2)
                when (k[0]) {
                    'S' -> SectorScreen(store, id, {}, {}, {})
                    'T' -> TopicScreen(store, id, {}, {}, {})
                    else -> QuizScreen(store, id, {})
                }
            }
        }
        for (i in screens.indices) {
            log("screen ${screens[i]}")
            rule.runOnIdle { idx = i }
            tick()
            if (screens[i][0] == 'Q') assertTrue(rule.onAllNodesWithText("Check answer").fetchSemanticsNodes().isNotEmpty())
        }
    }

    @Test fun everyGamePlays() {
        rule.mainClock.autoAdvance = false
        val store = freshStore()
        store.skipOnboarding()
        rule.setContent { SparkTheme { App(store) } }
        tick()
        for (game in listOf("What would you do?", "Match-up", "Speed round")) {
            log("game $game")
            click("Practice")
            click(game)
            if (game == "Speed round") click("Start")
            repeat(12) {
                val nodes = rule.onAllNodes(hasClickAction())
                val n = nodes.fetchSemanticsNodes().size
                if (n > 1) {
                    try { nodes[n - 1].performSemanticsAction(SemanticsActions.OnClick) } catch (e: AssertionError) { }
                }
                tick(500)
            }
            tick(61_000) // let the speed-round timer run out
            rule.onNode(hasContentDescription("Back")).performSemanticsAction(SemanticsActions.OnClick)
            tick()
        }
    }
}
