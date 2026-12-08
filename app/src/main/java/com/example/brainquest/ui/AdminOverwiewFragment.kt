package com.example.brainquest.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.brainquest.R
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.LearningRepository
import com.example.brainquest.data.Roles
import com.example.brainquest.databinding.FragmentAdminOverviewBinding

// Admin overview
class AdminOverviewFragment : Fragment() {

    private var _binding: FragmentAdminOverviewBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminOverviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val name = AuthManager(requireContext()).currentUser?.name.orEmpty()
        binding.textAdminGreeting.text = "Hi, $name!"

        // Buttons
        binding.buttonManageUsers.setOnClickListener { (activity as? AdminActivity)?.openTab(R.id.admin_users) }
        binding.buttonManageLessons.setOnClickListener { (activity as? AdminActivity)?.openTab(R.id.admin_lessons) }
    }

    override fun onResume() {
        super.onResume()
        val db = DatabaseHelper(requireContext())
        binding.textTotalUsers.text = db.countUsers().toString()
        binding.textStudents.text = db.countUsers(Roles.STUDENT).toString()
        binding.textTeachers.text = db.countUsers(Roles.TEACHER).toString()
        binding.textAdmins.text = db.countUsers(Roles.ADMIN).toString()
        binding.textTotalLessons.text = db.countLessons().toString()
        binding.textTotalExercises.text = db.countExercises().toString()
        binding.textSubjectCounts.text = "Teacher classes: ${db.countClasses()}\n" + LearningRepository.subjects.joinToString("\n") { subject ->
            val count = db.countLessons(subject.id)
            "${subject.name}: $count ${if (count == 1) "lesson" else "lessons"}"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
