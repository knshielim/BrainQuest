package com.example.brainquest.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.drawable.RoundedBitmapDrawable
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.brainquest.MainActivity
import com.example.brainquest.R
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.ProgressManager
import com.example.brainquest.data.Roles
import com.example.brainquest.data.User
import com.example.brainquest.databinding.ActivityEditProfileBinding
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

// Edit profile (also used to create the profile after sign up)
class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var progress: ProgressManager
    private var firstRun = false
    private var user: User? = null
    private var isStudent = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // Keyboard space
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        progress = ProgressManager(this)
        firstRun = intent.getBooleanExtra(Extras.FIRST_RUN, false)
        user = AuthManager(this).currentUser
        isStudent = user?.role == null || user?.role == Roles.STUDENT

        setSupportActionBar(binding.appBarMain.toolbar)
        supportActionBar?.title = getString(if (firstRun) R.string.title_create_profile else R.string.title_edit_profile_screen)
        supportActionBar?.setDisplayHomeAsUpEnabled(!firstRun)

        val currentAvatar = if (firstRun) ProgressManager.AVATARS.first() else progress.avatar
        val currentForm = if (firstRun) ProgressManager.FORMS.first() else progress.form

        addAvatarChips(binding.chipGroupAvatar, currentAvatar)
        addChoiceChips(binding.chipGroupForm, ProgressManager.FORMS, currentForm, textSize = 15f)
        binding.imageAvatar.setImageResource(ProgressManager.avatarImageFor(currentAvatar))
        binding.chipGroupAvatar.setOnCheckedStateChangeListener { group, _ ->
            binding.imageAvatar.setImageResource(ProgressManager.avatarImageFor(selectedAvatar(group) ?: currentAvatar))
        }

        // Year group is only for students
        if (!isStudent) {
            binding.textFormTitle.visibility = View.GONE
            binding.chipGroupForm.visibility = View.GONE
        }

        if (firstRun) {
            binding.buttonSave.setText(R.string.btn_start_learning)
            // Name from sign up
            val auth = AuthManager(this)
            auth.currentEmail?.let { binding.editName.setText(auth.nameFor(it)) }
        } else {
            // Name from the users table
            val name = user?.name ?: progress.name
            binding.textWelcome.text = name
            binding.textWelcomeSub.text = if (isStudent) "${progress.form} • ${progress.school}" else user?.role
            binding.editName.setText(name)
            binding.editSchool.setText(progress.school)
            binding.buttonSave.setText(R.string.btn_save_profile)
        }

        binding.buttonSave.setOnClickListener { saveProfile() }
    }

    // Avatar choices
    private fun addAvatarChips(group: ChipGroup, selected: String) {
        val size = 52 * resources.displayMetrics.density
        ProgressManager.AVATARS.forEach { avatar ->
            val chip = layoutInflater.inflate(R.layout.item_chip_choice, group, false) as Chip
            chip.id = View.generateViewId()
            chip.tag = avatar
            chip.text = ""
            chip.contentDescription = avatar.removePrefix("avatar_")
            chip.chipIcon = circleImage(ProgressManager.avatarImageFor(avatar))
            chip.isChipIconVisible = true
            chip.chipIconSize = size
            chip.chipMinHeight = size + 12 * resources.displayMetrics.density
            chip.textStartPadding = 0f
            chip.textEndPadding = 0f
            chip.iconEndPadding = 0f
            group.addView(chip)
            if (avatar == selected) chip.isChecked = true
        }
    }

    // Circle crop
    private fun circleImage(imageRes: Int): RoundedBitmapDrawable {
        // Small image
        val options = BitmapFactory.Options()
        options.inScaled = false
        options.inJustDecodeBounds = true
        BitmapFactory.decodeResource(resources, imageRes, options)
        options.inSampleSize = maxOf(1, options.outWidth / 256)
        options.inJustDecodeBounds = false
        val bitmap = BitmapFactory.decodeResource(resources, imageRes, options)
        val circle = RoundedBitmapDrawableFactory.create(resources, bitmap)
        circle.isCircular = true
        return circle
    }

    private fun selectedAvatar(group: ChipGroup): String? =
        group.findViewById<Chip>(group.checkedChipId)?.tag as? String

    private fun addChoiceChips(group: ChipGroup, items: List<String>, selected: String, textSize: Float) {
        items.forEach { item ->
            val chip = layoutInflater.inflate(R.layout.item_chip_choice, group, false) as Chip
            chip.id = View.generateViewId()
            chip.text = item
            chip.textSize = textSize
            group.addView(chip)
            if (item == selected) chip.isChecked = true
        }
    }

    private fun selectedText(group: ChipGroup): String? =
        group.findViewById<Chip>(group.checkedChipId)?.text?.toString()

    private fun saveProfile() {
        val name = binding.editName.text?.toString()?.trim().orEmpty()
        val school = binding.editSchool.text?.toString()?.trim().orEmpty()

        binding.inputName.error = if (name.isEmpty()) getString(R.string.error_name) else null
        // School is required for students only
        val schoolMissing = isStudent && school.isEmpty()
        binding.inputSchool.error = if (schoolMissing) getString(R.string.error_school) else null
        if (name.isEmpty() || schoolMissing) return

        val avatar = selectedAvatar(binding.chipGroupAvatar) ?: ProgressManager.AVATARS.first()
        val form = selectedText(binding.chipGroupForm) ?: ProgressManager.FORMS.first()
        progress.saveProfile(name, form, school, avatar)
        // Keep the name in the users table the same
        user?.let { DatabaseHelper(this).updateUser(it.id, name, it.role) }
        Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show()

        if (firstRun) {
            // Explicit intent
            val explicitIntent = Intent(this, MainActivity::class.java)
            startActivity(explicitIntent)
        }
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
