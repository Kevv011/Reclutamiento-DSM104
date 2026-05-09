package com.example.reclutamiento_desafio3dsm104.ui.jobs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.reclutamiento_desafio3dsm104.data.remote.models.JobResponse
import com.example.reclutamiento_desafio3dsm104.databinding.ItemJobBinding

class JobAdapter(private val onApplyClick: (JobResponse) -> Unit) :
    ListAdapter<JobResponse, JobAdapter.JobViewHolder>(JobDiffCallback()) {

    private var appliedJobIds: Set<String> = emptySet()

    fun setAppliedJobIds(ids: Set<String>) {
        appliedJobIds = ids
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val binding = ItemJobBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return JobViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class JobViewHolder(private val binding: ItemJobBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(job: JobResponse) {
            binding.tvJobTitle.text = job.title
            binding.tvCompany.text = job.company
            binding.tvLocation.text = job.location ?: "N/A"
            binding.tvJobType.text = job.type ?: "N/A"
            binding.tvSalary.text = "$${job.salary}"

            val alreadyApplied = appliedJobIds.contains(job.id.toString())
            binding.btnApply.visibility = if (alreadyApplied) android.view.View.GONE else android.view.View.VISIBLE
            binding.tvAlreadyApplied.visibility = if (alreadyApplied) android.view.View.VISIBLE else android.view.View.GONE

            binding.btnApply.setOnClickListener {
                onApplyClick(job)
            }
        }
    }

    class JobDiffCallback : DiffUtil.ItemCallback<JobResponse>() {
        override fun areItemsTheSame(oldItem: JobResponse, newItem: JobResponse): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: JobResponse, newItem: JobResponse): Boolean {
            return oldItem == newItem
        }
    }
}
