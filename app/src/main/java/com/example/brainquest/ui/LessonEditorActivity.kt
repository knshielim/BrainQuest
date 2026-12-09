package com.example.brainquest.ui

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
import com.example.brainquest.R
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.Flashcard
import com.example.brainquest.data.LearningRepository
import com.example.brainquest.data.Lesson
import com.example.brainquest.data.Question
import com.example.brainquest.data.Roles
import com.example.brainquest.data.SchoolClass
import com.example.brainquest.databinding.ActivityLessonEditorBinding
import com.example.brainquest.databinding.ItemEditFlashcardBinding
import com.example.brainquest.databinding.ItemEditQuestionBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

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

    // Boxes on screen
    private val cardBoxes = arrayListOf<ItemEditFlashcardBinding>()
    private val questionBoxes = arrayListOf<QuestionBox>()

    // Question box (exerciseId is null for a new question)
    private class QuestionBox(val exerciseId: Long?, val box: ItemEditQuestionBinding)

    private val answerButtons = listOf(R.id.radioA, R.id.radioB, R.id.radioC, R.id.radioD)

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

        if (current != null) fillForm(current) else addCardBox(null)
        showMode()

        // Buttons
        binding.buttonAddFlashcard.setOnClickListener { addCardBox(null, focus = true) }
        binding.buttonAddQuestion.setOnClickListener { addQuestionBox(null, null, focus = true) }
        binding.buttonSaveLesson.setOnClickListener { saveLesson() }
        binding.buttonDeleteLesson.setOnClickListener { confirmDelete() }

        // Tabs: Details, Flashcards, Quiz
        binding.tabEditor.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = showTab(tab.position)
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })
    }

    // Show one tab
    private fun showTab(position: Int) {
        binding.tabDetails.visibility = if (position == TAB_DETAILS) View.VISIBLE else View.GONE
        binding.tabFlashcards.visibility = if (position == TAB_FLASHCARDS) View.VISIBLE else View.GONE
        binding.tabQuiz.visibility = if (position == TAB_QUIZ) View.VISIBLE else View.GONE
        binding.scrollEditor.scrollTo(0, 0)
    }

    // Open a tab (e.g. the one with an error)
    private fun selectTab(position: Int) {
        binding.tabEditor.getTabAt(position)?.select()
    }

    // Add a flashcard box
    private fun addCardBox(card: Flashcard?, focus: Boolean = false) {
        val box = ItemEditFlashcardBinding.inflate(layoutInflater, binding.containerFlashcards, false)
        box.root.isSaveFromParentEnabled = false // Boxes are rebuilt from the database
        if (card != null) {
            box.editHeading.setText(card.heading)
            box.editCardText.setText(card.text)
        }
        box.buttonRemoveCard.setOnClickListener {
            binding.containerFlashcards.removeView(box.root)
            cardBoxes.remove(box)
            numberBoxes()
        }
        binding.containerFlashcards.addView(box.root)
        cardBoxes.add(box)
        numberBoxes()
        if (focus) box.editHeading.requestFocus()
    }

    // Add a question box
    private fun addQuestionBox(exerciseId: Long?, question: Question?, focus: Boolean = false) {
        val box = ItemEditQuestionBinding.inflate(layoutInflater, binding.containerQuestions, false)
        box.root.isSaveFromParentEnabled = false // Boxes are rebuilt from the database
        if (question != null) {
            box.editQuestion.setText(question.text)
            box.editOptionA.setText(question.options[0])
            box.editOptionB.setText(question.options[1])
            box.editOptionC.setText(question.options[2])
            box.editOptionD.setText(question.options[3])
            box.radioAnswer.check(answerButtons[question.answerIndex])
            box.editExplanation.setText(question.explanation)
        }
        val item = QuestionBox(exerciseId, box)
        box.buttonRemoveQuestion.setOnClickListener {
            binding.containerQuestions.removeView(box.root)
            questionBoxes.remove(item)
            numberBoxes()
        }
        binding.containerQuestions.addView(box.root)
        questionBoxes.add(item)
        numberBoxes()
        if (focus) box.editQuestion.requestFocus()
    }

    // Box numbers
    private fun numberBoxes() {
        for (i in cardBoxes.indices) {
            cardBoxes[i].textCardNumber.text = getString(R.string.flashcard_number, i + 1)
        }
        for (i in questionBoxes.indices) {
            questionBoxes[i].box.textQuestionNumber.text = getString(R.string.question_number, i + 1)
        }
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
        Flashcard.fromContent(current.content).forEach { addCardBox(it) }
        if (cardBoxes.isEmpty()) addCardBox(null)
        db.getExercises(current.id).forEach { addQuestionBox(it.id, it.toQuestion()) }
        binding.editKeyPoints.setText(current.keyPoints.joinToString("\n"))
    }

    // Mode
    private fun showMode() {
        val editing = lesson != null
        supportActionBar?.title = getString(if (editing) R.string.title_edit_lesson else R.string.title_add_lesson)
        supportActionBar?.subtitle = lesson?.let { "by ${it.authorName}" }
        binding.buttonDeleteLesson.visibility = if (editing) View.VISIBLE else View.GONE
    }

    // Required box
    private fun required(input: TextInputLayout, edit: TextInputEditText): String? {
        val text = edit.text?.toString()?.trim().orEmpty()
        input.error = if (text.isEmpty()) getString(R.string.error_required) else null
        return text.ifEmpty { null }
    }

    // Read the flashcard boxes (null = a box is not filled in)
    private fun readCards(): List<Flashcard>? {
        val cards = arrayListOf<Flashcard>()
        var ok = true
        for (box in cardBoxes) {
            val heading = box.editHeading.text?.toString()?.trim().orEmpty()
            val text = box.editCardText.text?.toString()?.trim().orEmpty()
            box.inputCardText.error = null
            if (heading.isEmpty() && text.isEmpty()) continue // Empty box: skipped
            if (text.isEmpty()) {
                box.inputCardText.error = getString(R.string.error_required)
                ok = false
            } else {
                cards.add(Flashcard(heading, text))
            }
        }
        return if (ok) cards else null
    }

    // Read the question boxes (null = a box is not filled in)
    private fun readQuestions(): List<Pair<Long?, Question>>? {
        val questions = arrayListOf<Pair<Long?, Question>>()
        var ok = true
        for (item in questionBoxes) {
            val box = item.box
            val edits = listOf(box.editQuestion, box.editOptionA, box.editOptionB, box.editOptionC, box.editOptionD)
            if (edits.all { it.text.isNullOrBlank() } && box.editExplanation.text.isNullOrBlank()) continue // Empty box: skipped
            val question = required(box.inputQuestion, box.editQuestion)
            val a = required(box.inputOptionA, box.editOptionA)
            val b = required(box.inputOptionB, box.editOptionB)
            val c = required(box.inputOptionC, box.editOptionC)
            val d = required(box.inputOptionD, box.editOptionD)
            if (question == null || a == null || b == null || c == null || d == null) {
                ok = false
                continue
            }
            val answerIndex = answerButtons.indexOf(box.radioAnswer.checkedRadioButtonId).coerceAtLeast(0)
            val explanation = box.editExplanation.text?.toString()?.trim().orEmpty()
            questions.add(item.exerciseId to Question(question, listOf(a, b, c, d), answerIndex, explanation))
        }
        return if (ok) questions else null
    }

    // Save lesson, flashcards and questions
    private fun saveLesson() {
        val title = binding.editTitle.text?.toString()?.trim().orEmpty()
        val summary = binding.editSummary.text?.toString()?.trim().orEmpty()
        val keyPoints = binding.editKeyPoints.text?.toString().orEmpty()
            .split("\n").map { it.trim() }.filter { it.isNotEmpty() }

        binding.inputTitle.error = if (title.isEmpty()) getString(R.string.error_required) else null
        val cards = readCards()
        val questions = readQuestions()
        if (title.isEmpty() || cards == null || questions == null) {
            // Open the tab with the problem
            selectTab(if (title.isEmpty()) TAB_DETAILS else if (cards == null) TAB_FLASHCARDS else TAB_QUIZ)
            Toast.makeText(this, R.string.error_fill_boxes, Toast.LENGTH_SHORT).show()
            return
        }
        if (cards.isEmpty()) {
            selectTab(TAB_FLASHCARDS)
            Toast.makeText(this, R.string.error_no_flashcards, Toast.LENGTH_SHORT).show()
            return
        }
        val content = Flashcard.toContent(cards)

        val subjectId = LearningRepository.subjects[binding.spinnerSubject.selectedItemPosition].id
        val upload = uploadedPath
        val imageName = if (upload != null) Lesson.UPLOAD_PREFIX + upload else pictureName
        val classId = selectedClassId()
        val current = lesson

        val lessonId: String
        if (current == null) {
            // Add lesson
            val newLesson = Lesson(
                id = "lesson_" + System.currentTimeMillis(),
                subjectId = subjectId, title = title, summary = summary, content = content,
                keyPoints = keyPoints, imageRes = 0, createdBy = auth.currentUserId, classId = classId
            )
            if (!db.addLesson(newLesson, imageName, auth.currentUserId)) return
            lessonId = newLesson.id
        } else {
            // Update lesson
            val updated = current.copy(
                subjectId = subjectId, title = title, summary = summary, content = content,
                keyPoints = keyPoints, classId = classId
            )
            if (!db.updateLesson(updated, imageName)) return
            lessonId = current.id
        }

        // Questions: delete removed boxes, update old ones, add new ones
        val kept = questions.mapNotNull { it.first }
        db.getExercises(lessonId).filter { it.id !in kept }.forEach { db.deleteExercise(it.id) }
        for ((exerciseId, question) in questions) {
            if (exerciseId == null) db.addExercise(lessonId, question) else db.updateExercise(exerciseId, question)
        }

        Toast.makeText(this, if (current == null) R.string.lesson_added else R.string.lesson_saved, Toast.LENGTH_SHORT).show()
        finish()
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

    companion object {
        private const val TAB_DETAILS = 0
        private const val TAB_FLASHCARDS = 1
        private const val TAB_QUIZ = 2
    }
}
