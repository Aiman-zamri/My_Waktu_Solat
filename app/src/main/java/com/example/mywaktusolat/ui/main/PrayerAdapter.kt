package com.example.mywaktusolat.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mywaktusolat.R
import com.example.mywaktusolat.data.model.PrayerDisplayItem
import com.example.mywaktusolat.databinding.ItemPrayerTimeBinding

/**
 * RecyclerView Adapter displaying daily prayer times (Subuh to Isyak).
 * Highlights the next upcoming prayer item with green card background and "NEXT" badge.
 */
class PrayerAdapter : ListAdapter<PrayerDisplayItem, PrayerAdapter.PrayerViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrayerViewHolder {
        val binding = ItemPrayerTimeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PrayerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PrayerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class PrayerViewHolder(private val binding: ItemPrayerTimeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PrayerDisplayItem) {
            val context = binding.root.context
            binding.tvPrayerName.text = item.nameMalay
            binding.tvPrayerTime.text = item.formattedTime

            // Highlight next prayer card dynamically
            if (item.isNext) {
                binding.cardPrayerItem.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.card_highlight)
                )
                binding.cardPrayerItem.strokeColor =
                    ContextCompat.getColor(context, R.color.highlight_border)
                binding.cardPrayerItem.strokeWidth = 3
                binding.tvNextBadge.visibility = View.VISIBLE
            } else {
                binding.cardPrayerItem.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.card_background)
                )
                binding.cardPrayerItem.strokeColor =
                    ContextCompat.getColor(context, R.color.divider_color)
                binding.cardPrayerItem.strokeWidth = 1
                binding.tvNextBadge.visibility = View.GONE
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<PrayerDisplayItem>() {
            override fun areItemsTheSame(oldItem: PrayerDisplayItem, newItem: PrayerDisplayItem) =
                oldItem.key == newItem.key

            override fun areContentsTheSame(oldItem: PrayerDisplayItem, newItem: PrayerDisplayItem) =
                oldItem == newItem
        }
    }
}
