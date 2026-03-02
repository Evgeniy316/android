package com.example.wordle.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.wordle.databinding.ItemCellBinding

class GridAdapter : RecyclerView.Adapter<GridAdapter.CellViewHolder>() {
    private var items: List<Cell> = emptyList()

    fun submitList(newItems: List<Cell>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CellViewHolder {
        val binding = ItemCellBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CellViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CellViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    class CellViewHolder(private val binding: ItemCellBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(cell: Cell) {
            binding.cell = cell
            binding.executePendingBindings()
        }
    }
}