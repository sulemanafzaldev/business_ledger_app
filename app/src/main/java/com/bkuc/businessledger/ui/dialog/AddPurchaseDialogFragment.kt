package com.bkuc.businessledger.ui.dialog


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.lifecycleScope
import com.bkuc.businessledger.di.appContainer
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.databinding.DialogAddPurchaseBinding
import com.bkuc.businessledger.utils.formatRs
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class AddPurchaseDialogFragment : DialogFragment() {

    private var _binding: DialogAddPurchaseBinding? = null
    private val binding get() = _binding!!

    private val productsRepo get() = requireContext().appContainer.productsRepository
    private val purchasesRepo get() = requireContext().appContainer.purchasesRepository

    private var products = listOf<Product>()
    private var selected: Product? = null
    private var dateMillis = MaterialDatePicker.todayInUtcMilliseconds()

    private val displayFormat = SimpleDateFormat("MM/dd/yyyy", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddPurchaseBinding.inflate(inflater, container, false)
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
        binding.etDate.setText(displayFormat.format(dateMillis))
        binding.etDate.setOnClickListener {
            val picker = MaterialDatePicker.Builder.datePicker().setSelection(dateMillis).build()
            picker.addOnPositiveButtonClickListener {
                dateMillis = it
                binding.etDate.setText(displayFormat.format(it))
            }
            picker.show(childFragmentManager, "date_picker")
        }

        loadProducts()

        binding.actvProduct.setOnClickListener { binding.actvProduct.showDropDown() }
        binding.actvProduct.setOnItemClickListener { _, _, pos, _ ->
            selected = products[pos]
            binding.etCost.setText(num(selected!!.purchasePrice))
            updateTotal()
        }
        binding.etQuantity.doAfterTextChanged { updateTotal() }
        binding.etCost.doAfterTextChanged { updateTotal() }

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener { save() }
        updateTotal()
    }

    private fun loadProducts() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                products = productsRepo.getProducts().sortedBy { it.name.lowercase() }
                binding.actvProduct.setAdapter(
                    ArrayAdapter(
                        requireContext(),
                        android.R.layout.simple_list_item_1,
                        products.map { it.title }
                    )
                )
            } catch (e: Exception) {
                toast(e.message ?: "Could not load products")
            }
        }
    }

    private fun updateTotal() {
        val qty = binding.etQuantity.text.toString().toIntOrNull() ?: 0
        val cost = binding.etCost.text.toString().toDoubleOrNull() ?: 0.0
        binding.tvTotal.text = formatRs(qty * cost)
    }

    private fun save() {
        val product = selected
        val qty = binding.etQuantity.text.toString().toIntOrNull()
        val cost = binding.etCost.text.toString().toDoubleOrNull()

        when {
            product == null -> return toast("Please select a product")
            qty == null || qty <= 0 -> return toast("Enter a valid quantity")
            cost == null || cost <= 0 -> return toast("Enter a valid unit cost")
        }

        binding.btnSave.isEnabled = false
        binding.btnSave.text = "Saving…"

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                purchasesRepo.addPurchase(
                    productId = product!!.id,
                    quantity = qty!!,
                    unitCost = cost!!,
                    date = isoFormat.format(dateMillis),
                    supplier = binding.etSupplier.text.toString().trim().ifEmpty { null }
                )
                setFragmentResult(RESULT_KEY, bundleOf())
                dismiss()
            } catch (e: Exception) {
                binding.btnSave.isEnabled = true
                binding.btnSave.text = "Save purchase"
                toast(e.message ?: "Could not save purchase")
            }
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()

    private fun num(v: Double) = if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "AddPurchaseDialog"
        const val RESULT_KEY = "purchase_saved"
    }
}
