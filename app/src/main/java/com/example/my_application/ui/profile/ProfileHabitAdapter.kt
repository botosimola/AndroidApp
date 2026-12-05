package com.example.my_application.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.my_application.R
import com.example.my_application.databinding.ItemProfileHabitBinding
import com.example.my_application.model.HabitResponse

class ProfileHabitAdapter : RecyclerView.Adapter<ProfileHabitAdapter.ViewHolder>() {

    private val habits = mutableListOf<HabitResponse>()
    private var percents: Map<Long, Int> = emptyMap()

    fun submitHabits(list: List<HabitResponse>) {
        habits.clear()
        habits.addAll(list.sortedByDescending { it.created_at })
        notifyDataSetChanged()
    }

    fun submitProgress(map: Map<Long, Int>) {
        percents = map
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            ItemProfileHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun getItemCount() = habits.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val habit = habits[position]
        holder.bind(habit, percents[habit.id] ?: 0)
    }

    class ViewHolder(private val binding: ItemProfileHabitBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(habit: HabitResponse, percent: Int) {
            binding.tvHabitName.text = habit.name
            binding.progressHabit.progress = percent
            binding.tvHabitPercent.text = "$percent%"
            binding.ivHabitIcon.setImageResource(
                when (habit.category.name.lowercase()) {
                    "exercise" -> R.drawable.ic_gym
                    "reading" -> R.drawable.ic_read
                    "study" -> R.drawable.ic_code
                    "hydration" -> R.drawable.ic_water
                    "writing" -> R.drawable.ic_write
                    "running" -> R.drawable.ic_run
                    else -> R.drawable.ic_other
                }
            )
        }
    }
}