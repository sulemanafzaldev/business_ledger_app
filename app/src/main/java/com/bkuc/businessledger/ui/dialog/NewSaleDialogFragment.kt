package com.bkuc.businessledger.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.text.HtmlCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import com.bkuc.businessledger.di.appContainer
import com.bkuc.businessledger.R
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.databinding.DialogNewSaleBinding
import com.bkuc.businessledger.databinding.ItemSaleLineBinding
import com.bkuc.businessledger.viewmodel.NewSaleViewModel
import com.bkuc.businessledger.viewmodel.SaleLine
import com.bkuc.businessledger.viewmodel.SaveState
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class NewSaleDialogFragment : LedgerDialogFragment() {

    private var _binding: DialogNewSaleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NewSaleViewModel by viewModels { appContainer.viewModelFactory }

    private var dateMillis = MaterialDatePicker.todayInUtcMilliseconds()

    private val displayFormat = SimpleDateFormat("MM/dd/yyyy", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DialogNewSaleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        configureHeader(
            binding.dialogHeader,
            "Create a sale",
            "Add items and review the total before saving",
            R.drawable.ic_sales,
            R.color.icon_green,
            R.color.icon_green_bg
        )
        binding.etDate.setText(displayFormat.format(dateMillis))
        setupDatePicker()

        binding.btnAddItem.setOnClickListener { viewModel.addLine() }
        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnComplete.setOnClickListener {
            viewModel.completeSale(
                dateIso = isoFormat.format(dateMillis),
                customer = binding.etCustomer.text.toString(),
                note = binding.etNote.text.toString()
            )
        }

        observeViewModel()
    }

    private fun setupDatePicker() {
        binding.etDate.setOnClickListener {
            val picker = MaterialDatePicker.Builder.datePicker()
                .setSelection(dateMillis)
                .build()
            picker.addOnPositiveButtonClickListener {
                dateMillis = it
                binding.etDate.setText(displayFormat.format(it))
            }
            picker.show(childFragmentManager, "date_picker")
        }
    }

    private fun observeViewModel() {
        // Items sirf add/remove par dobara banti hain
        viewModel.lines.observe(viewLifecycleOwner) { renderLines(it) }

        viewModel.totals.observe(viewLifecycleOwner) { t ->
            binding.tvItems.text = t.items.toString()
            binding.tvQty.text = t.quantity.toString()
            binding.tvCost.text = pkr(t.cost)
            binding.tvTotal.text = pkr(t.total)
            binding.tvProfit.text = pkr(t.profit)
            binding.tvProfit.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (t.profit >= 0) R.color.profit_green else R.color.loss_red
                )
            )
        }

        viewModel.saveState.observe(viewLifecycleOwner) { state ->
            when (state) {
                SaveState.Loading -> {
                    binding.btnComplete.isEnabled = false
                    binding.btnComplete.text = "Saving..."
                }
                SaveState.Idle -> {
                    binding.btnComplete.isEnabled = true
                    binding.btnComplete.text = "Complete sale"
                }
                SaveState.Success -> {
                    Toast.makeText(requireContext(), "Sale added", Toast.LENGTH_SHORT).show()
                    setFragmentResult(RESULT_KEY, bundleOf())
                    dismiss()
                }
            }
        }

        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
    }

    private fun renderLines(lines: List<SaleLine>) {
        binding.llItems.removeAllViews()
        val products = viewModel.products.value.orEmpty()
        lines.forEachIndexed { index, line ->
            val item = buildLineView(index, lines.size, line, products)
            item.alpha = 0f
            item.translationY = 8 * resources.displayMetrics.density
            binding.llItems.addView(item)
            item.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180)
                .setStartDelay(index * 30L)
                .start()
        }
    }

    private fun buildLineView(
        index: Int, count: Int, line: SaleLine, products: List<Product>
    ): View {
        val b = ItemSaleLineBinding.inflate(layoutInflater, binding.llItems, false)
        b.tvItemLabel.text = getString(R.string.str_item, index + 1)
        b.btnRemove.isVisible = count > 1
        b.btnRemove.setOnClickListener { viewModel.removeLine(line.id) }

        b.actvProduct.setAdapter(
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_list_item_1,
                products.map { it.title }
            )
        )
        b.actvProduct.setText(line.product?.title ?: "", false)
        b.etQuantity.setText(line.quantity.toString())
        b.etPrice.setText(if (line.price > 0) num(line.price) else "")
        refreshLineInfo(b, line.id)

        b.actvProduct.setOnClickListener { b.actvProduct.showDropDown() }
        b.actvProduct.setOnItemClickListener { _, _, pos, _ ->
            val product = products[pos]
            b.actvProduct.setText(product.title, false)
            viewModel.setProduct(line.id, product)
            b.etPrice.setText(num(product.salePrice))
            refreshLineInfo(b, line.id)
        }
        b.etQuantity.doAfterTextChanged {
            viewModel.setQuantity(line.id, it.toString())
            refreshLineInfo(b, line.id)
        }
        b.etPrice.doAfterTextChanged {
            viewModel.setPrice(line.id, it.toString())
            refreshLineInfo(b, line.id)
        }
        return b.root
    }

    private fun refreshLineInfo(b: ItemSaleLineBinding, lineId: Long) {
        val stock = viewModel.productOf(lineId)?.stock
        b.tvStock.text = HtmlCompat.fromHtml(
            "Available stock: <b>${stock ?: 0} units</b>",
            HtmlCompat.FROM_HTML_MODE_LEGACY
        )
        val qty = b.etQuantity.text.toString().toIntOrNull() ?: 0
        val price = b.etPrice.text.toString().toDoubleOrNull() ?: 0.0
        b.tvLineTotal.text = HtmlCompat.fromHtml(
            "Line total <b>${pkr(qty * price)}</b>",
            HtmlCompat.FROM_HTML_MODE_LEGACY
        )
    }

    private fun pkr(amount: Double) =
        "PKR " + NumberFormat.getIntegerInstance(Locale.US).format(amount.toLong())

    private fun num(v: Double) =
        if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "NewSaleDialog"
        const val RESULT_KEY = "sale_added"
    }
}
