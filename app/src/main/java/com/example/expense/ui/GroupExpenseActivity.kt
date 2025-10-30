package com.example.expense.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expense.R
import com.example.expense.adapter.GroupAdapter
import com.example.expense.data.ExpenseDatabase
import kotlinx.android.synthetic.main.activity_group_expense.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GroupExpenseActivity : AppCompatActivity() {
    private val db by lazy { ExpenseDatabase.getDatabase(this) }
    private lateinit var adapter: GroupAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_group_expense)

        adapter = GroupAdapter(AddGroupActivity.groups) { group ->
            // When a group is selected, compute splitting using actual expenses from DB
            lifecycleScope.launch(Dispatchers.IO) {
                val expenses = db.expenseDao().getExpensesForGroup(group.groupName)
                // Reset totals
                group.members.forEach { it.totalSpent = 0.0 }
                // Sum each member's spending (we use userName field to map who paid)
                for (e in expenses) {
                    val m = group.members.find { it.name == e.userName }
                    if (m != null) m.totalSpent += if (e.type == "Expense") e.amount else -e.amount
                }
                val total = group.members.sumOf { it.totalSpent }
                val share = total / group.members.size
                val balances = group.members.map { Pair(it.name, it.totalSpent - share) } // positive => should receive
                withContext(Dispatchers.Main) {
                    // display result
                    val sb = StringBuilder()
                    sb.append("Total: $total\nEach share: $share\n\n")
                    balances.forEach { (name, bal) ->
                        sb.append("$name : ${"%.2f".format(bal)}\n")
                    }
                    tvResult.text = sb.toString()
                }
            }
        }

        rvGroups.layoutManager = LinearLayoutManager(this)
        rvGroups.adapter = adapter

        btnAddGroup.setOnClickListener {
            startActivity(android.content.Intent(this, AddGroupActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.updateData(AddGroupActivity.groups)
    }
}
