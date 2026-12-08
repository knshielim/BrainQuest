package com.example.brainquest.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.adapter.StudentAdapter
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.ProgressManager
import com.example.brainquest.data.SchoolClass
import com.example.brainquest.data.User
import com.example.brainquest.databinding.ActivityClassBinding
import com.example.brainquest.databinding.DialogClassNameBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Class
class ClassActivity : AppCompatActivity() {

    private lateinit var binding: ActivityClassBinding
    private lateinit var db: DatabaseHelper
    private lateinit var schoolClass: SchoolClass
    private lateinit var recyclerView: RecyclerView
    private lateinit var dataList: ArrayList<User>
    private lateinit var studentAdapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityClassBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = DatabaseHelper(this)
        val found = db.getClass(intent.getLongExtra(Extras.CLASS_ID, -1L))
        // Class owner only
        if (found == null || found.teacherId != AuthManager(this).currentUserId) {
            finish()
            return
        }
        schoolClass = found

        // App bar
        setSupportActionBar(binding.appBarMain.toolbar)
        supportActionBar?.title = schoolClass.name
        supportActionBar?.subtitle = getString(R.string.teacher_classes)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // RecyclerView
        recyclerView = findViewById(R.id.recyclerStudents)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)
        dataList = arrayListOf<User>()
        studentAdapter = StudentAdapter(dataList) { student ->
            // Explicit intent
            val explicitIntent = Intent(this, StudentProgressActivity::class.java)
            explicitIntent.putExtra(Extras.STUDENT_ID, student.id)
            explicitIntent.putExtra(Extras.CLASS_ID, schoolClass.id)
            startActivity(explicitIntent)
        }
        recyclerView.adapter = studentAdapter

        // Button
        binding.buttonEnroll.setOnClickListener { showEnrollDialog() }
    }

    override fun onResume() {
        super.onResume()
        getData()
    }

    // Get students
    private fun getData() {
        val students = db.getStudentsInClass(schoolClass.id)
        dataList.clear()
        for (i in students.indices) {
            dataList.add(students[i])
        }
        studentAdapter.notifyDataSetChanged()
        binding.textNoStudents.visibility = if (dataList.isEmpty()) View.VISIBLE else View.GONE

        // Class summary
        val progressList = dataList.map { ProgressManager(this, it.email) }
        val tested = progressList.filter { it.quizzesTaken > 0 }
        binding.textStudentCount.text = dataList.size.toString()
        binding.textClassAverage.text = if (tested.isEmpty()) "–" else "${tested.sumOf { it.averageScore } / tested.size}%"
        binding.textClassLessons.text = progressList.sumOf { it.totalCompletedLessons }.toString()
    }

    // Enrol students
    private fun showEnrollDialog() {
        val students = db.getStudentsNotInClass(schoolClass.id)
        if (students.isEmpty()) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.enroll_students)
                .setMessage(R.string.no_students_to_enroll)
                .setPositiveButton(R.string.close, null)
                .show()
            return
        }
        val labels = students.map { "${it.name} (${it.email})" }.toTypedArray()
        val checked = BooleanArray(students.size)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.choose_students)
            .setMultiChoiceItems(labels, checked) { _, which, isChecked -> checked[which] = isChecked }
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.enroll) { _, _ ->
                var count = 0
                students.forEachIndexed { i, student ->
                    if (checked[i] && db.enrollStudent(schoolClass.id, student.id)) count++
                }
                Toast.makeText(this, "$count ${if (count == 1) "student" else "students"} enrolled", Toast.LENGTH_SHORT).show()
                getData()
            }
            .show()
    }

    // Options menu
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.class_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_rename_class -> {
                val dialog = DialogClassNameBinding.inflate(layoutInflater)
                dialog.editClassName.setText(schoolClass.name)
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.rename_class)
                    .setView(dialog.root)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.save) { _, _ ->
                        val name = dialog.editClassName.text?.toString()?.trim().orEmpty()
                        if (name.isNotEmpty() && db.renameClass(schoolClass.id, name)) {
                            schoolClass = schoolClass.copy(name = name)
                            supportActionBar?.title = name
                        }
                    }
                    .show()
                return true
            }
            R.id.action_delete_class -> {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.delete_class_title)
                    .setMessage(R.string.delete_class_msg)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.delete) { _, _ ->
                        if (db.deleteClass(schoolClass.id)) {
                            Toast.makeText(this, R.string.class_deleted, Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                    .show()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
