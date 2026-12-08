package com.example.brainquest.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.brainquest.R
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.Roles
import com.example.brainquest.databinding.ActivityTeacherBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Teacher page
class TeacherActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTeacherBinding
    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTeacherBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Teachers only
        val auth = AuthManager(this)
        if (auth.currentUser?.role != Roles.TEACHER) {
            goToLogin()
            return
        }

        // App bar
        setSupportActionBar(binding.appBarMain.toolbar)
        supportActionBar?.title = getString(R.string.teacher_title)
        supportActionBar?.subtitle = auth.currentUser?.name

        // Bottom navigation
        bottomNavigationView = binding.bottomNavigation
        bottomNavigationView.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.teacher_classes -> {
                    replaceFragment(TeacherClassesFragment())
                    true
                }
                R.id.teacher_lessons -> {
                    replaceFragment(LessonListFragment.newInstance(adminMode = false))
                    true
                }
                else -> false
            }
        }
        if (savedInstanceState == null) {
            replaceFragment(TeacherClassesFragment())
        }

        // Back button
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (bottomNavigationView.selectedItemId != R.id.teacher_classes) {
                    bottomNavigationView.selectedItemId = R.id.teacher_classes
                } else {
                    finish()
                }
            }
        })
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.frame_container, fragment).commit()
    }

    // Options menu
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.teacher_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_teacher_logout -> {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.logout_title)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.logout) { _, _ ->
                        AuthManager(this).logout()
                        goToLogin()
                    }
                    .show()
                return true
            }
            R.id.action_teacher_about -> {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.about_title)
                    .setMessage(R.string.about_msg)
                    .setPositiveButton(R.string.close, null)
                    .show()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    // Explicit intent
    private fun goToLogin() {
        val explicitIntent = Intent(this, LoginActivity::class.java)
        explicitIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(explicitIntent)
        finish()
    }
}
