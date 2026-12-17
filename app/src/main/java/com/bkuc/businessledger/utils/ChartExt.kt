package com.bkuc.businessledger.utils

import androidx.core.content.ContextCompat
import com.bkuc.businessledger.R
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter

data class ChartPoint(val label: String, val sales: Double, val profit: Double)

fun LineChart.render(points: List<ChartPoint>) {
    val blue = 0xFF3B82F6.toInt()
    val green = 0xFF16A34A.toInt()
    val gray = 0xFF6B7280.toInt()
    val grid = 0xFFE5E7EB.toInt()

    val salesSet = LineDataSet(
        points.mapIndexed { i, p -> Entry(i.toFloat(), p.sales.toFloat()) }, "Sales"
    ).apply {
        color = blue
        setCircleColor(blue)
        lineWidth = 2.5f
        circleRadius = 3.5f
        setDrawCircleHole(false)
        setDrawValues(false)
    }

    val profitSet = LineDataSet(
        points.mapIndexed { i, p -> Entry(i.toFloat(), p.profit.toFloat()) }, "Profit"
    ).apply {
        color = green
        lineWidth = 2.5f
        setDrawCircles(false)
        setDrawValues(false)
    }

    data = LineData(salesSet, profitSet)

    description.isEnabled = false
    axisRight.isEnabled = false
    setTouchEnabled(false)
    setExtraOffsets(8f, 8f, 8f, 8f)

    axisLeft.apply {
        axisMinimum = 0f
        setDrawLabels(false)
        setDrawAxisLine(false)
        gridColor = grid
        enableGridDashedLine(10f, 10f, 0f)
    }

    xAxis.apply {
        position = XAxis.XAxisPosition.BOTTOM
        valueFormatter = IndexAxisValueFormatter(points.map { it.label })
        granularity = 1f
        setDrawGridLines(false)
        setDrawAxisLine(false)
        textColor = gray
        textSize = 12f
    }

    legend.apply {
        verticalAlignment = Legend.LegendVerticalAlignment.TOP
        horizontalAlignment = Legend.LegendHorizontalAlignment.LEFT
        form = Legend.LegendForm.CIRCLE
        textColor = gray
        textSize = 13f
    }

    invalidate()
}

fun BarChart.renderMonthly(months: List<String>, sales: List<Float>, profits: List<Float>) {
    val blue = ContextCompat.getColor(context, R.color.brand_blue)
    val green = ContextCompat.getColor(context, R.color.profit_green)
    val gray = ContextCompat.getColor(context, R.color.text_secondary)
    val grid = ContextCompat.getColor(context, R.color.dialog_outline)

    val salesSet = BarDataSet(
        sales.mapIndexed { index, value -> BarEntry(index.toFloat(), value) }, "Sales"
    ).apply {
        color = blue
        setDrawValues(false)
    }
    val profitSet = BarDataSet(
        profits.mapIndexed { index, value -> BarEntry(index.toFloat(), value) }, "Profit"
    ).apply {
        color = green
        setDrawValues(false)
    }

    data = BarData(salesSet, profitSet).apply { barWidth = 0.32f }
    data.groupBars(0f, 0.28f, 0.04f)
    description.isEnabled = false
    legend.isEnabled = false
    axisRight.isEnabled = false
    setTouchEnabled(false)
    setDrawGridBackground(false)
    setDrawBorders(false)

    val positiveMaximum = (sales + profits).maxOrNull()?.coerceAtLeast(0f) ?: 0f
    val negativeMinimum = profits.minOrNull()?.coerceAtMost(0f) ?: 0f
    axisLeft.apply {
        axisMinimum = if (negativeMinimum < 0f) negativeMinimum * 1.15f else 0f
        axisMaximum = if (positiveMaximum > 0f) positiveMaximum * 1.12f else 1f
        setDrawAxisLine(false)
        gridColor = grid
        textColor = gray
        textSize = 10f
        enableGridDashedLine(8f, 8f, 0f)
        valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String = when {
                kotlin.math.abs(value) >= 1000f -> "${(value / 1000f).toInt()}K"
                else -> value.toInt().toString()
            }
        }
    }
    xAxis.apply {
        position = XAxis.XAxisPosition.BOTTOM
        setDrawGridLines(false)
        setDrawAxisLine(false)
        setCenterAxisLabels(true)
        granularity = 1f
        labelCount = months.size.coerceAtLeast(1)
        axisMinimum = 0f
        axisMaximum = months.size.toFloat().coerceAtLeast(1f)
        textColor = gray
        textSize = 10f
        valueFormatter = IndexAxisValueFormatter(months)
    }
    setExtraBottomOffset(4f)
    invalidate()
}
