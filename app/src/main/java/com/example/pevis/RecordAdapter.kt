package com.example.pevis

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RecordAdapter(private val records: List<Record>) :
    RecyclerView.Adapter<RecordAdapter.RecordViewHolder>() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    inner class RecordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val typeView: TextView = itemView.findViewById(R.id.recordItemType)
        val descriptionView: TextView = itemView.findViewById(R.id.recordItemDescription)
        val timestampView: TextView = itemView.findViewById(R.id.recordItemTimestamp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.record_item, parent, false)
        return RecordViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        val record = records[position]
        holder.typeView.text = record.type
        holder.descriptionView.text = record.description
        holder.timestampView.text = dateFormat.format(Date(record.timestamp))
    }

    override fun getItemCount(): Int = records.size
}
