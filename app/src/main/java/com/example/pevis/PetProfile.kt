package com.example.pevis

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.util.Locale

class PetProfile : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pet_profile)

        val petId    = intent.getStringExtra("petId") ?: ""
        val name     = intent.getStringExtra("name") ?: "Unknown"
        val breed    = intent.getStringExtra("breed") ?: "—"
        val birthday = intent.getStringExtra("birthday") ?: "—"
        val weight   = intent.getDoubleExtra("weight", 0.0)
        val gender   = intent.getStringExtra("gender") ?: "—"

        findViewById<TextView>(R.id.profilePetName).text = name
        findViewById<TextView>(R.id.profileBreed).text = breed
        findViewById<TextView>(R.id.profileBirthday).text = birthday
        findViewById<TextView>(R.id.profileWeight).text =
            String.format(Locale.getDefault(), "%.2f kg", weight)
        findViewById<TextView>(R.id.profileGender).text =
            gender.replaceFirstChar { it.uppercaseChar() }

        findViewById<ImageButton>(R.id.profileBackButton).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.buttonViewRecords).setOnClickListener {
            val intent = Intent(this, RecordActivity::class.java)
            intent.putExtra("petId", petId)
            intent.putExtra("petName", name)
            startActivity(intent)
        }
    }
}
