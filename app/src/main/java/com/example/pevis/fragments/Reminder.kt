package com.example.pevis.fragments

data class Reminder(
    val content: String,
    val time: String,
    val status: Boolean = false,
    val category: String = "normal"
)