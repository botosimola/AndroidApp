package com.example.my_application.ui.schedule

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.my_application.R
import com.example.my_application.databinding.FragmentScheduleDetailsBinding
import com.example.my_application.model.ProgressResponseDto
import com.example.my_application.model.ScheduleResponse
import java.time.format.DateTimeFormatter
import androidx.navigation.fragment.findNavController
import com.example.my_application.utils.HabitUnits
import android.widget.PopupMenu
import androidx.appcompat.app.AlertDialog

class ScheduleDetailsFragment : Fragment() {

    private var _binding: FragmentScheduleDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ScheduleDetailsViewModel by viewModels()
    private var currentCategory: String? = null

    private var scheduleId = 0L
    private var currentNotes: String = ""
    private var autoCompleteTried = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        scheduleId = arguments?.getLong("scheduleId") ?: 0L
        binding.tvDetailTitle.text = arguments?.getString("habitName") ?: "Schedule"

        setupObservers()
        viewModel.loadSchedule(scheduleId)

        binding.btnAddProgress.setOnClickListener {
            val args = Bundle().apply {
                putLong("scheduleId", scheduleId)
                putString("categoryName", currentCategory)
            }
            findNavController().navigate(
                R.id.action_scheduleDetailsFragment_to_addProgressFragment,
                args
            )
        }
        binding.btnMenu.setOnClickListener { anchor ->
            PopupMenu(requireContext(), anchor).apply {
                menu.add(0, 1, 0, "Edit")
                menu.add(0, 2, 1, "Delete")
                setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        1 -> {
                            val args = Bundle().apply { putLong("scheduleId", scheduleId) }
                            findNavController().navigate(
                                R.id.action_scheduleDetailsFragment_to_editScheduleFragment,
                                args
                            )
                        }
                        2 -> showDeleteDialog(scheduleId)
                    }
                    true
                }
                show()
            }
        }
        binding.btnEditNotes.setOnClickListener { setNotesEditMode(true) }
        binding.btnCancelNotes.setOnClickListener { setNotesEditMode(false) }
        binding.btnSaveNotes.setOnClickListener {
            viewModel.saveNotes(scheduleId, binding.etNotes.text.toString())
        }

    }

    private fun setupObservers() {
        viewModel.schedule.observe(viewLifecycleOwner) { result ->
            result.onSuccess { schedule ->
                showSchedule(schedule)
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.deleteResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), "Schedule deleted", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.notesResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                setNotesEditMode(false)
                viewModel.loadSchedule(scheduleId)
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showSchedule(schedule: ScheduleResponse) {
        val time = schedule.startTime?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "--:--"
        binding.tvDetailTitle.text = schedule.habit?.name ?: "Schedule"
        binding.tvDetailTime.text = "Start: $time"
        binding.tvHabitDescription.text =
            schedule.habit?.description?.takeIf { it.isNotBlank() } ?: "No description"
        binding.tvHabitGoal.text = "Goal: ${schedule.habit?.goal ?: "-"}"
        currentNotes = schedule.notes.orEmpty()
        binding.tvNotes.text = schedule.notes?.takeIf { it.isNotBlank() } ?: "No notes"

        val progress = schedule.progress.orEmpty()
        val category = schedule.habit?.category?.name
        currentCategory = category
        val unit = HabitUnits.unitFor(category)
        val logged = progress.sumOf { it.loggedTime ?: 0.0 }
        val duration = schedule.durationMinutes
        val done = schedule.status.equals("Completed", ignoreCase = true) ||
                progress.any { it.isCompleted == true }

        if (HabitUnits.isTime(category) && duration != null && duration > 0) {
            val percent = ((logged / duration) * 100).toInt().coerceIn(0, 100)
            binding.progressDetail.progress = percent
            binding.tvProgressText.text = "$percent%  (${logged.toInt()} / $duration min)"
            val status = schedule.status.orEmpty()
            if (percent >= 100 &&
                !status.equals("Completed", ignoreCase = true) &&
                !status.equals("Skipped", ignoreCase = true) &&
                !autoCompleteTried
            ) {
                autoCompleteTried = true
                viewModel.markCompleted(scheduleId)
            }
        } else {
            binding.progressDetail.progress = if (done) 100 else 0
            binding.tvProgressText.text = when {
                logged > 0 -> "Total: ${logged.toInt()} $unit" + if (done) "  •  Completed" else ""
                done -> "Completed"
                else -> "No progress yet"
            }
        }

        showRecentActivities(progress, unit)
    }

    private fun showRecentActivities(list: List<ProgressResponseDto>, unit: String) {
        binding.llRecentActivities.removeAllViews()
        val pad = (8 * resources.displayMetrics.density).toInt()

        if (list.isEmpty()) {
            binding.llRecentActivities.addView(activityText("No activity yet", pad))
            return
        }
        list.sortedByDescending { it.date }.take(10).forEach { item ->
            val date = item.date?.take(10) ?: "-"
            val amount = item.loggedTime?.toInt()?.let { "  •  $it $unit" } ?: ""
            val note = item.notes?.takeIf { it.isNotBlank() }?.let { "  •  $it" } ?: ""
            binding.llRecentActivities.addView(activityText(date + amount + note, pad))
        }
    }

    private fun activityText(text: String, pad: Int) = TextView(requireContext()).apply {
        this.text = text
        textSize = 14f
        setTextColor(ContextCompat.getColor(requireContext(), R.color.progr3ss_green))
        setPadding(0, pad, 0, pad)
    }
    private fun setNotesEditMode(editing: Boolean) {
        binding.tvNotes.visibility = if (editing) View.GONE else View.VISIBLE
        binding.btnEditNotes.visibility = if (editing) View.GONE else View.VISIBLE
        binding.etNotes.visibility = if (editing) View.VISIBLE else View.GONE
        binding.layoutNotesButtons.visibility = if (editing) View.VISIBLE else View.GONE
        if (editing) {
            binding.etNotes.setText(currentNotes)
            binding.etNotes.setSelection(binding.etNotes.text.length)
            binding.etNotes.requestFocus()
        }
    }

    private fun showDeleteDialog(scheduleId: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete schedule")
            .setMessage("Are you sure?")
            .setPositiveButton("Delete") { _, _ -> viewModel.deleteSchedule(scheduleId) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}