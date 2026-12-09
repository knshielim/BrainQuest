package com.example.brainquest.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.brainquest.MainActivity
import com.example.brainquest.R
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.ProgressManager
import com.example.brainquest.data.Roles
import com.example.brainquest.databinding.ActivityLoginBinding

// Log in
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: AuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Keyboard space
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = AuthManager(this)

        binding.buttonLogin.setOnClickListener { logIn() }

        // Explicit intent
        binding.textGoSignUp.setOnClickListener {
            val explicitIntent = Intent(this, SignUpActivity::class.java)
            startActivity(explicitIntent)
        }
    }

    private fun logIn() {
        val email = binding.editEmail.text?.toString().orEmpty()
        val password = binding.editPassword.text?.toString().orEmpty()

        binding.inputEmail.error = null
        binding.inputPassword.error = null
        val error = auth.login(email, password)
        if (error != null) {
            // Error message
            if (error.contains("password", ignoreCase = true) && !error.contains("e-mail")) {
                binding.inputPassword.error = error
            } else {
                binding.inputEmail.error = error
            }
            return
        }

        // Admin page or Teacher page
        val role = auth.currentUser?.role
        if (role == Roles.ADMIN || role == Roles.TEACHER) {
            val target = if (role == Roles.ADMIN) AdminActivity::class.java else TeacherActivity::class.java
            val explicitIntent = Intent(this, target)
            startActivity(explicitIntent)
            finish()
            return
        }

        val progress = ProgressManager(this)
        // Explicit intent
        val explicitIntent = if (progress.hasProfile()) {
            Toast.makeText(this, getString(R.string.login_success, progress.firstName), Toast.LENGTH_SHORT).show()
            Intent(this, MainActivity::class.java)
        } else {
            Intent(this, EditProfileActivity::class.java).putExtra(Extras.FIRST_RUN, true)
        }
        startActivity(explicitIntent)
        finish()
    }
}
