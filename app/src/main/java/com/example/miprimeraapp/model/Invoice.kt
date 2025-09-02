package com.example.miprimeraapp.model

data class Invoice(
    val id: Long? = null,
    val customerId: Long? = null,
    val date: String,
    val total: Double,
    val currency: String? = "C$",
    val exchangeRate: Double? = null
)

