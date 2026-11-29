package com.bkuc.businessledger.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bkuc.businessledger.adapter.ProductAdapter
import com.bkuc.businessledger.data.ProductInput
import com.bkuc.businessledger.data.StockStatus
import com.bkuc.businessledger.databinding.FragmentProductsBinding
import com.bkuc.businessledger.ui.dialog.AddProductDialogFragment
import com.bkuc.businessledger.viewmodel.ProductsViewModel
import io.github.jan.supabase.auth.auth

class ProductsFragment : Fragment() {

    private var _binding: FragmentProductsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProductsViewModel by viewModels()

    private val adapter = ProductAdapter(
        onEdit = {
            AddProductDialogFragment.newInstance(it)
                .show(parentFragmentManager, AddProductDialogFragment.TAG)
        },
        onDelete = { product ->
            AlertDialog.Builder(requireContext())
                .setTitle("Delete product?")
                .setMessage("${product.title} will be removed.")
                .setPositiveButton("Delete") { _, _ -> viewModel.delete(product) }
                .setNegativeButton("Cancel", null)
                .show()
        }
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Toast.makeText(
            requireContext(),
            "User: " + (com.bkuc.businessledger.data.SupabaseProvider.client.auth.currentUserOrNull()?.email ?: "NOT LOGGED IN"),
            Toast.LENGTH_LONG
        ).show()
        binding.rvProducts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProducts.adapter = adapter

        // Status filter
        val statuses = StockStatus.entries.toTypedArray()
        binding.actvStatus.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, statuses.map { it.label })
        )

        binding.actvStatus.setText(StockStatus.ALL.label, false)
        binding.actvStatus.setOnClickListener { binding.actvStatus.showDropDown() }
        binding.actvStatus.setOnItemClickListener { _, _, pos, _ ->
            viewModel.onStatusSelected(statuses[pos])
        }

        binding.etSearch.doAfterTextChanged { viewModel.onSearch(it.toString()) }

        binding.btnAddProduct.setOnClickListener {
            AddProductDialogFragment.newInstance().show(parentFragmentManager, AddProductDialogFragment.TAG)
        }

        // Result from Add/Edit dialog
        parentFragmentManager.setFragmentResultListener(
            AddProductDialogFragment.RESULT_KEY, viewLifecycleOwner
        ) { _, b ->
            val input = ProductInput(
                name = b.getString(AddProductDialogFragment.ARG_NAME)!!,
                unit = b.getString(AddProductDialogFragment.ARG_UNIT)?.ifEmpty { null },
                category = b.getString(AddProductDialogFragment.ARG_CATEGORY)?.ifEmpty { null },
                stock = b.getInt(AddProductDialogFragment.ARG_STOCK),
                lowStockLevel = b.getInt(AddProductDialogFragment.ARG_LOW),
                purchasePrice = b.getDouble(AddProductDialogFragment.ARG_BUY),
                salePrice = b.getDouble(AddProductDialogFragment.ARG_SELL)
            )
            viewModel.save(b.getString(AddProductDialogFragment.ARG_ID), input)
        }

        viewModel.items.observe(viewLifecycleOwner) { adapter.submitList(it) }
        viewModel.count.observe(viewLifecycleOwner) { binding.tvCount.text = it }
        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()   // refresh after sales change stock
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}