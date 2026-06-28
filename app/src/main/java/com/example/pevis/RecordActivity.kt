package com.example.pevis

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class RecordActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val recordList = mutableListOf<Record>()
    private lateinit var recordAdapter: RecordAdapter
    private lateinit var emptyText: TextView
    private var petId = ""
    private var petName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_record)

        petId   = intent.getStringExtra("petId") ?: ""
        petName = intent.getStringExtra("petName") ?: "Pet"

        findViewById<TextView>(R.id.recordPetName).text = "$petName — Health Records"
        emptyText = findViewById(R.id.recordEmptyText)

        findViewById<ImageButton>(R.id.recordBackButton).setOnClickListener { finish() }

        val recyclerView = findViewById<RecyclerView>(R.id.recordList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recordAdapter = RecordAdapter(recordList)
        recyclerView.adapter = recordAdapter

        loadRecords()

        findViewById<FloatingActionButton>(R.id.fabAddRecord).setOnClickListener {
            showAddRecordDialog()
        }
    }

    private fun loadRecords() {
        db.collection("RECORDS")
            .whereEqualTo("petId", petId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                recordList.clear()
                for (doc in documents) {
                    recordList.add(
                        Record(
                            petId       = doc.getString("petId") ?: "",
                            type        = doc.getString("type") ?: "",
                            description = doc.getString("description") ?: "",
                            timestamp   = doc.getLong("timestamp") ?: 0L
                        )
                    )
                }
                recordAdapter.notifyDataSetChanged()
                emptyText.visibility = if (recordList.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load records: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showAddRecordDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_record, null)
        val typeSpinner     = dialogView.findViewById<Spinner>(R.id.recordTypeSpinner)
        val descriptionEdit = dialogView.findViewById<EditText>(R.id.recordDescription)

        val types = arrayOf("Vaccination", "Check-up", "Medication", "Surgery", "Other")
        typeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, types)

        AlertDialog.Builder(this)
            .setTitle("Add Health Record")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val type        = typeSpinner.selectedItem.toString()
                val description = descriptionEdit.text.toString().trim()
                if (description.isEmpty()) {
                    Toast.makeText(this, "Please enter a description.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                saveRecord(type, description)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveRecord(type: String, description: String) {
        val data = hashMapOf(
            "petId"       to petId,
            "type"        to type,
            "description" to description,
            "timestamp"   to System.currentTimeMillis()
        )
        db.collection("RECORDS")
            .add(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Record saved.", Toast.LENGTH_SHORT).show()
                loadRecords()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
