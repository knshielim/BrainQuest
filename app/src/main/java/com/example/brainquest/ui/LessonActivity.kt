package com.example.brainquest.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.brainquest.R
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.Roles
import com.example.brainquest.data.LearningRepository
import com.example.brainquest.data.Lesson
import com.example.brainquest.data.ProgressManager
import com.example.brainquest.databinding.ActivityLessonBinding
import com.google.android.material.button.MaterialButton

// Lesson
class LessonActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLessonBinding
    private lateinit var progress: ProgressManager
    private lateinit var lesson: Lesson
    private val optionButtons = mutableListOf<MaterialButton>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLessonBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        progress = ProgressManager(this)
        val found = DatabaseHelper(this).getLesson(intent.getStringExtra(Extras.LESSON_ID))
        if (found == null) {
            finish()
            return
        }
        lesson = found
        // Locked: ask the teacher for access
        val db = DatabaseHelper(this)
        if (!db.canOpenLesson(lesson.id, AuthManager(this).currentUser)) {
            showLockedLessonDialog(lesson) { finish() }
            return
        }
        val subject = LearningRepository.subject(lesson.subjectId)

        setSupportActionBar(binding.appBarMain.toolbar)
        supportActionBar?.title = lesson.title
        supportActionBar?.subtitle = subject.name
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.imageLesson.showLessonImage(lesson)
        binding.textTitle.text = lesson.title
        binding.textSummary.text = lesson.summary
        binding.textKeyPoints.text = lesson.keyPoints.joinToString("\n") { "✔  $it" }
        binding.cardKeyPoints.setCardBackgroundColor(ContextCompat.getColor(this, subject.lightColorRes))
        val subjectColor = ContextCompat.getColor(this, subject.colorRes)
        binding.buttonStudy.backgroundTintList = ColorStateList.valueOf(subjectColor)
        binding.buttonTakeQuiz.strokeColor = ColorStateList.valueOf(subjectColor)
        binding.buttonTakeQuiz.setTextColor(subjectColor)
        binding.buttonTakeQuiz.iconTint = ColorStateList.valueOf(subjectColor)
        updateCompletedBadge()

        // Explicit intent
        binding.buttonStudy.setOnClickListener {
            val explicitIntent = Intent(this, FlashcardActivity::class.java)
            explicitIntent.putExtra(Extras.LESSON_ID, lesson.id)
            startActivity(explicitIntent)
        }

        // Explicit intent
        binding.buttonTakeQuiz.setOnClickListener {
            val explicitIntent = Intent(this, QuizActivity::class.java)
            explicitIntent.putExtra(Extras.LESSON_ID, lesson.id)
            startActivity(explicitIntent)
        }

        // No quiz button when the lesson has no questions
        if (DatabaseHelper(this).getExercises(lesson.id).isEmpty()) {
            binding.buttonTakeQuiz.visibility = View.GONE
        }

        setUpPractice()
        setUpContact()
    }

    // Ask the teacher (teacher's lessons) or send feedback to the admin (other lessons)
    private fun setUpContact() {
        val me = AuthManager(this).currentUserId
        if (lesson.createdBy != null && lesson.createdBy == me) {
            binding.buttonContact.visibility = View.GONE
            return
        }
        if (lesson.authorRole == Roles.TEACHER) {
            binding.buttonContact.text = "Ask ${lesson.authorName}"
            binding.buttonContact.setOnClickListener {
                showMessageDialog("Ask ${lesson.authorName}", getString(R.string.ask_teacher_hint), lesson.id, lesson.createdBy)
            }
        } else {
            binding.buttonContact.setOnClickListener {
                showMessageDialog(getString(R.string.send_feedback), getString(R.string.feedback_hint), lesson.id, null)
            }
        }
    }

    private fun updateCompletedBadge() {
        binding.textCompleted.visibility =
            if (progress.isLessonCompleted(lesson.id)) View.VISIBLE else View.GONE
    }

    private fun setUpPractice() {
        val question = lesson.practice
        if (question == null) {
            // No exercise
            binding.cardPractice.visibility = View.GONE
            completeLesson()
            return
        }
        binding.textPracticeQuestion.text = question.text
        question.options.forEachIndexed { index, option ->
            val button = layoutInflater.inflate(R.layout.item_option_button, binding.containerOptions, false) as MaterialButton
            button.text = "${'A' + index}.  $option"
            button.setOnClickListener { checkAnswer(index, button) }
            binding.containerOptions.addView(button)
            optionButtons += button
        }
    }

    private fun checkAnswer(index: Int, button: MaterialButton) {
        val question = lesson.practice ?: return
        if (index == question.answerIndex) {
            styleOption(button, R.color.correct, R.color.correct_light)
            optionButtons.forEach { it.isEnabled = false }
            button.isEnabled = true
            button.isClickable = false
            showFeedback("🎉 Correct! ${question.explanation}", R.color.correct_light)

            completeLesson()
        } else {
            styleOption(button, R.color.wrong, R.color.wrong_light)
            button.isEnabled = false
            showFeedback("❌ Not quite — try again! Hint: read the key points above.", R.color.wrong_light)
        }
    }

    // Complete lesson
    private fun completeLesson() {
        if (progress.markLessonCompleted(lesson.id)) {
            progress.addPoints(ProgressManager.LESSON_POINTS)
            Toast.makeText(this, "Lesson completed! +${ProgressManager.LESSON_POINTS} points", Toast.LENGTH_SHORT).show()
            updateCompletedBadge()
        }
    }

    private fun showFeedback(message: String, backgroundColorRes: Int) {
        binding.textFeedback.text = message
        binding.textFeedback.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, backgroundColorRes))
        binding.textFeedback.visibility = View.VISIBLE
    }

    private fun styleOption(button: MaterialButton, strokeColorRes: Int, fillColorRes: Int) {
        button.strokeColor = ColorStateList.valueOf(ContextCompat.getColor(this, strokeColorRes))
        button.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, fillColorRes))
        button.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
