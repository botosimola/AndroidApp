package com.example.my_application.ui.auth

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.my_application.R
import com.example.my_application.databinding.FragmentRegisterBinding
import com.example.my_application.utils.SessionManager

class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.loginModeButton.setOnClickListener {
            findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
        }

        binding.usernameInput.doOnTextChanged { _, _, _, _ ->
            binding.usernameInput.setBackgroundResource(R.drawable.login_input_background)
        }
        binding.emailInput.doOnTextChanged { _, _, _, _ ->
            binding.emailInput.setBackgroundResource(R.drawable.login_input_background)
        }
        binding.passwordInput.doOnTextChanged { _, _, _, _ ->
            binding.passwordInput.setBackgroundResource(R.drawable.login_input_background)
            binding.confirmPasswordInput.setBackgroundResource(R.drawable.login_input_background)
            binding.tvPasswordError.visibility = View.GONE
        }
        binding.confirmPasswordInput.doOnTextChanged { _, _, _, _ ->
            binding.passwordInput.setBackgroundResource(R.drawable.login_input_background)
            binding.confirmPasswordInput.setBackgroundResource(R.drawable.login_input_background)
            binding.tvPasswordError.visibility = View.GONE
        }

        binding.btnRegister.setOnClickListener {
            val username = binding.usernameInput.text.toString().trim()
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString()
            val confirmation = binding.confirmPasswordInput.text.toString()

            binding.usernameInput.setBackgroundResource(R.drawable.login_input_background)
            binding.emailInput.setBackgroundResource(R.drawable.login_input_background)
            binding.passwordInput.setBackgroundResource(R.drawable.login_input_background)
            binding.confirmPasswordInput.setBackgroundResource(R.drawable.login_input_background)
            binding.tvPasswordError.visibility = View.GONE

            var valid = true
            if (username.isEmpty()) {
                binding.usernameInput.setBackgroundResource(R.drawable.login_input_error_background)
                valid = false
            }
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.emailInput.setBackgroundResource(R.drawable.login_input_error_background)
                valid = false
            }
            if (password.isEmpty()) {
                binding.passwordInput.setBackgroundResource(R.drawable.login_input_error_background)
                valid = false
            }
            if (confirmation.isEmpty() || confirmation != password) {
                binding.passwordInput.setBackgroundResource(R.drawable.login_input_error_background)
                binding.confirmPasswordInput.setBackgroundResource(R.drawable.login_input_error_background)
                binding.tvPasswordError.text =
                    if (confirmation.isEmpty()) "Please confirm your password" else "Passwords do not match"
                binding.tvPasswordError.visibility = View.VISIBLE
                valid = false
            }

            if (valid) viewModel.register(username, email, password)
        }

        viewModel.authResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { authResponse ->
                SessionManager(requireContext().applicationContext)
                    .saveTokens(authResponse.tokens.accessToken, authResponse.tokens.refreshToken)
                Toast.makeText(requireContext(), "Registration successful", Toast.LENGTH_LONG).show()
                findNavController().navigate(R.id.action_registerFragment_to_homeFragment)
            }.onFailure { error ->
                val message = error.message.orEmpty()
                if (message.contains("HTTP_400") || message.contains("HTTP_422") || message.contains("HTTP_409")) {
                    binding.emailInput.setBackgroundResource(R.drawable.login_input_error_background)
                } else {
                    binding.usernameInput.setBackgroundResource(R.drawable.login_input_error_background)
                    binding.emailInput.setBackgroundResource(R.drawable.login_input_error_background)
                }
                Toast.makeText(requireContext(), "Registration failed", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}