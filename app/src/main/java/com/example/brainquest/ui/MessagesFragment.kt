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
import com.example.brainquest.adapter.MessageAdapter
import com.example.brainquest.data.DatabaseHelper
import com.example.brainquest.data.Message
import com.example.brainquest.databinding.FragmentMessagesBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Messages: teacher's questions, or admin feedback
class MessagesFragment : Fragment() {

    private var _binding: FragmentMessagesBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private var teacherId: Long? = null
    private lateinit var recyclerView: RecyclerView
    private lateinit var dataList: ArrayList<Message>
    private lateinit var messageAdapter: MessageAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMessagesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())
        // No teacher id = admin feedback
        teacherId = arguments?.getLong(Extras.TEACHER_ID, -1L)?.takeIf { it != -1L }
        binding.textMessagesTitle.setText(if (teacherId == null) R.string.feedback_title else R.string.messages_title)

        // RecyclerView
        recyclerView = view.findViewById(R.id.recyclerMessages)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.setHasFixedSize(true)
        dataList = arrayListOf<Message>()
        messageAdapter = MessageAdapter(dataList) { message -> showMessage(message) }
        recyclerView.adapter = messageAdapter
    }

    override fun onResume() {
        super.onResume()
        getData()
    }

    // Get messages
    private fun getData() {
        if (_binding == null) return
        val messages = db.getMessages(teacherId)
        dataList.clear()
        for (i in messages.indices) {
            dataList.add(messages[i])
        }
        messageAdapter.notifyDataSetChanged()
        val unread = dataList.count { !it.isRead }
        binding.textMessageCount.text = "${dataList.size} ${if (dataList.size == 1) "message" else "messages"} • $unread unread"
        binding.textNoMessages.visibility = if (dataList.isEmpty()) View.VISIBLE else View.GONE
    }

    // Read message
    private fun showMessage(message: Message) {
        db.markMessageRead(message.id)
        getData()
        val about = message.lessonTitle?.let { "About: $it\n\n" } ?: ""
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("${message.senderName} (${message.senderEmail})")
            .setMessage(about + message.body)
            .setPositiveButton(R.string.reply_by_email) { _, _ ->
                // Implicit intent
                requireContext().sendEmail(
                    message.senderEmail,
                    "Re: " + (message.lessonTitle ?: "BrainQuest feedback"),
                    "Hi ${message.senderName},\n\n\n\n> ${message.body}"
                )
            }
            .setNeutralButton(R.string.delete) { _, _ ->
                if (db.deleteMessage(message.id)) {
                    Toast.makeText(requireContext(), R.string.message_deleted, Toast.LENGTH_SHORT).show()
                    getData()
                }
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(teacherId: Long?): MessagesFragment {
            val fragment = MessagesFragment()
            val args = Bundle()
            args.putLong(Extras.TEACHER_ID, teacherId ?: -1L)
            fragment.arguments = args
            return fragment
        }
    }
}
