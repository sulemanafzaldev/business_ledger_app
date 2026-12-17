package com.bkuc.businessledger.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bkuc.businessledger.di.appContainer
import androidx.recyclerview.widget.LinearLayoutManager
import com.bkuc.businessledger.adapter.CategoryAdapter
import com.bkuc.businessledger.data.CategoryInput
import com.bkuc.businessledger.databinding.FragmentCategoriesBinding
import com.bkuc.businessledger.ui.dialog.AddCategoryDialogFragment
import com.bkuc.businessledger.viewmodel.CategoriesViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class CategoriesFragment : Fragment() {

    private var _binding: FragmentCategoriesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CategoriesViewModel by viewModels { appContainer.viewModelFactory }

    private val adapter = CategoryAdapter(
        onEdit = {
            AddCategoryDialogFragment.newInstance(it)
                .show(parentFragmentManager, AddCategoryDialogFragment.TAG)
        },
        onDelete = { category ->
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete category?")
                .setMessage("\"${category.name}\" will be removed.")
                .setPositiveButton("Delete") { _, _ -> viewModel.delete(category) }
                .setNegativeButton("Cancel", null)
                .show()
        }
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvCategories.layoutManager = LinearLayoutManager(requireContext())
        setupPagedList(binding.rvCategories, adapter, viewModel.items, binding.tvEmpty)

        binding.btnAdd.setOnClickListener {
            AddCategoryDialogFragment.newInstance()
                .show(parentFragmentManager, AddCategoryDialogFragment.TAG)
        }
        binding.etSearch.doAfterTextChanged { viewModel.onSearch(it.toString()) }

        parentFragmentManager.setFragmentResultListener(
            AddCategoryDialogFragment.RESULT_KEY, viewLifecycleOwner
        ) { _, b ->
            viewModel.save(
                b.getString(AddCategoryDialogFragment.ARG_ID),
                CategoryInput(
                    name = b.getString(AddCategoryDialogFragment.ARG_NAME)!!,
                    description = b.getString(AddCategoryDialogFragment.ARG_DESC)?.ifEmpty { null }
                )
            )
        }

        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
