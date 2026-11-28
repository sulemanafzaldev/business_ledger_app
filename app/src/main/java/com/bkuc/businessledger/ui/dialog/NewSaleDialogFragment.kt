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
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import com.bkuc.businessledger.R
import com.bkuc.businessledger.databinding.DialogNewSaleBinding
import com.bkuc.businessledger.viewmodel.NewSaleViewModel
import com.bkuc.businessledger.viewmodel.SaveState
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class NewSaleDialogFragment : DialogFragment() {

    private var _binding: DialogNewSaleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NewSaleViewModel by viewModels()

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

        setupDatePicker()
        setupInputs()
        setupButtons()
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

    private fun setupInputs() {
        binding.actvProduct.setOnClickListener { binding.actvProduct.showDropDown() }
        binding.actvProduct.setOnItemClickListener { _, _, position, _ ->
            viewModel.onProductSelected(position)
        }
        binding.etQuantity.doAfterTextChanged { viewModel.onQuantityChanged(it.toString()) }
        binding.etPrice.doAfterTextChanged { viewModel.onPriceChanged(it.toString()) }
    }

    private fun setupButtons() {
        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnComplete.setOnClickListener {
            viewModel.completeSale(
                dateIso = isoFormat.format(dateMillis),
                customer = binding.etCustomer.text.toString()
            )
        }
    }

    private fun observeViewModel() {
        viewModel.products.observe(viewLifecycleOwner) { list ->
            val labels = list.map { it.label }
            binding.actvProduct.setAdapter(
                ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, labels)
            )
            if (list.isNotEmpty() && binding.actvProduct.text.isNullOrEmpty()) {
                binding.actvProduct.setText(labels[0], false)
                viewModel.onProductSelected(0)
            }
        }

        viewModel.suggestedPrice.observe(viewLifecycleOwner) { price ->
            if (binding.etPrice.text.toString() != price) binding.etPrice.setText(price)
        }

        viewModel.summary.observe(viewLifecycleOwner) { s ->
            binding.tvStock.text = HtmlCompat.fromHtml(
                "Available stock: <b>${s.availableStock} units</b>",
                HtmlCompat.FROM_HTML_MODE_LEGACY
            )
            binding.tvTotal.text = rs(s.total)
            binding.tvProfit.text = rs(s.profit)
            binding.tvProfit.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (s.profit >= 0) R.color.profit_green else R.color.loss_red
                )
            )
        }

        viewModel.saveState.observe(viewLifecycleOwner) { state ->
            when (state) {
                SaveState.Loading -> {
                    binding.btnComplete.isEnabled = false
                    binding.btnComplete.text = "Saving…"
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

    private fun rs(amount: Double) =
        "Rs " + NumberFormat.getIntegerInstance(Locale.US).format(amount.toLong())

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "NewSaleDialog"
        const val RESULT_KEY = "sale_added"
    }
}