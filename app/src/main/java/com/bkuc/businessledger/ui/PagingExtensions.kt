package com.bkuc.businessledger.ui

import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.core.view.isVisible
import androidx.paging.PagingData
import androidx.paging.PagingDataAdapter
import androidx.paging.LoadState
import androidx.recyclerview.widget.RecyclerView
import android.widget.TextView
import com.bkuc.businessledger.adapter.PagingLoadStateAdapter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

fun <T : Any> Fragment.collectPagedItems(
    items: Flow<PagingData<T>>,
    adapter: PagingDataAdapter<T, *>
) {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            items.collectLatest(adapter::submitData)
        }
    }
}

fun <T : Any> Fragment.setupPagedList(
    recyclerView: RecyclerView,
    adapter: PagingDataAdapter<T, *>,
    items: Flow<PagingData<T>>,
    emptyView: TextView
) {
    recyclerView.adapter = adapter.withLoadStateHeaderAndFooter(
        header = PagingLoadStateAdapter(adapter::retry),
        footer = PagingLoadStateAdapter(adapter::retry)
    )
    adapter.addLoadStateListener { states ->
        emptyView.isVisible = states.refresh is LoadState.NotLoading && adapter.itemCount == 0
    }
    collectPagedItems(items, adapter)
}
