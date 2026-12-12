package com.example.brainquest.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase

// Sample progress, access requests and messages (for testing and screenshots)
object DemoActivity {

    private const val HOUR = 60 * 60 * 1000L
    private const val DAY = 24 * HOUR

    private fun quiz(subjectId: String, correct: Int, total: Int, daysAgo: Int) =
        DemoQuiz(subjectId, correct, total, correct * 16, System.currentTimeMillis() - daysAgo * DAY - 3 * HOUR)

    fun addTo(db: SQLiteDatabase, context: Context) {
        addProgress(context)
        addRequests(db)
        addMessages(db)
    }

    // Quiz history (oldest first) and completed lessons
    private fun addProgress(context: Context) {
        fun save(name: String, lessons: List<String>, quizzes: List<DemoQuiz>) =
            ProgressManager.saveProgressFor(context, DemoData.emailFor(name), lessons.toSet(), quizzes)

        // Keisha: 80% or more in all 12 subjects (certificate) and every lesson she can open
        save(
            "Keisha Nalani Shielim",
            listOf(
                "math_number", "math_algebra", "bio_cells", "bio_disease", "chem_atoms",
                "chem_reactions", "phy_forces", "phy_space", "cs_data", "cs_algorithms",
                "ict_hardware", "ict_safety", "eng_grammar", "eng_writing", "bus_marketing",
                "bus_finance", "econ_markets", "econ_macro", "geo_tectonics", "geo_population",
                "hist_league", "hist_coldwar", "acc_basics", "acc_analysis", "teacher_bio_breathing",
                "teacher_chem_rates", "teacher_phy_motion", "teacher_phy_thermal", "teacher_math_skills", "teacher_econ_firms",
                "teacher_econ_policy", "teacher_bus_finance", "teacher_bus_people", "teacher_cs_data", "teacher_ict_systems",
                "teacher_eng_reading", "teacher_hist_20th", "teacher_geo_people"
            ),
            listOf(
                quiz("math", 7, 9, 24), quiz("biology", 6, 9, 22), quiz("accounting", 4, 7, 21),
                quiz("chemistry", 6, 7, 19), quiz("english", 7, 10, 18), quiz("physics", 6, 7, 16),
                quiz("cs", 8, 10, 14), quiz("biology", 8, 9, 12), quiz("business", 8, 9, 10),
                quiz("economics", 7, 8, 8), quiz("geography", 6, 7, 7), quiz("history", 7, 8, 5),
                quiz("ict", 5, 5, 4), quiz("english", 9, 10, 3), quiz("accounting", 6, 7, 2),
                quiz("math", 10, 10, 1)
            )
        )
        save(
            "Florence Huang",
            listOf("bio_cells", "teacher_bio_breathing", "eng_grammar", "eng_writing", "bus_marketing", "geo_tectonics"),
            listOf(
                quiz("math", 5, 9, 13), quiz("english", 8, 10, 10), quiz("business", 7, 9, 7),
                quiz("biology", 6, 9, 5), quiz("geography", 5, 7, 3), quiz("english", 9, 10, 1)
            )
        )
        // Classmates
        save(
            "Gregorius Felix Caton Erawan",
            listOf("bio_cells", "phy_forces", "math_number"),
            listOf(quiz("physics", 6, 7, 6), quiz("biology", 5, 9, 3), quiz("math", 7, 9, 2))
        )
        save(
            "Adrian Chua",
            listOf("bio_cells", "teacher_bio_enzymes"),
            listOf(quiz("biology", 7, 9, 5), quiz("ict", 4, 5, 2))
        )
        save(
            "Ivana Nugroho",
            listOf("bio_disease"),
            listOf(quiz("biology", 2, 5, 4))
        )
        addOtherStudents(context)
    }

    // Everyone else: 3 to 7 subjects each, with different scores
    private fun addOtherStudents(context: Context) {
        // Built-in lesson used for each subject, and its number of questions
        val subjects = listOf(
            Triple("math", "math_number", 9),
            Triple("biology", "bio_cells", 9),
            Triple("chemistry", "chem_atoms", 7),
            Triple("physics", "phy_forces", 7),
            Triple("cs", "cs_data", 10),
            Triple("ict", "ict_hardware", 5),
            Triple("english", "eng_grammar", 10),
            Triple("business", "bus_marketing", 9),
            Triple("economics", "econ_markets", 8),
            Triple("geography", "geo_tectonics", 7),
            Triple("history", "hist_league", 7),
            Triple("accounting", "acc_basics", 9)
        )
        val names = listOf(
            "William Laurenz",
            "Beatrice Aurelia Marvelyn",
            "Patrick Oswald Gunawan",
            "Giselle Wijaya",
            "Matthew Alexander Paudianto",
            "Abel Nathanael Hutapea",
            "Ivan Nathanael",
            "Annabelle Kezia Christophorus",
            "Giselle Alia Sentosa",
            "Laura Arista Mariana",
            "Victoria Mahasin",
            "Chiara Bernice Khovin",
            "Maggie Boe",
            "Carlos Daniello",
            "Denzel Tjong",
            "Nicholas Anderson Lie",
            "Filbert Brandon",
            "Scotty Rafael"
        )

        names.forEachIndexed { i, name ->
            val count = 3 + i % 5
            val picked = List(count) { subjects[(i + it * 5) % subjects.size] }
            val quizzes = picked.mapIndexed { j, (subjectId, _, total) ->
                // About 50% to 100%
                val correct = total * (50 + (i * 17 + j * 23) % 51) / 100
                quiz(subjectId, correct, total, count - j)
            }
            ProgressManager.saveProgressFor(
                context, DemoData.emailFor(name), picked.map { it.second }.toSet(), quizzes
            )
        }
    }

    // Access requests for locked lessons
    private fun addRequests(db: SQLiteDatabase) {
        fun request(student: String, lessonId: String, status: String, hoursAgo: Int) {
            val values = ContentValues()
            values.put("lesson_id", lessonId)
            values.put("student_id", userId(db, student))
            values.put("status", status)
            values.put("requested_at", System.currentTimeMillis() - hoursAgo * HOUR)
            db.insert(DatabaseHelper.TABLE_REQUESTS, null, values)
        }

        // Sarah Tan's requests
        request("Keisha Nalani Shielim", "teacher_bio_enzymes", RequestStatus.PENDING, 3)
        request("Florence Huang", "teacher_bio_enzymes", RequestStatus.PENDING, 20)
        request("Adrian Chua", "teacher_bio_enzymes", RequestStatus.APPROVED, 150)
        request("Ivana Nugroho", "teacher_bio_enzymes", RequestStatus.DECLINED, 96)

        // Other teachers, so the students show approved and declined lessons
        request("Keisha Nalani Shielim", "teacher_econ_policy", RequestStatus.APPROVED, 72)
        request("Keisha Nalani Shielim", "teacher_chem_acids", RequestStatus.PENDING, 26)
        request("Florence Huang", "teacher_chem_acids", RequestStatus.DECLINED, 50)
    }

    // Questions to Sarah Tan, and feedback to the admin (no recipient)
    private fun addMessages(db: SQLiteDatabase) {
        val sarah = userId(db, "Sarah Tan")

        fun message(sender: String, lessonId: String?, recipientId: Long?, body: String, hoursAgo: Int, read: Boolean) {
            val values = ContentValues()
            values.put("sender_id", userId(db, sender))
            if (lessonId == null) values.putNull("lesson_id") else values.put("lesson_id", lessonId)
            if (recipientId == null) values.putNull("recipient_id") else values.put("recipient_id", recipientId)
            values.put("body", body)
            values.put("created_at", System.currentTimeMillis() - hoursAgo * HOUR)
            values.put("is_read", if (read) 1 else 0)
            db.insert(DatabaseHelper.TABLE_MESSAGES, null, values)
        }

        message("Keisha Nalani Shielim", "teacher_bio_breathing", sarah,
            "Hi Ms Sarah, why is the wall of the left ventricle thicker than the right one?", 2, false)
        message("Florence Huang", "teacher_bio_breathing", sarah,
            "Ms Sarah, I still mix up active and passive immunity. Could you give one more example of each?", 18, false)
        message("Keisha Nalani Shielim", "bio_cells", sarah,
            "Will food tests be in our next quiz? I want to revise them first.", 74, true)
        message("Adrian Chua", "teacher_bio_enzymes", sarah,
            "Thank you for approving my request, Ms Sarah!", 120, true)

        message("Florence Huang", null, null,
            "Could there be a dark mode? It would help when I study at night.", 5, false)
        message("Sarah Tan", null, null,
            "It would be useful to see a whole class's average score on one screen.", 30, false)
        message("Keisha Nalani Shielim", null, null,
            "I love the badges! Maybe add one for studying several days in a row.", 80, true)
    }

    private fun userId(db: SQLiteDatabase, name: String): Long =
        db.rawQuery(
            "SELECT user_id FROM ${DatabaseHelper.TABLE_USERS} WHERE email = ?", arrayOf(DemoData.emailFor(name))
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }
}

// One sample quiz attempt
class DemoQuiz(val subjectId: String, val correct: Int, val total: Int, val points: Int, val timestamp: Long)
