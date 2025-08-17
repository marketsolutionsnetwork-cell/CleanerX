package com.cleanerx.app.common.trash.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cleanerx.app.common.trash.R
import com.cleanerx.app.common.trash.models.TrashEntry
import java.text.DateFormat
import java.util.Date
import java.util.Locale

class TrashAdapter(
    private val onRestore: (TrashEntry) -> Unit, private val onDelete: (TrashEntry) -> Unit
) : ListAdapter<TrashEntry, TrashAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<TrashEntry>() {
            override fun areItemsTheSame(oldItem: TrashEntry, newItem: TrashEntry) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: TrashEntry, newItem: TrashEntry) =
                oldItem == newItem
        }
        private val DATE_FMT = DateFormat.getDateTimeInstance()
    }

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvMeta: TextView = itemView.findViewById(R.id.tvMeta)
        val btnRestore: Button = itemView.findViewById(R.id.btnRestore)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_trash, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val e = getItem(position)
        holder.tvName.text = e.trashPath.substringAfterLast("/")
        val date = DATE_FMT.format(Date(e.deletedAtMillis))
        holder.tvMeta.text = "${e.originalPath} • ${humanFileSize(e.size)} • $date"
        holder.btnRestore.setOnClickListener { onRestore(e) }
        holder.btnDelete.setOnClickListener { onDelete(e) }
    }

    private fun humanFileSize(size: Long): String {
        if (size <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var s = size.toDouble()
        var idx = 0
        while (s >= 1024 && idx < units.size - 1) {
            s /= 1024
            idx++
        }
        return String.format(Locale.getDefault(), "%.1f %s", s, units[idx])
    }
}
