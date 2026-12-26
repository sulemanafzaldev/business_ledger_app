package com.bkuc.businessledger.ui

import android.animation.ValueAnimator
import android.content.res.ColorStateList
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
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
import com.bkuc.businessledger.databinding.ItemHomeLowStockBinding
import com.bkuc.businessledger.databinding.ItemHomeTransactionBinding
import com.bkuc.businessledger.databinding.ItemQuickActionBinding
import com.bkuc.businessledger.databinding.ItemDashboardMetricBinding
import com.bkuc.businessledger.ui.dialog.AddProductDialogFragment
import com.bkuc.businessledger.ui.dialog.AddPurchaseDialogFragment
import com.bkuc.businessledger.ui.dialog.AddExpenseDialogFragment
import com.bkuc.businessledger.ui.dialog.NewSaleDialogFragment
import com.bkuc.businessledger.utils.formatRs
import com.bkuc.businessledger.utils.renderMonthly
import com.bkuc.businessledger.viewmodel.HomeViewModel
import kotlin.math.abs

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels { appContainer.viewModelFactory }
    private var chartAnimated = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupCards()
        setupQuickActions()
        if (savedInstanceState == null && animationsEnabled()) {
            animateSection(binding.dashboardHero, 0L)
            animateSection(binding.dashboardActions, 70L)
            animateSection(binding.dashboardSnapshot, 140L)
        }

        binding.btnNewSale.setOnClickListener {
            NewSaleDialogFragment().show(parentFragmentManager, NewSaleDialogFragment.TAG)
        }

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            binding.tvDate.text = state.date
            binding.tvGreeting.text = state.greeting
            binding.tvHeroSales.text = state.salesThisMonth
            binding.cardGrossProfit.tvValue.text = state.grossProfit
            binding.cardNetProfit.tvValue.text = state.netProfit
            binding.cardTodaySales.tvValue.text = state.todaySales
            binding.cardExpensesMonth.tvValue.text = state.expensesThisMonth
            binding.tvProductsCount.text = state.products
            binding.tvCategoriesCount.text = state.categories
            binding.tvUnitsCount.text = state.unitsInStock
            binding.tvStockValue.text = state.stockValue
            renderRecentTransactions(state.recentSales)
            renderLowStock(state.lowStockProducts)
        }

        viewModel.chart.observe(viewLifecycleOwner) { c ->
            binding.tvOverview.text = c.title
            binding.tvChartValue.text = c.total
            binding.tvChartProfit.text = c.profit
            binding.homeChart.renderMonthly(c.months, c.sales, c.profits)
            if (!chartAnimated && c.months.isNotEmpty()) {
                chartAnimated = true
                if (animationsEnabled()) binding.homeChart.animateY(480)
            }
        }

        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
    }

    private fun setupQuickActions() {
        binding.qaProduct.setup("Add product", "Inventory", R.drawable.ic_products,
            R.color.icon_blue, R.color.icon_blue_bg)
        binding.qaPurchase.setup("Add purchase", "Stock in", R.drawable.ic_purchases,
            R.color.icon_slate, R.color.icon_slate_bg)
        binding.qaSale.setup("New sale", "Revenue", R.drawable.ic_sales,
            R.color.icon_green, R.color.icon_green_bg)
        binding.qaExpense.setup("Add expense", "Costs", R.drawable.ic_wallet,
            R.color.icon_orange, R.color.icon_orange_bg)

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
        binding.btnAllSales.setOnClickListener { openSales() }
        binding.btnAllProducts.setOnClickListener { openProducts() }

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

    private fun ItemQuickActionBinding.setup(
        label: String, hint: String, @DrawableRes icon: Int,
        @ColorRes iconColor: Int, @ColorRes bgColor: Int
    ) {
        tvLabel.text = label
        tvHint.text = hint
        quickActionIvIcon.setImageResource(icon)
        quickActionIvIcon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), iconColor))
        quickActionIconBg.setCardBackgroundColor(ContextCompat.getColor(requireContext(), bgColor))
    }

    private fun setupCards() {
        with(binding) {
            cardGrossProfit.setup("Gross profit", "Before expenses",
                R.drawable.ic_arrow_up_right, R.color.icon_green, R.color.icon_green_bg)
            cardNetProfit.setup("Net profit", "After expenses",
                R.drawable.ic_wallet, R.color.icon_green, R.color.icon_green_bg)
            cardTodaySales.setup("Today’s sales", "Today so far",
                R.drawable.ic_bag, R.color.icon_orange, R.color.icon_orange_bg)
            cardExpensesMonth.setup("Expenses this month", "Current month",
                R.drawable.ic_document, R.color.icon_slate, R.color.icon_slate_bg)

        }
    }

    private fun renderRecentTransactions(sales: List<com.bkuc.businessledger.data.Sale>) {
        val container = binding.llRecentTransactions
        container.removeAllViews()
        if (sales.isEmpty()) {
            container.addView(binding.tvEmptyRecent)
            return
        }

        sales.forEachIndexed { index, sale ->
            val row = ItemHomeTransactionBinding.inflate(layoutInflater, container, false)
            row.tvTitle.text = sale.title
            val quantityLabel = if (sale.quantity == 1) "1 item" else "${sale.quantity} items"
            row.tvSub.text = listOfNotNull(
                "Sale",
                sale.dateText,
                quantityLabel,
                sale.customerName?.takeIf { it.isNotBlank() } ?: "Walk-in customer"
            ).joinToString(" · ")
            row.tvTotal.text = formatRs(sale.total)
            val positiveProfit = sale.profit >= 0
            row.tvProfit.text = (if (positiveProfit) "+" else "−") +
                    formatRs(abs(sale.profit))
            row.tvProfit.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (positiveProfit) R.color.profit_green else R.color.loss_red
                )
            )
            row.btnDetails.setOnClickListener { openSales() }
            row.root.setOnClickListener { openSales() }
            container.addView(row.root)
            if (index < sales.lastIndex) {
                View(requireContext()).apply {
                    setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.divider))
                    container.addView(this, ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1)
                    ))
                }
            }
        }
    }

    private fun renderLowStock(products: List<com.bkuc.businessledger.data.Product>) {
        val container = binding.llLowStock
        container.removeAllViews()
        if (products.isEmpty()) {
            container.addView(binding.tvEmptyStock)
            return
        }

        products.forEachIndexed { index, product ->
            val row = ItemHomeLowStockBinding.inflate(layoutInflater, container, false)
            row.tvTitle.text = product.title
            val outOfStock = product.stock <= 0
            row.tvStatus.text = if (outOfStock) "Out of stock" else "${product.stock} left"
            val iconBackground = if (outOfStock) R.color.badge_red_bg else R.color.badge_orange_bg
            val iconForeground = if (outOfStock) R.color.badge_red_text else R.color.badge_orange_text
            row.cardIcon.setCardBackgroundColor(
                ContextCompat.getColor(requireContext(), iconBackground)
            )
            row.ivIcon.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), iconForeground)
            )
            row.tvStatus.setTextColor(ContextCompat.getColor(requireContext(), iconForeground))
            row.root.setOnClickListener { openProducts() }
            container.addView(row.root)
            if (index < products.lastIndex) {
                View(requireContext()).apply {
                    setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.divider))
                    container.addView(this, ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1)
                    ))
                }
            }
        }
    }

    private fun openSales() = findNavController().navigate(R.id.salesFragment)

    private fun openProducts() = findNavController().navigate(R.id.productsFragment)

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun ItemDashboardMetricBinding.setup(
        title: String, subtitle: String,
        @DrawableRes icon: Int, @ColorRes iconColor: Int, @ColorRes bgColor: Int
    ) {
        val ctx = requireContext()
        tvTitle.text = title
        tvSubtitle.text = subtitle
        dashboardMetricIvIcon.setImageResource(icon)
        dashboardMetricIvIcon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, iconColor))
        dashboardMetricIconBg.setCardBackgroundColor(ContextCompat.getColor(ctx, bgColor))
    }

    private fun animationsEnabled(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled()

    private fun animateSection(section: View, delay: Long) {
        section.alpha = 0f
        section.translationY = dp(10).toFloat()
        section.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delay)
            .setDuration(260L)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        chartAnimated = false
        _binding = null
    }
}
