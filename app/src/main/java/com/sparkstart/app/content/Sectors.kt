package com.sparkstart.app.content

import com.sparkstart.app.data.Lesson

enum class SectorIcon { FUNDAMENTALS, SAFETY, TESTING, RULES, RESIDENTIAL, COMMERCIAL, INDUSTRIAL, CONSTRUCTION, EMERGENCY, SOLAR, APPLIANCES, MINING }

/** A topic inside a sector. Lessons can appear in more than one topic. */
data class SubCat(val id: String, val title: String, val blurb: String, val lessonIds: List<String>)

data class Sector(val id: String, val title: String, val blurb: String, val icon: SectorIcon, val subs: List<SubCat>)

object Sectors {
    private fun modLessons(id: String): List<String> = Course.module(id)?.lessons?.map { it.id } ?: emptyList()

    val all: List<Sector> by lazy {
        listOf(
            Sector(
                "fundamentals", "Fundamentals", "How electricity, circuits and machines work", SectorIcon.FUNDAMENTALS,
                listOf(
                    SubCat("f_basics", "Electricity basics", "Volts, amps, ohms, power, AC and DC", modLessons("basics")),
                    SubCat("f_supply", "Supply & earthing", "From the power station to the MEN system", listOf("e1", "e2", "e3")),
                    SubCat("f_wiring", "Cables & circuits", "Colours, switching, cable types, circuits", listOf("w1", "w2", "w3", "w4")),
                    SubCat("f_machines", "Motors & transformers", "Magnetism, three-phase, motors, starting", listOf("m1", "m2", "m3", "m4", "m5", "m6", "m7"))
                )
            ),
            Sector(
                "safety", "Safety", "Shock, isolation, PPE and protection", SectorIcon.SAFETY,
                listOf(
                    SubCat("s_alive", "Staying alive", "How electricity hurts, isolation, arc flash, first aid", listOf("s1", "s2", "s3", "s4")),
                    SubCat("s_protect", "Protection devices", "Fuses, circuit breakers and RCDs", listOf("p1", "p2", "wr1"))
                )
            ),
            Sector(
                "testing", "Testing & Tools", "Meters, testers and the test sequence", SectorIcon.TESTING,
                listOf(
                    SubCat("t_meters", "Meters & testers", "Voltage testers, multimeters, clamp meters", listOf("t1", "t2")),
                    SubCat("t_install", "Testing an installation", "Insulation, continuity, polarity, loop impedance, RCDs", listOf("t3", "t4", "t5", "t6"))
                )
            ),
            Sector(
                "rules", "Wiring Rules", "AS/NZS 3000 explained in plain English", SectorIcon.RULES,
                listOf(
                    SubCat("r_how", "How the rules work", "Layout of AS/NZS 3000 and WA licensing", listOf("r1", "r2")),
                    SubCat("r_rcd", "RCD requirements", "Where safety switches are required", listOf("wr1")),
                    SubCat("r_wet", "Wet areas", "Bathroom and shower zones", listOf("wr2")),
                    SubCat("r_vd", "Voltage drop", "The 5% rule and the maths", listOf("wr3")),
                    SubCat("r_test", "Section 8 testing", "Mandatory tests before energising", listOf("t6", "t3", "t4", "t5"))
                )
            ),
            Sector(
                "residential", "Residential", "Houses and units", SectorIcon.RESIDENTIAL,
                listOf(
                    SubCat("res_boards", "Switchboards & circuits", "The house switchboard, lights and power", listOf("d1", "d2")),
                    SubCat("res_wet", "Wet areas & outdoors", "Bathrooms, outdoors and pools", listOf("d3", "wr2")),
                    SubCat("res_appl", "Appliances", "Ovens, hot water, air-conditioning", listOf("d4")),
                    SubCat("res_faults", "Fault finding", "Common house faults", listOf("d6", "emg1"))
                )
            ),
            Sector(
                "commercial", "Commercial", "Offices, shops, schools and hospitals", SectorIcon.COMMERCIAL,
                listOf(
                    SubCat("com_dist", "Distribution & DBs", "Commercial supply and distribution boards", listOf("c1", "c2")),
                    SubCat("com_light", "Lighting & emergency lights", "Lighting control and exit/emergency lighting", listOf("c3")),
                    SubCat("com_serv", "Mechanical & safety services", "Fire, mechanical and essential services", listOf("c5")),
                    SubCat("com_lv", "Data, security & alarms", "Cabling registration and security licences", listOf("lv1")),
                    SubCat("com_faults", "Fault finding", "Finding faults in commercial buildings", listOf("c6"))
                )
            ),
            Sector(
                "industrial", "Industrial", "Motor control, PLCs, drives, hazardous areas", SectorIcon.INDUSTRIAL,
                listOf(
                    SubCat("ind_control", "Motor control", "Start/stop circuits, interlocks, starters", listOf("ind1", "m7")),
                    SubCat("ind_plc", "PLCs & automation", "Inputs, outputs, scan cycle, safety", listOf("ind2")),
                    SubCat("ind_vsd", "Variable speed drives", "How drives work and why they trip", listOf("ind3")),
                    SubCat("ind_ex", "Hazardous areas", "Zones and Ex equipment", listOf("ind4"))
                )
            ),
            Sector(
                "construction", "Construction & Maintenance", "New builds, site power and upkeep", SectorIcon.CONSTRUCTION,
                listOf(
                    SubCat("con_site", "Site power", "Temporary supplies and test & tag", listOf("con1", "c4")),
                    SubCat("con_job", "Rough-in to fit-off", "Stages of a job and WA paperwork", listOf("con2", "t6")),
                    SubCat("con_maint", "Maintenance", "Planned maintenance and inspections", listOf("con3"))
                )
            ),
            Sector(
                "emergency", "Emergency Callouts", "No power, storms, floods, shocks", SectorIcon.EMERGENCY,
                listOf(
                    SubCat("emg_nopower", "No power", "Where to start and RCDs that won't reset", listOf("emg1")),
                    SubCat("emg_storm", "Storms & floods", "Fallen lines and flood-affected installations", listOf("emg2")),
                    SubCat("emg_shock", "Shocks & exposed wiring", "Making safe and reporting", listOf("emg3", "s4"))
                )
            ),
            Sector(
                "solar", "Solar & Batteries", "PV, inverters and storage", SectorIcon.SOLAR,
                listOf(
                    SubCat("sol_pv", "How solar works", "Panels, strings and inverters", listOf("sol1", "d5")),
                    SubCat("sol_std", "Standards & rules", "AS/NZS 5033, 4777 and accreditation", listOf("sol2")),
                    SubCat("sol_bat", "Batteries", "Home battery systems", listOf("sol3"))
                )
            ),
            Sector(
                "appliances", "Appliances & Instrumentation", "Servicing, sensors and signals", SectorIcon.APPLIANCES,
                listOf(
                    SubCat("app_appl", "Appliances", "Servicing and testing appliances", listOf("app1", "ws1")),
                    SubCat("app_instr", "Instrumentation", "4–20 mA loops, sensors, calibration", listOf("app2"))
                )
            ),
            Sector(
                "mining", "Underground Mining", "Mine power, boxes, pumps, fans and rigs", SectorIcon.MINING,
                listOf(
                    SubCat("ug_start_c", "Start here", "Your role, words you'll hear, how mine power works", listOf("ug1", "ug2", "ug3", "u1", "u2")),
                    SubCat("ug_iso_c", "Isolation & PPE", "Locks, tags, LV/HV isolation, gloves", listOf("iso1", "iso2", "iso3", "iso4", "iso5", "ppe1", "ppe2", "ppe3")),
                    SubCat("ug_power_c", "Mine power & protection", "IT earthing, outlets, pilots, relays", listOf("pow1", "pow2", "pow3", "prot1", "prot2", "prot3", "rel1", "rel2", "rel3")),
                    SubCat("ug_test_c", "Testing", "Outlet tests, diode tests, new installations", listOf("tst1", "tst2", "tst3")),
                    SubCat("ug_boxes_c", "Starters & boxes", "Jumbo/pump, mono/Flygt and fan starters", listOf("box1", "box2", "box3", "box4", "box5", "u4", "u5")),
                    SubCat("ug_pumps_c", "Pumps", "Submersible and mono pumps, snore controllers, pump trips", listOf("pump1", "pump2", "rig4", "box3", "rel4", "tr2", "tr3")),
                    SubCat("ug_fans_c", "Fans & ventilation", "Testing fans, rotation, timers, fan starters", listOf("fan1", "fan2", "fan3", "box4")),
                    SubCat("ug_rigs_c", "Jumbos & drill rigs", "Rig power, safety circuits, slip rings, trips", listOf("rig1", "rig2", "rig3", "rig5", "u6", "u3", "tr4")),
                    SubCat("ug_bev_c", "Battery electric machines", "BEVs, chargers and isolation", listOf("bev1", "bev2", "iso5")),
                    SubCat("ug_cables_c", "Cables & HV", "Hanging, cutting, plugs, splices, 11 kV XLPE", listOf("cab1", "cab2", "cab3", "cab4", "cab5", "cab6", "hv1", "hv2", "u7", "u8")),
                    SubCat("ug_ws_c", "Workshop & portable gear", "Test & tag, tools, welders, ladders, radio", listOf("ws1", "ws2", "ws3", "ws4", "ws5", "rel5", "rel6")),
                    SubCat("ug_trouble_c", "Troubleshooting", "First rules for trips and starters that won't start", listOf("tr1", "tr2", "tr3", "tr4", "tr5", "u9")),
                    SubCat("ug_inc_c", "Incidents & records", "Shocks, live work rules, records", listOf("inc1", "inc2", "inc3"))
                )
            )
        )
    }

    fun sector(id: String): Sector? = all.firstOrNull { it.id == id }

    fun sub(id: String): Pair<Sector, SubCat>? {
        for (s in all) for (c in s.subs) if (c.id == id) return s to c
        return null
    }

    fun lessons(sub: SubCat): List<Lesson> = sub.lessonIds.mapNotNull { Course.lesson(it) }

    fun sectorLessonIds(s: Sector): Set<String> = s.subs.flatMap { it.lessonIds }.toSet()
}
