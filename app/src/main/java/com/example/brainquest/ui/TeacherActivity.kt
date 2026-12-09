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
            // Bottom navigation fills the bottom edge itself
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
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
                R.id.teacher_requests -> {
                    replaceFragment(RequestsFragment())
                    true
                }
                R.id.teacher_messages -> {
                    replaceFragment(MessagesFragment.newInstance(auth.currentUserId))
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

    // Name under the title (refreshed after Edit Profile)
    override fun onResume() {
        super.onResume()
        supportActionBar?.subtitle = AuthManager(this).currentUser?.name
    }

    // Options menu (same menu as the student page)
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main, menu)
        // Student-only item
        menu?.findItem(R.id.action_reset)?.isVisible = false
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_profile -> {
                // Explicit intent
                val explicitIntent = Intent(this, ProfileActivity::class.java)
                startActivity(explicitIntent)
                return true
            }
            R.id.action_share -> {
                // Implicit intent
                shareText(
                    getString(R.string.app_name),
                    "I'm teaching Cambridge IGCSE lessons on BrainQuest. Join my class! 🧠"
                )
                return true
            }
            R.id.action_help -> {
                // Implicit intent
                openUrl("https://www.khanacademy.org/")
                return true
            }
            R.id.action_contact -> {
                // Feedback to the admin
                showMessageDialog(getString(R.string.send_feedback), getString(R.string.feedback_hint), null, null)
                return true
            }
            R.id.action_about -> {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.about_title)
                    .setMessage(R.string.about_msg)
                    .setPositiveButton(R.string.close, null)
                    .show()
                return true
            }
            R.id.action_logout -> {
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
            R.id.action_exit -> {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.exit_title)
                    .setMessage(R.string.exit_msg)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.exit) { _, _ -> finishAffinity() }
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
