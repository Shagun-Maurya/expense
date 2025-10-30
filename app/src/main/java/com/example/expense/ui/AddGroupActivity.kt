package com.example.expense.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.expense.R
import com.example.expense.data.Group
import com.example.expense.data.Member
import kotlinx.android.synthetic.main.activity_add_group.*

class AddGroupActivity : AppCompatActivity() {
    // For demo purposes groups are in-memory. In production persist groups.
    companion object {
        val groups = mutableListOf<Group>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_group)

        btnAddMember.setOnClickListener {
            val name = etMemberName.text.toString().trim()
            if (name.isNotBlank()) {
                val adapter = tagList.adapter as? ArrayAdapter<String>
                adapter?.add(name) ?: run {
                    val arr = ArrayList<String>()
                    arr.add(name)
                    tagList.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, arr)
                }
                etMemberName.text.clear()
            }
        }

        btnCreateGroup.setOnClickListener {
            val groupName = etGroupName.text.toString().trim()
            if (groupName.isBlank()) {
                etGroupName.error = "Group name required"
                return@setOnClickListener
            }
            val members = mutableListOf<Member>()
            val adapter = tagList.adapter as? ArrayAdapter<String>
            if (adapter != null) {
                for (i in 0 until adapter.count) {
                    members.add(Member(adapter.getItem(i) ?: "Member$i"))
                }
            }
            if (members.isEmpty()) {
                AlertDialog.Builder(this)
                    .setMessage("Add at least 1 member")
                    .setPositiveButton("OK", null)
                    .show()
                return@setOnClickListener
            }
            groups.add(Group(groupName, members))
            finish()
        }
    }
}
