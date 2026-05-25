package com.example.motionsensor

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class AlarmAdapter(private val items: List<AlarmEvent>) :
    RecyclerView.Adapter<AlarmAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate     : TextView = view.findViewById(R.id.tvDate)
        val tvMotion   : TextView = view.findViewById(R.id.tvMotion)
        val tvPinStatus: TextView = view.findViewById(R.id.tvPinStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alarm, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val event = items[position]
        val sdf = SimpleDateFormat("dd MMM yyyy  HH:mm:ss", Locale.getDefault())
        holder.tvDate.text      = sdf.format(Date(event.timestamp))
        holder.tvMotion.text    = "Peak motion: %.2f".format(event.peakMotion)
        holder.tvPinStatus.text = if (event.pinCorrect) "PIN correct" else "Wrong PIN"
        holder.tvPinStatus.setTextColor(
            if (event.pinCorrect)
                android.graphics.Color.parseColor("#16A34A")
            else
                android.graphics.Color.parseColor("#DC2626")
        )
    }

    override fun getItemCount() = items.size
}