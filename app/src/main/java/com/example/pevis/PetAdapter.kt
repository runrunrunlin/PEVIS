package com.example.pevis

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PetAdapter(private val pets: List<Pet>) :
    RecyclerView.Adapter<PetAdapter.PetViewHolder>() {

    inner class PetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameView: TextView = itemView.findViewById(R.id.pet_name)
        val birthdayView: TextView = itemView.findViewById(R.id.pet_birthday)
        val genderView: ImageView = itemView.findViewById(R.id.pet_gender)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PetViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.pet_card, parent, false)
        return PetViewHolder(view)
    }

    override fun onBindViewHolder(holder: PetViewHolder, position: Int) {
        val pet = pets[position]
        holder.nameView.text = pet.name
        holder.birthdayView.text = "Birthday: ${pet.birthday}"
        holder.genderView.setImageResource(
            if (pet.gender == "female") R.drawable.ic_female
            else android.R.drawable.presence_online
        )
        holder.itemView.setOnClickListener {
            val intent = Intent(it.context, PetProfile::class.java).apply {
                putExtra("petId", pet.id)
                putExtra("name", pet.name)
                putExtra("breed", pet.breed)
                putExtra("birthday", pet.birthday)
                putExtra("weight", pet.weight)
                putExtra("gender", pet.gender)
            }
            it.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = pets.size
}
