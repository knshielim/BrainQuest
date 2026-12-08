package com.example.brainquest.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.adapter.UserAdapter
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.Roles
import com.example.brainquest.data.User
import com.example.brainquest.databinding.DialogEditUserBinding
import com.example.brainquest.databinding.FragmentAdminUsersBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Admin users
class AdminUsersFragment : Fragment() {

    private var _binding: FragmentAdminUsersBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var dataList: ArrayList<User>
    private lateinit var userAdapter: UserAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminUsersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())

        // RecyclerView
        recyclerView = view.findViewById(R.id.recyclerUsers)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.setHasFixedSize(true)
        dataList = arrayListOf<User>()
        userAdapter = UserAdapter(dataList) { user -> showEditDialog(user) }
        recyclerView.adapter = userAdapter

        // Role filter
        binding.radioFilter.setOnCheckedChangeListener { _, _ -> getData() }
        getData()
    }

    // Get users
    private fun getData() {
        if (_binding == null) return
        val role = when (binding.radioFilter.checkedRadioButtonId) {
            R.id.radioStudents -> Roles.STUDENT
            R.id.radioTeachers -> Roles.TEACHER
            R.id.radioAdmins -> Roles.ADMIN
            else -> null
        }
        val users = db.getAllUsers()
        dataList.clear()
        for (i in users.indices) {
            if (role == null || users[i].role == role) dataList.add(users[i])
        }
        userAdapter.notifyDataSetChanged()
        binding.textUserCount.text = if (dataList.size == 1) "1 user" else "${dataList.size} users"
    }

    // Update user
    private fun showEditDialog(user: User) {
        val dialog = DialogEditUserBinding.inflate(layoutInflater)
        val roleButtons = mapOf(Roles.STUDENT to R.id.radioStudent, Roles.TEACHER to R.id.radioTeacher, Roles.ADMIN to R.id.radioAdmin)
        dialog.textEmail.text = user.email
        dialog.editName.setText(user.name)
        dialog.radioRole.check(roleButtons[user.role] ?: R.id.radioStudent)
        val isMe = user.id == AuthManager(requireContext()).currentUserId

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.edit_user)
            .setView(dialog.root)
            .setNeutralButton(R.string.delete) { _, _ ->
                if (isMe) {
                    Toast.makeText(requireContext(), R.string.cannot_change_self, Toast.LENGTH_LONG).show()
                } else {
                    confirmDelete(user)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = dialog.editName.text?.toString()?.trim().orEmpty().ifEmpty { user.name }
                val role = roleButtons.entries.firstOrNull { it.value == dialog.radioRole.checkedRadioButtonId }?.key ?: user.role
                if (isMe && role != Roles.ADMIN) {
                    Toast.makeText(requireContext(), R.string.cannot_change_self, Toast.LENGTH_LONG).show()
                } else if (db.updateUser(user.id, name, role)) {
                    // Update user
                    Toast.makeText(requireContext(), R.string.user_updated, Toast.LENGTH_SHORT).show()
                    getData()
                }
            }
            .show()
    }

    // Delete user
    private fun confirmDelete(user: User) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_user_title)
            .setMessage(R.string.delete_user_msg)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                if (db.deleteUser(user.id)) {
                    // Delete progress
                    requireContext().deleteSharedPreferences(AuthManager.progressFileForEmail(user.email))
                    Toast.makeText(requireContext(), R.string.user_deleted, Toast.LENGTH_SHORT).show()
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
