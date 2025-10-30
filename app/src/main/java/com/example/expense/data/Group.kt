package com.example.expense.data

data class Group(
    val groupName: String,
    val members: MutableList<Member> = mutableListOf()
)
