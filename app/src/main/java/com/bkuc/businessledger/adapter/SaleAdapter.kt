package com.bkuc.businessledger.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bkuc.businessledger.R
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.databinding.ItemSaleBinding
import com.bkuc.businessledger.utils.formatRs
import kotlin.math.abs

class SaleAdapter : PagingDataAdapter<Sale, SaleAdapter.VH>(Diff) {

    inner class VH(val b: ItemSaleBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemSaleBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = getItem(position) ?: return
        val b = holder.b
        val ctx = b.root.context

        b.tvTitle.text = s.title
        b.tvSub.text = buildString {
            append("${s.dateText} · ${s.quantity} sold")
            if (!s.customerName.isNullOrBlank()) append(" · ${s.customerName}")
            if (!s.note.isNullOrBlank()) append("\n${s.note}")
        }
        b.tvTotal.text = formatRs(s.total)

        val positive = s.profit >= 0
        b.tvProfit.text = (if (positive) "+" else "-") + formatRs(abs(s.profit))
        b.tvProfit.setTextColor(
            ContextCompat.getColor(ctx, if (positive) R.color.profit_green else R.color.loss_red)
        )
    }

    object Diff : DiffUtil.ItemCallback<Sale>() {
        override fun areItemsTheSame(a: Sale, b: Sale) = a.id == b.id
        override fun areContentsTheSame(a: Sale, b: Sale) = a == b
    }
}
