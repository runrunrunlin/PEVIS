package com.example.pevis.fragments

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.DatabaseError


data class Reminders(
    val content: String = "",
    val time: String = "",
    val status: Boolean = false
)

class ReminderViewModel : ViewModel() {
    private val database = FirebaseDatabase.getInstance()
    private val remindersRef = database.getReference("reminders")

    private val _reminders = MutableLiveData<MutableList<Reminder>>(mutableListOf())
    val reminders: LiveData<MutableList<Reminder>> get() = _reminders

    init {
        remindersRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val newReminders = mutableListOf<Reminder>()
                for (child in snapshot.children) {
                    val reminder = child.getValue(Reminder::class.java)
                    reminder?.let { newReminders.add(it) }
                }
                _reminders.value = newReminders
            }

            override fun onCancelled(error: DatabaseError) {
            }
        })
    }

    // 添加新提醒到 Firebase
    fun addReminder(reminder: Reminder) {
        val newRef = remindersRef.push()
        newRef.setValue(reminder)
    }
}
