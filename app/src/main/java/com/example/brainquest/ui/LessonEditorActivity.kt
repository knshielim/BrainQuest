package com.example.brainquest.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import com.example.brainquest.data.Roles
import com.example.brainquest.data.SchoolClass
import com.example.brainquest.databinding.ActivityLessonEditorBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Lesson editor
class LessonEditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLessonEditorBinding
    private lateinit var db: DatabaseHelper
    private lateinit var auth: AuthManager
    private var lesson: Lesson? = null

    // Picture: built-in picture name, or an uploaded picture
    private var pictureName = ""
    private var uploadedPath: String? = null

    // Teacher's classes (first choice = all classes)
    private var classes = listOf<SchoolClass>()

    // Pick a picture from the gallery
    private val pickPicture = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val path = saveLessonImage(uri)
            if (path == null) {
                Toast.makeText(this, R.string.picture_failed, Toast.LENGTH_SHORT).show()
            } else {
                uploadedPath = path
                showPicture()
                Toast.makeText(this, R.string.picture_uploaded, Toast.LENGTH_SHORT).show()
            }
        }
    }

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
        setUpClassSpinner()

        // Upload button
        binding.buttonUploadPicture.setOnClickListener {
            pickPicture.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        // RecyclerView
        recyclerView = findViewById(R.id.recyclerExercises)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(false) // Not fixed (inside scroll)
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
                // Default picture: the subject's picture
                if (uploadedPath == null && (lesson == null || lesson?.subjectId != LearningRepository.subjects[position].id)) {
                    pictureName = subjectPicture(position)
                }
                showPicture()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    // Subject's picture
    private fun subjectPicture(position: Int): String {
        val res = LearningRepository.subjects[position].lessons.firstOrNull()?.imageRes ?: return ""
        return resources.getResourceEntryName(res)
    }

    // Show the picture
    private fun showPicture() {
        val upload = uploadedPath
        if (upload != null) {
            binding.imagePreview.setImageBitmap(loadSmallBitmap(upload))
            binding.textPictureHint.setText(R.string.picture_own)
        } else {
            binding.imagePreview.setImageResource(db.imageFor(pictureName))
            binding.textPictureHint.setText(R.string.picture_hint)
        }
    }

    // Class dropdown (teachers only)
    private fun setUpClassSpinner() {
        val user = auth.currentUser
        val teacherId = if (user?.role == Roles.TEACHER) user.id else lesson?.takeIf { it.authorRole == Roles.TEACHER }?.createdBy
        if (teacherId == null) return
        classes = db.getClasses(teacherId)
        val names = listOf(getString(R.string.all_my_classes)) + classes.map { it.name }
        binding.spinnerClass.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
        binding.sectionClass.visibility = View.VISIBLE
    }

    private fun selectedClassId(): Long? {
        if (binding.sectionClass.visibility != View.VISIBLE) return lesson?.classId
        val position = binding.spinnerClass.selectedItemPosition
        return if (position <= 0) null else classes[position - 1].id
    }

    // Fill form
    private fun fillForm(current: Lesson) {
        val subjectIndex = LearningRepository.subjects.indexOfFirst { it.id == current.subjectId }
        if (subjectIndex >= 0) binding.spinnerSubject.setSelection(subjectIndex)
        if (current.isUploadedImage) {
            uploadedPath = current.uploadedImagePath
        } else {
            pictureName = current.imageName
        }
        showPicture()
        val classIndex = classes.indexOfFirst { it.id == current.classId }
        if (classIndex >= 0) binding.spinnerClass.setSelection(classIndex + 1)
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
        val upload = uploadedPath
        val imageName = if (upload != null) Lesson.UPLOAD_PREFIX + upload else pictureName
        val classId = selectedClassId()
        val current = lesson

        if (current == null) {
            // Add lesson
            val newLesson = Lesson(
                id = "lesson_" + System.currentTimeMillis(),
                subjectId = subjectId, title = title, summary = summary, content = content,
                keyPoints = keyPoints, imageRes = 0, createdBy = auth.currentUserId, classId = classId
            )
            if (db.addLesson(newLesson, imageName, auth.currentUserId)) {
                Toast.makeText(this, R.string.lesson_added, Toast.LENGTH_LONG).show()
                lesson = db.getLesson(newLesson.id)
                showMode()
                getData()
            }
        } else {
            // Update lesson
            val updated = current.copy(
                subjectId = subjectId, title = title, summary = summary, content = content,
                keyPoints = keyPoints, classId = classId
            )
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
