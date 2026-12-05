package com.example.my_application.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.my_application.databinding.FragmentEditProfileBinding
import androidx.activity.result.contract.ActivityResultContracts
import com.example.my_application.utils.ProfileImages

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditProfileViewModel by viewModels()
    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) viewModel.uploadImage(uri)
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.loadProfile()
        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        binding.btnSaveProfile.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            if (username.isBlank()) {
                binding.etUsername.error = "Username is required"
                return@setOnClickListener
            }
            viewModel.saveUsername(username)
        }
        binding.btnChangePhoto.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnCancelProfile.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupObservers() {
        viewModel.profile.observe(viewLifecycleOwner) { result ->
            result.onSuccess { profile ->
                binding.etUsername.setText(profile.username)
                binding.tvEditEmail.text = profile.email
                ProfileImages.load(binding.ivEditProfileImage, profile.profileImageUrl)
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.saveResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.uploadResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { profile ->
                Toast.makeText(requireContext(), "Photo updated", Toast.LENGTH_SHORT).show()
                ProfileImages.load(binding.ivEditProfileImage, profile.profileImageUrl)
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