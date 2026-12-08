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
import com.example.brainquest.databinding.ActivityAdminBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Admin page
class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Bottom navigation fills the bottom edge itself
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // Admins only
        val auth = AuthManager(this)
        if (!auth.isAdmin) {
            goToLogin()
            return
        }

        // App bar
        setSupportActionBar(binding.appBarMain.toolbar)
        supportActionBar?.title = getString(R.string.admin_title)
        supportActionBar?.subtitle = auth.currentUser?.name

        // Bottom navigation
        bottomNavigationView = binding.bottomNavigation
        bottomNavigationView.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.admin_overview -> {
                    replaceFragment(AdminOverviewFragment())
                    true
                }
                R.id.admin_users -> {
                    replaceFragment(AdminUsersFragment())
                    true
                }
                R.id.admin_lessons -> {
                    replaceFragment(LessonListFragment.newInstance(adminMode = true))
                    true
                }
                R.id.admin_feedback -> {
                    replaceFragment(MessagesFragment.newInstance(null))
                    true
                }
                else -> false
            }
        }
        if (savedInstanceState == null) {
            replaceFragment(AdminOverviewFragment())
        }

        // Back button
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (bottomNavigationView.selectedItemId != R.id.admin_overview) {
                    bottomNavigationView.selectedItemId = R.id.admin_overview
                } else {
                    finish()
                }
            }
        })
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.frame_container, fragment).commit()
    }

    // Open tab
    fun openTab(itemId: Int) {
        bottomNavigationView.selectedItemId = itemId
    }

    // Options menu
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.admin_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_admin_add_lesson -> {
                // Explicit intent
                val explicitIntent = Intent(this, LessonEditorActivity::class.java)
                startActivity(explicitIntent)
                return true
            }
            R.id.action_admin_logout -> {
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
            R.id.action_admin_about -> {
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
