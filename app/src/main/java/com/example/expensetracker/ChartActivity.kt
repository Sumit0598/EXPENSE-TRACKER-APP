package com.example.expensetracker

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.expensetracker.viewmodel.ExpenseViewModel
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class ChartActivity : AppCompatActivity() {

    private val viewModel: ExpenseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chart)  // Your layout with BarChart view

        val barChart = findViewById<BarChart>(R.id.barChart)

        viewModel.allExpenses.observe(this) { expenses ->
            val categoryTotals = expenses.groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amount } }
            val categories = categoryTotals.keys.toList()
            val entries = categoryTotals.entries.mapIndexed { index, entry ->
                BarEntry(index.toFloat(), entry.value.toFloat())
            }

            val dataSet = BarDataSet(entries, "Expenses by Category")
            dataSet.colors = listOf(
                Color.rgb(255, 99, 132),
                Color.rgb(54, 162, 235),
                Color.rgb(255, 206, 86),
                Color.rgb(75, 192, 192)
            )

            val data = BarData(dataSet).apply {
                barWidth = 0.9f
                setValueTextSize(12f)
                setValueTextColor(Color.WHITE) // Set bar value labels to white
            }

            barChart.apply {
                this.data = data
                setFitBars(true)
                description.isEnabled = false
                animateY(1000)
                setExtraBottomOffset(30f)
                setExtraLeftOffset(15f)
                setExtraRightOffset(15f)

                setBackgroundColor(Color.BLACK) // Dark background for contrast

                xAxis.apply {
                    isEnabled = true
                    setDrawLabels(true)
                    textColor = Color.WHITE
                    valueFormatter = IndexAxisValueFormatter(categories)
                    position = XAxis.XAxisPosition.BOTTOM
                    granularity = 1f
                    isGranularityEnabled = true
                    setDrawGridLines(false)
                    labelRotationAngle = 45f
                    textSize = 12f
                }

                axisLeft.apply {
                    isEnabled = true
                    setDrawLabels(true)
                    axisMinimum = 0f
                    textColor = Color.WHITE
                }

                axisRight.isEnabled = false

                legend.textColor = Color.WHITE
                description.textColor = Color.WHITE

                invalidate()
            }
        }
    }
}
