package com.bkuc.businessledger.ui.dialog


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import com.bkuc.businessledger.data.Category
import com.bkuc.businessledger.databinding.DialogAddCategoryBinding

class AddCategoryDialogFragment : LedgerDialogFragment() {

    private var _binding: DialogAddCategoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val id = requireArguments().getString(ARG_ID)
        configureHeader(
            binding.dialogHeader,
            if (id == null) "New category" else "Edit category",
            "Keep your inventory organized",
            com.bkuc.businessledger.R.drawable.ic_tag,
            com.bkuc.businessledger.R.color.icon_green,
            com.bkuc.businessledger.R.color.icon_green_bg
        )
        if (id != null) {
            binding.etName.setText(requireArguments().getString(ARG_NAME))
            binding.etDesc.setText(requireArguments().getString(ARG_DESC))
        }

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            if (name.isEmpty()) {
                binding.etName.error = "Enter category name"
                return@setOnClickListener
            }
            parentFragmentManager.setFragmentResult(
                RESULT_KEY,
                bundleOf(
                    ARG_ID to id,
                    ARG_NAME to name,
                    ARG_DESC to binding.etDesc.text.toString().trim()
                )
            )
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "AddCategoryDialog"
        const val RESULT_KEY = "category_saved"
        const val ARG_ID = "id"
        const val ARG_NAME = "name"
        const val ARG_DESC = "desc"

        fun newInstance(c: Category? = null) = AddCategoryDialogFragment().apply {
            arguments = if (c == null) Bundle()
            else bundleOf(ARG_ID to c.id, ARG_NAME to c.name, ARG_DESC to c.description)
        }
    }
}
