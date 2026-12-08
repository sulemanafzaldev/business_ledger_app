package com.bkuc.businessledger.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bkuc.businessledger.di.appContainer
import androidx.recyclerview.widget.LinearLayoutManager
import com.bkuc.businessledger.R
import com.bkuc.businessledger.adapter.SaleAdapter
import com.bkuc.businessledger.databinding.FragmentSalesBinding
import com.bkuc.businessledger.databinding.ItemStatCardBinding
import com.bkuc.businessledger.utils.formatRs
import com.bkuc.businessledger.ui.dialog.NewSaleDialogFragment
import com.bkuc.businessledger.viewmodel.SalesViewModel

class SalesFragment : Fragment() {

    private var _binding: FragmentSalesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SalesViewModel by viewModels { appContainer.viewModelFactory }
    private val adapter = SaleAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSalesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvSales.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSales.adapter = adapter

        setupCards()

        binding.btnNewSale.setOnClickListener {
            NewSaleDialogFragment().show(parentFragmentManager, NewSaleDialogFragment.TAG)
        }
        binding.etSearch.doAfterTextChanged { viewModel.onSearch(it.toString()) }

        parentFragmentManager.setFragmentResultListener(
            NewSaleDialogFragment.RESULT_KEY, viewLifecycleOwner
        ) { _, _ -> viewModel.load() }

        viewModel.items.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.summary.observe(viewLifecycleOwner) { s ->
            binding.cardTotal.tvValue.text = formatRs(s.total)
            binding.cardProfit.tvValue.text = formatRs(s.profit)
            binding.cardUnits.tvValue.text = s.units.toString()
        }

        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
    }

    private fun setupCards() {
        with(binding) {
            cardTotal.setup("Total sales", "Recorded sales",
                R.drawable.ic_dollar, R.color.icon_blue, R.color.icon_blue_bg)
            cardProfit.setup("Gross profit", "Before expenses",
                R.drawable.ic_wallet, R.color.icon_green, R.color.icon_green_bg)
            cardUnits.setup("Units sold", "Across all sales",
                R.drawable.ic_sales, R.color.icon_slate, R.color.icon_slate_bg)
        }
    }

    private fun ItemStatCardBinding.setup(
        title: String, subtitle: String,
        @DrawableRes icon: Int, @ColorRes iconColor: Int, @ColorRes bgColor: Int
    ) {
        val ctx = requireContext()
        tvTitle.text = title
        tvSubtitle.text = subtitle
        ivIcon.setImageResource(icon)
        ivIcon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, iconColor))
        iconBg.setCardBackgroundColor(ContextCompat.getColor(ctx, bgColor))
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
