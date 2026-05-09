package com.example.reclutamiento_desafio3dsm104.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.reclutamiento_desafio3dsm104.R
import com.example.reclutamiento_desafio3dsm104.databinding.FragmentHomeBinding
import com.example.reclutamiento_desafio3dsm104.viewmodel.AuthViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val authViewModel: AuthViewModel by activityViewModels {
        AuthViewModel.Factory(requireActivity().application)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        authViewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            binding.progressBar.isVisible = profile == null
            
            profile?.let {
                binding.tvWelcomeName.text = getString(R.string.welcome_name, it.name)
                binding.tvRole.text = getString(R.string.role_prefix, it.role)
                
                if (it.role.equals("Candidato", ignoreCase = true)) {
                    binding.candidateView.isVisible = true
                    binding.interviewerView.isVisible = false
                } else if (it.role.equals("Entrevistador", ignoreCase = true)) {
                    binding.candidateView.isVisible = false
                    binding.interviewerView.isVisible = true
                }
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            authViewModel.logout()
        }

        binding.cardJobs.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_jobListFragment)
        }

        binding.cardApplications.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_myApplicationsFragment)
        }

        binding.cardReview.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_reviewApplicationsFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}