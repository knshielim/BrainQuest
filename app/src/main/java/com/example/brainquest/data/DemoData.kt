package com.example.brainquest.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase

// Test accounts, classes and teacher lessons (added when the database is first made)
object DemoData {

    const val STUDENT_PASSWORD = "student123"
    const val TEACHER_PASSWORD = "teacher123"
    private const val SCHOOL = "BrainQuest Academy"

    // Paper references
    private const val BIO = "0610/22 May/June 2022"
    private const val CHEM = "0620/22 May/June 2022"
    private const val PHY = "0625/22 May/June 2022"
    private const val MATHS = "0580/22 May/June 2022"
    private const val ECON = "0455/12 May/June 2022"
    private const val ACC = "0452/12 May/June 2022"
    private const val BUS = "0450/12 May/June 2022"
    private const val CS = "0478/12 May/June 2022"
    private const val ICT = "0417/12 May/June 2022"
    private const val ENG = "0500/12 May/June 2022"
    private const val HIST = "0470/12 May/June 2022"
    private const val GEO = "0460/22 May/June 2022"

    // Teacher: subject and the homerooms they teach (one class per homeroom)
    private class Teacher(val name: String, val subject: String, val homerooms: List<String>) {
        val classNames: List<String> get() = homerooms.map { "$subject $it" }
    }

    private val year10 = listOf("10A", "10B")
    private val year11 = listOf("11A", "11B")
    private val allHomerooms = year10 + year11

    // Every homeroom has one teacher for each subject
    private val teachers = listOf(
        Teacher("Sarah Tan", "Biology", allHomerooms),
        Teacher("Kevin Pratama", "Chemistry", year10),
        Teacher("Rachel Wong", "Chemistry", year11),
        Teacher("Grace Santoso", "Physics", allHomerooms),
        Teacher("David Lim", "Maths & Accounting", year10),
        Teacher("Michael Hartono", "Maths & Accounting", year11),
        Teacher("Olivia Kusuma", "Economics", year10),
        Teacher("Jonathan Halim", "Economics", year11),
        Teacher("Andrew Setiawan", "Business Studies", allHomerooms),
        Teacher("Natalie Gunadi", "Computer Science & ICT", allHomerooms),
        Teacher("Emily Hartanto", "English", allHomerooms),
        Teacher("Robert Sinaga", "History & Geography", allHomerooms)
    )

    // Student name and homeroom
    private val students = listOf(
        "Keisha Nalani Shielim" to "10A",
        "Gregorius Felix Caton Erawan" to "10A",
        "Beatrice Aurelia Marvelyn" to "10A",
        "Adrian Chua" to "10A",
        "William Laurenz" to "10A",
        "Patrick Oswald Gunawan" to "10A",
        "Florence Huang" to "10B",
        "Ivana Nugroho" to "10B",
        "Giselle Wijaya" to "10B",
        "Matthew Alexander Paudianto" to "10B",
        "Abel Nathanael Hutapea" to "10B",
        "Ivan Nathanael" to "10B",
        "Annabelle Kezia Christophorus" to "11A",
        "Giselle Alia Sentosa" to "11A",
        "Laura Arista Mariana" to "11A",
        "Victoria Mahasin" to "11A",
        "Chiara Bernice Khovin" to "11A",
        "Maggie Boe" to "11A",
        "Carlos Daniello" to "11B",
        "Denzel Tjong" to "11B",
        "Nicholas Anderson Lie" to "11B",
        "Filbert Brandon" to "11B",
        "Scotty Rafael" to "11B"
    )

    // Teacher lesson (onlyClass = null: all of the teacher's classes)
    private class TeacherLesson(
        val id: String,
        val teacher: String,
        val subjectId: String,
        val title: String,
        val summary: String,
        val cards: List<Flashcard>,
        val keyPoints: List<String>,
        val image: String,
        val questions: List<Question>,
        val onlyClass: String? = null
    )

    private val lessons = listOf(
        // Biology (Sarah Tan)
        TeacherLesson(
            id = "teacher_bio_breathing", teacher = "Sarah Tan", subjectId = "biology",
            title = "Breathing, Blood & Immunity",
            summary = "Gas exchange, breathing, the heart, clotting and immunity.",
            cards = listOf(
                Flashcard("Gas exchange", "Oxygen moves from the alveoli into the blood by diffusion, from a higher to a lower concentration. Alveoli have thin walls, a large surface area and a good blood supply."),
                Flashcard("Breathing in", "The external intercostal muscles contract and the internal ones relax. The diaphragm contracts and flattens, so the volume of the thorax increases and air is drawn in."),
                Flashcard("The septum", "The septum keeps oxygenated blood (left side) apart from deoxygenated blood (right side). A hole in the septum lets them mix, so less oxygen reaches the body."),
                Flashcard("Blood clotting", "When a blood vessel is damaged, soluble fibrinogen is converted into insoluble fibrin. Fibrin forms a mesh that traps blood cells and stops blood loss."),
                Flashcard("Immunity", "Active immunity: the body makes its own antibodies and memory cells (infection or vaccination). Passive immunity: antibodies are given, so it is short-term with no memory cells."),
                Flashcard("Oxygen debt", "After vigorous exercise, lactic acid is carried to the liver and broken down by aerobic respiration. The extra oxygen needed is the oxygen debt.")
            ),
            keyPoints = listOf(
                "O₂ enters the blood by diffusion",
                "Breathing in: external intercostals and diaphragm contract",
                "Fibrinogen → fibrin mesh",
                "Passive immunity = antibodies given"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("By which process does oxygen move from a region of higher concentration in the alveoli to a region of lower concentration in the blood?", listOf("osmosis", "breathing", "diffusion", "active transport"), 2, "Movement down a concentration gradient is diffusion. ($BIO, Q5)"),
                Question("What happens at the start of inspiration? (internal intercostals, external intercostals, diaphragm, volume of thorax)", listOf("contract, relax, contracts, increases", "contract, relax, relaxes, decreases", "relax, contract, contracts, increases", "relax, contract, relaxes, increases"), 2, "External intercostals and diaphragm contract, so the thorax gets bigger. ($BIO, Q20)"),
                Question("A gap in the septum of the heart makes a person breathless more quickly. What is a possible explanation?", listOf("Deoxygenated blood in the left atrium mixes with oxygenated blood from the right atrium.", "Deoxygenated blood in the right atrium mixes with oxygenated blood from the left atrium.", "Oxygenated blood in the left ventricle mixes with deoxygenated blood from the right ventricle.", "Oxygenated blood in the right ventricle mixes with deoxygenated blood from the left ventricle."), 2, "The left ventricle holds oxygenated blood; mixing lowers the oxygen sent to the body. ($BIO, Q17)"),
                Question("In blood clotting, component X is converted to component Y, which forms a mesh. What is component X?", listOf("fibrin", "fibrinogen", "plasma", "platelet"), 1, "Soluble fibrinogen is converted to insoluble fibrin. ($BIO, Q18)"),
                Question("What is an example of passive immunity?", listOf("immunity against influenza after being infected with the influenza virus", "the formation of memory cells in response to a cholera infection", "giving chickenpox antibodies to people at risk of a severe infection", "vaccination against measles with a harmless version of the virus"), 2, "Passive immunity means antibodies are given, not made by the body. ($BIO, Q19)"),
                Question("Which statement describes a stage in the removal of the oxygen debt during recovery?", listOf("Anaerobic respiration breaks down lactic acid in the muscles.", "Aerobic respiration breaks down lactic acid in the muscles.", "Anaerobic respiration breaks down lactic acid in the liver.", "Aerobic respiration breaks down lactic acid in the liver."), 3, "Lactic acid goes to the liver, where it is broken down aerobically. ($BIO, Q22)")
            )
        ),
        TeacherLesson(
            id = "teacher_bio_enzymes", teacher = "Sarah Tan", subjectId = "biology",
            title = "Enzymes, DNA & Plant Nutrition",
            summary = "Life processes, enzymes, DNA bases, mineral ions, digestion and transpiration.",
            cards = listOf(
                Flashcard("Respiration", "Respiration is the release of energy from nutrient molecules inside cells. It is one of the characteristics of all living organisms."),
                Flashcard("Enzymes", "Enzymes are proteins. High temperatures denature them: the active site changes shape, so the substrate no longer fits."),
                Flashcard("DNA bases", "A pairs with T and C pairs with G. So the number of A equals T, and the number of C equals G."),
                Flashcard("Magnesium ions", "Plants need magnesium to make chlorophyll. Without it, leaves turn yellow between the veins."),
                Flashcard("Digestion words", "Ingestion: taking in food. Egestion: removing undigested food from the rectum through the anus."),
                Flashcard("Transpiration", "Water is lost fastest when it is warm and the air is dry (low humidity), because evaporation and diffusion are faster.")
            ),
            keyPoints = listOf(
                "Enzymes are proteins; heat denatures them",
                "A–T and C–G",
                "Mg²⁺ is needed for chlorophyll",
                "Warm + dry = fastest transpiration"
            ),
            image = "ill_default_lesson",
            onlyClass = "Biology 11A",
            questions = listOf(
                Question("All living organisms release energy from nutrient molecules within their cells. What is the name of this characteristic?", listOf("growth", "nutrition", "respiration", "sensitivity"), 2, "Releasing energy from nutrients in cells is respiration. ($BIO, Q1)"),
                Question("Which type of molecule are enzymes made of?", listOf("carbohydrates", "fats", "proteins", "vitamins"), 2, "All enzymes are proteins. ($BIO, Q9)"),
                Question("Which statement describes the effect of temperature on enzymes?", listOf("High temperatures denature enzymes, making it difficult for substrate molecules to fit into the active site.", "High temperatures denature enzymes, making it easy for substrate molecules to fit into the active site.", "Low temperatures denature enzymes, making it difficult for substrate molecules to fit into the active site.", "Low temperatures denature enzymes, making it easy for substrate molecules to fit into the active site."), 0, "Heat changes the shape of the active site. ($BIO, Q10)"),
                Question("A chromosome has 6125 pairs of bases. 2345 of the bases are G. How many of the bases are T?", listOf("1435", "3780", "6125", "7560"), 1, "12 250 bases − 2345 G − 2345 C = 7560 A + T, so T = 3780. ($BIO, Q8)"),
                Question("A lack of magnesium ions can make plant leaves yellow between the veins. What is the reason for this?", listOf("increased chlorophyll production", "increased protein production", "decreased chlorophyll production", "decreased protein production"), 2, "Magnesium is needed to make chlorophyll. ($BIO, Q12)"),
                Question("Which process involves the removal of material from the rectum?", listOf("egestion", "ingestion", "chemical digestion", "mechanical digestion"), 0, "Egestion removes undigested food. ($BIO, Q14)"),
                Question("Which conditions give the highest rate of transpiration? (temperature, humidity)", listOf("cool, high", "cool, low", "warm, high", "warm, low"), 3, "Warm, dry air speeds up evaporation and diffusion of water vapour. ($BIO, Q16)")
            )
        ),

        // Maths (David Lim, Year 10)
        TeacherLesson(
            id = "teacher_math_skills", teacher = "David Lim", subjectId = "math",
            title = "Number & Algebra Practice",
            summary = "Mixed numbers, compound interest, HCF, proportion, factorising and sequences.",
            cards = listOf(
                Flashcard("Mixed numbers", "Change to improper fractions, then use a common denominator. 4 1/8 − 2 5/6 = 99/24 − 68/24 = 31/24 = 1 7/24."),
                Flashcard("Compound interest", "Total = P(1 + r/100)ⁿ. Interest = total − P. To find r, divide the total by P and take the nth root."),
                Flashcard("HCF of terms", "Take the HCF of the numbers and the lowest power of each letter. HCF of 12a³b and 20a²b² = 4a²b."),
                Flashcard("Proportion", "y ∝ ∛(x + 1) means y = k∛(x + 1). If F ∝ 1/d², halving d multiplies F by 4."),
                Flashcard("Factorising", "Take out the common factor first, then look for a difference of two squares: 5x² − 20y² = 5(x − 2y)(x + 2y)."),
                Flashcard("Average speed", "Average speed = total distance ÷ total time. Include the time spent stopped.")
            ),
            keyPoints = listOf(
                "Compound: P(1 + r/100)ⁿ",
                "HCF: lowest power of each letter",
                "a² − b² = (a − b)(a + b)",
                "Average speed includes stops"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("Without a calculator, work out 4 1/8 − 2 5/6.", listOf("1 7/24", "2 7/24", "1 5/24", "2 1/3"), 0, "33/8 − 17/6 = 99/24 − 68/24 = 31/24 = 1 7/24. (Adapted from $MATHS, Q13)"),
                Question("Carlos invests \$4540 at r% per year compound interest. After 10 years he has earned \$1328.54 in interest. Find r.", listOf("1.3", "2.6", "2.9", "3.0"), 1, "(5868.54 ÷ 4540)^(1/10) = 1.026, so r = 2.6. (Adapted from $MATHS, Q14)"),
                Question("Find the highest common factor (HCF) of 12a³b and 20a²b².", listOf("2a²b", "4a³b²", "4a²b", "60a³b²"), 2, "HCF of 12 and 20 is 4; lowest powers are a² and b. (Adapted from $MATHS, Q15)"),
                Question("y is directly proportional to the cube root of (x + 1). When x = 7, y = 1. Find y when x = 124.", listOf("0.4", "2.5", "5", "10"), 1, "1 = k × 2, so k = 0.5; y = 0.5 × ∛125 = 2.5. (Adapted from $MATHS, Q18)"),
                Question("F is inversely proportional to the square of d. What happens to F when d is halved?", listOf("F is halved", "F is doubled", "F is divided by 4", "F is multiplied by 4"), 3, "F = k ÷ d²; (1/2)² = 1/4, so F becomes 4 times bigger. (Adapted from $MATHS, Q18)"),
                Question("Factorise completely 5x² − 20y².", listOf("5(x² − 4y²)", "5(x − 2y)(x + 2y)", "5(x − 2y)²", "(5x − 4y)(x + 5y)"), 1, "5(x² − 4y²), then difference of two squares. (Adapted from $MATHS, Q20)"),
                Question("The nth term of a sequence is an² + bn − 4. The first term is −3 and the second term is 2. Find a and b.", listOf("a = 2, b = −1", "a = −1, b = 2", "a = 1, b = 0", "a = 3, b = −2"), 0, "a + b = 1 and 4a + 2b = 6, so a = 2 and b = −1. (Adapted from $MATHS, Q21)")
            )
        ),
        // Accounting (Michael Hartono, Year 11)
        TeacherLesson(
            id = "teacher_acc_adjustments", teacher = "Michael Hartono", subjectId = "accounting",
            title = "Year-End Adjustments & Partnerships",
            summary = "Depreciation, doubtful debts, accruals, inventory errors, partnerships and clubs.",
            cards = listOf(
                Flashcard("Straight-line depreciation", "(cost − residual value) ÷ years of life. Loss on disposal = net book value − sale price."),
                Flashcard("Doubtful debts", "Remove irrecoverable debts first, then take the percentage: (13 400 − 600) × 5% = 640."),
                Flashcard("Inventory errors", "Over-valued closing inventory overstates this year's profit and capital, and understates next year's profit."),
                Flashcard("Income from fees", "Fees for the year = fees received − fees owed at the start + fees owed at the end."),
                Flashcard("Partnership current account", "The change in a partner's current account (with no drawings) is their share of profit. Divide by their ratio share to find total profit."),
                Flashcard("Accruals and prepayments", "Accrued income and prepaid expenses both increase profit. Club subscriptions for the year = received − paid in advance at the start + owing at the end.")
            ),
            keyPoints = listOf(
                "Loss on disposal = NBV − proceeds",
                "Provision on debts after write-offs",
                "Accrued income adds to profit",
                "Over-valued inventory overstates profit"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("A machine cost \$4000, has a 3-year life and a residual value of \$100 (straight-line). It was sold after one year for \$1500. What was the loss on disposal?", listOf("\$1100", "\$1200", "\$2400", "\$2500"), 1, "Depreciation = 3900 ÷ 3 = 1300; NBV = 2700; loss = 2700 − 1500 = 1200. ($ACC, Q13)"),
                Question("Provision for doubtful debts is 5% of trade receivables. Receivables are \$13 400, of which \$600 is irrecoverable. What is the new provision?", listOf("\$600", "\$640", "\$660", "\$670"), 1, "(13 400 − 600) × 5% = 640. ($ACC, Q15)"),
                Question("Closing inventory at 30 April 2022 was over-valued. What is the effect? (profit 2022, capital 30 April 2022, profit 2023)", listOf("overstated, overstated, understated", "overstated, understated, no effect", "understated, no effect, no effect", "understated, understated, overstated"), 0, "Higher closing inventory means lower cost of sales this year and higher next year. ($ACC, Q16)"),
                Question("Fees owed at the start \$4500, fees received \$22 500, fees owed at the end \$1500. What fees are shown in the income statement?", listOf("\$19 500", "\$22 500", "\$25 500", "\$28 500"), 0, "22 500 − 4500 + 1500 = 19 500. ($ACC, Q17)"),
                Question("Carol and Denise share profits 2 : 1. Denise's current account went from \$2000 debit to \$7000 credit, with no drawings. What was the total profit?", listOf("\$9000", "\$15 000", "\$18 000", "\$27 000"), 3, "Denise's share = 2000 + 7000 = 9000, which is 1/3, so total = 27 000. ($ACC, Q19)"),
                Question("Retained earnings were \$31 820 before adjusting for commission receivable accrued \$450 and insurance prepaid \$175. What is the correct figure?", listOf("\$31 195", "\$31 545", "\$32 095", "\$32 445"), 3, "Both adjustments increase profit: 31 820 + 450 + 175 = 32 445. ($ACC, Q21)"),
                Question("A club had subscriptions paid in advance \$200 at the start, \$450 outstanding at the end, and received \$8800. What subscriptions belong to the year?", listOf("\$8150", "\$8550", "\$9050", "\$9450"), 3, "8800 + 200 + 450 = 9450. ($ACC, Q23)")
            )
        ),

        // Chemistry (Kevin Pratama, Year 10)
        TeacherLesson(
            id = "teacher_chem_rates", teacher = "Kevin Pratama", subjectId = "chemistry",
            title = "Changes, Rates & Redox",
            summary = "Chemical and physical changes, rates, reversible reactions and redox.",
            cards = listOf(
                Flashcard("Chemical vs physical", "A chemical change makes a new substance (burning). A physical change does not (evaporating, dissolving)."),
                Flashcard("Concentration and rate", "More particles per unit volume means more frequent collisions, so the rate increases. The activation energy does not change."),
                Flashcard("Reversible reactions", "N₂O₄ ⇌ 2NO₂: heating forms brown NO₂, cooling turns it back to colourless N₂O₄."),
                Flashcard("Test for water", "Anhydrous copper(II) sulfate turns from white to blue with water, and the reaction gives out heat."),
                Flashcard("Redox", "OIL RIG: oxidation is loss, reduction is gain of electrons. A substance that gains electrons is reduced and is the oxidising agent.")
            ),
            keyPoints = listOf(
                "Concentration → more collisions",
                "Water turns CuSO₄ blue (exothermic)",
                "Gains electrons = reduced = oxidising agent"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("Which row identifies a chemical change and a physical change? (chemical, physical)", listOf("boiling ethanol, burning ethanol", "burning ethanol, evaporating ethanol", "dissolving ethanol in water, burning ethanol", "evaporating ethanol, dissolving ethanol in water"), 1, "Burning makes new substances; evaporating does not. ($CHEM, Q12)"),
                Question("Why does increasing concentration increase the rate? (1) more collisions per second (2) lower activation energy (3) more colliding particles have the activation energy (4) more particles per unit volume", listOf("1 and 3", "1 and 4", "2 and 3", "2 and 4"), 1, "More particles per unit volume collide more often. ($CHEM, Q13)"),
                Question("Heating colourless N₂O₄ forms brown NO₂; on cooling the colour fades back. Which type of reaction is this?", listOf("decomposition", "displacement", "reduction", "reversible"), 3, "The reaction goes both ways. ($CHEM, Q14)"),
                Question("Water is added to anhydrous copper(II) sulfate. What happens?", listOf("It turns blue and the mixture gets colder.", "It turns blue and the mixture gets hotter.", "It turns white and the mixture gets colder.", "It turns white and the mixture gets hotter."), 1, "White → blue, and hydration is exothermic. ($CHEM, Q15)"),
                Question("Substance J gains electrons in a redox reaction. Which statement is correct?", listOf("J is the oxidising agent and it is oxidised.", "J is the oxidising agent and it is reduced.", "J is the reducing agent and it is oxidised.", "J is the reducing agent and it is reduced."), 1, "Gain of electrons is reduction; J oxidises the other substance. ($CHEM, Q20)")
            )
        ),
        // Chemistry (Rachel Wong, Year 11)
        TeacherLesson(
            id = "teacher_chem_acids", teacher = "Rachel Wong", subjectId = "chemistry",
            title = "Acids, Salts & the Periodic Table",
            summary = "Diffusion, making salts, acids, Group IV and transition elements.",
            cards = listOf(
                Flashcard("Diffusion", "Gases with the same relative molecular mass diffuse at the same rate, e.g. CO and N₂ (both 28)."),
                Flashcard("Making a soluble salt", "Add excess insoluble base, then filter, evaporate some water and leave to crystallise."),
                Flashcard("Weak acids", "Acids are proton donors. Ethanoic acid only partially ionises in water, so it is a weak acid."),
                Flashcard("Group IV", "Down the group, proton number and electron shells increase and elements become more metallic, but all have 4 outer electrons."),
                Flashcard("Transition elements", "High melting points, high densities, coloured compounds, variable oxidation states and act as catalysts.")
            ),
            keyPoints = listOf(
                "Same Mr = same diffusion rate",
                "Filter → evaporate → crystallise",
                "Same group = same outer electrons"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("Which two gases will diffuse at the same rate at the same temperature?", listOf("carbon monoxide and carbon dioxide", "carbon monoxide and nitrogen", "chlorine and fluorine", "nitrogen and oxygen"), 1, "CO and N₂ both have Mr = 28. ($CHEM, Q1)"),
                Question("An acid is neutralised with excess insoluble base to make a soluble salt. How is the pure salt obtained?", listOf("crystallisation → evaporation → filtration", "evaporation → crystallisation → filtration", "filtration → crystallisation → evaporation", "filtration → evaporation → crystallisation"), 3, "Filter off the excess base first, then evaporate and crystallise. ($CHEM, Q19)"),
                Question("What does NOT happen in Group IV as it is descended?", listOf("The proton number increases.", "The elements become more metallic.", "The elements have more electrons in their outer shell.", "The elements have more electron shells."), 2, "All Group IV elements have 4 outer electrons. ($CHEM, Q21)"),
                Question("Which statement about acids is correct?", listOf("Acids are proton acceptors.", "Acids transfer electrons to bases in aqueous solution.", "Hydrochloric acid reacts with ammonium hydroxide to produce ammonia.", "Ethanoic acid partially ionises in aqueous solution."), 3, "Ethanoic acid is a weak acid. ($CHEM, Q22)"),
                Question("Which elements have both a high melting point and variable oxidation states?", listOf("alkali metals", "transition elements", "halogens", "noble gases"), 1, "These are typical transition element properties. ($CHEM, Q23)")
            )
        ),

        // Physics (Grace Santoso)
        TeacherLesson(
            id = "teacher_phy_motion", teacher = "Grace Santoso", subjectId = "physics",
            title = "Motion, Energy & Pressure",
            summary = "Speed, acceleration, energy changes, power and liquid pressure.",
            cards = listOf(
                Flashcard("Distance", "distance = speed × time. A train at 40 m/s taking 2.0 s to pass a point is 80 m long."),
                Flashcard("Acceleration", "Acceleration is the gradient of a speed–time graph. The area under it is the distance."),
                Flashcard("Energy changes", "A falling ball: gravitational potential → kinetic → elastic (strain) energy when it hits the ground."),
                Flashcard("Power", "power = work done ÷ time = (force × distance) ÷ time. 500 N × 0.40 m ÷ 0.5 s = 400 W."),
                Flashcard("Liquid pressure", "Pressure in a liquid depends on depth (and density and g), not on the area or shape of the container.")
            ),
            keyPoints = listOf(
                "Gradient of speed–time = acceleration",
                "P = W ÷ t",
                "Liquid pressure depends on depth"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("A train travelling at 40 m/s takes 2.0 s to pass a man. What is the length of the train?", listOf("20 m", "38 m", "40 m", "80 m"), 3, "40 × 2.0 = 80 m. ($PHY, Q2)"),
                Question("Which quantity is equal to acceleration?", listOf("area under a distance–time graph", "area under a speed–time graph", "gradient of a distance–time graph", "gradient of a speed–time graph"), 3, "Acceleration = change in speed ÷ time. ($PHY, Q3)"),
                Question("A tennis ball is dropped onto a hard surface. Which energy changes take place?", listOf("gravitational potential → kinetic → chemical", "gravitational potential → kinetic → elastic (strain)", "kinetic → gravitational potential → chemical", "kinetic → gravitational potential → elastic (strain)"), 1, "It falls (GPE → KE), then squashes on impact (elastic). ($PHY, Q11)"),
                Question("A boy of weight 500 N raises himself 40 cm in 0.5 s. What is his average power?", listOf("40 W", "400 W", "4000 W", "40 000 W"), 1, "500 × 0.40 ÷ 0.5 = 400 W. ($PHY, Q12)"),
                Question("On what does the pressure at a point X in a deep reservoir depend?", listOf("the depth of the water at X", "the length of the reservoir", "the surface area of the water", "the thickness of the dam wall"), 0, "p = ρgh, so it depends on depth. ($PHY, Q13)")
            )
        ),
        TeacherLesson(
            id = "teacher_phy_thermal", teacher = "Grace Santoso", subjectId = "physics",
            title = "Thermal Physics, Waves & Electricity",
            summary = "Brownian motion, latent heat, conduction, the EM spectrum and circuits.",
            cards = listOf(
                Flashcard("Brownian motion", "Pollen grains move randomly because they are hit by much smaller, lighter, fast-moving water molecules."),
                Flashcard("Latent heat", "energy = mass × specific latent heat. 0.5 kg × 23 000 J/kg ≈ 12 000 J. The temperature stays the same while melting."),
                Flashcard("Conduction in metals", "Heat travels by lattice vibrations and by free electrons moving along the metal."),
                Flashcard("EM spectrum", "All EM waves travel at the same speed in a vacuum. Radio waves have the longest wavelength; remote controls use infrared."),
                Flashcard("Circuits", "R = V ÷ I and P = I × V. 12 V ÷ 0.60 A = 20 Ω.")
            ),
            keyPoints = listOf(
                "E = mL",
                "Metals conduct by electrons and vibrations",
                "Same speed for all EM waves",
                "R = V ÷ I, P = IV"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("Pollen particles in water are seen moving about irregularly. What causes this?", listOf("They are bombarded by heavier water particles.", "They are bombarded by lighter water particles.", "The water is hotter than the pollen particles.", "The water is colder than the pollen particles."), 1, "Small, fast water molecules hit the pollen grains. ($PHY, Q15)"),
                Question("A 500 g block of lead is at its melting point. Specific latent heat of fusion = 23 kJ/kg. How much energy is needed to melt it?", listOf("46 J", "12 000 J", "46 000 J", "12 000 000 J"), 1, "0.5 kg × 23 000 J/kg ≈ 12 000 J. ($PHY, Q17)"),
                Question("Water forms on the outside of a glass of iced drink on a warm, humid day. What is this effect called?", listOf("condensation", "conduction", "convection", "evaporation"), 0, "Water vapour cools on the glass and condenses. ($PHY, Q18)"),
                Question("Which mechanism transfers thermal energy along a copper bar?", listOf("lattice vibrations of copper ions only", "lattice vibrations and the movement of high-energy electrons", "movement of high-energy copper ions along the bar", "movement of high-energy electrons only"), 1, "Metals conduct by both mechanisms. ($PHY, Q19)"),
                Question("Which statement correctly compares radio waves and X-rays?", listOf("Radio waves have a longer wavelength and a greater speed in a vacuum.", "Radio waves have a longer wavelength and the same speed in a vacuum.", "Radio waves have a shorter wavelength and a greater speed in a vacuum.", "Radio waves have a shorter wavelength and the same speed in a vacuum."), 1, "All EM waves travel at 3.0 × 10⁸ m/s in a vacuum. ($PHY, Q27)"),
                Question("A resistor has 12 V across it and a current of 0.60 A. What is its resistance?", listOf("0.050 Ω", "2.0 Ω", "7.2 Ω", "20 Ω"), 3, "R = 12 ÷ 0.60 = 20 Ω. ($PHY, Q30)")
            )
        ),

        // Economics (Jonathan Halim, Year 11)
        TeacherLesson(
            id = "teacher_econ_policy", teacher = "Jonathan Halim", subjectId = "economics",
            title = "Government Policy & Development",
            summary = "Monetary, fiscal and supply-side policy, economic growth and the HDI.",
            cards = listOf(
                Flashcard("Monetary policy", "Expansionary monetary policy lowers interest rates. To reduce inflation, raise interest rates."),
                Flashcard("Fiscal policy", "Changes in taxes and government spending. A higher progressive income tax raises revenue and reduces inequality."),
                Flashcard("Supply-side policy", "Improves the productive capacity of the economy, e.g. affordable homes to improve labour mobility, education and training."),
                Flashcard("Economic growth", "An increase in the productive capacity of the economy (and real GDP)."),
                Flashcard("Human Development Index", "Combines GDP per head with life expectancy at birth and years of schooling.")
            ),
            keyPoints = listOf(
                "Lower interest rates = expansionary",
                "Supply-side = productive capacity",
                "HDI: income, health, education"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("A government wishes to pursue an expansionary monetary policy. What should it do?", listOf("discourage bank lending", "give subsidies to firms", "lower income tax thresholds", "lower interest rates"), 3, "Monetary policy works through interest rates and money supply. ($ECON, Q18)"),
                Question("What is a supply-side policy measure?", listOf("building more affordable homes to improve labour mobility", "controlling consumer spending to reduce inflation", "lowering interest rates to encourage buying expensive goods", "raising pensions to help retired people pay fuel bills"), 0, "Better labour mobility raises productive capacity. ($ECON, Q19)"),
                Question("What is identified as economic growth?", listOf("a fall in labour productivity", "an increase in the productive capacity of the economy", "an increase in the Consumer Prices Index", "the economy entering a recession"), 1, "Growth means the economy can produce more. ($ECON, Q20)"),
                Question("A country wishes to reduce inflation. Which combination of measures will be most successful?", listOf("decrease exchange rates, increase interest rates", "decrease interest rates, increase exchange rates", "increase government spending, decrease interest rates", "increase interest rates, decrease government spending"), 3, "Both measures reduce total demand. ($ECON, Q22)"),
                Question("Which fiscal measure is most likely to reduce both the budget deficit and poverty?", listOf("decreasing the rate of progressive income tax", "decreasing government spending on welfare benefits", "increasing the rate of progressive income tax", "increasing government spending on welfare benefits"), 2, "More tax revenue, mostly from higher earners. ($ECON, Q23)"),
                Question("Which components, in addition to GDP per head, are included in the HDI?", listOf("average earnings and income inequality", "balance of trade and balance of payments", "life expectancy at birth and expected years of schooling", "size and age structure of the population"), 2, "HDI covers income, health and education. ($ECON, Q24)")
            )
        ),
        // Economics (Olivia Kusuma, Year 10)
        TeacherLesson(
            id = "teacher_econ_firms", teacher = "Olivia Kusuma", subjectId = "economics",
            title = "Goods, Firms & Exchange Rates",
            summary = "Free goods, monopoly, firm size and objectives, devaluation.",
            cards = listOf(
                Flashcard("Free goods", "A free good has no opportunity cost because it is not scarce, e.g. sunshine."),
                Flashcard("Monopoly", "Barriers to entry stop new firms joining, so a monopoly can keep high profits in the long run."),
                Flashcard("Sectors", "Tertiary sector firms provide services, e.g. a hairdresser (usually a small firm)."),
                Flashcard("Firms' objectives", "Not all firms maximise profit. Keeping loss-making branches open can be for social welfare."),
                Flashcard("Exchange rates", "In a fixed system, lowering the currency's value is devaluation. A lower currency makes imports more expensive.")
            ),
            keyPoints = listOf(
                "Free good = no opportunity cost",
                "Barriers to entry protect profits",
                "Devaluation raises import prices"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("What is an example of a free good?", listOf("defence", "education", "health services", "sunshine"), 3, "Sunshine is not scarce. ($ECON, Q1)"),
                Question("What could cause profits to be high in a monopoly market?", listOf("barriers to entry", "diseconomies of scale", "elastic demand for the product", "a high number of substitutes"), 0, "Barriers stop competitors entering. ($ECON, Q10)"),
                Question("Which firm is most likely to be a small firm in the tertiary sector?", listOf("a farm", "a hairdresser", "a steelworks", "a supermarket"), 1, "A hairdresser is a small service business. ($ECON, Q11)"),
                Question("A bank continues to operate loss-making branches. Which objective is it trying to achieve?", listOf("growth", "efficiency", "profit maximisation", "social welfare"), 3, "It keeps a service for the community. ($ECON, Q13)"),
                Question("The price of a currency in a fixed exchange rate system is reduced. What is this called?", listOf("appreciation", "depreciation", "devaluation", "revaluation"), 2, "Depreciation is the floating-rate term. ($ECON, Q27)"),
                Question("What is most likely to result from a fall in the value of a country's currency?", listOf("A trade in goods surplus will fall.", "Export prices will rise.", "Import prices will rise.", "The inflation rate will fall."), 2, "More domestic currency is needed to buy foreign goods. ($ECON, Q29)")
            )
        ),
        // Business Studies (Andrew Setiawan)
        TeacherLesson(
            id = "teacher_bus_finance", teacher = "Andrew Setiawan", subjectId = "business",
            title = "Starting a Business & Finance",
            summary = "Entrepreneurs, opportunity cost, liabilities, assets, liquidity and break-even.",
            cards = listOf(
                Flashcard("Entrepreneur", "A person who takes the financial risk of starting and managing a new business."),
                Flashcard("Opportunity cost", "The next best alternative given up when a choice is made."),
                Flashcard("Current liabilities", "Short-term debts of a business that must be repaid within one year."),
                Flashcard("Non-current assets", "Items kept for more than a year, e.g. land, buildings, machinery and vehicles."),
                Flashcard("Liquidity", "Having enough cash to pay day-to-day expenses and short-term debts. It helps the business survive."),
                Flashcard("Break-even", "Break-even output = fixed costs ÷ (selling price − variable cost per unit).")
            ),
            keyPoints = listOf(
                "Entrepreneurs take the risk",
                "Current liabilities: repaid within 1 year",
                "Break-even = fixed costs ÷ contribution per unit"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("What is an entrepreneur?", listOf("a person who lends money to a business", "a person who takes the risk of starting a new business", "a manager employed to run a large company", "a shareholder who receives dividends"), 1, "The key ideas are starting a business and taking a risk. ($BUS, Q4a)"),
                Question("What is meant by 'opportunity cost'?", listOf("the next best alternative given up", "the total cost of starting a business", "the cost of borrowing money", "the price of a product on sale"), 0, "It is what you give up by choosing something else. ($BUS, Q4b)"),
                Question("What are 'current liabilities'?", listOf("items owned by the business for more than a year", "money owed to the business by customers", "short-term debts to be repaid within one year", "the profit kept in the business"), 2, "Current liabilities are debts due within a year. ($BUS, Q1a)"),
                Question("Which is an example of a non-current asset?", listOf("cash", "inventory of flowers", "a delivery vehicle", "a bank overdraft"), 2, "Vehicles, land and machinery are kept for more than a year. ($BUS, Q1b)"),
                Question("Why is liquidity important to a business?", listOf("It increases the price of its products.", "It means it can pay its day-to-day expenses and short-term debts.", "It reduces the number of employees needed.", "It removes the need for a statement of financial position."), 1, "Without enough cash it may not survive. ($BUS, Q1c)"),
                Question("A camera sells for \$120, variable cost is \$40 per unit and fixed costs are \$200 000. What is the break-even output?", listOf("1250 units", "1667 units", "2500 units", "5000 units"), 2, "200 000 ÷ (120 − 40) = 2500 units. ($BUS, Q3b)")
            )
        ),
        TeacherLesson(
            id = "teacher_bus_people", teacher = "Andrew Setiawan", subjectId = "business",
            title = "People, Motivation & the Environment",
            summary = "Training, motivation, delegation and external influences on business.",
            cards = listOf(
                Flashcard("Off-the-job training", "Training that takes place away from the workplace, usually by specialist trainers, e.g. at a college."),
                Flashcard("Why people work", "Not just money: job satisfaction, making friends, status and recognition, and reaching your potential."),
                Flashcard("Financial rewards", "Higher wages, piece rate, bonuses, profit sharing and performance-related pay."),
                Flashcard("Delegation", "Giving tasks to employees. Managers have more time for important tasks and employees feel more motivated."),
                Flashcard("Environmental laws", "New laws can force a business to change machines or materials, pay fines or buy permits, raising its costs."),
                Flashcard("Low unemployment", "More people have income so sales may rise, but it is harder to recruit and wages may need to rise.")
            ),
            keyPoints = listOf(
                "Off-the-job = away from the workplace",
                "Delegation frees managers' time",
                "Low unemployment: more sales but higher wages"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("What is 'off-the-job training'?", listOf("training given by watching a colleague at work", "training that takes place away from the workplace", "an induction on the first day of work", "training only for managers"), 1, "It happens away from the workplace, e.g. at a college. ($BUS, Q2a)"),
                Question("Which is a non-financial reason why people work?", listOf("wages", "bonuses", "job satisfaction", "profit sharing"), 2, "The others are all financial rewards. ($BUS, Q2b)"),
                Question("Which is a financial reward used to motivate employees?", listOf("job rotation", "piece rate", "team working", "praise"), 1, "Piece rate pays workers per item made. ($BUS, Q2c)"),
                Question("What is an advantage of managers using delegation?", listOf("Managers have more time to focus on important tasks.", "Managers keep full control of every task.", "Employees have less responsibility.", "It removes the need for training."), 0, "It reduces managers' workload and can motivate staff. ($BUS, Q1d)"),
                Question("How might new environmental laws affect a bus manufacturer?", listOf("Its costs are likely to fall straight away.", "It may need to buy new machines or change materials, raising costs.", "It no longer needs to train employees.", "It can ignore how it disposes of waste."), 1, "New controls often increase costs and cash outflows. ($BUS, Q2d)"),
                Question("Why might a fall in unemployment be a problem for a business?", listOf("Customers have less money to spend.", "It may be harder to recruit workers and wages may rise.", "Taxes on profits must fall.", "Demand for its products will fall."), 1, "There are fewer available workers, so labour costs can rise. ($BUS, Q2e)")
            )
        ),
        // Computer Science & ICT (Natalie Gunadi)
        TeacherLesson(
            id = "teacher_cs_data", teacher = "Natalie Gunadi", subjectId = "cs",
            title = "Binary, Hex, Logic & Storage",
            summary = "Number conversions, logic gates, the internet and types of storage.",
            cards = listOf(
                Flashcard("Binary to denary", "Add the place values that have a 1. 000101010111 = 256 + 64 + 16 + 4 + 2 + 1 = 343."),
                Flashcard("Hex to binary", "Each hex digit becomes 4 bits. D6 → D = 1101, 6 = 0110, so 11010110."),
                Flashcard("Internet terms", "ISP: company that connects you to the internet. HTTP/HTTPS: protocol to send web page data. URL: text web address."),
                Flashcard("Firewalls", "A firewall can be hardware or software. It checks traffic in and out and blocks websites that are not allowed."),
                Flashcard("Storage", "Magnetic: read/write head, tracks and sectors. Optical: laser burns pits (CD, DVD, Blu-ray). Solid state: no moving parts, NAND/NOR."),
                Flashcard("Logic", "XOR gives 1 when the inputs are different. NOT (B XOR C) is 1 when B and C are the same.")
            ),
            keyPoints = listOf(
                "1 hex digit = 4 bits",
                "Optical uses a laser; solid state has no moving parts",
                "Firewalls: hardware or software"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("What is the denary value of the 12-bit binary number 000101010111?", listOf("343", "347", "687", "171"), 0, "256 + 64 + 16 + 4 + 2 + 1 = 343. ($CS, Q1b)"),
                Question("Which 8-bit binary value stores the hexadecimal pair D6?", listOf("11010110", "11100110", "10110110", "01101101"), 0, "D = 1101 and 6 = 0110. ($CS, Q2a)"),
                Question("What is the company that provides a user with a connection to the Internet?", listOf("web browser", "Internet Service Provider (ISP)", "web server", "router"), 1, "That is the definition of an ISP. ($CS, Q3a)"),
                Question("Which statement about firewalls is true?", listOf("Firewalls can only be hardware-based.", "Firewalls can only be software-based.", "Firewalls can be hardware-based or software-based.", "Firewalls are only used on servers."), 2, "Both kinds exist. ($CS, Q3b)"),
                Question("X = (A OR B) AND (NOT (B XOR C)) AND C. For which input is X = 1?", listOf("A=1, B=0, C=1", "A=0, B=1, C=1", "A=1, B=1, C=0", "A=0, B=0, C=1"), 1, "C must be 1 and B must equal C, so B = 1. X is 1 for 011 and 111. ($CS, Q5b)"),
                Question("Which type of storage uses NAND and NOR technology?", listOf("magnetic", "optical", "solid state", "cloud"), 2, "Solid state (flash) memory uses NAND/NOR. ($CS, Q7b)")
            )
        ),
        TeacherLesson(
            id = "teacher_ict_systems", teacher = "Natalie Gunadi", subjectId = "ict",
            title = "Devices, Networks & Safety",
            summary = "Input and output devices, network devices, URLs, SSDs and spam.",
            cards = listOf(
                Flashcard("Input devices", "Put data into a computer, e.g. keyboard and digital camera. A monitor, speaker and 3D printer are outputs."),
                Flashcard("Network devices", "Modem: data along a phone line. Router: connects a LAN to a WAN. Switch: sends data to a specific computer. NIC: lets a computer join a LAN."),
                Flashcard("SSD vs HDD", "SSDs are faster and have no moving parts, but cost more per GB and have a limited number of writes."),
                Flashcard("URLs", "https is the secure protocol. Then the domain name (e.g. www.cambridgeinternational.org), then folders and the file name."),
                Flashcard("Spam", "Junk, unwanted emails sent in large numbers, used for advertising or phishing.")
            ),
            keyPoints = listOf(
                "Router: LAN → WAN",
                "Switch: to a specific computer",
                "https = secure protocol"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("Which of these is an input device?", listOf("actuator", "digital camera", "monitor", "speaker"), 1, "The other input device listed was a keyboard. ($ICT, Q1)"),
                Question("Which network device connects a LAN to a WAN?", listOf("modem", "router", "switch", "NIC"), 1, "A router joins different networks. ($ICT, Q3b)"),
                Question("Which network device directs data to a specific computer on a LAN?", listOf("switch", "modem", "router", "hub"), 0, "A switch sends data only to the computer it is meant for. ($ICT, Q3c)"),
                Question("Which device transmits data along an analogue telephone line?", listOf("NIC", "switch", "modem", "bridge"), 2, "A modem converts digital data for the phone line. ($ICT, Q3a)"),
                Question("What is a disadvantage of an SSD compared with an HDD in a laptop?", listOf("It is slower to start up.", "It has moving parts that can break.", "It costs more per GB.", "It uses more power."), 2, "SSDs also have a limited number of writes. ($ICT, Q6)"),
                Question("What does https mean in a URL?", listOf("a secure internet protocol", "the file name", "the domain name", "the folder name"), 0, "The s stands for secure. ($ICT, Q8d)"),
                Question("What is spam?", listOf("a virus that deletes files", "unwanted junk email sent in large numbers", "a secure way to send attachments", "an email filter"), 1, "Spam fills inboxes and can be used for phishing. ($ICT, Q14a)")
            )
        ),
        // English (Emily Hartanto)
        TeacherLesson(
            id = "teacher_eng_reading", teacher = "Emily Hartanto", subjectId = "english",
            title = "Reading Skills: Kayaking",
            summary = "Vocabulary in context and finding words in a text.",
            cards = listOf(
                Flashcard("Own words", "When asked to explain a phrase 'in your own words', explain every part of it, e.g. 'buoyant vessel' = a boat that floats."),
                Flashcard("Synonyms", "Find a word in the text with the same meaning, e.g. 'seaworthy' = in a good enough condition to sail on the sea."),
                Flashcard("Context clues", "Read the sentences around a word. 'Laughing at my incongruous image' shows the outfit looked odd and out of place."),
                Flashcard("Writer's effects", "Calling a kayak 'an impertinent toy' next to 'sturdy' canoes suggests the kayak is too small and not serious enough.")
            ),
            keyPoints = listOf(
                "Explain both parts of a phrase",
                "Use the context around a word",
                "Comparisons show the writer's opinion"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("What does 'buoyant vessel' mean?", listOf("a heavy ship", "a boat that floats", "a fast engine", "a sinking raft"), 1, "Buoyant = floats; vessel = boat. ($ENG, Q1b(i))"),
                Question("What does 'pragmatic way' mean?", listOf("a practical method", "a dangerous route", "an old tradition", "a slow journey"), 0, "Pragmatic = practical or sensible; way = method. ($ENG, Q1b(ii))"),
                Question("Which word suggests 'in a good enough condition to sail on the sea'?", listOf("buoyant", "sturdy", "seaworthy", "inflatable"), 2, "The text says she knew it was seaworthy. ($ENG, Q2a(iv))"),
                Question("'My yellow colour scheme was reinforced…' What does 'reinforced' mean here?", listOf("weakened", "strengthened or made more obvious", "painted over", "hidden"), 1, "The new yellow gear added to the yellow look. ($ENG, Q2b(i))"),
                Question("'Laughing at my incongruous image in the mirror.' What does 'incongruous' mean?", listOf("out of place or odd", "beautiful", "serious", "familiar"), 0, "She laughed because she looked strange. ($ENG, Q2b(iii))"),
                Question("Which phrase means 'the towns were spread out a long way from each other'?", listOf("misty shores", "dotted far apart", "squeeze in a vacation", "enormous muzzle"), 1, "'Dotted far apart' shows the towns were scattered. ($ENG, Q2a(ii))")
            )
        ),
        // History & Geography (Robert Sinaga)
        TeacherLesson(
            id = "teacher_hist_20th", teacher = "Robert Sinaga", subjectId = "history",
            title = "WWI, the League & Germany",
            summary = "The Triple Entente, shell shock, the League, the Dawes Plan and Potsdam.",
            cards = listOf(
                Flashcard("Triple Entente", "A friendly agreement (not an alliance) between Britain, France and Russia, formed by 1907 to balance the Triple Alliance."),
                Flashcard("Shell shock", "A psychological condition suffered by soldiers, caused by constant shelling in the trenches."),
                Flashcard("Germany and the League", "Germany was not allowed to join at first. It joined in 1926 after Locarno and got a permanent Council seat, then Hitler left in 1933."),
                Flashcard("Dawes Plan (1924)", "An American loan of 800 million marks arranged by Charles Dawes. It helped Germany pay reparations and France left the Ruhr."),
                Flashcard("League of German Maidens", "The girls' branch of the Hitler Youth. Girls learned domestic skills and were taught their role was to be mothers."),
                Flashcard("Potsdam (1945)", "The Allies disagreed over Germany, reparations, elections in Poland and Eastern Europe.")
            ),
            keyPoints = listOf(
                "Entente: Britain, France, Russia",
                "Germany joined the League in 1926",
                "Dawes Plan: US loan, 1924"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("Which countries made up the Triple Entente?", listOf("Germany, Austria-Hungary and Italy", "Britain, France and Russia", "Britain, France and the USA", "Russia, Serbia and France"), 1, "It balanced the Triple Alliance of Germany, Austria-Hungary and Italy. ($HIST, Q4a)"),
                Question("What was 'shell shock'?", listOf("a type of artillery shell", "a psychological condition caused by constant shelling", "a shortage of ammunition", "a gas attack"), 1, "It was a mental breakdown caused by the strain of war. ($HIST, Q9a)"),
                Question("When did Germany join the League of Nations?", listOf("1919", "1920", "1926", "1933"), 2, "Germany joined in 1926 after the Locarno Treaties. ($HIST, Q6a)"),
                Question("What was the Dawes Plan?", listOf("a 1924 plan with an American loan to restart the German economy", "the 1919 peace treaty with Austria", "a Nazi plan to rearm Germany", "a plan to divide Berlin"), 0, "The loan helped Germany pay reparations. ($HIST, Q11a)"),
                Question("What was the League of German Maidens (BDM)?", listOf("a women's trade union", "the girls' branch of the Hitler Youth", "a political party", "a nursing organisation"), 1, "Girls were taught domestic skills and Nazi beliefs. ($HIST, Q12a)"),
                Question("Which was a main disagreement at the Potsdam Conference?", listOf("what to do with Germany and reparations", "whether to invade Normandy", "the creation of the League of Nations", "the unification of Italy"), 0, "They also disagreed over elections in Poland. ($HIST, Q7a)")
            )
        ),
        TeacherLesson(
            id = "teacher_geo_people", teacher = "Robert Sinaga", subjectId = "geography",
            title = "Population, Hazards & Development",
            summary = "Migration, ageing populations, volcanoes, tourism and employment.",
            cards = listOf(
                Flashcard("Migration distance", "More migrants come from nearby provinces. Fewer come from far away because the journey is longer and costs more."),
                Flashcard("Migration problems", "Many migrants arriving in a city can cause unemployment and pressure on housing, schools and healthcare."),
                Flashcard("Ageing population", "High-income countries have good healthcare, pensions, a good diet and a lower birth rate, so more people are over 65."),
                Flashcard("Volcanic hazards", "Eruptions can cause earthquakes. People stay because they are prepared, used to it and attached to their homes."),
                Flashcard("Tourism", "Brings jobs and income but can cause pollution, congestion, higher prices and loss of culture."),
                Flashcard("Employment change", "Farm jobs fall because of mechanisation and better-paid jobs in towns, which leaves an older population in rural areas.")
            ),
            keyPoints = listOf(
                "Distance reduces migration",
                "Ageing: healthcare, pensions, low birth rate",
                "Rural-urban migration leaves older people behind"
            ),
            image = "ill_default_lesson",
            questions = listOf(
                Question("Migrants to Shanghai from Zhejiang rose from 51 800 (1985–90) to 638 000 (1990–95). Which pattern does the data show?", listOf("Migration fell from all provinces.", "Zhejiang had the biggest increase in migrants.", "Sichuan sent the most migrants.", "Jiangsu had the biggest increase."), 1, "Zhejiang has the biggest increase; Sichuan sends the fewest. ($GEO, Q2a(ii))"),
                Question("Why are there not many migrants from regions such as Sichuan?", listOf("It is a longer distance to travel.", "It has no cities.", "It is an island.", "It has the most jobs in China."), 0, "Sichuan is far from Shanghai, so travel costs more. ($GEO, Q2b)"),
                Question("Which is an economic problem caused by many migrants arriving in a city?", listOf("lower house prices", "not enough jobs, causing unemployment", "fewer people using schools", "less traffic"), 1, "Also pressure on housing, healthcare and schools. ($GEO, Q2c)"),
                Question("Why do many high-income countries have an ageing population?", listOf("high birth rates", "better healthcare and a lower birth rate", "more young migrants", "poor diet"), 1, "Pensions and a good diet also help people live longer. ($GEO, Q3c)"),
                Question("On Hawaii in 2018, what caused the earthquakes?", listOf("a tsunami", "the eruption of the Kilauea volcano", "heavy rainfall", "a landslide"), 1, "The article links the earthquakes to the eruption. ($GEO, Q4a(i))"),
                Question("Which is a problem caused by tourists?", listOf("more jobs", "more income for locals", "traffic congestion and pollution", "better roads"), 2, "The other options are benefits of tourism. ($GEO, Q5c)"),
                Question("How may rural-urban migration affect the population of rural areas?", listOf("more young working-age people", "a higher birth rate", "an older population with fewer working-age people", "more males than females"), 2, "Young adults leave, so mostly older people remain. ($GEO, Q6d)")
            )
        )
    )

    // E-mail: first.last@brainquest.com
    fun emailFor(name: String): String {
        val parts = name.lowercase().split(" ")
        return parts.first() + "." + parts.last() + "@brainquest.com"
    }

    // Add the test accounts, classes, enrolments and teacher lessons
    fun addTo(db: SQLiteDatabase, context: Context) {
        // Teachers and their classes
        val teacherIds = mutableMapOf<String, Long>()
        val classIds = mutableMapOf<String, Long>()
        for (teacher in teachers) {
            val teacherId = addUser(db, teacher.name, Roles.TEACHER, TEACHER_PASSWORD)
            teacherIds[teacher.name] = teacherId
            // Ready-made profile (school and avatar)
            val avatar = ProgressManager.AVATARS[teacherIds.size % ProgressManager.AVATARS.size]
            ProgressManager.saveProfileFor(context, emailFor(teacher.name), teacher.name, ProgressManager.FORMS.first(), SCHOOL, avatar)
            for (className in teacher.classNames) {
                val values = ContentValues()
                values.put("teacher_id", teacherId)
                values.put("name", className)
                values.put("created_at", System.currentTimeMillis())
                classIds[className] = db.insert(DatabaseHelper.TABLE_CLASSES, null, values)
            }
        }

        // Students: enrolled in every class for their homeroom
        students.forEachIndexed { i, (name, homeroom) ->
            val studentId = addUser(db, name, Roles.STUDENT, STUDENT_PASSWORD)
            for (teacher in teachers) {
                if (homeroom in teacher.homerooms) enrol(db, classIds.getValue("${teacher.subject} $homeroom"), studentId)
            }

            // Ready-made profile, so the student goes straight to Home
            val form = "Year " + homeroom.take(2)
            val avatar = ProgressManager.AVATARS[i % ProgressManager.AVATARS.size]
            ProgressManager.saveProfileFor(context, emailFor(name), name, form, SCHOOL, avatar)
        }

        // Teacher lessons and their quizzes
        for (lesson in lessons) {
            val values = ContentValues()
            values.put("lesson_id", lesson.id)
            values.put("subject_id", lesson.subjectId)
            values.put("title", lesson.title)
            values.put("summary", lesson.summary)
            values.put("content", Flashcard.toContent(lesson.cards))
            values.put("key_points", lesson.keyPoints.joinToString("\n"))
            values.put("image_name", lesson.image)
            values.put("created_by", teacherIds.getValue(lesson.teacher))
            val classId = lesson.onlyClass?.let { classIds.getValue(it) }
            if (classId == null) values.putNull("class_id") else values.put("class_id", classId)
            values.put("updated_at", System.currentTimeMillis())
            db.insert(DatabaseHelper.TABLE_LESSONS, null, values)

            for (question in lesson.questions) {
                val q = ContentValues()
                q.put("lesson_id", lesson.id)
                q.put("question", question.text)
                q.put("option_a", question.options[0])
                q.put("option_b", question.options[1])
                q.put("option_c", question.options[2])
                q.put("option_d", question.options[3])
                q.put("answer_index", question.answerIndex)
                q.put("explanation", question.explanation)
                db.insert(DatabaseHelper.TABLE_EXERCISES, null, q)
            }
        }

        // Sample progress, requests and messages
        DemoActivity.addTo(db, context)
    }

    private fun addUser(db: SQLiteDatabase, name: String, role: String, password: String): Long {
        val values = ContentValues()
        values.put("name", name)
        values.put("email", emailFor(name))
        values.put("password", PasswordHasher.newHash(password))
        values.put("role", role)
        values.put("created_at", System.currentTimeMillis())
        return db.insert(DatabaseHelper.TABLE_USERS, null, values)
    }

    private fun enrol(db: SQLiteDatabase, classId: Long, studentId: Long) {
        val values = ContentValues()
        values.put("class_id", classId)
        values.put("student_id", studentId)
        values.put("enrolled_at", System.currentTimeMillis())
        db.insert(DatabaseHelper.TABLE_ENROLLMENTS, null, values)
    }
}
