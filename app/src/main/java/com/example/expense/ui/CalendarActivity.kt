package com.example.expense.ui

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expense.R
import com.example.expense.adapter.ExpenseAdapter
import com.example.expense.data.ExpenseDatabase
import com.example.expense.util.DateUtils
import kotlinx.android.synthetic.main.activity_calendar.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

class CalendarActivity : AppCompatActivity() {
    private val db by lazy { ExpenseDatabase.getDatabase(this) }
    private lateinit var adapter: ExpenseAdapter
    private var selectedDate = Date()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        adapter = ExpenseAdapter { _, _ -> }
        rvCalendar.layoutManager = LinearLayoutManager(this)
        rvCalendar.adapter = adapter

        tvSelectedDate.text = DateUtils.format(selectedDate)
        btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance().apply { time = selectedDate }
            DatePickerDialog(this,
                { _, y, m, d ->
                    cal.set(y, m, d)
                    selectedDate = cal.time
                    tvSelectedDate.text = DateUtils.format(selectedDate)
                    loadForDate(selectedDate)
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        loadForDate(selectedDate)
    }

    private fun loadForDate(date: Date) {
        lifecycleScope.launch(Dispatchers.IO) {
            val start = DateUtils.dayStartMillis(date)
            val end = DateUtils.dayEndMillis(date)
            val list = db.expenseDao().getExpensesBetween(start, end)
            withContext(Dispatchers.Main) {
                adapter.submitList(list)
                tvTotal.text = "Total: ${list.sumOf { if (it.type == "Income") it.amount else -it.amount }}"
            }
        }
    }
}
