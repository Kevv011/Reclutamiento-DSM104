package com.example.reclutamiento_desafio3dsm104.ui.jobs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reclutamiento_desafio3dsm104.R
import com.example.reclutamiento_desafio3dsm104.data.local.database.AppDatabase
import com.example.reclutamiento_desafio3dsm104.data.remote.api.RetrofitClient
import com.example.reclutamiento_desafio3dsm104.data.repository.JobRepository
import com.example.reclutamiento_desafio3dsm104.databinding.FragmentJobListBinding
import com.example.reclutamiento_desafio3dsm104.viewmodel.AuthViewModel
import com.example.reclutamiento_desafio3dsm104.viewmodel.JobViewModel

class JobListFragment : Fragment() {

    private var _binding: FragmentJobListBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by activityViewModels {
        AuthViewModel.Factory(requireActivity().application)
    }

    private val jobViewModel: JobViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = JobRepository(RetrofitClient.instance, database.applicationDao())
        JobViewModel.Factory(repository)
    }

    private lateinit var jobAdapter: JobAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJobListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupToolbar()
        setupObservers()

        jobViewModel.fetchJobs()
        authViewModel.currentUser.value?.uid?.let { uid ->
            jobViewModel.fetchAppliedJobs(uid)
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        jobAdapter = JobAdapter { job ->
            val profile = authViewModel.userProfile.value
            if (profile != null) {
                jobViewModel.applyToJob(profile.uid, profile.email, job)
            } else {
                Toast.makeText(requireContext(), R.string.session_error, Toast.LENGTH_SHORT).show()
            }
        }

        binding.rvJobs.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = jobAdapter
        }
    }

    private fun setupObservers() {
        jobViewModel.jobs.observe(viewLifecycleOwner) { jobs ->
            jobAdapter.submitList(jobs)
        }

        jobViewModel.appliedJobIds.observe(viewLifecycleOwner) { ids ->
            jobAdapter.setAppliedJobIds(ids)
        }

        jobViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.isVisible = isLoading
        }

        jobViewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            if (errorMessage != null) {
                binding.tvError.isVisible = true
                binding.tvError.text = errorMessage
            } else {
                binding.tvError.isVisible = false
            }
        }

        jobViewModel.applicationResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), R.string.application_success, Toast.LENGTH_SHORT).show()
            }
            result.onFailure { exception ->
                val message = if (exception.message == "You have already applied for this position") {
                    getString(R.string.already_applied_error)
                } else {
                    exception.message ?: getString(R.string.application_failed)
                }
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
