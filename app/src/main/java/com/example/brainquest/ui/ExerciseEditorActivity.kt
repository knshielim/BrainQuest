package com.example.brainquest.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.brainquest.R
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.Exercise
import com.example.brainquest.data.Lesson
import com.example.brainquest.data.Question
import com.example.brainquest.databinding.ActivityExerciseEditorBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

// Exercise editor
class ExerciseEditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExerciseEditorBinding
    private lateinit var db: DatabaseHelper
    private lateinit var lesson: Lesson
    private var exercise: Exercise? = null

    private val answerButtons = listOf(R.id.radioA, R.id.radioB, R.id.radioC, R.id.radioD)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityExerciseEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Keyboard space
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = DatabaseHelper(this)
        val found = db.getLesson(intent.getStringExtra(Extras.LESSON_ID))
        if (found == null) {
            finish()
            return
        }
        lesson = found
        val exerciseId = intent.getLongExtra(Extras.EXERCISE_ID, -1L)
        exercise = if (exerciseId == -1L) null else db.getExercise(exerciseId)

        // App bar
        setSupportActionBar(binding.appBarMain.toolbar)
        supportActionBar?.title = getString(if (exercise == null) R.string.title_add_exercise else R.string.title_edit_exercise)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.textLessonName.text = "For: ${lesson.title}"

        // Fill form
        exercise?.let { current ->
            binding.editQuestion.setText(current.question)
            binding.editOptionA.setText(current.options[0])
            binding.editOptionB.setText(current.options[1])
            binding.editOptionC.setText(current.options[2])
            binding.editOptionD.setText(current.options[3])
            binding.radioAnswer.check(answerButtons[current.answerIndex])
            binding.editExplanation.setText(current.explanation)
            binding.buttonDeleteExercise.visibility = View.VISIBLE
        }

        // Buttons
        binding.buttonSaveExercise.setOnClickListener { saveExercise() }
        binding.buttonDeleteExercise.setOnClickListener { confirmDelete() }
    }

    // Required box
    private fun required(input: TextInputLayout, edit: TextInputEditText): String? {
        val text = edit.text?.toString()?.trim().orEmpty()
        input.error = if (text.isEmpty()) getString(R.string.error_required) else null
        return text.ifEmpty { null }
    }

    // Save
    private fun saveExercise() {
        val question = required(binding.inputQuestion, binding.editQuestion)
        val a = required(binding.inputOptionA, binding.editOptionA)
        val b = required(binding.inputOptionB, binding.editOptionB)
        val c = required(binding.inputOptionC, binding.editOptionC)
        val d = required(binding.inputOptionD, binding.editOptionD)
        if (question == null || a == null || b == null || c == null || d == null) return

        val answerIndex = answerButtons.indexOf(binding.radioAnswer.checkedRadioButtonId).coerceAtLeast(0)
        val explanation = binding.editExplanation.text?.toString()?.trim().orEmpty()
        val newQuestion = Question(question, listOf(a, b, c, d), answerIndex, explanation)

        val current = exercise
        val saved = if (current == null) {
            db.addExercise(lesson.id, newQuestion)  // Add exercise
        } else {
            db.updateExercise(current.id, newQuestion)  // Update exercise
        }
        if (saved) {
            Toast.makeText(this, R.string.exercise_saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    // Delete exercise
    private fun confirmDelete() {
        val current = exercise ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_exercise_title)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                if (db.deleteExercise(current.id)) {
                    Toast.makeText(this, R.string.exercise_deleted, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
