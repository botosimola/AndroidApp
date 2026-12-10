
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
import com.example.my_application.databinding.FragmentLoginBinding
import com.example.my_application.utils.SessionManager

class LoginFragment : Fragment() {
    // Binding reference (cleared when view is destroyed)
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate binding
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val sessionManager = SessionManager(requireContext().applicationContext)
        if (sessionManager.fetchAuthToken() != null) {
            findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
            return
        }

        binding.registerModeButton.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }
        binding.emailInput.doOnTextChanged { _, _, _, _ ->
            binding.emailInput.setBackgroundResource(R.drawable.login_input_background)
        }
        binding.passwordInput.doOnTextChanged { _, _, _, _ ->
            binding.passwordInput.setBackgroundResource(R.drawable.login_input_background)
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString()
            binding.emailInput.setBackgroundResource(R.drawable.login_input_background)
            binding.passwordInput.setBackgroundResource(R.drawable.login_input_background)

            var valid = true
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.emailInput.setBackgroundResource(R.drawable.login_input_error_background)
                valid = false
            }
            if (password.isEmpty()) {
                binding.passwordInput.setBackgroundResource(R.drawable.login_input_error_background)
                valid = false
            }
            if (valid) viewModel.login(email, password)
        }

        viewModel.authResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { authResponse ->
                SessionManager(requireContext().applicationContext)
                    .saveTokens(authResponse.tokens.accessToken, authResponse.tokens.refreshToken)
                findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
            }.onFailure { error ->
                val message = error.message.orEmpty()
                when {
                    message.contains("HTTP_401") || message.contains("HTTP_403") ->
                        binding.passwordInput.setBackgroundResource(R.drawable.login_input_error_background)
                    message.contains("HTTP_400") || message.contains("HTTP_404") || message.contains("HTTP_422") ->
                        binding.emailInput.setBackgroundResource(R.drawable.login_input_error_background)
                    else -> {
                        binding.emailInput.setBackgroundResource(R.drawable.login_input_error_background)
                        binding.passwordInput.setBackgroundResource(R.drawable.login_input_error_background)
                    }
                }
                Toast.makeText(requireContext(), "Login failed", Toast.LENGTH_LONG).show()
            }
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}