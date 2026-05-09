package com.example.reclutamiento_desafio3dsm104.ui.applications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reclutamiento_desafio3dsm104.data.local.database.AppDatabase
import com.example.reclutamiento_desafio3dsm104.data.remote.api.RetrofitClient
import com.example.reclutamiento_desafio3dsm104.data.repository.JobRepository
import com.example.reclutamiento_desafio3dsm104.databinding.FragmentMyApplicationsBinding
import com.example.reclutamiento_desafio3dsm104.viewmodel.ApplicationViewModel
import com.example.reclutamiento_desafio3dsm104.viewmodel.AuthViewModel

class MyApplicationsFragment : Fragment() {

    private var _binding: FragmentMyApplicationsBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by activityViewModels {
        AuthViewModel.Factory(requireActivity().application)
    }

    private val viewModel: ApplicationViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = JobRepository(RetrofitClient.instance, database.applicationDao())
        ApplicationViewModel.Factory(repository)
    }

    private lateinit var adapter: MyApplicationsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyApplicationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupToolbar()
        setupObservers()

        authViewModel.currentUser.value?.uid?.let { uid ->
            viewModel.fetchMyApplications(uid)
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        adapter = MyApplicationsAdapter()
        binding.rvMyApplications.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = this@MyApplicationsFragment.adapter
        }
    }

    private fun setupObservers() {
        viewModel.myApplications.observe(viewLifecycleOwner) { apps ->
            adapter.submitList(apps)
            binding.tvEmpty.isVisible = apps.isEmpty()
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.isVisible = isLoading
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
