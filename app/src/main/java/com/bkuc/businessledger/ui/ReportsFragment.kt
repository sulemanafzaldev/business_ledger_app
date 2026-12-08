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
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bkuc.businessledger.di.appContainer
import com.bkuc.businessledger.R
import com.bkuc.businessledger.databinding.FragmentReportsBinding
import com.bkuc.businessledger.databinding.ItemBestSellerBinding
import com.bkuc.businessledger.databinding.ItemStatCardBinding
import com.bkuc.businessledger.databinding.ItemStockRowBinding
import com.bkuc.businessledger.utils.formatRs
import com.bkuc.businessledger.utils.render
import com.bkuc.businessledger.viewmodel.Period
import com.bkuc.businessledger.viewmodel.ReportUi
import com.bkuc.businessledger.viewmodel.ReportsViewModel

class ReportsFragment : Fragment() {

    private var _binding: FragmentReportsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ReportsViewModel by viewModels { appContainer.viewModelFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.chipGroup.setOnCheckedStateChangeListener { _, ids ->
            when (ids.firstOrNull()) {
                R.id.chipToday -> viewModel.onPeriod(Period.TODAY)
                R.id.chipWeek -> viewModel.onPeriod(Period.WEEK)
                R.id.chipMonth -> viewModel.onPeriod(Period.MONTH)
                R.id.chipPrevious -> viewModel.onPeriod(Period.PREVIOUS)
            }
        }

        viewModel.ui.observe(viewLifecycleOwner) { render(it) }
        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
    }

    private fun render(s: ReportUi) {
        with(binding) {
            cardSales.bind("Total sales", s.periodLabel, formatRs(s.totalSales),
                R.drawable.ic_dollar, R.color.icon_blue, R.color.icon_blue_bg)
            cardCogs.bind("Cost of goods", "At recorded cost", formatRs(s.cogs),
                R.drawable.ic_purchases, R.color.icon_slate, R.color.icon_slate_bg)
            cardGross.bind("Gross profit", "Sales less cost", formatRs(s.gross),
                R.drawable.ic_arrow_up_right, R.color.icon_green, R.color.icon_green_bg)
            cardExpenses.bind("Expenses", s.periodLabel, formatRs(s.expenses),
                R.drawable.ic_wallet, R.color.icon_orange, R.color.icon_orange_bg)
            cardNet.bind("Net profit", "After expenses", formatRs(s.net),
                R.drawable.ic_reports, R.color.icon_green, R.color.icon_green_bg)

            chart.render(s.chart)

            llBest.removeAllViews()
            tvNoBest.isVisible = s.best.isEmpty()
            s.best.forEach { b ->
                val row = ItemBestSellerBinding.inflate(layoutInflater, llBest, false)
                row.tvRank.text = b.rank.toString()
                row.tvTitle.text = b.title
                row.tvUnits.text = "${b.units} sold"
                row.tvProfit.text = "${formatRs(b.profit)} profit"
                llBest.addView(row.root)
            }

            llStock.removeAllViews()
            s.stock.forEach { p ->
                val row = ItemStockRowBinding.inflate(layoutInflater, llStock, false)
                row.tvName.text = p.title
                row.tvMeta.text = listOfNotNull(
                    p.category?.takeIf { it.isNotBlank() },
                    "Buy ${formatRs(p.purchasePrice)}",
                    "Sell ${formatRs(p.salePrice)}"
                ).joinToString(" · ")
                row.tvStock.text = p.stock.toString()
                llStock.addView(row.root)
            }
        }
    }

    private fun ItemStatCardBinding.bind(
        title: String, subtitle: String, value: String,
        @DrawableRes icon: Int, @ColorRes iconColor: Int, @ColorRes bgColor: Int
    ) {
        val ctx = requireContext()
        tvTitle.text = title
        tvSubtitle.text = subtitle
        tvValue.text = value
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
