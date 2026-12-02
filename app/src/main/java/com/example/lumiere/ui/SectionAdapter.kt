package com.example.lumiere.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.lumiere.data.Movie
import com.example.lumiere.databinding.ItemSectionBinding

class SectionAdapter(
    private val onMovieClick: (Movie) -> Unit,
    private val onRetry: (Int) -> Unit
) : ListAdapter<HomeSection, SectionAdapter.VH>(Diff) {

    private val posterPool = RecyclerView.RecycledViewPool()

    class VH(val binding: ItemSectionBinding, val posters: PosterAdapter) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val posters = PosterAdapter(onMovieClick)
        binding.rvRow.apply {
            layoutManager = LinearLayoutManager(parent.context, LinearLayoutManager.HORIZONTAL, false)
            adapter = posters
            setRecycledViewPool(posterPool)
            setHasFixedSize(true)
        }
        return VH(binding, posters)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val section = getItem(position)
        val b = holder.binding
        b.tvSectionTitle.text = section.title
        b.progress.visibility = if (section.state is SectionState.Loading) View.VISIBLE else View.GONE
        b.errorGroup.visibility = if (section.state is SectionState.Error) View.VISIBLE else View.GONE
        holder.posters.submitList((section.state as? SectionState.Success)?.movies ?: emptyList())
        b.btnRetry.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onRetry(index)
        }
    }

    object Diff : DiffUtil.ItemCallback<HomeSection>() {
        override fun areItemsTheSame(a: HomeSection, b: HomeSection) = a.title == b.title
        override fun areContentsTheSame(a: HomeSection, b: HomeSection) = a == b
    }
}