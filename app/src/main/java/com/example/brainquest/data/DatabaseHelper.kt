package com.example.brainquest.data

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.brainquest.R

// SQLite database
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    private val appContext = context.applicationContext

    // Foreign keys
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    // Create tables
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE $TABLE_USERS (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL,
                role TEXT NOT NULL,
                created_at INTEGER NOT NULL)"""
        )
        db.execSQL(
            """CREATE TABLE $TABLE_SUBJECTS (
                subject_id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                description TEXT)"""
        )
        db.execSQL(
            """CREATE TABLE $TABLE_LESSONS (
                lesson_id TEXT PRIMARY KEY,
                subject_id TEXT NOT NULL REFERENCES $TABLE_SUBJECTS(subject_id),
                title TEXT NOT NULL,
                summary TEXT,
                content TEXT NOT NULL,
                key_points TEXT,
                image_name TEXT,
                created_by INTEGER REFERENCES $TABLE_USERS(user_id) ON DELETE SET NULL,
                class_id INTEGER REFERENCES $TABLE_CLASSES(class_id) ON DELETE SET NULL,
                updated_at INTEGER NOT NULL)"""
        )
        db.execSQL(
            """CREATE TABLE $TABLE_EXERCISES (
                exercise_id INTEGER PRIMARY KEY AUTOINCREMENT,
                lesson_id TEXT NOT NULL REFERENCES $TABLE_LESSONS(lesson_id) ON DELETE CASCADE,
                question TEXT NOT NULL,
                option_a TEXT NOT NULL,
                option_b TEXT NOT NULL,
                option_c TEXT NOT NULL,
                option_d TEXT NOT NULL,
                answer_index INTEGER NOT NULL,
                explanation TEXT)"""
        )
        db.execSQL(
            """CREATE TABLE $TABLE_CLASSES (
                class_id INTEGER PRIMARY KEY AUTOINCREMENT,
                teacher_id INTEGER NOT NULL REFERENCES $TABLE_USERS(user_id) ON DELETE CASCADE,
                name TEXT NOT NULL,
                created_at INTEGER NOT NULL)"""
        )
        db.execSQL(
            """CREATE TABLE $TABLE_ENROLLMENTS (
                enrollment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                class_id INTEGER NOT NULL REFERENCES $TABLE_CLASSES(class_id) ON DELETE CASCADE,
                student_id INTEGER NOT NULL REFERENCES $TABLE_USERS(user_id) ON DELETE CASCADE,
                enrolled_at INTEGER NOT NULL,
                UNIQUE(class_id, student_id))"""
        )
        db.execSQL(
            """CREATE TABLE $TABLE_MESSAGES (
                message_id INTEGER PRIMARY KEY AUTOINCREMENT,
                sender_id INTEGER NOT NULL REFERENCES $TABLE_USERS(user_id) ON DELETE CASCADE,
                lesson_id TEXT REFERENCES $TABLE_LESSONS(lesson_id) ON DELETE SET NULL,
                recipient_id INTEGER REFERENCES $TABLE_USERS(user_id) ON DELETE CASCADE,
                body TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                is_read INTEGER NOT NULL DEFAULT 0)"""
        )
        db.execSQL(
            """CREATE TABLE $TABLE_REQUESTS (
                request_id INTEGER PRIMARY KEY AUTOINCREMENT,
                lesson_id TEXT NOT NULL REFERENCES $TABLE_LESSONS(lesson_id) ON DELETE CASCADE,
                student_id INTEGER NOT NULL REFERENCES $TABLE_USERS(user_id) ON DELETE CASCADE,
                status TEXT NOT NULL,
                requested_at INTEGER NOT NULL,
                UNIQUE(lesson_id, student_id))"""
        )
        addStartingData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_REQUESTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MESSAGES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ENROLLMENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CLASSES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXERCISES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LESSONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SUBJECTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // Starting data
    private fun addStartingData(db: SQLiteDatabase) {
        val admin = ContentValues()
        admin.put("name", "BrainQuest Admin")
        admin.put("email", DEFAULT_ADMIN_EMAIL)
        admin.put("password", PasswordHasher.newHash(DEFAULT_ADMIN_PASSWORD))
        admin.put("role", Roles.ADMIN)
        admin.put("created_at", System.currentTimeMillis())
        db.insert(TABLE_USERS, null, admin)

        for (subject in LearningRepository.subjects) {
            val values = ContentValues()
            values.put("subject_id", subject.id)
            values.put("name", subject.name)
            values.put("description", subject.description)
            db.insert(TABLE_SUBJECTS, null, values)

            for (lesson in subject.lessons) {
                db.insert(TABLE_LESSONS, null, lessonValues(lesson, appContext.resources.getResourceEntryName(lesson.imageRes), null))
                lesson.practice?.let { question ->
                    db.insert(TABLE_EXERCISES, null, exerciseValues(lesson.id, question))
                }
            }
        }
    }

    // Users
    // Add user
    fun addUser(name: String, email: String, passwordHash: String, role: String): Long {
        val values = ContentValues()
        values.put("name", name)
        values.put("email", email)
        values.put("password", passwordHash)
        values.put("role", role)
        values.put("created_at", System.currentTimeMillis())
        return writableDatabase.insert(TABLE_USERS, null, values)
    }

    // List users
    fun getAllUsers(): ArrayList<User> {
        val list = arrayListOf<User>()
        readableDatabase.rawQuery("SELECT * FROM $TABLE_USERS ORDER BY role, name", null).use { cursor ->
            while (cursor.moveToNext()) list.add(cursor.toUser())
        }
        return list
    }

    fun getUser(id: Long): User? =
        readableDatabase.rawQuery("SELECT * FROM $TABLE_USERS WHERE user_id = ?", arrayOf(id.toString())).use { cursor ->
            if (cursor.moveToFirst()) cursor.toUser() else null
        }

    fun getUserByEmail(email: String): User? =
        readableDatabase.rawQuery("SELECT * FROM $TABLE_USERS WHERE email = ?", arrayOf(email)).use { cursor ->
            if (cursor.moveToFirst()) cursor.toUser() else null
        }

    fun getPasswordHash(email: String): String? =
        readableDatabase.rawQuery("SELECT password FROM $TABLE_USERS WHERE email = ?", arrayOf(email)).use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }

    // Update user
    fun updateUser(id: Long, name: String, role: String): Boolean {
        val values = ContentValues()
        values.put("name", name)
        values.put("role", role)
        return writableDatabase.update(TABLE_USERS, values, "user_id = ?", arrayOf(id.toString())) > 0
    }

    // Delete user
    fun deleteUser(id: Long): Boolean =
        writableDatabase.delete(TABLE_USERS, "user_id = ?", arrayOf(id.toString())) > 0

    fun countUsers(role: String? = null): Int {
        val sql = if (role == null) "SELECT COUNT(*) FROM $TABLE_USERS" else "SELECT COUNT(*) FROM $TABLE_USERS WHERE role = ?"
        val args = if (role == null) null else arrayOf(role)
        return readableDatabase.rawQuery(sql, args).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else 0 }
    }

    // Lessons
    // Add lesson
    fun addLesson(lesson: Lesson, imageName: String, userId: Long?): Boolean =
        writableDatabase.insert(TABLE_LESSONS, null, lessonValues(lesson, imageName, userId)) != -1L

    // Update lesson
    fun updateLesson(lesson: Lesson, imageName: String): Boolean {
        val values = lessonValues(lesson, imageName, lesson.createdBy)
        values.remove("lesson_id")
        return writableDatabase.update(TABLE_LESSONS, values, "lesson_id = ?", arrayOf(lesson.id)) > 0
    }

    // Delete lesson
    fun deleteLesson(id: String): Boolean =
        writableDatabase.delete(TABLE_LESSONS, "lesson_id = ?", arrayOf(id)) > 0

    // Who can see a lesson:
    // everyone sees BrainQuest and admin lessons; teachers see their own;
    // students see their own and their teachers' lessons (only for the class it is set to)
    private fun visibleWhere(viewer: User?): Pair<String, List<String>> = when (viewer?.role) {
        null, Roles.ADMIN -> "1 = 1" to emptyList()
        Roles.TEACHER -> "(l.created_by IS NULL OR u.role = 'Admin' OR l.created_by = ?)" to listOf(viewer.id.toString())
        else -> """(l.created_by IS NULL OR u.role = 'Admin' OR l.created_by = ?
            OR (u.role = 'Teacher' AND EXISTS (SELECT 1 FROM $TABLE_ENROLLMENTS e
                JOIN $TABLE_CLASSES c ON e.class_id = c.class_id
                WHERE e.student_id = ? AND c.teacher_id = l.created_by
                AND (l.class_id IS NULL OR l.class_id = c.class_id)))
            OR EXISTS (SELECT 1 FROM $TABLE_REQUESTS r WHERE r.lesson_id = l.lesson_id
                AND r.student_id = ? AND r.status = 'Approved'))""" to
                listOf(viewer.id.toString(), viewer.id.toString(), viewer.id.toString())
    }

    // List lessons
    fun getLessons(subjectId: String? = null, createdBy: Long? = null, viewer: User? = null): ArrayList<Lesson> {
        val where = mutableListOf<String>()
        val args = mutableListOf<String>()
        if (subjectId != null) { where += "l.subject_id = ?"; args += subjectId }
        if (createdBy != null) { where += "l.created_by = ?"; args += createdBy.toString() }
        val visible = visibleWhere(viewer)
        val selectArgs = mutableListOf<String>()
        var extra = ", 0 AS locked, NULL AS request_status"
        if (viewer != null && viewer.role == Roles.STUDENT) {
            // Students also see teachers' lessons they can't open yet (locked)
            where += "(l.created_by IS NULL OR u.role IN ('Admin', 'Teacher') OR l.created_by = ?)"
            args += viewer.id.toString()
            extra = """, CASE WHEN ${visible.first} THEN 0 ELSE 1 END AS locked,
                (SELECT r.status FROM $TABLE_REQUESTS r WHERE r.lesson_id = l.lesson_id AND r.student_id = ?) AS request_status"""
            selectArgs += visible.second
            selectArgs += viewer.id.toString()
        } else {
            where += visible.first
            args += visible.second
        }
        args.addAll(0, selectArgs)
        val sql = """SELECT l.*, u.name AS author_name, u.role AS author_role $extra,
                (SELECT COUNT(*) FROM $TABLE_EXERCISES e WHERE e.lesson_id = l.lesson_id) AS exercise_count
            FROM $TABLE_LESSONS l LEFT JOIN $TABLE_USERS u ON l.created_by = u.user_id
            ${if (where.isEmpty()) "" else "WHERE " + where.joinToString(" AND ")}
            ORDER BY l.subject_id, l.updated_at"""
        val list = arrayListOf<Lesson>()
        readableDatabase.rawQuery(sql, args.toTypedArray()).use { cursor ->
            while (cursor.moveToNext()) list.add(cursor.toLesson())
        }
        return list
    }

    // Get lesson
    fun getLesson(id: String?): Lesson? {
        if (id == null) return null
        val sql = """SELECT l.*, u.name AS author_name, u.role AS author_role,
                (SELECT COUNT(*) FROM $TABLE_EXERCISES e WHERE e.lesson_id = l.lesson_id) AS exercise_count
            FROM $TABLE_LESSONS l LEFT JOIN $TABLE_USERS u ON l.created_by = u.user_id WHERE l.lesson_id = ?"""
        val lesson = readableDatabase.rawQuery(sql, arrayOf(id)).use { cursor ->
            if (cursor.moveToFirst()) cursor.toLesson() else null
        } ?: return null
        return lesson.copy(practice = getExercises(id).firstOrNull()?.toQuestion())
    }

    fun countLessons(subjectId: String? = null, viewer: User? = null): Int = lessonIds(subjectId, viewer).size

    // Can this user open the lesson?
    fun canOpenLesson(lessonId: String, viewer: User?): Boolean {
        val visible = visibleWhere(viewer)
        val sql = """SELECT COUNT(*) FROM $TABLE_LESSONS l LEFT JOIN $TABLE_USERS u ON l.created_by = u.user_id
            WHERE l.lesson_id = ? AND ${visible.first}"""
        return readableDatabase.rawQuery(sql, (listOf(lessonId) + visible.second).toTypedArray()).use { cursor ->
            cursor.moveToFirst() && cursor.getInt(0) > 0
        }
    }

    // Lesson ids a user can see
    fun lessonIds(subjectId: String? = null, viewer: User? = null): Set<String> {
        val visible = visibleWhere(viewer)
        val where = mutableListOf(visible.first)
        val args = visible.second.toMutableList()
        if (subjectId != null) { where += "l.subject_id = ?"; args += subjectId }
        val sql = """SELECT l.lesson_id FROM $TABLE_LESSONS l LEFT JOIN $TABLE_USERS u ON l.created_by = u.user_id
            WHERE ${where.joinToString(" AND ")}"""
        val ids = mutableSetOf<String>()
        readableDatabase.rawQuery(sql, args.toTypedArray()).use { cursor -> while (cursor.moveToNext()) ids += cursor.getString(0) }
        return ids
    }

    // Exercises
    // Add exercise
    fun addExercise(lessonId: String, question: Question): Boolean =
        writableDatabase.insert(TABLE_EXERCISES, null, exerciseValues(lessonId, question)) != -1L

    // Update exercise
    fun updateExercise(id: Long, question: Question): Boolean {
        val values = exerciseValues("", question)
        values.remove("lesson_id")
        return writableDatabase.update(TABLE_EXERCISES, values, "exercise_id = ?", arrayOf(id.toString())) > 0
    }

    // Delete exercise
    fun deleteExercise(id: Long): Boolean =
        writableDatabase.delete(TABLE_EXERCISES, "exercise_id = ?", arrayOf(id.toString())) > 0

    // List exercises
    fun getExercises(lessonId: String): ArrayList<Exercise> {
        val list = arrayListOf<Exercise>()
        readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_EXERCISES WHERE lesson_id = ? ORDER BY exercise_id", arrayOf(lessonId)
        ).use { cursor -> while (cursor.moveToNext()) list.add(cursor.toExercise()) }
        return list
    }

    fun getExercise(id: Long): Exercise? =
        readableDatabase.rawQuery("SELECT * FROM $TABLE_EXERCISES WHERE exercise_id = ?", arrayOf(id.toString())).use { cursor ->
            if (cursor.moveToFirst()) cursor.toExercise() else null
        }

    // Exercises for quiz
    fun getExercisesForSubject(subjectId: String, viewer: User? = null): List<Question> {
        val visible = visibleWhere(viewer)
        val list = arrayListOf<Question>()
        readableDatabase.rawQuery(
            """SELECT e.* FROM $TABLE_EXERCISES e JOIN $TABLE_LESSONS l ON e.lesson_id = l.lesson_id
               LEFT JOIN $TABLE_USERS u ON l.created_by = u.user_id
               WHERE l.subject_id = ? AND ${visible.first}""", (listOf(subjectId) + visible.second).toTypedArray()
        ).use { cursor -> while (cursor.moveToNext()) list.add(cursor.toExercise().toQuestion()) }
        return list
    }

    fun countExercises(): Int =
        readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_EXERCISES", null).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }

    // Classes
    // Add class
    fun addClass(teacherId: Long, name: String): Long {
        val values = ContentValues()
        values.put("teacher_id", teacherId)
        values.put("name", name)
        values.put("created_at", System.currentTimeMillis())
        return writableDatabase.insert(TABLE_CLASSES, null, values)
    }

    // List classes
    fun getClasses(teacherId: Long? = null): ArrayList<SchoolClass> {
        val where = if (teacherId == null) "" else "WHERE c.teacher_id = ?"
        val args = if (teacherId == null) null else arrayOf(teacherId.toString())
        val list = arrayListOf<SchoolClass>()
        readableDatabase.rawQuery(
            """SELECT c.*, (SELECT COUNT(*) FROM $TABLE_ENROLLMENTS e WHERE e.class_id = c.class_id) AS student_count
               FROM $TABLE_CLASSES c $where ORDER BY c.created_at""", args
        ).use { cursor -> while (cursor.moveToNext()) list.add(cursor.toClass()) }
        return list
    }

    fun getClass(id: Long): SchoolClass? =
        readableDatabase.rawQuery(
            """SELECT c.*, (SELECT COUNT(*) FROM $TABLE_ENROLLMENTS e WHERE e.class_id = c.class_id) AS student_count
               FROM $TABLE_CLASSES c WHERE c.class_id = ?""", arrayOf(id.toString())
        ).use { cursor -> if (cursor.moveToFirst()) cursor.toClass() else null }

    // Rename class
    fun renameClass(id: Long, name: String): Boolean {
        val values = ContentValues()
        values.put("name", name)
        return writableDatabase.update(TABLE_CLASSES, values, "class_id = ?", arrayOf(id.toString())) > 0
    }

    // Delete class
    fun deleteClass(id: Long): Boolean =
        writableDatabase.delete(TABLE_CLASSES, "class_id = ?", arrayOf(id.toString())) > 0

    fun countClasses(): Int =
        readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_CLASSES", null).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }

    // Enrolments
    // Enrol student
    fun enrollStudent(classId: Long, studentId: Long): Boolean {
        val values = ContentValues()
        values.put("class_id", classId)
        values.put("student_id", studentId)
        values.put("enrolled_at", System.currentTimeMillis())
        return writableDatabase.insert(TABLE_ENROLLMENTS, null, values) != -1L
    }

    // Remove student
    fun removeStudent(classId: Long, studentId: Long): Boolean =
        writableDatabase.delete(
            TABLE_ENROLLMENTS, "class_id = ? AND student_id = ?", arrayOf(classId.toString(), studentId.toString())
        ) > 0

    // Students in a class
    fun getStudentsInClass(classId: Long): ArrayList<User> {
        val list = arrayListOf<User>()
        readableDatabase.rawQuery(
            """SELECT u.* FROM $TABLE_USERS u JOIN $TABLE_ENROLLMENTS e ON e.student_id = u.user_id
               WHERE e.class_id = ? ORDER BY u.name""", arrayOf(classId.toString())
        ).use { cursor -> while (cursor.moveToNext()) list.add(cursor.toUser()) }
        return list
    }

    // Students not in class
    fun getStudentsNotInClass(classId: Long): ArrayList<User> {
        val list = arrayListOf<User>()
        readableDatabase.rawQuery(
            """SELECT * FROM $TABLE_USERS WHERE role = ? AND user_id NOT IN
               (SELECT student_id FROM $TABLE_ENROLLMENTS WHERE class_id = ?) ORDER BY name""",
            arrayOf(Roles.STUDENT, classId.toString())
        ).use { cursor -> while (cursor.moveToNext()) list.add(cursor.toUser()) }
        return list
    }

    // Student's classes
    fun getClassNamesForStudent(studentId: Long): List<String> {
        val list = arrayListOf<String>()
        readableDatabase.rawQuery(
            """SELECT c.name, u.name FROM $TABLE_ENROLLMENTS e
               JOIN $TABLE_CLASSES c ON e.class_id = c.class_id
               JOIN $TABLE_USERS u ON c.teacher_id = u.user_id
               WHERE e.student_id = ? ORDER BY c.name""", arrayOf(studentId.toString())
        ).use { cursor -> while (cursor.moveToNext()) list.add("${cursor.getString(0)} (${cursor.getString(1)})") }
        return list
    }

    // Access requests
    // Request access (or ask again)
    fun requestAccess(lessonId: String, studentId: Long): Boolean {
        val values = ContentValues()
        values.put("lesson_id", lessonId)
        values.put("student_id", studentId)
        values.put("status", RequestStatus.PENDING)
        values.put("requested_at", System.currentTimeMillis())
        return writableDatabase.insertWithOnConflict(TABLE_REQUESTS, null, values, SQLiteDatabase.CONFLICT_REPLACE) != -1L
    }

    // Requests for a teacher's lessons
    fun getRequestsForTeacher(teacherId: Long): ArrayList<AccessRequest> {
        val list = arrayListOf<AccessRequest>()
        readableDatabase.rawQuery(
            """SELECT r.*, l.title AS lesson_title, u.name AS student_name, u.email AS student_email
               FROM $TABLE_REQUESTS r JOIN $TABLE_LESSONS l ON r.lesson_id = l.lesson_id
               JOIN $TABLE_USERS u ON r.student_id = u.user_id
               WHERE l.created_by = ?
               ORDER BY CASE r.status WHEN 'Pending' THEN 0 ELSE 1 END, r.requested_at DESC""",
            arrayOf(teacherId.toString())
        ).use { cursor -> while (cursor.moveToNext()) list.add(cursor.toRequest()) }
        return list
    }

    // Approve or decline
    fun setRequestStatus(id: Long, status: String): Boolean {
        val values = ContentValues()
        values.put("status", status)
        return writableDatabase.update(TABLE_REQUESTS, values, "request_id = ?", arrayOf(id.toString())) > 0
    }

    fun countPendingRequests(): Int =
        readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_REQUESTS WHERE status = 'Pending'", null).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }

    // Delete request
    fun deleteRequest(id: Long): Boolean =
        writableDatabase.delete(TABLE_REQUESTS, "request_id = ?", arrayOf(id.toString())) > 0

    // Messages
    // Send message (recipient = teacher, or null for admin feedback)
    fun addMessage(senderId: Long, lessonId: String?, recipientId: Long?, body: String): Boolean {
        val values = ContentValues()
        values.put("sender_id", senderId)
        if (lessonId == null) values.putNull("lesson_id") else values.put("lesson_id", lessonId)
        if (recipientId == null) values.putNull("recipient_id") else values.put("recipient_id", recipientId)
        values.put("body", body)
        values.put("created_at", System.currentTimeMillis())
        values.put("is_read", 0)
        return writableDatabase.insert(TABLE_MESSAGES, null, values) != -1L
    }

    // List messages (teacher's questions, or admin feedback when recipientId is null)
    fun getMessages(recipientId: Long?): ArrayList<Message> {
        val where = if (recipientId == null) "m.recipient_id IS NULL" else "m.recipient_id = ?"
        val args = if (recipientId == null) null else arrayOf(recipientId.toString())
        val list = arrayListOf<Message>()
        readableDatabase.rawQuery(
            """SELECT m.*, u.name AS sender_name, u.email AS sender_email, l.title AS lesson_title
               FROM $TABLE_MESSAGES m JOIN $TABLE_USERS u ON m.sender_id = u.user_id
               LEFT JOIN $TABLE_LESSONS l ON m.lesson_id = l.lesson_id
               WHERE $where ORDER BY m.is_read, m.created_at DESC""", args
        ).use { cursor -> while (cursor.moveToNext()) list.add(cursor.toMessage()) }
        return list
    }

    // Mark as read
    fun markMessageRead(id: Long): Boolean {
        val values = ContentValues()
        values.put("is_read", 1)
        return writableDatabase.update(TABLE_MESSAGES, values, "message_id = ?", arrayOf(id.toString())) > 0
    }

    // Delete message
    fun deleteMessage(id: Long): Boolean =
        writableDatabase.delete(TABLE_MESSAGES, "message_id = ?", arrayOf(id.toString())) > 0

    fun countUnread(recipientId: Long?): Int {
        val where = if (recipientId == null) "recipient_id IS NULL" else "recipient_id = ?"
        val args = if (recipientId == null) null else arrayOf(recipientId.toString())
        return readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_MESSAGES WHERE is_read = 0 AND $where", args).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    // Helpers
    private fun lessonValues(lesson: Lesson, imageName: String, userId: Long?): ContentValues {
        val values = ContentValues()
        values.put("lesson_id", lesson.id)
        values.put("subject_id", lesson.subjectId)
        values.put("title", lesson.title)
        values.put("summary", lesson.summary)
        values.put("content", lesson.content)
        values.put("key_points", lesson.keyPoints.joinToString("\n"))
        values.put("image_name", imageName)
        if (userId == null) values.putNull("created_by") else values.put("created_by", userId)
        if (lesson.classId == null) values.putNull("class_id") else values.put("class_id", lesson.classId)
        values.put("updated_at", System.currentTimeMillis())
        return values
    }

    private fun exerciseValues(lessonId: String, question: Question): ContentValues {
        val values = ContentValues()
        values.put("lesson_id", lessonId)
        values.put("question", question.text)
        values.put("option_a", question.options[0])
        values.put("option_b", question.options[1])
        values.put("option_c", question.options[2])
        values.put("option_d", question.options[3])
        values.put("answer_index", question.answerIndex)
        values.put("explanation", question.explanation)
        return values
    }

    private fun Cursor.text(column: String): String = getString(getColumnIndexOrThrow(column)) ?: ""

    private fun Cursor.toUser() = User(
        id = getLong(getColumnIndexOrThrow("user_id")),
        name = text("name"),
        email = text("email"),
        role = text("role"),
        createdAt = getLong(getColumnIndexOrThrow("created_at"))
    )

    private fun Cursor.toLesson(): Lesson {
        val imageName = text("image_name")
        val creatorColumn = getColumnIndexOrThrow("created_by")
        val authorColumn = getColumnIndex("author_name")
        val countColumn = getColumnIndex("exercise_count")
        val classColumn = getColumnIndexOrThrow("class_id")
        val roleColumn = getColumnIndex("author_role")
        return Lesson(
            id = text("lesson_id"),
            subjectId = text("subject_id"),
            title = text("title"),
            summary = text("summary"),
            content = text("content"),
            keyPoints = text("key_points").split("\n").map { it.trim() }.filter { it.isNotEmpty() },
            imageRes = imageFor(imageName),
            imageName = imageName,
            createdBy = if (isNull(creatorColumn)) null else getLong(creatorColumn),
            authorName = if (authorColumn < 0 || isNull(authorColumn)) "BrainQuest" else getString(authorColumn),
            exerciseCount = if (countColumn < 0) 0 else getInt(countColumn),
            classId = if (isNull(classColumn)) null else getLong(classColumn),
            authorRole = if (roleColumn < 0 || isNull(roleColumn)) "" else getString(roleColumn),
            locked = getColumnIndex("locked").let { it >= 0 && getInt(it) == 1 },
            requestStatus = getColumnIndex("request_status").let { if (it < 0 || isNull(it)) null else getString(it) }
        )
    }

    private fun Cursor.toClass() = SchoolClass(
        id = getLong(getColumnIndexOrThrow("class_id")),
        teacherId = getLong(getColumnIndexOrThrow("teacher_id")),
        name = text("name"),
        createdAt = getLong(getColumnIndexOrThrow("created_at")),
        studentCount = getColumnIndex("student_count").let { if (it < 0) 0 else getInt(it) }
    )

    private fun Cursor.toRequest() = AccessRequest(
        id = getLong(getColumnIndexOrThrow("request_id")),
        lessonId = text("lesson_id"),
        lessonTitle = text("lesson_title"),
        studentId = getLong(getColumnIndexOrThrow("student_id")),
        studentName = text("student_name"),
        studentEmail = text("student_email"),
        status = text("status"),
        requestedAt = getLong(getColumnIndexOrThrow("requested_at"))
    )

    private fun Cursor.toMessage(): Message {
        val lessonColumn = getColumnIndexOrThrow("lesson_id")
        val recipientColumn = getColumnIndexOrThrow("recipient_id")
        val titleColumn = getColumnIndexOrThrow("lesson_title")
        return Message(
            id = getLong(getColumnIndexOrThrow("message_id")),
            senderId = getLong(getColumnIndexOrThrow("sender_id")),
            senderName = text("sender_name"),
            senderEmail = text("sender_email"),
            lessonId = if (isNull(lessonColumn)) null else getString(lessonColumn),
            lessonTitle = if (isNull(titleColumn)) null else getString(titleColumn),
            recipientId = if (isNull(recipientColumn)) null else getLong(recipientColumn),
            body = text("body"),
            createdAt = getLong(getColumnIndexOrThrow("created_at")),
            isRead = getInt(getColumnIndexOrThrow("is_read")) == 1
        )
    }

    private fun Cursor.toExercise(): Exercise {
        return Exercise(
            id = getLong(getColumnIndexOrThrow("exercise_id")),
            lessonId = text("lesson_id"),
            question = text("question"),
            options = listOf(text("option_a"), text("option_b"), text("option_c"), text("option_d")),
            answerIndex = getInt(getColumnIndexOrThrow("answer_index")),
            explanation = text("explanation")
        )
    }

    // Picture
    @SuppressLint("DiscouragedApi")
    fun imageFor(imageName: String): Int {
        val id = appContext.resources.getIdentifier(imageName, "drawable", appContext.packageName)
        return if (id != 0) id else R.drawable.ill_cambridge
    }

    companion object {
        const val DATABASE_NAME = "brainquest.db"
        const val DATABASE_VERSION = 4
        const val TABLE_USERS = "users"
        const val TABLE_SUBJECTS = "subjects"
        const val TABLE_LESSONS = "lessons"
        const val TABLE_EXERCISES = "exercises"
        const val TABLE_CLASSES = "classes"
        const val TABLE_ENROLLMENTS = "enrollments"
        const val TABLE_MESSAGES = "messages"
        const val TABLE_REQUESTS = "access_requests"

        // Default admin
        const val DEFAULT_ADMIN_EMAIL = "admin@brainquest.com"
        const val DEFAULT_ADMIN_PASSWORD = "admin123"
    }
}
