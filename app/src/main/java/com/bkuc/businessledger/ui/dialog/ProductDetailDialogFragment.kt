package com.bkuc.businessledger.ui.dialog

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.bkuc.businessledger.di.appContainer
import com.bkuc.businessledger.R
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.Purchase
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.databinding.DialogProductDetailBinding
import com.bkuc.businessledger.databinding.ItemHistoryRowBinding
import com.bkuc.businessledger.databinding.ItemInfoCardBinding
import com.bkuc.businessledger.viewmodel.ProductDetailUi
import com.bkuc.businessledger.viewmodel.ProductDetailViewModel
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

class ProductDetailDialogFragment : DialogFragment() {

    private var _binding: DialogProductDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProductDetailViewModel by viewModels { appContainer.viewModelFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DialogProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                (resources.displayMetrics.widthPixels * 0.92).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val args = requireArguments()
        val stock = args.getInt(ARG_STOCK)
        val buy = args.getDouble(ARG_BUY)
        val sell = args.getDouble(ARG_SELL)
        val category = args.getString(ARG_CATEGORY)
        val description = args.getString(ARG_DESC)

        binding.tvTitle.text = args.getString(ARG_TITLE)
        binding.tvCategory.text = category?.takeIf { it.isNotBlank() } ?: "No category"
        binding.tvCategory.isVisible = true
        binding.tvDescription.isVisible = !description.isNullOrBlank()
        binding.tvDescription.text = description
        binding.btnClose.setOnClickListener { dismiss() }

        binding.cardStock.set("Current stock", "$stock units")
        binding.cardValue.set("Stock value", pkr(stock * buy))
        binding.cardAvg.set("Average purchase cost", pkr(buy))
        binding.cardSale.set("Sale price", pkr(sell))

        viewModel.ui.observe(viewLifecycleOwner) { render(it) }
        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
        viewModel.load(args.getString(ARG_ID)!!)
    }

    private fun render(ui: ProductDetailUi) {
        ui.averageCost?.let { binding.cardAvg.set("Average purchase cost", pkr(it)) }

        binding.llPurchases.removeAllViews()
        binding.tvNoPurchases.isVisible = ui.purchases.isEmpty()
        ui.purchases.forEach { addPurchaseRow(it) }

        binding.llSales.removeAllViews()
        binding.tvNoSales.isVisible = ui.sales.isEmpty()
        ui.sales.forEach { addSaleRow(it) }
    }

    private fun addPurchaseRow(p: Purchase) {
        val row = historyRow(R.drawable.ic_truck, R.color.icon_blue, R.color.icon_blue_bg)
        row.tvTitle.text = p.title
        row.tvSub.text = buildString {
            append("${p.dateText} · ${p.quantity} units")
            if (!p.supplier.isNullOrBlank()) append(" · ${p.supplier}")
        }
        row.tvTop.text = pkr(p.total)
        row.tvBottom.text = "${pkr(p.unitCost)} / unit"
        row.btnEye.setOnClickListener {
            showInfo(
                "Purchase",
                "Date: ${p.dateText}\n" +
                        "Supplier: ${p.supplier?.takeIf { it.isNotBlank() } ?: "-"}\n" +
                        "Quantity: ${p.quantity} units\n" +
                        "Cost per unit: ${pkr(p.unitCost)}\n" +
                        "Total: ${pkr(p.total)}"
            )
        }
        binding.llPurchases.addView(row.root)
    }

    private fun addSaleRow(s: Sale) {
        val row = historyRow(R.drawable.ic_sales, R.color.icon_green, R.color.icon_green_bg)
        row.tvTitle.text = s.title
        row.tvSub.text = buildString {
            append("${s.dateText} · ${s.quantity} sold")
            if (!s.customerName.isNullOrBlank()) append(" · ${s.customerName}")
        }
        row.tvTop.text = pkr(s.total)

        val positive = s.profit >= 0
        row.tvBottom.text = (if (positive) "+" else "-") + pkr(abs(s.profit))
        row.tvBottom.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if (positive) R.color.profit_green else R.color.loss_red
            )
        )
        row.btnEye.setOnClickListener {
            showInfo(
                "Sale",
                "Date: ${s.dateText}\n" +
                        "Customer: ${s.customerName?.takeIf { it.isNotBlank() } ?: "Walk-in customer"}\n" +
                        "Quantity: ${s.quantity} sold\n" +
                        "Price per unit: ${pkr(s.unitPrice)}\n" +
                        "Total: ${pkr(s.total)}\n" +
                        "Profit: ${(if (positive) "+" else "-")}${pkr(abs(s.profit))}"
            )
        }
        binding.llSales.addView(row.root)
    }

    private fun historyRow(
        @DrawableRes icon: Int, @ColorRes iconColor: Int, @ColorRes bgColor: Int
    ): ItemHistoryRowBinding {
        val ctx = requireContext()
        val row = ItemHistoryRowBinding.inflate(layoutInflater, null, false)
        row.ivIcon.setImageResource(icon)
        row.ivIcon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, iconColor))
        row.cardIcon.setCardBackgroundColor(ContextCompat.getColor(ctx, bgColor))
        return row
    }

    private fun showInfo(title: String, message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun ItemInfoCardBinding.set(label: String, value: String) {
        tvLabel.text = label
        tvValue.text = value
    }

    private fun pkr(v: Double) =
        "PKR " + NumberFormat.getIntegerInstance(Locale.US).format(v.toLong())

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ProductDetailDialog"
        private const val ARG_ID = "id"
        private const val ARG_TITLE = "title"
        private const val ARG_CATEGORY = "category"
        private const val ARG_DESC = "desc"
        private const val ARG_STOCK = "stock"
        private const val ARG_BUY = "buy"
        private const val ARG_SELL = "sell"

        fun newInstance(p: Product) = ProductDetailDialogFragment().apply {
            arguments = bundleOf(
                ARG_ID to p.id,
                ARG_TITLE to p.title,
                ARG_CATEGORY to p.category,
                ARG_DESC to p.description,
                ARG_STOCK to p.stock,
                ARG_BUY to p.purchasePrice,
                ARG_SELL to p.salePrice
            )
        }
    }
}
