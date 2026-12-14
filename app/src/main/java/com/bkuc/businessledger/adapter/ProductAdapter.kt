package com.bkuc.businessledger.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bkuc.businessledger.R
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.StockStatus
import com.bkuc.businessledger.databinding.ItemProductBinding
import java.text.NumberFormat
import java.util.Locale

class ProductAdapter(
    private val onView: (Product) -> Unit,
    private val onEdit: (Product) -> Unit,
    private val onDelete: (Product) -> Unit
) : PagingDataAdapter<Product, ProductAdapter.VH>(Diff) {

    inner class VH(val b: ItemProductBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = getItem(position) ?: return
        val b = holder.b
        val ctx = b.root.context

        b.tvName.text = p.title
        b.tvMeta.text = listOfNotNull(
            p.category?.takeIf { it.isNotBlank() },
            "Buy ${rs(p.purchasePrice)}",
            "Sell ${rs(p.salePrice)}"
        ).joinToString(" · ")
        b.tvStock.text = p.stock.toString()

        val (bg, fg) = when (p.status) {
            StockStatus.OUT -> R.color.badge_red_bg to R.color.badge_red_text
            StockStatus.LOW -> R.color.badge_orange_bg to R.color.badge_orange_text
            else -> R.color.badge_green_bg to R.color.badge_green_text
        }
        b.tvBadge.text = p.status.label
        b.tvBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, bg))
        b.tvBadge.setTextColor(ContextCompat.getColor(ctx, fg))

        b.btnView.setOnClickListener { onView(p) }
        b.btnEdit.setOnClickListener { onEdit(p) }
        b.btnDelete.setOnClickListener { onDelete(p) }
    }

    private fun rs(v: Double) = "Rs " + NumberFormat.getIntegerInstance(Locale.US).format(v.toLong())

    object Diff : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(a: Product, b: Product) = a.id == b.id
        override fun areContentsTheSame(a: Product, b: Product) = a == b
    }
}
