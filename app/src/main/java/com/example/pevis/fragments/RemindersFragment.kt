package com.example.pevis.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import android.widget.EditText
import com.example.pevis.R
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast

class RemindersFragment : Fragment() {
    private val reminderViewModel: ReminderViewModel by activityViewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_reminders, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val addReminderButton: Button = view.findViewById(R.id.add_reminder_button)
        val reminderContentEditText: EditText = view.findViewById(R.id.reminder_content_input)
        val reminderTimeEditText: EditText = view.findViewById(R.id.reminder_time_input)
        val reminderCategorySpinner: Spinner = view.findViewById(R.id.reminder_category_spinner)

        // 设置分类选项
        val categories = resources.getStringArray(R.array.reminder_categories)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories)
        reminderCategorySpinner.adapter = adapter

        addReminderButton.setOnClickListener {
            val content = reminderContentEditText.text.toString()
            val time = reminderTimeEditText.text.toString()
            val category = reminderCategorySpinner.selectedItem.toString().trim()

            if (content.isNotEmpty() && time.isNotEmpty() && category.isNotEmpty()) {
                val newReminder = Reminder(
                    content = content,
                    time = time,
                    category = category,
                    status = false
                )
                reminderViewModel.addReminder(newReminder) // 存入 Firebase

                // 清空输入框
                reminderContentEditText.text.clear()
                reminderTimeEditText.text.clear()
                reminderCategorySpinner.setSelection(0)
            } else {
                Toast.makeText(requireContext(), "Please fill in all fields.", Toast.LENGTH_SHORT).show()
            }
        }

    }

}