package com.example.brainquest.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.brainquest.R
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.databinding.DialogMessageBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.brainquest.data.Lesson
import com.example.brainquest.data.RequestStatus
import java.io.File

// Intent keys
object Extras {
    const val SUBJECT_ID = "extra_subject_id"
    const val LESSON_ID = "extra_lesson_id"
    const val EXERCISE_ID = "extra_exercise_id"
    const val ADMIN_MODE = "extra_admin_mode"
    const val CLASS_ID = "extra_class_id"
    const val STUDENT_ID = "extra_student_id"
    const val TEACHER_ID = "extra_teacher_id"
    const val FIRST_RUN = "extra_first_run"
    const val CORRECT = "extra_correct"
    const val TOTAL = "extra_total"
    const val POINTS = "extra_points"
    const val BEST_STREAK = "extra_best_streak"
}

// Implicit intent: open website
fun Context.openUrl(url: String) {
    val implicitIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        startActivity(implicitIntent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show()
    }
}

// Implicit intent: share
fun Context.shareText(subject: String, text: String) {
    val implicitIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(implicitIntent, "Share via"))
}

// Implicit intent: e-mail
fun Context.sendEmail(address: String, subject: String, body: String) {
    val implicitIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    try {
        startActivity(implicitIntent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show()
    }
}

// Stars text
fun starText(stars: Int): String = "★".repeat(stars) + "☆".repeat(3 - stars)

// Lesson picture (built-in or uploaded)
fun ImageView.showLessonImage(lesson: Lesson) {
    if (lesson.isUploadedImage) {
        val bitmap = loadSmallBitmap(lesson.uploadedImagePath)
        if (bitmap != null) {
            setImageBitmap(bitmap)
            return
        }
    }
    setImageResource(lesson.imageRes)
}

// Load an uploaded picture at a small size
fun loadSmallBitmap(path: String, maxSize: Int = 1024): Bitmap? {
    if (!File(path).exists()) return null
    val options = BitmapFactory.Options()
    options.inJustDecodeBounds = true
    BitmapFactory.decodeFile(path, options)
    var sample = 1
    while (options.outWidth / sample > maxSize || options.outHeight / sample > maxSize) sample *= 2
    options.inJustDecodeBounds = false
    options.inSampleSize = sample
    return BitmapFactory.decodeFile(path, options)
}

// Save a picked picture into the app's own storage, returns its path
fun Context.saveLessonImage(uri: Uri): String? {
    return try {
        val folder = File(filesDir, "lesson_images")
        folder.mkdirs()
        val original = File(folder, "original_tmp")
        contentResolver.openInputStream(uri)?.use { input ->
            original.outputStream().use { output -> input.copyTo(output) }
        } ?: return null
        val bitmap = loadSmallBitmap(original.path) ?: return null
        original.delete()
        val file = File(folder, "lesson_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        file.path
    } catch (e: Exception) {
        null
    }
}

// Message dialog (ask a teacher, or feedback to the admin)
fun AppCompatActivity.showMessageDialog(title: String, hint: String, lessonId: String?, recipientId: Long?) {
    val dialog = DialogMessageBinding.inflate(layoutInflater)
    dialog.textMessageHint.text = hint
    MaterialAlertDialogBuilder(this)
        .setTitle(title)
        .setView(dialog.root)
        .setNegativeButton(R.string.cancel, null)
        .setPositiveButton(R.string.send) { _, _ ->
            val body = dialog.editMessage.text?.toString()?.trim().orEmpty()
            val sender = AuthManager(this).currentUserId
            if (body.isEmpty() || sender == null) {
                Toast.makeText(this, R.string.error_required, Toast.LENGTH_SHORT).show()
            } else if (DatabaseHelper(this).addMessage(sender, lessonId, recipientId, body)) {
                Toast.makeText(this, R.string.message_sent, Toast.LENGTH_SHORT).show()
            }
        }
        .show()
}

// Locked lesson: request access from the teacher
fun AppCompatActivity.showLockedLessonDialog(lesson: Lesson, onClose: () -> Unit) {
    val db = DatabaseHelper(this)
    val studentId = AuthManager(this).currentUserId
    val builder = MaterialAlertDialogBuilder(this).setTitle(lesson.title)
    when (lesson.requestStatus) {
        RequestStatus.PENDING -> builder
            .setMessage("Your request has been sent. ${lesson.authorName} will let you in after approving it.")
            .setPositiveButton(R.string.close, null)
        RequestStatus.DECLINED -> builder
            .setMessage("${lesson.authorName} declined your request. You can ask again.")
            .setNegativeButton(R.string.close, null)
            .setPositiveButton(R.string.request_access) { _, _ ->
                if (studentId != null && db.requestAccess(lesson.id, studentId)) {
                    Toast.makeText(this, R.string.request_sent, Toast.LENGTH_SHORT).show()
                }
            }
        else -> builder
            .setMessage("This lesson is for ${lesson.authorName}'s class. Ask ${lesson.authorName} for access?")
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.request_access) { _, _ ->
                if (studentId != null && db.requestAccess(lesson.id, studentId)) {
                    Toast.makeText(this, R.string.request_sent, Toast.LENGTH_SHORT).show()
                }
            }
    }
    builder.setOnDismissListener { onClose() }.show()
}
