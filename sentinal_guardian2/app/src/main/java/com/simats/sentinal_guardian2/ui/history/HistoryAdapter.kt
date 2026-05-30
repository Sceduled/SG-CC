package com.simats.sentinal_guardian2.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.sentinal_guardian2.databinding.ItemHistoryBinding
import com.simats.sentinal_guardian2.models.HistoryLog
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class HistoryAdapter(
    private var historyLogs: List<HistoryLog>
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(
        val binding: ItemHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HistoryViewHolder {

        val binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: HistoryViewHolder,
        position: Int
    ) {

        val log = historyLogs[position]

        // EVENT_NAME -> Event Name
        val formattedEvent = log.event_type
            .replace("_", " ")
            .lowercase()
            .split(" ")
            .joinToString(" ") { word ->
                word.replaceFirstChar { char ->
                    char.uppercase()
                }
            }

        holder.binding.tvEventType.text = formattedEvent

        // Proper UTC to Local Time conversion
        try {

            val cleanTimestamp =
                log.timestamp.split(".")[0]

            val inputFormat = SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss",
                Locale.getDefault()
            )

            // Server time is UTC
            inputFormat.timeZone =
                TimeZone.getTimeZone("UTC")

            val outputFormat = SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
            )

            // Convert to phone local timezone
            outputFormat.timeZone =
                TimeZone.getDefault()

            val date =
                inputFormat.parse(cleanTimestamp)

            holder.binding.tvTimestamp.text =
                outputFormat.format(date!!)

        } catch (e: Exception) {

            holder.binding.tvTimestamp.text =
                log.timestamp.replace("T", " ")
        }

        holder.binding.tvDescription.text =
            log.description ?: "No description available"
    }

    override fun getItemCount(): Int {
        return historyLogs.size
    }

    fun updateHistory(newLogs: List<HistoryLog>) {

        historyLogs = newLogs

        notifyDataSetChanged()
    }
}