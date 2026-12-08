package com.example.brainquest.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.adapter.ExerciseAdapter
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.Exercise
import com.example.brainquest.data.LearningRepository
import com.example.brainquest.data.Lesson
import com.example.brainquest.databinding.ActivityLessonEditorBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Lesson editor
class LessonEditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLessonEditorBinding
    private lateinit var db: DatabaseHelper
    private lateinit var auth: AuthManager
    private var lesson: Lesson? = null

    // Pictures
    private lateinit var pictureNames: List<String>

    private lateinit var recyclerView: RecyclerView
    private lateinit var dataList: ArrayList<Exercise>
    private lateinit var exerciseAdapter: ExerciseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLessonEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Keyboard space
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = DatabaseHelper(this)
        auth = AuthManager(this)
        lesson = db.getLesson(intent.getStringExtra(Extras.LESSON_ID))

        // Owner or admin only
        val current = lesson
        if (current != null && !auth.isAdmin && current.createdBy != auth.currentUserId) {
            Toast.makeText(this, "You can only change lessons you made", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // App bar
        setSupportActionBar(binding.appBarMain.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setUpSubjectSpinner()
        setUpPictureSpinner()

        // RecyclerView
        recyclerView = findViewById(R.id.recyclerExercises)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)
        dataList = arrayListOf<Exercise>()
        exerciseAdapter = ExerciseAdapter(dataList) { exercise ->
            // Explicit intent
            val explicitIntent = Intent(this, ExerciseEditorActivity::class.java)
            explicitIntent.putExtra(Extras.LESSON_ID, exercise.lessonId)
            explicitIntent.putExtra(Extras.EXERCISE_ID, exercise.id)
            startActivity(explicitIntent)
        }
        recyclerView.adapter = exerciseAdapter

        if (current != null) fillForm(current)
        showMode()

        // Buttons
        binding.buttonSaveLesson.setOnClickListener { saveLesson() }
        binding.buttonDeleteLesson.setOnClickListener { confirmDelete() }
        binding.buttonAddExercise.setOnClickListener {
            // Explicit intent
            val explicitIntent = Intent(this, ExerciseEditorActivity::class.java)
            explicitIntent.putExtra(Extras.LESSON_ID, lesson?.id)
            startActivity(explicitIntent)
        }
    }

    override fun onResume() {
        super.onResume()
        getData()
    }

    // Subject dropdown
    private fun setUpSubjectSpinner() {
        val names = LearningRepository.subjects.map { it.name }
        binding.spinnerSubject.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
        val startSubject = intent.getStringExtra(Extras.SUBJECT_ID)
        val index = LearningRepository.subjects.indexOfFirst { it.id == startSubject }
        if (index >= 0) binding.spinnerSubject.setSelection(index)

        binding.spinnerSubject.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Default picture
                if (lesson == null) {
                    val firstPicture = LearningRepository.subjects[position].lessons.firstOrNull()?.imageRes
                    if (firstPicture != null) {
                        val pictureIndex = pictureNames.indexOf(resources.getResourceEntryName(firstPicture))
                        if (pictureIndex >= 0) binding.spinnerPicture.setSelection(pictureIndex)
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    // Picture dropdown
    private fun setUpPictureSpinner() {
        pictureNames = LearningRepository.subjects.flatMap { it.lessons }
            .map { resources.getResourceEntryName(it.imageRes) }.distinct()
        val labels = pictureNames.map { name ->
            name.removePrefix("ill_").replace("_", " ").replaceFirstChar { it.uppercase() }
        }
        binding.spinnerPicture.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        binding.spinnerPicture.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                binding.imagePreview.setImageResource(db.imageFor(pictureNames[position]))
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    // Fill form
    private fun fillForm(current: Lesson) {
        val subjectIndex = LearningRepository.subjects.indexOfFirst { it.id == current.subjectId }
        if (subjectIndex >= 0) binding.spinnerSubject.setSelection(subjectIndex)
        val pictureIndex = pictureNames.indexOf(current.imageName)
        if (pictureIndex >= 0) binding.spinnerPicture.setSelection(pictureIndex)
        binding.editTitle.setText(current.title)
        binding.editSummary.setText(current.summary)
        binding.editContent.setText(current.content)
        binding.editKeyPoints.setText(current.keyPoints.joinToString("\n"))
    }

    // Mode
    private fun showMode() {
        val editing = lesson != null
        supportActionBar?.title = getString(if (editing) R.string.title_edit_lesson else R.string.title_add_lesson)
        supportActionBar?.subtitle = lesson?.let { "by ${it.authorName}" }
        binding.buttonDeleteLesson.visibility = if (editing) View.VISIBLE else View.GONE
        binding.sectionExercises.visibility = if (editing) View.VISIBLE else View.GONE
    }

    // Get exercises
    private fun getData() {
        val id = lesson?.id ?: return
        val exercises = db.getExercises(id)
        dataList.clear()
        for (i in exercises.indices) {
            dataList.add(exercises[i])
        }
        exerciseAdapter.notifyDataSetChanged()
        binding.textNoExercises.visibility = if (dataList.isEmpty()) View.VISIBLE else View.GONE
    }

    // Save
    private fun saveLesson() {
        val title = binding.editTitle.text?.toString()?.trim().orEmpty()
        val summary = binding.editSummary.text?.toString()?.trim().orEmpty()
        val content = binding.editContent.text?.toString()?.trim().orEmpty()
        val keyPoints = binding.editKeyPoints.text?.toString().orEmpty()
            .split("\n").map { it.trim() }.filter { it.isNotEmpty() }

        binding.inputTitle.error = if (title.isEmpty()) getString(R.string.error_required) else null
        binding.inputContent.error = if (content.isEmpty()) getString(R.string.error_required) else null
        if (title.isEmpty() || content.isEmpty()) return

        val subjectId = LearningRepository.subjects[binding.spinnerSubject.selectedItemPosition].id
        val imageName = pictureNames[binding.spinnerPicture.selectedItemPosition]
        val current = lesson

        if (current == null) {
            // Add lesson
            val newLesson = Lesson(
                id = "lesson_" + System.currentTimeMillis(),
                subjectId = subjectId, title = title, summary = summary, content = content,
                keyPoints = keyPoints, imageRes = 0, createdBy = auth.currentUserId
            )
            if (db.addLesson(newLesson, imageName, auth.currentUserId)) {
                Toast.makeText(this, R.string.lesson_added, Toast.LENGTH_LONG).show()
                lesson = db.getLesson(newLesson.id)
                showMode()
                getData()
            }
        } else {
            // Update lesson
            val updated = current.copy(subjectId = subjectId, title = title, summary = summary, content = content, keyPoints = keyPoints)
            if (db.updateLesson(updated, imageName)) {
                Toast.makeText(this, R.string.lesson_saved, Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // Delete lesson
    private fun confirmDelete() {
        val current = lesson ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_lesson_title)
            .setMessage(R.string.delete_lesson_msg)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                if (db.deleteLesson(current.id)) {
                    Toast.makeText(this, R.string.lesson_deleted, Toast.LENGTH_SHORT).show()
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
