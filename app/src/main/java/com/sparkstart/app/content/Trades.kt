package com.sparkstart.app.content

import com.sparkstart.app.data.*

// Broader trade areas: Wiring Rules explained, industrial, construction & maintenance,
// emergency callouts, solar & batteries, appliances & instrumentation, low-voltage systems.
// Written as plain-English explanations (not the wording of the standards). Clause numbers are
// given so you can look them up in your own copy.

internal val rulesExplainedModule = Module(
    id = "rules_x",
    title = "Wiring Rules Explained",
    emoji = "",
    blurb = "Key AS/NZS 3000 requirements in plain English, from beginner to advanced.",
    color = 0xFF2B5C84,
    group = Group.CORE,
    lessons = listOf(
        lesson(
            "wr1", "RCDs: where they're required", "", 8, Level.BEGINNER,
            page(
                "The short version",
                P("An RCD (safety switch) watches the current going out on the active and coming back on the neutral. If some of it leaks away, for example through a person, it switches off in a fraction of a second."),
                bullets(
                    "Homes: every final subcircuit gets a 30 mA RCD. That includes lights, power points, cooktops, hot water and air-conditioning.",
                    "Shops, offices and factories: lighting and socket-outlet final subcircuits up to 32 A need a 30 mA RCD."
                ),
                Vis(Visual.RCD, "How an RCD sees a leak")
            ),
            page(
                "In more detail",
                Std("AS/NZS 3000:2018, 2.6.3.2.2 (domestic & residential)", "All final subcircuits in domestic and residential installations must have 30 mA RCD protection, installed at the switchboard where the circuit starts."),
                Std("AS/NZS 3000:2018, 2.6.3.2.3 (non-domestic)", "Final subcircuits up to 32 A supplying socket-outlets and lighting need 30 mA RCDs. Fixed-wired equipment up to 32 A that could give a shock should also be protected where practical."),
                bullets(
                    "Alterations: if you alter a final subcircuit, that circuit needs RCD protection. You don't have to upgrade every other circuit.",
                    "Switchboard replaced: every final subcircuit leaving that board must then be RCD protected.",
                    "Battery backup circuits: circuits fed from a backup (alternative) supply still need RCD protection."
                ),
                Deep("RCDs come in types (AC, A, F, B) that detect different leakage waveforms. Inverter air-conditioners, VSDs and EV chargers can leak current that a basic Type AC RCD may not detect properly, so the manufacturer often specifies Type A, F or B. Always check the equipment instructions."),
                quiz("A homeowner wants a new cooktop circuit. Does it need an RCD?", 0,
                    "Yes. In homes every final subcircuit needs a 30 mA RCD, including fixed appliances like cooktops.",
                    "Yes, 30 mA", "No, only power points need RCDs", "Only if it's near water"),
                quiz("You replace a whole switchboard in an old house. What about RCDs?", 1,
                    "When the switchboard is replaced, all final subcircuits from that board must be RCD protected.",
                    "Only add RCDs to circuits you touched", "Every final subcircuit from that board needs RCD protection", "RCDs are optional in old houses")
            )
        ),
        lesson(
            "wr2", "Wet areas: bathroom zones", "", 8, Level.INTERMEDIATE,
            page(
                "Zones in plain English",
                P("Water and electricity don't mix, so the Wiring Rules divide bathrooms and laundries into zones. The closer you are to the water, the stricter the rules."),
                bullets(
                    "Zone 0: inside the bath or shower base, where water sits.",
                    "Zone 1: straight above the bath or shower.",
                    "Zone 2: a strip about 0.6 m wide outside zone 1 (e.g. from the shower screen opening).",
                    "Zone 3: a wider band (about 2.4 m) outside zone 2.",
                    "Outside the zones: normal rules apply (but homes need RCDs on every circuit anyway)."
                ),
                Vis(Visual.BATHROOM_ZONES, "Slide the fitting and see which zone it's in")
            ),
            page(
                "Using the zones on the job",
                Std("AS/NZS 3000:2018, Section 6 (e.g. Figures 6.1, 6.8, 6.13)", "Section 6 has the zone drawings for baths, showers and basins, and tables of what equipment may go in each zone and the IP rating it needs."),
                bullets(
                    "A switch near a shower: keep it 0.6 m from the shower screen opening (outside zone 2), or use one rated at least IPX4.",
                    "A power point near a basin: the figures show clearances (e.g. 0.15 m from the side and 0.4 m above the basin) that keep it out of the restricted area.",
                    "For a shower with no base or screen, the zones are measured from the fixed water outlet (e.g. a 1.2 m radius)."
                ),
                Ask("Exact heights and what is allowed in each zone depend on the type of bath, shower or basin. Always check the figure that matches your room in Section 6 before fixing anything."),
                quiz("A light switch is planned 0.3 m from a shower screen opening. What are your options?", 2,
                    "0.3 m is inside zone 2. Move it at least 0.6 m from the opening, or use a switch rated at least IPX4.",
                    "It's fine anywhere outside the shower", "Use any switch with an RCD", "Move it 0.6 m away or use an IPX4-rated switch")
            )
        ),
        lesson(
            "wr3", "Voltage drop: the 5% rule", "", 8, Level.ADVANCED,
            page(
                "Why voltage drop matters",
                P("Every cable has resistance, so some voltage is lost along it. Too much loss and motors run hot, lights dim and equipment misbehaves."),
                Std("AS/NZS 3000:2018, 3.6.2", "Voltage drop from the point of supply to any point in the installation must not be more than 5% of nominal voltage. There is an exception of up to 7% where the installation is supplied from its own substation."),
                bullets(
                    "230 V single-phase: 5% = 11.5 V",
                    "400 V three-phase: 5% = 20 V"
                ),
                Vis(Visual.VOLTAGE_DROP, "Change cable size, length and load")
            ),
            page(
                "Doing the maths",
                P("AS/NZS 3008.1.1 gives each cable a voltage drop figure in millivolts per amp per metre (mV/A·m)."),
                P("Vd = (mV/A·m × current × length) ÷ 1000"),
                P("Example: a cable rated 7.5 mV/A·m carrying 20 A over 50 m drops 7.5 × 20 × 50 ÷ 1000 = 7.5 V. That's under 11.5 V, so it's OK on its own. But the drop on the submains counts towards the same 5%."),
                quiz("2.9 mV/A·m cable, 32 A, 100 m, 400 V three-phase. Voltage drop?", 1,
                    "2.9 × 32 × 100 ÷ 1000 = 9.28 V, under the 20 V limit (5% of 400 V).",
                    "92.8 V", "9.28 V", "0.93 V")
            )
        )
    )
)

internal val industrialModule = Module(
    id = "industrial",
    title = "Industrial",
    emoji = "",
    blurb = "Motor control, PLCs, variable speed drives and hazardous areas.",
    color = 0xFF4F6475,
    group = Group.INDUSTRY,
    lessons = listOf(
        lesson(
            "ind1", "Start/stop control circuits", "", 10, Level.BEGINNER,
            page(
                "The latch (seal-in) circuit",
                P("Nearly every motor starter uses the same idea. Pressing START energises the contactor coil. An auxiliary contact on the contactor then holds the coil on after you let go. Pressing STOP breaks the circuit and everything drops out."),
                Vis(Visual.LADDER_LATCH, "Press Start, Stop and trip the overload"),
                bullets(
                    "STOP is a normally-closed (NC) button in series",
                    "START is normally-open (NO), with the holding contact wired in parallel with it",
                    "The overload's NC contact is in series, so a trip drops the coil"
                ),
                WhyNot("Why is STOP normally-closed and not normally-open? If a stop wire breaks or comes loose, an NC circuit opens and the motor stops: it fails safe. With an NO stop button, a broken wire would mean the stop button silently stops working.")
            ),
            page(
                "Interlocks",
                P("Forward/reverse starters must never close both contactors at once, or the supply is shorted phase to phase."),
                bullets(
                    "Electrical interlock: an NC contact from each contactor is wired in the other one's coil circuit",
                    "Mechanical interlock: a bar physically stops both contactors closing together",
                    "Good practice is to use both"
                ),
                quiz("A motor only runs while START is held down. What is the most likely fault?", 2,
                    "The holding (seal-in) contact isn't closing or isn't wired, so nothing keeps the coil on after you let go.",
                    "Overload tripped", "STOP button stuck open", "Holding contact faulty or not wired")
            )
        ),
        lesson(
            "ind2", "PLC basics", "", 10, Level.INTERMEDIATE,
            page(
                "What a PLC does",
                P("A PLC (programmable logic controller) is a rugged computer that reads inputs (buttons, sensors), runs a program, and switches outputs (contactors, valves, lamps)."),
                order("Put the PLC scan cycle in order",
                    "Read all the inputs",
                    "Run the program from top to bottom",
                    "Update all the outputs",
                    "Do housekeeping and comms, then start again"
                ),
                P("Programs are often written in ladder logic, which looks like the relay circuits it replaced.")
            ),
            page(
                "Safety and PLCs",
                Hazard("E-stops and safety guards must not rely only on a standard PLC program. They are hardwired or go through safety-rated equipment (safety relays or safety PLCs) designed to the machinery-safety standards (AS/NZS 4024 series)."),
                bullets(
                    "A wire break on a stop input should stop the machine: wire stops as NC contacts",
                    "Never force inputs/outputs or edit a running program without authorisation. Machines can move without warning.",
                    "Isolate and lock out the machine, not just the PLC output"
                ),
                quiz("Why isn't a PLC output turned OFF good enough isolation to work on a motor?", 0,
                    "A program change, a fault or a forced output could switch it back on. Isolate at the motor's isolator and lock it out.",
                    "Software or faults can turn it back on", "PLC outputs leak 240 V", "It is good enough")
            )
        ),
        lesson(
            "ind3", "Variable speed drives (VSDs)", "", 10, Level.INTERMEDIATE,
            page(
                "How a VSD works",
                P("A VSD changes motor speed by changing the frequency. Inside: a rectifier turns AC into DC, capacitors store it on the DC bus, and an inverter chops the DC back into variable-frequency AC."),
                Hazard("The DC bus capacitors stay charged after you isolate the drive. Wait the time on the drive's warning label, then prove the DC bus dead with an approved tester before touching anything."),
                bullets(
                    "Disconnect the drive before insulation-resistance testing the motor or cable. The test voltage can damage the drive's electronics.",
                    "Use the motor cable type the drive maker specifies (often screened), terminated as their manual shows"
                )
            ),
            page(
                "Common VSD trips",
                bullets(
                    "Overcurrent: acceleration ramp too short, motor or load jammed, short in the motor cable",
                    "DC bus overvoltage: stopping a heavy, high-inertia load too fast. The motor acts as a generator and pumps energy back. Lengthen the decel ramp or fit a braking resistor.",
                    "Earth fault: insulation breakdown in the motor or cable",
                    "Overtemperature: blocked fans or filters, hot enclosure"
                ),
                Deep("Drives produce high-frequency leakage and can produce smooth DC leakage on an earth fault. The RCD type (A, F or B) must suit the drive. The drive manual says which, and that choice is part of meeting AS/NZS 3000."),
                quiz("A conveyor drive trips on DC bus overvoltage only when stopping. Best first fix?", 1,
                    "Energy from the decelerating load is charging the DC bus. Lengthen the decel time, or add a braking resistor if fast stops are needed.",
                    "Fit a bigger fuse", "Lengthen the decel ramp / add a braking resistor", "Turn off the drive's protection")
            )
        ),
        lesson(
            "ind4", "Hazardous areas (Ex)", "", 10, Level.ADVANCED,
            page(
                "Zones",
                P("A hazardous area is somewhere flammable gas, vapour or combustible dust may be present in amounts that could explode."),
                bullets(
                    "Gas: Zone 0 (present continuously or for long periods), Zone 1 (likely in normal operation), Zone 2 (unlikely, and short-lived if it happens)",
                    "Dust: Zones 20, 21 and 22 follow the same pattern"
                ),
                Std("AS/NZS 60079 series", "Area classification: AS/NZS 60079.10.1 (gas) and 60079.10.2 (dust). Design, selection and installation: AS/NZS 60079.14. Inspection and maintenance: AS/NZS 60079.17.")
            ),
            page(
                "Ex equipment and you",
                bullets(
                    "Ex d: flameproof. The enclosure contains an explosion and cools escaping gases through tight flamepaths.",
                    "Ex e: increased safety. Designed so it doesn't make sparks or hot spots.",
                    "Ex i: intrinsically safe. The energy is too low to ignite anything.",
                    "Ex p, m, o, q: pressurised, encapsulated, oil-immersed and powder-filled"
                ),
                Hazard("Never drill, modify, swap glands or paint over flamepaths on Ex equipment, and never fit non-certified parts. Any change can void the certification and create an ignition source."),
                P("Work on hazardous-area equipment needs extra competency (training to AS/NZS 4761 units). Flameproof (Ex d) equipment is not suitable for Zone 0."),
                quiz("Which protection type works by limiting energy so it can't ignite gas?", 2,
                    "Intrinsic safety (Ex i) limits voltage and current to levels too low to cause ignition.",
                    "Ex d", "Ex e", "Ex i")
            )
        )
    )
)

internal val constructionModule = Module(
    id = "construction",
    title = "Construction & Maintenance",
    emoji = "",
    blurb = "Site power, rough-in to fit-off, paperwork, and keeping installations healthy.",
    color = 0xFF6D6A5F,
    group = Group.INDUSTRY,
    lessons = listOf(
        lesson(
            "con1", "Power on a building site", "", 8, Level.BEGINNER,
            page(
                "Temporary supply",
                P("Building and demolition sites run on temporary switchboards and leads that get rained on, run over and dragged around, so they have their own standard."),
                Std("AS/NZS 3012:2019", "Electrical installations on construction and demolition sites: site switchboards, RCD protection, leads and inspection and testing of the gear used on site."),
                bullets(
                    "Every outlet used for tools and leads is RCD protected",
                    "Leads kept off the ground and away from water and traffic where possible",
                    "Tools and leads inspected and tested and tagged at the intervals the standard and site set"
                ),
                Ask("Test-and-tag intervals on construction sites are shorter than in offices. Check the current interval for your site against AS/NZS 3012 and AS/NZS 3760.")
            )
        ),
        lesson(
            "con2", "Rough-in, fit-off and the paperwork", "", 10, Level.INTERMEDIATE,
            page(
                "The stages of a job",
                order("Order a typical new-build job",
                    "Plan the layout and check maximum demand",
                    "Rough-in: run cables, fit boxes and conduits before walls are lined",
                    "Fit-off: terminate switches, outlets, lights and the switchboard",
                    "Test in the Section 8 order before energising",
                    "Lodge the notice of completion and give the safety certificate"
                )
            ),
            page(
                "WA paperwork",
                bullets(
                    "Preliminary Notice: lodged with the network operator before starting notifiable work",
                    "Notice of Completion: lodged within 3 days of finishing the work",
                    "Electrical Safety Certificate: given to the customer",
                    "In WA these are lodged through Building and Energy's eNotice system"
                ),
                Std("WA Electrical Requirements (WAER)", "The WAER sets minimum requirements for all electrical installations in WA, and compliance is mandatory under the Electricity (Licensing) Regulations 1991."),
                quiz("How long does a WA electrical contractor have to submit a Notice of Completion?", 0,
                    "3 days after the work is finished.", "3 days", "28 days", "There's no deadline")
            )
        ),
        lesson(
            "con3", "Planned maintenance", "", 8, Level.INTERMEDIATE,
            page(
                "Fix it before it breaks",
                P("Breakdown maintenance waits for failure. Planned maintenance finds problems early, on a schedule."),
                bullets(
                    "Thermal imaging under load finds loose or overloaded connections (hot spots)",
                    "Re-check terminal tightness to the maker's torque, isolated",
                    "Test RCDs: push-button tests plus periodic trip-time tests",
                    "Look for damage, dust, moisture, missing covers and labels",
                    "Record everything: what was tested, readings, and what was fixed"
                ),
                Tip("A connection that's warmer than the ones beside it carrying the same load is a warning sign, even if nothing has failed yet."),
                Ask("Maintenance intervals and records are set by the site's maintenance plan and the standards that apply to the equipment. Follow the site schedule.")
            )
        )
    )
)

internal val emergencyModule = Module(
    id = "emergency",
    title = "Emergency Callouts",
    emoji = "",
    blurb = "No power, storm and flood damage, shocks and exposed wiring: make it safe first.",
    color = 0xFFB3261E,
    group = Group.INDUSTRY,
    lessons = listOf(
        lesson(
            "emg1", "No power: where to start", "", 8, Level.BEGINNER,
            page(
                "Is it them or the network?",
                order("Order your first checks at a 'no power' callout",
                    "Ask what happened and what's off (everything, or some circuits?)",
                    "Check whether neighbours or the street have power",
                    "At the switchboard: main switch on? Any RCDs or breakers tripped?",
                    "If the whole street is out, report it to the network operator"
                ),
                P("In most of WA's south-west that's Western Power (13 13 51). Regional areas are often Horizon Power (13 23 51)."),
                Ask("The meter and service fuse belong to the network operator. Check who may touch them in your area before you do anything with them.")
            ),
            page(
                "An RCD that won't reset",
                faults(
                    "Switch off all the circuit breakers under that RCD",
                    "Reset the RCD",
                    "Turn the circuits back on one at a time",
                    "When the RCD trips again, that's the faulty circuit",
                    "Unplug everything on that circuit, then retry. If it holds, plug things back in one by one to find the faulty appliance.",
                    "If it still trips with nothing plugged in, isolate and IR-test the circuit wiring"
                ),
                quiz("The RCD trips again only when the outdoor power circuit is switched on. Most likely?", 1,
                    "That circuit (or something on it) has an earth leakage fault. Outdoor circuits often get water in outlets or junction boxes.",
                    "Faulty RCD", "A leakage fault on the outdoor circuit", "Overloaded main switch")
            )
        ),
        lesson(
            "emg2", "Storms, floods and fallen lines", "", 8, Level.BEGINNER,
            page(
                "Fallen power lines",
                Hazard("Always assume a fallen line is live. Stay at least 8 metres away, keep others back, and don't touch anything it's touching (fences, cars, water)."),
                bullets(
                    "Call 000 if anyone is in danger",
                    "Report it to the network operator (Western Power 13 13 51)",
                    "If a vehicle is touching a line, stay inside unless there's fire. If you must get out, jump clear without touching the vehicle and the ground at the same time, then shuffle away with your feet together."
                ),
                WhyNot("Why shuffle? Current spreads out through the ground from where the line touches, so the voltage changes with distance. A long stride can put your two feet at different voltages (step potential).")
            ),
            page(
                "Flood-affected installations",
                P("Mud and dirty water conduct electricity and corrode terminals, and switchboards, outlets and appliances may have been under water."),
                bullets(
                    "Flood-affected homes must be made electrically safe before power is restored",
                    "Inspect and test the whole installation: clean out mud, check for corrosion, insulation-resistance and earth-continuity tests",
                    "Equipment that was submerged is often replaced rather than dried out"
                ),
                Ask("Check what your network operator and Building and Energy require before reconnection after a flood, and follow their checklist.")
            )
        ),
        lesson(
            "emg3", "Shocks, tingles and exposed wiring", "", 8, Level.INTERMEDIATE,
            page(
                "Make it safe",
                order("Order your actions at exposed live wiring",
                    "Keep people back",
                    "Isolate the supply if it's safe to do so",
                    "Prove it dead",
                    "Barricade or cover the hazard and tag it",
                    "Repair it, or report it so it gets repaired"
                ),
                P("A tingle from a tap, shower or metal fence can mean a broken neutral on the network. That is dangerous: report it straight away.")
            ),
            page(
                "Reporting in WA",
                bullets(
                    "Every electric shock must be reported immediately to the network operator, or to Building and Energy if you can't work out who the network operator is",
                    "If it happened at work, your employer must also report it",
                    "Anyone who gets a shock should get medical attention, even if it seemed minor",
                    "Electrical workers must report defects that pose a risk of shock or fire (Electricity (Licensing) Regulations 1991, reg 62)"
                ),
                Hazard("There is no such thing as a 'minor' shock. Contractors have been fined for reporting an apprentice's shock late."),
                quiz("A customer says the kitchen tap 'tingles'. What do you do?", 2,
                    "Treat it as a possible broken neutral or earth fault: keep people off it and report it immediately to the network operator.",
                    "Tell them it's static", "Change the tap washer", "Keep people off it and report it to the network operator now")
            )
        )
    )
)

internal val solarModule = Module(
    id = "solar",
    title = "Solar & Batteries",
    emoji = "",
    blurb = "Rooftop PV, inverters, battery storage and the standards behind them.",
    color = 0xFFB07D1A,
    group = Group.INDUSTRY,
    lessons = listOf(
        lesson(
            "sol1", "How rooftop solar works", "", 8, Level.BEGINNER,
            page(
                "Panels, strings and inverter",
                P("Solar panels make DC whenever light hits them. Panels are joined in series into strings, which adds up their voltages. The inverter turns the DC into AC that matches the grid."),
                Vis(Visual.PV_STRING, "Panels in series add up, and cold makes it higher"),
                Hazard("Panels can't be switched off while there's daylight. The DC cabling from the array stays live even with the inverter isolated, and DC arcs don't go out on their own like AC arcs often do.")
            ),
            page(
                "Anti-islanding",
                P("When the grid goes off, a grid-connected inverter must stop exporting. That way line workers repairing the network aren't hit by power fed back from rooftops."),
                quiz("Why must a string's voltage be worked out at the coldest temperature?", 0,
                    "Panel open-circuit voltage rises as temperature falls, so the highest voltage happens on cold, sunny mornings.",
                    "Voltage rises when panels are cold", "Inverters work better in winter", "Cables shrink in the cold")
            )
        ),
        lesson(
            "sol2", "Solar standards and rules", "", 10, Level.ADVANCED,
            page(
                "Which standard covers what",
                bullets(
                    "AS/NZS 5033:2021: PV arrays, up to the inverter's input terminals (DC wiring, isolation, earthing, protection)",
                    "AS/NZS 4777.1:2024: connecting inverters to the installation and grid. Mandatory for new low-voltage connections from 23 February 2025.",
                    "AS/NZS 4777.2: the inverters themselves",
                    "AS/NZS 5139: battery systems"
                ),
                Std("AS/NZS 4777.1:2024", "Limits the number of inverter main switches to two on any switchboard that also supplies loads, to make the board easier and safer to work on.")
            ),
            page(
                "Voltage limits and accreditation",
                P("AS/NZS 5033:2021 allows up to 1000 V DC on homes and 1500 V on other sites. But regulators held houses to 600 V DC, because AS/NZS 4777.1:2016 still had a 600 V limit."),
                Ask("Check the domestic DC voltage limit that applies now under AS/NZS 4777.1:2024 and your network operator's rules before designing a string."),
                bullets(
                    "PV array frames are bonded back to the earthing terminal of the switchboard the inverter connects to",
                    "Network operator approval is needed before connecting a grid-connected inverter system",
                    "Solar Accreditation Australia (SAA) has accredited installers and designers since 29 February 2024, taking over from the Clean Energy Council (needed for STCs/rebates)"
                ),
                quiz("Which body accredits solar installers for STCs since February 2024?", 1,
                    "Solar Accreditation Australia (SAA) took over from the Clean Energy Council.",
                    "Clean Energy Council", "Solar Accreditation Australia", "Building and Energy")
            )
        ),
        lesson(
            "sol3", "Home batteries", "", 8, Level.ADVANCED,
            page(
                "Why batteries need extra care",
                bullets(
                    "Stored energy: you can't fully 'switch off' the cells inside. Terminals can deliver huge fault currents.",
                    "Fire risk: some chemistries can go into thermal runaway, which is hard to put out",
                    "Location, clearances, signage and isolation are set out in AS/NZS 5139"
                ),
                P("Backup (alternative supply) circuits run from the battery during an outage. They still need RCD protection, just like circuits fed from the grid."),
                Ask("Battery location rules (rooms, walls, distances from exits and windows) are detailed. Read the current AS/NZS 5139 requirements and the battery maker's instructions for each install.")
            )
        )
    )
)

internal val appliancesModule = Module(
    id = "appliances",
    title = "Appliances & Instrumentation",
    emoji = "",
    blurb = "Servicing appliances safely, and the 4–20 mA signals that run process plants.",
    color = 0xFF2F7D6D,
    group = Group.INDUSTRY,
    lessons = listOf(
        lesson(
            "app1", "Servicing appliances safely", "", 8, Level.BEGINNER,
            page(
                "Class I and Class II",
                bullets(
                    "Class I: metal case connected to earth. A fault trips the protection through the earth path.",
                    "Class II (double insulated, square-in-square symbol): two layers of insulation, so no earth wire is needed"
                ),
                order("Order the checks after repairing a Class I appliance",
                    "Visual check: lead, plug, cord grip, case",
                    "Earth continuity from the plug pin to the metal case",
                    "Insulation resistance",
                    "Polarity / correct connection",
                    "Run test and leakage check"
                ),
                Hazard("Gas appliances (cooktops, heaters) need a gas licence for the gas side. An electrical licence only covers the electrical parts.")
            )
        ),
        lesson(
            "app2", "4–20 mA loops and sensors", "", 10, Level.INTERMEDIATE,
            page(
                "Why 4 mA and not 0?",
                P("Most process instruments (level, pressure, flow) send their reading as a current between 4 and 20 mA. 4 mA = 0% and 20 mA = 100%."),
                Vis(Visual.LOOP_420, "Change the level and break the wire"),
                bullets(
                    "'Live zero': 0 mA can't be a real reading, so it shows a broken wire or a dead instrument",
                    "Current is the same all the way around a loop, so long cables don't change the reading the way voltage would",
                    "Many transmitters are 2-wire, powered by the loop itself (often 24 V DC)"
                ),
                P("mA = 4 + 16 × (percent ÷ 100). At 50%: 4 + 8 = 12 mA."),
                Tip("The current transducer feeding a pump snore controller (in the boxes lessons) is exactly this: a 4–20 mA signal.")
            ),
            page(
                "Calibration and fault finding",
                bullets(
                    "Zero and span: set 4 mA at 0% and 20 mA at 100%",
                    "Record 'as found' and 'as left' readings when you calibrate",
                    "Measure loop current with a meter in series, or with a mA clamp so you don't break the loop",
                    "A 250 Ω resistor turns 4–20 mA into 1–5 V for inputs that read volts"
                ),
                quiz("A tank level transmitter reads 0 mA. What does that usually mean?", 2,
                    "Below 4 mA means a fault, not an empty tank. Look for an open circuit, no loop supply or a dead transmitter.",
                    "The tank is empty", "The tank is overflowing", "Broken loop, no supply or a failed transmitter"),
                quiz("What current means 75% on a 4–20 mA loop?", 1,
                    "4 + 16 × 0.75 = 16 mA.", "15 mA", "16 mA", "12 mA")
            )
        )
    )
)

internal val lowVoltageModule = Module(
    id = "lowvolt",
    title = "Data, Security & Alarms",
    emoji = "",
    blurb = "Who may install data, alarm and CCTV cabling, and why it's kept apart from power.",
    color = 0xFF5B6B7A,
    group = Group.INDUSTRY,
    lessons = listOf(
        lesson(
            "lv1", "Data, alarm and CCTV cabling", "", 8, Level.INTERMEDIATE,
            page(
                "Separate licences",
                P("Your electrical licence covers mains wiring. Communications and security work needs its own registration and licence."),
                bullets(
                    "Data, phone, alarm and security cabling that connects to the telecommunications network must be done by a cabler registered under ACMA's rules (restricted or open registration)",
                    "That cabling must follow AS/CA S009:2020 (the communications 'wiring rules'), which keeps it separated from electrical cabling",
                    "In WA, installing or repairing security alarms or CCTV for security purposes needs a Security Installer's Licence from WA Police"
                ),
                WhyNot("Why keep data and power apart? A fault or damaged insulation could put mains voltage onto data cables that people and equipment treat as safe. Separation and segregation stop that."),
                quiz("You're asked to install a home alarm with CCTV in WA. Besides cabling registration, what do you need?", 0,
                    "A WA Police Security Installer's Licence (the class covering alarms and CCTV).",
                    "A WA Police Security Installer's Licence", "Nothing, an electrical licence covers it", "A gas licence")
            )
        )
    )
)
