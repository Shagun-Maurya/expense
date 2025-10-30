package com.example.expense.ui

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.expense.R
import com.example.expense.data.ExpenseDatabase
import kotlinx.android.synthetic.main.activity_edit_expense.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

class EditExpenseActivity : AppCompatActivity() {
    private val db by lazy { ExpenseDatabase.getDatabase(this) }
    private var expenseId: Int = 0
    private var expenseDate = Date()
    private lateinit var currentExpense: com.example.expense.data.Expense

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_expense)

        expenseId = intent.getIntExtra("expenseId", 0)
        if (expenseId == 0) finish()

        lifecycleScope.launch(Dispatchers.IO) {
            val all = db.expenseDao().getAllExpensesFlow() // Flow used for reading list
            // simplest: find by id within DB once
            val list = db.expenseDao().getExpensesBetween(0, Long.MAX_VALUE)
            val found = list.find { it.id == expenseId }
            found?.let {
                currentExpense = it
                expenseDate = it.date
                withContext(Dispatchers.Main) {
                    etUser.setText(it.userName)
                    etGroup.setText(it.groupName)
                    etDescription.setText(it.description)
                    etAmount.setText(it.amount.toString())
                    tvDate.text = com.example.expense.util.DateUtils.format(it.date)
                    val pos = if (it.type == "Income") 1 else 0
                    spType.setSelection(pos)
                }
            }
        }

        btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance().apply { time = expenseDate }
            DatePickerDialog(this,
                { _, y, m, d ->
                    cal.set(y, m, d)
                    expenseDate = cal.time
                    tvDate.text = com.example.expensetracker.util.DateUtils.format(expenseDate)
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnUpdate.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                val updated = currentExpense.copy(
                    userName = etUser.text.toString().ifBlank { "Unknown" },
                    groupName = etGroup.text.toString().ifBlank { null },
                    description = etDescription.text.toString(),
                    amount = etAmount.text.toString().toDoubleOrNull() ?: 0.0,
                    type = spType.selectedItem.toString(),
                    date = expenseDate
                )
                db.expenseDao().update(updated)
                finish()
            }
        }

        btnDelete.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                db.expenseDao().delete(currentExpense)
                finish()
            }
        }
    }
}
