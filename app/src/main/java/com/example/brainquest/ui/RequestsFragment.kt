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
import com.example.brainquest.adapter.RequestAdapter
import com.example.brainquest.data.AccessRequest
import com.example.brainquest.data.AuthManager
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.RequestStatus
import com.example.brainquest.databinding.FragmentRequestsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Teacher: lesson access requests
class RequestsFragment : Fragment() {

    private var _binding: FragmentRequestsBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private var teacherId = -1L
    private lateinit var recyclerView: RecyclerView
    private lateinit var dataList: ArrayList<AccessRequest>
    private lateinit var requestAdapter: RequestAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRequestsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())
        teacherId = AuthManager(requireContext()).currentUserId ?: -1L
        binding.textRequestsTitle.setText(R.string.requests_title)

        // RecyclerView
        recyclerView = view.findViewById(R.id.recyclerRequests)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.setHasFixedSize(true)
        dataList = arrayListOf<AccessRequest>()
        requestAdapter = RequestAdapter(dataList) { request -> showRequest(request) }
        recyclerView.adapter = requestAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }

    // Get requests
    private fun getData() {
        if (_binding == null) return
        val requests = db.getRequestsForTeacher(teacherId)
        dataList.clear()
        for (i in requests.indices) {
            dataList.add(requests[i])
        }
        requestAdapter.notifyDataSetChanged()
        val pending = dataList.count { it.status == RequestStatus.PENDING }
        binding.textRequestCount.text = "${dataList.size} ${if (dataList.size == 1) "request" else "requests"} • $pending pending"
        binding.textNoRequests.visibility = if (dataList.isEmpty()) View.VISIBLE else View.GONE
    }

    // Approve, decline or remove
    private fun showRequest(request: AccessRequest) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(request.studentName)
            .setMessage("${request.studentEmail}\n\nWants to open: ${request.lessonTitle}\nStatus: ${request.status}")
            .setPositiveButton(R.string.approve) { _, _ -> update(request, RequestStatus.APPROVED) }
            .setNegativeButton(R.string.decline) { _, _ -> update(request, RequestStatus.DECLINED) }
            .setNeutralButton(R.string.remove) { _, _ ->
                if (db.deleteRequest(request.id)) {
                    Toast.makeText(requireContext(), R.string.request_updated, Toast.LENGTH_SHORT).show()
                    getData()
                }
            }
            .show()
    }

    private fun update(request: AccessRequest, status: String) {
        if (db.setRequestStatus(request.id, status)) {
            Toast.makeText(requireContext(), R.string.request_updated, Toast.LENGTH_SHORT).show()
            getData()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
