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
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bkuc.businessledger.di.appContainer
import androidx.recyclerview.widget.LinearLayoutManager
import com.bkuc.businessledger.R
import com.bkuc.businessledger.adapter.PurchaseAdapter
import com.bkuc.businessledger.databinding.FragmentPurchasesBinding
import com.bkuc.businessledger.databinding.ItemStatCardBinding
import com.bkuc.businessledger.utils.formatRs
import com.bkuc.businessledger.ui.dialog.AddPurchaseDialogFragment
import com.bkuc.businessledger.viewmodel.PurchasesViewModel

class PurchasesFragment : Fragment() {

    private var _binding: FragmentPurchasesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PurchasesViewModel by viewModels { appContainer.viewModelFactory }
    private val adapter = PurchaseAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPurchasesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvPurchases.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPurchases.adapter = adapter

        setupCards()

        binding.btnAddPurchase.setOnClickListener {
            AddPurchaseDialogFragment().show(parentFragmentManager, AddPurchaseDialogFragment.TAG)
        }
        binding.tvDismiss.setOnClickListener { viewModel.dismissBanner() }
        binding.etSearch.doAfterTextChanged { viewModel.onSearch(it.toString()) }

        parentFragmentManager.setFragmentResultListener(
            AddPurchaseDialogFragment.RESULT_KEY, viewLifecycleOwner
        ) { _, _ -> viewModel.onPurchaseSaved() }

        viewModel.items.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.summary.observe(viewLifecycleOwner) { s ->
            binding.cardTotal.tvValue.text = formatRs(s.total)
            binding.cardCount.tvValue.text = s.count.toString()
            binding.cardUnits.tvValue.text = s.units.toString()
        }

        viewModel.banner.observe(viewLifecycleOwner) { text ->
            binding.bannerPurchase.isVisible = text != null
            binding.tvBanner.text = text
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
            cardTotal.setup(
                "Purchase total", "Recorded purchases",
                R.drawable.ic_dollar, R.color.icon_blue, R.color.icon_blue_bg
            )
            cardCount.setup(
                "Transactions", "Purchase records",
                R.drawable.ic_document, R.color.icon_slate, R.color.icon_slate_bg
            )
            cardUnits.setup(
                "Units purchased", "Total quantities",
                R.drawable.ic_truck, R.color.icon_slate, R.color.icon_slate_bg
            )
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
