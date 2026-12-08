package com.example.brainquest.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.adapter.ClassAdapter
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.SchoolClass
import com.example.brainquest.databinding.DialogClassNameBinding
import com.example.brainquest.databinding.FragmentTeacherClassesBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Teacher classes
class TeacherClassesFragment : Fragment() {

    private var _binding: FragmentTeacherClassesBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private var teacherId = -1L
    private lateinit var recyclerView: RecyclerView
    private lateinit var dataList: ArrayList<SchoolClass>
    private lateinit var classAdapter: ClassAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTeacherClassesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())
        val teacher = AuthManager(requireContext()).currentUser
        teacherId = teacher?.id ?: -1L
        binding.textTeacherGreeting.text = "Hi, ${teacher?.name.orEmpty()}!"

        // RecyclerView
        recyclerView = view.findViewById(R.id.recyclerClasses)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.setHasFixedSize(true)
        dataList = arrayListOf<SchoolClass>()
        classAdapter = ClassAdapter(dataList) { schoolClass ->
            // Explicit intent
            val explicitIntent = Intent(requireContext(), ClassActivity::class.java)
            explicitIntent.putExtra(Extras.CLASS_ID, schoolClass.id)
            startActivity(explicitIntent)
        }
        recyclerView.adapter = classAdapter

        // Add class
        binding.fabAddClass.setOnClickListener { showNewClassDialog() }
    }

    override fun onResume() {
        super.onResume()
        getData()
    }

    // Get classes
    private fun getData() {
        if (_binding == null) return
        val classes = db.getClasses(teacherId)
        dataList.clear()
        for (i in classes.indices) {
            dataList.add(classes[i])
        }
        classAdapter.notifyDataSetChanged()
        val students = dataList.sumOf { it.studentCount }
        binding.textClassCount.text = "${dataList.size} ${if (dataList.size == 1) "class" else "classes"} • $students ${if (students == 1) "student" else "students"}"
        binding.textNoClasses.visibility = if (dataList.isEmpty()) View.VISIBLE else View.GONE
    }

    // New class
    private fun showNewClassDialog() {
        val dialog = DialogClassNameBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.new_class)
            .setView(dialog.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = dialog.editClassName.text?.toString()?.trim().orEmpty()
                if (name.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.error_required, Toast.LENGTH_SHORT).show()
                } else if (db.addClass(teacherId, name) != -1L) {
                    Toast.makeText(requireContext(), R.string.class_created, Toast.LENGTH_SHORT).show()
                    getData()
                }
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
