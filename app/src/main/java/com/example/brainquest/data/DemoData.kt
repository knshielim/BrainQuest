package com.example.brainquest.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase

// Test accounts (added when the database is first made)
object DemoData {

    const val STUDENT_PASSWORD = "student123"
    const val TEACHER_PASSWORD = "teacher123"
    private const val SCHOOL = "BrainQuest Academy"

    // Teacher name and their class
    private val teachers = listOf(
        "Sarah Tan" to "10A",
        "David Lim" to "10B",
        "Rachel Wong" to "11A",
        "Jonathan Halim" to "11B",
        "Grace Santoso" to "Year 11 Science"
    )

    // Student name and class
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

    // E-mail: first.last@brainquest.com
    fun emailFor(name: String): String {
        val parts = name.lowercase().split(" ")
        return parts.first() + "." + parts.last() + "@brainquest.com"
    }

    // Add the test accounts, classes and enrolments
    fun addTo(db: SQLiteDatabase, context: Context) {
        // Teachers and their classes
        val classIds = mutableMapOf<String, Long>()
        for ((name, className) in teachers) {
            val teacherId = addUser(db, name, Roles.TEACHER, TEACHER_PASSWORD)
            val values = ContentValues()
            values.put("teacher_id", teacherId)
            values.put("name", className)
            values.put("created_at", System.currentTimeMillis())
            classIds[className] = db.insert(DatabaseHelper.TABLE_CLASSES, null, values)
        }

        // Students: homeroom class (and Year 11 Science for Year 11)
        students.forEachIndexed { i, (name, className) ->
            val studentId = addUser(db, name, Roles.STUDENT, STUDENT_PASSWORD)
            enrol(db, classIds.getValue(className), studentId)
            if (className.startsWith("11")) enrol(db, classIds.getValue("Year 11 Science"), studentId)

            // Ready-made profile, so the student goes straight to Home
            val form = "Year " + className.take(2)
            val avatar = ProgressManager.AVATARS[i % ProgressManager.AVATARS.size]
            ProgressManager.saveProfileFor(context, emailFor(name), name, form, SCHOOL, avatar)
        }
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
