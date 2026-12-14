package com.bkuc.businessledger.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bkuc.businessledger.data.Category
import com.bkuc.businessledger.databinding.ItemCategoryBinding

class CategoryAdapter(
    private val onEdit: (Category) -> Unit,
    private val onDelete: (Category) -> Unit
) : PagingDataAdapter<Category, CategoryAdapter.VH>(Diff) {

    inner class VH(val b: ItemCategoryBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = getItem(position) ?: return
        holder.b.tvName.text = c.name
        holder.b.tvDesc.text = c.description
        holder.b.tvDesc.isVisible = !c.description.isNullOrBlank()
        holder.b.btnEdit.setOnClickListener { onEdit(c) }
        holder.b.btnDelete.setOnClickListener { onDelete(c) }
    }

    object Diff : DiffUtil.ItemCallback<Category>() {
        override fun areItemsTheSame(a: Category, b: Category) = a.id == b.id
        override fun areContentsTheSame(a: Category, b: Category) = a == b
    }
}
