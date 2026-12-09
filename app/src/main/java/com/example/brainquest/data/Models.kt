package com.example.brainquest.data

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

// Subject
data class Subject(
    val id: String,
    val name: String,
    val description: String,
    @param:ColorRes val colorRes: Int,
    @param:ColorRes val lightColorRes: Int,
    @param:DrawableRes val iconRes: Int,
    val lessons: List<Lesson>
)

// Lesson
data class Lesson(
    val id: String,
    val subjectId: String,
    val title: String,
    val summary: String,
    val content: String,
    val keyPoints: List<String>,
    @param:DrawableRes val imageRes: Int,
    val videoUrl: String = "", // Video link (not used)
    val practice: Question? = null,
    val quiz: List<Question> = emptyList(), // Lesson quiz (built-in lessons)
    val imageName: String = "",
    val createdBy: Long? = null,
    val authorName: String = "BrainQuest",
    val exerciseCount: Int = 0,
    val classId: Long? = null,
    val authorRole: String = "",
    val locked: Boolean = false,
    val requestStatus: String? = null
) {
    // Uploaded picture saved on the phone
    val isUploadedImage: Boolean get() = imageName.startsWith(UPLOAD_PREFIX)
    val uploadedImagePath: String get() = imageName.removePrefix(UPLOAD_PREFIX)

    companion object {
        const val UPLOAD_PREFIX = "file:"
    }
}

// Access request (saved in the access_requests table)
data class AccessRequest(
    val id: Long,
    val lessonId: String,
    val lessonTitle: String,
    val studentId: Long,
    val studentName: String,
    val studentEmail: String,
    val status: String,
    val requestedAt: Long
)

// Request status
object RequestStatus {
    const val PENDING = "Pending"
    const val APPROVED = "Approved"
    const val DECLINED = "Declined"
}

// Message (saved in the messages table)
data class Message(
    val id: Long,
    val senderId: Long,
    val senderName: String,
    val senderEmail: String,
    val lessonId: String?,
    val lessonTitle: String?,
    val recipientId: Long?,
    val body: String,
    val createdAt: Long,
    val isRead: Boolean
)

// User
data class User(
    val id: Long,
    val name: String,
    val email: String,
    val role: String,
    val createdAt: Long
)

// Exercise
data class Exercise(
    val id: Long,
    val lessonId: String,
    val question: String,
    val options: List<String>,
    val answerIndex: Int,
    val explanation: String
) {
    fun toQuestion() = Question(question, options, answerIndex, explanation)
}

// Class (saved in the classes table)
data class SchoolClass(
    val id: Long,
    val teacherId: Long,
    val name: String,
    val createdAt: Long,
    val studentCount: Int = 0
)

// Roles
object Roles {
    const val STUDENT = "Student"
    const val TEACHER = "Teacher"
    const val ADMIN = "Admin"
    val ALL = listOf(STUDENT, TEACHER, ADMIN)
}

// Question
data class Question(
    val text: String,
    val options: List<String>,
    val answerIndex: Int,
    val explanation: String
)

// Badge
data class Badge(
    val id: String,
    val emoji: String,
    @param:DrawableRes val imageRes: Int,
    val title: String,
    val description: String,
    val unlocked: Boolean
)

// Quiz record
data class QuizRecord(
    val subjectId: String,
    val percent: Int,
    val points: Int,
    val stars: Int,
    val timestamp: Long
)

// Flashcard (one box in the lesson editor)
data class Flashcard(val heading: String, val text: String) {

    companion object {
        // Lesson content → flashcards (cards are split by a blank line)
        fun fromContent(content: String): List<Flashcard> =
            content.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }.map { paragraph ->
                val firstLine = paragraph.substringBefore("\n")
                val colon = firstLine.indexOf(':')
                if (colon in 1..45) {
                    val text = (firstLine.substring(colon + 1).trim() + "\n" + paragraph.substringAfter("\n", "")).trim()
                    Flashcard(firstLine.substring(0, colon).trim(), text)
                } else {
                    Flashcard("", paragraph)
                }
            }

        // Flashcards → lesson content
        fun toContent(cards: List<Flashcard>): String =
            cards.joinToString("\n\n") { card ->
                // No blank lines inside one card
                val text = card.text.trim().replace(Regex("\n\\s*\n+"), "\n")
                val heading = card.heading.replace(":", "").trim()
                if (heading.isEmpty()) text else "$heading: $text"
            }
    }
}
