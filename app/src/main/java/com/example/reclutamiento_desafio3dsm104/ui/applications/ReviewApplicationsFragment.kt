package com.example.reclutamiento_desafio3dsm104.ui.applications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reclutamiento_desafio3dsm104.R
import com.example.reclutamiento_desafio3dsm104.data.local.database.AppDatabase
import com.example.reclutamiento_desafio3dsm104.databinding.FragmentReviewApplicationsBinding
import com.example.reclutamiento_desafio3dsm104.viewmodel.ReviewViewModel

class ReviewApplicationsFragment : Fragment() {

    private var _binding: FragmentReviewApplicationsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReviewViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        ReviewViewModel.Factory(database.applicationDao())
    }

    private lateinit var reviewAdapter: ApplicationReviewAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReviewApplicationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupToolbar()
        setupObservers()

        viewModel.fetchAllApplications()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        reviewAdapter = ApplicationReviewAdapter { application, newStatus, observations ->
            viewModel.updateStatus(application, newStatus, observations)
        }

        binding.rvReview.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reviewAdapter
        }
    }

    private fun setupObservers() {
        viewModel.applications.observe(viewLifecycleOwner) { apps ->
            reviewAdapter.submitList(apps)
            binding.tvEmpty.isVisible = apps.isEmpty()
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.isVisible = isLoading
        }

        viewModel.actionResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), R.string.status_updated, Toast.LENGTH_SHORT).show()
            }
            result.onFailure {
                Toast.makeText(requireContext(), R.string.update_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
