package com.sparkstart.app.content

import com.sparkstart.app.data.Lesson
import com.sparkstart.app.data.Level

/** The first-launch questions, and how the answers tailor the app. Stored on the phone only. */
object Profile {
    data class Option(val label: String, val sub: String = "", val key: String = "")

    val roles = listOf(
        Option("Apprentice electrician", "Doing your apprenticeship"),
        Option("Licensed electrician", "Already qualified"),
        Option("Pre-apprentice or student", "Studying before or alongside work"),
        Option("Other trade or just curious", "Want to understand electrics")
    )

    /** Where you work. key = sector id. */
    val areas = listOf(
        Option("Underground mining", "Pumps, fans, jumbos, starters", "mining"),
        Option("Residential", "Houses and units", "residential"),
        Option("Commercial", "Offices, shops, schools", "commercial"),
        Option("Industrial", "Factories, plants, motor control", "industrial"),
        Option("Construction & maintenance", "New builds, site power, upkeep", "construction"),
        Option("Solar & batteries", "PV, inverters, storage", "solar"),
        Option("Callouts & emergencies", "No power, storms, shocks", "emergency"),
        Option("Appliances & instruments", "Servicing, sensors, 4-20 mA", "appliances")
    )

    val experience = listOf(
        Option("Not started yet"),
        Option("1st year"),
        Option("2nd year"),
        Option("3rd year"),
        Option("4th year"),
        Option("Licensed, under 5 years"),
        Option("Licensed, 5 years or more")
    )

    val goals = listOf(
        Option("Learn the basics properly", key = "basics"),
        Option("Prepare for exams and assessments", key = "exams"),
        Option("Get better at fault finding", key = "faults"),
        Option("Learn a new area of work", key = "new_area"),
        Option("Keep up with standards", key = "standards")
    )

    /** Core sectors everyone sees under "Core skills". */
    val coreSectorIds = listOf("fundamentals", "safety", "testing", "rules")

    fun startLevel(experience: Int): Level = when {
        experience < 0 -> Level.BEGINNER
        experience <= 1 -> Level.BEGINNER
        experience <= 3 -> Level.INTERMEDIATE
        else -> Level.ADVANCED
    }

    fun levelWhy(level: Level): String = when (level) {
        Level.BEGINNER -> "We'll start with the basics and build up. Nothing is locked."
        Level.INTERMEDIATE -> "We'll skip the very basics and focus on the job: testing, protection and fault finding."
        Level.ADVANCED -> "We'll lead with advanced topics, standards and troubleshooting."
    }

    /** Short summary for the profile chip, e.g. "Apprentice · 2nd year · Underground mining". */
    fun summary(role: Int, experience: Int, areaIds: Set<String>): String {
        val r = roles.getOrNull(role)?.label?.substringBefore(" electrician")?.substringBefore(" or ") ?: "Set up your profile"
        val e = experience.takeIf { it in 1..4 }?.let { Profile.experience[it].label }
        val a = when (areaIds.size) {
            0 -> null
            1 -> areas.firstOrNull { it.key in areaIds }?.label
            else -> "${areaIds.size} areas"
        }
        return listOfNotNull(r, e, a).joinToString(" · ")
    }

    /**
     * Lessons to suggest next: from your areas and the core skills, not done yet,
     * your level first, then the level just below and above.
     */
    fun recommended(areaIds: Set<String>, experience: Int, goals: Set<String>, done: Set<String>, limit: Int = 6): List<Lesson> {
        val level = startLevel(experience)
        val sectors = Sectors.all.filter { it.id in areaIds || it.id in coreSectorIds || areaIds.isEmpty() }
        // area lessons first (in sector order), then core
        val ordered = (sectors.filter { it.id in areaIds } + sectors.filter { it.id !in areaIds })
            .flatMap { s -> s.subs.flatMap { it.lessonIds } }
            .distinct()
            .mapNotNull { Course.lesson(it) }
            .filter { it.id !in done }
        val faultFirst = "faults" in goals
        fun score(l: Lesson): Int {
            var s = kotlin.math.abs(l.level.ordinal - level.ordinal) * 10
            if (faultFirst && (l.id.startsWith("tr") || l.title.contains("fault", true) || l.title.contains("trip", true))) s -= 5
            return s
        }
        return ordered.withIndex().sortedWith(compareBy({ score(it.value) }, { it.index })).map { it.value }.take(limit)
    }
}
