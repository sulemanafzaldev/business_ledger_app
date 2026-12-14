package com.bkuc.businessledger.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bkuc.businessledger.data.ExpenseRow
import com.bkuc.businessledger.databinding.ItemExpenseBinding
import com.bkuc.businessledger.utils.formatRs
import java.text.SimpleDateFormat
import java.util.Locale

class ExpenseAdapter : PagingDataAdapter<ExpenseRow, ExpenseAdapter.ViewHolder>(Diff) {
    inner class ViewHolder(val binding: ItemExpenseBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemExpenseBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val expense = getItem(position) ?: return
        holder.binding.tvTitle.text = expense.title?.takeIf { it.isNotBlank() } ?: "Expense"
        holder.binding.tvDate.text = displayDate(expense.expenseDate)
        holder.binding.tvAmount.text = formatRs(expense.amount)
    }

    private fun displayDate(value: String): String = runCatching {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value)
        parsed?.let { SimpleDateFormat("dd MMM yyyy", Locale.US).format(it) } ?: value
    }.getOrDefault(value)

    private object Diff : DiffUtil.ItemCallback<ExpenseRow>() {
        override fun areItemsTheSame(oldItem: ExpenseRow, newItem: ExpenseRow) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ExpenseRow, newItem: ExpenseRow) =
            oldItem == newItem
    }
}
