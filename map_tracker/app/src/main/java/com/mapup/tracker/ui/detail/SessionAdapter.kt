package com.mapup.tracker.ui.detail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mapup.tracker.R
import com.mapup.tracker.data.local.SessionEntity
import java.util.Date

class SessionAdapter(
    private val onClick: (SessionEntity) -> Unit
) : ListAdapter<SessionEntity, SessionAdapter.SessionViewHolder>(DIFF) {

    companion object {

        val DIFF = object : DiffUtil.ItemCallback<SessionEntity>() {

            override fun areItemsTheSame(
                oldItem: SessionEntity,
                newItem: SessionEntity
            ): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: SessionEntity,
                newItem: SessionEntity
            ): Boolean {
                return oldItem == newItem
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_session, parent, false)

        return SessionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    // =====================================================

    inner class SessionViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val txtSessionId: TextView = view.findViewById(R.id.txtSessionId)
        private val txtStartTime: TextView = view.findViewById(R.id.txtStartTime)
        private val txtDistance: TextView = view.findViewById(R.id.txtDistance)

        fun bind(session: SessionEntity) {

            txtSessionId.text = "Session #${session.id}"

            val date = Date(session.startTime)
            txtStartTime.text = "Start: $date"

            txtDistance.text = "Distance: ${"%.2f".format(session.distance)} meters"

            itemView.setOnClickListener {
                onClick(session)
            }
        }
    }
}
