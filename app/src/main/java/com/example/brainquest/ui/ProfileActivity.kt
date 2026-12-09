package com.example.brainquest.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.brainquest.R
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.ProgressManager
import com.example.brainquest.data.Roles
import com.example.brainquest.data.User
import com.example.brainquest.databinding.ActivityProfileBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Profile for students, teachers and admins (view only)
class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.appBarMain.toolbar)
        supportActionBar?.title = getString(R.string.title_edit_profile)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Edit Profile button
        binding.buttonEditProfile.setOnClickListener {
            // Explicit intent
            val explicitIntent = Intent(this, EditProfileActivity::class.java)
            startActivity(explicitIntent)
        }
    }

    // Refresh after editing
    override fun onResume() {
        super.onResume()
        showProfile()
    }

    private fun showProfile() {
        val progress = ProgressManager(this)
        val user = AuthManager(this).currentUser ?: return
        val isStudent = user.role == Roles.STUDENT

        // Header
        binding.imageAvatar.setImageResource(progress.avatarImage)
        binding.textName.text = user.name
        val extra = if (isStudent) progress.form else progress.school
        binding.textSubtitle.text = if (extra.isEmpty()) user.role else "${user.role} • $extra"

        // Stats card
        when (user.role) {
            Roles.STUDENT -> showStudentStats(progress)
            Roles.TEACHER -> showTeacherStats(user)
            else -> showAdminStats()
        }

        // Account details
        binding.textEmail.text = user.email
        binding.textRole.text = user.role
        binding.textForm.text = progress.form
        binding.layoutForm.visibility = if (isStudent) View.VISIBLE else View.GONE
        binding.textSchool.text = progress.school.ifEmpty { "-" }
        binding.textJoined.text = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(user.createdAt))

        // Classes
        when (user.role) {
            Roles.STUDENT -> showStudentClasses(user)
            Roles.TEACHER -> showTeacherClasses(user)
            else -> {
                // Admins have no classes
                binding.textClassesTitle.visibility = View.GONE
                binding.cardClasses.visibility = View.GONE
            }
        }
    }

    // One number in the stats card
    private fun setStat(number: TextView, label: TextView, value: Int, name: String) {
        number.text = value.toString()
        label.text = name
    }

    private fun showStudentStats(progress: ProgressManager) {
        setStat(binding.textStat1, binding.textStatLabel1, progress.level, "Level")
        setStat(binding.textStat2, binding.textStatLabel2, progress.totalPoints, "Points")
        setStat(binding.textStat3, binding.textStatLabel3, progress.totalStars, "Stars")
        setStat(binding.textStat4, binding.textStatLabel4, progress.unlockedBadgeIds().size, "Badges")
    }

    private fun showTeacherStats(user: User) {
        val db = DatabaseHelper(this)
        val classes = db.getClasses(user.id)
        setStat(binding.textStat1, binding.textStatLabel1, classes.size, "Classes")
        setStat(binding.textStat2, binding.textStatLabel2, classes.sumOf { it.studentCount }, "Students")
        setStat(binding.textStat3, binding.textStatLabel3, db.getLessons(createdBy = user.id).size, "Lessons")
        setStat(binding.textStat4, binding.textStatLabel4, db.countUnread(user.id), "Messages")
    }

    private fun showAdminStats() {
        val db = DatabaseHelper(this)
        setStat(binding.textStat1, binding.textStatLabel1, db.countUsers(), "Users")
        setStat(binding.textStat2, binding.textStatLabel2, db.countLessons(), "Lessons")
        setStat(binding.textStat3, binding.textStatLabel3, db.countExercises(), "Exercises")
        setStat(binding.textStat4, binding.textStatLabel4, db.countClasses(), "Classes")
    }

    // Student: classes they are in, with the teacher
    private fun showStudentClasses(user: User) {
        binding.textClassesTitle.setText(R.string.profile_classes)
        val rows = DatabaseHelper(this).getClassesForStudent(user.id).map { (className, teacherName) ->
            className to getString(R.string.profile_class_teacher, teacherName)
        }
        showClassRows(rows, R.string.profile_no_classes)
    }

    // Teacher: classes they teach, with the number of students
    private fun showTeacherClasses(user: User) {
        binding.textClassesTitle.setText(R.string.profile_classes_taught)
        val rows = DatabaseHelper(this).getClasses(user.id).map { schoolClass ->
            schoolClass.name to resources.getQuantityString(R.plurals.profile_class_students, schoolClass.studentCount, schoolClass.studentCount)
        }
        showClassRows(rows, R.string.profile_no_classes_taught)
    }

    private fun showClassRows(rows: List<Pair<String, String>>, emptyText: Int) {
        binding.layoutClasses.removeAllViews()
        for ((title, subtitle) in rows) {
            val row = layoutInflater.inflate(R.layout.item_profile_class, binding.layoutClasses, false)
            row.findViewById<TextView>(R.id.textClassName).text = title
            row.findViewById<TextView>(R.id.textClassTeacher).text = subtitle
            binding.layoutClasses.addView(row)
        }
        binding.textNoClasses.setText(emptyText)
        binding.textNoClasses.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
