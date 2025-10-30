package com.example.expense.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.expense.R
import com.example.expense.data.Expense
import com.example.expense.data.ExpenseDatabase
import kotlinx.android.synthetic.main.activity_add_expense.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

class AddExpenseActivity : AppCompatActivity() {
    private val db by lazy { ExpenseDatabase.getDatabase(this) }
    private var date: Date = Date()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_expense)

        val types = arrayOf("Expense", "Income")
        spType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, types)

        tvDate.text = com.example.expensetracker.util.DateUtils.format(date)
        btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance().apply { time = date }
            DatePickerDialog(this,
                { _, y, m, d ->
                    cal.set(y, m, d)
                    date = cal.time
                    tvDate.text = com.example.expensetracker.util.DateUtils.format(date)
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnSave.setOnClickListener {
            val user = etUser.text.toString().ifBlank { "Unknown" }
            val group = etGroup.text.toString().ifBlank { null }
            val desc = etDescription.text.toString()
            val amount = etAmount.text.toString().toDoubleOrNull() ?: 0.0
            val type = spType.selectedItem.toString()

            val expense = Expense(
                userName = user,
                groupName = group,
                description = desc,
                amount = amount,
                type = type,
                date = date
            )
            lifecycleScope.launch(Dispatchers.IO) {
                db.expenseDao().insert(expense)
                finish()
            }
        }
    }
}
