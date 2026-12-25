package com.bkuc.businessledger.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.databinding.DialogAddProductBinding

class AddProductDialogFragment : LedgerDialogFragment() {

    private var _binding: DialogAddProductBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val args = requireArguments()
        val id = args.getString(ARG_ID)
        configureHeader(
            binding.dialogHeader,
            if (id == null) "Add product" else "Edit product",
            if (id == null) "Set pricing and stock details" else "Update this item in your inventory",
            com.bkuc.businessledger.R.drawable.ic_products
        )

        if (id != null) {
            binding.etName.setText(args.getString(ARG_NAME))
            binding.etUnit.setText(args.getString(ARG_UNIT))
            binding.etCategory.setText(args.getString(ARG_CATEGORY))
            binding.etBuy.setText(num(args.getDouble(ARG_BUY)))
            binding.etSell.setText(num(args.getDouble(ARG_SELL)))
            binding.etStock.setText(args.getInt(ARG_STOCK).toString())
            binding.etLow.setText(args.getInt(ARG_LOW).toString())
        }

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val buy = binding.etBuy.text.toString().toDoubleOrNull()
            val sell = binding.etSell.text.toString().toDoubleOrNull()
            val stock = binding.etStock.text.toString().toIntOrNull()
            val low = binding.etLow.text.toString().toIntOrNull()

            when {
                name.isEmpty() -> binding.etName.error = "Enter product name"
                buy == null || !buy.isFinite() || buy < 0.0 ->
                    binding.etBuy.error = "Enter a valid non-negative purchase price"
                sell == null || !sell.isFinite() || sell < 0.0 ->
                    binding.etSell.error = "Enter a valid non-negative sale price"
                stock == null || stock < 0 ->
                    binding.etStock.error = "Enter a valid non-negative stock quantity"
                low == null || low < 0 ->
                    binding.etLow.error = "Enter a valid non-negative alert quantity"
                else -> {
                    parentFragmentManager.setFragmentResult(
                        RESULT_KEY,
                        bundleOf(
                            ARG_ID to id,
                            ARG_NAME to name,
                            ARG_UNIT to binding.etUnit.text.toString().trim(),
                            ARG_CATEGORY to binding.etCategory.text.toString().trim(),
                            ARG_BUY to buy,
                            ARG_SELL to sell,
                            ARG_STOCK to stock,
                            ARG_LOW to low
                        )
                    )
                    dismiss()
                }
            }
        }
    }

    private fun num(v: Double) = if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "AddProductDialog"
        const val RESULT_KEY = "product_saved"
        const val ARG_ID = "id"
        const val ARG_NAME = "name"
        const val ARG_UNIT = "unit"
        const val ARG_CATEGORY = "category"
        const val ARG_BUY = "buy"
        const val ARG_SELL = "sell"
        const val ARG_STOCK = "stock"
        const val ARG_LOW = "low"

        fun newInstance(p: Product? = null) = AddProductDialogFragment().apply {
            arguments = if (p == null) Bundle() else bundleOf(
                ARG_ID to p.id,
                ARG_NAME to p.name,
                ARG_UNIT to p.unit,
                ARG_CATEGORY to p.category,
                ARG_BUY to p.purchasePrice,
                ARG_SELL to p.salePrice,
                ARG_STOCK to p.stock,
                ARG_LOW to p.lowStockLevel
            )
        }
    }
}
