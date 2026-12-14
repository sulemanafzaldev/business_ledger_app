package com.bkuc.businessledger.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bkuc.businessledger.data.Purchase
import com.bkuc.businessledger.databinding.ItemPurchaseBinding
import com.bkuc.businessledger.utils.formatRs

class PurchaseAdapter : PagingDataAdapter<Purchase, PurchaseAdapter.VH>(Diff) {

    inner class VH(val b: ItemPurchaseBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPurchaseBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = getItem(position) ?: return
        val b = holder.b
        b.tvTitle.text = p.title
        b.tvSub.text = buildString {
            append("${p.dateText} · ${p.quantity} units")
            if (!p.supplier.isNullOrBlank()) append(" · ${p.supplier}")
        }
        b.tvTotal.text = formatRs(p.total)
        b.tvUnitCost.text = "${formatRs(p.unitCost)} / unit"
    }

    object Diff : DiffUtil.ItemCallback<Purchase>() {
        override fun areItemsTheSame(a: Purchase, b: Purchase) = a.id == b.id
        override fun areContentsTheSame(a: Purchase, b: Purchase) = a == b
    }
}
