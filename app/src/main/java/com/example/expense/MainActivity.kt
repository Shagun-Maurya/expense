package com.example.expense

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expense.adapter.ExpenseAdapter
import com.example.expense.data.ExpenseDatabase
import com.example.expense.databinding.ActivityMainBinding
import com.example.expense.ui.AddExpenseActivity
import com.example.expense.ui.EditExpenseActivity
import com.example.expense.ui.CalendarActivity
import com.example.expense.ui.GroupExpenseActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: ExpenseAdapter
    private val db by lazy { ExpenseDatabase.getDatabase(this) }

    // ViewBinding object
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ExpenseAdapter { action, expense ->
            when (action) {
                ExpenseAdapter.Action.EDIT -> {
                    val intent = Intent(this, EditExpenseActivity::class.java)
                    intent.putExtra("expenseId", expense.id)
                    startActivity(intent)
                }
                ExpenseAdapter.Action.DELETE -> lifecycleScope.launch {
                    db.expenseDao().delete(expense)
                }
            }
        }


        binding.rvExpenses.layoutManager = LinearLayoutManager(this)
        binding.rvExpenses.adapter = adapter

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddExpenseActivity::class.java))
        }

        binding.btnCalendar.setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }

        binding.btnGroups.setOnClickListener {
            startActivity(Intent(this, GroupExpenseActivity::class.java))
        }

        // Observe DB
        lifecycleScope.launch {
            db.expenseDao().getAllExpensesFlow().collectLatest { list ->
                adapter.submitList(list)
                binding.tvSummary.text = "Total items: ${list.size}  |  Balance: ${
                    list.sumOf { if (it.type == "Income") it.amount else -it.amount }
                }"
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // refresh handled by Flow
    }
}
