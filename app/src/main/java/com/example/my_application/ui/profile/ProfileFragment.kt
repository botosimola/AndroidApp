package com.example.my_application.ui.profile

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.my_application.R
import com.example.my_application.databinding.FragmentLoginBinding
import com.example.my_application.databinding.FragmentProfileBinding
import androidx.appcompat.app.AlertDialog
import com.example.my_application.utils.ProfileImages
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
    private val habitAdapter = ProfileHabitAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate binding
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvHabits.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHabits.adapter = habitAdapter
        viewModel.getProfile()
        setupObservers()
        binding.btnAddHabit.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_addHabitFragment)
        }
        binding.btnEditProfile.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_editProfileFragment)
        }
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Log out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log out") { _, _ -> viewModel.logout() }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
    private fun setupObservers(){
        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            profile.onSuccess { profile ->
                binding.tvProfileName.text = profile.username
                binding.tvProfileEmail.text = profile.email
                ProfileImages.load(binding.ivProfileImage, profile.profileImageUrl, profile.profileImageBase64)
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message ?: "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.loggedOut.observe(viewLifecycleOwner) { done ->
            if (done) {
                findNavController().navigate(R.id.action_profileFragment_to_loginFragment)
            }
        }
        viewModel.habits.observe(viewLifecycleOwner) { result ->
            result.onSuccess { list ->
                habitAdapter.submitHabits(list)
                binding.tvNoHabits.visibility =
                    if (list.isEmpty()) View.VISIBLE else View.GONE
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.habitProgress.observe(viewLifecycleOwner) { map ->
            habitAdapter.submitProgress(map)
        }

    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
