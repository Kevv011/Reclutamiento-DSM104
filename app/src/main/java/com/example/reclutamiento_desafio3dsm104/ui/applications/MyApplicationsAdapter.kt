package com.example.reclutamiento_desafio3dsm104.ui.applications

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.reclutamiento_desafio3dsm104.R
import com.example.reclutamiento_desafio3dsm104.data.local.entities.ApplicationEntity
import com.example.reclutamiento_desafio3dsm104.databinding.ItemMyApplicationBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyApplicationsAdapter : ListAdapter<ApplicationEntity, MyApplicationsAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMyApplicationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemMyApplicationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(application: ApplicationEntity) {
            val context = binding.root.context
            binding.tvJobTitle.text = application.jobTitle
            binding.tvCompany.text = application.company
            binding.tvStatus.text = application.status
            
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val dateStr = sdf.format(Date(application.applicationDate))
            binding.tvDate.text = context.getString(R.string.aplicado_el, dateStr)

            if (!application.observations.isNullOrBlank()) {
                binding.tvObservations.visibility = View.VISIBLE
                binding.tvObservations.text = context.getString(R.string.observacion_prefix, application.observations)
            } else {
                binding.tvObservations.visibility = View.GONE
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
