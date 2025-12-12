package com.fabian.homefitpointsandroid.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fabian.homefitpointsandroid.R

class StatsAdapter(private val stats: List<Pair<String, Int>>) :
    RecyclerView.Adapter<StatsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.text1)
        val tvCount: TextView = view.findViewById(R.id.text2)
        val ivIcon: ImageView = view.findViewById(R.id.icon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_stat_row, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (name, count) = stats[position]

        holder.tvName.text = name
        holder.tvCount.text = "$count"

        if (position == 0) {
            holder.ivIcon.setColorFilter(Color.parseColor("#FFD700"))
        } else {
            holder.ivIcon.setColorFilter(Color.GRAY)
        }
    }

    override fun getItemCount() = stats.size
}