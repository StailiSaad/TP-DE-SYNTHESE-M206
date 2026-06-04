package com.example.pharmaciegarde.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pharmaciegarde.databinding.ItemPharmacyBinding
import com.example.pharmaciegarde.model.Pharmacy

class PharmacyAdapter(
    private val onItemClick: (Pharmacy) -> Unit
) : ListAdapter<Pharmacy, PharmacyAdapter.PharmacyViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PharmacyViewHolder {
        val binding = ItemPharmacyBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PharmacyViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: PharmacyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class PharmacyViewHolder(
        private val binding: ItemPharmacyBinding,
        private val onItemClick: (Pharmacy) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(pharmacy: Pharmacy) {
            binding.tvPharmacyName.text = pharmacy.name
            binding.tvPharmacyAddress.text = pharmacy.address
            binding.tvPharmacyPhone.text = pharmacy.phone
            binding.root.setOnClickListener { onItemClick(pharmacy) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Pharmacy>() {
        override fun areItemsTheSame(oldItem: Pharmacy, newItem: Pharmacy): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Pharmacy, newItem: Pharmacy): Boolean =
            oldItem == newItem
    }
}
