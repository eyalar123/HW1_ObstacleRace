package com.eyalkalmanovich.hw2.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.eyalkalmanovich.hw2.R
import com.eyalkalmanovich.hw2.model.Record
import com.google.android.material.textview.MaterialTextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RecordsAdapter(
    private val onClick: (Record) -> Unit
) : RecyclerView.Adapter<RecordsAdapter.RecordViewHolder>() {

    private var records: List<Record> = emptyList()
    private var selected = RecyclerView.NO_POSITION
    private val dateFormat = SimpleDateFormat("dd/MM/yy HH:mm", Locale.US)

    class RecordViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val record_LBL_rank: MaterialTextView = view.findViewById(R.id.record_LBL_rank)
        val record_LBL_score: MaterialTextView = view.findViewById(R.id.record_LBL_score)
        val record_LBL_distance: MaterialTextView = view.findViewById(R.id.record_LBL_distance)
        val record_LBL_coins: MaterialTextView = view.findViewById(R.id.record_LBL_coins)
        val record_LBL_date: MaterialTextView = view.findViewById(R.id.record_LBL_date)
    }

    fun setRecords(newRecords: List<Record>) {
        records = newRecords
        notifyDataSetChanged()
    }

    /** Marks the row of this record and returns its position. */
    fun select(record: Record): Int {
        val previous = selected
        selected = records.indexOf(record)
        if (previous != RecyclerView.NO_POSITION) notifyItemChanged(previous)
        notifyItemChanged(selected)
        return selected
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = RecordViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_record, parent, false)
    )

    override fun getItemCount(): Int = records.size

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        val record = records[position]
        val context = holder.itemView.context
        holder.record_LBL_rank.text = (position + 1).toString()
        holder.record_LBL_score.text = record.score.toString()
        holder.record_LBL_distance.text = context.getString(R.string.distance_format, record.distance)
        holder.record_LBL_coins.text = record.coins.toString()
        holder.record_LBL_date.text = dateFormat.format(Date(record.time))
        holder.itemView.setBackgroundColor(
            if (position == selected) ContextCompat.getColor(context, R.color.row_selected)
            else Color.TRANSPARENT
        )
        holder.itemView.setOnClickListener { onClick(record) }
    }
}
