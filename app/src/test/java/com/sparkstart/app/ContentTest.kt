package com.sparkstart.app

import com.sparkstart.app.content.Course
import com.sparkstart.app.content.HitKind
import com.sparkstart.app.content.SearchIndex
import com.sparkstart.app.data.Order
import com.sparkstart.app.data.Quiz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentTest {

    private val lessons = Course.modules.flatMap { it.lessons }
    private val lessonQuizzes = lessons.flatMap { l -> l.pages.flatMap { p -> p.blocks.filterIsInstance<Quiz>() } }

    @Test fun moduleIdsUnique() {
        val ids = Course.modules.map { it.id }
        assertEquals("duplicate module ids", ids.size, ids.toSet().size)
    }

    @Test fun lessonIdsUnique() {
        val ids = lessons.map { it.id }
        val dups = ids.groupBy { it }.filter { it.value.size > 1 }.keys
        assertTrue("duplicate lesson ids: $dups", dups.isEmpty())
    }

    @Test fun everyModuleAndLessonHasContent() {
        Course.modules.forEach { m -> assertTrue("empty module ${m.id}", m.lessons.isNotEmpty()) }
        lessons.forEach { l ->
            assertTrue("no pages in ${l.id}", l.pages.isNotEmpty())
            l.pages.forEach { p -> assertTrue("empty page '${p.title}' in ${l.id}", p.blocks.isNotEmpty()) }
        }
    }

    @Test fun quizAnswersPointAtRealOptions() {
        val all = lessonQuizzes + Course.extraQuizzes.map { it.second }
        all.forEach { q ->
            assertTrue("quiz needs 2+ options: ${q.q}", q.options.size >= 2)
            assertTrue("answer index out of range: ${q.q}", q.answer in q.options.indices)
            assertTrue("quiz needs an explanation: ${q.q}", q.why.isNotBlank())
        }
    }

    @Test fun extraQuizzesBelongToRealModules() {
        Course.extraQuizzes.forEach { (mid, q) -> assertTrue("unknown module $mid for ${q.q}", Course.module(mid) != null) }
    }

    @Test fun orderExercisesHaveSteps() {
        lessons.flatMap { l -> l.pages.flatMap { it.blocks.filterIsInstance<Order>() } }
            .forEach { o -> assertTrue("order needs 2+ steps: ${o.prompt}", o.steps.size >= 2) }
    }

    @Test fun flashcardsValid() {
        val ids = Course.flashcards.map { it.id }
        assertEquals("duplicate flashcard ids", ids.size, ids.toSet().size)
        Course.flashcards.forEach { c ->
            assertTrue("unknown module ${c.moduleId} on card ${c.id}", Course.module(c.moduleId) != null)
            assertTrue("blank card ${c.id}", c.front.isNotBlank() && c.back.isNotBlank())
        }
    }

    @Test fun lessonLookupAndNext() {
        lessons.forEach { l -> assertEquals(l, Course.lesson(l.id)) }
    }

    @Test fun searchFindsCoreTopics() {
        listOf(
            "e/l fault", "earth leakage", "pump overload trip", "how to test a power board",
            "pilot trip", "insulation resistance", "RCD", "voltage drop", "jumbo won't start", "star delta"
        ).forEach { q -> assertTrue("no search results for '$q'", SearchIndex.search(q).isNotEmpty()) }
    }

    @Test fun searchFixQueriesSurfaceFaultFinding() {
        val top = SearchIndex.search("how to fix pump with earth leakage").take(5)
        assertTrue("expected a fault-finding page in the top 5", top.any { it.entry.kind == HitKind.FIX })
    }

    @Test fun searchFiltersAndNonsense() {
        assertTrue(SearchIndex.search("zzqxv qwkj").isEmpty())
        assertTrue(SearchIndex.search("   ").isEmpty())
        val quizOnly = SearchIndex.search("overload", setOf(HitKind.QUIZ))
        assertTrue(quizOnly.isNotEmpty() && quizOnly.all { it.entry.kind == HitKind.QUIZ })
    }
}
