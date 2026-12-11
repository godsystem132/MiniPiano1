package com.example.minipiano

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.minipiano.data.Melody
import com.example.minipiano.databinding.ItemMelodyBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MelodyAdapter(
    private val onPlay: (Melody) -> Unit,
    private val onDelete: (Melody) -> Unit
) : ListAdapter<Melody, MelodyAdapter.Holder>(Diff) {

    class Holder(val binding: ItemMelodyBinding) : RecyclerView.ViewHolder(binding.root)

    object Diff : DiffUtil.ItemCallback<Melody>() {
        override fun areItemsTheSame(a: Melody, b: Melody) = a.id == b.id
        override fun areContentsTheSame(a: Melody, b: Melody) = a == b
    }

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemMelodyBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val context = holder.itemView.context
        val b = holder.binding

        b.tvName.text = item.name
        b.tvInfo.text = context.getString(
            R.string.melody_info, dateFormat.format(Date(item.date)), item.noteCount
        )
        b.btnPlay.imageTintList = ColorStateList.valueOf(ThemeHelper.accent(context))
        b.btnDelete.imageTintList =
            ColorStateList.valueOf(ContextCompat.getColor(context, R.color.error))
        b.btnPlay.setOnClickListener { onPlay(item) }
        b.btnDelete.setOnClickListener { onDelete(item) }
    }
}