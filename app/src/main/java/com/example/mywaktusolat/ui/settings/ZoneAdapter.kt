package com.example.mywaktusolat.ui.settings

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mywaktusolat.data.db.ZoneEntity
import com.example.mywaktusolat.databinding.ItemZoneBinding

/**
 * RecyclerView Adapter displaying Malaysian zones in Settings search list.
 */
class ZoneAdapter(
    private val onZoneSelected: (ZoneEntity) -> Unit
) : ListAdapter<ZoneEntity, ZoneAdapter.ZoneViewHolder>(DiffCallback) {

    private var selectedCode: String = ""

    fun setSelectedZoneCode(code: String) {
        selectedCode = code
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ZoneViewHolder {
        val binding = ItemZoneBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ZoneViewHolder(binding, onZoneSelected)
    }

    override fun onBindViewHolder(holder: ZoneViewHolder, position: Int) {
        holder.bind(getItem(position), selectedCode)
    }

    class ZoneViewHolder(
        private val binding: ItemZoneBinding,
        private val onZoneSelected: (ZoneEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(zone: ZoneEntity, selectedCode: String) {
            binding.tvJakimCode.text = zone.jakimCode
            binding.tvState.text = zone.negeri
            binding.tvAreas.text = zone.daerah
            binding.rbSelected.isChecked = (zone.jakimCode == selectedCode)

            binding.root.setOnClickListener {
                onZoneSelected(zone)
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<ZoneEntity>() {
            override fun areItemsTheSame(oldItem: ZoneEntity, newItem: ZoneEntity) =
                oldItem.jakimCode == newItem.jakimCode

            override fun areContentsTheSame(oldItem: ZoneEntity, newItem: ZoneEntity) =
                oldItem == newItem
        }
    }
}
