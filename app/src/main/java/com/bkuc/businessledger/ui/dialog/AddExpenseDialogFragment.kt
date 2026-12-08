package com.bkuc.businessledger.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import com.bkuc.businessledger.databinding.DialogAddExpenseBinding
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class AddExpenseDialogFragment : DialogFragment() {
    private var _binding: DialogAddExpenseBinding? = null
    private val binding get() = _binding!!
    private var dateMillis = MaterialDatePicker.todayInUtcMilliseconds()

    private val displayFormat = SimpleDateFormat("MM/dd/yyyy", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dateMillis = savedInstanceState?.getLong(STATE_DATE)?.takeIf { it > 0L } ?: dateMillis
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.etDate.setText(displayFormat.format(dateMillis))
        binding.etDate.setOnClickListener {
            MaterialDatePicker.Builder.datePicker()
                .setSelection(dateMillis)
                .build()
                .also { picker ->
                    picker.addOnPositiveButtonClickListener { selectedDate ->
                        dateMillis = selectedDate
                        binding.etDate.setText(displayFormat.format(selectedDate))
                    }
                }
                .show(childFragmentManager, DATE_PICKER_TAG)
        }
        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener { submit() }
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

    private fun submit() {
        val amount = binding.etAmount.text.toString().trim().toDoubleOrNull()
        if (amount == null || !amount.isFinite() || amount <= 0.0) {
            binding.etAmount.error = "Enter an amount greater than zero"
            return
        }

        parentFragmentManager.setFragmentResult(
            RESULT_KEY,
            bundleOf(
                ARG_TITLE to binding.etTitle.text.toString().trim(),
                ARG_AMOUNT to amount,
                ARG_DATE to isoFormat.format(dateMillis)
            )
        )
        dismiss()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLong(STATE_DATE, dateMillis)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "AddExpenseDialog"
        const val RESULT_KEY = "expense_added"
        const val ARG_TITLE = "title"
        const val ARG_AMOUNT = "amount"
        const val ARG_DATE = "date"
        private const val STATE_DATE = "selected_date"
        private const val DATE_PICKER_TAG = "expense_date_picker"
    }
}
