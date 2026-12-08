package com.example.brainquest.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.adapter.ManageLessonAdapter
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.LearningRepository
import com.example.brainquest.data.Lesson
import com.example.brainquest.databinding.FragmentLessonListBinding

// Lesson list
class LessonListFragment : Fragment() {

    private var _binding: FragmentLessonListBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var dataList: ArrayList<Lesson>
    private lateinit var lessonAdapter: ManageLessonAdapter
    private var adminMode = false
    private var userId: Long? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLessonListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())
        adminMode = arguments?.getBoolean(Extras.ADMIN_MODE) ?: false
        userId = AuthManager(requireContext()).currentUserId

        // Admin mode
        if (adminMode) {
            binding.textListTitle.setText(R.string.manage_lessons)
            binding.textListHint.setText(R.string.lessons_hint_admin)
            binding.radioShow.visibility = View.GONE
        }

        // Subject filter
        val names = listOf(getString(R.string.all_subjects)) + LearningRepository.subjects.map { it.name }
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, names)
        binding.spinnerSubject.adapter = spinnerAdapter
        binding.spinnerSubject.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = getData()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        binding.radioShow.setOnCheckedChangeListener { _, _ -> getData() }

        // RecyclerView
        recyclerView = view.findViewById(R.id.recyclerManageLessons)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.setHasFixedSize(true)
        dataList = arrayListOf<Lesson>()
        lessonAdapter = ManageLessonAdapter(dataList, { lesson -> canEdit(lesson) }) { lesson ->
            if (lesson.locked) {
                // Locked: ask the teacher for access
                (requireActivity() as AppCompatActivity).showLockedLessonDialog(lesson) { getData() }
                return@ManageLessonAdapter
            }
            // Explicit intent
            val target = if (canEdit(lesson)) LessonEditorActivity::class.java else LessonActivity::class.java
            val explicitIntent = Intent(requireContext(), target)
            explicitIntent.putExtra(Extras.LESSON_ID, lesson.id)
            startActivity(explicitIntent)
        }
        recyclerView.adapter = lessonAdapter

        // Add lesson
        binding.fabAddLesson.setOnClickListener {
            val explicitIntent = Intent(requireContext(), LessonEditorActivity::class.java)
            selectedSubjectId()?.let { explicitIntent.putExtra(Extras.SUBJECT_ID, it) }
            startActivity(explicitIntent)
        }
    }

    override fun onResume() {
        super.onResume()
        getData()
    }

    // Can edit
    private fun canEdit(lesson: Lesson): Boolean = adminMode || (userId != null && lesson.createdBy == userId)

    private fun selectedSubjectId(): String? {
        val position = binding.spinnerSubject.selectedItemPosition
        return if (position <= 0) null else LearningRepository.subjects[position - 1].id
    }

    // Get lessons
    private fun getData() {
        if (_binding == null) return
        val onlyMine = !adminMode && binding.radioShow.checkedRadioButtonId == R.id.radioMine
        // Admins see every lesson; others see only the lessons they are allowed to
        val viewer = if (adminMode) null else AuthManager(requireContext()).currentUser
        val lessons = db.getLessons(selectedSubjectId(), if (onlyMine) (userId ?: -1L) else null, viewer)
        dataList.clear()
        for (i in lessons.indices) {
            dataList.add(lessons[i])
        }
        lessonAdapter.notifyDataSetChanged()
        binding.textCount.text = if (dataList.size == 1) "1 lesson" else "${dataList.size} lessons"
        binding.textEmpty.visibility = if (dataList.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(adminMode: Boolean): LessonListFragment {
            val fragment = LessonListFragment()
            val args = Bundle()
            args.putBoolean(Extras.ADMIN_MODE, adminMode)
            fragment.arguments = args
            return fragment
        }
    }
}
