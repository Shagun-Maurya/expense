package com.example.expense.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.expense.R
import com.example.expense.data.Expense
import com.example.expense.util.DateUtils
import kotlinx.android.synthetic.main.item_expense.view.*

class ExpenseAdapter(
    private val listener: (Action, Expense) -> Unit
) : ListAdapter<Expense, ExpenseAdapter.VH>(Diff()) {

    enum class Action { EDIT, DELETE }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_expense, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(e: Expense) {
            itemView.tvDescription.text = e.description + (e.groupName?.let { " (Group: $it)" } ?: "")
            itemView.tvAmount.text = "${if (e.type=="Income") "+" else "-"} ${"%.2f".format(e.amount)}"
            itemView.tvUser.text = e.userName
            itemView.tvDate.text = DateUtils.format(e.date)

            itemView.btnMore.setOnClickListener {
                PopupMenu(it.context, it).apply {
                    menu.add("Edit").setOnMenuItemClickListener {
                        listener(Action.EDIT, e); true
                    }
                    menu.add("Delete").setOnMenuItemClickListener {
                        listener(Action.DELETE, e); true
                    }
                }.show()
            }
        }
    }

    class Diff : DiffUtil.ItemCallback<Expense>() {
        override fun areItemsTheSame(oldItem: Expense, newItem: Expense) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Expense, newItem: Expense) = oldItem == newItem
    }
}
