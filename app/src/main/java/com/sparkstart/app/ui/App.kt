package com.sparkstart.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.sparkstart.app.data.Store

sealed interface Screen {
    data object Home : Screen
    data class SectorS(val id: String) : Screen
    data class TopicS(val id: String) : Screen
    data class LessonS(val id: String) : Screen
    data object AllLessons : Screen
    data object PracticeHub : Screen
    data class QuizS(val scope: String?) : Screen
    data object Cards : Screen
    data object Calc : Screen
    data class Game(val key: String) : Screen
    data object ProgressS : Screen
    data object Flags : Screen
    data object Settings : Screen
    data object EditProfile : Screen
    data object SearchS : Screen
}

private data class Tab(val screen: Screen, val icon: ImageVector, val label: String)

@Composable
fun App(store: Store) {
    if (!store.onboarded) {
        OnboardingScreen(store, editing = false, onDone = {})
        return
    }

    val stack = remember { mutableStateListOf<Screen>(Screen.Home) }
    val current = stack.last()

    fun go(s: Screen) {
        stack.add(s)
    }

    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }

    fun tab(s: Screen) {
        stack.clear()
        stack.add(s)
    }

    BackHandler(enabled = stack.size > 1) { back() }

    val tabs = listOf(
        Tab(Screen.Home, LineIcons.Learn, "Learn"),
        Tab(Screen.SearchS, LineIcons.Search, "Search"),
        Tab(Screen.PracticeHub, LineIcons.Practice, "Practice"),
        Tab(Screen.ProgressS, LineIcons.Progress, "Progress")
    )
    val showBar = current !is Screen.LessonS && current !is Screen.EditProfile && current !is Screen.Game

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { t ->
                        NavigationBarItem(
                            selected = stack.first() == t.screen,
                            onClick = { tab(t.screen) },
                            icon = { Icon(t.icon, contentDescription = null) },
                            label = { Text(t.label) }
                        )
                    }
                }
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (val s = current) {
                Screen.Home -> HomeScreen(
                    store,
                    onSector = { go(Screen.SectorS(it)) },
                    onLesson = { go(Screen.LessonS(it)) },
                    onProfile = { go(Screen.EditProfile) },
                    onSettings = { go(Screen.Settings) },
                    onAllLevels = { go(Screen.AllLessons) }
                )
                is Screen.SectorS -> SectorScreen(
                    store, s.id,
                    onBack = { back() },
                    onTopic = { go(Screen.TopicS(it)) },
                    onQuiz = { go(Screen.QuizS(it)) }
                )
                is Screen.TopicS -> TopicScreen(
                    store, s.id,
                    onBack = { back() },
                    onLesson = { go(Screen.LessonS(it)) },
                    onQuiz = { go(Screen.QuizS(it)) }
                )
                Screen.AllLessons -> AllLessonsScreen(store, onBack = { back() }, onLesson = { go(Screen.LessonS(it)) })
                is Screen.LessonS -> LessonScreen(
                    store, s.id,
                    onClose = { back() },
                    onOpenLesson = { next ->
                        back()
                        go(Screen.LessonS(next))
                    }
                )
                Screen.PracticeHub -> PracticeHubScreen(
                    store,
                    onQuiz = { go(Screen.QuizS(it)) },
                    onCards = { go(Screen.Cards) },
                    onCalc = { go(Screen.Calc) },
                    onGame = { go(Screen.Game(it)) }
                )
                is Screen.QuizS -> QuizScreen(store, s.scope, onBack = { back() })
                Screen.Cards -> FlashcardScreen(store, onBack = { back() })
                Screen.Calc -> CalcScreen(store, onBack = { back() })
                is Screen.Game -> when (s.key) {
                    "match" -> MatchGame(store, onBack = { back() })
                    "speed" -> SpeedGame(store, onBack = { back() })
                    else -> ScenarioGame(store, onBack = { back() })
                }
                Screen.ProgressS -> ProgressScreen(
                    store,
                    onLesson = { go(Screen.LessonS(it)) },
                    onFlags = { go(Screen.Flags) }
                )
                Screen.Flags -> FlagsScreen(store, onBack = { back() })
                Screen.Settings -> SettingsScreen(
                    store,
                    onBack = { back() },
                    onEditProfile = { go(Screen.EditProfile) },
                    onFlags = { go(Screen.Flags) }
                )
                Screen.EditProfile -> OnboardingScreen(store, editing = true, onDone = { back() })
                Screen.SearchS -> SearchScreen(store, onOpen = { id, pg ->
                    store.setPosition(id, pg)
                    go(Screen.LessonS(id))
                })
            }
        }
    }
}
