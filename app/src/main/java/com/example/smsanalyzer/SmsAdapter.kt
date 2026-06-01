package com.example.smsanalyzer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smsanalyzer.databinding.ItemSmsBinding

class SmsAdapter : ListAdapter<SmsMessage, SmsAdapter.SmsViewHolder>(DiffCallback()) {

    inner class SmsViewHolder(private val binding: ItemSmsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(msg: SmsMessage) {
            binding.tvSender.text  = msg.sender
            binding.tvDate.text    = msg.formattedDate()
            binding.tvTag.text     = msg.tag()
            // Show first 120 chars of body to keep rows compact
            binding.tvBody.text    = if (msg.body.length > 120)
                                         msg.body.take(120) + "…"
                                     else msg.body
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SmsViewHolder {
        val binding = ItemSmsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SmsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SmsViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private class DiffCallback : DiffUtil.ItemCallback<SmsMessage>() {
        override fun areItemsTheSame(a: SmsMessage, b: SmsMessage) =
            a.timestamp == b.timestamp && a.sender == b.sender

        override fun areContentsTheSame(a: SmsMessage, b: SmsMessage) = a == b
    }
}
