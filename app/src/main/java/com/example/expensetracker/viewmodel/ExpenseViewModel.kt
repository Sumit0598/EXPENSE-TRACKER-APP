package com.example.expensetracker.viewmodel

import android.app.Application
import androidx.lifecycle.*
import androidx.lifecycle.AndroidViewModel
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseDatabase
import kotlinx.coroutines.launch

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = ExpenseDatabase.getDatabase(application).expenseDao()
    val allExpenses: LiveData<List<Expense>> = dao.getAllExpenses()

    fun insert(expense: Expense) = viewModelScope.launch {
        dao.insert(expense)
    }

    fun delete(expense: Expense) = viewModelScope.launch {
        dao.delete(expense)
    }
}
