package com.example.pevis.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pevis.AddPet
import com.example.pevis.Pet
import com.example.pevis.PetAdapter
import com.example.pevis.R
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val petList = mutableListOf<Pet>()
    private lateinit var petAdapter: PetAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Reminders from Firebase Realtime Database
        val reminderList = view.findViewById<RecyclerView>(R.id.important_reminders_list)
        reminderList.layoutManager = LinearLayoutManager(requireContext())
        val reminders = mutableListOf<Reminder>()
        FirebaseDatabase.getInstance().reference.child("reminders")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    reminders.clear()
                    for (child in snapshot.children) {
                        child.getValue(Reminder::class.java)?.let { reminders.add(it) }
                    }
                    reminderList.adapter = ReminderAdapter(reminders)
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        requireContext(),
                        "Failed to load reminders: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })

        // Pets from Firestore
        val petRecyclerView = view.findViewById<RecyclerView>(R.id.pet_list)
        petRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        petAdapter = PetAdapter(petList)
        petRecyclerView.adapter = petAdapter

        FirebaseFirestore.getInstance().collection("PET")
            .get()
            .addOnSuccessListener { documents ->
                petList.clear()
                for (doc in documents) {
                    petList.add(
                        Pet(
                            id       = doc.id,
                            name     = doc.getString("name") ?: "",
                            breed    = doc.getString("breed") ?: "",
                            weight   = doc.getDouble("weight") ?: 0.0,
                            birthday = doc.getString("birthday") ?: "",
                            gender   = doc.getString("gender") ?: "",
                            owner    = doc.getString("owner") ?: ""
                        )
                    )
                }
                petAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Failed to load pets: ${e.message}", Toast.LENGTH_SHORT).show()
            }

        // Add pet button
        view.findViewById<ImageButton>(R.id.add_pet_button).setOnClickListener {
            startActivity(Intent(requireContext(), AddPet::class.java))
        }
    }
}
