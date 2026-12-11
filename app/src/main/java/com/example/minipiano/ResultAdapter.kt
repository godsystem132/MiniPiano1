package com.example.minipiano

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.minipiano.data.GameResult
import com.example.minipiano.databinding.ItemResultBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ResultAdapter : ListAdapter<GameResult, ResultAdapter.Holder>(Diff) {

    class Holder(val binding: ItemResultBinding) : RecyclerView.ViewHolder(binding.root)

    object Diff : DiffUtil.ItemCallback<GameResult>() {
        override fun areItemsTheSame(a: GameResult, b: GameResult) = a.id == b.id
        override fun areContentsTheSame(a: GameResult, b: GameResult) = a == b
    }

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemResultBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val context = holder.itemView.context
        holder.binding.tvDate.text = dateFormat.format(Date(item.date))
        holder.binding.tvTimbre.setText(AppPrefs.timbreNameRes(item.timbre))
        holder.binding.tvResult.text =
            context.getString(R.string.history_result, item.score, item.total)
        holder.binding.tvResult.setTextColor(ThemeHelper.accent(context))
    }
}