package com.example.my_application.ui.schedule

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.my_application.databinding.FragmentAddProgressBinding
import com.example.my_application.utils.HabitUnits

class AddProgressFragment : Fragment() {

    private var _binding: FragmentAddProgressBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddProgressViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val scheduleId = arguments?.getLong("scheduleId") ?: 0L
        val unit = HabitUnits.unitFor(arguments?.getString("categoryName"))
        binding.etLoggedTime.hint = "Amount ($unit)"

        binding.btnSaveProgress.setOnClickListener {
            val loggedTime = binding.etLoggedTime.text.toString().toDoubleOrNull()
            val notes = binding.etProgressNotes.text.toString()
            val completed = binding.checkCompleted.isChecked

            if (loggedTime == null && notes.isBlank() && !completed) {
                Toast.makeText(
                    requireContext(),
                    "Add time, a note, or mark as completed",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            viewModel.saveProgress(scheduleId, loggedTime, notes, completed)
        }

        binding.btnCancelProgress.setOnClickListener {
            findNavController().popBackStack()
        }

        viewModel.result.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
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