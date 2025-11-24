package com.example.sleepwell.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sleepwell.R
import com.example.sleepwell.models.Goal
import com.example.sleepwell.utils.GoalUtils
import com.example.sleepwell.utils.SleepUtils

class GoalHistoryAdapter : ListAdapter<Goal, GoalHistoryAdapter.GoalViewHolder>(GoalDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_goal_history, parent, false)
        return GoalViewHolder(view)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class GoalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvGoalPeriod: TextView = itemView.findViewById(R.id.tv_goal_period)
        private val tvGoalTarget: TextView = itemView.findViewById(R.id.tv_goal_target)
        private val tvGoalStatus: TextView = itemView.findViewById(R.id.tv_goal_status)
        private val imgGoalStatus: ImageView = itemView.findViewById(R.id.img_goal_status)

        fun bind(goal: Goal) {
            // Période
            tvGoalPeriod.text = GoalUtils.formatGoalPeriod(goal)

            // Objectif
            val durationText = SleepUtils.formatDuration(goal.targetDuration)
            tvGoalTarget.text = "Objectif: $durationText · ${goal.targetQuality}%"

            // Statut
            if (goal.achieved) {
                tvGoalStatus.text = "✓ Atteint"
                tvGoalStatus.setTextColor(itemView.context.getColor(R.color.quality_excellent))
                imgGoalStatus.setImageResource(R.drawable.ic_check_circle)
                imgGoalStatus.setColorFilter(itemView.context.getColor(R.color.quality_excellent))
            } else {
                tvGoalStatus.text = "✗ Non atteint"
                tvGoalStatus.setTextColor(itemView.context.getColor(R.color.quality_poor))
                imgGoalStatus.setImageResource(R.drawable.ic_cancel)
                imgGoalStatus.setColorFilter(itemView.context.getColor(R.color.quality_poor))
            }
        }
    }

    class GoalDiffCallback : DiffUtil.ItemCallback<Goal>() {
        override fun areItemsTheSame(oldItem: Goal, newItem: Goal): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Goal, newItem: Goal): Boolean {
            return oldItem == newItem
        }
    }
}