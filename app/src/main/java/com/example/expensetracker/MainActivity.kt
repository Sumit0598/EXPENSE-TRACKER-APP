package com.example.expensetracker

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.expensetracker.data.Expense
import com.example.expensetracker.ui.ExpenseAdapter
import com.example.expensetracker.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private val viewModel: ExpenseViewModel by viewModels()
    private lateinit var adapter: ExpenseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<Button>(R.id.btnViewChart).setOnClickListener {
            startActivity(Intent(this, ChartActivity::class.java))
        }


        val titleInput = findViewById<EditText>(R.id.editTitle)
        val amountInput = findViewById<EditText>(R.id.editAmount)
        val addButton = findViewById<Button>(R.id.btnAdd)
        val totalText = findViewById<TextView>(R.id.totalText)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val categorySpinner = findViewById<Spinner>(R.id.categorySpinner)
        val viewChartButton = findViewById<Button>(R.id.btnViewChart)

        // Set up the Spinner with the categories array
        ArrayAdapter.createFromResource(
            this,
            R.array.categories, // defined in res/values/strings.xml
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            categorySpinner.adapter = adapter
        }

        // Adapter with delete callback
        adapter = ExpenseAdapter { expense ->
            viewModel.delete(expense)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Observe all expenses
        viewModel.allExpenses.observe(this) { expenses ->
            adapter.setExpenses(expenses)

            // Calculate total
            val total = expenses.sumOf { it.amount }
            totalText.text = "Total: ₹%.2f".format(total)
        }

        // Add expense
        addButton.setOnClickListener {
            val title = titleInput.text.toString()
            val amount = amountInput.text.toString().toDoubleOrNull()
            val selectedCategory = categorySpinner.selectedItem.toString()

            if (title.isNotBlank() && amount != null) {
                val date = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
                val expense = Expense(
                    title = title,
                    amount = amount,
                    date = date,
                    category = selectedCategory
                )
                viewModel.insert(expense)

                titleInput.text.clear()
                amountInput.text.clear()
                categorySpinner.setSelection(0)
            } else {
                Toast.makeText(this, "Please enter title and valid amount", Toast.LENGTH_SHORT).show()
            }
        }

        // View chart button logic
        viewChartButton.setOnClickListener {
            startActivity(Intent(this, ChartActivity::class.java))
        }
    }
}
