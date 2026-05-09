package com.example.reclutamiento_desafio3dsm104.ui.applications

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.reclutamiento_desafio3dsm104.R
import com.example.reclutamiento_desafio3dsm104.data.local.entities.ApplicationEntity
import com.example.reclutamiento_desafio3dsm104.databinding.ItemApplicationReviewBinding

class ApplicationReviewAdapter(
    private val onAction: (ApplicationEntity, String, String) -> Unit
) : ListAdapter<ApplicationEntity, ApplicationReviewAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemApplicationReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemApplicationReviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(application: ApplicationEntity) {
            val context = binding.root.context
            binding.tvJobTitle.text = application.jobTitle
            binding.tvCompany.text = application.company
            binding.tvStatus.text = application.status
            binding.tvCandidateEmail.text = context.getString(R.string.correo_prefix, application.candidateEmail)
            binding.etObservations.setText(application.observations ?: "")

            val isPending = application.status.equals("Pendiente", ignoreCase = true)
            binding.btnApprove.visibility = if (isPending) android.view.View.VISIBLE else android.view.View.GONE
            binding.btnReject.visibility = if (isPending) android.view.View.VISIBLE else android.view.View.GONE
            binding.tilObservations.visibility = if (isPending) android.view.View.VISIBLE else android.view.View.GONE

            binding.btnApprove.setOnClickListener {
                onAction(application, "Aprobada", binding.etObservations.text.toString())
            }

            binding.btnReject.setOnClickListener {
                onAction(application, "Rechazada", binding.etObservations.text.toString())
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ApplicationEntity>() {
        override fun areItemsTheSame(oldItem: ApplicationEntity, newItem: ApplicationEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ApplicationEntity, newItem: ApplicationEntity): Boolean {
            return oldItem == newItem
        }
    }
}
