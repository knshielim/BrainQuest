package com.example.brainquest.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.brainquest.R

object Extras {
    const val SUBJECT_ID = "extra_subject_id"
    const val LESSON_ID = "extra_lesson_id"
    const val FIRST_RUN = "extra_fpackage com.example.brainquest.ui\n" +
            "\n" +
            "import android.content.ActivityNotFoundException\n" +
            "import android.content.Context\n" +
            "import android.content.Intent\n" +
            "import android.net.Uri\n" +
            "import android.widget.Toast\n" +
            "import com.example.brainquest.R\n" +
            "\n" +
            "// Intent keys\n" +
            "object Extras {\n" +
            "    const val SUBJECT_ID = \"extra_subject_id\"\n" +
            "    const val LESSON_ID = \"extra_lesson_id\"\n" +
            "    const val EXERCISE_ID = \"extra_exercise_id\"\n" +
            "    const val ADMIN_MODE = \"extra_admin_mode\"\n" +
            "    const val CLASS_ID = \"extra_class_id\"\n" +
            "    const val STUDENT_ID = \"extra_student_id\"\n" +
            "    const val FIRST_RUN = \"extra_first_run\"\n" +
            "    const val CORRECT = \"extra_correct\"\n" +
            "    const val TOTAL = \"extra_total\"\n" +
            "    const val POINTS = \"extra_points\"\n" +
            "    const val BEST_STREAK = \"extra_best_streak\"\n" +
            "}\n" +
            "\n" +
            "// Implicit intent: open website\n" +
            "fun Context.openUrl(url: String) {\n" +
            "    val implicitIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))\n" +
            "    try {\n" +
            "        startActivity(implicitIntent)\n" +
            "    } catch (e: ActivityNotFoundException) {\n" +
            "        Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show()\n" +
            "    }\n" +
            "}\n" +
            "\n" +
            "// Implicit intent: share\n" +
            "fun Context.shareText(subject: String, text: String) {\n" +
            "    val implicitIntent = Intent(Intent.ACTION_SEND).apply {\n" +
            "        type = \"text/plain\"\n" +
            "        putExtra(Intent.EXTRA_SUBJECT, subject)\n" +
            "        putExtra(Intent.EXTRA_TEXT, text)\n" +
            "    }\n" +
            "    startActivity(Intent.createChooser(implicitIntent, \"Share via\"))\n" +
            "}\n" +
            "\n" +
            "// Implicit intent: e-mail\n" +
            "fun Context.sendEmail(address: String, subject: String, body: String) {\n" +
            "    val implicitIntent = Intent(Intent.ACTION_SENDTO).apply {\n" +
            "        data = Uri.parse(\"mailto:\")\n" +
            "        putExtra(Intent.EXTRA_EMAIL, arrayOf(address))\n" +
            "        putExtra(Intent.EXTRA_SUBJECT, subject)\n" +
            "        putExtra(Intent.EXTRA_TEXT, body)\n" +
            "    }\n" +
            "    try {\n" +
            "        startActivity(implicitIntent)\n" +
            "    } catch (e: ActivityNotFoundException) {\n" +
            "        Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show()\n" +
            "    }\n" +
            "}\n" +
            "\n" +
            "// Stars text\n" +
            "fun starText(stars: Int): String = \"★\".repeat(stars) + \"☆\".repeat(3 - stars)\nirst_run"
    const val CORRECT = "extra_correct"
    const val TOTAL = "extra_total"
    const val POINTS = "extra_points"
    const val BEST_STREAK = "extra_best_streak"
}

// Implicit intent
fun Context.openUrl(url: String) {
    val implicitIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        startActivity(implicitIntent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show()
    }
}

// Implicit intent
fun Context.shareText(subject: String, text: String) {
    val implicitIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(implicitIntent, "Share via"))
}

// Implicit intent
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
