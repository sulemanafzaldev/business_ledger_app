package com.bkuc.businessledger.utils


import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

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
    setTouchEnabled(false)            // NestedScrollView mein scroll na ruke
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