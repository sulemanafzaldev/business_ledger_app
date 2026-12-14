package com.bkuc.businessledger.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bkuc.businessledger.databinding.ItemPagingLoadStateBinding

class PagingLoadStateAdapter(
    private val retry: () -> Unit
) : LoadStateAdapter<PagingLoadStateAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemPagingLoadStateBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, loadState: LoadState) = ViewHolder(
        ItemPagingLoadStateBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, loadState: LoadState) {
        holder.binding.progressBar.isVisible = loadState is LoadState.Loading
        holder.binding.tvLoading.isVisible = loadState is LoadState.Loading
        holder.binding.btnRetry.isVisible = loadState is LoadState.Error
        holder.binding.btnRetry.setOnClickListener { retry() }
    }
}
