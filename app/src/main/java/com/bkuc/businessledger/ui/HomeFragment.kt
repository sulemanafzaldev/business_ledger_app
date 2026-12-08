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
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bkuc.businessledger.di.appContainer
import androidx.navigation.fragment.findNavController
import com.bkuc.businessledger.R
import com.bkuc.businessledger.data.ProductInput
import com.bkuc.businessledger.databinding.FragmentHomeBinding
import com.bkuc.businessledger.databinding.ItemQuickActionBinding
import com.bkuc.businessledger.databinding.ItemStatCardBinding
import com.bkuc.businessledger.ui.dialog.AddProductDialogFragment
import com.bkuc.businessledger.ui.dialog.AddPurchaseDialogFragment
import com.bkuc.businessledger.ui.dialog.AddExpenseDialogFragment
import com.bkuc.businessledger.ui.dialog.NewSaleDialogFragment
import com.bkuc.businessledger.utils.renderDaily
import com.bkuc.businessledger.viewmodel.HomeViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels { appContainer.viewModelFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupCards()
        setupQuickActions()

        binding.btnNewSale.setOnClickListener {
            NewSaleDialogFragment().show(parentFragmentManager, NewSaleDialogFragment.TAG)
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

        viewModel.chart.observe(viewLifecycleOwner) { c ->
            binding.tvOverview.text = c.title
            binding.tvChartValue.text = c.total
            binding.tvChartProfit.text = c.profit
            binding.homeChart.renderDaily(c.daily)
        }

        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
    }

    private fun setupQuickActions() {
        binding.qaProduct.setup("Add product", R.drawable.ic_products)
        binding.qaPurchase.setup("Add purchase", R.drawable.ic_purchases)
        binding.qaSale.setup("New sale", R.drawable.ic_sales)
        binding.qaExpense.setup("Add expense", R.drawable.ic_wallet)

        val fm = parentFragmentManager

        binding.qaProduct.root.setOnClickListener {
            AddProductDialogFragment.newInstance().show(fm, AddProductDialogFragment.TAG)
        }
        binding.qaPurchase.root.setOnClickListener {
            AddPurchaseDialogFragment().show(fm, AddPurchaseDialogFragment.TAG)
        }
        binding.qaSale.root.setOnClickListener {
            NewSaleDialogFragment().show(fm, NewSaleDialogFragment.TAG)
        }
        binding.qaExpense.root.setOnClickListener {
            AddExpenseDialogFragment().show(fm, AddExpenseDialogFragment.TAG)
        }
        binding.btnViewExpenses.setOnClickListener { openExpenses() }
        binding.btnCategories.setOnClickListener {
            findNavController().navigate(R.id.categoriesFragment)
        }

        // Dialogs band hone ke baad dashboard refresh
        fm.setFragmentResultListener(NewSaleDialogFragment.RESULT_KEY, viewLifecycleOwner) { _, _ ->
            viewModel.refresh()
        }
        fm.setFragmentResultListener(AddPurchaseDialogFragment.RESULT_KEY, viewLifecycleOwner) { _, _ ->
            viewModel.refresh()
        }
        fm.setFragmentResultListener(AddExpenseDialogFragment.RESULT_KEY, viewLifecycleOwner) { _, result ->
            viewModel.addExpense(
                title = result.getString(AddExpenseDialogFragment.ARG_TITLE).orEmpty(),
                amount = result.getDouble(AddExpenseDialogFragment.ARG_AMOUNT),
                expenseDate = result.getString(AddExpenseDialogFragment.ARG_DATE).orEmpty()
            )
        }
        fm.setFragmentResultListener(AddProductDialogFragment.RESULT_KEY, viewLifecycleOwner) { _, b ->
            viewModel.addProduct(
                ProductInput(
                    name = b.getString(AddProductDialogFragment.ARG_NAME)!!,
                    unit = b.getString(AddProductDialogFragment.ARG_UNIT)?.ifEmpty { null },
                    category = b.getString(AddProductDialogFragment.ARG_CATEGORY)?.ifEmpty { null },
                    stock = b.getInt(AddProductDialogFragment.ARG_STOCK),
                    lowStockLevel = b.getInt(AddProductDialogFragment.ARG_LOW),
                    purchasePrice = b.getDouble(AddProductDialogFragment.ARG_BUY),
                    salePrice = b.getDouble(AddProductDialogFragment.ARG_SELL)
                )
            )
        }
    }

    private fun openExpenses() =
        findNavController().navigate(R.id.expensesFragment)

    private fun ItemQuickActionBinding.setup(label: String, @DrawableRes icon: Int) {
        tvLabel.text = label
        ivIcon.setImageResource(icon)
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
        viewModel.refresh()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
