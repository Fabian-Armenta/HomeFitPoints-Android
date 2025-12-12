package com.fabian.homefitpointsandroid.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.fabian.homefitpointsandroid.R
import com.fabian.homefitpointsandroid.models.HomeItem
import com.fabian.homefitpointsandroid.models.Routine

class RoutineAdapter(
    private val items: List<HomeItem>,
    private val onClick: (Routine) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ROUTINE = 1
    }

    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvHeaderTitle: TextView = view.findViewById(R.id.tvHeaderTitle)
    }

    class RoutineViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardView: CardView = view.findViewById(R.id.cardView)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val ivLock: ImageView = view.findViewById(R.id.ivLock)
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is HomeItem.Header -> TYPE_HEADER
            is HomeItem.RoutineItem -> TYPE_ROUTINE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_header, parent, false)
            HeaderViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_routine, parent, false)
            RoutineViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is HomeItem.Header -> {
                val headerHolder = holder as HeaderViewHolder
                headerHolder.tvHeaderTitle.text = headerHolder.itemView.context.getString(item.titleRes)
            }
            is HomeItem.RoutineItem -> {
                val routineHolder = holder as RoutineViewHolder
                val routine = item.routine
                val context = routineHolder.itemView.context

                routineHolder.tvTitle.text = context.getString(routine.titleRes)


                if (routine.isLocked) {
                    routineHolder.tvStatus.text = context.getString(R.string.routine_status_locked, routine.requiredPts)
                    routineHolder.tvStatus.setTextColor(Color.GRAY)
                    routineHolder.ivLock.visibility = View.VISIBLE
                    routineHolder.cardView.alpha = 0.6f
                } else {
                    routineHolder.tvStatus.text = context.getString(R.string.routine_status_available, routine.durationMinutes)
                    routineHolder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.white))
                    routineHolder.ivLock.visibility = View.GONE
                    routineHolder.cardView.alpha = 1.0f
                }

                routineHolder.itemView.setOnClickListener { onClick(routine) }
            }
        }
    }

    override fun getItemCount() = items.size
}