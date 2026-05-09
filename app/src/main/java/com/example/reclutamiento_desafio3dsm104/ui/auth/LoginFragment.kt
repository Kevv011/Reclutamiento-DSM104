package com.example.reclutamiento_desafio3dsm104.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.reclutamiento_desafio3dsm104.R
import com.example.reclutamiento_desafio3dsm104.databinding.FragmentLoginBinding
import com.example.reclutamiento_desafio3dsm104.viewmodel.AuthState
import com.example.reclutamiento_desafio3dsm104.viewmodel.AuthViewModel
import com.google.android.material.snackbar.Snackbar

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    
    private val authViewModel: AuthViewModel by activityViewModels {
        AuthViewModel.Factory(requireActivity().application)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupObservers()
        
        binding.tvGoToRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            if (validateFields(email, password)) {
                authViewModel.login(email, password)
            }
        }
    }

    private fun validateFields(email: String, password: String): Boolean {
        var isValid = true
        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.email_required)
            isValid = false
        } else {
            binding.tilEmail.error = null
        }
        
        if (password.isEmpty()) {
            binding.tilPassword.error = getString(R.string.password_length)
            isValid = false
        } else {
            binding.tilPassword.error = null
        }
        return isValid
    }

    private fun setupObservers() {
        authViewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.Loading -> {
                    binding.btnLogin.isEnabled = false
                }
                is AuthState.Success -> {
                    binding.btnLogin.isEnabled = true
                    // Navigation is handled by MainActivity observing currentUser
                }
                is AuthState.Error -> {
                    binding.btnLogin.isEnabled = true
                    showSnackbar(state.message, isError = true)
                }
                else -> {
                    binding.btnLogin.isEnabled = true
                }
            }
        }
    }

    private fun showSnackbar(message: String, isError: Boolean) {
        val snackbar = Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
        if (isError) {
            snackbar.setBackgroundTint(resources.getColor(R.color.error_red, null))
        } else {
            snackbar.setBackgroundTint(resources.getColor(R.color.success_green, null))
        }
        snackbar.setTextColor(resources.getColor(R.color.on_primary, null))
        snackbar.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}