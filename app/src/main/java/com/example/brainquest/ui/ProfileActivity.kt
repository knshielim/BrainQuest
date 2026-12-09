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
import com.example.brainquest.databinding.ActivityProfileBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Student profile (view only)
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
        val user = AuthManager(this).currentUser

        // Header
        binding.imageAvatar.setImageResource(progress.avatarImage)
        binding.textName.text = progress.name.ifEmpty { user?.name.orEmpty() }
        binding.textSubtitle.text = "${user?.role ?: ""} • ${progress.form}"

        // Stats
        binding.textStatLevel.text = progress.level.toString()
        binding.textStatPoints.text = progress.totalPoints.toString()
        binding.textStatStars.text = progress.totalStars.toString()
        binding.textStatBadges.text = progress.unlockedBadgeIds().size.toString()

        // Account details
        binding.textEmail.text = user?.email ?: "-"
        binding.textRole.text = user?.role ?: "-"
        binding.textForm.text = progress.form
        binding.textSchool.text = progress.school.ifEmpty { "-" }
        binding.textJoined.text = if (user != null) {
            SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(user.createdAt))
        } else "-"

        // My classes
        binding.layoutClasses.removeAllViews()
        val classes = if (user != null) DatabaseHelper(this).getClassesForStudent(user.id) else emptyList()
        for ((className, teacherName) in classes) {
            val row = layoutInflater.inflate(R.layout.item_profile_class, binding.layoutClasses, false)
            row.findViewById<TextView>(R.id.textClassName).text = className
            row.findViewById<TextView>(R.id.textClassTeacher).text = getString(R.string.profile_class_teacher, teacherName)
            binding.layoutClasses.addView(row)
        }
        binding.textNoClasses.visibility = if (classes.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
