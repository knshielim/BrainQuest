package com.example.brainquest.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.brainquest.R
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.LearningRepository
import com.example.brainquest.data.Roles
import com.example.brainquest.databinding.FragmentAdminOverviewBinding
import com.example.brainquest.databinding.ItemSubjectProgressBinding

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
        binding.textClasses.text = db.countClasses().toString()
        binding.textUnreadFeedback.text = db.countUnread(null).toString()
        binding.textPendingRequests.text = db.countPendingRequests().toString()
        bindSubjects(db)
    }

    // Lessons per subject
    private fun bindSubjects(db: DatabaseHelper) {
        val container = binding.containerSubjectCounts
        container.removeAllViews()
        val all = db.getLessons()
        val most = LearningRepository.subjects.maxOf { subject -> all.count { it.subjectId == subject.id } }.coerceAtLeast(1)
        LearningRepository.subjects.forEach { subject ->
            val lessons = all.filter { it.subjectId == subject.id }
            val added = lessons.count { it.createdBy != null }
            val exercises = lessons.sumOf { it.exerciseCount }
            val color = ContextCompat.getColor(requireContext(), subject.colorRes)
            val row = ItemSubjectProgressBinding.inflate(layoutInflater, container, false)
            row.iconBg.backgroundTintList = ColorStateList.valueOf(color)
            row.imageIcon.setImageResource(subject.iconRes)
            row.textName.text = subject.name
            row.textDetail.text = "$exercises exercises • $added added by users"
            row.textScore.text = "${lessons.size}"
            row.textStars.text = if (lessons.size == 1) "lesson" else "lessons"
            row.progressScore.max = most
            row.progressScore.progress = lessons.size
            row.progressScore.setIndicatorColor(color)
            row.progressScore.trackColor = ContextCompat.getColor(requireContext(), subject.lightColorRes)
            container.addView(row.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
