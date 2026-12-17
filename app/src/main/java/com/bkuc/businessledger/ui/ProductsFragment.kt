package com.bkuc.businessledger.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bkuc.businessledger.di.appContainer
import androidx.recyclerview.widget.LinearLayoutManager
import com.bkuc.businessledger.adapter.ProductAdapter
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.ProductInput
import com.bkuc.businessledger.data.StockStatus
import com.bkuc.businessledger.databinding.FragmentProductsBinding
import com.bkuc.businessledger.ui.dialog.AddProductDialogFragment
import com.bkuc.businessledger.ui.dialog.ProductDetailDialogFragment
import com.bkuc.businessledger.viewmodel.ProductsViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Locale

class ProductsFragment : Fragment() {

    private var _binding: FragmentProductsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProductsViewModel by viewModels { appContainer.viewModelFactory }

    private val allCategoriesLabel = "All categories"

    private val adapter = ProductAdapter(
        //onView = { showDetails(it) },
        onView = {
            ProductDetailDialogFragment.newInstance(it)
                .show(parentFragmentManager, ProductDetailDialogFragment.TAG)
        },
        onEdit = {
            AddProductDialogFragment.newInstance(it)
                .show(parentFragmentManager, AddProductDialogFragment.TAG)
        },
        onDelete = { product ->
            MaterialAlertDialogBuilder(requireContext())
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
        binding.rvProducts.layoutManager = LinearLayoutManager(requireContext())
        setupPagedList(binding.rvProducts, adapter, viewModel.items, binding.tvEmpty)

        setupCategoryFilter()
        setupStatusFilter()

        binding.etSearch.doAfterTextChanged { viewModel.onSearch(it.toString()) }

        binding.btnAddProduct.setOnClickListener {
            AddProductDialogFragment.newInstance()
                .show(parentFragmentManager, AddProductDialogFragment.TAG)
        }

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

        viewModel.count.observe(viewLifecycleOwner) { binding.tvCount.text = it }
        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
    }

    private fun setupCategoryFilter() {
        binding.actvCategory.setText(allCategoriesLabel, false)
        binding.actvCategory.setOnClickListener { binding.actvCategory.showDropDown() }

        viewModel.categories.observe(viewLifecycleOwner) { list ->
            val options = listOf(allCategoriesLabel) + list
            binding.actvCategory.setAdapter(
                ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, options)
            )
            binding.actvCategory.setOnItemClickListener { _, _, pos, _ ->
                viewModel.onCategorySelected(if (pos == 0) null else options[pos])
            }
        }
    }

    private fun setupStatusFilter() {
        val statuses = StockStatus.entries.toTypedArray()
        binding.actvStatus.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, statuses.map { it.label })
        )
        binding.actvStatus.setText(StockStatus.ALL.label, false)
        binding.actvStatus.setOnClickListener { binding.actvStatus.showDropDown() }
        binding.actvStatus.setOnItemClickListener { _, _, pos, _ ->
            viewModel.onStatusSelected(statuses[pos])
        }
    }

    private fun showDetails(p: Product) {
        val rs = { v: Double -> "Rs " + NumberFormat.getIntegerInstance(Locale.US).format(v.toLong()) }
        val message = """
            Category: ${p.category?.takeIf { it.isNotBlank() } ?: "-"}
            Purchase price: ${rs(p.purchasePrice)}
            Sale price: ${rs(p.salePrice)}
            Profit per unit: ${rs(p.salePrice - p.purchasePrice)}

            In stock: ${p.stock}
            Low stock alert: ${p.lowStockLevel}
            Status: ${p.status.label}
            Stock value: ${rs(p.stock * p.purchasePrice)}
        """.trimIndent()

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(p.title)
            .setMessage(message)
            .setPositiveButton("Close", null)
            .setNeutralButton("Edit") { _, _ ->
                AddProductDialogFragment.newInstance(p)
                    .show(parentFragmentManager, AddProductDialogFragment.TAG)
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
