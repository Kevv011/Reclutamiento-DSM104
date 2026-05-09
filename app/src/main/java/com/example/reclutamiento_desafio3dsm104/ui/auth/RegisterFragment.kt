package com.example.reclutamiento_desafio3dsm104.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.reclutamiento_desafio3dsm104.R
import com.example.reclutamiento_desafio3dsm104.databinding.FragmentRegisterBinding
import com.example.reclutamiento_desafio3dsm104.viewmodel.AuthState
import com.example.reclutamiento_desafio3dsm104.viewmodel.AuthViewModel
import com.google.android.material.snackbar.Snackbar

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    
    private val authViewModel: AuthViewModel by activityViewModels {
        AuthViewModel.Factory(requireActivity().application)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        
        // Setup Dropdown
        val roles = arrayOf(getString(R.string.role_candidate), getString(R.string.role_interviewer))
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, roles)
        binding.actvRole.setAdapter(adapter)

        binding.tvGoToLogin.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val role = binding.actvRole.text.toString().trim()
            
            if (validateFields(name, email, password, role)) {
                authViewModel.register(email, password, role, name)
            }
        }
    }

    private fun validateFields(name: String, email: String, password: String, role: String): Boolean {
        var isValid = true
        if (name.isEmpty()) {
            binding.tilName.error = getString(R.string.name_required)
            isValid = false
        } else {
            binding.tilName.error = null
        }

        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.email_required)
            isValid = false
        } else {
            binding.tilEmail.error = null
        }

        if (password.length < 6) {
            binding.tilPassword.error = getString(R.string.password_length)
            isValid = false
        } else {
            binding.tilPassword.error = null
        }

        if (role.isEmpty()) {
            binding.tilRole.error = getString(R.string.role_required)
            isValid = false
        } else {
            binding.tilRole.error = null
        }
        
        return isValid
    }

    private fun setupObservers() {
        authViewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.Loading -> {
                    binding.btnRegister.isEnabled = false
                }
                is AuthState.Success -> {
                    binding.btnRegister.isEnabled = true
                    // Navigation is handled by MainActivity observing currentUser
                }
                is AuthState.Error -> {
                    binding.btnRegister.isEnabled = true
                    showSnackbar(state.message, isError = true)
                }
                else -> {
                    binding.btnRegister.isEnabled = true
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