package com.example.brainquest.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.adapter.HistoryAdapter
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.LearningRepository
import com.example.brainquest.data.ProgressManager
import com.example.brainquest.data.QuizRecord
import com.example.brainquest.data.User
import com.example.brainquest.databinding.ActivityStudentProgressBinding
import com.example.brainquest.databinding.ItemSubjectProgressBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Student progress
class StudentProgressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentProgressBinding
    private lateinit var db: DatabaseHelper
    private lateinit var student: User
    private lateinit var progress: ProgressManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var dataList: ArrayList<QuizRecord>
    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityStudentProgressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = DatabaseHelper(this)
        val found = db.getUser(intent.getLongExtra(Extras.STUDENT_ID, -1L))
        if (found == null) {
            finish()
            return
        }
        student = found
        // Student's saved progress
        progress = ProgressManager(this, student.email)
        val classId = intent.getLongExtra(Extras.CLASS_ID, -1L)

        // App bar
        setSupportActionBar(binding.appBarMain.toolbar)
        supportActionBar?.title = student.name
        supportActionBar?.subtitle = "Student progress"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Student card
        binding.textInitial.text = student.name.trim().take(1).uppercase()
        binding.textName.text = student.name
        binding.textEmail.text = student.email
        binding.textSchool.text = if (progress.hasProfile()) "${progress.form} • ${progress.school}" else "Profile not set up yet"

        // Stats
        binding.textLevel.text = progress.level.toString()
        binding.textPoints.text = progress.totalPoints.toString()
        binding.textStars.text = progress.totalStars.toString()
        binding.textBadges.text = progress.unlockedBadgeIds().size.toString()
        binding.textQuizzes.text = progress.quizzesTaken.toString()
        binding.textAverage.text = if (progress.quizzesTaken == 0) "–" else "${progress.averageScore}%"
        binding.textLessonsDone.text = "${progress.totalCompletedLessons}/${progress.totalLessons}"

        bindAnalysis()
        bindSubjects()

        // RecyclerView
        recyclerView = findViewById(R.id.recyclerHistory)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)
        dataList = arrayListOf<QuizRecord>()
        historyAdapter = HistoryAdapter(dataList)
        recyclerView.adapter = historyAdapter
        getData()

        // Remove from class
        if (classId != -1L) {
            binding.buttonRemove.visibility = View.VISIBLE
            binding.buttonRemove.setOnClickListener {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.remove_student_title)
                    .setMessage(R.string.remove_student_msg)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.remove) { _, _ ->
                        if (db.removeStudent(classId, student.id)) {
                            Toast.makeText(this, R.string.student_removed, Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                    .show()
            }
        }
    }

    // Get quiz history
    private fun getData() {
        val history = progress.history()
        dataList.clear()
        for (i in history.indices) {
            dataList.add(history[i])
        }
        historyAdapter.notifyDataSetChanged()
        binding.textNoHistory.visibility = if (dataList.isEmpty()) View.VISIBLE else View.GONE
    }

    // Analysis
    private fun bindAnalysis() {
        val attempted = LearningRepository.subjects.filter { progress.bestScore(it.id) >= 0 }
        val lines = mutableListOf<String>()
        if (attempted.isEmpty()) {
            lines += "No quizzes taken yet."
        } else {
            val strongest = attempted.maxBy { progress.bestScore(it.id) }
            val weakest = attempted.minBy { progress.bestScore(it.id) }
            lines += "💪 Strongest: ${strongest.name} (${progress.bestScore(strongest.id)}%)"
            if (weakest != strongest) lines += "📈 Needs help: ${weakest.name} (${progress.bestScore(weakest.id)}%)"
            lines += "🧭 Subjects tried: ${attempted.size} of ${LearningRepository.subjects.size}"
        }
        binding.textAnalysis.text = lines.joinToString("\n")
    }

    // Subject scores
    private fun bindSubjects() {
        val container = binding.containerSubjects
        container.removeAllViews()
        LearningRepository.subjects.forEach { subject ->
            val row = ItemSubjectProgressBinding.inflate(layoutInflater, container, false)
            val color = ContextCompat.getColor(this, subject.colorRes)
            val best = progress.bestScore(subject.id)
            row.iconBg.backgroundTintList = ColorStateList.valueOf(color)
            row.imageIcon.setImageResource(subject.iconRes)
            row.textName.text = subject.name
            row.textDetail.text = "${progress.attempts(subject.id)} attempts • " +
                    "${progress.completedLessonCount(subject)}/${progress.lessonCount(subject.id)} lessons"
            row.textScore.text = if (best < 0) "–" else "$best%"
            row.textStars.text = starText(progress.bestStars(subject.id))
            row.progressScore.max = 100
            row.progressScore.progress = best.coerceAtLeast(0)
            row.progressScore.setIndicatorColor(color)
            row.progressScore.trackColor = ContextCompat.getColor(this, subject.lightColorRes)
            container.addView(row.root)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
