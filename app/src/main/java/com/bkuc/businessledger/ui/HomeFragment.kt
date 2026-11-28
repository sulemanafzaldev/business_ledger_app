package com.bkuc.businessledger.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bkuc.businessledger.databinding.FragmentHomeBinding
import androidx.navigation.fragment.findNavController
import com.bkuc.businessledger.R
import com.bkuc.businessledger.databinding.ItemStatCardBinding
import com.bkuc.businessledger.homeviewmodel.HomeViewModel
import com.bkuc.businessledger.ui.dialog.NewSaleDialogFragment

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupCards()

        binding.btnNewSale.setOnClickListener {
            NewSaleDialogFragment().show(parentFragmentManager, NewSaleDialogFragment.TAG)
        }

        parentFragmentManager.setFragmentResultListener(
            NewSaleDialogFragment.RESULT_KEY, viewLifecycleOwner
        ) { _, _ ->
            viewModel.refresh()
        }

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            binding.tvDate.text = state.date
            binding.tvGreeting.text = state.greeting
            binding.cardSalesMonth.tvValue.text = state.salesThisMonth
            binding.cardGrossProfit.tvValue.text = state.grossProfit
            binding.cardNetProfit.tvValue.text = state.netProfit
            binding.cardTodaySales.tvValue.text = state.todaySales
            binding.cardProducts.tvValue.text = state.products
            binding.cardCategories.tvValue.text = state.categories
            binding.cardUnits.tvValue.text = state.unitsInStock
            binding.cardStockValue.tvValue.text = state.stockValue
        }
        // onViewCreated ke andar, viewModel.uiState.observe ke neeche
        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                android.widget.Toast.makeText(requireContext(), msg, android.widget.Toast.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
    }

    private fun setupCards() {
        with(binding) {
            cardSalesMonth.setup("Sales this month", "Recorded sales",
                R.drawable.ic_dollar, R.color.icon_blue, R.color.icon_blue_bg)
            cardGrossProfit.setup("Gross profit", "Before expenses",
                R.drawable.ic_arrow_up_right, R.color.icon_green, R.color.icon_green_bg)
            cardNetProfit.setup("Net profit", "After expenses",
                R.drawable.ic_wallet, R.color.icon_green, R.color.icon_green_bg)
            cardTodaySales.setup("Today’s sales", "Today so far",
                R.drawable.ic_bag, R.color.icon_orange, R.color.icon_orange_bg)

            cardProducts.setup("Products", "In your inventory",
                R.drawable.ic_products, R.color.icon_slate, R.color.icon_slate_bg)
            cardCategories.setup("Categories", "Product groups",
                R.drawable.ic_tag, R.color.icon_slate, R.color.icon_slate_bg)
            cardUnits.setup("Units in stock", "Across all products",
                R.drawable.ic_logo, R.color.icon_slate, R.color.icon_slate_bg)
            cardStockValue.setup("Stock value", "At purchase cost",
                R.drawable.ic_wallet, R.color.icon_slate, R.color.icon_slate_bg)
        }
    }

    private fun ItemStatCardBinding.setup(
        title: String,
        subtitle: String,
        @DrawableRes icon: Int,
        @ColorRes iconColor: Int,
        @ColorRes bgColor: Int
    ) {
        val ctx = requireContext()
        tvTitle.text = title
        tvSubtitle.text = subtitle
        ivIcon.setImageResource(icon)
        ivIcon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, iconColor))
        iconBg.setCardBackgroundColor(ContextCompat.getColor(ctx, bgColor))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }
}