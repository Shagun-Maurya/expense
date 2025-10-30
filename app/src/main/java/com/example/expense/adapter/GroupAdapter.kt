package com.example.expense.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.expense.R
import com.example.expense.data.Group
import kotlinx.android.synthetic.main.item_group.view.*

class GroupAdapter(
    private var groups: List<Group>,
    private val onSelect: (Group) -> Unit
) : RecyclerView.Adapter<GroupAdapter.GH>() {

    fun updateData(new: List<Group>) {
        groups = new
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_group, parent, false)
        return GH(v)
    }

    override fun onBindViewHolder(holder: GH, position: Int) {
        val g = groups[position]
        holder.itemView.tvGroupName.text = g.groupName
        holder.itemView.tvMemberCount.text = "${g.members.size} members"
        holder.itemView.setOnClickListener { onSelect(g) }
    }

    override fun getItemCount() = groups.size

    class GH(itemView: View) : RecyclerView.ViewHolder(itemView)
}
