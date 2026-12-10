package com.example.my_application.ui.schedule

import android.app.TimePickerDialog
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.my_application.R
import com.example.my_application.databinding.FragmentCreateScheduleBinding
import com.example.my_application.model.HabitResponse
import java.time.LocalTime
import com.example.my_application.utils.HabitUnits

class CreateScheduleFragment : Fragment() {

    private var _binding: FragmentCreateScheduleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CreateScheduleViewModel by viewModels()

    private var habits: List<HabitResponse> = emptyList()
    private var selectedHabitId: Long? = null
    private var selectedTime: LocalTime = LocalTime.of(8, 0)
    private var selectedRepeat = "daily"

    private val repeatOptions: List<Pair<Button, String>>
        get() = listOf(
            binding.btnRepeatEveryDay to "daily",
            binding.btnRepeatWeekdays to "weekdays",
            binding.btnRepeatWeekends to "weekends",
            binding.btnRepeatCustom to "custom"
        )

    private val dayCheckboxes: List<CheckBox>
        get() = listOf(
            binding.checkMonday,
            binding.checkTuesday,
            binding.checkWednesday,
            binding.checkThursday,
            binding.checkFriday,
            binding.checkSaturday,
            binding.checkSunday
        )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateTimeText()
        binding.btnPickTime.background = selectionBackground(
            borderColor = ContextCompat.getColor(requireContext(), R.color.progr3ss_green),
            borderWidthDp = 1
        )
        binding.btnPickTime.backgroundTintList = null
        binding.btnPickTime.stateListAnimator = null
        binding.btnPickTime.setTextColor(
            ContextCompat.getColor(requireContext(), R.color.progr3ss_green)
        )
        updateRepeatSelection()
        setupListeners()
        setupObservers()
        viewModel.loadHabits()
    }

    private fun updateTimeText() {
        binding.btnPickTime.text = selectedTime.toString()
    }

    private fun setupListeners() {
        binding.btnPickTime.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    selectedTime = LocalTime.of(hour, minute)
                    updateTimeText()
                },
                selectedTime.hour,
                selectedTime.minute,
                true
            ).show()
        }
        binding.btnAddHabit.setOnClickListener {
            findNavController().navigate(R.id.action_createScheduleFragment_to_addHabitFragment)
        }

        repeatOptions.forEach { (button, value) ->
            button.setOnClickListener {
                selectedRepeat = value
                updateRepeatSelection()
            }
        }

        binding.btnCreate.setOnClickListener {
            val habitId = selectedHabitId
            if (habitId == null) {
                Toast.makeText(requireContext(), "Choose a habit", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val daysOfWeek = dayCheckboxes.mapIndexedNotNull { index, checkBox ->
                if (checkBox.isChecked) index + 1 else null
            }
            if (selectedRepeat == "custom" && daysOfWeek.isEmpty()) {
                Toast.makeText(requireContext(), "Choose at least one day", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val numberOfWeeks = if (selectedRepeat == "custom") {
                binding.etNumberOfWeeks.text.toString().toIntOrNull()
            } else {
                4
            }
            if (numberOfWeeks == null || numberOfWeeks <= 0) {
                Toast.makeText(requireContext(), "Enter a valid number of weeks", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val typedDuration = binding.etDuration.text.toString().toIntOrNull()
            val category = habits.firstOrNull { it.id == habitId }?.category?.name
            val duration = when {
                typedDuration != null && typedDuration > 0 -> typedDuration
                HabitUnits.isTime(category) -> {
                    Toast.makeText(requireContext(), "Enter a duration (minutes)", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                else -> 15
            }
            viewModel.createSchedule(
                habitId = habitId,
                time = selectedTime,
                repeatPattern = selectedRepeat,
                durationMinutes = duration,
                daysOfWeek = daysOfWeek,
                numberOfWeeks = numberOfWeeks
            )
        }

        binding.btnCancel.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun updateRepeatSelection() {
        val selectedBorder = ContextCompat.getColor(requireContext(), R.color.progr3ss_lime)
        val normalBorder = ContextCompat.getColor(requireContext(), R.color.progr3ss_green)
        repeatOptions.forEach { (button, value) ->
            val selected = value == selectedRepeat
            button.background = selectionBackground(
                borderColor = if (selected) selectedBorder else normalBorder,
                borderWidthDp = if (selected) 3 else 1
            )
            button.backgroundTintList = null
            button.stateListAnimator = null
            button.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.progr3ss_green
                )
            )
        }
        binding.layoutCustomRepeat.visibility =
            if (selectedRepeat == "custom") View.VISIBLE else View.GONE
    }

    private fun setupObservers() {
        viewModel.habits.observe(viewLifecycleOwner) { result ->
            result.onSuccess { list ->
                habits = list
                selectedHabitId = list.firstOrNull()?.id
                showHabits()
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.result.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                findNavController().popBackStack()
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showHabits() {
        binding.gridHabits.removeAllViews()
        val context = requireContext()
        habits.forEachIndexed { index, habit ->
            val tile = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(12), dp(8), dp(12))
                contentDescription = habit.name
                isClickable = true
                isFocusable = true
            }

            val icon = ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
                setImageResource(habitIcon(habit))
                setColorFilter(ContextCompat.getColor(context, R.color.progr3ss_green))
                contentDescription = null
            }
            val name = TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(8)
                }
                gravity = Gravity.CENTER
                text = habit.name
                textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.progr3ss_green))
            }

            tile.addView(icon)
            tile.addView(name)
            tile.setOnClickListener {
                selectedHabitId = habit.id
                updateHabitSelection()
            }

            val params = GridLayout.LayoutParams(
                GridLayout.spec(index / 3),
                GridLayout.spec(index % 3, 1f)
            ).apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                setMargins(dp(4), dp(4), dp(4), dp(4))
            }
            binding.gridHabits.addView(tile, params)
        }
        updateHabitSelection()
    }

    private fun updateHabitSelection() {
        val selectedBorder = ContextCompat.getColor(requireContext(), R.color.progr3ss_lime)
        val normalBorder = ContextCompat.getColor(requireContext(), R.color.progr3ss_green)
        habits.forEachIndexed { index, habit ->
            val selected = habit.id == selectedHabitId
            binding.gridHabits.getChildAt(index)?.background = selectionBackground(
                borderColor = if (selected) selectedBorder else normalBorder,
                borderWidthDp = if (selected) 3 else 1
            )
        }
    }

    private fun selectionBackground(borderColor: Int, borderWidthDp: Int) =
        GradientDrawable().apply {
            setColor(ContextCompat.getColor(requireContext(), R.color.progr3ss_dark_green))
            setCornerRadius(dp(14).toFloat())
            setStroke(dp(borderWidthDp), borderColor)
        }

    private fun habitIcon(habit: HabitResponse): Int =
        when (habit.category.name.lowercase()) {
            "exercise" -> R.drawable.ic_gym
            "reading" -> R.drawable.ic_read
            "study" -> R.drawable.ic_code
            "hydration" -> R.drawable.ic_water
            "writing" -> R.drawable.ic_write
            "running" -> R.drawable.ic_run
            else -> R.drawable.ic_other
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
