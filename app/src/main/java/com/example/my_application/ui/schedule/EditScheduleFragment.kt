package com.example.my_application.ui.schedule

import android.app.TimePickerDialog
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.my_application.R
import com.example.my_application.databinding.FragmentEditScheduleBinding
import java.time.LocalDate
import java.time.LocalTime
import androidx.core.widget.doAfterTextChanged
import java.time.Duration

class EditScheduleFragment : Fragment() {

    private var _binding: FragmentEditScheduleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditScheduleViewModel by viewModels()

    private var scheduleId = 0L
    private var scheduleDate: LocalDate = LocalDate.now()
    private var startTime: LocalTime = LocalTime.of(8, 0)
    private var endTime: LocalTime? = null
    private var updatingDuration = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        scheduleId = arguments?.getLong("scheduleId") ?: 0L
        styleTimeButton(binding.btnEditStartTime)
        styleTimeButton(binding.btnEditEndTime)
        updateTimeTexts()
        setupListeners()
        setupObservers()
        viewModel.loadSchedule(scheduleId)
    }

    private fun setupListeners() {
        binding.btnEditStartTime.setOnClickListener {
            pickTime(startTime) {
                startTime = it
                syncEndTimeFromDuration()
            }
        }
        binding.btnEditEndTime.setOnClickListener {
            pickTime(endTime ?: startTime) {
                endTime = it
                syncDurationFromTimes()
                updateTimeTexts()
            }
        }
        binding.etEditDuration.doAfterTextChanged { text ->
            if (updatingDuration) return@doAfterTextChanged
            syncEndTimeFromDuration(text?.toString())
        }
        binding.btnSaveSchedule.setOnClickListener { save() }
        binding.btnCancelEdit.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun pickTime(initial: LocalTime, onPicked: (LocalTime) -> Unit) {
        TimePickerDialog(
            requireContext(),
            { _, hour, minute -> onPicked(LocalTime.of(hour, minute)) },
            initial.hour,
            initial.minute,
            true
        ).show()
    }

    private fun updateTimeTexts() {
        binding.btnEditStartTime.text = startTime.toString()
        binding.btnEditEndTime.text = endTime?.toString() ?: "Not set"
    }

    private fun syncEndTimeFromDuration(value: String? = binding.etEditDuration.text.toString()) {
        val minutes = value?.toIntOrNull()
        endTime = minutes?.takeIf { it > 0 }?.let { startTime.plusMinutes(it.toLong()) }
        updateTimeTexts()
    }

    private fun syncDurationFromTimes() {
        val end = endTime ?: return
        val minutes = Duration.between(startTime, end).toMinutes()
        if (minutes > 0) {
            updatingDuration = true
            binding.etEditDuration.setText(minutes.toString())
            updatingDuration = false
        } else {
            updatingDuration = true
            binding.etEditDuration.text?.clear()
            updatingDuration = false
        }
    }

    private fun styleTimeButton(button: Button) {
        button.background = GradientDrawable().apply {
            setColor(ContextCompat.getColor(requireContext(), R.color.progr3ss_dark_green))
            cornerRadius = dp(14).toFloat()
            setStroke(dp(1), ContextCompat.getColor(requireContext(), R.color.progr3ss_green))
        }
        button.backgroundTintList = null
        button.stateListAnimator = null
        button.setTextColor(ContextCompat.getColor(requireContext(), R.color.progr3ss_green))
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun save() {
        val end = endTime
        if (end != null && !end.isAfter(startTime)) {
            Toast.makeText(requireContext(), "End time must be after start time", Toast.LENGTH_SHORT).show()
            return
        }
        val durationText = binding.etEditDuration.text.toString()
        val duration = durationText.toIntOrNull()
        if (durationText.isNotBlank() && (duration == null || duration <= 0)) {
            Toast.makeText(requireContext(), "Enter a valid duration", Toast.LENGTH_SHORT).show()
            return
        }
        val status = when (binding.rgStatus.checkedRadioButtonId) {
            R.id.rbCompleted -> "Completed"
            R.id.rbSkipped -> "Skipped"
            else -> "Planned"
        }
        val notes = binding.etEditNotes.text.toString()
        viewModel.save(scheduleId, scheduleDate, startTime, end, duration, status, notes)
    }

    private fun setupObservers() {
        viewModel.schedule.observe(viewLifecycleOwner) { result ->
            result.onSuccess { schedule ->
                scheduleDate = schedule.startTime?.toLocalDate() ?: LocalDate.now()
                startTime = schedule.startTime?.toLocalTime() ?: startTime
                endTime = schedule.endTime?.toLocalTime()
                val duration = schedule.durationMinutes
                if (endTime == null && duration != null && duration > 0) {
                    endTime = startTime.plusMinutes(duration.toLong())
                }
                updateTimeTexts()
                updatingDuration = true
                binding.etEditDuration.setText(duration?.toString() ?: "")
                updatingDuration = false
                binding.etEditNotes.setText(schedule.notes ?: "")
                binding.rgStatus.check(
                    when (schedule.status?.lowercase()) {
                        "completed" -> R.id.rbCompleted
                        "skipped" -> R.id.rbSkipped
                        else -> R.id.rbPlanned
                    }
                )
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.saveResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), "Schedule updated", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}