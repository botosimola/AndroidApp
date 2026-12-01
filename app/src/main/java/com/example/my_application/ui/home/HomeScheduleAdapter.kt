package com.example.my_application.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.my_application.R
import com.example.my_application.databinding.ItemHomeScheduleBinding
import com.example.my_application.databinding.ItemScheduleSectionBinding
import com.example.my_application.model.ScheduleResponse
import java.time.format.DateTimeFormatter

sealed class HomeScheduleRow {
    data class Section(val title: String) : HomeScheduleRow()
    data class Schedule(val schedule: ScheduleResponse) : HomeScheduleRow()
}

class HomeScheduleAdapter(
    private val onScheduleClick: (ScheduleResponse) -> Unit,
    private val onStatusChanged: (ScheduleResponse, Boolean) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val rows = mutableListOf<HomeScheduleRow>()

    fun submitSchedules(schedules: List<ScheduleResponse>) {
        val sorted = schedules.sortedBy { it.startTime }
        rows.clear()
        val groups = sorted.groupBy { schedule ->
            val hour = schedule.startTime?.hour
            when {
                hour == null -> "Night"
                hour < 12 -> "Morning"
                hour < 18 -> "Afternoon"
                else -> "Night"
            }
        }
        for (sectionName in listOf("Morning", "Afternoon", "Night")) {
            val sectionSchedules = groups[sectionName].orEmpty()
            if (sectionSchedules.isNotEmpty()) {
                rows += HomeScheduleRow.Section(sectionName)
                rows += sectionSchedules.map { HomeScheduleRow.Schedule(it) }
            }
        }
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int) =
        if (rows[position] is HomeScheduleRow.Section) 0 else 1

    override fun getItemCount() = rows.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == 0) {
            SectionViewHolder(ItemScheduleSectionBinding.inflate(inflater, parent, false))
        } else {
            ScheduleViewHolder(ItemHomeScheduleBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is HomeScheduleRow.Section -> (holder as SectionViewHolder).bind(row.title)
            is HomeScheduleRow.Schedule -> (holder as ScheduleViewHolder).bind(row.schedule)
        }
    }

    class SectionViewHolder(private val binding: ItemScheduleSectionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(title: String) {
            binding.tvSection.text = title
        }
    }

    inner class ScheduleViewHolder(private val binding: ItemHomeScheduleBinding) : RecyclerView.ViewHolder(binding.root) {
        private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

        fun bind(item: ScheduleResponse) {
            binding.tvTitle.text = item.habit?.name ?: "Unknown Habit"
            binding.tvTime.text = item.startTime?.format(timeFormat) ?: "--:--"

            binding.statusCheck.setOnCheckedChangeListener(null)
            binding.statusCheck.isChecked = item.status.equals("Completed", ignoreCase = true)

            val iconRes = when (item.habit?.category?.name?.lowercase()) {
                "exercise" -> R.drawable.ic_gym
                "reading" -> R.drawable.ic_read
                "study" -> R.drawable.ic_code
                "hydration" -> R.drawable.ic_water
                "writing" -> R.drawable.ic_write
                "running" -> R.drawable.ic_run
                else -> R.drawable.ic_other
            }
            binding.ivIcon.setImageResource(iconRes)

            binding.statusCheck.setOnCheckedChangeListener { _, isChecked ->
                onStatusChanged(item, isChecked)
            }
            binding.root.setOnClickListener { onScheduleClick(item) }
        }
    }
}
